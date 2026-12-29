'use strict';

const MAX_SERVERS_PER_CHANNEL = 15;

function classifyCategory(groupTitle, name) {
  const g = String(groupTitle || '').toLowerCase();
  const n = String(name || '').toLowerCase();
  if (/sport|soccer|football|basket|tennis|racing|f1|mma|ufc|box|wrestl|cricket|golf/.test(`${g} ${n}`)) return 'SPORTS';
  if (/kid|cartoon|anim|child|junior|family/.test(`${g} ${n}`)) return 'KIDS';
  if (/movie|film|cinema|series|drama|show/.test(`${g} ${n}`)) return 'MOVIES';
  if (/news|info|business|finance/.test(`${g} ${n}`)) return 'NEWS';
  if (/music|mtv|hit|radio|concert|audio/.test(`${g} ${n}`)) return 'MUSIC';
  if (/doc|nature|science|history|travel|edu/.test(`${g} ${n}`)) return 'DOCUMENTARY';
  if (/entertain|comedy|lifestyle|culture/.test(`${g} ${n}`)) return 'ENTERTAINMENT';
  return 'GENERAL';
}

function parseAttr(line, attr) {
  const re = new RegExp(`${attr}="([^"]*)"`, 'i');
  const m = re.exec(line);
  return m ? m[1].trim() : '';
}

function parseM3u(text, sourceName = 'Playlist') {
  const lines = String(text || '').replace(/\r\n/g, '\n').replace(/\r/g, '\n').split('\n');
  const entries = [];
  let pending = null;

  for (const raw of lines) {
    const line = raw.trim();
    if (!line) continue;

    if (line.toUpperCase().startsWith('#EXTINF:')) {
      const commaIdx = line.lastIndexOf(',');
      const displayName = commaIdx >= 0 ? line.slice(commaIdx + 1).trim() : 'Channel';
      pending = {
        tvgId: parseAttr(line, 'tvg-id'),
        name: displayName || 'Channel',
        logoUrl: parseAttr(line, 'tvg-logo'),
        groupTitle: parseAttr(line, 'group-title') || 'General',
        sourceName,
        userAgent: parseAttr(line, 'user-agent') || null,
        referer: parseAttr(line, 'http-referrer') || null
      };
      continue;
    }

    if (line.startsWith('#EXTVLCOPT:') && pending) {
      const opt = line.slice('#EXTVLCOPT:'.length).trim();
      const lower = opt.toLowerCase();
      if (lower.startsWith('http-user-agent=')) pending.userAgent = opt.slice('http-user-agent='.length).trim();
      if (lower.startsWith('http-referrer=')) pending.referer = opt.slice('http-referrer='.length).trim();
      continue;
    }

    if (line.startsWith('#')) continue;
    if (/^https?:\/\//i.test(line)) {
      const info = pending || {
        tvgId: '',
        name: line.split('/').pop()?.split('?')[0] || 'Stream',
        logoUrl: '',
        groupTitle: 'General',
        sourceName,
        userAgent: null,
        referer: null
      };
      entries.push({ ...info, url: line });
      pending = null;
    }
  }
  return entries;
}

function normalizeKey(tvgId, name) {
  const raw = String(tvgId || name || 'stream').toLowerCase();
  return raw.replace(/[^\p{L}\p{N}]+/gu, '').slice(0, 64) || 'stream';
}

function aggregateChannels(entries, countryCode = 'CUSTOM', favSet = new Set(), serverMemory = {}, watchHistory = {}) {
  const map = new Map();
  for (const e of entries || []) {
    if (!e || !/^https?:\/\//i.test(String(e.url || ''))) continue;
    const key = normalizeKey(e.tvgId, e.name);
    const id = `${countryCode}:${key}`;
    if (!map.has(id)) {
      map.set(id, {
        id,
        name: String(e.name || 'Stream').trim(),
        normalizedKey: key,
        logoUrl: String(e.logoUrl || '').trim(),
        countryCode,
        category: classifyCategory(e.groupTitle, e.name),
        servers: [],
        seenUrls: new Set(),
        isFavorite: favSet.has(id),
        lastWorkingServerIndex: Number(serverMemory[id] || 0),
        lastWatchedAt: Number(watchHistory[id] || 0)
      });
    }
    const ch = map.get(id);
    if (!ch.logoUrl && e.logoUrl) ch.logoUrl = String(e.logoUrl).trim();
    if (!ch.seenUrls.has(e.url) && ch.servers.length < MAX_SERVERS_PER_CHANNEL) {
      ch.seenUrls.add(e.url);
      ch.servers.push({
        url: e.url,
        label: `S${ch.servers.length + 1}`,
        qualityHint: e.qualityHint || '',
        sourceName: e.sourceName || 'Playlist',
        userAgent: e.userAgent || null,
        referer: e.referer || null,
        geoBlockedHint: false,
        isIranHalfPrice: false
      });
    }
  }

  const out = Array.from(map.values()).map(({ seenUrls, ...rest }) => rest);
  out.sort((a, b) => {
    const favDiff = (b.isFavorite ? 1 : 0) - (a.isFavorite ? 1 : 0);
    if (favDiff !== 0) return favDiff;
    return String(a.name || '').localeCompare(String(b.name || ''));
  });
  return out;
}

module.exports = {
  parseM3u,
  classifyCategory,
  aggregateChannels
};
