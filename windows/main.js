'use strict';

const fs = require('fs');
const path = require('path');
const { pathToFileURL } = require('url');
const { spawn } = require('child_process');
const {
  app,
  BrowserWindow,
  clipboard,
  dialog,
  ipcMain,
  session,
  shell
} = require('electron');

let buildFlags = { storeEdition: false };
try {
  buildFlags = require('./build-flags.json');
} catch (_) {
  buildFlags = { storeEdition: false };
}

const IS_STORE_EDITION = process.env.TVEASY_STORE_EDITION === '1' || Boolean(buildFlags && buildFlags.storeEdition);

const m3uStoreMod = require('./src/m3uStore');
const catalogMod = IS_STORE_EDITION ? null : require('./src/catalog');
const portalMod = IS_STORE_EDITION ? null : require('./src/portal');
const releaseNotesMod = IS_STORE_EDITION ? null : require('./src/releaseNotes');
const movielandMod = IS_STORE_EDITION ? null : require('./src/movieland');
const downloaderMod = IS_STORE_EDITION ? null : require('./src/downloader');
const sportsScheduleMod = IS_STORE_EDITION ? null : require('./src/sportsSchedule');

const parseM3u = IS_STORE_EDITION ? m3uStoreMod.parseM3u : catalogMod.parseM3u;
const aggregateChannels = IS_STORE_EDITION ? m3uStoreMod.aggregateChannels : catalogMod.aggregateChannels;
const isIranHalfPriceUrl = IS_STORE_EDITION ? (() => false) : catalogMod.isIranHalfPriceUrl;

const APP_VERSION = '0.9';
const STARTER_VERSION = 13;
const DEFAULT_UA = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Safari/537.36';
const DEFAULT_SWEETFOX = IS_STORE_EDITION ? '' : portalMod.DEFAULT_SWEETFOX;
const DEFAULT_PPV = IS_STORE_EDITION ? '' : portalMod.DEFAULT_PPV;
const GITHUB_LATEST_URL = 'https://api.github.com/repos/arshiatxd/TVZ---TvEasy/releases/latest';
const MAX_ENTRIES_PER_SOURCE = 1200;

let movielandHost = '';
if (!IS_STORE_EDITION && movielandMod && movielandMod.MOVIELAND_BASE) {
  try {
    movielandHost = new URL(movielandMod.MOVIELAND_BASE).hostname.toLowerCase();
  } catch (_) {}
}

let mainWindow = null;
let store = null;
let storePath = '';
let downloader = null;
let portalBlockedCount = 0;
let lastSentBlockedCount = 0;
let blockedCountTimer = null;
let lastDetectedStreamUrl = '';
let isMiniMode = false;
let preMiniState = null;
let activeStreamHeaderRule = null;
let portalSessionConfigured = false;
let defaultSessionConfigured = false;
const activeExternalDownloads = new Map();
let silentResolveSession = null;
let activeDiscoverRun = null;

function isStreamMimeTypeLocal(contentType) {
  const ct = String(contentType || '').toLowerCase();
  return (
    ct.includes('mpegurl') ||
    ct.includes('dash+xml') ||
    ct.includes('video/mp4') ||
    ct.includes('video/webm') ||
    ct.includes('video/mp2t') ||
    ct.includes('video/x-matroska') ||
    ct.includes('application/octet-stream')
  );
}

function scheduleBlockedCountEmit() {
  if (blockedCountTimer) return;
  blockedCountTimer = setTimeout(() => {
    blockedCountTimer = null;
    if (portalBlockedCount !== lastSentBlockedCount) {
      lastSentBlockedCount = portalBlockedCount;
      sendToRenderer('portal:blocked-count', portalBlockedCount);
    }
  }, 400);
}

function emitStreamDetectedOnce(payload) {
  if (silentResolveSession && typeof silentResolveSession.onStream === 'function') {
    silentResolveSession.onStream(payload);
    return;
  }
  const url = String(payload?.url || '');
  if (!url || url === lastDetectedStreamUrl) return;
  lastDetectedStreamUrl = url;
  sendToRenderer('portal:stream-detected', payload);
}

function defaultStore() {
  return {
    settings: {
      language: IS_STORE_EDITION ? 'en' : 'fa',
      theme: 'dark',
      fontScale: 1.0,
      downloadsDir: '',
      autoFailover: true,
      failoverTimeoutSeconds: 12,
      preferIranHalfPrice: false,
      dohEnabled: !IS_STORE_EDITION,
      sweetfoxUrl: DEFAULT_SWEETFOX,
      ppvUrl: DEFAULT_PPV,
      userAgent: DEFAULT_UA,
      dismissedUpdateTag: ''
    },
    starterVersion: 0,
    enabledCountries: IS_STORE_EDITION
      ? m3uStoreMod.STORE_PINNED_CODES.slice()
      : ['IR_SAT', 'IR', 'TR', 'SPORTS', 'US', 'UK', 'DE', 'FR', 'AE', 'ES', 'IT', 'RU', 'NL', 'CA', 'SA', 'IQ', 'AF', 'AZ'],
    channelsByCountry: {},
    lastSyncedAt: {},
    favorites: [],
    watchHistory: {},
    serverMemory: {},
    customPlaylists: [],
    customChannels: [],
    bookmarks: []
  };
}

function loadStore() {
  storePath = path.join(app.getPath('userData'), 'store.json');
  try {
    if (fs.existsSync(storePath)) {
      const parsed = JSON.parse(fs.readFileSync(storePath, 'utf8'));
      const def = defaultStore();
      store = {
        ...def,
        ...parsed,
        settings: { ...def.settings, ...(parsed.settings || {}) }
      };
    } else {
      store = defaultStore();
    }
  } catch (_) {
    store = defaultStore();
  }
  seedStarterIfNeeded();
}

function saveStore() {
  try {
    fs.mkdirSync(path.dirname(storePath), { recursive: true });
    fs.writeFileSync(storePath, JSON.stringify(store), 'utf8');
  } catch (_) {}
}

function loadStarterEntriesByCountry() {
  const result = {};
  try {
    const fileName = IS_STORE_EDITION ? 'store_channels.json' : 'starter_channels.json';
    const file = path.join(__dirname, 'assets', fileName);
    const arr = JSON.parse(fs.readFileSync(file, 'utf8'));
    for (const obj of arr) {
      const code = String(obj.country || '').toUpperCase();
      if (!code) continue;
      if (!result[code]) result[code] = [];
      for (const s of obj.servers || []) {
        result[code].push({
          tvgId: obj.tvgId || '',
          name: obj.name || 'Channel',
          logoUrl: obj.logoUrl || obj.logo || '',
          groupTitle: obj.category || 'General',
          url: s.url,
          qualityHint: s.qualityHint || s.quality || '',
          geoBlockedHint: Boolean(s.geoBlockedHint || s.geoBlocked),
          sourceName: s.sourceName || s.source || (IS_STORE_EDITION ? 'Official FTA' : 'Starter'),
          userAgent: s.userAgent || null,
          referer: s.referer || null
        });
      }
    }
  } catch (_) {}
  return result;
}

function seedStarterIfNeeded() {
  const starters = loadStarterEntriesByCountry();
  const favSet = new Set(store.favorites || []);
  const needUpgrade = (store.starterVersion || 0) < STARTER_VERSION;
  const refreshCodes = new Set(Object.keys(starters));
  let changed = false;

  for (const [code, entries] of Object.entries(starters)) {
    const existing = store.channelsByCountry[code];
    if (!Array.isArray(existing) || existing.length === 0 || (needUpgrade && refreshCodes.has(code))) {
      store.channelsByCountry[code] = aggregateChannels(entries, code, favSet, store.serverMemory, store.watchHistory, Boolean(store.settings.preferIranHalfPrice));
      changed = true;
    }
  }
  if (IS_STORE_EDITION && (!Array.isArray(store.enabledCountries) || store.enabledCountries.length === 0)) {
    store.enabledCountries = m3uStoreMod.STORE_PINNED_CODES.slice();
    changed = true;
  }
  if (needUpgrade) {
    store.starterVersion = STARTER_VERSION;
    changed = true;
  }
  if (changed) saveStore();
}

function hydrateChannels(list) {
  const favSet = new Set(store.favorites || []);
  return (list || []).map((ch) => ({
    ...ch,
    isFavorite: favSet.has(ch.id),
    lastWorkingServerIndex: Math.max(0, Math.min(Number(store.serverMemory[ch.id] || 0), (ch.servers || []).length - 1)),
    lastWatchedAt: Number(store.watchHistory[ch.id] || 0)
  }));
}

function getAllCachedChannels() {
  const map = new Map();
  for (const list of Object.values(store.channelsByCountry || {})) {
    for (const ch of list || []) {
      map.set(ch.id, ch);
    }
  }
  for (const ch of store.customChannels || []) {
    map.set(ch.id, ch);
  }
  return Array.from(map.values());
}

function getChannelsForCountry(code, category = 'ALL', query = '') {
  const upper = String(code || '').toUpperCase();
  const q = String(query || '').trim().toLowerCase();
  const cat = String(category || 'ALL').toUpperCase();

  let list = [];
  if (upper === 'FAV') {
    const favSet = new Set(store.favorites || []);
    list = getAllCachedChannels().filter((c) => favSet.has(c.id));
  } else if (upper === 'RECENT') {
    list = getAllCachedChannels()
      .filter((c) => (store.watchHistory[c.id] || 0) > 0)
      .sort((a, b) => (store.watchHistory[b.id] || 0) - (store.watchHistory[a.id] || 0))
      .slice(0, 60);
  } else if (upper.startsWith('PL_')) {
    const rawKey = Object.keys(store.channelsByCountry || {}).find((k) => k.toUpperCase() === upper);
    list = rawKey ? (store.channelsByCountry[rawKey] || []) : [];
  } else if (upper === 'CUSTOM') {
    list = [...(store.customChannels || [])];
    for (const pl of store.customPlaylists || []) {
      list.push(...(store.channelsByCountry[`PL_${pl.id}`] || []));
    }
  } else if (!IS_STORE_EDITION && upper === 'SPORTS_ALL') {
    list = getAllCachedChannels().filter((c) => c.category === 'SPORTS' || c.countryCode === 'SPORTS');
  } else if (!IS_STORE_EDITION && upper === 'KIDS_ALL') {
    list = getAllCachedChannels().filter((c) => c.category === 'KIDS' || c.countryCode === 'KIDS');
  } else {
    list = store.channelsByCountry[upper] || [];
  }

  list = hydrateChannels(list);
  if (!IS_STORE_EDITION && upper === 'KIDS_ALL') {
    const rank = { IR: 0, IR_SAT: 1, TR: 2, KIDS: 3 };
    list.sort((a, b) => {
      const favDiff = (b.isFavorite ? 1 : 0) - (a.isFavorite ? 1 : 0);
      if (favDiff !== 0) return favDiff;
      const ra = Object.prototype.hasOwnProperty.call(rank, a.countryCode) ? rank[a.countryCode] : 4;
      const rb = Object.prototype.hasOwnProperty.call(rank, b.countryCode) ? rank[b.countryCode] : 4;
      if (ra !== rb) return ra - rb;
      return String(a.name || '').localeCompare(String(b.name || ''));
    });
  }
  if (cat !== 'ALL' && !['FAV', 'RECENT', 'SPORTS_ALL', 'KIDS_ALL'].includes(upper)) {
    list = list.filter((c) => c.category === cat);
  }
  if (q) {
    list = list.filter((c) => String(c.name || '').toLowerCase().includes(q));
  }
  return list;
}

async function fetchText(url, extraHeaders = {}, timeoutMs = 15000) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    const resp = await fetch(url, {
      headers: {
        'User-Agent': store.settings.userAgent || DEFAULT_UA,
        ...extraHeaders
      },
      signal: controller.signal
    });
    if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
    return await resp.text();
  } finally {
    clearTimeout(timer);
  }
}

async function fetchJsonSafe(url, extraHeaders = {}) {
  try {
    const text = await fetchText(url, { Accept: 'application/json', ...extraHeaders }, 14000);
    return JSON.parse(text);
  } catch (_) {
    return null;
  }
}

async function syncCountry(code) {
  if (IS_STORE_EDITION) return 0;
  const upper = String(code || '').toUpperCase();
  const def = catalogMod.ALL_COUNTRIES.find((c) => c.code === upper);
  if (!def) throw new Error(`Unknown country: ${upper}`);

  const starters = loadStarterEntriesByCountry()[upper] || [];
  const collected = [...starters];
  let successCount = 0;

  for (const url of def.playlistUrls) {
    try {
      const text = await fetchText(url, {}, 18000);
      const host = portalMod.AdBlockEngine.extractHost(url);
      const label = url.includes('Free-TV') ? 'Free-TV' : (url.includes('iptv') ? 'Community' : host);
      let parsed = parseM3u(text, label);
      if (upper === 'IR_SAT' && url.endsWith('/fr.m3u')) {
        parsed = parsed.filter((e) => /persiana|4kurd|4music|iran/i.test(`${e.tvgId} ${e.name} ${e.url}`));
      } else if (upper === 'SPORTS' && !url.includes('/categories/sports.m3u')) {
        parsed = parsed.filter((e) => e.groupTitle.toLowerCase().includes('sport') || /spor|sport|varzesh|bein|espn/i.test(e.name));
      }
      collected.push(...parsed.slice(0, MAX_ENTRIES_PER_SOURCE));
      successCount++;
    } catch (_) {}
  }

  if (successCount === 0 && collected.length === 0) {
    throw new Error('Failed to sync playlists');
  }

  let filtered = collected;
  if (upper === 'IR') filtered = collected.filter((e) => catalogMod.isNationalIranChannel(e));
  if (upper === 'IR_SAT') filtered = collected.filter((e) => !catalogMod.isNationalIranChannel(e));

  const aggregated = aggregateChannels(filtered, upper, new Set(store.favorites || []), store.serverMemory, store.watchHistory);
  store.channelsByCountry[upper] = aggregated;
  store.lastSyncedAt[upper] = Date.now();
  saveStore();
  return aggregated.length;
}

function sendToRenderer(channel, payload) {
  if (mainWindow && !mainWindow.isDestroyed()) {
    mainWindow.webContents.send(channel, payload);
  }
}

function detectDownloadManagers() {
  if (IS_STORE_EDITION) return [];
  const candidates = [
    { id: 'idm', name: 'Internet Download Manager (IDM)', paths: ['C:\\Program Files (x86)\\Internet Download Manager\\IDMan.exe', 'C:\\Program Files\\Internet Download Manager\\IDMan.exe'] },
    { id: 'fdm', name: 'Free Download Manager (FDM)', paths: [path.join(process.env.LOCALAPPDATA || '', 'Softdeluxe', 'Free Download Manager', 'fdm.exe'), 'C:\\Program Files\\Softdeluxe\\Free Download Manager\\fdm.exe'] }
  ];
  const found = [];
  for (const c of candidates) {
    const exe = c.paths.find((p) => p && fs.existsSync(p));
    if (exe) found.push({ id: c.id, name: c.name, exePath: exe });
  }
  return found;
}

function configureSessions() {
  if (!defaultSessionConfigured) {
    defaultSessionConfigured = true;
    const defSess = session.defaultSession;

    defSess.webRequest.onBeforeSendHeaders({ urls: ['http://*/*', 'https://*/*'] }, (details, callback) => {
      const headers = { ...details.requestHeaders };
      if (activeStreamHeaderRule && details.url) {
        try {
          const reqHost = new URL(details.url).hostname.toLowerCase();
          if (reqHost === activeStreamHeaderRule.host || reqHost.endsWith(`.${activeStreamHeaderRule.host}`)) {
            if (activeStreamHeaderRule.referer) {
              headers.Referer = activeStreamHeaderRule.referer;
              try {
                headers.Origin = new URL(activeStreamHeaderRule.referer).origin;
              } catch (_) {}
            }
            if (activeStreamHeaderRule.userAgent) headers['User-Agent'] = activeStreamHeaderRule.userAgent;
          }
        } catch (_) {}
      }
      callback({ requestHeaders: headers });
    });

    defSess.webRequest.onHeadersReceived({ urls: ['http://*/*', 'https://*/*'] }, (details, callback) => {
      const resHeaders = { ...(details.responseHeaders || {}) };
      const urlLower = String(details.url || '').toLowerCase();
      const ct = Object.entries(resHeaders).find(([k]) => k.toLowerCase() === 'content-type')?.[1]?.[0] || '';
      const isMedia =
        urlLower.includes('.m3u8') ||
        urlLower.includes('.ts') ||
        urlLower.includes('.mpd') ||
        urlLower.includes('.mp4') ||
        urlLower.includes('.vtt') ||
        urlLower.includes('/hls/') ||
        (!IS_STORE_EDITION && movielandHost && urlLower.includes(movielandHost)) ||
        (IS_STORE_EDITION ? isStreamMimeTypeLocal(ct) : portalMod.StreamSniffer.isStreamMimeType(ct));
      if (isMedia) {
        for (const k of Object.keys(resHeaders)) {
          if (k.toLowerCase() === 'access-control-allow-origin' || k.toLowerCase() === 'access-control-allow-credentials') {
            delete resHeaders[k];
          }
        }
        resHeaders['Access-Control-Allow-Origin'] = ['*'];
      }
      callback({ responseHeaders: resHeaders });
    });
  }

  if (!IS_STORE_EDITION && !portalSessionConfigured) {
    portalSessionConfigured = true;
    const portalSess = session.fromPartition('persist:portal');

    portalSess.webRequest.onBeforeRequest({ urls: ['*://*/*'] }, (details, callback) => {
      if (portalMod.AdBlockEngine.shouldBlock(details.url)) {
        portalBlockedCount++;
        scheduleBlockedCountEmit();
        callback({ cancel: true });
        return;
      }
      if (portalMod.StreamSniffer.isStreamUrl(details.url)) {
        portalSess.cookies.get({ url: details.url }).then((cookies) => {
          const cookieHeader = cookies.map((c) => `${c.name}=${c.value}`).join('; ');
          emitStreamDetectedOnce({
            url: details.url,
            referer: details.referrer || '',
            userAgent: store.settings.userAgent || DEFAULT_UA,
            cookie: cookieHeader
          });
        }).catch(() => {
          emitStreamDetectedOnce({
            url: details.url,
            referer: details.referrer || '',
            userAgent: store.settings.userAgent || DEFAULT_UA,
            cookie: ''
          });
        });
      }
      callback({ cancel: false });
    });

    portalSess.webRequest.onHeadersReceived({ urls: ['http://*/*', 'https://*/*'] }, (details, callback) => {
      const headers = { ...(details.responseHeaders || {}) };
      for (const k of Object.keys(headers)) {
        if (k.toLowerCase() === 'x-frame-options' || k.toLowerCase() === 'content-security-policy-report-only') {
          delete headers[k];
        }
      }
      const ct = Object.entries(headers).find(([k]) => k.toLowerCase() === 'content-type')?.[1]?.[0] || '';
      if (portalMod.StreamSniffer.isStreamMimeType(ct) && !portalMod.AdBlockEngine.shouldBlock(details.url)) {
        emitStreamDetectedOnce({
          url: details.url,
          referer: details.referrer || '',
          userAgent: store.settings.userAgent || DEFAULT_UA,
          cookie: ''
        });
      }
      callback({ responseHeaders: headers });
    });

    portalSess.on('will-download', (_event, item) => {
      if (!downloader) return;
      const rawName = item.getFilename() || 'TvEasy_Video.mp4';
      const savePath = downloader.uniqueFilePath(rawName);
      item.setSavePath(savePath);
      const id = downloader.registerExternalDownload({
        title: rawName,
        fileName: path.basename(savePath),
        filePath: savePath,
        url: item.getURL(),
        status: 'downloading',
        totalBytes: item.getTotalBytes()
      });
      activeExternalDownloads.set(id, item);

      item.on('updated', (_ev, state) => {
        if (state === 'progressing') {
          const received = item.getReceivedBytes();
          const total = item.getTotalBytes();
          const pct = total > 0 ? Math.min(99, Math.round((received * 100) / total)) : 0;
          downloader.updateExternalDownload(id, {
            receivedBytes: received,
            totalBytes: total,
            progress: pct,
            status: 'downloading'
          });
        }
      });

      item.once('done', (_ev, state) => {
        activeExternalDownloads.delete(id);
        downloader.updateExternalDownload(id, {
          receivedBytes: item.getReceivedBytes(),
          totalBytes: item.getTotalBytes() || item.getReceivedBytes(),
          progress: state === 'completed' ? 100 : 0,
          status: state === 'completed' ? 'completed' : 'cancelled'
        });
      });
    });
  }
}

const SHORT_CACHE_TTL_MS = 5 * 60 * 1000;
const TMDB_POSTER_TTL_MS = 6 * 60 * 60 * 1000;
const moviesCatalogCache = new Map();
const tmdbPosterCache = new Map();
let moviesShowcaseCache = { ts: 0, data: null };
let cartoonsShowcaseCache = { ts: 0, data: null };
let ppvEventsCache = { ts: 0, data: null };

async function enrichMissingPostersFromTmdb(items, maxLookups = 30) {
  if (!Array.isArray(items) || !items.length) return items;
  const base = (store.settings.sweetfoxUrl || DEFAULT_SWEETFOX).replace(/\/+$/, '');
  const headers = { Referer: `${base}/`, Accept: 'application/json' };
  const pendingByKey = new Map();

  for (const item of items) {
    if (!item) continue;
    if (movielandMod.isBrokenPosterUrl(item.posterUrl)) item.posterUrl = '';
    if (movielandMod.isBrokenPosterUrl(item.backdropUrl)) item.backdropUrl = '';
    if (movielandMod.isReliablePosterUrl(item.posterUrl) && movielandMod.isReliablePosterUrl(item.backdropUrl || item.posterUrl)) {
      if (!item.backdropUrl) item.backdropUrl = item.posterUrl;
      continue;
    }
    if (item.posterUrl && !movielandMod.isBrokenPosterUrl(item.posterUrl)) continue;

    const isIr = Boolean(item.isIranian);
    const primaryTerm = isIr
      ? String(item.titleFa || item.title || item.titleEn || '').trim()
      : String(item.titleEn || item.title || item.titleFa || '').trim();
    if (!primaryTerm) continue;
    const key = `${isIr ? 'ir' : 'gl'}:${item.mediaType === 'tv' ? 'tv' : 'movie'}:${movielandMod.normalizeTitleKey(primaryTerm)}`;
    const cached = tmdbPosterCache.get(key);
    if (cached && Date.now() - cached.ts < TMDB_POSTER_TTL_MS) {
      if (cached.hit) {
        item.posterUrl = item.posterUrl || cached.hit.posterUrl || '';
        item.backdropUrl = item.backdropUrl || cached.hit.backdropUrl || item.posterUrl;
        if (!item.tmdbId && cached.hit.tmdbId) item.tmdbId = cached.hit.tmdbId;
        if (!item.overview && cached.hit.overview) item.overview = cached.hit.overview;
      }
      continue;
    }
    if (!pendingByKey.has(key) && pendingByKey.size < maxLookups) {
      pendingByKey.set(key, { item, primaryTerm, isIr });
    } else if (pendingByKey.has(key)) {
      const existing = pendingByKey.get(key);
      if (!existing.extras) existing.extras = [];
      existing.extras.push(item);
    }
  }

  const entries = Array.from(pendingByKey.entries());
  if (!entries.length) return items;

  async function pickBestTmdbHit(searchTerm, lang, item, isIr) {
    const wantTv = item.mediaType === 'tv';
    const targetYear = parseInt(item.year, 10) || 0;
    const targetKeys = [item.titleFa, item.titleEn, item.title, searchTerm]
      .map((t) => movielandMod.normalizeTitleKey(t))
      .filter((k) => k && k.length >= 2);
    const faTargetKey = movielandMod.normalizeTitleKey(item.titleFa || (isIr ? item.title : ''));

    const text = await fetchText(
      `${base}/tmdb/search/multi?language=${encodeURIComponent(lang)}&query=${encodeURIComponent(searchTerm)}&page=1`,
      headers,
      4500
    );
    let candidates = portalMod.parseTmdbResultsJson(JSON.parse(text)).filter((c) => c && c.posterUrl);
    if (isIr) candidates = candidates.filter((c) => Boolean(c.isIranian));

    let bestHit = null;
    let bestScore = -1;
    for (const c of candidates) {
      let score = 0;
      const cKeys = [c.title, c.originalTitle]
        .map((t) => movielandMod.normalizeTitleKey(t))
        .filter((k) => k && k.length >= 2);
      const exactTitle = cKeys.some((ck) => targetKeys.includes(ck));
      const exactFa = Boolean(faTargetKey && cKeys.includes(faTargetKey));
      const partialTitle = !exactTitle && cKeys.some((ck) => targetKeys.some((tk) => ck.includes(tk) || tk.includes(ck)));
      if (exactTitle) score += 12;
      else if (partialTitle) score += 5;
      if ((c.mediaType === 'tv') === wantTv) score += 4;
      const cy = parseInt(c.year, 10) || 0;
      if (targetYear && cy) {
        if (targetYear === cy) score += 8;
        else if (Math.abs(targetYear - cy) <= 1) score += 6;
      }
      if (c.backdropUrl && c.backdropUrl !== c.posterUrl) score += 2;
      const ok = isIr ? (exactFa || score >= 10) : (score >= 8);
      if (ok && score > bestScore) {
        bestScore = score;
        bestHit = c;
      }
    }
    return bestHit;
  }

  let cursor = 0;
  const workerCount = Math.min(8, entries.length);
  await Promise.all(Array.from({ length: workerCount }, async () => {
    while (cursor < entries.length) {
      const idx = cursor++;
      const [key, entry] = entries[idx];
      const { item, primaryTerm, isIr, extras } = entry;
      let hit = null;
      try {
        if (item.imdbId && /^tt\d+$/i.test(item.imdbId)) {
          const fj = await fetchJsonSafe(`${base}/tmdb/find/${encodeURIComponent(item.imdbId)}?external_source=imdb_id`, headers);
          const fh = (fj && ((fj.movie_results || [])[0] || (fj.tv_results || [])[0])) || null;
          if (fh && (fh.poster_path || fh.backdrop_path)) {
            const p = fh.poster_path ? `https://image.tmdb.org/t/p/w342${fh.poster_path}` : '';
            const b = fh.backdrop_path ? `https://image.tmdb.org/t/p/w1280${fh.backdrop_path}` : p;
            if (p || b) hit = { posterUrl: p || b, backdropUrl: b || p, tmdbId: fh.id || null, overview: fh.overview || '' };
          }
        }
        if (!hit) {
          hit = await pickBestTmdbHit(primaryTerm, isIr ? 'fa-IR' : 'en-US', item, isIr);
        }
        if (!hit && isIr && item.titleEn && item.titleEn.trim() !== primaryTerm) {
          hit = await pickBestTmdbHit(item.titleEn.trim(), 'fa-IR', item, true);
        }
      } catch (_) {}
      tmdbPosterCache.set(key, {
        ts: Date.now(),
        hit: hit ? {
          posterUrl: hit.posterUrl || '',
          backdropUrl: hit.backdropUrl || hit.posterUrl || '',
          tmdbId: hit.tmdbId || null,
          overview: hit.overview || ''
        } : null
      });
      if (hit) {
        for (const target of [item, ...(extras || [])]) {
          target.posterUrl = target.posterUrl || hit.posterUrl || '';
          target.backdropUrl = target.backdropUrl || hit.backdropUrl || target.posterUrl;
          if (!target.tmdbId && hit.tmdbId) target.tmdbId = hit.tmdbId;
          if (!target.overview && hit.overview) target.overview = hit.overview;
        }
      }
    }
  }));
  return items;
}

function prefetchNonStoreCaches() {
  if (IS_STORE_EDITION || !sportsScheduleMod) return;
  setTimeout(() => {
    Promise.allSettled([
      sportsScheduleMod.fetchSportsSchedule(),
      fetchMoviesShowcaseCached(),
      fetchCartoonsShowcaseCached()
    ]).catch(() => {});
  }, 1500);
}

async function fetchCartoonsShowcaseCached({ force = false } = {}) {
  if (!force && cartoonsShowcaseCache.data && Date.now() - cartoonsShowcaseCache.ts < SHORT_CACHE_TTL_MS) {
    return cartoonsShowcaseCache.data;
  }
  const base = (store.settings.sweetfoxUrl || DEFAULT_SWEETFOX).replace(/\/+$/, '');
  const headers = { Referer: `${base}/` };
  const [
    trRes, airRes, popRes, topRes, actRes, advRes, comRes, fanRes,
    animRes, dubAnimRes, dubAnimeRes, irTmdbMovRes, irTmdbTvRes
  ] = await Promise.allSettled([
    sportsScheduleMod.fetchKitsuAnime({ mode: 'trending', force }),
    sportsScheduleMod.fetchKitsuAnime({ mode: 'airing', force }),
    sportsScheduleMod.fetchKitsuAnime({ mode: 'popular', force }),
    sportsScheduleMod.fetchKitsuAnime({ mode: 'topRated', force }),
    sportsScheduleMod.fetchKitsuAnime({ category: 'action', force }),
    sportsScheduleMod.fetchKitsuAnime({ category: 'adventure', force }),
    sportsScheduleMod.fetchKitsuAnime({ category: 'comedy', force }),
    sportsScheduleMod.fetchKitsuAnime({ category: 'fantasy', force }),
    fetchMoviesCatalogCached({ mediaFilter: 'all', genreId: 16, originFilter: 'all', page: 1, force }),
    movielandMod.fetchMovieLandCatalog({ filter: 'dubbed', genreSlugOverride: 'animation', page: 1, pageSize: 20 }),
    movielandMod.fetchMovieLandCatalog({ filter: 'dubbed', genreSlugOverride: 'anime', page: 1, pageSize: 20 }),
    fetchJsonSafe(`${base}/tmdb/discover/movie?language=fa-IR&with_genres=16&with_original_language=fa&sort_by=popularity.desc&page=1`, headers)
      .then((j) => portalMod.parseTmdbResultsJson(j).map((x) => ({ ...x, mediaType: 'movie', type: 'Animation', titleFa: x.title, isIranian: true, source: 'sweetfox' }))),
    fetchJsonSafe(`${base}/tmdb/discover/tv?language=fa-IR&with_genres=16&with_original_language=fa&sort_by=popularity.desc&page=1`, headers)
      .then((j) => portalMod.parseTmdbResultsJson(j).map((x) => ({ ...x, mediaType: 'tv', type: 'Animation', titleFa: x.title, isIranian: true, source: 'sweetfox' })))
  ]);
  const pick = (r) => (r.status === 'fulfilled' && Array.isArray(r.value) ? r.value : []);
  const dubbedAnims = movielandMod.mergeAndDedupeMedia([], [...pick(dubAnimRes), ...pick(dubAnimeRes)]);
  const iranianAnims = movielandMod.mergeAndDedupeMedia(
    [...pick(irTmdbMovRes), ...pick(irTmdbTvRes)],
    []
  );
  const tr = pick(trRes);
  await Promise.all([
    enrichMissingPostersFromTmdb(dubbedAnims, 30),
    enrichMissingPostersFromTmdb(iranianAnims, 20),
    enrichMissingPostersFromTmdb(tr, 10)
  ]);
  const data = {
    trending: tr,
    airing: pick(airRes),
    popular: pick(popRes),
    topRated: pick(topRes),
    action: pick(actRes),
    adventure: pick(advRes),
    comedy: pick(comRes),
    fantasy: pick(fanRes),
    animations: pick(animRes),
    dubbedAnims,
    iranianAnims
  };
  if (data.trending.length || data.animations.length || data.iranianAnims.length) {
    cartoonsShowcaseCache = { ts: Date.now(), data };
  }
  return data;
}

async function fetchMoviesShowcaseCached({ force = false } = {}) {
  if (!force && moviesShowcaseCache.data && Date.now() - moviesShowcaseCache.ts < SHORT_CACHE_TTL_MS) {
    return moviesShowcaseCache.data;
  }
  const base = (store.settings.sweetfoxUrl || DEFAULT_SWEETFOX).replace(/\/+$/, '');
  const headers = { Referer: `${base}/` };
  const [
    p1Res, p2Res, moviesRes, seriesRes, irRes, dubRes,
    actionRes, comedyRes, scifiRes, dramaRes, thrillerRes, topRatedRes
  ] = await Promise.allSettled([
    fetchMoviesCatalogCached({ mediaFilter: 'all', genreId: null, originFilter: 'all', page: 1, force }),
    fetchMoviesCatalogCached({ mediaFilter: 'all', genreId: null, originFilter: 'all', page: 2, force }),
    fetchMoviesCatalogCached({ mediaFilter: 'movie', genreId: null, originFilter: 'all', page: 1, force }),
    fetchMoviesCatalogCached({ mediaFilter: 'tv', genreId: null, originFilter: 'all', page: 1, force }),
    fetchMoviesCatalogCached({ mediaFilter: 'all', genreId: null, originFilter: 'iranian', page: 1, force }),
    fetchMoviesCatalogCached({ mediaFilter: 'dubbed', genreId: null, originFilter: 'all', page: 1, force }),
    fetchMoviesCatalogCached({ mediaFilter: 'all', genreId: 28, originFilter: 'all', page: 1, force }),
    fetchMoviesCatalogCached({ mediaFilter: 'all', genreId: 35, originFilter: 'all', page: 1, force }),
    fetchMoviesCatalogCached({ mediaFilter: 'all', genreId: 878, originFilter: 'all', page: 1, force }),
    fetchMoviesCatalogCached({ mediaFilter: 'all', genreId: 18, originFilter: 'all', page: 1, force }),
    fetchMoviesCatalogCached({ mediaFilter: 'all', genreId: 53, originFilter: 'all', page: 1, force }),
    fetchJsonSafe(`${base}/tmdb/movie/top_rated?language=en-US&page=1`, headers)
      .then((j) => portalMod.parseTmdbResultsJson(j).map((x) => ({ ...x, mediaType: 'movie', type: 'Movie', titleEn: x.title, source: 'sweetfox' })))
  ]);
  const pick = (r) => (r.status === 'fulfilled' && Array.isArray(r.value) ? r.value : []);
  const p1 = pick(p1Res);
  const p2 = pick(p2Res);
  const seen = new Set();
  const trending = [...p1, ...p2].filter((x) => {
    const k = String(x.tmdbId || x.mlUid || x.titleEn || x.title || '').toLowerCase();
    if (!k || seen.has(k)) return false;
    seen.add(k);
    return true;
  });
  const reliableHero = trending.filter((x) => movielandMod.isReliablePosterUrl(x.backdropUrl || x.posterUrl));
  const otherHero = trending.filter((x) => !movielandMod.isReliablePosterUrl(x.backdropUrl || x.posterUrl) && (x.backdropUrl || x.posterUrl));
  const heroPool = [...reliableHero, ...otherHero, ...pick(moviesRes).filter((x) => movielandMod.isReliablePosterUrl(x.backdropUrl || x.posterUrl))]
    .filter((x, i, arr) => arr.findIndex((y) => (y.tmdbId || y.mlUid || y.title) === (x.tmdbId || x.mlUid || x.title)) === i)
    .slice(0, 6);
  const data = {
    hero: heroPool,
    trending,
    movies: pick(moviesRes),
    series: pick(seriesRes),
    iranian: pick(irRes),
    dubbed: pick(dubRes),
    action: pick(actionRes),
    comedy: pick(comedyRes),
    scifi: pick(scifiRes),
    drama: pick(dramaRes),
    thriller: pick(thrillerRes),
    topRated: pick(topRatedRes)
  };
  if (trending.length || data.movies.length || data.series.length) {
    moviesShowcaseCache = { ts: Date.now(), data };
  }
  return data;
}

async function fetchSweetFoxFilteredMain({ mediaFilter = 'all', genreId = null, page = 1 } = {}) {
  const base = (store.settings.sweetfoxUrl || DEFAULT_SWEETFOX).replace(/\/+$/, '');
  const headers = { Referer: `${base}/` };
  const p = Math.max(1, Number(page) || 1);
  const gid = genreId ? Number(genreId) : null;
  const filter = String(mediaFilter || 'all').toLowerCase();
  if (filter === 'iranian' || filter === 'dubbed') return [];
  if (filter === 'movie') {
    const g = gid ? `&with_genres=${gid}` : '';
    const json = await fetchJsonSafe(`${base}/tmdb/discover/movie?language=en-US&sort_by=popularity.desc&page=${p}${g}`, headers);
    return portalMod.parseTmdbResultsJson(json).map((x) => ({ ...x, mediaType: 'movie', type: 'Movie', titleEn: x.title, source: 'sweetfox' }));
  }
  if (filter === 'tv') {
    const g = gid ? `&with_genres=${portalMod.mapGenreForTv(gid)}` : '';
    const json = await fetchJsonSafe(`${base}/tmdb/discover/tv?language=en-US&sort_by=popularity.desc&page=${p}${g}`, headers);
    return portalMod.parseTmdbResultsJson(json).map((x) => ({ ...x, mediaType: 'tv', type: 'Series', titleEn: x.title, source: 'sweetfox' }));
  }
  const [moviesJson, seriesJson] = await Promise.all([
    gid
      ? fetchJsonSafe(`${base}/tmdb/discover/movie?language=en-US&sort_by=popularity.desc&page=${p}&with_genres=${gid}`, headers)
      : fetchJsonSafe(`${base}/tmdb/trending/all/week?language=en-US&page=${p}`, headers),
    fetchJsonSafe(`${base}/tmdb/discover/tv?language=en-US&sort_by=popularity.desc&page=${p}${gid ? `&with_genres=${portalMod.mapGenreForTv(gid)}` : ''}`, headers)
  ]);
  const movies = portalMod.parseTmdbResultsJson(moviesJson).map((x) => (gid ? { ...x, mediaType: 'movie', type: 'Movie' } : x));
  const series = portalMod.parseTmdbResultsJson(seriesJson).map((x) => ({ ...x, mediaType: 'tv', type: 'Series' }));
  return portalMod.interleaveAndDedupe(movies, series).map((x) => ({ ...x, titleEn: x.title, source: 'sweetfox' }));
}

async function fetchMoviesCatalogCached({ mediaFilter = 'all', genreId = null, originFilter = 'all', page = 1, force = false } = {}) {
  const f = String(mediaFilter || 'all').toLowerCase();
  const origin = String(originFilter || 'all').toLowerCase();
  const cacheKey = `${f}|${genreId || ''}|${origin}|${page}`;
  if (!force && moviesCatalogCache.has(cacheKey)) {
    const hit = moviesCatalogCache.get(cacheKey);
    if (Date.now() - hit.ts < SHORT_CACHE_TTL_MS) return hit.data;
  }
  const skipSf = origin === 'iranian' || f === 'iranian' || f === 'dubbed';
  const mlPageSize = f === 'dubbed' ? 26 : 20;
  const [mlItems, sfItems] = await Promise.all([
    movielandMod.fetchMovieLandCatalog({ filter: f, genreId, originFilter: origin, page, pageSize: mlPageSize }).catch(() => []),
    skipSf ? Promise.resolve([]) : fetchSweetFoxFilteredMain({ mediaFilter: f, genreId, page }).catch(() => [])
  ]);
  const merged = movielandMod.mergeAndDedupeMedia(skipSf ? [] : sfItems, mlItems);
  const out = origin === 'iranian'
    ? merged.filter((item) => Boolean(item.isIranian))
    : (origin === 'foreign' ? merged.filter((item) => !item.isIranian) : merged);
  await enrichMissingPostersFromTmdb(out, 30);
  if (out.length) moviesCatalogCache.set(cacheKey, { ts: Date.now(), data: out });
  return out;
}

function createWindow() {
  mainWindow = new BrowserWindow({
    width: 1360,
    height: 820,
    minWidth: 960,
    minHeight: 600,
    frame: false,
    titleBarStyle: 'hidden',
    icon: path.join(__dirname, 'assets', 'icon.ico'),
    backgroundColor: '#0d111a',
    webPreferences: {
      preload: path.join(__dirname, 'preload.js'),
      contextIsolation: true,
      nodeIntegration: false,
      webviewTag: !IS_STORE_EDITION,
      spellcheck: false
    }
  });
  mainWindow.loadFile(path.join(__dirname, 'renderer', 'index.html'));
  mainWindow.on('closed', () => {
    mainWindow = null;
  });
}

function registerIpc() {
  ipcMain.handle('window:control', (_e, action) => {
    if (!mainWindow) return;
    if (action === 'minimize') mainWindow.minimize();
    if (action === 'maximize') mainWindow.isMaximized() ? mainWindow.unmaximize() : mainWindow.maximize();
    if (action === 'close') mainWindow.close();
    if (action === 'miniPlayer') {
      if (isMiniMode) {
        mainWindow.setAlwaysOnTop(false);
        mainWindow.setMinimumSize(960, 600);
        if (preMiniState && preMiniState.wasMaximized) {
          mainWindow.maximize();
        } else if (preMiniState && preMiniState.bounds) {
          mainWindow.setBounds(preMiniState.bounds);
        } else {
          mainWindow.setSize(1360, 820);
          mainWindow.center();
        }
        isMiniMode = false;
        preMiniState = null;
        return false;
      }
      preMiniState = {
        wasMaximized: mainWindow.isMaximized(),
        bounds: mainWindow.getNormalBounds()
      };
      if (mainWindow.isMaximized()) mainWindow.unmaximize();
      mainWindow.setMinimumSize(360, 220);
      mainWindow.setSize(460, 280);
      mainWindow.setAlwaysOnTop(true, 'floating');
      isMiniMode = true;
      return true;
    }
  });

  ipcMain.handle('app:bootstrap', () => ({
    version: APP_VERSION,
    storeEdition: IS_STORE_EDITION,
    settings: store.settings,
    countries: IS_STORE_EDITION ? m3uStoreMod.STORE_COUNTRIES : catalogMod.ALL_COUNTRIES,
    enabledCountries: IS_STORE_EDITION ? (store.enabledCountries || m3uStoreMod.STORE_PINNED_CODES) : store.enabledCountries,
    bookmarks: IS_STORE_EDITION ? [] : (store.bookmarks || []),
    customPlaylists: store.customPlaylists || [],
    downloadsDir: IS_STORE_EDITION ? '' : (downloader ? downloader.downloadsDir : ''),
    downloads: IS_STORE_EDITION ? [] : (downloader ? downloader.list() : []),
    downloadManagers: IS_STORE_EDITION ? [] : detectDownloadManagers()
  }));

  ipcMain.handle('settings:update', (_e, patch) => {
    const prevHp = Boolean(store.settings.preferIranHalfPrice);
    store.settings = { ...store.settings, ...(patch || {}) };
    const nextHp = Boolean(store.settings.preferIranHalfPrice);
    if (!IS_STORE_EDITION && prevHp !== nextHp) {
      const favSet = new Set(store.favorites || []);
      for (const [code, list] of Object.entries(store.channelsByCountry || {})) {
        const flat = [];
        for (const ch of list || []) {
          for (const s of ch.servers || []) {
            flat.push({
              tvgId: ch.normalizedKey || '',
              name: ch.name || 'Channel',
              logoUrl: ch.logoUrl || '',
              groupTitle: ch.category || 'General',
              url: s.url,
              qualityHint: s.qualityHint || '',
              sourceName: s.sourceName || '',
              userAgent: s.userAgent || null,
              referer: s.referer || null,
              geoBlockedHint: Boolean(s.geoBlockedHint)
            });
          }
        }
        store.channelsByCountry[code] = aggregateChannels(flat, code, favSet, store.serverMemory, store.watchHistory, nextHp);
      }
    }
    saveStore();
    return store.settings;
  });

  ipcMain.handle('channels:list', (_e, { countryCode, category, query }) => getChannelsForCountry(countryCode, category, query));

  ipcMain.handle('countries:setEnabled', (_e, codes) => {
    const allowed = new Set((IS_STORE_EDITION ? m3uStoreMod.STORE_COUNTRIES : catalogMod.ALL_COUNTRIES).map((c) => c.code));
    const prev = new Set(store.enabledCountries || []);
    const clean = Array.from(new Set((Array.isArray(codes) ? codes : []).map((c) => String(c || '').toUpperCase()).filter((c) => allowed.has(c))));
    store.enabledCountries = clean;
    saveStore();
    if (!IS_STORE_EDITION) {
      for (const code of clean) {
        if (!prev.has(code) && (!Array.isArray(store.channelsByCountry[code]) || store.channelsByCountry[code].length === 0)) {
          syncCountry(code).catch(() => {});
        }
      }
    }
    return { enabledCountries: store.enabledCountries };
  });

  ipcMain.handle('channels:addCustom', (_e, { name, urls, logoUrl = '', category = 'GENERAL' }) => {
    const cleanName = String(name || '').trim();
    const rawList = Array.isArray(urls) ? urls : String(urls || '').split(/\r?\n/);
    const cleanUrls = rawList.map((u) => String(u || '').trim()).filter((u) => /^https?:\/\//i.test(u));
    if (!cleanName || !cleanUrls.length) throw new Error('Invalid channel name or URL');
    const id = `CUSTOM:${Date.now()}_${Math.random().toString(36).slice(2, 6)}`;
    const servers = cleanUrls.map((u, idx) => ({
      url: u,
      label: `Custom ${idx + 1}`,
      qualityHint: '',
      sourceName: 'Custom',
      geoBlockedHint: false,
      isIranHalfPrice: isIranHalfPriceUrl(u, 'Custom')
    }));
    const ch = {
      id,
      name: cleanName,
      normalizedKey: cleanName.toLowerCase().replace(/[^\p{L}\p{N}]+/gu, ''),
      logoUrl: String(logoUrl || '').trim(),
      countryCode: 'CUSTOM',
      category: String(category || 'GENERAL').toUpperCase(),
      servers,
      isCustom: true
    };
    store.customChannels = [ch, ...(store.customChannels || [])];
    saveStore();
    return getChannelsForCountry('CUSTOM');
  });

  ipcMain.handle('channels:deleteCustom', (_e, channelId) => {
    store.customChannels = (store.customChannels || []).filter((c) => c.id !== channelId);
    store.favorites = (store.favorites || []).filter((fid) => fid !== channelId);
    delete store.watchHistory[channelId];
    delete store.serverMemory[channelId];
    saveStore();
    return getChannelsForCountry('CUSTOM');
  });

  ipcMain.handle('channels:toggleFavorite', (_e, channelId) => {
    const set = new Set(store.favorites || []);
    let nowFav = false;
    if (set.has(channelId)) set.delete(channelId);
    else { set.add(channelId); nowFav = true; }
    store.favorites = Array.from(set);
    saveStore();
    return nowFav;
  });

  ipcMain.handle('channels:recordWatch', (_e, channelId) => {
    store.watchHistory[channelId] = Date.now();
    saveStore();
  });

  ipcMain.handle('channels:saveWorkingServer', (_e, { channelId, serverIndex }) => {
    store.serverMemory[channelId] = serverIndex;
    saveStore();
  });

  ipcMain.handle('playlists:add', async (_e, { name, url }) => {
    const gh = m3uStoreMod.parseGithubUrl(url);
    const targetUrl = gh && gh.kind === 'raw' ? gh.rawUrl : String(url || '').trim();
    const text = await fetchText(targetUrl, {}, 18000);
    const parsed = parseM3u(text, name || (gh?.fileName || 'Custom')).filter((e) => m3uStoreMod.isValidPlayableEntry(e));
    const id = Date.now();
    const code = `PL_${id}`;
    const aggregated = aggregateChannels(parsed, code, new Set(store.favorites || []), store.serverMemory, store.watchHistory);
    store.channelsByCountry[code] = aggregated;
    store.customPlaylists = [{ id, name: name || (gh?.fileName?.replace(/\.m3u8?$/i, '') || 'Custom Playlist'), url: targetUrl, channelCount: aggregated.length }, ...(store.customPlaylists || [])];
    saveStore();
    return { playlists: store.customPlaylists, count: aggregated.length, code };
  });

  ipcMain.handle('playlists:resolveGithub', async (_e, rawUrl) => {
    const parsed = m3uStoreMod.parseGithubUrl(rawUrl);
    if (!parsed) return { kind: 'direct', url: String(rawUrl || '').trim() };
    if (parsed.kind === 'raw') {
      return { kind: 'raw', url: parsed.rawUrl, name: String(parsed.fileName || 'GitHub Playlist').replace(/\.m3u8?$/i, '') };
    }
    const baseApi = `https://api.github.com/repos/${parsed.owner}/${parsed.repo}/contents`;
    const refQ = parsed.branch ? `?ref=${encodeURIComponent(parsed.branch)}` : '';
    const dirs = parsed.dir ? [parsed.dir] : ['', 'playlists', 'streams'];
    const files = [];
    const seen = new Set();
    for (const d of dirs) {
      const apiUrl = `${baseApi}${d ? '/' + d : ''}${refQ}`;
      const json = await fetchJsonSafe(apiUrl, { Accept: 'application/vnd.github+json', 'User-Agent': 'TvEasy-M3U-Resolver' });
      if (Array.isArray(json)) {
        for (const item of json) {
          if (item && item.type === 'file' && /\.m3u8?$/i.test(item.name) && item.download_url && !seen.has(item.download_url)) {
            seen.add(item.download_url);
            files.push({ name: item.name.replace(/\.m3u8?$/i, ''), url: item.download_url });
          }
        }
      }
      if (files.length && parsed.dir) break;
    }
    return { kind: 'repo', repoName: `${parsed.owner}/${parsed.repo}`, files };
  });

  ipcMain.handle('playlists:importFile', async () => {
    const result = await dialog.showOpenDialog(mainWindow, {
      title: 'Import M3U Playlist',
      properties: ['openFile'],
      filters: [{ name: 'M3U Playlists', extensions: ['m3u', 'm3u8'] }]
    });
    if (result.canceled || !result.filePaths.length) return { canceled: true };
    const filePath = result.filePaths[0];
    const baseName = path.basename(filePath, path.extname(filePath)) || 'Local Playlist';
    const text = fs.readFileSync(filePath, 'utf8');
    const parsed = parseM3u(text, baseName);
    const id = Date.now();
    const code = `PL_${id}`;
    const aggregated = aggregateChannels(parsed, code, new Set(store.favorites || []), store.serverMemory, store.watchHistory);
    store.channelsByCountry[code] = aggregated;
    store.customPlaylists = [{ id, name: baseName, url: path.basename(filePath), channelCount: aggregated.length }, ...(store.customPlaylists || [])];
    saveStore();
    return { canceled: false, playlists: store.customPlaylists, count: aggregated.length, name: baseName, code };
  });

  ipcMain.handle('playlists:delete', (_e, id) => {
    store.customPlaylists = (store.customPlaylists || []).filter((p) => p.id !== id);
    delete store.channelsByCountry[`PL_${id}`];
    saveStore();
    return store.customPlaylists;
  });

  ipcMain.handle('media:openLocalFile', async () => {
    const result = await dialog.showOpenDialog(mainWindow, {
      title: 'Open Local Video',
      properties: ['openFile'],
      filters: [{ name: 'Video Files', extensions: ['mp4', 'mkv', 'webm', 'mov', 'm4v', 'ts', 'm3u8'] }]
    });
    if (result.canceled || !result.filePaths.length) return { canceled: true };
    const filePath = result.filePaths[0];
    return {
      canceled: false,
      filePath,
      fileUrl: pathToFileURL(filePath).href,
      title: path.basename(filePath)
    };
  });

  ipcMain.handle('player:setStreamHeaders', (_e, { url, referer, userAgent }) => {
    if (!url) {
      activeStreamHeaderRule = null;
      return;
    }
    try {
      activeStreamHeaderRule = {
        host: new URL(url).hostname.toLowerCase(),
        referer: referer || '',
        userAgent: userAgent || store.settings.userAgent || DEFAULT_UA
      };
    } catch (_) {
      activeStreamHeaderRule = null;
    }
  });

  ipcMain.handle('clipboard:write', (_e, text) => {
    clipboard.writeText(String(text || ''));
    return true;
  });

  ipcMain.handle('shell:openExternal', (_e, url) => {
    if (/^https?:\/\//i.test(String(url || ''))) shell.openExternal(url);
  });

  // Non-store (GitHub Desktop Edition) handlers only
  if (IS_STORE_EDITION) return;

  ipcMain.handle('channels:sync', async (_e, code) => {
    const count = await syncCountry(code);
    return { count, channels: getChannelsForCountry(code) };
  });

  ipcMain.handle('channels:syncKids', async () => {
    const starters = loadStarterEntriesByCountry().KIDS || [];
    const collected = [...starters];
    for (const url of portalMod.KIDS_M3U_URLS) {
      try {
        const text = await fetchText(url, {}, 18000);
        const parsed = parseM3u(text, 'Community')
          .filter((e) => m3uStoreMod.isValidPlayableEntry(e) && /^https:\/\//i.test(e.url))
          .map((e) => ({ ...e, groupTitle: 'Kids' }));
        collected.push(...parsed.slice(0, 80));
      } catch (_) {}
    }
    if (collected.length) {
      store.channelsByCountry.KIDS = aggregateChannels(
        collected,
        'KIDS',
        new Set(store.favorites || []),
        store.serverMemory,
        store.watchHistory,
        Boolean(store.settings.preferIranHalfPrice)
      ).slice(0, 60);
      store.lastSyncedAt.KIDS = Date.now();
      saveStore();
    }
    const list = getChannelsForCountry('KIDS_ALL');
    return { count: list.length, channels: list };
  });

  ipcMain.handle('sports:schedule', (_e, opts) => sportsScheduleMod.fetchSportsSchedule(opts || {}));
  ipcMain.handle('sports:iranLive', (_e, opts) => sportsScheduleMod.fetchIranLiveSports(opts || {}));
  ipcMain.handle('anime:kitsu', (_e, params) => sportsScheduleMod.fetchKitsuAnime(params || {}));

  ipcMain.handle('bookmarks:add', (_e, { name, url }) => {
    const cleanUrl = /^https?:\/\//i.test(url) ? url : `https://${url}`;
    store.bookmarks = [...(store.bookmarks || []), { id: Date.now(), name, url: cleanUrl }];
    saveStore();
    return store.bookmarks;
  });

  ipcMain.handle('bookmarks:delete', (_e, id) => {
    store.bookmarks = (store.bookmarks || []).filter((b) => b.id !== id);
    saveStore();
    return store.bookmarks;
  });

  ipcMain.handle('portal:resetBlocked', () => {
    portalBlockedCount = 0;
    lastSentBlockedCount = 0;
    lastDetectedStreamUrl = '';
    if (blockedCountTimer) {
      clearTimeout(blockedCountTimer);
      blockedCountTimer = null;
    }
    return 0;
  });

  ipcMain.handle('portal:cancelResolveSilent', () => {
    if (silentResolveSession) {
      silentResolveSession.cancelled = true;
      if (typeof silentResolveSession.cleanup === 'function') silentResolveSession.cleanup();
      silentResolveSession = null;
    }
    return true;
  });

  ipcMain.handle('portal:resolveStreamSilent', async (_e, { urls = [], referer = '' } = {}) => {
    const cleanUrls = (Array.isArray(urls) ? urls : []).filter((u) => /^https?:\/\//i.test(String(u || '')));
    if (!cleanUrls.length) return { ok: false, reason: 'No servers' };
    if (silentResolveSession && typeof silentResolveSession.cleanup === 'function') {
      silentResolveSession.cleanup();
    }
    const token = { cancelled: false, win: null, onStream: null, cleanup: null };
    silentResolveSession = token;
    const win = new BrowserWindow({
      show: false,
      width: 960,
      height: 540,
      webPreferences: {
        partition: 'persist:portal',
        contextIsolation: true,
        nodeIntegration: false,
        sandbox: true,
        autoplayPolicy: 'no-user-gesture-required'
      }
    });
    token.win = win;
    win.webContents.setAudioMuted(true);
    let destroyed = false;
    token.cleanup = () => {
      if (destroyed) return;
      destroyed = true;
      try { if (!win.isDestroyed()) win.destroy(); } catch (_) {}
    };

    try {
      const limit = Math.min(cleanUrls.length, 6);
      for (let i = 0; i < limit; i++) {
        if (token.cancelled) return { ok: false, cancelled: true };
        const target = cleanUrls[i];
        sendToRenderer('portal:resolveProgress', { index: i + 1, total: limit, url: target });
        const found = await new Promise((resolve) => {
          let settled = false;
          const finish = (val) => {
            if (settled) return;
            settled = true;
            clearTimeout(timer);
            token.onStream = null;
            resolve(val);
          };
          const timer = setTimeout(() => finish(null), 8000);
          token.onStream = (payload) => {
            if (payload && payload.url && portalMod.StreamSniffer.isStreamUrl(payload.url)) {
              finish(payload);
            }
          };
          win.loadURL(target, { httpReferrer: referer || DEFAULT_SWEETFOX }).catch(() => finish(null));
        });
        if (token.cancelled) return { ok: false, cancelled: true };
        if (found && found.url) {
          return { ok: true, stream: found };
        }
      }
      return { ok: false, reason: 'No direct stream detected' };
    } finally {
      token.cleanup();
      if (silentResolveSession === token) silentResolveSession = null;
    }
  });

  ipcMain.handle('channels:cancelDiscover', () => {
    if (activeDiscoverRun) {
      activeDiscoverRun.cancelled = true;
      activeDiscoverRun.controllers.forEach((c) => { try { c.abort(); } catch (_) {} });
    }
    return true;
  });

  ipcMain.handle('channels:discoverServers', async (_e, { channelId, channelName, countryCode, existingUrls = [] } = {}) => {
    if (activeDiscoverRun) activeDiscoverRun.cancelled = true;
    const run = { cancelled: false, controllers: [] };
    activeDiscoverRun = run;

    const existingSet = new Set((existingUrls || []).map((u) => String(u || '').trim()));
    const targetNameNorm = String(channelName || '').toLowerCase().replace(/[^a-z0-9\u0600-\u06ff]+/g, '');
    const tokens = String(channelName || '').toLowerCase().split(/[^a-z0-9\u0600-\u06ff]+/i).filter((t) => t.length >= 2);
    const countryObj = catalogMod.ALL_COUNTRIES.find((c) => c.code === String(countryCode || '').toUpperCase());
    const sportsObj = catalogMod.ALL_COUNTRIES.find((c) => c.code === 'SPORTS');
    const playlistUrls = Array.from(new Set([
      ...((countryObj && countryObj.playlistUrls) || []),
      ...((sportsObj && sportsObj.playlistUrls) || []).slice(0, 3)
    ])).slice(0, 8);

    const candidates = [];
    const seen = new Set(existingSet);
    const emit = (msg, found = 0, tested = 0, total = 0) => sendToRenderer('channels:discoverProgress', { msg, found, tested, total });

    try {
      emit(`Searching playlists for ${channelName}...`);
      for (const plUrl of playlistUrls) {
        if (run.cancelled) return { ok: false, cancelled: true, addedServers: [] };
        try {
          const text = await fetchText(plUrl, {}, 7000);
          const entries = parseM3u(text, 'Auto');
          for (const ent of entries) {
            if (!ent.url || seen.has(ent.url) || !/^https?:\/\//i.test(ent.url)) continue;
            const enNorm = String(ent.name || '').toLowerCase().replace(/[^a-z0-9\u0600-\u06ff]+/g, '');
            const matched = (targetNameNorm.length >= 3 && (enNorm.includes(targetNameNorm) || targetNameNorm.includes(enNorm))) ||
              (tokens.length >= 2 && tokens.every((tk) => enNorm.includes(tk)));
            if (matched) {
              seen.add(ent.url);
              candidates.push(ent);
              if (candidates.length >= 12) break;
            }
          }
        } catch (_) {}
        if (candidates.length >= 12) break;
      }

      if (!candidates.length) {
        return { ok: false, cancelled: run.cancelled, addedServers: [], reason: 'No new mirrors found' };
      }

      const working = [];
      let tested = 0;
      const probe = async (cand) => {
        if (run.cancelled) return false;
        const ctrl = new AbortController();
        run.controllers.push(ctrl);
        const timer = setTimeout(() => ctrl.abort(), 3500);
        try {
          const r = await fetch(cand.url, { headers: { 'User-Agent': store.settings.userAgent || DEFAULT_UA }, signal: ctrl.signal });
          if (!r.ok && r.status !== 206) return false;
          const ct = String(r.headers.get('content-type') || '').toLowerCase();
          if (ct.includes('mpegurl') || ct.includes('video/')) return true;
          if (r.body && typeof r.body.getReader === 'function') {
            const reader = r.body.getReader();
            const chunk = await reader.read();
            reader.cancel().catch(() => {});
            const txt = chunk && chunk.value ? Buffer.from(chunk.value).toString('utf8').slice(0, 200) : '';
            return /#EXTM3U/i.test(txt);
          }
          return false;
        } catch (_) {
          return false;
        } finally {
          clearTimeout(timer);
          tested++;
          emit(`Testing mirrors (${tested}/${candidates.length})...`, working.length, tested, candidates.length);
        }
      };

      for (let i = 0; i < candidates.length; i += 4) {
        if (run.cancelled) break;
        const batch = candidates.slice(i, i + 4);
        const results = await Promise.all(batch.map(async (c) => (await probe(c)) ? c : null));
        for (const okEntry of results) {
          if (okEntry) {
            working.push({
              url: okEntry.url,
              label: `Auto ${working.length + 1} (${okEntry.sourceName || 'Mirror'})`,
              qualityHint: okEntry.qualityHint || '',
              sourceName: okEntry.sourceName || 'Auto',
              geoBlockedHint: false,
              isIranHalfPrice: isIranHalfPriceUrl(okEntry.url, okEntry.sourceName || '')
            });
          }
        }
        if (working.length >= 2) break;
      }

      if (working.length && channelId) {
        for (const [, list] of Object.entries(store.channelsByCountry || {})) {
          const ch = (list || []).find((c) => c.id === channelId);
          if (ch) {
            const cur = new Set((ch.servers || []).map((s) => s.url));
            const toAdd = working.filter((s) => !cur.has(s.url));
            if (toAdd.length) {
              ch.servers = [...(ch.servers || []), ...toAdd].slice(0, 15);
              saveStore();
              return { ok: true, cancelled: run.cancelled, addedServers: toAdd, channel: hydrateChannels([ch])[0] };
            }
          }
        }
      }
      return { ok: working.length > 0, cancelled: run.cancelled, addedServers: working };
    } finally {
      if (activeDiscoverRun === run) activeDiscoverRun = null;
    }
  });

  ipcMain.handle('ppv:fetch', async (_e, opts) => {
    const force = Boolean(opts && opts.force);
    if (!force && ppvEventsCache.data && Date.now() - ppvEventsCache.ts < SHORT_CACHE_TTL_MS) {
      return ppvEventsCache.data;
    }
    const ref = store.settings.ppvUrl || DEFAULT_PPV;
    for (const url of portalMod.PPV_API_ENDPOINTS) {
      try {
        const text = await fetchText(url, { Referer: ref, Accept: 'application/json' }, 6500);
        const events = portalMod.parsePpvStreamsJson(JSON.parse(text));
        if (events.length > 0) {
          ppvEventsCache = { ts: Date.now(), data: events };
          return events;
        }
      } catch (_) {}
    }
    throw new Error('Could not load live matches');
  });

  ipcMain.handle('sweetfox:catalog', async (_e, { mediaFilter = 'all', genreId = null, page = 1 } = {}) => {
    const base = (store.settings.sweetfoxUrl || DEFAULT_SWEETFOX).replace(/\/+$/, '');
    const headers = { Referer: `${base}/` };
    const p = Math.max(1, Number(page) || 1);
    const gid = genreId ? Number(genreId) : null;
    const filter = String(mediaFilter || 'all').toLowerCase();

    if (filter === 'movie') {
      const g = gid ? `&with_genres=${gid}` : '';
      const json = await fetchJsonSafe(`${base}/tmdb/discover/movie?language=en-US&sort_by=popularity.desc&page=${p}${g}`, headers);
      return portalMod.parseTmdbResultsJson(json).map((x) => ({ ...x, mediaType: 'movie', type: 'Movie' }));
    }
    if (filter === 'tv') {
      const g = gid ? `&with_genres=${portalMod.mapGenreForTv(gid)}` : '';
      const json = await fetchJsonSafe(`${base}/tmdb/discover/tv?language=en-US&sort_by=popularity.desc&page=${p}${g}`, headers);
      return portalMod.parseTmdbResultsJson(json).map((x) => ({ ...x, mediaType: 'tv', type: 'Series' }));
    }

    const [moviesJson, seriesJson] = await Promise.all([
      gid
        ? fetchJsonSafe(`${base}/tmdb/discover/movie?language=en-US&sort_by=popularity.desc&page=${p}&with_genres=${gid}`, headers)
        : fetchJsonSafe(`${base}/tmdb/trending/all/week?language=en-US&page=${p}`, headers),
      fetchJsonSafe(`${base}/tmdb/discover/tv?language=en-US&sort_by=popularity.desc&page=${p}${gid ? `&with_genres=${portalMod.mapGenreForTv(gid)}` : ''}`, headers)
    ]);

    const movies = portalMod.parseTmdbResultsJson(moviesJson).map((x) => gid ? { ...x, mediaType: 'movie', type: 'Movie' } : x);
    const series = portalMod.parseTmdbResultsJson(seriesJson).map((x) => ({ ...x, mediaType: 'tv', type: 'Series' }));
    const combined = portalMod.interleaveAndDedupe(movies, series);
    if (combined.length > 0 || p > 1) return combined;

    const js = await fetchText(`${base}/catalog.js`, headers, 14000);
    return portalMod.parseCatalogJs(js);
  });

  ipcMain.handle('sweetfox:search', async (_e, payload) => {
    const query = typeof payload === 'string' ? payload : String(payload?.query || '');
    const page = Math.max(1, Number(typeof payload === 'object' ? payload?.page : 1) || 1);
    const base = (store.settings.sweetfoxUrl || DEFAULT_SWEETFOX).replace(/\/+$/, '');
    const text = await fetchText(`${base}/tmdb/search/multi?language=en-US&query=${encodeURIComponent(query)}&page=${page}`, { Referer: `${base}/`, Accept: 'application/json' }, 14000);
    return portalMod.parseTmdbResultsJson(JSON.parse(text));
  });

  ipcMain.handle('sweetfox:seasons', async (_e, tmdbId) => {
    const base = (store.settings.sweetfoxUrl || DEFAULT_SWEETFOX).replace(/\/+$/, '');
    const text = await fetchText(`${base}/tmdb/tv/${tmdbId}?language=en-US`, { Referer: `${base}/`, Accept: 'application/json' }, 14000);
    return portalMod.parseTvSeasonsJson(JSON.parse(text));
  });

  ipcMain.handle('sweetfox:servers', (_e, payload) => portalMod.buildSweetFoxServers(payload.mediaType, payload.tmdbId, payload.season, payload.episode));

  async function fetchSweetFoxFiltered({ mediaFilter = 'all', genreId = null, page = 1 } = {}) {
    const base = (store.settings.sweetfoxUrl || DEFAULT_SWEETFOX).replace(/\/+$/, '');
    const headers = { Referer: `${base}/` };
    const p = Math.max(1, Number(page) || 1);
    const gid = genreId ? Number(genreId) : null;
    const filter = String(mediaFilter || 'all').toLowerCase();
    if (filter === 'iranian' || filter === 'dubbed') return [];
    if (filter === 'movie') {
      const g = gid ? `&with_genres=${gid}` : '';
      const json = await fetchJsonSafe(`${base}/tmdb/discover/movie?language=en-US&sort_by=popularity.desc&page=${p}${g}`, headers);
      return portalMod.parseTmdbResultsJson(json).map((x) => ({ ...x, mediaType: 'movie', type: 'Movie', titleEn: x.title, source: 'sweetfox' }));
    }
    if (filter === 'tv') {
      const g = gid ? `&with_genres=${portalMod.mapGenreForTv(gid)}` : '';
      const json = await fetchJsonSafe(`${base}/tmdb/discover/tv?language=en-US&sort_by=popularity.desc&page=${p}${g}`, headers);
      return portalMod.parseTmdbResultsJson(json).map((x) => ({ ...x, mediaType: 'tv', type: 'Series', titleEn: x.title, source: 'sweetfox' }));
    }
    const [moviesJson, seriesJson] = await Promise.all([
      gid
        ? fetchJsonSafe(`${base}/tmdb/discover/movie?language=en-US&sort_by=popularity.desc&page=${p}&with_genres=${gid}`, headers)
        : fetchJsonSafe(`${base}/tmdb/trending/all/week?language=en-US&page=${p}`, headers),
      fetchJsonSafe(`${base}/tmdb/discover/tv?language=en-US&sort_by=popularity.desc&page=${p}${gid ? `&with_genres=${portalMod.mapGenreForTv(gid)}` : ''}`, headers)
    ]);
    const movies = portalMod.parseTmdbResultsJson(moviesJson).map((x) => (gid ? { ...x, mediaType: 'movie', type: 'Movie' } : x));
    const series = portalMod.parseTmdbResultsJson(seriesJson).map((x) => ({ ...x, mediaType: 'tv', type: 'Series' }));
    return portalMod.interleaveAndDedupe(movies, series).map((x) => ({ ...x, titleEn: x.title, source: 'sweetfox' }));
  }

  ipcMain.handle('movies:catalog', (_e, params) => fetchMoviesCatalogCached(params || {}));
  ipcMain.handle('movies:showcase', (_e, opts) => fetchMoviesShowcaseCached(opts || {}));
  ipcMain.handle('cartoons:showcase', (_e, opts) => fetchCartoonsShowcaseCached(opts || {}));

  ipcMain.handle('movies:search', async (_e, payload) => {
    const query = typeof payload === 'string' ? payload : String(payload?.query || '');
    const page = Math.max(1, Number(typeof payload === 'object' ? payload?.page : 1) || 1);
    const base = (store.settings.sweetfoxUrl || DEFAULT_SWEETFOX).replace(/\/+$/, '');
    const [mlItems, sfItems] = await Promise.all([
      movielandMod.searchMovieLand({ query, page, pageSize: 18 }).catch(() => []),
      fetchJsonSafe(`${base}/tmdb/search/multi?language=en-US&query=${encodeURIComponent(query)}&page=${page}`, { Referer: `${base}/` })
        .then((j) => portalMod.parseTmdbResultsJson(j).map((x) => ({ ...x, titleEn: x.title, source: 'sweetfox' })))
        .catch(() => [])
    ]);
    const merged = movielandMod.mergeAndDedupeMedia(sfItems, mlItems);
    await enrichMissingPostersFromTmdb(merged, 30);
    return merged;
  });

  ipcMain.handle('movieland:movieStream', (_e, uid) => movielandMod.fetchMovieLandMovieStream(uid));
  ipcMain.handle('movieland:seriesSeasons', (_e, slug) => movielandMod.fetchMovieLandSeriesSeasons(slug));
  ipcMain.handle('movieland:episodeStream', (_e, uid) => movielandMod.fetchMovieLandEpisodeStream(uid));
  ipcMain.handle('movieland:findMatch', (_e, payload) => movielandMod.findMovieLandMatch(payload || {}));

  ipcMain.handle('downloads:list', () => downloader.list());
  ipcMain.handle('downloads:start', (_e, req) => downloader.startDownload(req));
  ipcMain.handle('downloads:cancel', (_e, id) => {
    const extItem = activeExternalDownloads.get(id);
    if (extItem) {
      extItem.cancel();
      activeExternalDownloads.delete(id);
    }
    downloader.cancel(id);
    return downloader.list();
  });
  ipcMain.handle('downloads:remove', (_e, { id, deleteFile }) => {
    downloader.remove(id, deleteFile !== false);
    return downloader.list();
  });
  ipcMain.handle('downloads:showInFolder', (_e, filePath) => {
    if (filePath && fs.existsSync(filePath)) shell.showItemInFolder(filePath);
    else shell.openPath(downloader.downloadsDir);
  });
  ipcMain.handle('downloads:openDir', () => shell.openPath(downloader.downloadsDir));
  ipcMain.handle('downloads:chooseFolder', async () => {
    const result = await dialog.showOpenDialog(mainWindow, {
      properties: ['openDirectory', 'createDirectory'],
      defaultPath: downloader.downloadsDir
    });
    if (result.canceled || !result.filePaths.length) return downloader.downloadsDir;
    const chosen = downloader.setDownloadsDir(result.filePaths[0]);
    store.settings.downloadsDir = chosen;
    saveStore();
    return chosen;
  });
  ipcMain.handle('downloads:detectManagers', () => detectDownloadManagers());
  ipcMain.handle('downloads:sendToManager', (_e, { managerId, url }) => {
    const managers = detectDownloadManagers();
    const mgr = managers.find((m) => m.id === managerId);
    clipboard.writeText(String(url || ''));
    if (mgr && mgr.id === 'idm') {
      spawn(mgr.exePath, ['/d', url, '/p', downloader.downloadsDir], { detached: true, stdio: 'ignore' }).unref();
      return { ok: true, used: mgr.name };
    }
    if (mgr && mgr.id === 'fdm') {
      spawn(mgr.exePath, [url], { detached: true, stdio: 'ignore' }).unref();
      return { ok: true, used: mgr.name };
    }
    if (/^https?:\/\//i.test(String(url || ''))) shell.openExternal(url);
    return { ok: true, used: 'Browser' };
  });

  ipcMain.handle('update:check', async () => {
    const text = await fetchText(GITHUB_LATEST_URL, { Accept: 'application/vnd.github+json', 'User-Agent': 'TvEasy-Windows-Updater' }, 12000);
    const json = JSON.parse(text);
    const asset = portalMod.selectWindowsReleaseAsset(json.assets);
    const hasUpdate = portalMod.isNewerVersion(json.tag_name, APP_VERSION);
    const body = json.body || '';
    return {
      hasUpdate,
      tagName: json.tag_name,
      notes: body,
      parsedNotes: {
        fa: releaseNotesMod.parseReleaseNotesBlocks(body, 'fa'),
        en: releaseNotesMod.parseReleaseNotesBlocks(body, 'en')
      },
      htmlUrl: json.html_url || 'https://github.com/arshiatxd/TVZ---TvEasy/releases',
      asset
    };
  });
}

app.on('web-contents-created', (_event, contents) => {
  if (contents.getType() === 'webview') {
    contents.setWindowOpenHandler(() => ({ action: 'deny' }));
  }
});

if (process.platform === 'win32') {
  app.setAppUserModelId(IS_STORE_EDITION ? 'Arshiadxt.TvEasy' : 'com.tveasy.desktop');
}

app.whenReady().then(() => {
  loadStore();
  if (!IS_STORE_EDITION && downloaderMod) {
    const initialDownloadsDir = store.settings.downloadsDir && fs.existsSync(store.settings.downloadsDir)
      ? store.settings.downloadsDir
      : path.join(app.getPath('downloads'), 'TvEasy');
    downloader = new downloaderMod.DownloadManagerService({
      downloadsDir: initialDownloadsDir,
      historyFile: path.join(app.getPath('userData'), 'downloads.json'),
      onUpdate: (items) => sendToRenderer('downloads:updated', items)
    });
  }
  configureSessions();
  registerIpc();
  createWindow();
  prefetchNonStoreCaches();

  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') app.quit();
});
