'use strict';

const DEFAULT_UA = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Safari/537.36';

const ESPN_LEAGUES = [
  { key: 'eng.1', path: 'soccer/eng.1', name: 'Premier League', nameFa: 'لیگ برتر انگلیس', sport: 'FOOTBALL' },
  { key: 'esp.1', path: 'soccer/esp.1', name: 'La Liga', nameFa: 'لالیگا', sport: 'FOOTBALL' },
  { key: 'ita.1', path: 'soccer/ita.1', name: 'Serie A', nameFa: 'سری آ ایتالیا', sport: 'FOOTBALL' },
  { key: 'ger.1', path: 'soccer/ger.1', name: 'Bundesliga', nameFa: 'بوندسلیگا', sport: 'FOOTBALL' },
  { key: 'fra.1', path: 'soccer/fra.1', name: 'Ligue 1', nameFa: 'لیگ ۱ فرانسه', sport: 'FOOTBALL' },
  { key: 'uefa.champions', path: 'soccer/uefa.champions', name: 'Champions League', nameFa: 'لیگ قهرمانان اروپا', sport: 'FOOTBALL' },
  { key: 'tur.1', path: 'soccer/tur.1', name: 'Süper Lig', nameFa: 'سوپرلیگ ترکیه', sport: 'FOOTBALL' },
  { key: 'ksa.1', path: 'soccer/ksa.1', name: 'Saudi Pro League', nameFa: 'لیگ حرفه‌ای عربستان', sport: 'FOOTBALL' },
  { key: 'nba', path: 'basketball/nba', name: 'NBA', nameFa: 'بسکتبال NBA', sport: 'BASKETBALL' },
  { key: 'ufc', path: 'mma/ufc', name: 'UFC', nameFa: 'مبارزات UFC', sport: 'UFC' }
];

function suggestBroadcasters(leagueKey, rawNames = []) {
  const mapped = [];
  const seen = new Set();
  const add = (label, query) => {
    const k = label.toLowerCase();
    if (!seen.has(k)) { seen.add(k); mapped.push({ label, query }); }
  };

  for (const n of rawNames) {
    const low = String(n || '').toLowerCase();
    if (low.includes('espn')) add('ESPN', 'espn');
    else if (low.includes('cbs') || low.includes('paramount')) add('CBS Sports', 'cbs sports');
    else if (low.includes('bein')) add('beIN SPORTS', 'bein');
    else if (low.includes('dazn')) add('DAZN', 'dazn');
    else if (low.includes('trt')) add('TRT Spor', 'trt spor');
    else if (low.includes('a spor')) add('A Spor', 'a spor');
    else if (low.includes('fox')) add('FOX Sports', 'fox');
    else if (low.includes('nbc') || low.includes('peacock')) add('NBC / Peacock', 'nbc');
    else if (n) add(String(n).slice(0, 20), String(n).toLowerCase());
  }

  // Always attach playable regional sports channel fallbacks
  if (['eng.1', 'esp.1', 'ita.1', 'ger.1', 'fra.1', 'uefa.champions'].includes(leagueKey)) {
    add('IRIB TV3', 'irib tv3');
    add('IRIB Varzesh', 'varzesh');
    add('Persiana Sport', 'persiana sport');
    add('beIN SPORTS', 'bein');
  } else if (leagueKey === 'tur.1') {
    add('beIN SPORTS', 'bein');
    add('A Spor', 'a spor');
    add('TRT Spor', 'trt spor');
  } else if (leagueKey === 'ksa.1') {
    add('Al Iraqia Sport', 'iraqia');
    add('IRIB Varzesh', 'varzesh');
    add('beIN SPORTS', 'bein');
  } else if (leagueKey === 'nba') {
    add('ESPN', 'espn');
    add('IRIB Varzesh', 'varzesh');
  } else if (leagueKey === 'ufc') {
    add('DAZN Combat', 'dazn');
    add('Persiana Sport', 'persiana sport');
  }
  return mapped.slice(0, 6);
}

function parseEspnScoreboardJson(json, leagueMeta) {
  const events = Array.isArray(json?.events) ? json.events : [];
  const out = [];
  for (const ev of events) {
    const comp = ev?.competitions?.[0] || {};
    const statusType = ev?.status?.type || {};
    const stateRaw = String(statusType.state || 'pre').toLowerCase();
    const status = stateRaw === 'in' ? 'LIVE' : (stateRaw === 'post' ? 'FT' : 'UPCOMING');
    const competitors = Array.isArray(comp.competitors) ? comp.competitors : [];
    const home = competitors.find((c) => c.homeAway === 'home') || competitors[0] || {};
    const away = competitors.find((c) => c.homeAway === 'away') || competitors[1] || {};
    const bNames = [
      ...(comp.broadcasts || []).flatMap((b) => b.names || []),
      ...(comp.geoBroadcasts || []).map((g) => g?.media?.shortName).filter(Boolean)
    ];

    const homeName = home?.team?.shortDisplayName || home?.team?.displayName || '';
    const awayName = away?.team?.shortDisplayName || away?.team?.displayName || '';
    const title = (homeName && awayName) ? `${homeName} vs ${awayName}` : (ev?.name || ev?.shortName || 'Match');
    const score = (status !== 'UPCOMING' && home?.score != null && away?.score != null)
      ? `${home.score} - ${away.score}`
      : '';

    out.push({
      id: `${leagueMeta.key}:${ev.id || title}`,
      leagueKey: leagueMeta.key,
      league: leagueMeta.name,
      leagueFa: leagueMeta.nameFa,
      sport: leagueMeta.sport,
      title,
      homeTeam: homeName,
      awayTeam: awayName,
      homeLogo: home?.team?.logo || '',
      awayLogo: away?.team?.logo || '',
      score,
      dateIso: ev?.date || '',
      status,
      detail: statusType.shortDetail || statusType.description || '',
      broadcasters: suggestBroadcasters(leagueMeta.key, bNames)
    });
  }
  return out;
}

const CACHE_TTL_MS = 5 * 60 * 1000;
const KITSU_CACHE_TTL_MS = 10 * 60 * 1000;
let scheduleCache = { ts: 0, data: null };
let iranLiveCache = { ts: 0, data: null };
const kitsuCache = new Map();

function decodeHtmlEntities(str) {
  return String(str || '')
    .replace(/&ndash;/gi, '–')
    .replace(/&mdash;/gi, '—')
    .replace(/&zwnj;/gi, '\u200c')
    .replace(/&nbsp;/gi, ' ')
    .replace(/&quot;/gi, '"')
    .replace(/&#39;|&apos;/gi, "'")
    .replace(/&amp;/gi, '&')
    .replace(/\s+/g, ' ')
    .trim();
}

async function fetchJsonWithTimeout(url, headers = {}, timeoutMs = 4500) {
  const ctrl = new AbortController();
  const t = setTimeout(() => ctrl.abort(), timeoutMs);
  try {
    const r = await fetch(url, {
      headers: { 'User-Agent': DEFAULT_UA, Accept: 'application/json', ...headers },
      signal: ctrl.signal
    });
    if (!r.ok) return null;
    return await r.json();
  } catch (_) {
    return null;
  } finally {
    clearTimeout(t);
  }
}

async function fetchSportsSchedule({ force = false } = {}) {
  if (!force && scheduleCache.data && Date.now() - scheduleCache.ts < CACHE_TTL_MS) {
    return scheduleCache.data;
  }
  const settled = await Promise.allSettled(
    ESPN_LEAGUES.map(async (lg) => {
      const json = await fetchJsonWithTimeout(`https://site.api.espn.com/apis/site/v2/sports/${lg.path}/scoreboard`, {}, 4000);
      return json ? parseEspnScoreboardJson(json, lg) : [];
    })
  );
  const all = settled.flatMap((s) => (s.status === 'fulfilled' ? s.value : []));
  const rank = { LIVE: 0, UPCOMING: 1, FT: 2 };
  all.sort((a, b) => {
    const rDiff = (rank[a.status] ?? 9) - (rank[b.status] ?? 9);
    if (rDiff !== 0) return rDiff;
    return String(a.dateIso || '').localeCompare(String(b.dateIso || ''));
  });
  if (all.length) scheduleCache = { ts: Date.now(), data: all };
  return all;
}

function parseKitsuAnimeJson(json) {
  const arr = Array.isArray(json?.data) ? json.data : [];
  return arr.map((row) => {
    const a = row?.attributes || {};
    const titles = a.titles || {};
    const title = titles.en || titles.en_jp || a.canonicalTitle || titles.ja_jp || 'Anime';
    const start = String(a.startDate || '');
    const year = start.length >= 4 ? start.slice(0, 4) : '';
    const rawRating = Number(a.averageRating || 0);
    const rating = rawRating > 0 ? (rawRating / 10).toFixed(1) : '';
    return {
      id: `kitsu:${row.id}`,
      kitsuId: String(row.id || ''),
      tmdbId: null,
      title,
      titleEn: title,
      mediaType: a.subtype === 'movie' ? 'movie' : 'tv',
      type: 'Anime',
      year,
      rating,
      duration: a.episodeLength ? `${a.episodeLength}m` : '',
      overview: String(a.synopsis || '').replace(/\s+/g, ' ').trim().slice(0, 340),
      posterUrl: a.posterImage?.medium || a.posterImage?.large || a.posterImage?.small || '',
      backdropUrl: a.coverImage?.large || a.coverImage?.original || a.posterImage?.large || '',
      source: 'kitsu',
      isAnime: true,
      isIranian: false,
      dubbed: false
    };
  });
}

async function fetchKitsuAnime({ mode = 'trending', category = '', query = '', page = 1, force = false } = {}) {
  const p = Math.max(1, Number(page) || 1);
  const qClean = String(query || '').trim();
  const catClean = String(category || '').trim().toLowerCase();
  const cacheKey = `${mode}|${catClean}|${qClean.toLowerCase()}|${p}`;
  if (!force && kitsuCache.has(cacheKey)) {
    const hit = kitsuCache.get(cacheKey);
    if (Date.now() - hit.ts < KITSU_CACHE_TTL_MS) return hit.data;
  }
  const limit = 16;
  const offset = (p - 1) * limit;
  let url = `https://kitsu.io/api/edge/trending/anime?limit=${limit}`;
  if (qClean) {
    url = `https://kitsu.io/api/edge/anime?filter[text]=${encodeURIComponent(qClean)}&page[limit]=${limit}&page[offset]=${offset}`;
  } else if (catClean) {
    url = `https://kitsu.io/api/edge/anime?filter[categories]=${encodeURIComponent(catClean)}&sort=popularityRank&page[limit]=${limit}&page[offset]=${offset}`;
  } else if (mode === 'airing') {
    url = `https://kitsu.io/api/edge/anime?filter[status]=current&sort=popularityRank&page[limit]=${limit}&page[offset]=${offset}`;
  } else if (mode === 'popular') {
    url = `https://kitsu.io/api/edge/anime?sort=popularityRank&page[limit]=${limit}&page[offset]=${offset}`;
  } else if (mode === 'topRated') {
    url = `https://kitsu.io/api/edge/anime?sort=-averageRating&page[limit]=${limit}&page[offset]=${offset}`;
  }
  const json = await fetchJsonWithTimeout(url, { Accept: 'application/vnd.api+json' }, 4500);
  const parsed = parseKitsuAnimeJson(json);
  if (parsed.length) kitsuCache.set(cacheKey, { ts: Date.now(), data: parsed });
  return parsed;
}

async function probeUrlStatus(url, timeoutMs = 2800) {
  const ctrl = new AbortController();
  const t = setTimeout(() => ctrl.abort(), timeoutMs);
  try {
    const r = await fetch(url, { headers: { 'User-Agent': DEFAULT_UA }, signal: ctrl.signal });
    let text = '';
    if (r.body && typeof r.body.getReader === 'function') {
      const reader = r.body.getReader();
      const chunk = await reader.read();
      if (chunk && chunk.value) text = Buffer.from(chunk.value).toString('utf8').slice(0, 600);
      reader.cancel().catch(() => {});
    } else {
      text = (await r.text()).slice(0, 600);
    }
    return { ok: r.ok, status: r.status, geoBlocked: r.status === 403 || /vpn error|خارج از کشور/i.test(text) };
  } catch (_) {
    return { ok: false, status: 0, geoBlocked: false };
  } finally {
    clearTimeout(t);
  }
}

async function fetchIranLiveSports({ force = false } = {}) {
  if (!force && iranLiveCache.data && Date.now() - iranLiveCache.ts < CACHE_TTL_MS) {
    return iranLiveCache.data;
  }
  const [aparatJson, aparatSportProbe, antenProbe] = await Promise.all([
    fetchJsonWithTimeout('https://www.aparat.com/api/fa/v1/live/live/list/type/sport', {}, 4500),
    probeUrlStatus('https://www.aparatsport.com/', 2800),
    probeUrlStatus('https://www.anten.ir/', 2800)
  ]);

  const rawItems = Array.isArray(aparatJson?.data) ? aparatJson.data : [];
  const sportKeywords = /فوتبال|ورزش|لیگ|مسابقه|کشتی|والیبال|بسکتبال|دربی|تکواندو|کارتینگ|sport|football|soccer|ufc|nba|tennis|boxing/i;
  const parsed = rawItems
    .map((item) => {
      const a = item?.attributes || {};
      const title = decodeHtmlEntities(a.title || '');
      const user = String(a.username || a.profile?.username || '').trim();
      const profileName = decodeHtmlEntities(a.profile?.name || user || 'Aparat');
      const viewers = Number(a.stat?.online_cnt || a.stat?.total_cnt || 0);
      const isSport = sportKeywords.test(`${title} ${profileName} ${a.description || ''}`);
      return {
        id: `aparat:${item.id || a.live_code}`,
        title,
        profileName,
        username: user,
        viewers,
        thumbUrl: a.thumb_website || a.thumb_mobile || '',
        url: user ? `https://www.aparat.com/${encodeURIComponent(user)}/live` : 'https://www.aparat.com/live',
        isSport,
        isIranHalfPrice: true
      };
    })
    .filter((x) => x.title && x.isSport)
    .slice(0, 16);

  const result = {
    items: parsed,
    aparatGeoBlocked: Boolean(aparatSportProbe.geoBlocked || !aparatSportProbe.ok),
    aparatStatus: aparatSportProbe.status,
    antenAvailable: Boolean(antenProbe.ok),
    antenStatus: antenProbe.status,
    portals: [
      {
        id: 'aparat-sport',
        name: 'Aparat Sport (آپارات اسپرت)',
        url: 'https://www.aparatsport.com/',
        descFa: 'پخش زنده مسابقات، انتخاب گزارشگر و آرشیو ورزشی (نیم‌بها داخل ایران)',
        descEn: 'Live sports, commentator selection & archive (half-price inside Iran)',
        geoBlocked: Boolean(aparatSportProbe.geoBlocked || !aparatSportProbe.ok),
        isIranHalfPrice: true
      },
      {
        id: 'anten',
        name: 'Anten (آنتن)',
        url: 'https://www.anten.ir/',
        descFa: 'پخش زنده ورزشی و تلویزیونی با انتخاب گزارشگر فارسی/اصلی (نیم‌بها داخل ایران)',
        descEn: 'Live sports & TV with Persian/original commentary selection (half-price inside Iran)',
        geoBlocked: !antenProbe.ok,
        isIranHalfPrice: true
      }
    ]
  };
  iranLiveCache = { ts: Date.now(), data: result };
  return result;
}

module.exports = {
  ESPN_LEAGUES,
  parseEspnScoreboardJson,
  parseKitsuAnimeJson,
  fetchSportsSchedule,
  fetchKitsuAnime,
  fetchIranLiveSports
};
