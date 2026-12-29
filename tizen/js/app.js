/* TvEasy Samsung Smart TV (Tizen 3.0-8.0+) — Strict ES5 Compatible */
(function () {
  'use strict';

  var STORAGE_KEY = 'tveasy_tizen_v09';
  var SWEETFOX_BASE = 'https://sweetfox.st';
  var MOVIELAND_GQL = 'https://api.movieland.af/graphql';
  var TMDB_IMG_W342 = 'https://image.tmdb.org/t/p/w342/';
  var TMDB_IMG_W1280 = 'https://image.tmdb.org/t/p/w1280/';

  var I18N = {
    fa: {
      nav_tv: 'تلویزیون زنده',
      nav_sports: 'ورزش',
      nav_cartoons: 'کارتون و انیمه',
      nav_movies: 'فیلم و سریال',
      nav_custom: 'شخصی',
      nav_settings: 'تنظیمات',
      trending_title: 'ترندهای روز',
      countries: 'کشورها',
      watch_now: '▶ پخش زنده',
      play_now: '▶ پخش',
      servers_btn: 'انتخاب سرور',
      fav_toggle: 'علاقه‌مندی',
      remote_hint: 'OK: پخش • ↑/↓: جابجایی • CH+/CH-: تعویض کانال • ◄/►: سرور بعدی • Return: خروج',
      third_country_note: '* کانال‌های این کشور از قبل بارگذاری نشده‌اند. برای دریافت لیست روی OK بزنید.',
      sports_title: 'برنامه بازی‌ها و پخش زنده',
      cartoons_title: 'کارتون و انیمه',
      movies_title: 'فیلم و سریال',
      search: 'جستجو',
      search_movies_ph: 'جستجوی فیلم یا سریال...',
      search_cartoons_ph: 'جستجوی کارتون یا انیمه...',
      media_all: 'همه',
      media_movies: 'فیلم',
      media_series: 'سریال',
      media_iranian: 'ایرانی',
      media_dubbed: 'دوبله فارسی',
      cartoons_anime: 'انیمه',
      cartoons_animations: 'انیمیشن',
      cartoons_tv: 'کانال کودک',
      refresh: 'بروزرسانی',
      custom_title: 'کانال‌های شخصی و لیست GitHub / M3U',
      custom_name_ph: 'نام لیست یا کانال',
      add: 'افزودن',
      lang_label: 'زبان',
      theme_label: 'تم',
      theme_dark: 'تیره',
      theme_light: 'روشن',
      font_label: 'اندازه فونت',
      font_custom_label: 'مقیاس فونت دلخواه',
      half_price_label: 'اولویت با سرورهای نیم‌بها (ایران)',
      prev: 'قبلی',
      next_srv: 'سرور بعدی',
      next: 'بعدی',
      play_pause: 'پخش / توقف',
      close: 'خروج',
      apply: 'اعمال',
      add_country: '+ افزودن کشور',
      set_general: 'عمومی',
      set_playback: 'پخش',
      set_about: 'درباره',
      loading: 'در حال بارگذاری...',
      no_stream: 'استریم قابل پخش پیدا نشد',
      no_results: 'موردی پیدا نشد',
      choose_server: 'انتخاب سرور پخش',
      server_iran: 'سرور ایران (MovieLand) * — پخش مستقیم داخلی',
      server_foreign: 'سرور خارج (SweetFox) — پلیر وب با چند سرور',
      iran_half_price_note: '* سرورهای دارای پرچم ایران داخل کشور نیم‌بها محسوب می‌شوند.',
      pick_season: 'انتخاب فصل',
      pick_episode: 'انتخاب قسمت',
      season_lbl: 'فصل ',
      episode_lbl: 'قسمت '
    },
    en: {
      nav_tv: 'Live TV',
      nav_sports: 'Sports',
      nav_cartoons: 'Cartoons',
      nav_movies: 'Movies',
      nav_custom: 'Custom',
      nav_settings: 'Settings',
      trending_title: 'New & Popular',
      countries: 'Countries',
      watch_now: '▶ Watch Live',
      play_now: '▶ Play',
      servers_btn: 'More Info',
      fav_toggle: 'Favorite',
      remote_hint: 'OK: Play • ↑/↓: Navigate • CH+/CH-: Channel • ◄/►: Next Server • Return: Back',
      third_country_note: '* Channels for this country are not preloaded. Press Refresh to fetch.',
      sports_title: 'Live Sports Schedule & Broadcasters',
      cartoons_title: 'Cartoons & Anime',
      movies_title: 'Movies & Series',
      search: 'Search',
      search_movies_ph: 'Search movies or series...',
      search_cartoons_ph: 'Search cartoons or anime...',
      media_all: 'All',
      media_movies: 'Movies',
      media_series: 'Series',
      media_iranian: 'Iranian',
      media_dubbed: 'Persian Dub',
      cartoons_anime: 'Anime',
      cartoons_animations: 'Animations',
      cartoons_tv: 'Kids TV',
      refresh: 'Refresh',
      custom_title: 'Custom Channels & GitHub / M3U Lists',
      custom_name_ph: 'Playlist or channel name',
      add: 'Add',
      lang_label: 'Language',
      theme_label: 'Theme',
      theme_dark: 'Dark',
      theme_light: 'Light',
      font_label: 'Font Size',
      font_custom_label: 'Custom Font Scale',
      half_price_label: 'Prioritize Iran half-price servers',
      prev: 'Prev',
      next_srv: 'Next Server',
      next: 'Next',
      play_pause: 'Play / Pause',
      close: 'Close',
      apply: 'Apply',
      add_country: '+ Add Country',
      set_general: 'General',
      set_playback: 'Playback',
      set_about: 'About',
      loading: 'Loading...',
      no_stream: 'No playable stream found',
      no_results: 'No results found',
      choose_server: 'Choose Watch Server',
      server_iran: 'Iran Server (MovieLand) * — Direct Native HLS',
      server_foreign: 'Foreign Server (SweetFox) — Multi-Server Web Player',
      iran_half_price_note: '* Servers marked with the Iran flag count as half-price domestic traffic inside Iran.',
      pick_season: 'Select Season',
      pick_episode: 'Select Episode',
      season_lbl: 'Season ',
      episode_lbl: 'Episode '
    }
  };

  var ALL_COUNTRIES = [
    { code: 'IR_SAT', fa: 'ماهواره ایران', en: 'Iran Satellite' },
    { code: 'IR', fa: 'ایران (ملی)', en: 'Iran (National)' },
    { code: 'TR', fa: 'ترکیه', en: 'Turkey' },
    { code: 'SPORTS', fa: 'ورزش', en: 'Sports' },
    { code: 'KIDS', fa: 'کودک و کارتون', en: 'Kids & Cartoons' },
    { code: 'US', fa: 'آمریکا', en: 'United States' },
    { code: 'UK', fa: 'بریتانیا', en: 'United Kingdom' },
    { code: 'DE', fa: 'آلمان', en: 'Germany' },
    { code: 'FR', fa: 'فرانسه', en: 'France' },
    { code: 'AE', fa: 'امارات', en: 'UAE' },
    { code: 'ES', fa: 'اسپانیا', en: 'Spain' },
    { code: 'IT', fa: 'ایتالیا', en: 'Italy' },
    { code: 'RU', fa: 'روسیه', en: 'Russia' },
    { code: 'NL', fa: 'هلند', en: 'Netherlands' },
    { code: 'CA', fa: 'کانادا', en: 'Canada' },
    { code: 'AU', fa: 'استرالیا', en: 'Australia' },
    { code: 'BR', fa: 'برزیل', en: 'Brazil' },
    { code: 'AR', fa: 'آرژانتین', en: 'Argentina' },
    { code: 'IN', fa: 'هند', en: 'India' },
    { code: 'JP', fa: 'ژاپن', en: 'Japan' },
    { code: 'KR', fa: 'کره جنوبی', en: 'South Korea' },
    { code: 'SA', fa: 'عربستان', en: 'Saudi Arabia' },
    { code: 'IQ', fa: 'عراق', en: 'Iraq' },
    { code: 'AF', fa: 'افغانستان', en: 'Afghanistan' },
    { code: 'AZ', fa: 'آذربایجان', en: 'Azerbaijan' },
    { code: 'SE', fa: 'سوئد', en: 'Sweden' },
    { code: 'CH', fa: 'سوئیس', en: 'Switzerland' },
    { code: 'PL', fa: 'لهستان', en: 'Poland' },
    { code: 'GR', fa: 'یونان', en: 'Greece' },
    { code: 'PT', fa: 'پرتغال', en: 'Portugal' },
    { code: 'EG', fa: 'مصر', en: 'Egypt' },
    { code: 'PK', fa: 'پاکستان', en: 'Pakistan' },
    { code: 'MX', fa: 'مکزیک', en: 'Mexico' },
    { code: 'CN', fa: 'چین', en: 'China' },
    { code: 'NO', fa: 'نروژ', en: 'Norway' },
    { code: 'FI', fa: 'فنلاند', en: 'Finland' },
    { code: 'AT', fa: 'اتریش', en: 'Austria' },
    { code: 'BE', fa: 'بلژیک', en: 'Belgium' },
    { code: 'DK', fa: 'دانمارک', en: 'Denmark' },
    { code: 'IE', fa: 'ایرلند', en: 'Ireland' },
    { code: 'NZ', fa: 'نیوزیلند', en: 'New Zealand' },
    { code: 'ZA', fa: 'آفریقای جنوبی', en: 'South Africa' },
    { code: 'UA', fa: 'اوکراین', en: 'Ukraine' },
    { code: 'RO', fa: 'رومانی', en: 'Romania' }
  ];
  var DEFAULT_ENABLED = ['IR_SAT', 'IR', 'TR', 'SPORTS', 'KIDS', 'US', 'UK', 'DE', 'FR', 'AE', 'ES', 'IT', 'CA', 'SA', 'IQ', 'AF'];
  var IRAN_HALF_PRICE_HOSTS = ['telewebion.ir', 'telewebion.com', 'irib.ir', 'aparat.com', 'aparatsport.com', 'anten.ir', 'namava.ir', 'filimo.com', 'movieland.af', '.ir'];

  var state = loadState();
  var starterChannels = [];
  var activeCountry = 'IR_SAT';
  var visibleChannels = [];
  var activeChannel = null;
  var activeChannelIdx = 0;
  var activeServerIdx = 0;
  var activeMovieFilter = 'all';
  var activeCartoonFilter = 'all';
  var moviesLoadedOnce = false;
  var cartoonsLoadedOnce = false;
  var hlsInstance = null;
  var playerOpen = false;
  var isVodMode = false;
  var portalOpen = false;
  var vodModalOpen = false;
  var countryModalOpen = false;
  var usingAvplay = false;
  var hudTimer = null;
  var vodTimeTimer = null;
  var workingCountrySet = {};

  function loadState() {
    var def = { lang: 'fa', theme: 'dark', fontScale: 1.0, preferIranHp: false, favorites: [], customItems: [], enabledCountries: DEFAULT_ENABLED.slice() };
    try {
      var raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        var p = JSON.parse(raw);
        for (var k in p) { if (p.hasOwnProperty(k)) def[k] = p[k]; }
      }
    } catch (e) {}
    return def;
  }

  function saveState() {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); } catch (e) {}
  }

  function t(key) {
    var dict = I18N[state.lang] || I18N.en;
    return dict[key] || I18N.en[key] || key;
  }

  function isHalfPriceUrl(url) {
    var low = String(url || '').toLowerCase();
    for (var i = 0; i < IRAN_HALF_PRICE_HOSTS.length; i++) {
      if (low.indexOf(IRAN_HALF_PRICE_HOSTS[i]) !== -1) return true;
    }
    return false;
  }

  function rewriteGithubUrl(url) {
    var u = String(url || '').trim();
    var m = u.match(/^https?:\/\/github\.com\/([^\/]+)\/([^\/]+)\/blob\/([^\/]+)\/(.+)$/i);
    if (m) return 'https://raw.githubusercontent.com/' + m[1] + '/' + m[2] + '/' + m[3] + '/' + m[4];
    return u;
  }

  function normKey(s) {
    return String(s || '')
      .replace(/ي/g, 'ی')
      .replace(/ك/g, 'ک')
      .replace(/[\u200c\u200d\u200e\u200f]/g, '')
      .toLowerCase()
      .replace(/[^a-z0-9\u0600-\u06ff]+/g, '');
  }

  function isBrokenPoster(url) {
    return /^https?:\/\/cdn\d*\.movieland\.af\//i.test(String(url || ''));
  }

  function xhrGet(url, cb) {
    var x = new XMLHttpRequest();
    x.open('GET', url, true);
    x.timeout = 10000;
    x.onreadystatechange = function () {
      if (x.readyState === 4) {
        if (x.status >= 200 && x.status < 300) cb(null, x.responseText);
        else cb(new Error('HTTP ' + x.status), null);
      }
    };
    x.ontimeout = function () { cb(new Error('timeout'), null); };
    x.onerror = function () { cb(new Error('network'), null); };
    try { x.send(); } catch (e) { cb(e, null); }
  }

  function movielandGql(query, variables, cb) {
    var x = new XMLHttpRequest();
    x.open('POST', MOVIELAND_GQL, true);
    x.setRequestHeader('Content-Type', 'application/json');
    x.setRequestHeader('Accept', 'application/json');
    x.timeout = 10000;
    x.onreadystatechange = function () {
      if (x.readyState === 4) {
        if (x.status >= 200 && x.status < 300) {
          try {
            var j = JSON.parse(x.responseText);
            cb(null, j && j.data ? j.data : {});
          } catch (e) { cb(e, null); }
        } else { cb(new Error('HTTP ' + x.status), null); }
      }
    };
    x.ontimeout = function () { cb(new Error('timeout'), null); };
    x.onerror = function () { cb(new Error('network'), null); };
    try { x.send(JSON.stringify({ query: query, variables: variables || {} })); } catch (e2) { cb(e2, null); }
  }

  function formatSec(sec) {
    var s = Math.floor(Number(sec) || 0);
    if (s < 0) s = 0;
    var h = Math.floor(s / 3600);
    var m = Math.floor((s % 3600) / 60);
    var r = s % 60;
    var mm = (m < 10 ? '0' : '') + m;
    var rr = (r < 10 ? '0' : '') + r;
    return h > 0 ? (h + ':' + mm + ':' + rr) : (mm + ':' + rr);
  }

  function applySettings() {
    var appEl = document.getElementById('app');
    appEl.className = 'app ' + (state.theme === 'light' ? 'light' : 'dark');
    appEl.style.fontSize = Math.round(24 * (state.fontScale || 1)) + 'px';
    document.documentElement.lang = state.lang;
    document.documentElement.dir = state.lang === 'fa' ? 'rtl' : 'ltr';

    var i18nEls = document.querySelectorAll('[data-i18n]');
    for (var i = 0; i < i18nEls.length; i++) {
      i18nEls[i].textContent = t(i18nEls[i].getAttribute('data-i18n'));
    }
    var phEls = document.querySelectorAll('[data-i18n-ph]');
    for (var j = 0; j < phEls.length; j++) {
      phEls[j].setAttribute('placeholder', t(phEls[j].getAttribute('data-i18n-ph')));
    }
    document.getElementById('fontReadout').textContent = Math.round((state.fontScale || 1) * 100) + '%';
    document.getElementById('btnToggleIranHp').textContent = state.preferIranHp ? 'ON' : 'OFF';
    renderCountries();
    renderChannels();
    renderCustom();
  }

  function sortServers(servers) {
    var arr = (servers || []).slice();
    if (state.preferIranHp) {
      arr.sort(function (a, b) {
        return (isHalfPriceUrl(a.url) ? 0 : 1) - (isHalfPriceUrl(b.url) ? 0 : 1);
      });
    }
    return arr;
  }

  function flagHtml(code) {
    var upper = String(code || '').toUpperCase();
    if (upper === 'IR' || upper === 'IR_SAT') return '<img class="tz-flag-img" src="img/flags/ir.png" alt="IR" />';
    if (upper === 'SPORTS') return '<span class="tz-flag-badge">⚽</span>';
    if (upper === 'KIDS') return '<span class="tz-flag-badge">★</span>';
    if (upper === 'FAV') return '<span class="tz-flag-badge">♥</span>';
    if (upper === 'CUSTOM') return '<span class="tz-flag-badge">+</span>';
    return '<img class="tz-flag-img" src="img/flags/' + upper.toLowerCase() + '.png" alt="' + upper + '" onerror="this.style.display=\'none\'" />';
  }

  function renderCountries() {
    var host = document.getElementById('countryList');
    host.innerHTML = '';
    var favBtn = document.createElement('button');
    favBtn.className = 'country-pill focusable' + (activeCountry === 'FAV' ? ' selected' : '');
    favBtn.innerHTML = flagHtml('FAV') + '<span>' + (state.lang === 'fa' ? 'علاقه‌مندی‌ها' : 'Favorites') + '</span>';
    favBtn.onclick = function () { activeCountry = 'FAV'; renderCountries(); renderChannels(); };
    host.appendChild(favBtn);

    var enMap = {};
    var enArr = state.enabledCountries && state.enabledCountries.length ? state.enabledCountries : DEFAULT_ENABLED;
    for (var e = 0; e < enArr.length; e++) enMap[enArr[e]] = true;
    for (var i = 0; i < ALL_COUNTRIES.length; i++) {
      if (!enMap[ALL_COUNTRIES[i].code]) continue;
      (function (c) {
        var btn = document.createElement('button');
        btn.className = 'country-pill focusable' + (c.code === activeCountry ? ' selected' : '');
        btn.innerHTML = flagHtml(c.code) + '<span>' + (state.lang === 'fa' ? c.fa : c.en) + '</span>';
        btn.onclick = function () { activeCountry = c.code; renderCountries(); renderChannels(); };
        host.appendChild(btn);
      })(ALL_COUNTRIES[i]);
    }
    var addBtn = document.createElement('button');
    addBtn.className = 'country-pill add-country focusable';
    addBtn.textContent = t('add_country');
    addBtn.onclick = openCountryModal;
    host.appendChild(addBtn);
  }

  function openCountryModal() {
    workingCountrySet = {};
    var enArr = state.enabledCountries && state.enabledCountries.length ? state.enabledCountries : DEFAULT_ENABLED;
    for (var e = 0; e < enArr.length; e++) workingCountrySet[enArr[e]] = true;
    renderCountryModalGrid();
    countryModalOpen = true;
    document.getElementById('countryModal').className = 'tz-modal';
  }

  function closeCountryModal() {
    countryModalOpen = false;
    document.getElementById('countryModal').className = 'tz-modal hidden';
  }

  function renderCountryModalGrid() {
    var grid = document.getElementById('countryModalGrid');
    grid.innerHTML = '';
    for (var i = 0; i < ALL_COUNTRIES.length; i++) {
      (function (c) {
        var sel = Boolean(workingCountrySet[c.code]);
        var tile = document.createElement('button');
        tile.className = 'tz-country-tile focusable' + (sel ? ' selected' : '');
        tile.innerHTML = flagHtml(c.code) + '<span>' + (state.lang === 'fa' ? c.fa : c.en) + (sel ? '  ✓' : '  +') + '</span>';
        tile.onclick = function () {
          if (workingCountrySet[c.code]) delete workingCountrySet[c.code];
          else workingCountrySet[c.code] = true;
          renderCountryModalGrid();
        };
        grid.appendChild(tile);
      })(ALL_COUNTRIES[i]);
    }
  }

  function getChannelsFor(code) {
    var out = [];
    if (code === 'FAV') {
      var favMap = {};
      for (var f = 0; f < state.favorites.length; f++) favMap[state.favorites[f]] = true;
      for (var i = 0; i < starterChannels.length; i++) {
        if (favMap[starterChannels[i].name]) out.push(starterChannels[i]);
      }
      return out;
    }
    if (code === 'CUSTOM') {
      for (var c = 0; c < state.customItems.length; c++) {
        out.push({ name: state.customItems[c].name, country: 'CUSTOM', category: 'CUSTOM', servers: [{ url: state.customItems[c].url, sourceName: 'Custom' }] });
      }
      return out;
    }
    for (var j = 0; j < starterChannels.length; j++) {
      var ch = starterChannels[j];
      var cat = String(ch.category || '').toUpperCase();
      if (ch.country === code || (code === 'SPORTS' && cat === 'SPORTS') || (code === 'KIDS' && cat === 'KIDS')) {
        out.push(ch);
      }
    }
    return out;
  }

  function renderChannels() {
    var titleEl = document.getElementById('activeCountryTitle');
    for (var k = 0; k < ALL_COUNTRIES.length; k++) {
      if (ALL_COUNTRIES[k].code === activeCountry) titleEl.textContent = state.lang === 'fa' ? ALL_COUNTRIES[k].fa : ALL_COUNTRIES[k].en;
    }
    visibleChannels = getChannelsFor(activeCountry);
    document.getElementById('channelCount').textContent = String(visibleChannels.length);
    var noteEl = document.getElementById('thirdCountryNote');
    var isThird = visibleChannels.length === 0 && activeCountry !== 'FAV' && activeCountry !== 'CUSTOM';
    noteEl.className = isThird ? 'note-bar' : 'note-bar hidden';

    var host = document.getElementById('channelList');
    host.innerHTML = '';
    for (var i = 0; i < visibleChannels.length; i++) {
      (function (ch, idx) {
        var btn = document.createElement('button');
        btn.className = 'list-item focusable' + (idx === activeChannelIdx ? ' selected' : '');
        var spanName = document.createElement('span');
        spanName.textContent = ch.name;
        var spanSrv = document.createElement('span');
        spanSrv.className = 'srv-tag';
        spanSrv.textContent = (ch.servers ? ch.servers.length : 1) + ' srv';
        btn.appendChild(spanName);
        btn.appendChild(spanSrv);
        btn.onfocus = function () { updateSpotlight(ch, idx); };
        btn.onclick = function () { updateSpotlight(ch, idx); openPlayer(ch, idx, 0); };
        host.appendChild(btn);
      })(visibleChannels[i], i);
    }
    if (visibleChannels.length > 0) updateSpotlight(visibleChannels[0], 0);
  }

  function updateSpotlight(ch, idx) {
    activeChannel = ch;
    activeChannelIdx = idx;
    var parts = String(ch.name || 'TV').split(/\s+/);
    var mono = parts[0].charAt(0) + (parts[1] ? parts[1].charAt(0) : '');
    document.getElementById('spotMonogram').textContent = mono.toUpperCase();
    document.getElementById('spotName').textContent = ch.name;
    document.getElementById('spotMeta').textContent = (ch.country || '') + ' • ' + (ch.category || 'GENERAL');
    document.getElementById('spotServers').textContent = (ch.servers ? ch.servers.length : 1) + (state.lang === 'fa' ? ' سرور پشتیبان آماده' : ' backup servers ready');
    var isFav = state.favorites.indexOf(ch.name) !== -1;
    document.getElementById('btnSpotFav').textContent = (isFav ? '★ ' : '☆ ') + t('fav_toggle');
  }

  function showHud() {
    var hud = document.getElementById('playerHud');
    hud.className = 'player-hud';
    if (hudTimer) clearTimeout(hudTimer);
    hudTimer = setTimeout(function () {
      if (playerOpen) hud.className = 'player-hud hidden';
    }, 4500);
  }

  function stopPlaybackEngines() {
    if (vodTimeTimer) { clearInterval(vodTimeTimer); vodTimeTimer = null; }
    if (hlsInstance) { try { hlsInstance.destroy(); } catch (e) {} hlsInstance = null; }
    var video = document.getElementById('hlsVideo');
    video.pause();
    video.removeAttribute('src');
    video.className = 'hls-video hidden';
    var avObj = document.getElementById('av-player');
    avObj.className = 'av-player hidden';
    if (usingAvplay && window.webapis && window.webapis.avplay) {
      try { window.webapis.avplay.stop(); } catch (e1) {}
      try { window.webapis.avplay.close(); } catch (e2) {}
    }
    usingAvplay = false;
  }

  function closePlayer() {
    stopPlaybackEngines();
    playerOpen = false;
    isVodMode = false;
    document.getElementById('playerOverlay').className = 'player-overlay hidden';
    if (hudTimer) clearTimeout(hudTimer);
  }

  function openPlayer(ch, idx, srvIdx) {
    if (!ch || !ch.servers || !ch.servers.length) return;
    closePortal();
    isVodMode = false;
    activeChannel = ch;
    activeChannelIdx = idx;
    var srvs = sortServers(ch.servers);
    activeServerIdx = srvIdx % srvs.length;
    var srv = srvs[activeServerIdx];

    playerOpen = true;
    document.getElementById('hudModeBadge').textContent = 'LIVE';
    document.getElementById('hudModeBadge').className = 'live-badge';
    document.getElementById('hudLiveActions').className = 'hud-actions';
    document.getElementById('hudVodActions').className = 'hud-actions hidden';
    document.getElementById('playerOverlay').className = 'player-overlay';
    document.getElementById('hudChannelName').textContent = ch.name;
    document.getElementById('hudServerInfo').textContent = 'S' + (activeServerIdx + 1) + '/' + srvs.length + (isHalfPriceUrl(srv.url) ? ' IR*' : '');
    document.getElementById('hudStatus').textContent = t('loading');
    showHud();
    playStreamUrl(srv.url, function () { failoverNextServer(ch, idx, srvIdx); });
  }

  function playDirectVod(title, streamUrl, isIranHp) {
    if (!streamUrl) return;
    closePortal();
    closeVodModal();
    isVodMode = true;
    playerOpen = true;
    document.getElementById('hudModeBadge').textContent = 'VOD';
    document.getElementById('hudModeBadge').className = 'live-badge vod-badge';
    document.getElementById('hudLiveActions').className = 'hud-actions hidden';
    document.getElementById('hudVodActions').className = 'hud-actions';
    document.getElementById('hudVodTime').textContent = '00:00 / 00:00';
    document.getElementById('playerOverlay').className = 'player-overlay';
    document.getElementById('hudChannelName').textContent = title;
    document.getElementById('hudServerInfo').textContent = isIranHp ? 'IR * (MovieLand)' : 'Direct HLS';
    document.getElementById('hudStatus').textContent = t('loading');
    showHud();
    playStreamUrl(streamUrl, function () { document.getElementById('hudStatus').textContent = t('no_stream'); });
    vodTimeTimer = setInterval(updateVodTimeText, 1000);
  }

  function updateVodTimeText() {
    if (!playerOpen || !isVodMode) return;
    var lbl = document.getElementById('hudVodTime');
    if (usingAvplay && window.webapis && window.webapis.avplay) {
      try {
        lbl.textContent = formatSec((window.webapis.avplay.getCurrentTime() || 0) / 1000) + ' / ' + formatSec((window.webapis.avplay.getDuration() || 0) / 1000);
        return;
      } catch (e) {}
    }
    var video = document.getElementById('hlsVideo');
    lbl.textContent = formatSec(video.currentTime || 0) + ' / ' + formatSec(video.duration || 0);
  }

  function seekVodBy(deltaSec) {
    if (!playerOpen || !isVodMode) return;
    showHud();
    if (usingAvplay && window.webapis && window.webapis.avplay) {
      try {
        if (deltaSec > 0) window.webapis.avplay.jumpForward(deltaSec * 1000);
        else window.webapis.avplay.jumpBackward(Math.abs(deltaSec) * 1000);
      } catch (e) {}
      return;
    }
    var video = document.getElementById('hlsVideo');
    var nextT = (video.currentTime || 0) + deltaSec;
    if (nextT < 0) nextT = 0;
    if (video.duration && nextT > video.duration) nextT = video.duration;
    video.currentTime = nextT;
  }

  function toggleVodPlayPause() {
    if (!playerOpen || !isVodMode) return;
    showHud();
    if (usingAvplay && window.webapis && window.webapis.avplay) {
      try {
        if (window.webapis.avplay.getState() === 'PLAYING') window.webapis.avplay.pause();
        else window.webapis.avplay.play();
      } catch (e) {}
      return;
    }
    var video = document.getElementById('hlsVideo');
    if (video.paused) video.play();
    else video.pause();
  }

  function playStreamUrl(url, onFail) {
    stopPlaybackEngines();
    if (window.webapis && window.webapis.avplay) {
      try {
        document.getElementById('av-player').className = 'av-player';
        usingAvplay = true;
        window.webapis.avplay.open(url);
        window.webapis.avplay.setDisplayRect(0, 0, 1920, 1080);
        window.webapis.avplay.setListener({
          onbufferingcomplete: function () { document.getElementById('hudStatus').textContent = 'Playing (AVPlay)'; },
          onerror: function () { if (onFail) onFail(); }
        });
        window.webapis.avplay.prepareAsync(function () {
          try { window.webapis.avplay.play(); } catch (ep) { if (onFail) onFail(); }
        }, function () { if (onFail) onFail(); });
        return;
      } catch (e) { usingAvplay = false; }
    }
    var video = document.getElementById('hlsVideo');
    video.className = 'hls-video';
    if (window.Hls && window.Hls.isSupported() && url.indexOf('.m3u8') !== -1) {
      hlsInstance = new window.Hls({ enableWorker: false, lowLatencyMode: false });
      hlsInstance.loadSource(url);
      hlsInstance.attachMedia(video);
      hlsInstance.on(window.Hls.Events.MANIFEST_PARSED, function () {
        document.getElementById('hudStatus').textContent = 'Playing (HLS.js)';
        video.play();
      });
      hlsInstance.on(window.Hls.Events.ERROR, function (_e, data) {
        if (data && data.fatal && onFail) onFail();
      });
    } else {
      video.src = url;
      video.play();
      video.onerror = function () { if (onFail) onFail(); };
    }
  }

  function failoverNextServer(ch, idx, prevSrvIdx) {
    if (!playerOpen || isVodMode || !ch || !ch.servers) return;
    if (prevSrvIdx + 1 < ch.servers.length) openPlayer(ch, idx, prevSrvIdx + 1);
    else document.getElementById('hudStatus').textContent = t('no_stream');
  }

  /* ---- SweetFox / MovieLand / Kitsu Media Parsing & Cinema Spatial Rendering ---- */

  function parseTmdbList(jsonText) {
    var out = [];
    try {
      var root = JSON.parse(jsonText);
      var arr = root && root.results ? root.results : [];
      for (var i = 0; i < arr.length; i++) {
        var o = arr[i];
        var tid = Number(o.id || 0);
        if (!tid) continue;
        var mt = o.media_type === 'tv' || (!o.title && o.name) ? 'tv' : 'movie';
        var poster = o.poster_path ? (TMDB_IMG_W342 + o.poster_path) : '';
        var backdrop = o.backdrop_path ? (TMDB_IMG_W1280 + o.backdrop_path) : poster;
        var yr = String(o.release_date || o.first_air_date || '').slice(0, 4);
        var rt = o.vote_average ? Number(o.vote_average).toFixed(1) : '';
        var titleFa = o.title || o.name || '';
        var titleEn = o.original_title || o.original_name || titleFa;
        out.push({
          title: state.lang === 'fa' ? (titleFa || titleEn) : (titleEn || titleFa),
          titleEn: titleEn,
          titleFa: titleFa,
          overview: o.overview || '',
          mediaType: mt,
          tmdbId: tid,
          mlUid: '',
          mlSlug: '',
          posterUrl: poster,
          backdropUrl: backdrop,
          year: yr,
          rating: rt,
          isIranian: o.original_language === 'fa',
          dubbed: false,
          source: 'sf'
        });
      }
    } catch (e) {}
    return out;
  }

  function parseMovieLandEntity(o, forcedMt) {
    if (!o) return null;
    var mt = forcedMt || (o.__typename === 'SeriesEntity' ? 'tv' : 'movie');
    var titleFa = o.title || o.secondary_title || '';
    var titleEn = o.secondary_title || o.title || '';
    var rawThumb = o.thumbnail_url || o.cover_url || '';
    var rawCover = o.cover_url || rawThumb;
    var poster = rawThumb && !isBrokenPoster(rawThumb) ? rawThumb : '';
    var backdrop = rawCover && !isBrokenPoster(rawCover) ? rawCover : poster;
    var cName = o.country && o.country.name ? String(o.country.name).toLowerCase() : '';
    var isIr = cName.indexOf('iran') !== -1 || cName.indexOf('ایران') !== -1;
    return {
      title: state.lang === 'fa' ? (titleFa || titleEn) : (titleEn || titleFa),
      titleEn: titleEn,
      titleFa: titleFa,
      overview: '',
      mediaType: mt,
      tmdbId: 0,
      mlUid: o.uid || '',
      mlSlug: o.slug || '',
      posterUrl: poster,
      backdropUrl: backdrop,
      year: o.release_year ? String(o.release_year) : '',
      rating: o.rating ? String(o.rating) : '',
      isIranian: isIr,
      dubbed: Boolean(o.dubbed || o.bilingual),
      source: 'ml'
    };
  }

  function parseKitsuList(jsonText) {
    var out = [];
    try {
      var root = JSON.parse(jsonText);
      var arr = root && root.data ? root.data : [];
      for (var i = 0; i < arr.length; i++) {
        var attr = arr[i].attributes || {};
        var titles = attr.titles || {};
        var title = attr.canonicalTitle || titles.en || titles.en_jp || '';
        if (!title) continue;
        var pi = attr.posterImage || {};
        var ci = attr.coverImage || {};
        var poster = pi.large || pi.medium || pi.small || pi.original || '';
        var backdrop = ci.large || ci.original || poster;
        var yr = String(attr.startDate || '').slice(0, 4);
        var rt = attr.averageRating ? (Number(attr.averageRating) / 10).toFixed(1) : '';
        out.push({
          title: title,
          titleEn: title,
          titleFa: title,
          overview: attr.synopsis ? String(attr.synopsis).slice(0, 180) : '',
          mediaType: attr.subtype === 'movie' ? 'movie' : 'tv',
          tmdbId: 0,
          mlUid: '',
          mlSlug: '',
          posterUrl: poster,
          backdropUrl: backdrop,
          year: yr,
          rating: rt,
          isIranian: false,
          dubbed: false,
          source: 'kitsu'
        });
      }
    } catch (e) {}
    return out;
  }

  function mergeMedia(listA, listB) {
    var map = {};
    var out = [];
    function ingest(arr) {
      for (var i = 0; i < arr.length; i++) {
        var it = arr[i];
        if (!it) continue;
        var k = it.mediaType + ':' + normKey(it.titleEn || it.title);
        if (map[k]) {
          var ex = map[k];
          if (!ex.tmdbId && it.tmdbId) ex.tmdbId = it.tmdbId;
          if (!ex.mlUid && it.mlUid) ex.mlUid = it.mlUid;
          if (!ex.mlSlug && it.mlSlug) ex.mlSlug = it.mlSlug;
          if (!ex.posterUrl && it.posterUrl) ex.posterUrl = it.posterUrl;
          if (!ex.backdropUrl && it.backdropUrl) ex.backdropUrl = it.backdropUrl;
          if (!ex.overview && it.overview) ex.overview = it.overview;
          if (it.dubbed) ex.dubbed = true;
          if (it.isIranian) ex.isIranian = true;
        } else {
          map[k] = it;
          out.push(it);
        }
      }
    }
    ingest(listA || []);
    ingest(listB || []);
    return out;
  }

  function renderSpotlightRow(hostId, items) {
    var host = document.getElementById(hostId);
    if (!host) return;
    host.innerHTML = '';
    var withImg = [];
    for (var i = 0; i < items.length; i++) {
      if (items[i] && (items[i].backdropUrl || items[i].posterUrl)) withImg.push(items[i]);
    }
    if (!withImg.length) {
      host.style.display = 'none';
      return;
    }
    host.style.display = 'flex';
    var hero = withImg[0];
    var heroEl = document.createElement('div');
    heroEl.className = 'tz-hero-card focusable';
    heroEl.tabIndex = 0;
    var heroBg = hero.backdropUrl || hero.posterUrl;
    var matchPct = hero.rating ? (Math.min(99, Math.round(Number(hero.rating) * 10 + 18)) + '% Match') : '';
    var desc = hero.overview ? hero.overview.slice(0, 150) : '';
    heroEl.innerHTML =
      '<img class="tz-hero-bg" src="' + heroBg + '" alt=""/>' +
      '<div class="tz-hero-scrim"></div>' +
      '<div class="tz-hero-content">' +
        '<div class="tz-hero-kicker"><span class="tz-hero-dot"></span><span>' + (hero.mediaType === 'tv' ? 'SERIES' : 'FEATURED') + (hero.year ? ' • ' + hero.year : '') + '</span></div>' +
        '<h1 class="tz-hero-title"></h1>' +
        '<div class="tz-hero-meta">' +
          (matchPct ? '<span class="tz-match-pill">' + matchPct + '</span>' : '') +
          (hero.rating ? '<span>★ ' + hero.rating + '</span>' : '') +
          '<span>' + (hero.mediaType === 'tv' ? t('media_series') : t('media_movies')) + '</span>' +
          (hero.isIranian ? '<span>IR</span>' : '') +
        '</div>' +
        (desc ? '<p class="tz-hero-desc"></p>' : '') +
        '<div class="tz-hero-actions">' +
          '<button class="pill-btn white focusable" id="' + hostId + 'Play">' + t('play_now') + '</button>' +
          '<button class="pill-btn ghost focusable" id="' + hostId + 'Info">' + t('servers_btn') + '</button>' +
        '</div>' +
      '</div>';
    heroEl.querySelector('.tz-hero-title').textContent = hero.title;
    var descEl = heroEl.querySelector('.tz-hero-desc');
    if (descEl) descEl.textContent = desc;
    heroEl.onclick = function () { openMediaPicker(hero); };
    host.appendChild(heroEl);

    var playBtn = document.getElementById(hostId + 'Play');
    var infoBtn = document.getElementById(hostId + 'Info');
    if (playBtn) playBtn.onclick = function (ev) { ev.stopPropagation(); openMediaPicker(hero); };
    if (infoBtn) infoBtn.onclick = function (ev) { ev.stopPropagation(); openMediaPicker(hero); };

    // 2 Tall Side Featured Portrait Cards
    for (var s = 1; s < Math.min(3, withImg.length); s++) {
      (function (sideItem) {
        var sc = document.createElement('button');
        sc.className = 'tz-side-card focusable';
        var imgUrl = sideItem.posterUrl || sideItem.backdropUrl;
        var sMatch = sideItem.rating ? ('★ ' + sideItem.rating) : '';
        sc.innerHTML =
          '<img class="tz-side-img" src="' + imgUrl + '" alt=""/>' +
          '<div class="tz-side-scrim"></div>' +
          '<div class="tz-side-meta">' +
            '<div class="tz-side-title"></div>' +
            '<div class="tz-side-sub">' +
              (sMatch ? '<span class="tz-match-pill">' + sMatch + '</span>' : '') +
              '<span>' + (sideItem.year || '') + '</span>' +
            '</div>' +
          '</div>';
        sc.querySelector('.tz-side-title').textContent = sideItem.title;
        sc.onclick = function () { openMediaPicker(sideItem); };
        host.appendChild(sc);
      })(withImg[s]);
    }
  }

  function renderPosterGrid(gridId, statusId, items) {
    var grid = document.getElementById(gridId);
    var status = document.getElementById(statusId);
    grid.innerHTML = '';
    if (!items || !items.length) {
      status.textContent = t('no_results');
      return;
    }
    status.textContent = state.lang === 'fa' ? (items.length + ' عنوان') : (items.length + ' items');
    for (var i = 0; i < items.length; i++) {
      (function (item) {
        var card = document.createElement('button');
        card.className = 'poster-card focusable';
        var fb = document.createElement('div');
        fb.className = 'poster-fallback';
        fb.textContent = item.title;
        card.appendChild(fb);
        if (item.posterUrl) {
          var img = document.createElement('img');
          img.className = 'poster-img';
          img.alt = item.title;
          img.src = item.posterUrl;
          img.onload = function () { fb.style.display = 'none'; };
          img.onerror = function () { img.style.display = 'none'; fb.style.display = 'flex'; };
          card.appendChild(img);
        }
        var badges = document.createElement('div');
        badges.className = 'poster-badges';
        var leftBadge = item.rating ? ('<span class="poster-badge rating">★ ' + item.rating + '</span>') : '<span></span>';
        var rightBadge = '';
        if (item.isIranian) rightBadge = '<span class="poster-badge ir">IR</span>';
        else if (item.dubbed) rightBadge = '<span class="poster-badge ir">DUB</span>';
        badges.innerHTML = leftBadge + rightBadge;
        card.appendChild(badges);

        var meta = document.createElement('div');
        meta.className = 'poster-meta';
        var subParts = [item.mediaType === 'tv' ? t('media_series') : t('media_movies')];
        if (item.year) subParts.push(item.year);
        meta.innerHTML = '<div class="poster-title"></div><div class="poster-sub"></div>';
        meta.firstChild.textContent = item.title;
        meta.lastChild.textContent = subParts.join(' • ');
        card.appendChild(meta);

        card.onclick = function () { openMediaPicker(item); };
        grid.appendChild(card);
      })(items[i]);
    }
  }

  function loadMovies(query) {
    moviesLoadedOnce = true;
    var q = String(query || '').trim();
    var status = document.getElementById('moviesStatus');
    var grid = document.getElementById('moviesGrid');
    status.textContent = t('loading');
    grid.innerHTML = '';

    var sfList = [];
    var mlList = [];
    var pending = 2;
    var lang = state.lang === 'fa' ? 'fa-IR' : 'en-US';

    function finish() {
      pending--;
      if (pending > 0) return;
      var merged = mergeMedia(sfList, mlList);
      if (activeMovieFilter === 'iranian') {
        var irOnly = [];
        for (var i = 0; i < merged.length; i++) { if (merged[i].isIranian) irOnly.push(merged[i]); }
        merged = irOnly;
      } else if (activeMovieFilter === 'dubbed') {
        var dOnly = [];
        for (var j = 0; j < merged.length; j++) { if (merged[j].dubbed) dOnly.push(merged[j]); }
        merged = dOnly;
      }
      renderSpotlightRow('moviesSpotlight', merged);
      renderPosterGrid('moviesGrid', 'moviesStatus', merged.length > 3 && !q ? merged.slice(3) : merged);
    }

    var sfUrl;
    if (q) sfUrl = SWEETFOX_BASE + '/tmdb/search/multi?language=' + lang + '&query=' + encodeURIComponent(q) + '&page=1';
    else if (activeMovieFilter === 'movie') sfUrl = SWEETFOX_BASE + '/tmdb/discover/movie?language=' + lang + '&sort_by=popularity.desc&page=1';
    else if (activeMovieFilter === 'tv') sfUrl = SWEETFOX_BASE + '/tmdb/discover/tv?language=' + lang + '&sort_by=popularity.desc&page=1';
    else sfUrl = SWEETFOX_BASE + '/tmdb/trending/all/week?language=' + lang;

    xhrGet(sfUrl, function (err, txt) {
      if (!err && txt) sfList = parseTmdbList(txt);
      finish();
    });

    if (q) {
      var sq = 'query($term: String) { search(filterInput: {}, paginationInput: { page: 1, pageSize: 18 }, sortingInput: {}, term: $term) { result { __typename ... on MoviesEntity { uid title secondary_title slug release_year rating dubbed bilingual thumbnail_url cover_url country { name } } ... on SeriesEntity { title secondary_title slug release_year rating dubbed thumbnail_url cover_url country { name } } } } }';
      movielandGql(sq, { term: q }, function (err, data) {
        if (!err && data && data.search && data.search.result) {
          for (var i = 0; i < data.search.result.length; i++) {
            var parsed = parseMovieLandEntity(data.search.result[i], null);
            if (parsed) mlList.push(parsed);
          }
        }
        finish();
      });
    } else {
      var fi = {};
      if (activeMovieFilter === 'iranian') fi.countrySlugs = ['iran'];
      if (activeMovieFilter === 'dubbed') fi.dubbed = true;
      var mq = 'query($fi: MediaFilterInput!) { movies(filterInput: $fi, paginationInput: { page: 1, pageSize: 18 }, sortingInput: {}) { movies { uid title secondary_title slug release_year rating dubbed bilingual thumbnail_url cover_url country { name } } } }';
      movielandGql(mq, { fi: fi }, function (err, data) {
        if (!err && data && data.movies && data.movies.movies) {
          for (var i = 0; i < data.movies.movies.length; i++) {
            var pm = parseMovieLandEntity(data.movies.movies[i], 'movie');
            if (pm) mlList.push(pm);
          }
        }
        finish();
      });
    }
  }

  function loadCartoons(query) {
    cartoonsLoadedOnce = true;
    var q = String(query || '').trim();
    var status = document.getElementById('cartoonsStatus');
    var grid = document.getElementById('cartoonsGrid');
    status.textContent = t('loading');
    grid.innerHTML = '';

    if (activeCartoonFilter === 'channels' && !q) {
      document.getElementById('cartoonsSpotlight').style.display = 'none';
      var kidsCh = getChannelsFor('KIDS');
      status.textContent = kidsCh.length + ' channels';
      for (var kc = 0; kc < kidsCh.length; kc++) {
        (function (ch, idx) {
          var card = document.createElement('button');
          card.className = 'poster-card focusable';
          var fb = document.createElement('div');
          fb.className = 'poster-fallback';
          fb.textContent = ch.name;
          card.appendChild(fb);
          card.onclick = function () { visibleChannels = kidsCh; openPlayer(ch, idx, 0); };
          grid.appendChild(card);
        })(kidsCh[kc], kc);
      }
      return;
    }

    var animeList = [];
    var animList = [];
    var mlList = [];
    var pending = 3;
    var lang = state.lang === 'fa' ? 'fa-IR' : 'en-US';

    function finish() {
      pending--;
      if (pending > 0) return;
      var out = [];
      if (activeCartoonFilter === 'anime') out = animeList;
      else if (activeCartoonFilter === 'animations') out = mergeMedia(animList, mlList);
      else if (activeCartoonFilter === 'iranian') {
        var comb = mergeMedia(mlList, animList);
        for (var i = 0; i < comb.length; i++) { if (comb[i].isIranian) out.push(comb[i]); }
      } else if (activeCartoonFilter === 'dubbed') {
        var dcomb = mergeMedia(mlList, animList);
        for (var j = 0; j < dcomb.length; j++) { if (dcomb[j].dubbed) out.push(dcomb[j]); }
      } else {
        out = mergeMedia(animeList, mergeMedia(animList, mlList));
      }
      renderSpotlightRow('cartoonsSpotlight', out);
      renderPosterGrid('cartoonsGrid', 'cartoonsStatus', out.length > 3 && !q ? out.slice(3) : out);
    }

    var kitsuUrl = q
      ? ('https://kitsu.io/api/edge/anime?page[limit]=18&filter[text]=' + encodeURIComponent(q))
      : 'https://kitsu.io/api/edge/trending/anime?limit=18';
    xhrGet(kitsuUrl, function (err, txt) {
      if (!err && txt) animeList = parseKitsuList(txt);
      finish();
    });

    var sfUrl = q
      ? (SWEETFOX_BASE + '/tmdb/search/multi?language=' + lang + '&query=' + encodeURIComponent(q) + '&page=1')
      : (SWEETFOX_BASE + '/tmdb/discover/movie?language=' + lang + '&with_genres=16&sort_by=popularity.desc&page=1');
    xhrGet(sfUrl, function (err, txt) {
      if (!err && txt) animList = parseTmdbList(txt);
      finish();
    });

    var fi = { genreSlugs: ['animation'] };
    if (activeCartoonFilter === 'iranian') fi.countrySlugs = ['iran'];
    if (activeCartoonFilter === 'dubbed') fi.dubbed = true;
    var mq = 'query($fi: MediaFilterInput!) { movies(filterInput: $fi, paginationInput: { page: 1, pageSize: 16 }, sortingInput: {}) { movies { uid title secondary_title slug release_year rating dubbed bilingual thumbnail_url cover_url country { name } } } }';
    movielandGql(mq, { fi: fi }, function (err, data) {
      if (!err && data && data.movies && data.movies.movies) {
        for (var i = 0; i < data.movies.movies.length; i++) {
          var pm = parseMovieLandEntity(data.movies.movies[i], 'movie');
          if (pm) mlList.push(pm);
        }
      }
      finish();
    });
  }

  /* ---- Server Picker / Portal / Schedule ---- */

  function closeVodModal() {
    vodModalOpen = false;
    document.getElementById('vodModal').className = 'tz-modal hidden';
  }

  function buildSweetFoxEmbedServers(mediaType, tmdbId, season, episode) {
    var path = (mediaType === 'tv' ? 'tv/' : 'movie/') + tmdbId + (mediaType === 'tv' ? ('/' + season + '/' + episode) : '');
    return [
      { label: 'S1 VidQueen', url: 'https://player.vidqueen.st/embed/' + path + '?autoplay=true' },
      { label: 'S2 VidGold', url: 'https://player.vidgold.net/embed/' + path + '?autoplay=true' },
      { label: 'S3 VidRift', url: 'https://embed.vidrift.net/embed/' + path + '?brandColor=ffffff&hide=next,episodes' },
      { label: 'S4 Vidora', url: 'https://vidora.ac/' + path + '?autoplay=true' }
    ];
  }

  function openPortal(title, servers) {
    if (!servers || !servers.length) return;
    closeVodModal();
    stopPlaybackEngines();
    portalOpen = true;
    document.getElementById('portalTitle').textContent = title;
    var btnsHost = document.getElementById('portalServerBtns');
    btnsHost.innerHTML = '';
    for (var i = 0; i < servers.length; i++) {
      (function (srv) {
        var b = document.createElement('button');
        b.className = 'hud-btn focusable';
        b.textContent = srv.label;
        b.onclick = function () { document.getElementById('portalFrame').src = srv.url; };
        btnsHost.appendChild(b);
      })(servers[i]);
    }
    document.getElementById('portalFrame').src = servers[0].url;
    document.getElementById('portalOverlay').className = 'portal-overlay';
  }

  function closePortal() {
    if (!portalOpen) return;
    portalOpen = false;
    document.getElementById('portalFrame').src = 'about:blank';
    document.getElementById('portalOverlay').className = 'portal-overlay hidden';
  }

  function openMediaPicker(item) {
    var modal = document.getElementById('vodModal');
    var list = document.getElementById('vodModalList');
    document.getElementById('vodModalTitle').textContent = item.title;
    document.getElementById('vodModalSubtitle').textContent = t('loading');
    list.innerHTML = '';
    vodModalOpen = true;
    modal.className = 'tz-modal';

    var needMl = !item.mlUid && !item.mlSlug;
    var needSf = !item.tmdbId;
    var pending = (needMl ? 1 : 0) + (needSf ? 1 : 0);

    function renderOptions() {
      document.getElementById('vodModalSubtitle').textContent = t('choose_server');
      list.innerHTML = '';
      var hasMl = Boolean(item.mlUid || item.mlSlug);
      var hasSf = Boolean(item.tmdbId && item.tmdbId > 0);
      var opts = [];
      if (hasMl) opts.push({ ir: true, label: t('server_iran'), fn: function () { launchMovieLand(item); } });
      if (hasSf) opts.push({ ir: false, label: t('server_foreign'), fn: function () { launchSweetFox(item); } });
      if (state.preferIranHp) opts.sort(function (a, b) { return (a.ir ? 0 : 1) - (b.ir ? 0 : 1); });
      if (!opts.length) { document.getElementById('vodModalSubtitle').textContent = t('no_stream'); return; }
      for (var i = 0; i < opts.length; i++) {
        (function (opt) {
          var b = document.createElement('button');
          b.className = 'list-item focusable';
          b.innerHTML = (opt.ir ? flagHtml('IR') : '<span class="tz-flag-badge">🌐</span>') + '<span>' + opt.label + '</span>';
          b.onclick = opt.fn;
          list.appendChild(b);
        })(opts[i]);
      }
    }

    if (pending === 0) { renderOptions(); return; }
    function doneOne() { pending--; if (pending <= 0 && vodModalOpen) renderOptions(); }

    if (needMl) {
      var sq = 'query($term: String) { search(filterInput: {}, paginationInput: { page: 1, pageSize: 5 }, sortingInput: {}, term: $term) { result { __typename ... on MoviesEntity { uid title secondary_title slug } ... on SeriesEntity { title secondary_title slug } } } }';
      movielandGql(sq, { term: item.titleEn || item.title }, function (err, data) {
        if (!err && data && data.search && data.search.result && data.search.result.length) {
          var hit = data.search.result[0];
          if (hit.uid) item.mlUid = hit.uid;
          if (hit.slug) item.mlSlug = hit.slug;
        }
        doneOne();
      });
    }
    if (needSf) {
      xhrGet(SWEETFOX_BASE + '/tmdb/search/multi?language=en-US&query=' + encodeURIComponent(item.titleEn || item.title) + '&page=1', function (err, txt) {
        if (!err && txt) {
          var arr = parseTmdbList(txt);
          if (arr.length && arr[0].tmdbId) item.tmdbId = arr[0].tmdbId;
        }
        doneOne();
      });
    }
  }

  function launchMovieLand(item) {
    var sub = document.getElementById('vodModalSubtitle');
    sub.textContent = t('loading');
    if (item.mediaType === 'tv' && item.mlSlug) {
      var q = 'query($slug: String!) { seriesDetails(slug: $slug) { seasonsWithEpisodes { number episodes { uid number } } } }';
      movielandGql(q, { slug: item.mlSlug }, function (err, data) {
        var seasons = (data && data.seriesDetails && data.seriesDetails.seasonsWithEpisodes) ? data.seriesDetails.seasonsWithEpisodes : [];
        if (err || !seasons.length) { sub.textContent = t('no_stream'); return; }
        showMlSeasons(item, seasons);
      });
      return;
    }
    if (!item.mlUid) { sub.textContent = t('no_stream'); return; }
    movielandGql('query($id: String!) { movieById(id: $id) { online_url } }', { id: String(item.mlUid) }, function (err, data) {
      var url = data && data.movieById ? data.movieById.online_url : '';
      if (!err && url) playDirectVod(item.title, url, true);
      else sub.textContent = t('no_stream');
    });
  }

  function showMlSeasons(item, seasons) {
    var list = document.getElementById('vodModalList');
    document.getElementById('vodModalSubtitle').textContent = t('pick_season');
    list.innerHTML = '';
    for (var i = 0; i < seasons.length; i++) {
      (function (s) {
        var b = document.createElement('button');
        b.className = 'list-item focusable';
        b.textContent = t('season_lbl') + s.number + ' (' + (s.episodes ? s.episodes.length : 0) + ')';
        b.onclick = function () {
          document.getElementById('vodModalSubtitle').textContent = t('pick_episode');
          list.innerHTML = '';
          var eps = s.episodes || [];
          for (var j = 0; j < eps.length; j++) {
            (function (ep) {
              var eb = document.createElement('button');
              eb.className = 'list-item focusable';
              eb.textContent = t('season_lbl') + s.number + ' • ' + t('episode_lbl') + ep.number;
              eb.onclick = function () {
                movielandGql('query($id: String!) { episode(id: $id) { online_url } }', { id: String(ep.uid) }, function (err, data) {
                  var u = data && data.episode ? data.episode.online_url : '';
                  if (!err && u) playDirectVod(item.title + ' S' + s.number + 'E' + ep.number, u, true);
                  else document.getElementById('vodModalSubtitle').textContent = t('no_stream');
                });
              };
              list.appendChild(eb);
            })(eps[j]);
          }
        };
        list.appendChild(b);
      })(seasons[i]);
    }
  }

  function launchSweetFox(item) {
    if (item.mediaType === 'tv') {
      var list = document.getElementById('vodModalList');
      document.getElementById('vodModalSubtitle').textContent = t('pick_episode') + ' (Season 1)';
      list.innerHTML = '';
      for (var ep = 1; ep <= 12; ep++) {
        (function (eNum) {
          var b = document.createElement('button');
          b.className = 'list-item focusable';
          b.textContent = t('season_lbl') + '1 • ' + t('episode_lbl') + eNum;
          b.onclick = function () {
            openPortal(item.title + ' S1E' + eNum, buildSweetFoxEmbedServers('tv', item.tmdbId, 1, eNum));
          };
          list.appendChild(b);
        })(ep);
      }
      return;
    }
    openPortal(item.title, buildSweetFoxEmbedServers('movie', item.tmdbId, 1, 1));
  }

  function loadSchedule() {
    var status = document.getElementById('scheduleStatus');
    var grid = document.getElementById('scheduleGrid');
    status.textContent = t('loading');
    grid.innerHTML = '';
    var leagues = [
      { name: 'Premier League', url: 'https://site.api.espn.com/apis/site/v2/sports/soccer/eng.1/scoreboard' },
      { name: 'Champions League', url: 'https://site.api.espn.com/apis/site/v2/sports/soccer/uefa.champions/scoreboard' },
      { name: 'La Liga', url: 'https://site.api.espn.com/apis/site/v2/sports/soccer/esp.1/scoreboard' },
      { name: 'Süper Lig', url: 'https://site.api.espn.com/apis/site/v2/sports/soccer/tur.1/scoreboard' }
    ];
    var done = 0;
    var items = [];
    for (var i = 0; i < leagues.length; i++) {
      (function (lg) {
        xhrGet(lg.url, function (err, text) {
          done++;
          if (!err && text) {
            try {
              var j = JSON.parse(text);
              var evs = j.events || [];
              for (var e = 0; e < evs.length; e++) {
                var ev = evs[e];
                var st = (ev.status && ev.status.type) ? ev.status.type : {};
                var comp = (ev.competitions && ev.competitions[0]) ? ev.competitions[0] : {};
                var bcNames = [];
                if (comp.broadcasts && comp.broadcasts.length) {
                  for (var bi = 0; bi < comp.broadcasts.length; bi++) {
                    var ns = comp.broadcasts[bi].names || [];
                    for (var nj = 0; nj < ns.length; nj++) {
                      if (bcNames.indexOf(ns[nj]) === -1) bcNames.push(ns[nj]);
                    }
                  }
                }
                var comps = comp.competitors || [];
                items.push({
                  league: lg.name,
                  name: ev.shortName || ev.name,
                  state: st.state || 'pre',
                  detail: st.shortDetail || '',
                  bcs: bcNames.join(', '),
                  logo0: (comps[0] && comps[0].team && comps[0].team.logo) ? comps[0].team.logo : '',
                  logo1: (comps[1] && comps[1].team && comps[1].team.logo) ? comps[1].team.logo : ''
                });
              }
            } catch (pe) {}
          }
          if (done === leagues.length) {
            status.textContent = items.length + ' events';
            for (var k = 0; k < items.length; k++) {
              var card = document.createElement('div');
              card.className = 'sched-card';
              var crests = '';
              if (items[k].logo0 || items[k].logo1) {
                crests = '<div class="sched-crests">' +
                  (items[k].logo0 ? '<img class="sched-crest" src="' + items[k].logo0 + '" alt=""/>' : '') +
                  '<span>VS</span>' +
                  (items[k].logo1 ? '<img class="sched-crest" src="' + items[k].logo1 + '" alt=""/>' : '') +
                  '</div>';
              }
              card.innerHTML = '<div class="sched-top"><span>' + items[k].league + '</span><span class="' + (items[k].state === 'in' ? 'sched-live' : '') + '">' + items[k].detail + '</span></div>' +
                crests +
                '<div class="sched-title">' + items[k].name + '</div>' +
                (items[k].bcs ? '<div class="sched-bcs">TV: ' + items[k].bcs + '</div>' : '');
              grid.appendChild(card);
            }
          }
        });
      })(leagues[i]);
    }
  }

  function renderCustom() {
    var list = document.getElementById('customList');
    list.innerHTML = '';
    for (var i = 0; i < state.customItems.length; i++) {
      (function (item, idx) {
        var row = document.createElement('div');
        row.className = 'list-item';
        var span = document.createElement('span');
        span.textContent = item.name + ' — ' + item.url;
        var del = document.createElement('button');
        del.className = 'pill-btn ghost sm focusable';
        del.textContent = '×';
        del.onclick = function () { state.customItems.splice(idx, 1); saveState(); renderCustom(); };
        row.appendChild(span);
        row.appendChild(del);
        list.appendChild(row);
      })(state.customItems[i], i);
    }
  }

  function switchTab(tab) {
    var views = document.querySelectorAll('.tab-view');
    for (var i = 0; i < views.length; i++) {
      views[i].className = views[i].id === 'tab-' + tab ? 'tab-view active' : 'tab-view';
    }
    var btns = document.querySelectorAll('.nav-btn');
    for (var j = 0; j < btns.length; j++) {
      btns[j].className = btns[j].getAttribute('data-tab') === tab ? 'nav-btn active focusable' : 'nav-btn focusable';
    }
    if (tab === 'sports') loadSchedule();
    else if (tab === 'movies' && !moviesLoadedOnce) loadMovies('');
    else if (tab === 'cartoons' && !cartoonsLoadedOnce) loadCartoons('');
  }

  function registerKeys() {
    if (window.tizen && window.tizen.tvinputdevice) {
      var keys = ['ChannelUp', 'ChannelDown', 'MediaPlay', 'MediaPause', 'MediaStop', 'MediaFastForward', 'MediaRewind', 'ColorF0Red', 'ColorF1Green'];
      for (var i = 0; i < keys.length; i++) {
        try { window.tizen.tvinputdevice.registerKey(keys[i]); } catch (e) {}
      }
    }
    document.addEventListener('keydown', function (ev) {
      var code = ev.keyCode;
      if (portalOpen) { if (code === 10009 || code === 27 || code === 8) { closePortal(); ev.preventDefault(); } return; }
      if (vodModalOpen) { if (code === 10009 || code === 27 || code === 8) { closeVodModal(); ev.preventDefault(); } return; }
      if (countryModalOpen) { if (code === 10009 || code === 27 || code === 8) { closeCountryModal(); ev.preventDefault(); } return; }
      if (playerOpen) {
        showHud();
        if (code === 10009 || code === 27 || code === 8) { closePlayer(); ev.preventDefault(); }
        else if (isVodMode && code === 39) seekVodBy(10);
        else if (isVodMode && code === 37) seekVodBy(-10);
        else if (isVodMode && (code === 13 || code === 415 || code === 19 || code === 32)) toggleVodPlayPause();
        else if (!isVodMode && (code === 39 || code === 415)) failoverNextServer(activeChannel, activeChannelIdx, activeServerIdx);
        else if (!isVodMode && code === 427 && visibleChannels.length) openPlayer(visibleChannels[(activeChannelIdx + 1) % visibleChannels.length], (activeChannelIdx + 1) % visibleChannels.length, 0);
        else if (!isVodMode && code === 428 && visibleChannels.length) { var p = (activeChannelIdx - 1 + visibleChannels.length) % visibleChannels.length; openPlayer(visibleChannels[p], p, 0); }
        return;
      }
      if (code === 10009 && window.tizen && window.tizen.application) {
        try { window.tizen.application.getCurrentApplication().exit(); } catch (e) {}
      }
    });
  }

  function init() {
    registerKeys();
    var navBtns = document.querySelectorAll('.nav-btn');
    for (var i = 0; i < navBtns.length; i++) {
      (function (b) { b.onclick = function () { switchTab(b.getAttribute('data-tab')); }; })(navBtns[i]);
    }
    document.getElementById('btnSpotWatch').onclick = function () { if (activeChannel) openPlayer(activeChannel, activeChannelIdx, 0); };
    document.getElementById('btnSpotFav').onclick = function () {
      if (!activeChannel) return;
      var ix = state.favorites.indexOf(activeChannel.name);
      if (ix === -1) state.favorites.push(activeChannel.name);
      else state.favorites.splice(ix, 1);
      saveState();
      updateSpotlight(activeChannel, activeChannelIdx);
    };
    document.getElementById('btnRefreshSchedule').onclick = loadSchedule;

    var mfBtns = document.querySelectorAll('[data-mfilter]');
    for (var mi = 0; mi < mfBtns.length; mi++) {
      (function (b) {
        b.onclick = function () {
          activeMovieFilter = b.getAttribute('data-mfilter');
          for (var j = 0; j < mfBtns.length; j++) mfBtns[j].className = mfBtns[j] === b ? 'filter-btn active focusable' : 'filter-btn focusable';
          loadMovies(document.getElementById('moviesSearch').value);
        };
      })(mfBtns[mi]);
    }
    document.getElementById('btnMoviesSearch').onclick = function () { loadMovies(document.getElementById('moviesSearch').value); };
    document.getElementById('btnMoviesRefresh').onclick = function () { loadMovies(document.getElementById('moviesSearch').value); };

    var cfBtns = document.querySelectorAll('[data-cfilter]');
    for (var ci = 0; ci < cfBtns.length; ci++) {
      (function (b) {
        b.onclick = function () {
          activeCartoonFilter = b.getAttribute('data-cfilter');
          for (var j = 0; j < cfBtns.length; j++) cfBtns[j].className = cfBtns[j] === b ? 'filter-btn active focusable' : 'filter-btn focusable';
          loadCartoons(document.getElementById('cartoonsSearch').value);
        };
      })(cfBtns[ci]);
    }
    document.getElementById('btnCartoonsSearch').onclick = function () { loadCartoons(document.getElementById('cartoonsSearch').value); };
    document.getElementById('btnCartoonsRefresh').onclick = function () { loadCartoons(document.getElementById('cartoonsSearch').value); };

    document.getElementById('btnAddCustom').onclick = function () {
      var n = document.getElementById('customName').value.trim();
      var u = rewriteGithubUrl(document.getElementById('customUrl').value.trim());
      if (!u) return;
      state.customItems.push({ name: n || 'Custom Stream', url: u });
      saveState();
      document.getElementById('customName').value = '';
      document.getElementById('customUrl').value = '';
      document.getElementById('customMsg').textContent = 'Added: ' + u;
      renderCustom();
    };
    document.getElementById('btnLangFa').onclick = function () { state.lang = 'fa'; saveState(); applySettings(); };
    document.getElementById('btnLangEn').onclick = function () { state.lang = 'en'; saveState(); applySettings(); };
    document.getElementById('btnThemeDark').onclick = function () { state.theme = 'dark'; saveState(); applySettings(); };
    document.getElementById('btnThemeLight').onclick = function () { state.theme = 'light'; saveState(); applySettings(); };
    var fBtns = document.querySelectorAll('.font-preset');
    for (var f = 0; f < fBtns.length; f++) {
      (function (fb) { fb.onclick = function () { state.fontScale = parseFloat(fb.getAttribute('data-scale')) || 1; saveState(); applySettings(); }; })(fBtns[f]);
    }
    document.getElementById('btnFontMinus').onclick = function () { state.fontScale = Math.max(0.6, Math.round(((state.fontScale || 1) - 0.05) * 100) / 100); saveState(); applySettings(); };
    document.getElementById('btnFontPlus').onclick = function () { state.fontScale = Math.min(2.0, Math.round(((state.fontScale || 1) + 0.05) * 100) / 100); saveState(); applySettings(); };
    document.getElementById('btnToggleIranHp').onclick = function () { state.preferIranHp = !state.preferIranHp; saveState(); applySettings(); };
    document.getElementById('btnCountryCancel').onclick = closeCountryModal;
    document.getElementById('btnCountryApply').onclick = function () {
      var next = [];
      for (var code in workingCountrySet) { if (workingCountrySet.hasOwnProperty(code)) next.push(code); }
      state.enabledCountries = next;
      saveState();
      closeCountryModal();
      renderCountries();
      renderChannels();
    };
    document.getElementById('btnVodModalClose').onclick = closeVodModal;
    document.getElementById('btnPortalClose').onclick = closePortal;
    var stNavs = document.querySelectorAll('.st-nav[data-sec]');
    for (var s = 0; s < stNavs.length; s++) {
      (function (nb) {
        nb.onclick = function () {
          var targetId = nb.getAttribute('data-sec');
          for (var j = 0; j < stNavs.length; j++) stNavs[j].className = stNavs[j] === nb ? 'st-nav focusable active' : 'st-nav focusable';
          var secs = document.querySelectorAll('.tz-st-section');
          for (var k = 0; k < secs.length; k++) secs[k].className = secs[k].id === targetId ? 'tz-st-section' : 'tz-st-section hidden';
        };
      })(stNavs[s]);
    }
    document.getElementById('btnHudClose').onclick = closePlayer;
    document.getElementById('btnHudVodClose').onclick = closePlayer;
    document.getElementById('btnHudRw').onclick = function () { seekVodBy(-10); };
    document.getElementById('btnHudFf').onclick = function () { seekVodBy(10); };
    document.getElementById('btnHudPlayPause').onclick = toggleVodPlayPause;
    document.getElementById('btnHudNextSrv').onclick = function () { failoverNextServer(activeChannel, activeChannelIdx, activeServerIdx); };
    document.getElementById('btnHudNext').onclick = function () { if (visibleChannels.length) openPlayer(visibleChannels[(activeChannelIdx + 1) % visibleChannels.length], (activeChannelIdx + 1) % visibleChannels.length, 0); };
    document.getElementById('btnHudPrev').onclick = function () { if (visibleChannels.length) { var p = (activeChannelIdx - 1 + visibleChannels.length) % visibleChannels.length; openPlayer(visibleChannels[p], p, 0); } };

    applySettings();
    xhrGet('data/starter_channels.json', function (err, text) {
      if (!err && text) { try { starterChannels = JSON.parse(text); } catch (e) {} }
      renderChannels();
      document.getElementById('globalStatus').textContent = state.lang === 'fa' ? ('v0.9 • ' + starterChannels.length + ' کانال') : ('v0.9 • ' + starterChannels.length + ' channels');
    });
    // Movies is the default distinct cinema home screen on Tizen
    loadMovies('');
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
  else init();
})();
