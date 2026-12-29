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

  function isReliableArt(url) {
    return /^https?:\/\/(image\.tmdb\.org|media\.kitsu\.(?:app|io))\//i.test(String(url || '').trim());
  }

  function buildHeroBanner(container, items, stateKey, onWatch, onDownload) {
    if (!container) return;
    const rawPool = (items || []).filter((x) => x && (x.backdropUrl || x.posterUrl));
    const orderedPool = [
      ...rawPool.filter((x) => isReliableArt(x.backdropUrl || x.posterUrl)),
      ...rawPool.filter((x) => !isReliableArt(x.backdropUrl || x.posterUrl))
    ];
    const pool = orderedPool.slice(0, 6);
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
    const fallbackPoster = item.posterUrl && item.posterUrl !== bg ? item.posterUrl : '';
    const metaParts = [];
    if (item.year) metaParts.push(`<span>${escapeHtml(item.year)}</span>`);
    if (item.duration) metaParts.push(`<span>${escapeHtml(item.duration)}</span>`);
    if (item.rating) metaParts.push(`<span class="hero-rating-badge">★ ${escapeHtml(item.rating)}</span>`);
    if (item.type) metaParts.push(`<span>${escapeHtml(item.type)}</span>`);

    container.innerHTML = `
      <div class="hero-fallback-bg"></div>
      <img class="hero-backdrop" src="${escapeHtml(bg)}" alt="" />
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
    const heroImg = container.querySelector('.hero-backdrop');
    if (heroImg) {
      let swapped = false;
      heroImg.addEventListener('error', () => {
        if (!swapped && fallbackPoster) {
          swapped = true;
          heroImg.src = fallbackPoster;
        } else {
          heroImg.remove();
        }
      });
    }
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

  function attachShelfArrows(wrap, row) {
    const prev = document.createElement('button');
    prev.type = 'button';
    prev.className = 'shelf-nav-btn prev';
    prev.setAttribute('aria-label', 'Previous');
    prev.textContent = '‹';
    const next = document.createElement('button');
    next.type = 'button';
    next.className = 'shelf-nav-btn next';
    next.setAttribute('aria-label', 'Next');
    next.textContent = '›';
    const scrollByDir = (sign) => {
      const rtl = document.documentElement.dir === 'rtl';
      const delta = rtl ? -sign * 540 : sign * 540;
      row.scrollBy({ left: delta, behavior: 'smooth' });
    };
    prev.onclick = (e) => { e.stopPropagation(); scrollByDir(-1); };
    next.onclick = (e) => { e.stopPropagation(); scrollByDir(1); };
    const syncArrows = () => {
      const noOverflow = row.scrollWidth <= row.clientWidth + 6;
      prev.classList.toggle('hidden', noOverflow);
      next.classList.toggle('hidden', noOverflow);
    };
    wrap.appendChild(prev);
    wrap.appendChild(next);
    requestAnimationFrame(syncArrows);
    window.addEventListener('resize', syncArrows, { passive: true });
  }

  function buildCustomShelf(title, nodes, { onSeeAll = null, showAllEnd = false } = {}) {
    if (!nodes || !nodes.length) return null;
    const sec = document.createElement('section');
    sec.className = 'shelf-section';
    const head = document.createElement('div');
    head.className = 'shelf-header';
    head.innerHTML = `<div class="shelf-title">${escapeHtml(title)}</div>`;
    let headBtn = null;
    if (onSeeAll) {
      headBtn = document.createElement('button');
      headBtn.type = 'button';
      headBtn.className = 'shelf-see-all';
      headBtn.textContent = `${t('see_all')} ›`;
      headBtn.onclick = onSeeAll;
      head.appendChild(headBtn);
    }
    sec.appendChild(head);

    const wrap = document.createElement('div');
    wrap.className = 'shelf-row-wrap';
    const row = document.createElement('div');
    row.className = 'shelf-row';
    for (const node of nodes) row.appendChild(node);

    let endCard = null;
    if (onSeeAll && showAllEnd) {
      endCard = document.createElement('button');
      endCard.type = 'button';
      endCard.className = 'shelf-show-all-card';
      endCard.innerHTML = `<span class="show-all-orb">›</span><strong>${escapeHtml(t('see_all'))}</strong>`;
      endCard.onclick = onSeeAll;
      row.appendChild(endCard);
    }

    if (headBtn && endCard) {
      const updateMorph = () => {
        const max = row.scrollWidth - row.clientWidth;
        if (max <= 24) return;
        const progress = Math.min(1, Math.abs(row.scrollLeft) / max);
        const k = Math.max(0, Math.min(1, (progress - 0.6) / 0.4));
        const rtl = document.documentElement.dir === 'rtl';
        headBtn.style.opacity = String(1 - k);
        headBtn.style.transform = `translateX(${(rtl ? -1 : 1) * k * 14}px)`;
        headBtn.style.pointerEvents = k > 0.85 ? 'none' : 'auto';
        endCard.style.opacity = String(0.42 + 0.58 * k);
        endCard.style.transform = `scale(${0.92 + 0.08 * k})`;
        endCard.classList.toggle('reached', k > 0.8);
      };
      row.addEventListener('scroll', updateMorph, { passive: true });
      requestAnimationFrame(updateMorph);
    }

    wrap.appendChild(row);
    attachShelfArrows(wrap, row);
    sec.appendChild(wrap);
    return sec;
  }

  function buildPosterShelf(title, items, { isContinue = false, onSeeAll = null, onClickItem = null } = {}) {
    if (!items || !items.length) return null;
    const ordered = isContinue ? items : sortMediaList(items, state.activeTab === 'cartoons' ? state.cartoonAnimSort : state.moviesSort);
    const nodes = ordered.slice(0, 12).map((item) => {
      const card = document.createElement('button');
      card.type = 'button';
      card.className = 'shelf-card';
      const displayTitle = localizedMovieTitle(item);
      const sub = [item.year, item.type || ''].filter(Boolean).join(' • ');
      card.innerHTML = `
        <div class="shelf-poster">
          <div class="shelf-poster-fallback">${escapeHtml(displayTitle)}</div>
          ${item.posterUrl ? `<img src="${escapeHtml(item.posterUrl)}" alt="" loading="lazy" onerror="this.remove()" />` : ''}
          ${item.rating ? `<span class="shelf-rating-pill">★ ${escapeHtml(item.rating)}</span>` : ''}
          ${isContinue
            ? `<div class="cw-play-badge">▶</div><div class="cw-progress"><i style="width:${Number(item._progress) || 35}%"></i></div>`
            : `<div class="shelf-hover-play">▶</div>`}
        </div>
        <div class="shelf-card-title">${escapeHtml(displayTitle)}</div>
        ${sub ? `<div class="shelf-card-sub">${escapeHtml(sub)}</div>` : ''}
      `;
      card.onclick = () => {
        recordContinueWatching(item);
        if (onClickItem) onClickItem(item);
      };
      return card;
    });
    return buildCustomShelf(title, nodes, { onSeeAll, showAllEnd: Boolean(onSeeAll) });
  }

  function crestHtml(logoUrl, teamName, cls = 'sports-crest-sm') {
    const initials = String(teamName || '?').replace(/[^A-Za-z0-9\u0600-\u06FF]/g, '').slice(0, 3).toUpperCase() || '?';
    return `<span class="${cls}">${logoUrl ? `<img src="${escapeHtml(logoUrl)}" alt="" onerror="const p=this.parentNode;this.remove();if(p)p.textContent='${escapeHtml(initials)}';" />` : escapeHtml(initials)}</span>`;
  }

  async function loadMoviesShowcase(force = false) {
    if (state.storeEdition || !window.tveasy.fetchMoviesShowcase) return;
    if (!force && state.moviesShowcase) {
      renderMoviesShowcase();
      return;
    }
    try {
      const data = await window.tveasy.fetchMoviesShowcase({ force });
      if (data && typeof data === 'object') {
        state.moviesShowcase = data;
        renderMoviesShowcase();
      }
    } catch (_) {}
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

    const sc = state.moviesShowcase || {};
    const all = state.movies || [];
    const trending = (sc.trending && sc.trending.length) ? sc.trending : all;
    const moviesOnly = (sc.movies && sc.movies.length) ? sc.movies : all.filter((x) => x.mediaType === 'movie');
    const seriesOnly = (sc.series && sc.series.length) ? sc.series : all.filter((x) => x.mediaType === 'tv');
    const irOnly = (sc.iranian && sc.iranian.length) ? sc.iranian : all.filter((x) => x.isIranian);
    const dubOnly = (sc.dubbed && sc.dubbed.length) ? sc.dubbed : all.filter((x) => x.dubbed || x.bilingual);
    const scifiDrama = [];
    const sdSeen = new Set();
    for (const item of [...(sc.scifi || []), ...(sc.drama || [])]) {
      const k = String(item.tmdbId || item.mlUid || item.titleEn || item.title || '').toLowerCase();
      if (!k || sdSeen.has(k)) continue;
      sdSeen.add(k);
      scifiDrama.push(item);
    }
    const cw = loadContinueWatching().filter((x) => !x.isAnime);

    buildHeroBanner(
      hero,
      ((sc.hero && sc.hero.length) ? sc.hero : trending).slice(0, 6),
      'heroIndexMovies',
      (item) => handleMovieClick(item, false),
      (item) => handleMovieClick(item, true)
    );
    shelves.innerHTML = '';

    const openGenre = (gid) => {
      state.moviesGenreId = gid;
      state.moviesShowFullGrid = true;
      renderMovieGenreChips();
      loadMoviesPage(true);
    };

    const dramaCrime = [];
    const dcSeen = new Set();
    for (const item of [...(sc.drama || []), ...(sc.thriller || [])]) {
      const k = String(item.tmdbId || item.mlUid || item.titleEn || item.title || '').toLowerCase();
      if (!k || dcSeen.has(k)) continue;
      dcSeen.add(k);
      dramaCrime.push(item);
    }

    const defs = [
      { title: t('continue_watching'), list: cw, isContinue: true, onSeeAll: null },
      { title: t('trending_now'), list: trending, onSeeAll: () => { state.moviesShowFullGrid = true; renderMoviesShowcase(); renderMovies(); } },
      { title: t('featured_movies'), list: moviesOnly, onSeeAll: () => { state.moviesShowFullGrid = true; state.moviesMediaFilter = 'movie'; renderMoviesShowcase(); renderMovies(); } },
      { title: t('featured_series'), list: seriesOnly, onSeeAll: () => { state.moviesShowFullGrid = true; state.moviesMediaFilter = 'tv'; renderMoviesShowcase(); renderMovies(); } },
      { title: t('iranian_cinema'), list: irOnly, onSeeAll: () => { state.moviesShowFullGrid = true; state.moviesOriginFilter = 'iranian'; renderMoviesShowcase(); renderMovies(); } },
      { title: t('persian_dubbed'), list: dubOnly, onSeeAll: () => { state.moviesShowFullGrid = true; state.moviesMediaFilter = 'dubbed'; renderMoviesShowcase(); renderMovies(); } },
      { title: t('action_thriller'), list: sc.action || [], onSeeAll: () => openGenre(28) },
      { title: t('comedy_family'), list: sc.comedy || [], onSeeAll: () => openGenre(35) },
      { title: t('scifi_cat'), list: sc.scifi || [], onSeeAll: () => openGenre(878) },
      { title: t('drama_crime'), list: dramaCrime, onSeeAll: () => openGenre(18) },
      { title: t('top_rated'), list: sc.topRated || [], onSeeAll: () => { state.moviesSort = 'rating'; state.moviesShowFullGrid = true; if ($('movieSortSelect')) $('movieSortSelect').value = 'rating'; renderMoviesShowcase(); renderMovies(); } }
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
    if (!force && !q && state.animeTrending && state.animeTrending.length && state.animePopular && state.animePopular.length) {
      renderCartoonsEnhanced();
      return;
    }
    try {
      if (q) {
        const found = await window.tveasy.fetchKitsuAnime({ mode: 'search', query: q, force });
        state.animeTrending = found;
        state.animeAiring = [];
        state.animePopular = [];
      } else {
        const [tr, air, pop] = await Promise.all([
          window.tveasy.fetchKitsuAnime({ mode: 'trending', force }),
          window.tveasy.fetchKitsuAnime({ mode: 'airing', force }),
          window.tveasy.fetchKitsuAnime({ mode: 'popular', force })
        ]);
        state.animeTrending = tr || [];
        state.animeAiring = air || [];
        state.animePopular = pop || [];
      }
    } catch (_) {
      state.animeTrending = [];
      state.animeAiring = [];
      state.animePopular = [];
    }
    renderCartoonsEnhanced();
  }

  async function loadCartoonsShowcase(force = false) {
    if (state.storeEdition || !window.tveasy.fetchCartoonsShowcase) return;
    if (!force && state.cartoonsShowcase) {
      renderCartoonsEnhanced();
      return;
    }
    try {
      const data = await window.tveasy.fetchCartoonsShowcase({ force });
      if (data && typeof data === 'object') {
        state.cartoonsShowcase = data;
        if (data.trending && data.trending.length) state.animeTrending = data.trending;
        if (data.airing && data.airing.length) state.animeAiring = data.airing;
        if (data.popular && data.popular.length) state.animePopular = data.popular;
        if (data.animations && data.animations.length && !state.cartoonAnims.length) state.cartoonAnims = data.animations;
        renderCartoonsEnhanced();
      }
    } catch (_) {}
  }

  function renderCartoonsEnhanced() {
    const homeWrap = $('cartoonsHomeWrap');
    const grid = $('cartoonsGrid');
    const animGrid = $('cartoonAnimsGrid');
    const hero = $('cartoonsHero');
    const shelves = $('cartoonsShelves');
    if (!homeWrap || !grid || !animGrid) return;

    const q = $('cartoonSearchInput').value.trim();
    const catFiltered = (state.cartoonCategory && state.cartoonCategory !== 'ALL') || state.cartoonAnimFilter === 'dubbed' || state.cartoonAnimOrigin !== 'all';
    const isShowcase = !q && !catFiltered && !state.cartoonsShowFullGrid && (state.cartoonSubTab === 'anime' || state.cartoonSubTab === 'animations');

    if (isShowcase) {
      homeWrap.classList.remove('hidden');
      grid.classList.add('hidden');
      animGrid.classList.add('hidden');
      shelves.innerHTML = '';

      const cs = state.cartoonsShowcase || {};
      const tr = (cs.trending && cs.trending.length) ? cs.trending : state.animeTrending;
      const air = (cs.airing && cs.airing.length) ? cs.airing : state.animeAiring;
      const pop = (cs.popular && cs.popular.length) ? cs.popular : state.animePopular;
      const anims = (cs.animations && cs.animations.length) ? cs.animations : (state.cartoonAnims || []);
      const heroPool = state.cartoonSubTab === 'anime' ? tr : anims;
      buildHeroBanner(
        hero,
        (heroPool || []).slice(0, 6),
        'heroIndexCartoons',
        (item) => handleMovieClick(item, false),
        null
      );

      const channelNodes = (state.cartoonChannels || []).slice(0, 12).map((ch) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'sports-channel-card';
        btn.innerHTML = `
          <span class="flag-circle">${flagMarkup(ch.countryCode)}</span>
          <div style="flex:1;min-width:0">
            <strong style="display:block;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;font-size:12.5px">${escapeHtml(ch.name)}</strong>
            <span class="muted">${ch.servers.length} ${escapeHtml(t('server_suffix'))}</span>
          </div>
        `;
        btn.onclick = () => { switchTab('tv'); playChannel(ch, ch.lastWorkingServerIndex || 0); };
        return btn;
      });

      const addShelf = (el) => { if (el) shelves.appendChild(el); };
      const seeAllAnime = () => { state.cartoonsShowFullGrid = true; renderCartoonsEnhanced(); };
      const pickCat = (c) => { state.cartoonCategory = c; renderCartoonFilterChips(); renderCartoonsEnhanced(); };

      addShelf(buildPosterShelf(t('kitsu_trending'), tr, { onSeeAll: seeAllAnime, onClickItem: (it) => handleMovieClick(it, false) }));
      addShelf(buildPosterShelf(t('kitsu_airing'), air, { onSeeAll: seeAllAnime, onClickItem: (it) => handleMovieClick(it, false) }));
      addShelf(buildPosterShelf(t('kitsu_popular'), pop, { onSeeAll: seeAllAnime, onClickItem: (it) => handleMovieClick(it, false) }));
      addShelf(buildPosterShelf(t('kitsu_top_rated'), cs.topRated || [], { onSeeAll: seeAllAnime, onClickItem: (it) => handleMovieClick(it, false) }));
      addShelf(buildPosterShelf(t('anime_action'), cs.action || [], { onSeeAll: () => pickCat('action'), onClickItem: (it) => handleMovieClick(it, false) }));
      addShelf(buildPosterShelf(t('anime_adventure'), cs.adventure || [], { onSeeAll: () => pickCat('adventure'), onClickItem: (it) => handleMovieClick(it, false) }));
      addShelf(buildPosterShelf(t('anime_comedy'), cs.comedy || [], { onSeeAll: () => pickCat('comedy'), onClickItem: (it) => handleMovieClick(it, false) }));
      addShelf(buildPosterShelf(t('anime_fantasy'), cs.fantasy || [], { onSeeAll: () => pickCat('fantasy'), onClickItem: (it) => handleMovieClick(it, false) }));
      addShelf(buildPosterShelf(t('featured_animations'), anims, { onSeeAll: () => { state.cartoonSubTab = 'animations'; state.cartoonsShowFullGrid = true; document.querySelectorAll('.seg-btn[data-cartoon-sub]').forEach((x) => x.classList.toggle('active', x.dataset.cartoonSub === 'animations')); renderCartoonsEnhanced(); }, onClickItem: (it) => handleMovieClick(it, false) }));
      addShelf(buildPosterShelf(t('persian_dubbed'), (cs.dubbedAnims && cs.dubbedAnims.length) ? cs.dubbedAnims : anims.filter((x) => x.dubbed || x.bilingual), { onSeeAll: () => { state.cartoonAnimFilter = 'dubbed'; renderCartoonFilterChips(); renderCartoonsEnhanced(); }, onClickItem: (it) => handleMovieClick(it, false) }));
      addShelf(buildCustomShelf(t('cartoons_tv_channels'), channelNodes, { onSeeAll: () => { document.querySelector('.seg-btn[data-cartoon-sub="channels"]')?.click(); }, showAllEnd: true }));
      return;
    }

    homeWrap.classList.add('hidden');
    if (state.cartoonSubTab === 'anime') {
      grid.classList.add('hidden');
      animGrid.classList.remove('hidden');
      animGrid.innerHTML = '';
      const cs = state.cartoonsShowcase || {};
      let pool = [];
      if (state.cartoonAnimFilter === 'dubbed') pool = cs.dubbedAnims || (state.cartoonAnims || []).filter((x) => x.dubbed || x.bilingual);
      else if (state.cartoonCategory === 'action') pool = cs.action || [];
      else if (state.cartoonCategory === 'adventure') pool = cs.adventure || [];
      else if (state.cartoonCategory === 'comedy') pool = cs.comedy || [];
      else if (state.cartoonCategory === 'fantasy') pool = cs.fantasy || [];
      else pool = [...(state.animeTrending || []), ...(state.animeAiring || []), ...(state.animePopular || []), ...(cs.topRated || [])];

      if (state.cartoonAnimOrigin === 'iranian') pool = (cs.iranianAnims || pool).filter((x) => x.isIranian);
      else if (state.cartoonAnimOrigin === 'foreign') pool = pool.filter((x) => !x.isIranian);

      const seen = new Set();
      const deduped = sortMediaList(pool.filter((item) => {
        const k = String(item.kitsuId || item.tmdbId || item.title);
        if (seen.has(k)) return false;
        seen.add(k);
        return true;
      }), state.cartoonAnimSort);
      if (!deduped.length) {
        animGrid.innerHTML = `<p class="muted" style="padding:14px">${escapeHtml(t('empty_channels'))}</p>`;
        return;
      }
      for (const item of deduped) {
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

  function buildSportsHeroBanner(container, matches) {
    if (!container) return;
    const pool = (matches || []).slice(0, 6);
    if (!pool.length) {
      container.classList.add('hidden');
      container.innerHTML = '';
      return;
    }
    container.classList.remove('hidden');
    const idx = ((Number(state.heroIndexSports) || 0) % pool.length + pool.length) % pool.length;
    state.heroIndexSports = idx;
    const m = pool[idx];
    const isFa = state.settings.language !== 'en';
    const home = m.homeTeam || (String(m.title || '').split(' vs ')[0] || m.title || '');
    const away = m.awayTeam || (String(m.title || '').split(' vs ')[1] || '');
    const statusBadge = m.status === 'LIVE'
      ? `<span class="live-pill"><i></i>${escapeHtml(t('live_badge'))}</span>`
      : `<span class="sports-kickoff-pill">${escapeHtml(m.status === 'FT' ? t('ft_badge') : formatKickoffLocal(m.dateIso) || t('upcoming_badge'))}</span>`;
    const primaryBc = (m.broadcasters || [])[0] || { label: 'IRIB Varzesh', query: 'varzesh' };

    container.innerHTML = `
      <div class="sports-hero-inner">
        <div class="sports-hero-top">
          <span class="sports-league-pill">${escapeHtml(isFa ? (m.leagueFa || m.league) : m.league)}</span>
          ${statusBadge}
        </div>
        <div class="sports-hero-matchup">
          <div class="sports-hero-team">
            ${crestHtml(m.homeLogo, home, 'sports-crest-lg')}
            <span class="sports-hero-team-name">${escapeHtml(home)}</span>
          </div>
          <span class="sports-hero-vs">${escapeHtml(m.score || 'VS')}</span>
          ${away ? `
          <div class="sports-hero-team">
            ${crestHtml(m.awayLogo, away, 'sports-crest-lg')}
            <span class="sports-hero-team-name">${escapeHtml(away)}</span>
          </div>` : ''}
        </div>
        <div class="sports-hero-actions">
          <button type="button" class="hero-watch-btn" data-sh-watch="1">▶ ${escapeHtml(t('watch_match'))}</button>
          <span class="bc-pill-holder" style="display:inline-flex;gap:6px;flex-wrap:wrap"></span>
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
    container.querySelector('[data-sh-watch]')?.addEventListener('click', () => playBroadcasterByQuery(primaryBc.query));
    const bcHolder = container.querySelector('.bc-pill-holder');
    for (const bc of (m.broadcasters || []).slice(0, 4)) {
      const pill = document.createElement('button');
      pill.type = 'button';
      pill.className = 'bc-pill';
      pill.textContent = `📺 ${bc.label}`;
      pill.onclick = () => playBroadcasterByQuery(bc.query);
      bcHolder.appendChild(pill);
    }
    container.querySelector('[data-hero-prev]')?.addEventListener('click', () => {
      state.heroIndexSports = (idx - 1 + pool.length) % pool.length;
      buildSportsHeroBanner(container, matches);
    });
    container.querySelector('[data-hero-next]')?.addEventListener('click', () => {
      state.heroIndexSports = (idx + 1) % pool.length;
      buildSportsHeroBanner(container, matches);
    });
    container.querySelector('[data-hero-pause]')?.addEventListener('click', () => {
      state.heroPaused = !state.heroPaused;
      buildSportsHeroBanner(container, matches);
    });
    container.querySelectorAll('[data-hero-dot]').forEach((d) => {
      d.addEventListener('click', () => {
        state.heroIndexSports = Number(d.dataset.heroDot) || 0;
        buildSportsHeroBanner(container, matches);
      });
    });
  }

  function buildMatchCard(m, gridMode = false) {
    const isFa = state.settings.language !== 'en';
    const card = document.createElement('div');
    card.className = `sports-match-card${gridMode ? ' grid-mode' : ''}`;
    const home = m.homeTeam || (String(m.title || '').split(' vs ')[0] || m.title || '');
    const away = m.awayTeam || (String(m.title || '').split(' vs ')[1] || '');
    const badgeHtml = m.status === 'LIVE'
      ? `<span class="live-pill"><i></i>${escapeHtml(t('live_badge'))}</span>`
      : `<span class="mini-tag">${escapeHtml(m.status === 'FT' ? t('ft_badge') : formatKickoffLocal(m.dateIso) || t('upcoming_badge'))}</span>`;
    card.innerHTML = `
      <div class="schedule-head">
        <span>${escapeHtml(isFa ? (m.leagueFa || m.league) : m.league)}</span>
        ${badgeHtml}
      </div>
      <div class="match-team-row">
        <div class="match-team-side">
          ${crestHtml(m.homeLogo, home)}
          <span class="match-team-name">${escapeHtml(home)}</span>
        </div>
        <span class="schedule-score">${escapeHtml(m.score || 'VS')}</span>
        ${away ? `
        <div class="match-team-side" style="justify-content:flex-end">
          <span class="match-team-name" style="text-align:end">${escapeHtml(away)}</span>
          ${crestHtml(m.awayLogo, away)}
        </div>` : ''}
      </div>
      <div class="broadcaster-row"></div>
    `;
    const bRow = card.querySelector('.broadcaster-row');
    for (const bc of (m.broadcasters || []).slice(0, 5)) {
      const pill = document.createElement('button');
      pill.type = 'button';
      pill.className = 'bc-pill';
      pill.textContent = `📺 ${bc.label}`;
      pill.onclick = () => playBroadcasterByQuery(bc.query);
      bRow.appendChild(pill);
    }
    return card;
  }

  function buildAparatCard(item, gridMode = false, isPortal = false) {
    const isFa = state.settings.language !== 'en';
    const card = document.createElement('div');
    card.className = `sports-aparat-card${gridMode ? ' grid-mode' : ''}`;
    if (isPortal) {
      card.innerHTML = `
        <div class="aparat-thumb-wrap">
          <div class="aparat-thumb-label">
            <img src="../assets/ic_flag_ir.png" class="inline-ir-flag" style="width:24px;height:24px" alt="IR" />
            <span>${escapeHtml(item.name)}</span>
          </div>
          <span class="live-pill event-live-overlay"><i></i>${escapeHtml(t('iran_hp_badge'))}</span>
        </div>
        <p class="muted" style="font-size:11.5px;line-height:1.45;flex:1">${escapeHtml(isFa ? item.descFa : item.descEn)}</p>
        <button type="button" class="btn primary">${escapeHtml(t('open_with_commentator'))}</button>
      `;
      card.querySelector('button').onclick = (e) => {
        e.stopPropagation();
        openPortal({ title: item.name, servers: [{ label: item.name, url: item.url }] });
      };
      card.onclick = () => openPortal({ title: item.name, servers: [{ label: item.name, url: item.url }] });
      return card;
    }
    card.innerHTML = `
      <div class="aparat-thumb-wrap">
        <div class="aparat-thumb-label"><span>${escapeHtml(item.profileName || 'Aparat Sport')}</span></div>
        <span class="live-pill event-live-overlay"><i></i>${escapeHtml(t('live_badge'))}</span>
        ${item.thumbUrl ? `<img src="${escapeHtml(item.thumbUrl)}" alt="" onerror="this.remove()" />` : ''}
      </div>
      <strong style="font-size:12.5px;line-height:1.35;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden">${escapeHtml(item.title)}</strong>
      <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
        <span class="muted">${escapeHtml(item.profileName)}</span>
        <span class="mini-tag">${escapeHtml(String(item.viewers || 0))}</span>
      </div>
    `;
    card.onclick = () => openPortal({ title: item.title, servers: [{ label: 'Aparat Live', url: item.url }] });
    return card;
  }

  function buildSportsEmptyState(grid) {
    const empty = document.createElement('div');
    empty.className = 'sports-empty-card';
    empty.innerHTML = `
      <svg viewBox="0 0 24 24"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 2c1.38 0 2.67.35 3.8.97L14.5 7.2h-5L8.2 4.97C9.33 4.35 10.62 4 12 4zm0 16c-1.56 0-3.02-.45-4.25-1.22l1.86-1.62h4.78l1.86 1.62C15.02 19.55 13.56 20 12 20zm3.1-4.5H8.9l-1.9-3.84L10.1 8.5h3.8l3.1 3.16-1.9 3.84z" fill="currentColor"/></svg>
      <h4>${escapeHtml(t('sports_no_live_title'))}</h4>
      <p>${escapeHtml(t('sports_no_live_desc'))}</p>
      <div class="sports-empty-actions">
        <button type="button" class="btn primary" data-se-all="1">${escapeHtml(t('sports_show_all_matches'))}</button>
        <button type="button" class="btn" data-se-tv="1">${escapeHtml(t('sports_watch_tv'))}</button>
      </div>
    `;
    empty.querySelector('[data-se-all]').onclick = () => {
      state.sportLiveOnly = false;
      state.sportSubTab = 'schedule';
      document.querySelectorAll('.seg-btn[data-sport-sub]').forEach((x) => x.classList.toggle('active', x.dataset.sportSub === 'schedule'));
      renderSportFilterChips();
      renderSportsEnhanced();
    };
    empty.querySelector('[data-se-tv]').onclick = () => {
      state.sportLiveOnly = false;
      state.sportSubTab = 'channels';
      document.querySelectorAll('.seg-btn[data-sport-sub]').forEach((x) => x.classList.toggle('active', x.dataset.sportSub === 'channels'));
      renderSportFilterChips();
      loadSportsChannels();
    };
    grid.appendChild(empty);
  }

  async function loadSportsSchedule(force = false) {
    if (state.storeEdition || !window.tveasy.fetchSportsSchedule) return;
    if (!force && state.sportsSchedule && state.sportsSchedule.length) {
      renderSportsEnhanced();
      return;
    }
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
    try {
      state.iranLiveSports = await window.tveasy.fetchIranLiveSports({ force });
    } catch (_) {
      state.iranLiveSports = { items: [], portals: [], aparatGeoBlocked: true };
    }
    renderSportsEnhanced();
  }

  function renderSportsEnhanced() {
    const homeWrap = $('sportsHomeWrap');
    const hero = $('sportsHero');
    const shelves = $('sportsShelves');
    const grid = $('sportsGrid');
    if (!grid) return;
    const q = $('sportsSearchInput').value.trim().toLowerCase();

    const isShowcase = Boolean(
      homeWrap && hero && shelves &&
      state.sportSubTab === 'schedule' &&
      !q &&
      state.activeSportFilter === 'ALL' &&
      !state.sportLiveOnly
    );

    if (isShowcase) {
      homeWrap.classList.remove('hidden');
      grid.classList.add('hidden');
      shelves.innerHTML = '';

      const matches = state.sportsSchedule || [];
      buildSportsHeroBanner(hero, matches);

      const addShelf = (el) => { if (el) shelves.appendChild(el); };

      const footballMatches = matches.filter((m) => m.sport === 'FOOTBALL');
      addShelf(buildCustomShelf(
        t('sports_featured_football'),
        footballMatches.slice(0, 14).map((m) => buildMatchCard(m)),
        { onSeeAll: () => { state.activeSportFilter = 'FOOTBALL'; renderSportFilterChips(); renderSportsEnhanced(); } }
      ));

      const ppvSports = (state.ppvEvents || []).filter((e) => !e.bucket || e.bucket === 'SPORTS');
      const ppvNodes = ppvSports.slice(0, 14).map((ev) => {
        const card = document.createElement('div');
        card.className = 'sports-ppv-card';
        const liveBadge = ev.isLive ? `<span class="live-pill event-live-overlay"><i></i>${escapeHtml(t('live_badge'))}</span>` : '';
        const poster = ev.posterUrl
          ? `<div class="event-poster-wrap">${posterFallbackHtml(ev.name, 'sports')}${liveBadge}<img class="event-poster" src="${escapeHtml(ev.posterUrl)}" alt="" onload="this.style.opacity='1'" onerror="this.remove()" /></div>`
          : `<div class="event-poster-wrap">${posterFallbackHtml(ev.name, 'sports')}${liveBadge}</div>`;
        card.innerHTML = `
          ${poster}
          <div style="display:flex;justify-content:space-between;align-items:center;gap:6px">
            <span class="mini-tag">${escapeHtml(ev.category)}</span>
            ${ev.viewers && ev.viewers !== '0' ? `<span class="muted">${escapeHtml(ev.viewers)}</span>` : ''}
          </div>
          <strong style="font-size:12px;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${escapeHtml(ev.name)}</strong>
        `;
        card.onclick = () => {
          const base = ev.iframeUrl;
          openPortal({
            title: ev.name,
            servers: [
              { label: ev.sourceTag || 'Server 1 (JW)', url: base },
              { label: 'Server 1 (Clappr)', url: `${base.split('#')[0]}#player=clappr` },
              ...(ev.substreams || []).map((s) => ({ label: s.label, url: s.iframeUrl }))
            ]
          });
        };
        return card;
      });
      addShelf(buildCustomShelf(
        t('sports_live_ppv'),
        ppvNodes,
        { onSeeAll: () => { document.querySelector('.seg-btn[data-sport-sub="events"]')?.click(); } }
      ));

      const iranData = state.iranLiveSports || { items: [], portals: [] };
      const aparatNodes = [
        ...(iranData.portals || []).map((p) => buildAparatCard(p, false, true)),
        ...(iranData.items || []).slice(0, 10).map((it) => buildAparatCard(it, false, false))
      ];
      addShelf(buildCustomShelf(
        t('sports_aparat_anten'),
        aparatNodes,
        { onSeeAll: () => { document.querySelector('.seg-btn[data-sport-sub="iranlive"]')?.click(); } }
      ));

      const chNodes = (state.sportsChannels || []).slice(0, 16).map((ch) => {
        const card = document.createElement('button');
        card.type = 'button';
        card.className = 'sports-channel-card';
        card.innerHTML = `
          <span class="flag-circle">${flagMarkup(ch.countryCode)}</span>
          <div style="flex:1;min-width:0">
            <strong style="display:block;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;font-size:12.5px">${escapeHtml(ch.name)}</strong>
            <span class="muted">${ch.servers.length} ${escapeHtml(t('server_suffix'))}</span>
          </div>
          <span class="live-pill"><i></i></span>
        `;
        card.onclick = () => { switchTab('tv'); playChannel(ch, ch.lastWorkingServerIndex || 0); };
        return card;
      });
      addShelf(buildCustomShelf(
        t('sports_tv_channels'),
        chNodes,
        { onSeeAll: () => { document.querySelector('.seg-btn[data-sport-sub="channels"]')?.click(); } }
      ));

      const otherMatches = matches.filter((m) => m.sport !== 'FOOTBALL');
      addShelf(buildCustomShelf(
        t('sports_nba_ufc'),
        otherMatches.slice(0, 14).map((m) => buildMatchCard(m)),
        { onSeeAll: () => { state.activeSportFilter = 'BASKETBALL'; renderSportFilterChips(); renderSportsEnhanced(); } }
      ));
      return;
    }

    if (homeWrap) homeWrap.classList.add('hidden');
    grid.classList.remove('hidden');

    if (state.sportSubTab === 'schedule') {
      grid.innerHTML = '';
      const filtered = (state.sportsSchedule || []).filter((m) => {
        if (state.sportLiveOnly && m.status !== 'LIVE') return false;
        if (!matchesSport(`${m.league} ${m.sport} ${m.title}`, state.activeSportFilter)) return false;
        if (q && !`${m.title} ${m.league} ${m.leagueFa}`.toLowerCase().includes(q)) return false;
        return true;
      });
      if (!filtered.length) {
        buildSportsEmptyState(grid);
        return;
      }
      for (const m of filtered) grid.appendChild(buildMatchCard(m, true));
      return;
    }

    if (state.sportSubTab === 'iranlive') {
      grid.innerHTML = '';
      const data = state.iranLiveSports || { items: [], portals: [], aparatGeoBlocked: false };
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
      for (const p of data.portals || []) grid.appendChild(buildAparatCard(p, true, true));
      for (const item of data.items || []) {
        if (q && !`${item.title} ${item.profileName}`.toLowerCase().includes(q)) continue;
        grid.appendChild(buildAparatCard(item, true, false));
      }
      return;
    }

    origRenderSports();
    if (!grid.children.length && state.sportLiveOnly) {
      buildSportsEmptyState(grid);
    }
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
  window.loadMoviesShowcase = loadMoviesShowcase;
  window.loadCartoonsShowcase = loadCartoonsShowcase;

  function initSettingsNav() {
    const area = $('settingsScrollArea');
    const btns = Array.from(document.querySelectorAll('.st-nav-item[data-st-sec]'));
    if (!area || !btns.length) return;
    btns.forEach((b) => {
      b.onclick = () => {
        const sec = $(b.dataset.stSec);
        btns.forEach((x) => x.classList.toggle('active', x === b));
        if (sec) sec.scrollIntoView({ behavior: 'smooth', block: 'start' });
      };
    });
    area.addEventListener('scroll', () => {
      let current = btns[0].dataset.stSec;
      for (const b of btns) {
        const sec = $(b.dataset.stSec);
        if (sec && sec.getBoundingClientRect().top - area.getBoundingClientRect().top <= 80) {
          current = b.dataset.stSec;
        }
      }
      btns.forEach((x) => x.classList.toggle('active', x.dataset.stSec === current));
    }, { passive: true });
  }

  window.TVEASY_V09_INIT = function () {
    if (window.__TVEASY_V09_RAN) return;
    window.__TVEASY_V09_RAN = true;
    initColumnResizers();
    initSettingsNav();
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
      } else if (state.activeTab === 'sports' && state.sportSubTab === 'schedule' && !state.sportLiveOnly && state.activeSportFilter === 'ALL' && !$('sportsSearchInput').value.trim()) {
        state.heroIndexSports = (Number(state.heroIndexSports) || 0) + 1;
        renderSportsEnhanced();
      }
    }, 7000);
  };

  if (window.__TVEASY_BIND_DONE) window.TVEASY_V09_INIT();
})();
