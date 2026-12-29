'use strict';

const TRUSTED_PORTAL_HOSTS = new Set([
  'sweetfox.st', 'ppv.st', 'api.ppv.st', 'api.ppv.tj', 'streamer.st',
  'static.ppvservices.st', 'image.tmdb.org', 'player.vidqueen.st',
  'player.vidgold.net', 'embed.vidrift.net', 'player.vidmario.net',
  'vidbolt.pro', 'player.cinezo.live', 'player.vidcine.net', 'vidora.ac',
  'vidlink.pro', 'vidup.to', 'vsembed.ru', 'youtube.com',
  'youtube-nocookie.com', 's.ytimg.com', 'i.ytimg.com', 'cdn.jsdelivr.net',
  'cdnjs.cloudflare.com'
]);

const BLOCKED_HOST_SUFFIXES = new Set([
  'wpnxiswpuyrfn.icu', 'vbcojhroxkoaf.online',
  'popads.net', 'popcash.net', 'propellerads.com', 'propellerclick.com',
  'exoclick.com', 'exosrv.com', 'realsrv.com', 'doubleclick.net',
  'googlesyndication.com', 'googleadservices.com', 'googletagservices.com',
  'adsterra.com', 'effectivegatecpm.com', 'highperformanceformat.com',
  'hilltopads.net', 'clickadu.com', 'juicyads.com', 'mgid.com', 'taboola.com',
  'outbrain.com', 'histats.com', 'mc.yandex.ru', 'adnxs.com', 'pubmatic.com',
  'rtmark.net', 'acscdn.com', 'onclickalgo.com', 'onclickmax.com', 'al5sm.com',
  'a-ads.com', 'tsyndicate.com', 'trafficjunky.com', 'trafficfactory.biz',
  'adform.net', 'adroll.com', 'zedo.com', 'revcontent.com', 'bet365.com',
  '1xbet.com', 'melbet.com', 'monetag.com', 'admaven.com', 'adcash.com',
  'acint.net', 'adtng.com', 'bidgear.com', 'galaksion.com', 'richpush.co',
  'evadav.com', 'pushhouse.net', 'magsrv.com', 'exdynsrv.com', 'twinrdengine.com',
  'dolohen.com', 'clksite.com', 'pemsrv.com', 'adxcore.com', 'popmyads.com',
  'popunder.net', 'clicksor.com', 'adskeeper.com', 'bidvertiser.com', 'adblade.com',
  'betway.com', 'mostbet.com', 'pin-up.bet', 'parimatch.com', 'bc.game',
  'stake.com', 'stripchat.com', 'chaturbate.com', 'bongacams.com', 'cam4.com',
  'livejasmin.com', 'ero-advertising.com', 'plugrush.com', 'trafficstars.com',
  'adspyglass.com', 'onclkds.com', 'profitableratecpm.com'
]);

const BLOCKED_URL_FRAGMENTS = [
  '/popunder', '/popup.js', '/pagead/', 'doubleclick.net/pagead',
  'adsystem.com', 'pushsdk', 'click.php?key=', 'zoneid=',
  '/vast.xml', 'ima3.js', '/adserver', '/clicktrack',
  '/bannerad', '/adscript', 'aclib.runpop', 'pop.js?zone'
];

function extractHost(url) {
  try {
    return new URL(url).hostname.toLowerCase();
  } catch (_) {
    return String(url || '').split('://')[1]?.split('/')[0]?.split(':')[0]?.toLowerCase() || '';
  }
}

function matchesSuffix(rawHost, set) {
  let host = String(rawHost || '').trim().toLowerCase().replace(/^www\./, '');
  while (host) {
    if (set.has(host)) return true;
    const dot = host.indexOf('.');
    if (dot < 0 || dot + 1 >= host.length) break;
    host = host.slice(dot + 1);
  }
  return false;
}

const AdBlockEngine = {
  extractHost,
  isTrustedPortalHost: (host) => matchesSuffix(host, TRUSTED_PORTAL_HOSTS),
  isHostBlocked: (host) => matchesSuffix(host, BLOCKED_HOST_SUFFIXES),
  shouldBlock(url) {
    if (!url) return false;
    const lower = String(url).toLowerCase();
    if (lower.startsWith('intent://') || lower.startsWith('market://') || lower.startsWith('tg://')) return true;
    const host = extractHost(lower);
    if (host && matchesSuffix(host, TRUSTED_PORTAL_HOSTS)) return false;
    if (host && matchesSuffix(host, BLOCKED_HOST_SUFFIXES)) return true;
    return BLOCKED_URL_FRAGMENTS.some((f) => lower.includes(f));
  }
};

const IGNORED_EXTS = ['.png', '.jpg', '.jpeg', '.webp', '.gif', '.svg', '.ico', '.css', '.js', '.woff', '.woff2', '.ttf', '.json', '.xml', '.vtt', '.srt', '.ts'];
const STREAM_PATTERNS = ['.m3u8', '.mpd', '.mp4', '.mkv', '.webm', '/hls/', 'master.m3u8', 'index.m3u8', 'playlist.m3u8'];

const StreamSniffer = {
  isHlsUrl(url) {
    const lower = String(url || '').toLowerCase();
    return lower.includes('.m3u8') || lower.includes('/hls/');
  },
  isStreamUrl(url) {
    if (!url) return false;
    const lower = String(url).toLowerCase();
    if (!lower.startsWith('http://') && !lower.startsWith('https://')) return false;
    if (AdBlockEngine.shouldBlock(lower)) return false;
    const pathOnly = lower.split('?')[0].split('#')[0];
    if (IGNORED_EXTS.some((ext) => pathOnly.endsWith(ext))) return false;
    if (['favicon', 'sprite', 'thumb', 'analytics'].some((t) => lower.includes(t))) return false;
    if (STREAM_PATTERNS.some((p) => lower.includes(p))) {
      if (lower.includes('mp4') && !pathOnly.endsWith('.mp4') && !lower.includes('.mp4?') && !lower.includes('.m3u8')) {
        return false;
      }
      return true;
    }
    return false;
  },
  isStreamMimeType(contentType) {
    if (!contentType) return false;
    const mime = String(contentType).split(';')[0].trim().toLowerCase();
    return [
      'application/vnd.apple.mpegurl', 'application/x-mpegurl',
      'audio/mpegurl', 'audio/x-mpegurl', 'application/dash+xml',
      'video/mp4', 'video/x-matroska', 'video/webm', 'video/quicktime'
    ].includes(mime);
  }
};

function buildSweetFoxServers(mediaType, tmdbId, season = 1, episode = 1) {
  const id = Number(tmdbId);
  if (!id || id <= 0) return [];
  const isTv = ['tv', 'series'].includes(String(mediaType || '').toLowerCase());
  const s = Math.max(1, Number(season) || 1);
  const e = Math.max(1, Number(episode) || 1);
  const path = isTv ? `tv/${id}/${s}/${e}` : `movie/${id}`;
  const vidBoltExtra = isTv ? '&nextEpisodeButton=false&episodesButton=false' : '';

  return [
    { label: 'VidQueen', url: `https://player.vidqueen.st/embed/${path}?autoplay=true` },
    { label: 'VidGold', url: `https://player.vidgold.net/embed/${path}?autoplay=true` },
    { label: 'VidRift', url: `https://embed.vidrift.net/embed/${path}?brandColor=ffffff&hide=next,episodes` },
    { label: 'Cinezo', url: `https://player.cinezo.live/embed/${path}` },
    { label: 'VidCine', url: `https://player.vidcine.net/embed/${path}?autoplay=true&color=ffffff` },
    { label: 'VidMario', url: `https://player.vidmario.net/embed/${path}?autoplay=true` },
    { label: 'VidBolt', url: `https://vidbolt.pro/${path}?autoPlay=true&theme=ffffff${vidBoltExtra}` },
    { label: 'Vidora', url: `https://vidora.ac/${path}?autoplay=true` },
    { label: 'VidLink Pro', url: `https://vidlink.pro/${path}?autoplay=true` },
    { label: 'VidUp', url: `https://vidup.to/${path}?autoPlay=true` },
    { label: 'VsEmbed', url: `https://vsembed.ru/embed/${path}` }
  ];
}

const CARTOON_STREAM_RE = /\b(south\s*park|family\s*guy|simpsons|spongebob|cartoon|anime|rick\s*(?:and|&)\s*morty|futurama|american\s*dad|looney\s*tunes|tom\s*(?:and|&)\s*jerry|boomerang|nickelodeon|disney|kids|scooby|pokemon|ben\s*10|adventure\s*time|bluey|peppa|cocomelon|king\s*of\s*the\s*hill|bob'?s\s*burgers|animation|beavis)\b/i;
const SPORT_CATEGORY_RE = /\b(football|soccer|basketball|american\s*football|australian\s*football|tennis|ice\s*hockey|hockey|wrestling|cricket|darts|rugby|motorsport|boxing|ufc|mma|fighting|combat|baseball|golf|volleyball|handball|cycling|snooker|athletics|olympics|f1|formula|motogp|racing|sports?)\b/i;
const SPORT_KEYWORD_RE = /\b(rally|f1|formula|moto|nfl|nba|nhl|mlb|espn|bein|sky\s*sport|fox\s*sport|fox\s*footy|fox\s*cricket|fox\s*league|willow|tennis|golf|ufc|mma|wwe|aew|tna|boxing|racing|sports?|spor|soccer|football|varzesh|eurosport|dazn|red\s*bull)\b/i;

function classifyPpvStream(category, name, tag = '') {
  const all = `${category || ''} ${name || ''} ${tag || ''}`;
  if (CARTOON_STREAM_RE.test(all)) return 'CARTOONS';
  const cat = String(category || '').trim();
  if (SPORT_CATEGORY_RE.test(cat)) return 'SPORTS';
  const catLower = cat.toLowerCase();
  if (catLower.includes('24/7') || !catLower || catLower === 'streams' || catLower === 'general') {
    if (SPORT_KEYWORD_RE.test(`${name || ''} ${tag || ''}`)) return 'SPORTS';
  }
  return 'OTHER';
}

const PPV_CATEGORY_ORDER = [
  'Football', 'Basketball', 'UFC', 'Boxing', 'Wrestling', 'Tennis', 'Motorsport',
  'Ice Hockey', 'American Football', 'Cricket', 'Rugby', 'Australian Football',
  'Darts', '24/7 Streams'
];

function isPpvEventLive(ev, nowSec = Math.floor(Date.now() / 1000)) {
  if (!ev) return false;
  if (ev.alwaysLive) return true;
  const starts = Number(ev.startsAt || 0);
  const ends = Number(ev.endsAt || 0);
  const viewers = parseInt(ev.viewers, 10) || 0;
  if (starts > 0 && nowSec >= starts && (ends <= 0 || nowSec <= ends)) return true;
  if (viewers > 0 && (starts <= 0 || nowSec >= starts - 900)) return true;
  return false;
}

function parsePpvStreamsJson(root, nowSec = Math.floor(Date.now() / 1000)) {
  const categories = root && Array.isArray(root.streams) ? root.streams : [];
  const results = [];
  for (const catObj of categories) {
    const catName = catObj.category || 'Sports';
    const items = Array.isArray(catObj.streams) ? catObj.streams : [];
    for (let j = 0; j < items.length; j++) {
      const item = items[j];
      const iframe = String(item.iframe || '').trim();
      if (!iframe) continue;
      const substreams = (Array.isArray(item.substreams) ? item.substreams : [])
        .filter((s) => s && String(s.iframe || '').trim())
        .map((s, k) => ({
          label: s.source_tag || s.name || `Server ${k + 2}`,
          iframeUrl: String(s.iframe).trim()
        }));
      const ev = {
        id: String(item.id || `${catName}_${j}`),
        name: String(item.name || 'Live Event').trim(),
        category: String(item.category_name || catName),
        tag: String(item.tag || '').trim(),
        sourceTag: String(item.source_tag || '').trim(),
        posterUrl: String(item.poster || '').trim(),
        viewers: String(item.viewers || '').trim(),
        alwaysLive: item.always_live === 1 || item.always_live === true,
        startsAt: Number(item.starts_at || 0),
        endsAt: Number(item.ends_at || 0),
        iframeUrl: iframe,
        substreams
      };
      ev.isLive = isPpvEventLive(ev, nowSec);
      ev.bucket = classifyPpvStream(ev.category, ev.name, ev.tag);
      results.push(ev);
    }
  }
  return results.sort((a, b) => {
    const liveDiff = (b.isLive ? 1 : 0) - (a.isLive ? 1 : 0);
    if (liveDiff !== 0) return liveDiff;
    const ia = PPV_CATEGORY_ORDER.findIndex((c) => c.toLowerCase() === a.category.toLowerCase());
    const ib = PPV_CATEGORY_ORDER.findIndex((c) => c.toLowerCase() === b.category.toLowerCase());
    const ra = ia >= 0 ? ia : PPV_CATEGORY_ORDER.length + 1;
    const rb = ib >= 0 ? ib : PPV_CATEGORY_ORDER.length + 1;
    if (ra !== rb) return ra - rb;
    const vd = (parseInt(b.viewers, 10) || 0) - (parseInt(a.viewers, 10) || 0);
    if (vd !== 0) return vd;
    return a.name.toLowerCase().localeCompare(b.name.toLowerCase());
  });
}

const TMDB_IMG_BASE = 'https://image.tmdb.org/t/p/w342/';

function parseTmdbResultsJson(root) {
  const arr = root && Array.isArray(root.results) ? root.results : [];
  const items = [];
  for (const obj of arr) {
    if (!obj) continue;
    const rawType = String(obj.media_type || '').toLowerCase();
    if (rawType === 'person') continue;
    const mediaType = rawType === 'tv' ? 'tv' : (rawType === 'movie' ? 'movie' : (obj.first_air_date || (obj.name && !obj.title) ? 'tv' : 'movie'));
    const tmdbId = Number(obj.id || 0);
    if (!tmdbId || tmdbId <= 0) continue;
    const title = String(obj.title || obj.name || '').trim();
    const originalTitle = String(obj.original_title || obj.original_name || '').trim();
    if (!title) continue;
    const posterPath = String(obj.poster_path || obj.backdrop_path || '').trim().replace(/^\/+/, '');
    const backdropPath = String(obj.backdrop_path || obj.poster_path || '').trim().replace(/^\/+/, '');
    const posterUrl = /^https?:\/\//i.test(posterPath)
      ? posterPath
      : (posterPath && posterPath !== 'null' ? TMDB_IMG_BASE + posterPath : '');
    const backdropUrl = /^https?:\/\//i.test(backdropPath)
      ? backdropPath
      : (backdropPath && backdropPath !== 'null' ? 'https://image.tmdb.org/t/p/w1280/' + backdropPath : posterUrl);
    const dateStr = String(obj.release_date || obj.first_air_date || '');
    const year = dateStr.length >= 4 && dateStr !== 'null' ? dateStr.slice(0, 4) : '';
    const voteAvg = Number(obj.vote_average || 0);
    const genreIds = Array.isArray(obj.genre_ids) ? obj.genre_ids.map((n) => Number(n)).filter((n) => n > 0) : [];
    items.push({
      id: tmdbId,
      tmdbId,
      title,
      originalTitle,
      posterUrl,
      backdropUrl,
      overview: String(obj.overview || '').trim().slice(0, 320),
      rating: voteAvg > 0 ? voteAvg.toFixed(1) : '',
      type: mediaType === 'tv' ? 'Series' : 'Movie',
      year,
      mediaType,
      genreIds,
      isIranian: String(obj.original_language || '').toLowerCase() === 'fa'
    });
  }
  return items;
}

function parseTvSeasonsJson(root) {
  const arr = root && Array.isArray(root.seasons) ? root.seasons : [];
  return arr
    .filter((s) => s && Number(s.season_number) > 0 && Number(s.episode_count) > 0)
    .map((s) => ({
      seasonNumber: Number(s.season_number),
      episodeCount: Number(s.episode_count),
      name: String(s.name || '').trim() || `Season ${s.season_number}`
    }))
    .sort((a, b) => a.seasonNumber - b.seasonNumber);
}

function parseCatalogJs(rawJs) {
  const text = String(rawJs || '');
  const s = text.indexOf('[');
  const e = text.lastIndexOf(']');
  if (s < 0 || e <= s) return [];
  try {
    const arr = JSON.parse(text.slice(s, e + 1));
    return arr
      .filter((o) => o && String(o.title || '').trim())
      .map((o, i) => {
        const img = String(o.img || '').trim().replace(/^\/+/, '');
        const typeStr = String(o.type || 'Movie').trim();
        const isTv = /^(series|tv)$/i.test(typeStr);
        return {
          id: Number(o.id ?? i),
          tmdbId: null,
          title: String(o.title).trim(),
          posterUrl: /^https?:\/\//i.test(img) ? img : (img ? TMDB_IMG_BASE + img : ''),
          rating: String(o.rating || '').trim(),
          type: typeStr,
          year: String(o.year || '').trim(),
          mediaType: isTv ? 'tv' : 'movie'
        };
      });
  } catch (_) {
    return [];
  }
}

function selectWindowsReleaseAsset(assets) {
  const exes = (assets || []).filter((a) => a && typeof a.name === 'string' && /\.exe$/i.test(a.name));
  return exes.find((a) => /windows|win/i.test(a.name)) || exes[0] || null;
}

function isNewerVersion(remoteTag, currentVersion) {
  const parse = (v) => String(v || '').trim().replace(/^[vV]/, '').split(/[-+]/)[0].split('.').map((p) => parseInt(p, 10) || 0);
  const r = parse(remoteTag);
  const c = parse(currentVersion);
  const len = Math.max(r.length, c.length);
  for (let i = 0; i < len; i++) {
    const rv = r[i] || 0;
    const cv = c[i] || 0;
    if (rv > cv) return true;
    if (rv < cv) return false;
  }
  return false;
}

function mapGenreForTv(movieGenreId) {
  const id = Number(movieGenreId);
  if (id === 28 || id === 12) return 10759;
  if (id === 878 || id === 14) return 10765;
  if (id === 53 || id === 27) return 9648;
  if (id === 10749) return 18;
  return id;
}

function interleaveAndDedupe(first, second) {
  const out = [];
  const seen = new Set();
  const max = Math.max(first.length, second.length);
  for (let i = 0; i < max; i++) {
    for (const arr of [first, second]) {
      if (i < arr.length) {
        const item = arr[i];
        const key = `${item.mediaType}:${item.tmdbId || item.id}`;
        if (!seen.has(key)) {
          seen.add(key);
          out.push(item);
        }
      }
    }
  }
  return out;
}

function matchesSportCategory(text, sportKey) {
  const key = String(sportKey || 'ALL').toUpperCase();
  if (key === 'ALL') return true;
  const hay = String(text || '').toLowerCase();
  switch (key) {
    case 'FOOTBALL':
      return (hay.includes('football') && !hay.includes('american football')) ||
        hay.includes('soccer') || hay.includes('liga') || hay.includes('premier') ||
        hay.includes('champions') || hay.includes('serie a') || hay.includes('bundesliga') ||
        hay.includes('varzesh') || hay.includes('bein') || hay.includes('madrid') || hay.includes('fifa');
    case 'BASKETBALL':
      return hay.includes('basket') || hay.includes('nba') || hay.includes('euroleague');
    case 'UFC':
      return hay.includes('ufc') || hay.includes('mma') || hay.includes('fight') || hay.includes('box') || hay.includes('combat');
    case 'WRESTLING':
      return hay.includes('wrestl') || hay.includes('wwe') || hay.includes('aew');
    case 'TENNIS':
      return hay.includes('tennis') || hay.includes('atp') || hay.includes('wta');
    case 'MOTORSPORT':
      return hay.includes('f1') || hay.includes('formula') || hay.includes('moto') || hay.includes('nascar') || hay.includes('racing') || hay.includes('rally');
    case 'OTHER':
      return hay.includes('hockey') || hay.includes('nhl') || hay.includes('cricket') ||
        hay.includes('american football') || hay.includes('nfl') || hay.includes('rugby') ||
        hay.includes('baseball') || hay.includes('darts') || hay.includes('footy') ||
        hay.includes('australian football') || hay.includes('golf') || hay.includes('volleyball');
    default:
      return true;
  }
}

const DEFAULT_SWEETFOX = 'https://sweetfox.st/';
const DEFAULT_PPV = 'https://ppv.st/';
const PPV_API_ENDPOINTS = [
  'https://api.ppv.st/api/streams',
  'https://api.ppv.tj/api/streams'
];
const KIDS_M3U_URLS = [
  'https://iptv-org.github.io/iptv/categories/kids.m3u',
  'https://iptv-org.github.io/iptv/categories/animation.m3u'
];

module.exports = {
  DEFAULT_SWEETFOX,
  DEFAULT_PPV,
  PPV_API_ENDPOINTS,
  KIDS_M3U_URLS,
  AdBlockEngine,
  StreamSniffer,
  buildSweetFoxServers,
  isPpvEventLive,
  classifyPpvStream,
  parsePpvStreamsJson,
  parseTmdbResultsJson,
  parseTvSeasonsJson,
  parseCatalogJs,
  selectWindowsReleaseAsset,
  isNewerVersion,
  mapGenreForTv,
  interleaveAndDedupe,
  matchesSportCategory
};
