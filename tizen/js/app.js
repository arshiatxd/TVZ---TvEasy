/* TvEasy Samsung Smart TV (Tizen 3.0-8.0+) — Strict ES5 Compatible */
(function () {
  'use strict';

  var STORAGE_KEY = 'tveasy_tizen_v09';
  var I18N = {
    fa: {
      nav_tv: 'تلویزیون زنده',
      nav_sports: 'برنامه بازی‌ها',
      nav_custom: 'کانال‌های شخصی',
      nav_settings: 'تنظیمات',
      countries: 'کشورها',
      watch_now: 'پخش زنده',
      fav_toggle: 'علاقه‌مندی',
      remote_hint: 'OK: پخش • ↑/↓: جابجایی • CH+/CH-: تعویض کانال • ◄/►: سرور بعدی • Return: خروج',
      third_country_note: '* کانال‌های این کشور از قبل بارگذاری نشده‌اند. برای دریافت لیست روی OK بزنید.',
      sports_title: 'برنامه بازی‌ها و پخش زنده',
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
      close: 'خروج',
      apply: 'اعمال',
      add_country: '+ افزودن کشور',
      set_general: 'عمومی',
      set_playback: 'پخش',
      set_about: 'درباره',
      loading: 'در حال بارگذاری...',
      no_stream: 'استریم قابل پخش پیدا نشد'
    },
    en: {
      nav_tv: 'Live TV',
      nav_sports: 'Sports Schedule',
      nav_custom: 'Custom',
      nav_settings: 'Settings',
      countries: 'Countries',
      watch_now: 'Watch Live',
      fav_toggle: 'Favorite',
      remote_hint: 'OK: Play • ↑/↓: Navigate • CH+/CH-: Channel • ◄/►: Next Server • Return: Back',
      third_country_note: '* Channels for this country are not preloaded. Press Refresh to fetch.',
      sports_title: 'Live Sports Schedule & Broadcasters',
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
      close: 'Close',
      apply: 'Apply',
      add_country: '+ Add Country',
      set_general: 'General',
      set_playback: 'Playback',
      set_about: 'About',
      loading: 'Loading...',
      no_stream: 'No playable stream found'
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
  var COUNTRIES = ALL_COUNTRIES;
  var workingCountrySet = {};

  var IRAN_HALF_PRICE_HOSTS = ['telewebion.ir', 'telewebion.com', 'irib.ir', 'aparat.com', 'aparatsport.com', 'anten.ir', 'namava.ir', 'filimo.com', 'movieland.af', '.ir'];

  var state = loadState();
  var starterChannels = [];
  var activeCountry = 'IR_SAT';
  var visibleChannels = [];
  var activeChannel = null;
  var activeChannelIdx = 0;
  var activeServerIdx = 0;
  var hlsInstance = null;
  var playerOpen = false;
  var usingAvplay = false;
  var hudTimer = null;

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

  function applySettings() {
    var appEl = document.getElementById('app');
    appEl.className = 'app ' + (state.theme === 'light' ? 'light' : 'dark');
    appEl.style.fontSize = Math.round(24 * (state.fontScale || 1)) + 'px';
    document.documentElement.lang = state.lang;
    document.documentElement.dir = state.lang === 'fa' ? 'rtl' : 'ltr';

    var i18nEls = document.querySelectorAll('[data-i18n]');
    for (var i = 0; i < i18nEls.length; i++) {
      var k = i18nEls[i].getAttribute('data-i18n');
      i18nEls[i].textContent = t(k);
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
        var ah = isHalfPriceUrl(a.url) ? 0 : 1;
        var bh = isHalfPriceUrl(b.url) ? 0 : 1;
        return ah - bh;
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
    favBtn.className = 'list-item focusable' + (activeCountry === 'FAV' ? ' selected' : '');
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
        btn.className = 'list-item focusable' + (c.code === activeCountry ? ' selected' : '');
        btn.innerHTML = flagHtml(c.code) + '<span>' + (state.lang === 'fa' ? c.fa : c.en) + '</span>';
        btn.onclick = function () {
          activeCountry = c.code;
          renderCountries();
          renderChannels();
        };
        host.appendChild(btn);
      })(ALL_COUNTRIES[i]);
    }
    var addBtn = document.createElement('button');
    addBtn.className = 'list-item add-country focusable';
    addBtn.textContent = t('add_country');
    addBtn.onclick = openCountryModal;
    host.appendChild(addBtn);
  }

  function openCountryModal() {
    workingCountrySet = {};
    var enArr = state.enabledCountries && state.enabledCountries.length ? state.enabledCountries : DEFAULT_ENABLED;
    for (var e = 0; e < enArr.length; e++) workingCountrySet[enArr[e]] = true;
    renderCountryModalGrid();
    document.getElementById('countryModal').className = 'tz-modal';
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
        out.push({
          name: state.customItems[c].name,
          country: 'CUSTOM',
          category: 'CUSTOM',
          servers: [{ url: state.customItems[c].url, sourceName: 'Custom' }]
        });
      }
      return out;
    }
    for (var j = 0; j < starterChannels.length; j++) {
      var ch = starterChannels[j];
      if (ch.country === code || (code === 'SPORTS' && ch.category === 'SPORTS') || (code === 'KIDS' && ch.category === 'KIDS')) {
        out.push(ch);
      }
    }
    return out;
  }

  function renderChannels() {
    var titleEl = document.getElementById('activeCountryTitle');
    for (var k = 0; k < COUNTRIES.length; k++) {
      if (COUNTRIES[k].code === activeCountry) titleEl.textContent = state.lang === 'fa' ? COUNTRIES[k].fa : COUNTRIES[k].en;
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
        btn.className = 'list-item focusable';
        var spanName = document.createElement('span');
        spanName.textContent = ch.name;
        var spanSrv = document.createElement('span');
        spanSrv.className = 'srv-tag';
        spanSrv.textContent = (ch.servers ? ch.servers.length : 1) + ' srv';
        btn.appendChild(spanName);
        btn.appendChild(spanSrv);
        btn.onfocus = function () { updateSpotlight(ch, idx); };
        btn.onclick = function () { openPlayer(ch, idx, 0); };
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
    document.getElementById('spotServers').textContent = (ch.servers ? ch.servers.length : 1) + ' servers';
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
    if (hlsInstance) {
      try { hlsInstance.destroy(); } catch (e) {}
      hlsInstance = null;
    }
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
    document.getElementById('playerOverlay').className = 'player-overlay hidden';
    if (hudTimer) clearTimeout(hudTimer);
  }

  function openPlayer(ch, idx, srvIdx) {
    if (!ch || !ch.servers || !ch.servers.length) return;
    activeChannel = ch;
    activeChannelIdx = idx;
    var srvs = sortServers(ch.servers);
    activeServerIdx = srvIdx % srvs.length;
    var srv = srvs[activeServerIdx];

    playerOpen = true;
    document.getElementById('playerOverlay').className = 'player-overlay';
    document.getElementById('hudChannelName').textContent = ch.name;
    document.getElementById('hudServerInfo').textContent = 'S' + (activeServerIdx + 1) + '/' + srvs.length + (isHalfPriceUrl(srv.url) ? ' IR*' : '');
    document.getElementById('hudStatus').textContent = t('loading');
    showHud();
    stopPlaybackEngines();

    // Prefer Samsung AVPlay hardware decoder on physical TVs
    if (window.webapis && window.webapis.avplay) {
      try {
        var avObj = document.getElementById('av-player');
        avObj.className = 'av-player';
        usingAvplay = true;
        window.webapis.avplay.open(srv.url);
        window.webapis.avplay.setDisplayRect(0, 0, 1920, 1080);
        window.webapis.avplay.setListener({
          onbufferingcomplete: function () { document.getElementById('hudStatus').textContent = 'Playing (AVPlay)'; },
          onerror: function () { failoverNextServer(ch, idx, srvIdx); }
        });
        window.webapis.avplay.prepareAsync(function () {
          try { window.webapis.avplay.play(); } catch (ep) { failoverNextServer(ch, idx, srvIdx); }
        }, function () { failoverNextServer(ch, idx, srvIdx); });
        return;
      } catch (e) {
        usingAvplay = false;
      }
    }

    // Fallback: hls.js / HTML5 video (emulator, Tizen WebView, desktop preview)
    var video = document.getElementById('hlsVideo');
    video.className = 'hls-video';
    if (window.Hls && window.Hls.isSupported() && srv.url.indexOf('.m3u8') !== -1) {
      hlsInstance = new window.Hls({ enableWorker: false, lowLatencyMode: false });
      hlsInstance.loadSource(srv.url);
      hlsInstance.attachMedia(video);
      hlsInstance.on(window.Hls.Events.MANIFEST_PARSED, function () {
        document.getElementById('hudStatus').textContent = 'Playing (HLS.js)';
        video.play();
      });
      hlsInstance.on(window.Hls.Events.ERROR, function (_e, data) {
        if (data && data.fatal) failoverNextServer(ch, idx, srvIdx);
      });
    } else {
      video.src = srv.url;
      video.play();
      video.onerror = function () { failoverNextServer(ch, idx, srvIdx); };
    }
  }

  function failoverNextServer(ch, idx, prevSrvIdx) {
    if (!playerOpen || !ch || !ch.servers) return;
    if (prevSrvIdx + 1 < ch.servers.length) {
      openPlayer(ch, idx, prevSrvIdx + 1);
    } else {
      document.getElementById('hudStatus').textContent = t('no_stream');
    }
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
                var bcs = (comp.broadcasts && comp.broadcasts[0] && comp.broadcasts[0].names) ? comp.broadcasts[0].names.join(', ') : 'IRIB TV3 / Varzesh / beIN SPORTS';
                var comps = comp.competitors || [];
                var logo0 = (comps[0] && comps[0].team && comps[0].team.logo) ? comps[0].team.logo : '';
                var logo1 = (comps[1] && comps[1].team && comps[1].team.logo) ? comps[1].team.logo : '';
                items.push({ league: lg.name, name: ev.shortName || ev.name, state: st.state || 'pre', detail: st.shortDetail || '', bcs: bcs, logo0: logo0, logo1: logo1 });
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
                '<div class="sched-bcs">TV: ' + items[k].bcs + '</div>';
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
        del.className = 'btn-secondary sm focusable';
        del.textContent = '×';
        del.onclick = function () {
          state.customItems.splice(idx, 1);
          saveState();
          renderCustom();
        };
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
  }

  function registerKeys() {
    if (window.tizen && window.tizen.tvinputdevice) {
      var keys = ['ChannelUp', 'ChannelDown', 'MediaPlay', 'MediaPause', 'MediaStop', 'ColorF0Red', 'ColorF1Green'];
      for (var i = 0; i < keys.length; i++) {
        try { window.tizen.tvinputdevice.registerKey(keys[i]); } catch (e) {}
      }
    }
    document.addEventListener('keydown', function (ev) {
      var code = ev.keyCode;
      if (playerOpen) {
        showHud();
        if (code === 10009 || code === 27 || code === 8) { closePlayer(); ev.preventDefault(); }
        else if (code === 39 || code === 415) { failoverNextServer(activeChannel, activeChannelIdx, activeServerIdx); }
        else if (code === 427 && visibleChannels.length) { openPlayer(visibleChannels[(activeChannelIdx + 1) % visibleChannels.length], (activeChannelIdx + 1) % visibleChannels.length, 0); }
        else if (code === 428 && visibleChannels.length) { var p = (activeChannelIdx - 1 + visibleChannels.length) % visibleChannels.length; openPlayer(visibleChannels[p], p, 0); }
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
      (function (b) {
        b.onclick = function () { switchTab(b.getAttribute('data-tab')); };
      })(navBtns[i]);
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
      (function (fb) {
        fb.onclick = function () { state.fontScale = parseFloat(fb.getAttribute('data-scale')) || 1; saveState(); applySettings(); };
      })(fBtns[f]);
    }
    document.getElementById('btnFontMinus').onclick = function () { state.fontScale = Math.max(0.6, Math.round(((state.fontScale || 1) - 0.05) * 100) / 100); saveState(); applySettings(); };
    document.getElementById('btnFontPlus').onclick = function () { state.fontScale = Math.min(2.0, Math.round(((state.fontScale || 1) + 0.05) * 100) / 100); saveState(); applySettings(); };
    document.getElementById('btnToggleIranHp').onclick = function () { state.preferIranHp = !state.preferIranHp; saveState(); applySettings(); };
    document.getElementById('btnCountryCancel').onclick = function () { document.getElementById('countryModal').className = 'tz-modal hidden'; };
    document.getElementById('btnCountryApply').onclick = function () {
      var next = [];
      for (var code in workingCountrySet) { if (workingCountrySet.hasOwnProperty(code)) next.push(code); }
      state.enabledCountries = next;
      saveState();
      document.getElementById('countryModal').className = 'tz-modal hidden';
      renderCountries();
      renderChannels();
    };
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
    document.getElementById('btnHudNextSrv').onclick = function () { failoverNextServer(activeChannel, activeChannelIdx, activeServerIdx); };
    document.getElementById('btnHudNext').onclick = function () { if (visibleChannels.length) openPlayer(visibleChannels[(activeChannelIdx + 1) % visibleChannels.length], (activeChannelIdx + 1) % visibleChannels.length, 0); };
    document.getElementById('btnHudPrev').onclick = function () { if (visibleChannels.length) { var p = (activeChannelIdx - 1 + visibleChannels.length) % visibleChannels.length; openPlayer(visibleChannels[p], p, 0); } };

    applySettings();
    xhrGet('data/starter_channels.json', function (err, text) {
      if (!err && text) {
        try { starterChannels = JSON.parse(text); } catch (e) {}
      }
      renderChannels();
      document.getElementById('globalStatus').textContent = starterChannels.length + ' channels';
    });
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
  else init();
})();
