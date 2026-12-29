'use strict';

/* TvEasy v0.9 Enhancement Layer (DMCA-safe — contains zero hardcoded third-party streaming domains) */
(function () {
  const CW_KEY = 'tveasy_continue_watching_v1';
  const COL1_KEY = 'tveasy_tv_col1_px';
  const COL2_KEY = 'tveasy_tv_col2_px';

  function loadContinueWatching() {
    try {
      const arr = JSON.parse(localStorage.getItem(CW_KEY) || '[]');
      return Array.isArray(arr) ? arr : [];
    } catch (_) {
      return [];
    }
  }

  function recordContinueWatching(item) {
    if (!item || !item.title) return;
    const list = loadContinueWatching();
    const id = String(item.tmdbId || item.mlUid || item.kitsuId || item.id || item.title);
    const filtered = list.filter((x) => String(x._cwId) !== id);
    filtered.unshift({
      ...item,
      _cwId: id,
      _progress: Math.max(15, Math.min(90, Number(item._progress) || 32)),
      _ts: Date.now()
    });
    try {
      localStorage.setItem(CW_KEY, JSON.stringify(filtered.slice(0, 14)));
    } catch (_) {}
  }

  function formatKickoffLocal(iso) {
    if (!iso) return '';
    try {
      const d = new Date(iso);
      if (isNaN(d.getTime())) return '';
      return d.toLocaleString([], { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' });
    } catch (_) {
      return '';
    }
  }

  async function playBroadcasterByQuery(query) {
    try {
      const list = await window.tveasy.listChannels({ countryCode: 'SPORTS_ALL', category: 'ALL', query });
      if (list && list.length) {
        switchTab('tv');
        playChannel(list[0], list[0].lastWorkingServerIndex || 0);
        return;
      }
      const allFallback = await window.tveasy.listChannels({ countryCode: 'IR', category: 'ALL', query });
      if (allFallback && allFallback.length) {
        switchTab('tv');
        playChannel(allFallback[0], allFallback[0].lastWorkingServerIndex || 0);
        return;
      }
      toast(`${query} — not found locally. Check Live Matches.`);
    } catch (e) {
      toast(e.message);
    }
  }

  function buildHeroBanner(container, items, stateKey, onWatch, onDownload) {
    if (!container) return;
    const pool = (items || []).filter((x) => x && (x.backdropUrl || x.posterUrl)).slice(0, 6);
    if (!pool.length) {
      container.classList.add('hidden');
      container.innerHTML = '';
      return;
    }
    container.classList.remove('hidden');
    const idx = ((Number(state[stateKey]) || 0) % pool.length + pool.length) % pool.length;
    state[stateKey] = idx;
    const item = pool[idx];
    const title = localizedMovieTitle(item);
    const bg = item.backdropUrl || item.posterUrl;
    const metaParts = [];
    if (item.year) metaParts.push(`<span>${escapeHtml(item.year)}</span>`);
    if (item.duration) metaParts.push(`<span>${escapeHtml(item.duration)}</span>`);
    if (item.rating) metaParts.push(`<span class="hero-rating-badge">★ ${escapeHtml(item.rating)}</span>`);
    if (item.type) metaParts.push(`<span>${escapeHtml(item.type)}</span>`);

    container.innerHTML = `
      <img class="hero-backdrop" src="${escapeHtml(bg)}" alt="" onerror="this.style.opacity='0.25'" />
      <div class="hero-scrim"></div>
      <div class="hero-content">
        <div class="hero-title">${escapeHtml(title)}</div>
        <div class="hero-meta">${metaParts.join('')}</div>
        ${item.overview ? `<div class="hero-synopsis">${escapeHtml(item.overview)}</div>` : ''}
        <div class="hero-actions">
          <button type="button" class="hero-watch-btn" data-hero-watch="1">▶ ${escapeHtml(t('watch'))}</button>
          ${onDownload ? `<button type="button" class="hero-icon-btn" data-hero-dl="1" title="${escapeHtml(t('download'))}">↓</button>` : ''}
        </div>
      </div>
      <div class="hero-controls" dir="ltr">
        <button type="button" class="hero-icon-btn" data-hero-prev="1" aria-label="Previous">‹</button>
        <div class="hero-dots">
          ${pool.map((_, i) => `<button type="button" class="hero-dot${i === idx ? ' active' : ''}" data-hero-dot="${i}" aria-label="Slide ${i + 1}"></button>`).join('')}
        </div>
        <button type="button" class="hero-icon-btn" data-hero-next="1" aria-label="Next">›</button>
        <button type="button" class="hero-icon-btn" data-hero-pause="1" aria-label="Pause">${state.heroPaused ? '▶' : '❚❚'}</button>
      </div>
    `;
    container.querySelector('[data-hero-watch]')?.addEventListener('click', () => {
      recordContinueWatching(item);
      onWatch(item);
    });
    if (onDownload) {
      container.querySelector('[data-hero-dl]')?.addEventListener('click', () => onDownload(item));
    }
    container.querySelector('[data-hero-prev]')?.addEventListener('click', () => {
      state[stateKey] = (idx - 1 + pool.length) % pool.length;
      buildHeroBanner(container, items, stateKey, onWatch, onDownload);
    });
    container.querySelector('[data-hero-next]')?.addEventListener('click', () => {
      state[stateKey] = (idx + 1) % pool.length;
      buildHeroBanner(container, items, stateKey, onWatch, onDownload);
    });
    container.querySelector('[data-hero-pause]')?.addEventListener('click', () => {
      state.heroPaused = !state.heroPaused;
      buildHeroBanner(container, items, stateKey, onWatch, onDownload);
    });
    container.querySelectorAll('[data-hero-dot]').forEach((d) => {
      d.addEventListener('click', () => {
        state[stateKey] = Number(d.dataset.heroDot) || 0;
        buildHeroBanner(container, items, stateKey, onWatch, onDownload);
      });
    });
  }

  function buildPosterShelf(title, items, { isContinue = false, onSeeAll = null, onClickItem = null } = {}) {
    if (!items || !items.length) return null;
    const sec = document.createElement('section');
    sec.className = 'shelf-section';
    const head = document.createElement('div');
    head.className = 'shelf-header';
    head.innerHTML = `<div class="shelf-title">${escapeHtml(title)}</div>`;
    if (onSeeAll) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = 'shelf-see-all';
      btn.textContent = `${t('see_all')} ›`;
      btn.onclick = onSeeAll;
      head.appendChild(btn);
    }
    sec.appendChild(head);

    const wrap = document.createElement('div');
    wrap.className = 'shelf-row-wrap';
    const row = document.createElement('div');
    row.className = 'shelf-row';
    for (const item of items.slice(0, 18)) {
      const card = document.createElement('button');
      card.type = 'button';
      card.className = 'shelf-card';
      const displayTitle = localizedMovieTitle(item);
      const sub = [item.year, item.rating ? `★ ${item.rating}` : ''].filter(Boolean).join(' • ');
      card.innerHTML = `
        <div class="shelf-poster">
          ${item.posterUrl ? `<img src="${escapeHtml(item.posterUrl)}" alt="${escapeHtml(displayTitle)}" loading="lazy" onerror="this.style.opacity='0.2'" />` : ''}
          ${isContinue ? `<div class="cw-play-badge">▶</div><div class="cw-progress"><i style="width:${Number(item._progress) || 35}%"></i></div>` : ''}
        </div>
        <div class="shelf-card-title">${escapeHtml(displayTitle)}</div>
        ${sub ? `<div class="shelf-card-sub">${escapeHtml(sub)}</div>` : ''}
      `;
      card.onclick = () => {
        recordContinueWatching(item);
        if (onClickItem) onClickItem(item);
      };
      row.appendChild(card);
    }
    wrap.appendChild(row);
    sec.appendChild(wrap);
    return sec;
  }

  function renderMoviesShowcase() {
    const homeWrap = $('moviesHomeWrap');
    const grid = $('moviesGrid');
    const hero = $('moviesHero');
    const shelves = $('moviesShelves');
    if (!homeWrap || !grid || !hero || !shelves) return;

    const q = $('movieSearchInput').value.trim();
    const showGrid = Boolean(q || state.moviesShowFullGrid || state.moviesGenreId || state.moviesMediaFilter !== 'all' || state.moviesOriginFilter !== 'all');
    homeWrap.classList.toggle('hidden', showGrid);
    grid.classList.toggle('hidden', !showGrid);
    if (showGrid) return;

    const all = state.movies || [];
    const moviesOnly = all.filter((x) => x.mediaType === 'movie');
    const seriesOnly = all.filter((x) => x.mediaType === 'tv');
    const irOnly = all.filter((x) => x.isIranian);
    const dubOnly = all.filter((x) => x.dubbed || x.bilingual);
    const cw = loadContinueWatching().filter((x) => !x.isAnime);

    buildHeroBanner(
      hero,
      all.slice(0, 6),
      'heroIndexMovies',
      (item) => handleMovieClick(item, false),
      (item) => handleMovieClick(item, true)
    );
    shelves.innerHTML = '';

    const defs = [
      { title: t('continue_watching'), list: cw, isContinue: true, onSeeAll: null },
      { title: t('featured_movies'), list: moviesOnly, onSeeAll: () => { state.moviesShowFullGrid = true; state.moviesMediaFilter = 'movie'; renderMoviesShowcase(); renderMovies(); } },
      { title: t('featured_series'), list: seriesOnly, onSeeAll: () => { state.moviesShowFullGrid = true; state.moviesMediaFilter = 'tv'; renderMoviesShowcase(); renderMovies(); } },
      { title: t('iranian_cinema'), list: irOnly, onSeeAll: () => { state.moviesShowFullGrid = true; state.moviesOriginFilter = 'iranian'; renderMoviesShowcase(); renderMovies(); } },
      { title: t('persian_dubbed'), list: dubOnly, onSeeAll: () => { state.moviesShowFullGrid = true; state.moviesMediaFilter = 'dubbed'; renderMoviesShowcase(); renderMovies(); } }
    ];
    for (const d of defs) {
      const el = buildPosterShelf(d.title, d.list, {
        isContinue: d.isContinue,
        onSeeAll: d.onSeeAll,
        onClickItem: (item) => handleMovieClick(item, false)
      });
      if (el) shelves.appendChild(el);
    }
  }

  async function loadKitsuAnimeHome(force = false) {
    if (state.storeEdition || !window.tveasy.fetchKitsuAnime) return;
    const q = $('cartoonSearchInput').value.trim();
    if (!force && !q && state.animeTrending && state.animeTrending.length) {
      renderCartoonsEnhanced();
      return;
    }
    try {
      if (q) {
        const found = await window.tveasy.fetchKitsuAnime({ mode: 'search', query: q, force });
        state.animeTrending = found;
        state.animeAiring = [];
      } else {
        const [tr, air] = await Promise.all([
          window.tveasy.fetchKitsuAnime({ mode: 'trending', force }),
          window.tveasy.fetchKitsuAnime({ mode: 'airing', force })
        ]);
        state.animeTrending = tr || [];
        state.animeAiring = air || [];
      }
    } catch (_) {
      state.animeTrending = [];
      state.animeAiring = [];
    }
    renderCartoonsEnhanced();
  }

  function renderCartoonsEnhanced() {
    const homeWrap = $('cartoonsHomeWrap');
    const grid = $('cartoonsGrid');
    const animGrid = $('cartoonAnimsGrid');
    const hero = $('cartoonsHero');
    const shelves = $('cartoonsShelves');
    if (!homeWrap || !grid || !animGrid) return;

    const q = $('cartoonSearchInput').value.trim();
    const isShowcase = !q && !state.cartoonsShowFullGrid && (state.cartoonSubTab === 'anime' || state.cartoonSubTab === 'animations');

    if (isShowcase) {
      homeWrap.classList.remove('hidden');
      grid.classList.add('hidden');
      animGrid.classList.add('hidden');
      shelves.innerHTML = '';

      const heroPool = state.cartoonSubTab === 'anime' ? state.animeTrending : state.cartoonAnims;
      buildHeroBanner(
        hero,
        heroPool.slice(0, 6),
        'heroIndexCartoons',
        (item) => handleMovieClick(item, false),
        null
      );

      if (state.cartoonSubTab === 'anime') {
        const s1 = buildPosterShelf(t('kitsu_trending'), state.animeTrending, {
          onSeeAll: () => { state.cartoonsShowFullGrid = true; renderCartoonsEnhanced(); },
          onClickItem: (it) => handleMovieClick(it, false)
        });
        const s2 = buildPosterShelf(t('kitsu_airing'), state.animeAiring, {
          onSeeAll: () => { state.cartoonsShowFullGrid = true; renderCartoonsEnhanced(); },
          onClickItem: (it) => handleMovieClick(it, false)
        });
        if (s1) shelves.appendChild(s1);
        if (s2) shelves.appendChild(s2);
      } else {
        const list = state.cartoonAnims || [];
        const s1 = buildPosterShelf(t('featured_animations'), list, {
          onSeeAll: () => { state.cartoonsShowFullGrid = true; renderCartoonsEnhanced(); },
          onClickItem: (it) => handleMovieClick(it, false)
        });
        const s2 = buildPosterShelf(t('persian_dubbed'), list.filter((x) => x.dubbed || x.bilingual), {
          onSeeAll: null,
          onClickItem: (it) => handleMovieClick(it, false)
        });
        if (s1) shelves.appendChild(s1);
        if (s2) shelves.appendChild(s2);
      }
      return;
    }

    homeWrap.classList.add('hidden');
    if (state.cartoonSubTab === 'anime') {
      grid.classList.add('hidden');
      animGrid.classList.remove('hidden');
      animGrid.innerHTML = '';
      const combined = [...(state.animeTrending || []), ...(state.animeAiring || [])];
      if (!combined.length) {
        animGrid.innerHTML = `<p class="muted" style="padding:14px">${escapeHtml(t('empty_channels'))}</p>`;
        return;
      }
      for (const item of combined) {
        const card = document.createElement('div');
        card.className = 'poster-card';
        const displayTitle = localizedMovieTitle(item);
        card.innerHTML = `
          <img class="poster-img" src="${escapeHtml(item.posterUrl || '')}" alt="${escapeHtml(displayTitle)}" onerror="this.style.opacity='0.2'" />
          <span class="poster-badge">ANIME</span>
          <div class="poster-overlay">
            <div class="poster-title">${escapeHtml(displayTitle)}</div>
            <div class="poster-meta">${escapeHtml([item.year, item.rating ? `★ ${item.rating}` : ''].filter(Boolean).join(' • '))}</div>
            <div class="poster-actions"><button type="button" class="btn primary btn-watch">${escapeHtml(t('watch'))}</button></div>
          </div>
        `;
        card.onclick = () => { recordContinueWatching(item); handleMovieClick(item, false); };
        animGrid.appendChild(card);
      }
      return;
    }

    origRenderCartoons();
  }

  async function loadSportsSchedule(force = false) {
    if (state.storeEdition || !window.tveasy.fetchSportsSchedule) return;
    if (!force && state.sportsSchedule && state.sportsSchedule.length) {
      renderSportsEnhanced();
      return;
    }
    $('sportsGrid').innerHTML = `<p class="muted" style="padding:14px">Loading…</p>`;
    try {
      state.sportsSchedule = await window.tveasy.fetchSportsSchedule({ force });
    } catch (_) {
      state.sportsSchedule = [];
    }
    renderSportsEnhanced();
  }

  async function loadIranLiveSports(force = false) {
    if (state.storeEdition || !window.tveasy.fetchIranLiveSports) return;
    if (!force && state.iranLiveSports) {
      renderSportsEnhanced();
      return;
    }
    $('sportsGrid').innerHTML = `<p class="muted" style="padding:14px">Loading…</p>`;
    try {
      state.iranLiveSports = await window.tveasy.fetchIranLiveSports({ force });
    } catch (_) {
      state.iranLiveSports = { items: [], portals: [], aparatGeoBlocked: true };
    }
    renderSportsEnhanced();
  }

  function renderSportsEnhanced() {
    const grid = $('sportsGrid');
    if (!grid) return;
    const q = $('sportsSearchInput').value.trim().toLowerCase();

    if (state.sportSubTab === 'schedule') {
      grid.innerHTML = '';
      const filtered = (state.sportsSchedule || []).filter((m) => {
        if (state.sportLiveOnly && m.status !== 'LIVE') return false;
        if (!matchesSport(`${m.league} ${m.sport} ${m.title}`, state.activeSportFilter)) return false;
        if (q && !`${m.title} ${m.league} ${m.leagueFa}`.toLowerCase().includes(q)) return false;
        return true;
      });
      if (!filtered.length) {
        grid.innerHTML = `<p class="muted" style="padding:14px">${escapeHtml(t('empty_channels'))}</p>`;
        return;
      }
      const isFa = state.settings.language !== 'en';
      for (const m of filtered) {
        const card = document.createElement('div');
        card.className = 'schedule-card panel';
        const badgeHtml = m.status === 'LIVE'
          ? `<span class="live-pill"><i></i>${escapeHtml(t('live_badge'))}</span>`
          : `<span class="mini-tag">${escapeHtml(m.status === 'FT' ? t('ft_badge') : formatKickoffLocal(m.dateIso) || t('upcoming_badge'))}</span>`;
        card.innerHTML = `
          <div class="schedule-head">
            <span>${escapeHtml(isFa ? (m.leagueFa || m.league) : m.league)}</span>
            ${badgeHtml}
          </div>
          <div class="schedule-teams">
            <span>${escapeHtml(m.title)}</span>
            ${m.score ? `<span class="schedule-score">${escapeHtml(m.score)}</span>` : ''}
          </div>
          <div class="broadcaster-row"></div>
        `;
        const bRow = card.querySelector('.broadcaster-row');
        for (const bc of m.broadcasters || []) {
          const pill = document.createElement('button');
          pill.type = 'button';
          pill.className = 'bc-pill';
          pill.textContent = `📺 ${bc.label}`;
          pill.onclick = () => playBroadcasterByQuery(bc.query);
          bRow.appendChild(pill);
        }
        grid.appendChild(card);
      }
      return;
    }

    if (state.sportSubTab === 'iranlive') {
      grid.innerHTML = '';
      const data = state.iranLiveSports || { items: [], portals: [], aparatGeoBlocked: false };
      const isFa = state.settings.language !== 'en';

      if (data.aparatGeoBlocked) {
        const banner = document.createElement('div');
        banner.className = 'iran-portal-banner';
        banner.innerHTML = `
          <div>${escapeHtml(t('aparat_geoblock_note'))}</div>
          <div class="broadcaster-row" style="margin-top:8px">
            <button type="button" class="bc-pill" data-fb="irib tv3">IRIB TV3</button>
            <button type="button" class="bc-pill" data-fb="varzesh">IRIB Varzesh</button>
            <button type="button" class="bc-pill" data-fb="persiana sport">Persiana Sport</button>
            <button type="button" class="bc-pill" data-fb="bein">beIN SPORTS</button>
          </div>
        `;
        banner.querySelectorAll('[data-fb]').forEach((b) => { b.onclick = () => playBroadcasterByQuery(b.dataset.fb); });
        grid.appendChild(banner);
      }

      for (const p of data.portals || []) {
        const card = document.createElement('div');
        card.className = 'event-card panel';
        card.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
            <strong>${escapeHtml(p.name)}</strong>
            <span class="mini-tag"><img src="../assets/ic_flag_ir.png" class="inline-ir-flag" alt="IR" /> ${escapeHtml(t('iran_hp_badge'))}</span>
          </div>
          <p class="muted" style="font-size:12px">${escapeHtml(isFa ? p.descFa : p.descEn)}</p>
          <button type="button" class="btn primary">${escapeHtml(t('open_with_commentator'))}</button>
        `;
        card.querySelector('button').onclick = () => openPortal({ title: p.name, servers: [{ label: p.name, url: p.url }] });
        grid.appendChild(card);
      }

      for (const item of data.items || []) {
        if (q && !`${item.title} ${item.profileName}`.toLowerCase().includes(q)) continue;
        const card = document.createElement('div');
        card.className = 'event-card panel';
        card.innerHTML = `
          <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
            <span class="live-pill"><i></i>${escapeHtml(t('live_badge'))}</span>
            <span class="muted">${escapeHtml(String(item.viewers || 0))}</span>
          </div>
          <strong style="font-size:12.5px">${escapeHtml(item.title)}</strong>
          <div class="muted">${escapeHtml(item.profileName)}</div>
        `;
        card.onclick = () => openPortal({ title: item.title, servers: [{ label: 'Aparat Live', url: item.url }] });
        grid.appendChild(card);
      }
      return;
    }

    origRenderSports();
  }

  function renderCustomHome() {
    const srcCol = $('customSourcesList');
    const chipsBox = $('customCategoryChips');
    const listBox = $('customChannelsGrid');
    if (!srcCol || !chipsBox || !listBox) return;

    const sources = [
      { code: 'CUSTOM', label: t('store_all_channels') || t('custom_label'), isPl: false },
      ...(state.customPlaylists || []).map((pl) => ({ code: `PL_${pl.id}`, label: `${pl.name} (${pl.channelCount})`, plId: pl.id, isPl: true }))
    ];
    srcCol.innerHTML = '';
    for (const src of sources) {
      const btn = document.createElement('button');
      btn.type = 'button';
      btn.className = `country-item${state.customSourceFilter === src.code ? ' active' : ''}`;
      btn.innerHTML = `<span class="flag-circle">${flagMarkup('CUSTOM')}</span><span style="flex:1;text-align:start;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${escapeHtml(src.label)}</span>`;
      btn.onclick = async () => {
        state.customSourceFilter = src.code;
        await loadCustomEnhanced();
      };
      srcCol.appendChild(btn);
    }

    const isFa = state.settings.language !== 'en';
    chipsBox.innerHTML = '';
    for (const c of CATEGORIES) {
      const b = document.createElement('button');
      b.type = 'button';
      b.className = `chip${state.customCategoryFilter === c.key ? ' active' : ''}`;
      b.textContent = isFa ? c.fa : c.en;
      b.onclick = async () => {
        state.customCategoryFilter = c.key;
        await loadCustomEnhanced();
      };
      chipsBox.appendChild(b);
    }

    listBox.innerHTML = '';
    if (!state.customChannels.length) {
      listBox.innerHTML = `<p class="muted" style="padding:18px;text-align:center">${escapeHtml(t('custom_empty'))}</p>`;
      return;
    }
    for (const ch of state.customChannels) {
      const row = document.createElement('button');
      row.type = 'button';
      row.className = 'channel-card';
      const initials = String(ch.name || 'TV').slice(0, 2).toUpperCase();
      row.innerHTML = `
        <div class="ch-logo">${ch.logoUrl ? `<img src="${escapeHtml(ch.logoUrl)}" alt="" onerror="this.remove()" />` : escapeHtml(initials)}</div>
        <div class="ch-info">
          <div class="ch-name">${ch.isFavorite ? '★ ' : ''}${escapeHtml(ch.name)}</div>
          <div class="ch-meta"><span class="mini-tag">${escapeHtml(categoryLabel(ch.category))}</span><span>${ch.servers.length} ${escapeHtml(t('server_suffix'))}</span></div>
        </div>
        ${ch.isCustom ? `<span class="icon-btn danger btn-del-custom" title="${escapeHtml(t('delete'))}">✕</span>` : ''}
      `;
      row.onclick = (e) => {
        if (e.target.closest('.btn-del-custom')) return;
        switchTab('tv');
        playChannel(ch, ch.lastWorkingServerIndex || 0);
      };
      row.querySelector('.btn-del-custom')?.addEventListener('click', async (e) => {
        e.stopPropagation();
        state.customChannels = await window.tveasy.deleteCustomChannel(ch.id);
        renderCustomHome();
        toast(t('delete'));
      });
      listBox.appendChild(row);
    }
  }

  async function loadCustomEnhanced() {
    const query = $('customSearchInput').value.trim();
    state.customChannels = await window.tveasy.listChannels({
      countryCode: state.customSourceFilter || 'CUSTOM',
      category: state.customCategoryFilter || 'ALL',
      query
    });
    renderCustomHome();
  }

  function openAddM3uOrGithubModal() {
    openModal(t('custom_add_m3u'), (body) => {
      body.innerHTML = `
        <p class="muted" style="font-size:11.5px">${escapeHtml(t('github_m3u_hint'))}</p>
        <input id="cmName" class="field" placeholder="${escapeHtml(t('playlist_name'))}" />
        <input id="cmUrl" class="field" dir="ltr" placeholder="https://github.com/owner/repo or https://.../list.m3u" />
        <button id="cmSave" type="button" class="btn primary">${escapeHtml(t('save'))}</button>
        <div id="cmGithubResults" class="mini-list"></div>
      `;
      body.querySelector('#cmSave').onclick = async () => {
        const name = body.querySelector('#cmName').value.trim();
        const url = body.querySelector('#cmUrl').value.trim();
        if (!url) return;
        const resBox = body.querySelector('#cmGithubResults');
        resBox.innerHTML = '';
        try {
          if (window.tveasy.resolveGithubPlaylist && /github\.com/i.test(url)) {
            const resolved = await window.tveasy.resolveGithubPlaylist(url);
            if (resolved.kind === 'repo') {
              if (!resolved.files || !resolved.files.length) {
                toast('No .m3u/.m3u8 files found in repo');
                return;
              }
              const allBtn = document.createElement('button');
              allBtn.type = 'button';
              allBtn.className = 'btn primary';
              allBtn.textContent = `${t('import_all')} (${resolved.files.length})`;
              allBtn.onclick = async () => {
                for (const f of resolved.files.slice(0, 12)) {
                  const r = await window.tveasy.addPlaylist(f.name, f.url);
                  state.customPlaylists = r.playlists;
                }
                closeModal();
                renderCustomPlaylists();
                renderCountries();
                loadCustomEnhanced();
                toast(`Imported ${resolved.files.length} playlists`);
              };
              resBox.appendChild(allBtn);
              for (const f of resolved.files.slice(0, 20)) {
                const row = document.createElement('div');
                row.className = 'mini-list-item';
                row.innerHTML = `<span>${escapeHtml(f.name)}</span><button type="button" class="btn">+</button>`;
                row.querySelector('button').onclick = async () => {
                  const r = await window.tveasy.addPlaylist(f.name, f.url);
                  state.customPlaylists = r.playlists;
                  renderCustomPlaylists();
                  renderCountries();
                  loadCustomEnhanced();
                  toast(`${f.name} (${r.count})`);
                };
                resBox.appendChild(row);
              }
              return;
            }
          }
          const res = await window.tveasy.addPlaylist(name || 'M3U', url);
          state.customPlaylists = res.playlists;
          closeModal();
          renderCustomPlaylists();
          renderCountries();
          loadCustomEnhanced();
          toast(`Added (${res.count})`);
        } catch (e) { toast(e.message); }
      };
    });
  }

  function initColumnResizers() {
    const grid = $('tv3Col');
    const r1 = $('resizerCol1');
    const r2 = $('resizerCol2');
    if (!grid || !r1 || !r2) return;

    const saved1 = Number(localStorage.getItem(COL1_KEY) || 0);
    const saved2 = Number(localStorage.getItem(COL2_KEY) || 0);
    if (saved1 >= 120 && saved1 <= 340) grid.style.setProperty('--tv-col1', `${saved1}px`);
    if (saved2 >= 180 && saved2 <= 520) grid.style.setProperty('--tv-col2', `${saved2}px`);

    const bind = (handle, cssVar, lsKey, min, max, defaultPx) => {
      handle.ondblclick = () => {
        grid.style.setProperty(cssVar, `${defaultPx}px`);
        localStorage.removeItem(lsKey);
      };
      handle.onmousedown = (e) => {
        e.preventDefault();
        handle.classList.add('dragging');
        const startX = e.clientX;
        const rtl = document.documentElement.dir === 'rtl';
        const cur = parseFloat(getComputedStyle(grid).getPropertyValue(cssVar)) || defaultPx;
        const onMove = (ev) => {
          const delta = rtl ? (startX - ev.clientX) : (ev.clientX - startX);
          const next = Math.max(min, Math.min(max, Math.round(cur + delta)));
          grid.style.setProperty(cssVar, `${next}px`);
        };
        const onUp = () => {
          handle.classList.remove('dragging');
          const finalVal = parseFloat(getComputedStyle(grid).getPropertyValue(cssVar)) || defaultPx;
          localStorage.setItem(lsKey, String(Math.round(finalVal)));
          window.removeEventListener('mousemove', onMove);
          window.removeEventListener('mouseup', onUp);
        };
        window.addEventListener('mousemove', onMove);
        window.addEventListener('mouseup', onUp);
      };
    };
    bind(r1, '--tv-col1', COL1_KEY, 120, 340, 178);
    bind(r2, '--tv-col2', COL2_KEY, 180, 520, 286);
  }

  function bindSearchClearsAndAutoRefresh() {
    let movieTimer = null;
    let cartoonTimer = null;
    document.querySelectorAll('.search-clear[data-clear]').forEach((btn) => {
      const input = $(btn.dataset.clear);
      if (!input) return;
      const syncVis = () => btn.classList.toggle('hidden', !input.value);
      input.addEventListener('input', syncVis);
      btn.addEventListener('click', () => {
        input.value = '';
        syncVis();
        input.dispatchEvent(new Event('input', { bubbles: true }));
        input.focus();
      });
      syncVis();
    });

    $('movieSearchInput')?.addEventListener('input', () => {
      clearTimeout(movieTimer);
      movieTimer = setTimeout(() => {
        const q = $('movieSearchInput').value.trim();
        if (!q) state.moviesShowFullGrid = false;
        loadMoviesPage(true);
      }, 320);
    });

    $('cartoonSearchInput')?.addEventListener('input', () => {
      clearTimeout(cartoonTimer);
      cartoonTimer = setTimeout(() => {
        const q = $('cartoonSearchInput').value.trim();
        if (!q) state.cartoonsShowFullGrid = false;
        if (state.cartoonSubTab === 'anime') loadKitsuAnimeHome();
        else if (state.cartoonSubTab === 'animations') loadCartoonAnims();
        else renderCartoonsEnhanced();
      }, 320);
    });
  }

  const origRenderMovies = window.renderMovies;
  const origRenderSports = window.renderSports;
  const origRenderCartoons = window.renderCartoons;

  window.renderMovies = function () {
    origRenderMovies();
    renderMoviesShowcase();
  };
  window.renderSports = renderSportsEnhanced;
  window.renderCartoons = renderCartoonsEnhanced;
  window.renderCustomTab = renderCustomHome;
  window.loadCustomChannels = loadCustomEnhanced;
  window.openAddCustomM3uModal = openAddM3uOrGithubModal;
  window.loadSportsSchedule = loadSportsSchedule;
  window.loadIranLiveSports = loadIranLiveSports;
  window.loadKitsuAnimeHome = loadKitsuAnimeHome;

  window.TVEASY_V09_INIT = function () {
    if (window.__TVEASY_V09_RAN) return;
    window.__TVEASY_V09_RAN = true;
    initColumnResizers();
    bindSearchClearsAndAutoRefresh();

    // Custom font scaling slider (60%–200%, 5% step)
    const slider = $('settingFontSlider');
    if (slider) {
      slider.oninput = (e) => {
        const pct = Math.max(60, Math.min(200, Number(e.target.value) || 100));
        if ($('fontScaleReadout')) $('fontScaleReadout').textContent = `${pct}%`;
        document.documentElement.style.setProperty('--font-scale', String(pct / 100));
      };
      slider.onchange = async (e) => {
        const pct = Math.max(60, Math.min(200, Number(e.target.value) || 100));
        state.settings = await window.tveasy.updateSettings({ fontScale: pct / 100 });
        applyLocaleAndTheme();
      };
    }

    // Re-bind Custom Add M3U button to GitHub-aware modal
    if ($('btnCustomAddM3u')) $('btnCustomAddM3u').onclick = openAddM3uOrGithubModal;
    if ($('sportsSearchInput')) {
      $('sportsSearchInput').oninput = () => (state.sportSubTab === 'channels' ? loadSportsChannels() : renderSportsEnhanced());
    }
    if ($('btnRefreshPpv')) {
      $('btnRefreshPpv').onclick = () => {
        if (state.sportSubTab === 'schedule') loadSportsSchedule(true);
        else if (state.sportSubTab === 'events') loadPpvEvents(true);
        else if (state.sportSubTab === 'iranlive') loadIranLiveSports(true);
        else loadSportsChannels();
      };
    }
    if ($('btnRefreshCartoons')) {
      $('btnRefreshCartoons').onclick = () => {
        if (state.cartoonSubTab === 'anime') loadKitsuAnimeHome(true);
        else if (state.cartoonSubTab === 'animations') loadCartoonAnims();
        else if (state.cartoonSubTab === 'channels') loadCartoonChannels(true);
        else loadPpvEvents(true).then(() => { renderCartoonFilterChips(); renderCartoonsEnhanced(); });
      };
    }
    if ($('btnSearchMovies')) {
      $('btnSearchMovies').onclick = () => {
        state.moviesShowFullGrid = Boolean($('movieSearchInput').value.trim());
        loadMoviesPage(true);
      };
    }
    if ($('btnOpenMoviesHome')) {
      $('btnOpenMoviesHome').onclick = () => { state.moviesShowFullGrid = false; loadMoviesPage(true); };
    }

    // Re-bind Sports sub-tabs (includes Schedule & Aparat/Anten)
    document.querySelectorAll('.seg-btn[data-sport-sub]').forEach((b) => {
      b.onclick = () => {
        state.sportSubTab = b.dataset.sportSub;
        document.querySelectorAll('.seg-btn[data-sport-sub]').forEach((x) => x.classList.toggle('active', x === b));
        if (state.sportSubTab === 'schedule') loadSportsSchedule();
        else if (state.sportSubTab === 'events') loadPpvEvents();
        else if (state.sportSubTab === 'iranlive') loadIranLiveSports();
        else loadSportsChannels();
      };
    });

    // Re-bind Cartoon sub-tabs (includes Anime)
    document.querySelectorAll('.seg-btn[data-cartoon-sub]').forEach((b) => {
      b.onclick = () => {
        state.cartoonSubTab = b.dataset.cartoonSub;
        state.cartoonsShowFullGrid = false;
        document.querySelectorAll('.seg-btn[data-cartoon-sub]').forEach((x) => x.classList.toggle('active', x === b));
        renderCartoonFilterChips();
        if (state.cartoonSubTab === 'anime') loadKitsuAnimeHome();
        else if (state.cartoonSubTab === 'animations') loadCartoonAnims();
        else if (state.cartoonSubTab === 'channels') loadCartoonChannels(state.cartoonChannels.length <= 4);
        else if (!state.ppvEvents.length) loadPpvEvents().then(() => renderCartoonsEnhanced());
        else renderCartoonsEnhanced();
      };
    });

    // Stronger anti-ad-trap injection for desktop webview portal (non-Store only)
    const wv = $('portalWebview');
    if (wv && !state.storeEdition) {
      wv.addEventListener('dom-ready', () => {
        wv.executeJavaScript(`
          (function(){
            try {
              window.open = function(){ return { closed:false, close:function(){}, focus:function(){}, blur:function(){} }; };
              if (!document.getElementById('__tveasy_adcss')) {
                var st = document.createElement('style');
                st.id = '__tveasy_adcss';
                st.textContent = '[id*="ad-"],[class*="ad-banner"],[class*="popunder"],.adsbygoogle,ins.adsbygoogle,iframe[src*="doubleclick"],iframe[src*="exoclick"],iframe[src*="adsterra"],iframe[src*="popads"]{display:none!important;pointer-events:none!important;}';
                (document.head || document.documentElement).appendChild(st);
              }
              setTimeout(function(){
                var els = document.querySelectorAll('div,a');
                for (var i = 0; i < els.length; i++) {
                  var n = els[i], cs = getComputedStyle(n), z = parseInt(cs.zIndex, 10) || 0;
                  if ((cs.position === 'fixed' || cs.position === 'absolute') && z >= 999 && !n.querySelector('video,iframe')) {
                    var r = n.getBoundingClientRect();
                    if (r.width >= window.innerWidth * 0.65 && r.height >= window.innerHeight * 0.65 && (parseFloat(cs.opacity) <= 0.08 || cs.backgroundColor === 'rgba(0, 0, 0, 0)')) {
                      n.remove();
                    }
                  }
                }
              }, 1200);
            } catch(_) {}
          })();
        `).catch(() => {});
      });
    }

    // Hero auto-advance (7s)
    if (state.heroTimer) clearInterval(state.heroTimer);
    state.heroTimer = setInterval(() => {
      if (state.heroPaused) return;
      if (state.activeTab === 'movies' && !state.moviesShowFullGrid && !$('movieSearchInput').value.trim()) {
        state.heroIndexMovies = (Number(state.heroIndexMovies) || 0) + 1;
        renderMoviesShowcase();
      } else if (state.activeTab === 'cartoons' && !state.cartoonsShowFullGrid && !$('cartoonSearchInput').value.trim()) {
        state.heroIndexCartoons = (Number(state.heroIndexCartoons) || 0) + 1;
        renderCartoonsEnhanced();
      }
    }, 7000);
  };

  if (window.__TVEASY_BIND_DONE) window.TVEASY_V09_INIT();
})();
