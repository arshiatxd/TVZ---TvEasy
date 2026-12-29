'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const {
  parseM3u,
  isNationalIranChannel,
  classifyCategory,
  rankChannel,
  isIranHalfPriceUrl,
  aggregateChannels
} = require('../src/catalog');
const {
  parseMovieLandItem,
  pickLocalizedTitle,
  mergeAndDedupeMedia
} = require('../src/movieland');
const {
  AdBlockEngine,
  StreamSniffer,
  buildSweetFoxServers,
  isPpvEventLive,
  classifyPpvStream,
  parsePpvStreamsJson,
  parseTmdbResultsJson,
  selectWindowsReleaseAsset,
  isNewerVersion
} = require('../src/portal');
const {
  sanitizeFileName,
  guessExtension,
  parseHlsMasterBestVariant,
  parseHlsMediaSegments
} = require('../src/downloader');
const {
  extractLocalizedReleaseNotes,
  parseReleaseNotesBlocks
} = require('../src/releaseNotes');
const m3uStore = require('../src/m3uStore');
const fs = require('fs');
const path = require('path');

test('parses M3U and splits Iran national vs satellite channels', () => {
  const m3u = `
#EXTM3U
#EXTINF:-1 tvg-id="IRIBTV3.ir" group-title="Sports",IRIB TV3 (HD)
https://live.telewebion.ir/irib3/master.m3u8
#EXTINF:-1 tvg-id="PersianaCinema.fr" group-title="Movies",Persiana Cinema
https://cinehls.persiana.live/hls/stream.m3u8
`;
  const entries = parseM3u(m3u, 'Test');
  assert.equal(entries.length, 2);
  assert.equal(isNationalIranChannel(entries[0]), true);
  assert.equal(isNationalIranChannel(entries[1]), false);
  assert.equal(classifyCategory('Sports', 'IRIB TV3'), 'SPORTS');
  assert.equal(classifyCategory('Movies', 'Persiana Cinema'), 'MOVIES');
});

test('ranks Top-25 channels and prioritizes Filbox mirrors for Turkey', () => {
  assert.equal(rankChannel('TR', 'trt1', 'TRT 1'), 1);
  assert.equal(rankChannel('IR_SAT', 'iraninternational', 'Iran International'), 1);
  const agg = aggregateChannels([
    { tvgId: 'StarTV.tr', name: 'Star TV', groupTitle: 'General', url: 'https://dogus.daioncdn.net/startv/startv.m3u8?sid=old', sourceName: 'daion' },
    { tvgId: 'StarTV.tr', name: 'Star TV', groupTitle: 'General', url: 'https://dygvideo.dygdigital.com/live/hls/startv4puhu?m3u8', sourceName: 'puhu' }
  ], 'TR');
  assert.equal(agg.length, 1);
  assert.equal(agg[0].servers.length, 2);
  assert.ok(agg[0].servers[0].url.includes('dygvideo.dygdigital.com'));
});

test('AdBlockEngine, StreamSniffer, SweetFox embeds and Windows updater asset selection', () => {
  assert.equal(AdBlockEngine.shouldBlock('https://wpnxiswpuyrfn.icu/ad.js'), true);
  assert.equal(AdBlockEngine.shouldBlock('https://player.vidqueen.st/embed/movie/550'), false);
  assert.equal(StreamSniffer.isStreamUrl('https://cdn.test/video/master.m3u8'), true);
  assert.equal(StreamSniffer.isStreamUrl('https://cdn.test/movie.mkv'), true);
  assert.equal(StreamSniffer.isHlsUrl('https://cdn.test/live/index.m3u8'), true);
  assert.equal(StreamSniffer.isStreamMimeType('video/webm'), true);

  const servers = buildSweetFoxServers('tv', 1396, 2, 4);
  assert.equal(servers.length, 11);
  assert.ok(servers[0].url.includes('tv/1396/2/4'));

  const nowSec = 1798500000;
  assert.equal(isPpvEventLive({ alwaysLive: true, startsAt: 0, endsAt: 0, viewers: '0' }, nowSec), true);
  assert.equal(isPpvEventLive({ alwaysLive: false, startsAt: nowSec - 600, endsAt: nowSec + 3600, viewers: '0' }, nowSec), true);
  assert.equal(isPpvEventLive({ alwaysLive: false, startsAt: nowSec + 7200, endsAt: nowSec + 10800, viewers: '0' }, nowSec), false);

  const ppv = parsePpvStreamsJson({
    streams: [
      { category: 'Tennis', streams: [{ name: 'Live Match', iframe: 'https://streamer.st/live', starts_at: nowSec - 60, ends_at: nowSec + 3600, viewers: '10' }] },
      { category: 'Football', streams: [{ name: 'Upcoming Match', iframe: 'https://streamer.st/up', starts_at: nowSec + 7200, ends_at: nowSec + 10800, viewers: '0' }] },
      { category: 'Football', streams: [{ name: 'Live Football', iframe: 'https://streamer.st/fb', always_live: 1, viewers: '50' }] }
    ]
  }, nowSec);
  assert.equal(ppv[0].name, 'Live Football');
  assert.equal(ppv[0].isLive, true);
  assert.equal(ppv[1].name, 'Live Match');
  assert.equal(ppv[1].isLive, true);
  assert.equal(ppv[2].name, 'Upcoming Match');
  assert.equal(ppv[2].isLive, false);

  assert.equal(classifyPpvStream('24/7 Streams', '24/7 South Park'), 'CARTOONS');
  assert.equal(classifyPpvStream('24/7 Streams', '24/7 SpongeBob Squarepants'), 'CARTOONS');
  assert.equal(classifyPpvStream('24/7 Streams', '24/7 The Simpsons'), 'CARTOONS');
  assert.equal(classifyPpvStream('24/7 Streams', '24/7 Family Guy'), 'CARTOONS');
  assert.equal(classifyPpvStream('24/7 Streams', 'CNN'), 'OTHER');
  assert.equal(classifyPpvStream('24/7 Streams', 'Fox News'), 'OTHER');
  assert.equal(classifyPpvStream('24/7 Streams', '24/7 COWS'), 'OTHER');
  assert.equal(classifyPpvStream('Miscellaneous', 'Kill Tony LIVE New Years Eve 2026'), 'OTHER');
  assert.equal(classifyPpvStream('Football', 'Fulham vs. Arsenal'), 'SPORTS');
  assert.equal(classifyPpvStream('24/7 Streams', 'Rally TV'), 'SPORTS');
  assert.equal(classifyPpvStream('Wrestling', 'WWE Smackdown'), 'SPORTS');
  assert.equal(classifyPpvStream('Basketball', 'NBA Finals'), 'SPORTS');

  const tmdb = parseTmdbResultsJson({
    results: [{ id: 550, media_type: 'movie', title: 'Fight Club', release_date: '1999-10-15', vote_average: 8.4, poster_path: '/abc.jpg' }]
  });
  assert.equal(tmdb.length, 1);
  assert.equal(tmdb[0].year, '1999');

  const chosen = selectWindowsReleaseAsset([
    { name: 'TvEasy-TV-v0.6.apk' },
    { name: 'TvEasy-Windows-v0.6-Portable.exe' }
  ]);
  assert.equal(chosen.name, 'TvEasy-Windows-v0.6-Portable.exe');
  assert.equal(isNewerVersion('v0.7', '0.6.0'), true);
  assert.equal(isNewerVersion('v0.6', '0.6.0'), false);
});

test('downloader helpers sanitize names, guess extensions and parse HLS playlists', () => {
  assert.equal(sanitizeFileName('Dune: Part Two?.mp4', 'mp4'), 'Dune Part Two.mp4');
  assert.equal(guessExtension('https://cdn.test/f?id=1', 'video/x-matroska', 'attachment; filename="clip.mkv"'), 'mkv');
  assert.equal(guessExtension('https://cdn.test/hls/master.m3u8', '', ''), 'ts');

  const master = '#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=900000\n480/i.m3u8\n#EXT-X-STREAM-INF:BANDWIDTH=4200000\n1080/i.m3u8';
  assert.equal(parseHlsMasterBestVariant(master, 'https://cdn.test/v/master.m3u8'), 'https://cdn.test/v/1080/i.m3u8');

  const media = '#EXTM3U\n#EXT-X-MEDIA-SEQUENCE:5\n#EXT-X-KEY:METHOD=AES-128,URI="k.key",IV=0x05\nseg5.ts\nseg6.ts';
  const parsed = parseHlsMediaSegments(media, 'https://cdn.test/v/1080/i.m3u8');
  assert.equal(parsed.segments.length, 2);
  assert.equal(parsed.segments[0].url, 'https://cdn.test/v/1080/seg5.ts');
  assert.equal(parsed.segments[0].keyUri, 'https://cdn.test/v/1080/k.key');
  assert.equal(parsed.segments[1].sequence, 6);
});

test('Iran half-price detection and MovieLand dedupe/localization', () => {
  assert.equal(isIranHalfPriceUrl('https://ncdn.telewebion.ir/tv1/live.m3u8'), true);
  assert.equal(isIranHalfPriceUrl('https://cdn1.movieland.af/movies/a/master.m3u8'), true);
  assert.equal(isIranHalfPriceUrl('https://dygvideo.dygdigital.com/live/hls/startv4puhu?m3u8'), false);

  const ml = parseMovieLandItem({
    __typename: 'MoviesEntity',
    uid: 'qv6s38',
    slug: 'inception',
    title: 'Inception',
    secondary_title: 'تلقین',
    release_year: 2010,
    rating: 8.8,
    dubbed: true,
    bilingual: true,
    country: { name: 'ایالات متحده آمریکا' }
  });
  assert.equal(ml.titleEn, 'Inception');
  assert.equal(ml.titleFa, 'تلقین');
  assert.equal(pickLocalizedTitle(ml, 'fa'), 'تلقین');
  assert.equal(pickLocalizedTitle(ml, 'en'), 'Inception');

  const sf = [{ id: 27205, tmdbId: 27205, title: 'Inception', titleEn: 'Inception', mediaType: 'movie', year: '2010', source: 'sweetfox' }];
  const merged = mergeAndDedupeMedia(sf, [ml]);
  assert.equal(merged.length, 1);
  assert.equal(merged[0].tmdbId, 27205);
  assert.equal(merged[0].mlUid, 'qv6s38');
  assert.equal(merged[0].dubbed, true);
  assert.equal(merged[0].titleFa, 'تلقین');
});

test('extracts and parses localized bilingual release notes without raw HTML or markdown', () => {
  const raw = `<div dir="rtl">

### فارسی (Patch Notes)
- **بهبود اتصال:** افزودن **Multi-DoH** و بای‌پس \`10.10.34.*\`.
  - تست **BBC Persian**.
- جزئیات در [گیتهاب](https://github.com/arshiatxd/TVZ---TvEasy).

</div>

<div dir="ltr">

### English (Patch Notes)
- **Connectivity Fix:** Added **Multi-DoH** and bypass for \`10.10.34.*\`.
  - Tested **BBC Persian**.
- Details on [GitHub](https://github.com/arshiatxd/TVZ---TvEasy).

</div>`;

  const faText = extractLocalizedReleaseNotes(raw, 'fa');
  const enText = extractLocalizedReleaseNotes(raw, 'en');
  assert.equal(faText.includes('<div'), false);
  assert.equal(faText.includes('Connectivity Fix'), false);
  assert.equal(faText.includes('بهبود اتصال'), true);
  assert.equal(enText.includes('<div'), false);
  assert.equal(enText.includes('بهبود اتصال'), false);
  assert.equal(enText.includes('Connectivity Fix'), true);

  const faBlocks = parseReleaseNotesBlocks(raw, 'fa');
  assert.equal(faBlocks.length, 3);
  assert.equal(faBlocks[0].type, 'bullet');
  assert.equal(faBlocks[0].runs.some((r) => r.code && r.text === '10.10.34.*'), true);
  assert.equal(faBlocks[1].indent, 1);
  assert.equal(faBlocks[2].runs.map((r) => r.text).join('').includes('https://'), false);
});

test('Store Edition M3U module and build-store.json match Partner Center identity and exclude non-store modules', () => {
  const sampleM3u = `#EXTM3U
#EXTINF:-1 tvg-id="demo1" group-title="Sports",Demo Stream
https://example.com/live/demo1.m3u8
#EXTINF:-1 tvg-id="demo1" group-title="Sports",Demo Stream Backup
https://example.org/live/demo1.m3u8
#EXTINF:-1 tvg-id="news1" group-title="News",Sample News
https://example.com/news.m3u8`;
  const parsed = m3uStore.parseM3u(sampleM3u, 'MyList');
  assert.equal(parsed.length, 3);
  const aggregated = m3uStore.aggregateChannels(parsed, 'PL_1');
  assert.equal(aggregated.length, 2);
  const demo = aggregated.find((c) => c.normalizedKey === 'demo1');
  assert.ok(demo);
  assert.equal(demo.category, 'SPORTS');
  assert.equal(demo.servers.length, 2);
  assert.equal(demo.servers[0].isIranHalfPrice, false);

  const cfgPath = path.resolve(__dirname, '..', 'build-store.json');
  const cfg = JSON.parse(fs.readFileSync(cfgPath, 'utf8'));
  assert.equal(cfg.appx.identityName, 'Arshiadxt.TvEasy');
  assert.equal(cfg.appx.publisher, 'CN=69D94BDD-F72C-4CE0-89C2-3DBC02D7D95A');
  assert.equal(cfg.appx.publisherDisplayName, 'Arshiadxt');
  assert.equal(cfg.files.includes('src/m3uStore.js'), true);
  assert.equal(cfg.files.includes('build-flags.json'), true);
  assert.equal(cfg.files.includes('assets/store_channels.json'), true);
  assert.equal(cfg.files.includes('assets/starter_channels.json'), false);
  assert.equal(cfg.files.includes('src/**/*'), false);
  assert.equal(cfg.files.some((f) => /catalog|portal|movieland|downloader|releaseNotes|sportsSchedule/i.test(f)), false);
  assert.equal(cfg.appx.artifactName, 'TvEasy-Windows-v0.9-Store.appx');

  const storeChPath = path.resolve(__dirname, '..', 'assets', 'store_channels.json');
  const storeChannels = JSON.parse(fs.readFileSync(storeChPath, 'utf8'));
  assert.ok(storeChannels.length >= 40);
  const countries = new Set(storeChannels.map((c) => c.country));
  assert.equal(countries.has('IR'), true);
  assert.equal(countries.has('IR_SAT'), true);
  assert.equal(countries.has('TR'), true);
  assert.equal(countries.has('US'), true);
  assert.ok(countries.size >= 20, `Expected >=20 countries, got ${countries.size}`);
  const storeRaw = fs.readFileSync(storeChPath, 'utf8');
  assert.equal(/sweetfox\.st|ppv\.st|ppv\.tj|movieland\.af|iptv-org|vidqueen|streamer\.st|filbox|adabmedia|bbci\.co\.uk|jmp2\.uk/i.test(storeRaw), false);
});

test('v0.9 GitHub M3U resolver, ESPN sports schedule & Kitsu anime parsers', () => {
  const sportsSchedule = require('../src/sportsSchedule');
  assert.equal(typeof m3uStore.parseGithubUrl, 'function');
  const blobInfo = m3uStore.parseGithubUrl('https://github.com/iptv-org/iptv/blob/master/streams/ir.m3u');
  assert.equal(blobInfo.kind, 'raw');
  assert.equal(blobInfo.rawUrl, 'https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ir.m3u');
  const repoInfo = m3uStore.parseGithubUrl('https://github.com/arshiatxd/demo-list');
  assert.equal(repoInfo.kind, 'repo');
  assert.equal(repoInfo.owner, 'arshiatxd');
  assert.equal(repoInfo.repo, 'demo-list');
  assert.equal(m3uStore.isValidPlayableEntry({ url: 'https://cdn.example.com/ch1.m3u8' }), true);
  assert.equal(m3uStore.isValidPlayableEntry({ url: 'ftp://bad.example.com/ch1.m3u8' }), false);

  const espnParsed = sportsSchedule.parseEspnScoreboardJson({
    events: [{
      id: '999',
      date: '2026-12-30T19:00:00Z',
      status: { type: { state: 'in', shortDetail: "65'" } },
      competitions: [{
        competitors: [
          { homeAway: 'home', score: '2', team: { shortDisplayName: 'Arsenal' } },
          { homeAway: 'away', score: '1', team: { shortDisplayName: 'Chelsea' } }
        ],
        broadcasts: [{ names: ['ESPN', 'beIN SPORTS'] }]
      }]
    }, {
      id: '1000',
      date: '2026-12-30T21:00:00Z',
      status: { type: { state: 'pre', shortDetail: 'Scheduled' } },
      competitions: [{
        competitors: [
          { homeAway: 'home', team: { shortDisplayName: 'Brighton' } },
          { homeAway: 'away', team: { shortDisplayName: 'Spurs' } }
        ],
        broadcasts: []
      }]
    }]
  }, sportsSchedule.ESPN_LEAGUES[0]);
  assert.equal(espnParsed.length, 2);
  assert.equal(espnParsed[0].status, 'LIVE');
  assert.equal(espnParsed[0].score, '2 - 1');
  assert.equal(espnParsed[0].broadcasters.some((b) => b.label === 'beIN SPORTS'), true);
  assert.equal(espnParsed[0].broadcasters.some((b) => /irib|varzesh|persiana/i.test(b.label)), false);
  assert.equal(espnParsed[1].broadcasters.length, 0);

  const kitsuParsed = sportsSchedule.parseKitsuAnimeJson({
    data: [{
      id: '12',
      attributes: {
        titles: { en: 'Attack on Titan' },
        startDate: '2013-04-07',
        averageRating: '84.6',
        subtype: 'TV',
        posterImage: { medium: 'https://media.kitsu.app/poster.jpg' }
      }
    }]
  });
  assert.equal(kitsuParsed.length, 1);
  assert.equal(kitsuParsed[0].title, 'Attack on Titan');
  assert.equal(kitsuParsed[0].rating, '8.5');
  assert.equal(kitsuParsed[0].isAnime, true);
});

test('mergeAndDedupeMedia keeps reliable TMDB poster/backdrop over dead cdn1.movieland.af URLs', () => {
  const ml = parseMovieLandItem({
    uid: 'ml-hp',
    title: 'Harry Potter',
    secondary_title: 'هری پاتر',
    release_year: 2026,
    rating: 7.9,
    thumbnail_url: 'https://cdn1.movieland.af/images/2026/dead-thumb.jpg',
    cover_url: 'https://cdn1.movieland.af/images/2026/dead-cover.jpg',
    dubbed: true
  }, 'tv');
  assert.equal(ml.posterUrl, '');
  assert.equal(ml.backdropUrl, '');

  const sf = {
    id: 12345,
    tmdbId: 12345,
    title: 'Harry Potter',
    titleEn: 'Harry Potter',
    mediaType: 'tv',
    type: 'Series',
    year: '2026',
    rating: '7.9',
    posterUrl: 'https://image.tmdb.org/t/p/w342/hp.jpg',
    backdropUrl: 'https://image.tmdb.org/t/p/w1280/hp-bg.jpg'
  };
  const merged = mergeAndDedupeMedia([sf], [ml]);
  assert.equal(merged.length, 1);
  assert.equal(merged[0].posterUrl, 'https://image.tmdb.org/t/p/w342/hp.jpg');
  assert.equal(merged[0].backdropUrl, 'https://image.tmdb.org/t/p/w1280/hp-bg.jpg');
  assert.equal(merged[0].dubbed, true);
});

test('normalizeTitleKey unifies Persian/Arabic variants and strips ZWNJ', () => {
  const { normalizeTitleKey } = require('../src/movieland');
  assert.equal(normalizeTitleKey('خواب‌نما'), normalizeTitleKey('خواب نما'));
  assert.equal(normalizeTitleKey('هاي كپي'), normalizeTitleKey('های کپی'));
});

test('all 40 country flag PNGs + Lion-and-Sun IR flag exist and have valid PNG headers', () => {
  const flagsDir = path.resolve(__dirname, '..', 'assets', 'flags');
  const files = fs.readdirSync(flagsDir).filter((f) => f.endsWith('.png'));
  assert.ok(files.length >= 40, `Expected >= 40 flag PNGs, got ${files.length}`);
  const pngSig = Buffer.from([0x89, 0x50, 0x4e, 0x47]);
  for (const f of files) {
    const buf = fs.readFileSync(path.join(flagsDir, f));
    assert.ok(buf.subarray(0, 4).equals(pngSig), `Invalid PNG signature: ${f}`);
  }
  const irBuf = fs.readFileSync(path.resolve(__dirname, '..', 'assets', 'ic_flag_ir.png'));
  assert.ok(irBuf.subarray(0, 4).equals(pngSig));
});

test('parseMovieLandItem preserves imdb_id for TMDB find poster enrichment', () => {
  const item = parseMovieLandItem({
    uid: 'ml-imdb',
    title: 'Sample Movie',
    secondary_title: 'فیلم نمونه',
    imdb_id: 'tt1375666',
    release_year: 2010
  }, 'movie');
  assert.equal(item.imdbId, 'tt1375666');
});
