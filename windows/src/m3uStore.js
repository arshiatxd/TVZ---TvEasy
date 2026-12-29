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

function isValidPlayableEntry(entry) {
  if (!entry || !entry.url) return false;
  const u = String(entry.url).trim();
  if (!/^https?:\/\//i.test(u)) return false;
  const lower = u.toLowerCase();
  if (/\.(jpg|jpeg|png|webp|gif|svg|ico|pdf|zip|exe|apk)(\?|$)/i.test(lower)) return false;
  if (lower.includes('example.com/placeholder') || lower.includes('localhost:0')) return false;
  return true;
}

function parseGithubUrl(rawUrl) {
  const input = String(rawUrl || '').trim();
  if (!input) return null;
  let u;
  try {
    u = new URL(input);
  } catch (_) {
    return null;
  }
  const host = u.hostname.toLowerCase();
  if (host === 'raw.githubusercontent.com') {
    return { kind: 'raw', rawUrl: u.toString(), fileName: pathBase(u.pathname) };
  }
  if (host !== 'github.com' && host !== 'www.github.com') {
    return null;
  }
  const parts = u.pathname.replace(/^\/+|\/+$/g, '').split('/').filter(Boolean);
  if (parts.length < 2) return null;
  const owner = parts[0];
  const repo = parts[1].replace(/\.git$/i, '');

  // https://github.com/<owner>/<repo>/blob/<branch>/<path...>
  if (parts.length >= 4 && (parts[2] === 'blob' || parts[2] === 'raw')) {
    const branch = parts[3];
    const filePath = parts.slice(4).join('/');
    if (!filePath) return null;
    return {
      kind: 'raw',
      owner,
      repo,
      branch,
      filePath,
      rawUrl: `https://raw.githubusercontent.com/${owner}/${repo}/${branch}/${filePath}`,
      fileName: pathBase(filePath)
    };
  }

  // https://github.com/<owner>/<repo>/tree/<branch>/<dir...>
  if (parts.length >= 4 && parts[2] === 'tree') {
    const branch = parts[3];
    const dir = parts.slice(4).join('/');
    const apiBase = `https://api.github.com/repos/${owner}/${repo}/contents`;
    return {
      kind: 'repo',
      owner,
      repo,
      branch,
      dir,
      apiUrl: `${apiBase}${dir ? '/' + dir : ''}?ref=${encodeURIComponent(branch)}`
    };
  }

  // https://github.com/<owner>/<repo>
  return {
    kind: 'repo',
    owner,
    repo,
    branch: '',
    dir: '',
    apiUrl: `https://api.github.com/repos/${owner}/${repo}/contents`
  };
}

function pathBase(p) {
  const segs = String(p || '').split('/').filter(Boolean);
  return segs.length ? decodeURIComponent(segs[segs.length - 1]) : 'playlist.m3u';
}

const STORE_COUNTRIES = [
  { code: 'IR_SAT', nameEn: 'Iran (Satellite)', nameFa: 'ماهواره ایران', flag: 'IR_SAT', pinned: true },
  { code: 'IR', nameEn: 'Iran (National)', nameFa: 'ایران (ملی)', flag: 'IR', pinned: true },
  { code: 'TR', nameEn: 'Turkey', nameFa: 'ترکیه', flag: 'TR', pinned: true },
  { code: 'US', nameEn: 'USA', nameFa: 'آمریکا', flag: 'US', pinned: true },
  { code: 'UK', nameEn: 'UK', nameFa: 'انگلیس', flag: 'UK', pinned: true },
  { code: 'DE', nameEn: 'Germany', nameFa: 'آلمان', flag: 'DE', pinned: true },
  { code: 'FR', nameEn: 'France', nameFa: 'فرانسه', flag: 'FR', pinned: true },
  { code: 'AE', nameEn: 'UAE', nameFa: 'امارات', flag: 'AE', pinned: true },
  { code: 'ES', nameEn: 'Spain', nameFa: 'اسپانیا', flag: 'ES', pinned: true },
  { code: 'IT', nameEn: 'Italy', nameFa: 'ایتالیا', flag: 'IT', pinned: true },
  { code: 'RU', nameEn: 'Russia', nameFa: 'روسیه', flag: 'RU', pinned: true },
  { code: 'NL', nameEn: 'Netherlands', nameFa: 'هلند', flag: 'NL', pinned: true },
  { code: 'CA', nameEn: 'Canada', nameFa: 'کانادا', flag: 'CA', pinned: true },
  { code: 'AU', nameEn: 'Australia', nameFa: 'استرالیا', flag: 'AU', pinned: false },
  { code: 'BR', nameEn: 'Brazil', nameFa: 'برزیل', flag: 'BR', pinned: false },
  { code: 'AR', nameEn: 'Argentina', nameFa: 'آرژانتین', flag: 'AR', pinned: false },
  { code: 'IN', nameEn: 'India', nameFa: 'هند', flag: 'IN', pinned: false },
  { code: 'JP', nameEn: 'Japan', nameFa: 'ژاپن', flag: 'JP', pinned: false },
  { code: 'KR', nameEn: 'South Korea', nameFa: 'کره جنوبی', flag: 'KR', pinned: false },
  { code: 'SA', nameEn: 'Saudi Arabia', nameFa: 'عربستان', flag: 'SA', pinned: true },
  { code: 'IQ', nameEn: 'Iraq', nameFa: 'عراق', flag: 'IQ', pinned: true },
  { code: 'AF', nameEn: 'Afghanistan', nameFa: 'افغانستان', flag: 'AF', pinned: true },
  { code: 'AZ', nameEn: 'Azerbaijan', nameFa: 'آذربایجان', flag: 'AZ', pinned: true },
  { code: 'SE', nameEn: 'Sweden', nameFa: 'سوئد', flag: 'SE', pinned: false },
  { code: 'CH', nameEn: 'Switzerland', nameFa: 'سوئیس', flag: 'CH', pinned: false },
  { code: 'PL', nameEn: 'Poland', nameFa: 'لهستان', flag: 'PL', pinned: false },
  { code: 'GR', nameEn: 'Greece', nameFa: 'یونان', flag: 'GR', pinned: false },
  { code: 'PT', nameEn: 'Portugal', nameFa: 'پرتغال', flag: 'PT', pinned: false }
];

const STORE_PINNED_CODES = STORE_COUNTRIES.filter((c) => c.pinned).map((c) => c.code);

module.exports = {
  STORE_COUNTRIES,
  STORE_PINNED_CODES,
  parseM3u,
  classifyCategory,
  aggregateChannels,
  isValidPlayableEntry,
  parseGithubUrl
};
