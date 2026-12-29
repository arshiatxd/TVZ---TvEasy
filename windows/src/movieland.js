'use strict';

const MOVIELAND_BASE = 'https://movieland.af';
const MOVIELAND_GRAPHQL = 'https://api.movieland.af/graphql';
const DEFAULT_UA = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Safari/537.36';

const TMDB_GENRE_TO_SLUG = {
  28: 'action',
  35: 'comedy',
  18: 'drama',
  878: 'science-fiction',
  53: 'thriller',
  27: 'horror',
  80: 'crime',
  10749: 'romance',
  16: 'animation',
  99: 'documentary',
  10751: 'family'
};

const PERSIAN_CHAR_RE = /[\u0600-\u06FF]/;
const CLEAN_KEY_RE = /[^\p{L}\p{N}]+/gu;

function hasPersian(str) {
  return PERSIAN_CHAR_RE.test(String(str || ''));
}

function normalizeTitleKey(str) {
  return String(str || '')
    .replace(/ي/g, 'ی')
    .replace(/ك/g, 'ک')
    .replace(/[\u200c\u200d\u200e\u200f\u064b-\u065f\u0670]/g, '')
    .trim()
    .toLowerCase()
    .replace(CLEAN_KEY_RE, '');
}

function mapTmdbGenreToMlSlug(genreId) {
  return TMDB_GENRE_TO_SLUG[Number(genreId)] || null;
}

function isBrokenPosterUrl(url) {
  return /^https?:\/\/cdn\d*\.movieland\.af\//i.test(String(url || '').trim());
}

function isReliablePosterUrl(url) {
  return /^https?:\/\/(image\.tmdb\.org|media\.kitsu\.(?:app|io))\//i.test(String(url || '').trim());
}

function pickBestImageUrl(a, b) {
  const first = String(a || '').trim();
  const second = String(b || '').trim();
  if (isReliablePosterUrl(first)) return first;
  if (isReliablePosterUrl(second)) return second;
  if (first && !isBrokenPosterUrl(first)) return first;
  if (second && !isBrokenPosterUrl(second)) return second;
  return '';
}

function parseMovieLandItem(obj, forcedMediaType = null) {
  if (!obj) return null;
  const rawType = String(forcedMediaType || obj.__typename || obj.type || '').toLowerCase();
  const isTv = rawType.includes('series') || rawType === 'tv';
  const mediaType = isTv ? 'tv' : 'movie';

  const t1 = String(obj.title || '').trim();
  const t2 = String(obj.secondary_title || '').trim();
  if (!t1 && !t2) return null;

  const titleFa = hasPersian(t1) ? t1 : (hasPersian(t2) ? t2 : '');
  const titleEn = (!hasPersian(t1) && t1) ? t1 : ((!hasPersian(t2) && t2) ? t2 : '');
  const countryName = String((obj.country && obj.country.name) || '').trim();
  const isIranian = /ایران|iran/i.test(countryName);
  const year = obj.release_year ? String(obj.release_year) : '';
  const ratingNum = Number(obj.rating || 0);
  const rating = ratingNum > 0 ? ratingNum.toFixed(1) : '';
  const rawThumb = String(obj.thumbnail_url || '').trim();
  const rawCover = String(obj.cover_url || '').trim();
  const posterUrl = pickBestImageUrl(rawThumb, rawCover);
  const backdropUrl = pickBestImageUrl(rawCover, rawThumb);

  return {
    id: String(obj.uid || obj.id || obj.slug || ''),
    mlUid: obj.uid ? String(obj.uid) : (obj.id ? String(obj.id) : null),
    mlSlug: obj.slug ? String(obj.slug) : null,
    imdbId: obj.imdb_id ? String(obj.imdb_id).trim() : null,
    tmdbId: null,
    title: titleEn || titleFa || t1 || t2,
    titleEn: titleEn || t1 || t2,
    titleFa: titleFa || '',
    posterUrl,
    backdropUrl,
    rating,
    year,
    type: isTv ? 'Series' : 'Movie',
    mediaType,
    dubbed: Boolean(obj.dubbed),
    bilingual: Boolean(obj.bilingual),
    isIranian,
    countryName,
    source: 'movieland'
  };
}

function pickLocalizedTitle(item, lang = 'fa') {
  if (!item) return '';
  if (lang === 'fa' && item.titleFa && hasPersian(item.titleFa)) return item.titleFa;
  if (lang === 'en' && item.titleEn) return item.titleEn;
  return item.title || item.titleEn || item.titleFa || '';
}

function mergeItem(existing, incoming) {
  return {
    ...existing,
    tmdbId: existing.tmdbId || incoming.tmdbId || null,
    mlUid: existing.mlUid || incoming.mlUid || null,
    mlSlug: existing.mlSlug || incoming.mlSlug || null,
    titleFa: existing.titleFa || incoming.titleFa || '',
    titleEn: existing.titleEn || incoming.titleEn || existing.title || incoming.title || '',
    title: existing.titleEn || incoming.titleEn || existing.title || incoming.title || '',
    posterUrl: pickBestImageUrl(existing.posterUrl, incoming.posterUrl),
    backdropUrl: pickBestImageUrl(existing.backdropUrl || existing.posterUrl, incoming.backdropUrl || incoming.posterUrl),
    overview: existing.overview || incoming.overview || '',
    genreIds: (existing.genreIds && existing.genreIds.length) ? existing.genreIds : (incoming.genreIds || []),
    rating: existing.rating || incoming.rating || '',
    year: existing.year || incoming.year || '',
    dubbed: Boolean(existing.dubbed || incoming.dubbed),
    bilingual: Boolean(existing.bilingual || incoming.bilingual),
    isIranian: Boolean(existing.isIranian || incoming.isIranian),
    countryName: existing.countryName || incoming.countryName || '',
    source: (existing.tmdbId || incoming.tmdbId) && (existing.mlUid || incoming.mlUid || existing.mlSlug || incoming.mlSlug)
      ? 'both'
      : (existing.source || incoming.source || 'sweetfox')
  };
}

function getCandidateKeys(item) {
  const keys = [];
  const mt = item.mediaType === 'tv' ? 'tv' : 'movie';
  if (item.tmdbId) keys.push(`tmdb:${mt}:${item.tmdbId}`);
  if (item.mlSlug) keys.push(`ml:${mt}:${item.mlSlug}`);
  for (const raw of [item.titleEn, item.titleFa, item.title]) {
    const k = normalizeTitleKey(raw);
    if (k && k.length >= 2) keys.push(`title:${mt}:${k}`);
  }
  return keys;
}

function mergeAndDedupeMedia(sweetfoxItems = [], movielandItems = []) {
  const result = [];
  const keyToIdx = new Map();

  function addItem(raw) {
    if (!raw) return;
    const item = {
      ...raw,
      titleEn: raw.titleEn || (!hasPersian(raw.title) ? raw.title : ''),
      titleFa: raw.titleFa || (hasPersian(raw.title) ? raw.title : ''),
      mediaType: raw.mediaType === 'tv' ? 'tv' : 'movie'
    };
    const keys = getCandidateKeys(item);
    let hitIdx = -1;
    for (const k of keys) {
      if (keyToIdx.has(k)) {
        const idx = keyToIdx.get(k);
        const existing = result[idx];
        const y1 = parseInt(existing.year, 10) || 0;
        const y2 = parseInt(item.year, 10) || 0;
        if (!y1 || !y2 || Math.abs(y1 - y2) <= 1 || k.startsWith('tmdb:') || k.startsWith('ml:')) {
          hitIdx = idx;
          break;
        }
      }
    }
    if (hitIdx >= 0) {
      const merged = mergeItem(result[hitIdx], item);
      result[hitIdx] = merged;
      for (const k of getCandidateKeys(merged)) keyToIdx.set(k, hitIdx);
    } else {
      const idx = result.length;
      result.push(item);
      for (const k of keys) keyToIdx.set(k, idx);
    }
  }

  // Interleave MovieLand and SweetFox so Iranian / dubbed titles appear right alongside global trending
  const max = Math.max(sweetfoxItems.length, movielandItems.length);
  for (let i = 0; i < max; i++) {
    if (i < movielandItems.length) addItem(movielandItems[i]);
    if (i < sweetfoxItems.length) addItem(sweetfoxItems[i]);
  }
  return result;
}

async function gql(query, variables = {}, ua = DEFAULT_UA) {
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), 14000);
  try {
    const res = await fetch(MOVIELAND_GRAPHQL, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'User-Agent': ua || DEFAULT_UA,
        Origin: MOVIELAND_BASE,
        Referer: `${MOVIELAND_BASE}/`
      },
      body: JSON.stringify({ query, variables }),
      signal: ctrl.signal
    });
    if (!res.ok) throw new Error(`MovieLand HTTP ${res.status}`);
    const json = await res.json();
    if (json.errors && !json.data) throw new Error(json.errors[0]?.message || 'GraphQL error');
    return json.data || {};
  } finally {
    clearTimeout(timer);
  }
}

async function fetchMovieLandCatalog({ filter = 'all', genreId = null, genreSlugOverride = null, originFilter = 'all', page = 1, pageSize = 18 } = {}) {
  const p = Math.max(1, Number(page) || 1);
  const f = String(filter || 'all').toLowerCase();
  const origin = String(originFilter || 'all').toLowerCase();
  const genreSlug = genreSlugOverride || (genreId ? mapTmdbGenreToMlSlug(genreId) : null);
  const filterInput = {};
  if (genreSlug) filterInput.genreSlugs = [genreSlug];
  if (origin === 'iranian' || f === 'iranian') filterInput.countrySlugs = ['iran'];
  if (f === 'dubbed') filterInput.dubbed = true;

  const movieQuery = `
    query($filterInput: MediaFilterInput!, $page: Int!, $pageSize: Int!) {
      movies(filterInput: $filterInput, paginationInput: { page: $page, pageSize: $pageSize }, sortingInput: {}) {
        movies { id uid title secondary_title slug imdb_id release_year rating dubbed bilingual thumbnail_url cover_url country { name } }
      }
    }
  `;
  const seriesQuery = `
    query($filterInput: MediaFilterInput!, $page: Int!, $pageSize: Int!) {
      series(filterInput: $filterInput, paginationInput: { page: $page, pageSize: $pageSize }, sortingInput: {}) {
        series { id title secondary_title slug imdb_id release_year rating dubbed thumbnail_url cover_url country { name } }
      }
    }
  `;

  const applyOrigin = (list) => {
    if (origin === 'iranian') return list.filter((item) => item.isIranian);
    if (origin === 'foreign') return list.filter((item) => !item.isIranian);
    return list;
  };

  if (f === 'movie') {
    const data = await gql(movieQuery, { filterInput, page: p, pageSize });
    return applyOrigin((data.movies?.movies || []).map((o) => parseMovieLandItem(o, 'movie')).filter(Boolean));
  }
  if (f === 'tv') {
    const data = await gql(seriesQuery, { filterInput, page: p, pageSize });
    return applyOrigin((data.series?.series || []).map((o) => parseMovieLandItem(o, 'tv')).filter(Boolean));
  }

  const [mData, sData] = await Promise.all([
    gql(movieQuery, { filterInput, page: p, pageSize: Math.ceil(pageSize / 2) + 2 }).catch(() => ({})),
    gql(seriesQuery, { filterInput, page: p, pageSize: Math.ceil(pageSize / 2) + 2 }).catch(() => ({}))
  ]);
  const movies = (mData.movies?.movies || []).map((o) => parseMovieLandItem(o, 'movie')).filter(Boolean);
  const series = (sData.series?.series || []).map((o) => parseMovieLandItem(o, 'tv')).filter(Boolean);
  return applyOrigin(mergeAndDedupeMedia(series, movies));
}

async function searchMovieLand({ query, page = 1, pageSize = 18 } = {}) {
  const term = String(query || '').trim();
  if (!term) return [];
  const q = `
    query($term: String, $page: Int!, $pageSize: Int!) {
      search(filterInput: {}, paginationInput: { page: $page, pageSize: $pageSize }, sortingInput: {}, term: $term) {
        result {
          __typename
          ... on MoviesEntity { id uid title secondary_title slug imdb_id release_year rating dubbed bilingual thumbnail_url cover_url country { name } }
          ... on SeriesEntity { id title secondary_title slug imdb_id release_year rating dubbed thumbnail_url cover_url country { name } }
        }
      }
    }
  `;
  const data = await gql(q, { term, page: Math.max(1, Number(page) || 1), pageSize });
  return (data.search?.result || []).map((o) => parseMovieLandItem(o)).filter(Boolean);
}

async function fetchMovieLandMovieStream(uidOrId) {
  if (!uidOrId) return null;
  const q = `query($id: String!) { movieById(id: $id) { id uid title online_url online_url_type } }`;
  const data = await gql(q, { id: String(uidOrId) });
  const m = data.movieById;
  if (!m || !m.online_url) return null;
  return { url: m.online_url, title: m.title || '', referer: `${MOVIELAND_BASE}/` };
}

async function fetchMovieLandSeriesSeasons(slug) {
  if (!slug) return [];
  const q = `
    query($slug: String!) {
      seriesDetails(slug: $slug) {
        id title secondary_title
        seasonsWithEpisodes {
          id number
          episodes { id uid number }
        }
      }
    }
  `;
  const data = await gql(q, { slug: String(slug) });
  const seasons = data.seriesDetails?.seasonsWithEpisodes || [];
  return seasons
    .map((s) => ({
      seasonNumber: Number(s.number || 1),
      episodeCount: Array.isArray(s.episodes) ? s.episodes.length : 0,
      name: `Season ${s.number || 1}`,
      episodes: (s.episodes || []).map((ep) => ({
        id: String(ep.uid || ep.id || ''),
        uid: String(ep.uid || ep.id || ''),
        number: Number(ep.number || 1)
      })).sort((a, b) => a.number - b.number)
    }))
    .sort((a, b) => a.seasonNumber - b.seasonNumber);
}

async function fetchMovieLandEpisodeStream(idOrUid) {
  if (!idOrUid) return null;
  const q = `query($id: String!) { episode(id: $id) { id uid number online_url } }`;
  const data = await gql(q, { id: String(idOrUid) });
  const ep = data.episode;
  if (!ep || !ep.online_url) return null;
  return { url: ep.online_url, number: Number(ep.number || 1), referer: `${MOVIELAND_BASE}/` };
}

async function findMovieLandMatch({ titleEn = '', titleFa = '', mediaType = 'movie', year = '' } = {}) {
  const candidates = [];
  for (const term of [titleEn, titleFa].filter(Boolean)) {
    try {
      const list = await searchMovieLand({ query: term, page: 1, pageSize: 8 });
      candidates.push(...list);
    } catch (_) {}
  }
  const wantTv = mediaType === 'tv';
  const kEn = normalizeTitleKey(titleEn);
  const kFa = normalizeTitleKey(titleFa);
  const targetYear = parseInt(year, 10) || 0;

  let best = null;
  let bestScore = -1;
  for (const c of candidates) {
    let score = 0;
    if ((c.mediaType === 'tv') === wantTv) score += 5;
    const ckEn = normalizeTitleKey(c.titleEn);
    const ckFa = normalizeTitleKey(c.titleFa);
    if ((kEn && ckEn === kEn) || (kFa && ckFa === kFa)) score += 12;
    else if ((kEn && ckEn && (ckEn.includes(kEn) || kEn.includes(ckEn))) || (kFa && ckFa && ckFa.includes(kFa))) score += 5;
    const cy = parseInt(c.year, 10) || 0;
    if (targetYear && cy && Math.abs(targetYear - cy) <= 1) score += 4;
    if (score > bestScore && score >= 9) {
      bestScore = score;
      best = c;
    }
  }
  return best;
}

module.exports = {
  MOVIELAND_BASE,
  MOVIELAND_GRAPHQL,
  hasPersian,
  isBrokenPosterUrl,
  isReliablePosterUrl,
  pickBestImageUrl,
  normalizeTitleKey,
  mapTmdbGenreToMlSlug,
  parseMovieLandItem,
  pickLocalizedTitle,
  mergeAndDedupeMedia,
  fetchMovieLandCatalog,
  searchMovieLand,
  fetchMovieLandMovieStream,
  fetchMovieLandSeriesSeasons,
  fetchMovieLandEpisodeStream,
  findMovieLandMatch
};
