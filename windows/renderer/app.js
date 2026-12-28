'use strict';

const I18N = {
  fa: {
    nav_tv: 'تلویزیون زنده',
    nav_sports: 'ورزش و PPV',
    nav_movies: 'فیلم و سریال',
    nav_downloads: 'دانلودها',
    nav_settings: 'تنظیمات',
    search_channels: 'جستجوی کانال…',
    search_sports: 'جستجوی مسابقه یا کانال…',
    search_movies: 'جستجوی فیلم یا سریال…',
    select_channel_hint: 'یک کانال را برای پخش انتخاب کنید',
    ppv_events: 'مسابقات زنده PPV.ST',
    sports_channels: 'کانال‌های ورزشی TV',
    refresh: 'بروزرسانی',
    open_ppv: 'باز کردن PPV.ST',
    movies_title: 'فیلم و سریال (SweetFox)',
    search: 'جستجو',
    add_site: '+ افزودن سایت',
    open_sweetfox: 'باز کردن SweetFox',
    downloads_title: 'مدیریت دانلود فیلم‌ها',
    open_folder: 'باز کردن پوشه',
    set_appearance: 'ظاهر و زبان',
    set_language: 'زبان برنامه',
    set_theme: 'تم Liquid Glass',
    set_playback: 'پخش و سوییچ خودکار',
    set_auto_failover: 'سوییچ خودکار سرور خراب',
    set_timeout: 'تایم‌اوت سرور (ثانیه)',
    set_portals: 'آدرس پورتال‌ها',
    set_playlists: 'لیست‌های M3U شخصی',
    playlist_name: 'نام لیست',
    save: 'ذخیره',
    add: '+',
    credit_sub: 'پروژه متن‌باز برای تماشای بدون تبلیغ تلویزیون، ورزش و فیلم',
    check_update: 'بررسی آپدیت',
    play_native: 'پخش در پلیر',
    download_video: 'دانلود ویدیو',
    open_browser: 'مرورگر',
    watch: 'پخش',
    download: 'دانلود',
    fav_label: 'علاقه‌مندی‌ها',
    recent_label: 'اخیر',
    custom_label: 'شخصی',
    all_cat: 'همه',
    empty_channels: 'کانالی پیدا نشد.',
    empty_downloads: 'هنوز فیلمی دانلود نشده است. از سایت‌ها یا دکمه «دانلود» روی فیلم استفاده کنید.',
    play_offline: 'پخش آفلاین',
    show_folder: 'نمایش در پوشه',
    cancel: 'لغو',
    delete: 'حذف',
    completed: 'تکمیل شد',
    downloading: 'در حال دانلود…',
    failed: 'ناموفق',
    cancelled: 'لغو شد',
    dl_started: 'دانلود به صف اضافه شد:',
    saved: 'ذخیره شد',
    select_season: 'انتخاب فصل',
    select_episode: 'انتخاب قسمت',
    season_n: 'فصل',
    episode_n: 'قسمت',
    update_available: 'نسخه جدید موجود است:',
    up_to_date: 'شما روی آخرین نسخه هستید',
    site_name: 'نام سایت',
    site_url: 'آدرس https://',
    blocked_ads: 'تبلیغ مسدودشده:'
  },
  en: {
    nav_tv: 'Live TV',
    nav_sports: 'Sports & PPV',
    nav_movies: 'Movies',
    nav_downloads: 'Downloads',
    nav_settings: 'Settings',
    search_channels: 'Search channels…',
    search_sports: 'Search matches or channels…',
    search_movies: 'Search movies or series…',
    select_channel_hint: 'Pick a channel to start watching',
    ppv_events: 'PPV.ST Live Events',
    sports_channels: 'Sports TV Channels',
    refresh: 'Refresh',
    open_ppv: 'Open PPV.ST',
    movies_title: 'Movies & Series (SweetFox)',
    search: 'Search',
    add_site: '+ Add Site',
    open_sweetfox: 'Open SweetFox',
    downloads_title: 'Movie Downloads',
    open_folder: 'Open Folder',
    set_appearance: 'Appearance & Language',
    set_language: 'App Language',
    set_theme: 'Liquid Glass Theme',
    set_playback: 'Playback & Failover',
    set_auto_failover: 'Auto-switch failing servers',
    set_timeout: 'Server timeout (sec)',
    set_portals: 'Portal URLs',
    set_playlists: 'Custom M3U Playlists',
    playlist_name: 'Playlist name',
    save: 'Save',
    add: '+',
    credit_sub: 'Open-source ad-free IPTV, sports & movie desktop player',
    check_update: 'Check for Updates',
    play_native: 'Play in Player',
    download_video: 'Download Video',
    open_browser: 'Browser',
    watch: 'Watch',
    download: 'Download',
    fav_label: 'Favorites',
    recent_label: 'Recent',
    custom_label: 'Custom',
    all_cat: 'All',
    empty_channels: 'No channels found.',
    empty_downloads: 'No downloaded movies yet. Open any movie site or click Download on a poster.',
    play_offline: 'Play Offline',
    show_folder: 'Show in Folder',
    cancel: 'Cancel',
    delete: 'Delete',
    completed: 'Completed',
    downloading: 'Downloading…',
    failed: 'Failed',
    cancelled: 'Cancelled',
    dl_started: 'Download queued:',
    saved: 'Saved',
    select_season: 'Select Season',
    select_episode: 'Select Episode',
    season_n: 'Season',
    episode_n: 'Episode',
    update_available: 'New version available:',
    up_to_date: 'You are on the latest version',
    site_name: 'Site name',
    site_url: 'URL https://',
    blocked_ads: 'Ads blocked:'
  }
};

const CATEGORIES = [
  { key: 'ALL', fa: 'همه', en: 'All' },
  { key: 'MOVIES', fa: 'فیلم و سریال', en: 'Movies' },
  { key: 'SPORTS', fa: 'ورزشی', en: 'Sports' },
  { key: 'NEWS', fa: 'خبری', en: 'News' },
  { key: 'MUSIC', fa: 'موسیقی', en: 'Music' },
  { key: 'ENTERTAINMENT', fa: 'سرگرمی', en: 'Entertainment' },
  { key: 'KIDS', fa: 'کودک', en: 'Kids' },
  { key: 'DOCUMENTARY', fa: 'مستند', en: 'Documentary' }
];

const state = {
  version: '0.6',
  settings: { language: 'fa', theme: 'dark', autoFailover: true, failoverTimeoutSeconds: 12 },
  countries: [],
  bookmarks: [],
  customPlaylists: [],
  downloads: [],
  downloadsDir: '',
  activeTab: 'tv',
  activeCountry: 'IR_SAT',
  activeCategory: 'ALL',
  channels: [],
  currentChannel: null,
  currentServerIdx: 0,
  isOfflinePlayback: false,
  hls: null,
  failoverTimer: null,
  sportSubTab: 'events',
  ppvEvents: [],
  sportsChannels: [],
  movies: [],
  portalServers: [],
  portalTitle: '',
  portalDetectedStream: null,
  portalAutoDownload: false,
  portalBlockedCount: 0
};

const $ = (id) => document.getElementById(id);
const t = (key) => (I18N[state.settings.language] || I18N.fa)[key] || key;

function toast(msg) {
  const el = document.createElement('div');
  el.className = 'toast';
  el.textContent = msg;
  $('toastHost').appendChild(el);
  setTimeout(() => el.remove(), 3200);
}

function escapeHtml(s) {
  return String(s || '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

function flagMarkup(code) {
  const c = String(code || '').toUpperCase();
  if (c === 'IR' || c === 'IR_SAT') {
    return '<img src="../assets/ic_flag_ir.png" alt="IR" />';
  }
  if (c === 'TR') {
    return '<svg viewBox="0 0 36 36"><rect width="36" height="36" fill="#E30A17"/><circle cx="15" cy="18" r="8" fill="#fff"/><circle cx="17.2" cy="18" r="6.4" fill="#E30A17"/><polygon points="24,18 26.8,19 25.1,16.5 25.1,19.5 26.8,17" fill="#fff"/></svg>';
  }
  if (c === 'SPORTS' || c === 'SPORTS_ALL') return '⚽';
  if (c === 'FAV') return '★';
  if (c === 'RECENT') return '🕒';
  if (c === 'CUSTOM') return '⊕';
  const emojiMap = { US: '🇺🇸', UK: '🇬🇧', DE: '🇩🇪', FR: '🇫🇷', AE: '🇦🇪', ES: '🇪🇸', IT: '🇮🇹', RU: '🇷🇺', NL: '🇳🇱', CA: '🇨🇦', AZ: '🇦🇿', AF: '🇦🇫', IQ: '🇮🇶', SA: '🇸🇦' };
  return emojiMap[c] || '🌐';
}

function applyLocaleAndTheme() {
  const lang = state.settings.language === 'en' ? 'en' : 'fa';
  document.documentElement.lang = lang;
  document.documentElement.dir = lang === 'fa' ? 'rtl' : 'ltr';
  document.documentElement.dataset.theme = state.settings.theme === 'light' ? 'light' : 'dark';
  $('btnLangQuick').textContent = lang === 'fa' ? 'EN' : 'FA';
  $('settingLanguage').value = lang;
  $('settingTheme').value = state.settings.theme === 'light' ? 'light' : 'dark';
  $('settingAutoFailover').checked = Boolean(state.settings.autoFailover);
  $('settingTimeout').value = state.settings.failoverTimeoutSeconds || 12;
  $('settingSweetfoxUrl').value = state.settings.sweetfoxUrl || 'https://sweetfox.st/';
  $('settingPpvUrl').value = state.settings.ppvUrl || 'https://ppv.st/';

  document.querySelectorAll('[data-i18n]').forEach((el) => {
    el.textContent = t(el.dataset.i18n);
  });
  document.querySelectorAll('[data-i18n-placeholder]').forEach((el) => {
    el.placeholder = t(el.dataset.i18nPlaceholder);
  });

  renderCountries();
  renderCategoryChips();
  renderDownloads();
}

function switchTab(tab) {
  state.activeTab = tab;
  document.querySelectorAll('.nav-item[data-tab]').forEach((b) => b.classList.toggle('active', b.dataset.tab === tab));
  document.querySelectorAll('.tab-view').forEach((v) => v.classList.toggle('active', v.id === `tab-${tab}`));
  if (tab === 'sports') {
    if (state.sportSubTab === 'events' && !state.ppvEvents.length) loadPpvEvents();
    if (state.sportSubTab === 'channels') loadSportsChannels();
  }
  if (tab === 'movies' && !state.movies.length) loadMoviesTrending();
  if (tab === 'downloads') renderDownloads();
}

function renderCountries() {
  const isFa = state.settings.language !== 'en';
  const items = [
    { code: 'FAV', label: t('fav_label') },
    { code: 'RECENT', label: t('recent_label') },
    ...state.countries.filter((c) => ['IR_SAT', 'IR', 'TR', 'SPORTS', 'US', 'UK', 'DE', 'FR', 'AE', 'ES', 'IT'].includes(c.code))
      .map((c) => ({ code: c.code, label: isFa ? c.nameFa : c.nameEn })),
    { code: 'CUSTOM', label: t('custom_label') }
  ];

  const strip = $('countryStrip');
  strip.innerHTML = '';
  for (const item of items) {
    const btn = document.createElement('button');
    btn.className = `country-pill${state.activeCountry === item.code ? ' active' : ''}`;
    btn.innerHTML = `<span class="flag-circle">${flagMarkup(item.code)}</span><span>${escapeHtml(item.label)}</span>`;
    btn.addEventListener('click', () => {
      state.activeCountry = item.code;
      $('tvCountryTitle').textContent = item.label;
      renderCountries();
      loadChannels();
    });
    strip.appendChild(btn);
  }
  const activeItem = items.find((i) => i.code === state.activeCountry);
  if (activeItem) $('tvCountryTitle').textContent = activeItem.label;
}

function renderCategoryChips() {
  const isFa = state.settings.language !== 'en';
  const box = $('categoryChips');
  box.innerHTML = '';
  for (const c of CATEGORIES) {
    const btn = document.createElement('button');
    btn.className = `chip${state.activeCategory === c.key ? ' active' : ''}`;
    btn.textContent = isFa ? c.fa : c.en;
    btn.addEventListener('click', () => {
      state.activeCategory = c.key;
      renderCategoryChips();
      loadChannels();
    });
    box.appendChild(btn);
  }
}

async function loadChannels() {
  const query = $('tvSearchInput').value.trim();
  const list = await window.tveasy.listChannels({
    countryCode: state.activeCountry,
    category: state.activeCategory,
    query
  });
  state.channels = list;
  renderChannels();
}

function renderChannels() {
  const box = $('channelList');
  box.innerHTML = '';
  if (!state.channels.length) {
    box.innerHTML = `<p class="muted" style="padding:18px;text-align:center">${escapeHtml(t('empty_channels'))}</p>`;
    return;
  }
  for (const ch of state.channels) {
    const btn = document.createElement('button');
    btn.className = `channel-card${state.currentChannel && state.currentChannel.id === ch.id ? ' active' : ''}`;
    const initials = String(ch.name || 'TV').slice(0, 2).toUpperCase();
    const logoHtml = ch.logoUrl
      ? `<img src="${escapeHtml(ch.logoUrl)}" alt="" onerror="this.remove();this.parentNode.textContent='${escapeHtml(initials)}';" />`
      : escapeHtml(initials);
    btn.innerHTML = `
      <div class="ch-logo">${logoHtml}</div>
      <div class="ch-info">
        <div class="ch-name">${ch.isFavorite ? '★ ' : ''}${escapeHtml(ch.name)}</div>
        <div class="ch-meta">
          <span class="mini-tag">${escapeHtml(ch.category)}</span>
          <span>${ch.servers.length} srv</span>
        </div>
      </div>
    `;
    btn.addEventListener('click', () => playChannel(ch, ch.lastWorkingServerIndex || 0));
    box.appendChild(btn);
  }
}

function destroyHls() {
  if (state.failoverTimer) {
    clearTimeout(state.failoverTimer);
    state.failoverTimer = null;
  }
  if (state.hls) {
    state.hls.destroy();
    state.hls = null;
  }
}

function showPlayerStatus(msg, persistMs = 2600) {
  const el = $('playerStatusToast');
  el.textContent = msg;
  el.classList.remove('hidden');
  if (persistMs > 0) {
    clearTimeout(el._t);
    el._t = setTimeout(() => el.classList.add('hidden'), persistMs);
  }
}

async function playDirectStream({ title, url, referer = '', userAgent = '', cookie = '', offline = false }) {
  state.isOfflinePlayback = offline;
  state.currentChannel = {
    id: `DIRECT:${url}`,
    name: title,
    category: offline ? 'OFFLINE' : 'STREAM',
    isFavorite: false,
    servers: [{ url, label: offline ? 'Local File' : 'Detected Stream', referer, userAgent, cookie }]
  };
  state.currentServerIdx = 0;
  switchTab('tv');
  await startStreamAt(0);
}

async function playChannel(ch, serverIdx = 0) {
  state.isOfflinePlayback = false;
  state.currentChannel = ch;
  state.currentServerIdx = Math.max(0, Math.min(serverIdx, ch.servers.length - 1));
  if (!String(ch.id).startsWith('DIRECT:')) {
    window.tveasy.recordWatch(ch.id);
  }
  renderChannels();
  await startStreamAt(state.currentServerIdx);
}

async function startStreamAt(idx) {
  const ch = state.currentChannel;
  if (!ch || !ch.servers || !ch.servers.length) return;
  state.currentServerIdx = idx;
  const srv = ch.servers[idx];

  destroyHls();
  const video = $('videoPlayer');
  $('videoPlaceholder').classList.add('hidden');
  $('hudChannelTitle').textContent = ch.name;
  $('nowPlayingName').textContent = ch.name;
  $('nowPlayingMeta').textContent = ` • ${srv.label || 'Server ' + (idx + 1)}`;
  $('hudBadgeLabel').textContent = state.isOfflinePlayback ? 'OFFLINE' : 'LIVE';
  $('hudServerBadge').textContent = `${idx + 1} / ${ch.servers.length}`;
  $('btnFavPlayer').textContent = ch.isFavorite ? '★' : '☆';

  // Populate server dropdown & quick pills
  const sel = $('serverSelect');
  sel.innerHTML = '';
  const pills = $('serverPills');
  pills.innerHTML = '';
  ch.servers.forEach((s, i) => {
    const opt = document.createElement('option');
    opt.value = String(i);
    opt.textContent = `${i + 1}. ${s.label || 'Server'}`;
    if (i === idx) opt.selected = true;
    sel.appendChild(opt);

    const p = document.createElement('button');
    p.className = `chip${i === idx ? ' active' : ''}`;
    p.textContent = `S${i + 1}`;
    p.title = s.url;
    p.addEventListener('click', () => startStreamAt(i));
    pills.appendChild(p);
  });

  $('qualitySelect').classList.add('hidden');
  await window.tveasy.setStreamHeaders(state.isOfflinePlayback ? { url: '' } : {
    url: srv.url,
    referer: srv.referer || '',
    userAgent: srv.userAgent || ''
  });

  const scheduleFailover = () => {
    if (state.isOfflinePlayback || !state.settings.autoFailover || ch.servers.length <= 1) return;
    const ms = Math.max(5, Number(state.settings.failoverTimeoutSeconds) || 12) * 1000;
    state.failoverTimer = setTimeout(() => {
      const next = (state.currentServerIdx + 1) % ch.servers.length;
      showPlayerStatus(`Switching → S${next + 1}/${ch.servers.length}`);
      startStreamAt(next);
    }, ms);
  };

  const isHls = !state.isOfflinePlayback && (/\.m3u8/i.test(srv.url) || /\/hls\//i.test(srv.url));
  if (isHls && window.Hls && window.Hls.isSupported()) {
    const hls = new window.Hls({ enableWorker: true, lowLatencyMode: false, maxBufferLength: 24 });
    state.hls = hls;
    hls.loadSource(srv.url);
    hls.attachMedia(video);
    scheduleFailover();

    hls.on(window.Hls.Events.MANIFEST_PARSED, (_e, data) => {
      clearTimeout(state.failoverTimer);
      video.play().catch(() => {});
      if (!String(ch.id).startsWith('DIRECT:')) {
        window.tveasy.saveWorkingServer(ch.id, idx);
      }
      if (data.levels && data.levels.length > 1) {
        const qSel = $('qualitySelect');
        qSel.innerHTML = '<option value="-1">Auto</option>';
        data.levels.forEach((lv, li) => {
          const o = document.createElement('option');
          o.value = String(li);
          o.textContent = lv.height ? `${lv.height}p` : `L${li + 1}`;
          qSel.appendChild(o);
        });
        qSel.classList.remove('hidden');
      }
    });

    hls.on(window.Hls.Events.ERROR, (_e, data) => {
      if (data && data.fatal) {
        clearTimeout(state.failoverTimer);
        if (ch.servers.length > 1 && state.settings.autoFailover) {
          const next = (state.currentServerIdx + 1) % ch.servers.length;
          showPlayerStatus(`Server error — S${next + 1}/${ch.servers.length}`);
          setTimeout(() => startStreamAt(next), 500);
        } else {
          showPlayerStatus('Stream failed to load', 4000);
        }
      }
    });
  } else {
    video.src = srv.url;
    video.play().catch(() => {});
    scheduleFailover();
    video.onplaying = () => {
      clearTimeout(state.failoverTimer);
      if (!String(ch.id).startsWith('DIRECT:')) window.tveasy.saveWorkingServer(ch.id, idx);
    };
    video.onerror = () => {
      clearTimeout(state.failoverTimer);
      if (!state.isOfflinePlayback && ch.servers.length > 1 && state.settings.autoFailover) {
        const next = (state.currentServerIdx + 1) % ch.servers.length;
        showPlayerStatus(`Switching → S${next + 1}/${ch.servers.length}`);
        setTimeout(() => startStreamAt(next), 500);
      } else {
        showPlayerStatus('Playback error', 4000);
      }
    };
  }
}

/* ===== Sports & PPV ===== */
async function loadPpvEvents() {
  const grid = $('sportsGrid');
  grid.innerHTML = `<p class="muted" style="padding:18px">Loading PPV.ST…</p>`;
  try {
    state.ppvEvents = await window.tveasy.fetchPpvEvents();
    renderSports();
  } catch (e) {
    grid.innerHTML = `<p class="muted" style="padding:18px">${escapeHtml(e.message)}</p>`;
  }
}

async function loadSportsChannels() {
  const query = $('sportsSearchInput').value.trim();
  state.sportsChannels = await window.tveasy.listChannels({ countryCode: 'SPORTS_ALL', category: 'ALL', query });
  renderSports();
}

function renderSports() {
  const grid = $('sportsGrid');
  grid.innerHTML = '';
  const q = $('sportsSearchInput').value.trim().toLowerCase();

  if (state.sportSubTab === 'events') {
    const filtered = q ? state.ppvEvents.filter((e) => `${e.name} ${e.category}`.toLowerCase().includes(q)) : state.ppvEvents;
    for (const ev of filtered) {
      const card = document.createElement('div');
      card.className = 'event-card glass-surface';
      const poster = ev.posterUrl ? `<img class="event-poster" src="${escapeHtml(ev.posterUrl)}" alt="" onerror="this.style.display='none'" />` : '';
      card.innerHTML = `
        ${poster}
        <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
          <span class="mini-tag">${escapeHtml(ev.category)}</span>
          ${ev.viewers ? `<span class="muted">👁 ${escapeHtml(ev.viewers)}</span>` : ''}
        </div>
        <strong style="font-size:13.5px">${escapeHtml(ev.name)}</strong>
      `;
      card.addEventListener('click', () => {
        const base = ev.iframeUrl;
        const servers = [
          { label: ev.sourceTag || 'Server 1 (JW)', url: base },
          { label: 'Server 1 (Clappr)', url: `${base.split('#')[0]}#player=clappr` },
          ...(ev.substreams || []).map((s) => ({ label: s.label, url: s.iframeUrl }))
        ];
        openPortal({ title: ev.name, servers, referer: state.settings.ppvUrl || 'https://ppv.st/' });
      });
      grid.appendChild(card);
    }
    return;
  }

  for (const ch of state.sportsChannels) {
    const card = document.createElement('div');
    card.className = 'event-card glass-surface';
    card.innerHTML = `
      <div style="display:flex;align-items:center;gap:10px">
        <div class="flag-circle">${flagMarkup(ch.countryCode)}</div>
        <div>
          <strong>${escapeHtml(ch.name)}</strong>
          <div class="muted">${ch.servers.length} servers</div>
        </div>
      </div>
    `;
    card.addEventListener('click', () => playChannel(ch, ch.lastWorkingServerIndex || 0));
    grid.appendChild(card);
  }
}

/* ===== Movies & SweetFox ===== */
function renderMovieBookmarks() {
  const strip = $('movieBookmarksStrip');
  strip.innerHTML = '';
  for (const bm of state.bookmarks || []) {
    const el = document.createElement('div');
    el.className = 'bookmark-chip glass-surface';
    el.innerHTML = `<span>${escapeHtml(bm.name)}</span><button title="Delete">✕</button>`;
    el.querySelector('span').addEventListener('click', () => openPortal({ title: bm.name, servers: [{ label: bm.name, url: bm.url }] }));
    el.querySelector('button').addEventListener('click', async () => {
      state.bookmarks = await window.tveasy.deleteBookmark(bm.id);
      renderMovieBookmarks();
    });
    strip.appendChild(el);
  }
}

async function loadMoviesTrending() {
  const grid = $('moviesGrid');
  grid.innerHTML = `<p class="muted" style="padding:18px">Loading SweetFox…</p>`;
  try {
    state.movies = await window.tveasy.fetchSweetFoxTrending();
    renderMovies();
  } catch (e) {
    grid.innerHTML = `<p class="muted" style="padding:18px">${escapeHtml(e.message)}</p>`;
  }
}

async function searchMovies() {
  const q = $('movieSearchInput').value.trim();
  if (!q) return loadMoviesTrending();
  try {
    state.movies = await window.tveasy.searchSweetFox(q);
    renderMovies();
  } catch (e) {
    toast(e.message);
  }
}

function renderMovies() {
  const grid = $('moviesGrid');
  grid.innerHTML = '';
  for (const item of state.movies) {
    const card = document.createElement('div');
    card.className = 'poster-card glass-surface';
    const meta = [item.type, item.year, item.rating ? `★ ${item.rating}` : ''].filter(Boolean).join(' • ');
    card.innerHTML = `
      <img class="poster-img" src="${escapeHtml(item.posterUrl || '')}" alt="" onerror="this.style.opacity='0.2'" />
      <div class="poster-body">
        <div class="poster-title" title="${escapeHtml(item.title)}">${escapeHtml(item.title)}</div>
        <div class="muted">${escapeHtml(meta)}</div>
        <div class="poster-actions">
          <button class="glass-btn primary btn-watch">${escapeHtml(t('watch'))}</button>
          <button class="glass-btn btn-dl">${escapeHtml(t('download'))}</button>
        </div>
      </div>
    `;
    card.querySelector('.poster-img').addEventListener('click', () => handleMovieClick(item, false));
    card.querySelector('.btn-watch').addEventListener('click', () => handleMovieClick(item, false));
    card.querySelector('.btn-dl').addEventListener('click', () => handleMovieClick(item, true));
    grid.appendChild(card);
  }
}

async function handleMovieClick(item, autoDownload) {
  let target = item;
  if (!target.tmdbId) {
    try {
      const results = await window.tveasy.searchSweetFox(item.title);
      target = results.find((r) => r.title.toLowerCase() === item.title.toLowerCase()) || results[0];
    } catch (_) {}
  }
  if (!target || !target.tmdbId) {
    const base = (state.settings.sweetfoxUrl || 'https://sweetfox.st').replace(/\/+$/, '');
    return openPortal({ title: item.title, servers: [{ label: 'SweetFox', url: `${base}/search/${encodeURIComponent(item.title)}` }], autoDownload });
  }
  if (target.mediaType === 'tv') {
    const seasons = await window.tveasy.fetchSweetFoxSeasons(target.tmdbId).catch(() => [{ seasonNumber: 1, episodeCount: 12, name: 'Season 1' }]);
    showSeasonModal(target, seasons, autoDownload);
  } else {
    const servers = await window.tveasy.buildSweetFoxServers({ mediaType: 'movie', tmdbId: target.tmdbId, season: 1, episode: 1 });
    openPortal({ title: target.title, servers, referer: state.settings.sweetfoxUrl, autoDownload });
  }
}

function showSeasonModal(series, seasons, autoDownload) {
  openModal(`${series.title} — ${t('select_season')}`, (body) => {
    const grid = document.createElement('div');
    grid.className = 'modal-grid';
    for (const s of seasons) {
      const b = document.createElement('button');
      b.className = 'glass-btn';
      b.textContent = `${t('season_n')} ${s.seasonNumber} (${s.episodeCount})`;
      b.addEventListener('click', () => showEpisodeModal(series, s, autoDownload));
      grid.appendChild(b);
    }
    body.appendChild(grid);
  });
}

function showEpisodeModal(series, season, autoDownload) {
  openModal(`${series.title} — S${season.seasonNumber} ${t('select_episode')}`, (body) => {
    const grid = document.createElement('div');
    grid.className = 'modal-grid';
    const maxEp = Math.min(200, season.episodeCount || 12);
    for (let ep = 1; ep <= maxEp; ep++) {
      const b = document.createElement('button');
      b.className = 'glass-btn';
      b.textContent = `${t('episode_n')} ${ep}`;
      b.addEventListener('click', async () => {
        closeModal();
        const servers = await window.tveasy.buildSweetFoxServers({ mediaType: 'tv', tmdbId: series.tmdbId, season: season.seasonNumber, episode: ep });
        openPortal({ title: `${series.title} S${season.seasonNumber}E${ep}`, servers, referer: state.settings.sweetfoxUrl, autoDownload });
      });
      grid.appendChild(b);
    }
    body.appendChild(grid);
  });
}

/* ===== Portal Webview ===== */
async function openPortal({ title, servers, referer = '', autoDownload = false }) {
  state.portalTitle = title;
  state.portalServers = servers;
  state.portalDetectedStream = null;
  state.portalAutoDownload = Boolean(autoDownload);
  state.portalBlockedCount = await window.tveasy.resetPortalBlocked();

  $('portalTitle').textContent = title;
  $('portalStatus').textContent = `${t('blocked_ads')} 0`;
  $('portalPlayNative').classList.add('hidden');
  $('portalDownloadBtn').classList.add('hidden');

  const sel = $('portalServerSelect');
  sel.innerHTML = '';
  if (servers.length > 1) {
    servers.forEach((s, i) => {
      const o = document.createElement('option');
      o.value = String(i);
      o.textContent = s.label || `Server ${i + 1}`;
      sel.appendChild(o);
    });
    sel.classList.remove('hidden');
  } else {
    sel.classList.add('hidden');
  }

  $('portalOverlay').classList.remove('hidden');
  const wv = $('portalWebview');
  wv.src = servers[0].url;
}

function closePortal() {
  $('portalOverlay').classList.add('hidden');
  $('portalWebview').src = 'about:blank';
  state.portalDetectedStream = null;
}

/* ===== Downloads ===== */
function fmtBytes(b) {
  const n = Number(b || 0);
  if (n < 1024) return `${n} B`;
  if (n < 1048576) return `${(n / 1024).toFixed(1)} KB`;
  if (n < 1073741824) return `${(n / 1048576).toFixed(1)} MB`;
  return `${(n / 1073741824).toFixed(2)} GB`;
}

function renderDownloads() {
  const activeCount = (state.downloads || []).filter((d) => d.status === 'downloading').length;
  const badge = $('dlBadge');
  badge.textContent = String(activeCount);
  badge.classList.toggle('hidden', activeCount === 0);
  $('downloadsPathLabel').textContent = state.downloadsDir;

  const box = $('downloadsList');
  box.innerHTML = '';
  if (!state.downloads.length) {
    box.innerHTML = `<div class="glass-surface dl-card"><p class="muted">${escapeHtml(t('empty_downloads'))}</p></div>`;
    return;
  }

  for (const d of state.downloads) {
    const card = document.createElement('div');
    card.className = 'dl-card glass-surface';
    const statusLabel = d.status === 'completed' ? t('completed') : (d.status === 'downloading' ? t('downloading') : (d.status === 'failed' ? t('failed') : t('cancelled')));
    const sizeInfo = d.totalBytes > 0 ? `${fmtBytes(d.receivedBytes)} / ${fmtBytes(d.totalBytes)}` : fmtBytes(d.receivedBytes);
    const speedInfo = d.status === 'downloading' && d.speedBps > 0 ? ` • ${fmtBytes(d.speedBps)}/s` : '';
    const segInfo = d.kind === 'hls' && d.segmentsTotal > 0 ? ` • ${d.segmentsDone}/${d.segmentsTotal} seg` : '';

    card.innerHTML = `
      <div class="dl-top">
        <strong>${escapeHtml(d.fileName || d.title)}</strong>
        <span class="mini-tag">${escapeHtml(statusLabel)} ${d.status === 'downloading' ? `${d.progress}%` : ''}</span>
      </div>
      <div class="muted">${escapeHtml(sizeInfo + speedInfo + segInfo)}${d.error ? ` • ${escapeHtml(d.error)}` : ''}</div>
      <div class="dl-bar"><i style="width:${Math.max(2, d.progress || 0)}%"></i></div>
      <div class="dl-actions">
        ${d.status === 'completed' && d.fileUrl ? `<button class="glass-btn primary btn-play-off">${escapeHtml(t('play_offline'))}</button>` : ''}
        ${d.status === 'downloading' ? `<button class="glass-btn btn-cancel">${escapeHtml(t('cancel'))}</button>` : ''}
        <button class="glass-btn btn-folder">${escapeHtml(t('show_folder'))}</button>
        <button class="glass-btn btn-del" style="color:var(--danger)">${escapeHtml(t('delete'))}</button>
      </div>
    `;
    card.querySelector('.btn-play-off')?.addEventListener('click', () => playDirectStream({ title: d.fileName, url: d.fileUrl, offline: true }));
    card.querySelector('.btn-cancel')?.addEventListener('click', () => window.tveasy.cancelDownload(d.id));
    card.querySelector('.btn-folder')?.addEventListener('click', () => window.tveasy.showDownloadInFolder(d.filePath));
    card.querySelector('.btn-del')?.addEventListener('click', () => window.tveasy.removeDownload(d.id, true));
    box.appendChild(card);
  }
}

/* ===== Modals ===== */
function openModal(title, builder) {
  $('modalTitle').textContent = title;
  const body = $('modalBody');
  body.innerHTML = '';
  builder(body);
  $('modalOverlay').classList.remove('hidden');
}
function closeModal() { $('modalOverlay').classList.add('hidden'); }

function renderCustomPlaylists() {
  const box = $('customPlaylistsBox');
  box.innerHTML = '';
  for (const pl of state.customPlaylists || []) {
    const row = document.createElement('div');
    row.className = 'mini-list-item';
    row.innerHTML = `<span>${escapeHtml(pl.name)} (${pl.channelCount})</span><button class="win-btn close">✕</button>`;
    row.querySelector('button').addEventListener('click', async () => {
      state.customPlaylists = await window.tveasy.deletePlaylist(pl.id);
      renderCustomPlaylists();
    });
    box.appendChild(row);
  }
}

function bindEvents() {
  $('btnWinMin').onclick = () => window.tveasy.windowControl('minimize');
  $('btnWinMax').onclick = () => window.tveasy.windowControl('maximize');
  $('btnWinClose').onclick = () => window.tveasy.windowControl('close');
  $('btnMiniQuick').onclick = () => window.tveasy.windowControl('miniPlayer');
  $('modalClose').onclick = closeModal;
  $('modalOverlay').onclick = (e) => { if (e.target === $('modalOverlay')) closeModal(); };

  $('btnLangQuick').onclick = async () => {
    const next = state.settings.language === 'en' ? 'fa' : 'en';
    state.settings = await window.tveasy.updateSettings({ language: next });
    applyLocaleAndTheme();
  };
  $('btnThemeQuick').onclick = async () => {
    const next = state.settings.theme === 'light' ? 'dark' : 'light';
    state.settings = await window.tveasy.updateSettings({ theme: next });
    applyLocaleAndTheme();
  };

  document.querySelectorAll('.nav-item[data-tab]').forEach((b) => b.onclick = () => switchTab(b.dataset.tab));

  $('tvSearchInput').oninput = () => loadChannels();
  $('btnSyncCountry').onclick = async () => {
    if (['FAV', 'RECENT', 'CUSTOM'].includes(state.activeCountry)) return;
    toast(`Syncing ${state.activeCountry}…`);
    try {
      const res = await window.tveasy.syncCountry(state.activeCountry);
      state.channels = res.channels;
      renderChannels();
      toast(`Synced ${res.count} channels`);
    } catch (e) {
      toast(e.message);
    }
  };

  // Player controls
  const video = $('videoPlayer');
  $('btnPlayPause').onclick = () => {
    if (video.paused) { video.play().catch(() => {}); $('btnPlayPause').textContent = '⏸'; }
    else { video.pause(); $('btnPlayPause').textContent = '▶'; }
  };
  $('btnMute').onclick = () => {
    video.muted = !video.muted;
    $('btnMute').textContent = video.muted ? '🔇' : '🔊';
  };
  $('volumeSlider').oninput = (e) => { video.volume = Number(e.target.value); video.muted = video.volume === 0; };
  $('btnReloadStream').onclick = () => startStreamAt(state.currentServerIdx);
  $('serverSelect').onchange = (e) => startStreamAt(Number(e.target.value));
  $('qualitySelect').onchange = (e) => { if (state.hls) state.hls.currentLevel = Number(e.target.value); };
  $('btnFullscreen').onclick = () => {
    if (document.fullscreenElement) document.exitFullscreen();
    else $('videoShell').requestFullscreen().catch(() => {});
  };
  $('btnPrevCh').onclick = () => {
    if (!state.currentChannel || !state.channels.length) return;
    const i = state.channels.findIndex((c) => c.id === state.currentChannel.id);
    playChannel(state.channels[(i - 1 + state.channels.length) % state.channels.length]);
  };
  $('btnNextCh').onclick = () => {
    if (!state.currentChannel || !state.channels.length) return;
    const i = state.channels.findIndex((c) => c.id === state.currentChannel.id);
    playChannel(state.channels[(i + 1) % state.channels.length]);
  };
  $('btnFavPlayer').onclick = async () => {
    if (!state.currentChannel || String(state.currentChannel.id).startsWith('DIRECT:')) return;
    const fav = await window.tveasy.toggleFavorite(state.currentChannel.id);
    state.currentChannel.isFavorite = fav;
    $('btnFavPlayer').textContent = fav ? '★' : '☆';
    loadChannels();
  };

  // Sports
  document.querySelectorAll('.seg-btn[data-sport-sub]').forEach((b) => {
    b.onclick = () => {
      state.sportSubTab = b.dataset.sportSub;
      document.querySelectorAll('.seg-btn[data-sport-sub]').forEach((x) => x.classList.toggle('active', x === b));
      if (state.sportSubTab === 'events') loadPpvEvents(); else loadSportsChannels();
    };
  });
  $('sportsSearchInput').oninput = () => (state.sportSubTab === 'events' ? renderSports() : loadSportsChannels());
  $('btnRefreshPpv').onclick = () => (state.sportSubTab === 'events' ? loadPpvEvents() : loadSportsChannels());
  $('btnOpenPpvSite').onclick = () => openPortal({ title: 'PPV.ST', servers: [{ label: 'PPV.ST', url: state.settings.ppvUrl || 'https://ppv.st/' }] });

  // Movies
  $('btnSearchMovies').onclick = searchMovies;
  $('movieSearchInput').onkeydown = (e) => { if (e.key === 'Enter') searchMovies(); };
  $('btnOpenSweetfox').onclick = () => openPortal({ title: 'SweetFox', servers: [{ label: 'SweetFox', url: state.settings.sweetfoxUrl || 'https://sweetfox.st/' }] });
  $('btnAddMovieSite').onclick = () => {
    openModal(t('add_site'), (body) => {
      body.innerHTML = `
        <input id="newSiteName" class="glass-input" placeholder="${escapeHtml(t('site_name'))}" />
        <input id="newSiteUrl" class="glass-input" dir="ltr" placeholder="${escapeHtml(t('site_url'))}" />
        <button id="saveNewSite" class="glass-btn primary">${escapeHtml(t('save'))}</button>
      `;
      body.querySelector('#saveNewSite').onclick = async () => {
        const n = body.querySelector('#newSiteName').value.trim();
        const u = body.querySelector('#newSiteUrl').value.trim();
        if (!n || !u) return;
        state.bookmarks = await window.tveasy.addBookmark(n, u);
        renderMovieBookmarks();
        closeModal();
      };
    });
  };

  // Downloads
  $('btnOpenDownloadsFolder').onclick = () => window.tveasy.openDownloadsDir();

  // Portal
  $('portalClose').onclick = closePortal;
  $('portalBack').onclick = () => { const wv = $('portalWebview'); if (wv.canGoBack()) wv.goBack(); else closePortal(); };
  $('portalReload').onclick = () => $('portalWebview').reload();
  $('portalOpenExt').onclick = () => window.tveasy.openExternal($('portalWebview').src);
  $('portalServerSelect').onchange = (e) => {
    const s = state.portalServers[Number(e.target.value)];
    if (!s) return;
    state.portalDetectedStream = null;
    $('portalPlayNative').classList.add('hidden');
    $('portalDownloadBtn').classList.add('hidden');
    $('portalWebview').src = s.url;
  };
  $('portalPlayNative').onclick = () => {
    const s = state.portalDetectedStream;
    if (!s) return;
    closePortal();
    playDirectStream({ title: state.portalTitle, ...s });
  };
  $('portalDownloadBtn').onclick = async () => {
    const s = state.portalDetectedStream;
    if (!s) return;
    const res = await window.tveasy.startDownload({ title: state.portalTitle, ...s });
    toast(`${t('dl_started')} ${res.fileName}`);
    switchTab('downloads');
    closePortal();
  };

  // Settings
  $('settingLanguage').onchange = async (e) => { state.settings = await window.tveasy.updateSettings({ language: e.target.value }); applyLocaleAndTheme(); };
  $('settingTheme').onchange = async (e) => { state.settings = await window.tveasy.updateSettings({ theme: e.target.value }); applyLocaleAndTheme(); };
  $('settingAutoFailover').onchange = async (e) => { state.settings = await window.tveasy.updateSettings({ autoFailover: e.target.checked }); };
  $('settingTimeout').onchange = async (e) => { state.settings = await window.tveasy.updateSettings({ failoverTimeoutSeconds: Math.max(5, Number(e.target.value) || 12) }); };
  $('btnSaveUrls').onclick = async () => {
    state.settings = await window.tveasy.updateSettings({
      sweetfoxUrl: $('settingSweetfoxUrl').value.trim(),
      ppvUrl: $('settingPpvUrl').value.trim()
    });
    toast(t('saved'));
  };
  $('btnAddPlaylist').onclick = async () => {
    const name = $('playlistNameInput').value.trim();
    const url = $('playlistUrlInput').value.trim();
    if (!url) return;
    try {
      const res = await window.tveasy.addPlaylist(name || 'M3U', url);
      state.customPlaylists = res.playlists;
      $('playlistNameInput').value = '';
      $('playlistUrlInput').value = '';
      renderCustomPlaylists();
      toast(`Added (${res.count} channels)`);
    } catch (e) {
      toast(e.message);
    }
  };
  $('btnOpenGithub').onclick = () => window.tveasy.openExternal('https://github.com/arshiatxd/TVZ---TvEasy');
  $('btnCheckUpdate').onclick = async () => {
    try {
      const info = await window.tveasy.checkUpdate();
      if (info.hasUpdate) {
        openModal(`${t('update_available')} ${info.tagName}`, (body) => {
          const pre = document.createElement('pre');
          pre.style.whiteSpace = 'pre-wrap';
          pre.style.fontSize = '12px';
          pre.style.fontFamily = 'inherit';
          pre.textContent = info.notes.slice(0, 1200);
          body.appendChild(pre);
          const btn = document.createElement('button');
          btn.className = 'glass-btn primary';
          btn.textContent = info.asset ? `Download ${info.asset.name}` : 'Open Releases';
          btn.onclick = () => window.tveasy.openExternal(info.asset?.browser_download_url || info.htmlUrl);
          body.appendChild(btn);
        });
      } else {
        toast(`${t('up_to_date')} (v${state.version})`);
      }
    } catch (e) {
      toast(e.message);
    }
  };

  // Main-process push listeners
  window.tveasy.onDownloadsUpdated((list) => {
    state.downloads = list;
    renderDownloads();
  });
  window.tveasy.onPortalBlockedCount((count) => {
    state.portalBlockedCount = count;
    if (!state.portalDetectedStream) $('portalStatus').textContent = `${t('blocked_ads')} ${count}`;
  });
  window.tveasy.onPortalStreamDetected(async (stream) => {
    state.portalDetectedStream = stream;
    $('portalPlayNative').classList.remove('hidden');
    $('portalDownloadBtn').classList.remove('hidden');
    $('portalStatus').textContent = 'Stream detected — ready to play or download';
    if (state.portalAutoDownload) {
      state.portalAutoDownload = false;
      const res = await window.tveasy.startDownload({ title: state.portalTitle, ...stream });
      toast(`${t('dl_started')} ${res.fileName}`);
      switchTab('downloads');
      closePortal();
    }
  });
}

async function init() {
  const boot = await window.tveasy.bootstrap();
  state.version = boot.version;
  state.settings = boot.settings;
  state.countries = boot.countries;
  state.bookmarks = boot.bookmarks;
  state.customPlaylists = boot.customPlaylists;
  state.downloadsDir = boot.downloadsDir;
  state.downloads = boot.downloads;
  $('versionPill').textContent = `v${boot.version}`;

  bindEvents();
  applyLocaleAndTheme();
  renderMovieBookmarks();
  renderCustomPlaylists();
  await loadChannels();
}

init();
