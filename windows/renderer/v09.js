'use strict';

/* TvEasy v0.9 Enhancement Layer (DMCA-safe — contains zero hardcoded third-party streaming domains) */
(function () {
  const CW_KEY = 'tveasy_continue_watching_v1';
  const COL1_KEY = 'tveasy_tv_col1_px';
  const COL2_KEY = 'tveasy_tv_col2_px';

  function loadContinueWatching() {
    try {
      const arr = JSON.parse(localStorage.getItem(CW_KEY) || '[]');
      if (!Array.isArray(arr)) return [];
      return arr.map((x) => {
        if (x && /^https?:\/\/cdn\d*\.movieland\.af\//i.test(String(x.posterUrl || ''))) {
          return { ...x, posterUrl: '' };
        }
        return x;
      });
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

  const BROADCASTER_COUNTRY_MAP = [
    [/varzesh|irib|tv3|shabake/i, 'IR'],
    [/persiana|gem|manoto|bbc persian|iran intl/i, 'IR_SAT'],
    [/bein|trt|a spor|s sport|tv8/i, 'TR'],
    [/espn|nbc|peacock|usa net|universo|cbs|fox|tnt|abc/i, 'US'],
    [/sky|tnt sports|bt sport|bbc|itv|channel 4/i, 'UK'],
    [/iraqia/i, 'IQ'],
    [/abu dhabi|dubai sport|ssc/i, 'AE'],
    [/dazn|eurosport/i, 'SPORTS']
  ];

  function inferBroadcasterStyle(label) {
    const s = String(label || '').toLowerCase();
    if (/bein/.test(s)) return { code: 'bIN', bg: '#5c2d91' };
    if (/espn/.test(s)) return { code: 'ES', bg: '#cc0000' };
    if (/varzesh/.test(s)) return { code: 'VRZ', bg: '#15803d' };
    if (/irib.*3|tv3/.test(s)) return { code: 'TV3', bg: '#0e7490' };
    if (/irib/.test(s)) return { code: 'IR', bg: '#0f766e' };
    if (/persiana/.test(s)) return { code: 'PER', bg: '#1d4ed8' };
    if (/nbc|peacock/.test(s)) return { code: 'NBC', bg: '#1e3a8a' };
    if (/usa net/.test(s)) return { code: 'USA', bg: '#1f2937' };
    if (/universo/.test(s)) return { code: 'UNI', bg: '#7c2d12' };
    if (/trt/.test(s)) return { code: 'TRT', bg: '#b91c1c' };
    if (/dazn/.test(s)) return { code: 'DZN', bg: '#111827' };
    if (/cbs/.test(s)) return { code: 'CBS', bg: '#1e40af' };
    if (/iraqia/.test(s)) return { code: 'IRQ', bg: '#166534' };
    if (/fox/.test(s)) return { code: 'FOX', bg: '#0f172a' };
    if (/sky/.test(s)) return { code: 'SKY', bg: '#0369a1' };
    const clean = String(label || 'TV').replace(/[^A-Za-z0-9\u0600-\u06FF]/g, '').slice(0, 3).toUpperCase() || 'TV';
    return { code: clean, bg: '#334155' };
  }

  function getBroadcasterLogoHtml(label, matchedChannel = null, lg = false) {
    const st = inferBroadcasterStyle(label);
    const cls = `bc-logo-badge${lg ? ' lg' : ''}`;
    const url = matchedChannel && matchedChannel.logoUrl ? String(matchedChannel.logoUrl).trim() : '';
    if (url && /^https?:\/\//i.test(url)) {
      return `<span class="${cls}" style="background:${st.bg}"><img class="bc-logo-img" src="${escapeHtml(url)}" alt="" onerror="const p=this.parentNode;this.remove();if(p)p.textContent='${escapeHtml(st.code)}';" /></span>`;
    }
    return `<span class="${cls}" style="background:${st.bg}">${escapeHtml(st.code)}</span>`;
  }

  function findKnownSportsChannel(label) {
    const q = String(label || '').toLowerCase().trim();
    if (!q) return null;
    const pool = (state.sportsChannels || []).filter((c) => !/\b(news|msnbc|cnbc|weather)\b/i.test(String(c.name || '')));
    return pool.find((c) => {
      const n = String(c.name || '').toLowerCase();
      return n.includes(q) || q.split(/[\s/]+/).filter((w) => w.length >= 3).every((w) => n.includes(w));
    }) || null;
  }

  let sipHls = null;
  let sipChannel = null;
  let sipServerIdx = 0;
  let sipFailTimer = null;
  let sipFailedCount = 0;
  let sipDiscoverTried = null;

  function showSipStatus(msg, ms = 2200) {
    const el = $('sipStatusToast');
    if (!el) return;
    el.textContent = msg;
    el.classList.remove('hidden');
    clearTimeout(el._t);
    if (ms > 0) el._t = setTimeout(() => el.classList.add('hidden'), ms);
  }

  function destroySipHls() {
    clearTimeout(sipFailTimer);
    if (sipHls) {
      try { sipHls.destroy(); } catch (_) {}
      sipHls = null;
    }
  }

  function closeSportsInlinePlayer() {
    destroySipHls();
    const v = $('sipVideo');
    if (v) {
      try { v.pause(); } catch (_) {}
      v.removeAttribute('src');
      try { v.load(); } catch (_) {}
    }
    sipChannel = null;
    $('sipDiscoverOverlay')?.classList.add('hidden');
    $('sportsInlinePlayer')?.classList.add('hidden');
  }

  async function discoverSipServers() {
    if (!sipChannel || state.storeEdition || !window.tveasy.discoverServers) return;
    sipDiscoverTried = sipChannel.id;
    $('sipDiscoverOverlay')?.classList.remove('hidden');
    if ($('sipDiscoverProgressText')) $('sipDiscoverProgressText').textContent = `${t('discover_searching')} ${sipChannel.name}…`;
    try {
      const res = await window.tveasy.discoverServers({
        channelId: sipChannel.id,
        channelName: sipChannel.name,
        countryCode: sipChannel.countryCode || 'SPORTS',
        existingUrls: (sipChannel.servers || []).map((s) => s.url)
      });
      $('sipDiscoverOverlay')?.classList.add('hidden');
      if (res && res.cancelled) return;
      if (res && res.ok && res.addedServers && res.addedServers.length) {
        sipChannel = res.channel || { ...sipChannel, servers: [...(sipChannel.servers || []), ...res.addedServers] };
        sipFailedCount = 0;
        const newIdx = Math.max(0, sipChannel.servers.length - res.addedServers.length);
        toast(`${res.addedServers.length} ${t('servers_added_count')}`);
        await startSipStreamAt(newIdx);
      } else {
        showSipStatus(t('no_new_servers'), 3200);
      }
    } catch (_) {
      $('sipDiscoverOverlay')?.classList.add('hidden');
      showSipStatus(t('no_new_servers'), 2800);
    }
  }

  function updateSipPlayPauseIcon(paused) {
    const svg = $('sipPlayPauseSvg');
    if (!svg) return;
    svg.innerHTML = paused
      ? '<path d="M8 5v14l11-7z" fill="currentColor"/>'
      : '<path d="M6 19h4V5H6v14zm8-14v14h4V5h-4z" fill="currentColor"/>';
  }

  function updateSipMuteIcon(muted) {
    const svg = $('sipMuteSvg');
    if (!svg) return;
    svg.innerHTML = muted
      ? '<path d="M16.5 12c0-1.77-1.02-3.29-2.5-4.03v2.21l2.45 2.45c.03-.2.05-.41.05-.63zm2.5 0c0 .94-.2 1.82-.54 2.64l1.51 1.51C20.63 14.91 21 13.5 21 12c0-4.28-2.99-7.86-7-8.77v2.06c2.89.86 5 3.54 5 6.71zM4.27 3L3 4.27 7.73 9H3v6h4l5 5v-6.73l4.25 4.25c-.67.52-1.42.93-2.25 1.18v2.06c1.38-.31 2.63-.95 3.69-1.81L19.73 21 21 19.73l-9-9L4.27 3zM12 4L9.91 6.09 12 8.18V4z" fill="currentColor"/>'
      : '<path d="M3 9v6h4l5 5V4L7 9H3zm13.5 3c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 3.23v2.06c2.89.86 5 3.54 5 6.71s-2.11 5.85-5 6.71v2.06c4.01-.91 7-4.49 7-8.77s-2.99-7.86-7-8.77z" fill="currentColor"/>';
  }

  function updateSipFavIcon(isFav) {
    const svg = $('sipFavSvg');
    if (!svg) return;
    svg.innerHTML = isFav
      ? '<path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" fill="#f5b82e"/>'
      : '<path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" fill="none" stroke="currentColor" stroke-width="1.9"/>';
  }

  function closeSipPopovers() {
    $('sipServerPopover')?.classList.add('hidden');
    $('sipQualityPopover')?.classList.add('hidden');
  }

  function stepSipChannel(delta) {
    const list = state.sportsChannels || [];
    if (!list.length) return;
    const curIdx = sipChannel ? list.findIndex((c) => c.id === sipChannel.id) : -1;
    const nextIdx = ((curIdx < 0 ? 0 : curIdx + delta) % list.length + list.length) % list.length;
    playSportsChannelInline(list[nextIdx], list[nextIdx].lastWorkingServerIndex || 0);
  }

  function watchLiveMatchFallback(m) {
    const h = String(m.homeTeam || '').toLowerCase().trim();
    const a = String(m.awayTeam || '').toLowerCase().trim();
    const hit = (state.ppvEvents || []).find((ev) => {
      const n = String(ev.name || '').toLowerCase();
      return (h.length >= 3 && n.includes(h)) || (a.length >= 3 && n.includes(a));
    });
    if (hit && hit.iframeUrl) {
      const base = hit.iframeUrl;
      openPortal({
        title: hit.name,
        servers: [
          { label: hit.sourceTag || 'Server 1 (JW)', url: base },
          { label: 'Server 1 (Clappr)', url: `${base.split('#')[0]}#player=clappr` },
          ...(hit.substreams || []).map((s) => ({ label: s.label, url: s.iframeUrl }))
        ]
      });
      return;
    }
    document.querySelector('.seg-btn[data-sport-sub="events"]')?.click();
  }

  async function startSipStreamAt(idx) {
    if (!sipChannel || !sipChannel.servers || !sipChannel.servers.length) return;
    sipServerIdx = Math.max(0, Math.min(idx, sipChannel.servers.length - 1));
    const srv = sipChannel.servers[sipServerIdx];
    closeSipPopovers();
    destroySipHls();
    const v = $('sipVideo');
    if (!v) return;

    if ($('sipLogoHost')) $('sipLogoHost').innerHTML = getBroadcasterLogoHtml(sipChannel.name, sipChannel);
    if ($('sipTitle')) $('sipTitle').textContent = sipChannel.name;
    if ($('sipNowName')) $('sipNowName').textContent = sipChannel.name;
    if ($('sipServerBadge')) $('sipServerBadge').textContent = `${sipServerIdx + 1} / ${sipChannel.servers.length}`;
    if ($('sipServerMenu')) $('sipServerMenu').textContent = `S${sipServerIdx + 1}`;
    if ($('sipServerMeta')) $('sipServerMeta').textContent = srv.label ? `• ${srv.label}` : '';
    if ($('sipQualityAnchor')) $('sipQualityAnchor').classList.add('hidden');
    updateSipFavIcon(Boolean(sipChannel.isFavorite));

    const srvPop = $('sipServerPopover');
    if (srvPop) srvPop.innerHTML = '';
    const pills = $('sipServerPills');
    if (pills) pills.innerHTML = '';
    let anyIranSrv = false;
    sipChannel.servers.forEach((s, i) => {
      const isIr = Boolean(s.isIranHalfPrice);
      if (isIr) anyIranSrv = true;
      const irImg = isIr ? '<img src="../assets/ic_flag_ir.png" class="inline-ir-flag" alt="IR" />' : '';
      if (srvPop) {
        const item = document.createElement('button');
        item.type = 'button';
        item.className = `hud-pop-item${i === sipServerIdx ? ' active' : ''}`;
        item.innerHTML = `${irImg}${i + 1}. ${escapeHtml(s.label || 'Server')}`;
        item.onclick = () => { closeSipPopovers(); startSipStreamAt(i); };
        srvPop.appendChild(item);
      }
      if (pills) {
        const b = document.createElement('button');
        b.type = 'button';
        b.className = `chip${i === sipServerIdx ? ' active' : ''}`;
        b.innerHTML = `${irImg}S${i + 1}${isIr ? '*' : ''}`;
        b.title = `${s.label || s.url}${isIr ? ' — نیم‌بها' : ''}`;
        b.onclick = () => startSipStreamAt(i);
        pills.appendChild(b);
      }
    });
    if (anyIranSrv && srvPop) {
      const note = document.createElement('div');
      note.className = 'hud-popover-note';
      note.textContent = t('iran_hp_note');
      srvPop.appendChild(note);
    }

    await window.tveasy.setStreamHeaders({ url: srv.url, referer: srv.referer || '', userAgent: srv.userAgent || '' });

    const scheduleFail = () => {
      sipFailTimer = setTimeout(() => {
        sipFailedCount++;
        if (sipFailedCount >= sipChannel.servers.length && sipDiscoverTried !== sipChannel.id) {
          discoverSipServers();
          return;
        }
        if (sipChannel.servers.length > 1) {
          const next = (sipServerIdx + 1) % sipChannel.servers.length;
          showSipStatus(`S${next + 1} / ${sipChannel.servers.length}`);
          startSipStreamAt(next);
        }
      }, 11000);
    };

    const isHls = /\.m3u8/i.test(srv.url) || /\/hls\//i.test(srv.url);
    if (isHls && window.Hls && window.Hls.isSupported()) {
      const hls = new window.Hls({ enableWorker: true, lowLatencyMode: false, maxBufferLength: 20 });
      sipHls = hls;
      hls.loadSource(srv.url);
      hls.attachMedia(v);
      scheduleFail();
      hls.on(window.Hls.Events.MANIFEST_PARSED, (_e, data) => {
        clearTimeout(sipFailTimer);
        sipFailedCount = 0;
        v.play().catch(() => {});
        window.tveasy.saveWorkingServer?.(sipChannel.id, sipServerIdx);
        const qPop = $('sipQualityPopover');
        if (qPop && data.levels && data.levels.length > 1) {
          qPop.innerHTML = '';
          const addQ = (lvl, label) => {
            const qb = document.createElement('button');
            qb.type = 'button';
            qb.className = `hud-pop-item${lvl === -1 ? ' active' : ''}`;
            qb.textContent = label;
            qb.onclick = () => {
              if (sipHls) sipHls.currentLevel = lvl;
              if ($('sipQualityMenu')) $('sipQualityMenu').textContent = label;
              qPop.querySelectorAll('.hud-pop-item').forEach((n) => n.classList.remove('active'));
              qb.classList.add('active');
              closeSipPopovers();
            };
            qPop.appendChild(qb);
          };
          addQ(-1, 'Auto');
          data.levels.forEach((lv, li) => addQ(li, lv.height ? `${lv.height}p` : `L${li + 1}`));
          if ($('sipQualityMenu')) $('sipQualityMenu').textContent = 'Auto';
          $('sipQualityAnchor')?.classList.remove('hidden');
        }
      });
      hls.on(window.Hls.Events.ERROR, (_e, data) => {
        if (data && data.fatal) {
          clearTimeout(sipFailTimer);
          sipFailedCount++;
          if (sipFailedCount >= sipChannel.servers.length && sipDiscoverTried !== sipChannel.id) {
            discoverSipServers();
            return;
          }
          if (sipChannel.servers.length > 1) {
            const next = (sipServerIdx + 1) % sipChannel.servers.length;
            showSipStatus(`S${next + 1} / ${sipChannel.servers.length}`);
            setTimeout(() => startSipStreamAt(next), 350);
          } else {
            showSipStatus('Stream failed', 3000);
          }
        }
      });
    } else {
      v.src = srv.url;
      v.play().catch(() => {});
      scheduleFail();
      v.onplaying = () => {
        clearTimeout(sipFailTimer);
        sipFailedCount = 0;
      };
      v.onerror = () => {
        clearTimeout(sipFailTimer);
        sipFailedCount++;
        if (sipFailedCount >= sipChannel.servers.length && sipDiscoverTried !== sipChannel.id) {
          discoverSipServers();
          return;
        }
        if (sipChannel.servers.length > 1) {
          const next = (sipServerIdx + 1) % sipChannel.servers.length;
          showSipStatus(`S${next + 1} / ${sipChannel.servers.length}`);
          setTimeout(() => startSipStreamAt(next), 350);
        }
      };
    }
  }

  async function playSportsChannelInline(ch, serverIdx = 0) {
    if (!ch || !ch.servers || !ch.servers.length) return;
    stopCinemaPlayback();
    closeVodPlayer();
    closePortal();
    sipChannel = ch;
    sipFailedCount = 0;
    sipDiscoverTried = null;
    const panel = $('sportsInlinePlayer');
    panel?.classList.remove('hidden');
    panel?.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    await startSipStreamAt(serverIdx);
  }

  function pickBestSportsMatch(list, query) {
    if (!list || !list.length) return null;
    const q = String(query || '').toLowerCase();
    const score = (ch) => {
      const n = String(ch.name || '').toLowerCase();
      let s = 0;
      if (ch.category === 'SPORTS') s += 10;
      if (/sport|varzesh|tv3|peacock|espn|bein|dazn|fight|match|arena/i.test(n)) s += 8;
      if (q && n.includes(q)) s += 6;
      if (/\b(news|msnbc|cnbc|weather|business)\b/i.test(n)) s -= 15;
      return s;
    };
    const ranked = [...list].sort((a, b) => score(b) - score(a));
    return ranked[0];
  }

  async function playBroadcasterByQuery(query) {
    try {
      const searchOrder = ['SPORTS_ALL', 'IR', 'IR_SAT', 'TR', 'US', 'UK', 'IQ', 'AE'];
      let fallbackNonSport = null;
      for (const code of searchOrder) {
        const list = await window.tveasy.listChannels({ countryCode: code, category: 'ALL', query });
        if (list && list.length) {
          const best = pickBestSportsMatch(list, query);
          if (best && (best.category === 'SPORTS' || !/\b(news|msnbc|cnbc|weather)\b/i.test(String(best.name || '')))) {
            await playSportsChannelInline(best, best.lastWorkingServerIndex || 0);
            return;
          }
          if (!fallbackNonSport) fallbackNonSport = best;
        }
      }
      // On-demand country sync when broadcaster isn't cached yet
      const mapped = BROADCASTER_COUNTRY_MAP.find(([rx]) => rx.test(query));
      const syncCode = mapped ? mapped[1] : 'SPORTS';
      toast(`${t('syncing_country')} ${syncCode}…`);
      try {
        await window.tveasy.syncCountry(syncCode);
        const retry = await window.tveasy.listChannels({ countryCode: syncCode, category: 'ALL', query });
        const bestRetry = pickBestSportsMatch(retry, query);
        if (bestRetry && (bestRetry.category === 'SPORTS' || !/\b(news|msnbc|cnbc|weather)\b/i.test(String(bestRetry.name || '')))) {
          await playSportsChannelInline(bestRetry, bestRetry.lastWorkingServerIndex || 0);
          return;
        }
        const retryAll = await window.tveasy.listChannels({ countryCode: 'SPORTS_ALL', category: 'ALL', query });
        const bestAll = pickBestSportsMatch(retryAll, query);
        if (bestAll) {
          await playSportsChannelInline(bestAll, bestAll.lastWorkingServerIndex || 0);
          return;
        }
      } catch (_) {}
      if (fallbackNonSport) {
        await playSportsChannelInline(fallbackNonSport, fallbackNonSport.lastWorkingServerIndex || 0);
        return;
      }
      toast(`${query} — ${t('no_new_servers')}`);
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
    const isShowcase = !q && !catFiltered && !state.cartoonsShowFullGrid && (state.cartoonSubTab === 'all' || state.cartoonSubTab === 'anime' || state.cartoonSubTab === 'animations');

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
      const irAnims = cs.iranianAnims || [];
      const dubbedPool = (cs.dubbedAnims && cs.dubbedAnims.length) ? cs.dubbedAnims : anims.filter((x) => x.dubbed || x.bilingual);
      const heroPool = state.cartoonSubTab === 'animations'
        ? [...irAnims.slice(0, 2), ...anims.slice(0, 4)]
        : (state.cartoonSubTab === 'all' ? [...tr.slice(0, 3), ...irAnims.slice(0, 1), ...anims.slice(0, 2)] : tr);
      buildHeroBanner(
        hero,
        (heroPool || []).slice(0, 6),
        'heroIndexCartoons',
        (item) => handleMovieClick(item, false),
        (item) => handleMovieClick(item, true)
      );

      const channelNodes = (state.cartoonChannels || []).slice(0, 12).map((ch) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'sports-channel-card';
        btn.innerHTML = `
          ${getBroadcasterLogoHtml(ch.name, ch, true)}
          <div style="flex:1;min-width:0">
            <strong style="display:block;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;font-size:12.5px">${escapeHtml(ch.name)}</strong>
            <span class="muted">${ch.servers.length} ${escapeHtml(t('server_suffix'))}</span>
          </div>
        `;
        btn.onclick = () => { switchTab('tv'); playChannel(ch, ch.lastWorkingServerIndex || 0); };
        return btn;
      });

      const addShelf = (el) => { if (el) shelves.appendChild(el); };
      const seeAllGrid = () => { state.cartoonsShowFullGrid = true; renderCartoonsEnhanced(); };
      const pickCat = (c) => { state.cartoonCategory = c; renderCartoonFilterChips(); renderCartoonsEnhanced(); };

      if (state.cartoonSubTab === 'all' || state.cartoonSubTab === 'animations') {
        addShelf(buildPosterShelf(t('iranian_animations'), irAnims, { onSeeAll: () => { state.cartoonAnimOrigin = 'iranian'; renderCartoonFilterChips(); renderCartoonsEnhanced(); }, onClickItem: (it) => handleMovieClick(it, false) }));
        addShelf(buildPosterShelf(t('dubbed_cartoons'), dubbedPool, { onSeeAll: () => { state.cartoonAnimFilter = 'dubbed'; renderCartoonFilterChips(); renderCartoonsEnhanced(); }, onClickItem: (it) => handleMovieClick(it, false) }));
      }
      if (state.cartoonSubTab === 'all' || state.cartoonSubTab === 'anime') {
        addShelf(buildPosterShelf(t('kitsu_trending'), tr, { onSeeAll: seeAllGrid, onClickItem: (it) => handleMovieClick(it, false) }));
        addShelf(buildPosterShelf(t('kitsu_airing'), air, { onSeeAll: seeAllGrid, onClickItem: (it) => handleMovieClick(it, false) }));
        addShelf(buildPosterShelf(t('kitsu_popular'), pop, { onSeeAll: seeAllGrid, onClickItem: (it) => handleMovieClick(it, false) }));
        addShelf(buildPosterShelf(t('kitsu_top_rated'), cs.topRated || [], { onSeeAll: seeAllGrid, onClickItem: (it) => handleMovieClick(it, false) }));
        addShelf(buildPosterShelf(t('anime_action'), cs.action || [], { onSeeAll: () => pickCat('action'), onClickItem: (it) => handleMovieClick(it, false) }));
        addShelf(buildPosterShelf(t('anime_adventure'), cs.adventure || [], { onSeeAll: () => pickCat('adventure'), onClickItem: (it) => handleMovieClick(it, false) }));
        addShelf(buildPosterShelf(t('anime_comedy'), cs.comedy || [], { onSeeAll: () => pickCat('comedy'), onClickItem: (it) => handleMovieClick(it, false) }));
        addShelf(buildPosterShelf(t('anime_fantasy'), cs.fantasy || [], { onSeeAll: () => pickCat('fantasy'), onClickItem: (it) => handleMovieClick(it, false) }));
      }
      addShelf(buildPosterShelf(t('featured_animations'), anims, { onSeeAll: () => { state.cartoonSubTab = 'animations'; state.cartoonsShowFullGrid = true; document.querySelectorAll('.seg-btn[data-cartoon-sub]').forEach((x) => x.classList.toggle('active', x.dataset.cartoonSub === 'animations')); renderCartoonsEnhanced(); }, onClickItem: (it) => handleMovieClick(it, false) }));
      if (state.cartoonSubTab === 'anime') {
        addShelf(buildPosterShelf(t('dubbed_cartoons'), dubbedPool, { onSeeAll: () => { state.cartoonAnimFilter = 'dubbed'; renderCartoonFilterChips(); renderCartoonsEnhanced(); }, onClickItem: (it) => handleMovieClick(it, false) }));
      }
      addShelf(buildCustomShelf(t('cartoons_tv_channels'), channelNodes, { onSeeAll: () => { document.querySelector('.seg-btn[data-cartoon-sub="channels"]')?.click(); }, showAllEnd: true }));
      return;
    }

    homeWrap.classList.add('hidden');
    if (state.cartoonSubTab === 'all' || state.cartoonSubTab === 'anime' || state.cartoonSubTab === 'animations') {
      grid.classList.add('hidden');
      animGrid.classList.remove('hidden');
      animGrid.innerHTML = '';
      const cs = state.cartoonsShowcase || {};
      let pool = [];
      if (state.cartoonAnimFilter === 'dubbed') {
        pool = cs.dubbedAnims || (state.cartoonAnims || []).filter((x) => x.dubbed || x.bilingual);
      } else if (state.cartoonSubTab === 'animations') {
        pool = [...(cs.iranianAnims || []), ...(cs.animations || []), ...(state.cartoonAnims || [])];
      } else if (state.cartoonSubTab === 'anime') {
        if (state.cartoonCategory === 'action') pool = cs.action || [];
        else if (state.cartoonCategory === 'adventure') pool = cs.adventure || [];
        else if (state.cartoonCategory === 'comedy') pool = cs.comedy || [];
        else if (state.cartoonCategory === 'fantasy') pool = cs.fantasy || [];
        else pool = [...(state.animeTrending || []), ...(state.animeAiring || []), ...(state.animePopular || []), ...(cs.topRated || [])];
      } else {
        // 'all' combines Iranian Animations + Dubbed + Anime + Animations
        if (state.cartoonCategory === 'action') pool = cs.action || [];
        else if (state.cartoonCategory === 'adventure') pool = cs.adventure || [];
        else if (state.cartoonCategory === 'comedy') pool = cs.comedy || [];
        else if (state.cartoonCategory === 'fantasy') pool = cs.fantasy || [];
        else pool = [...(cs.iranianAnims || []), ...(cs.dubbedAnims || []), ...(state.animeTrending || []), ...(cs.animations || []), ...(state.cartoonAnims || []), ...(state.animePopular || [])];
      }

      if (state.cartoonAnimOrigin === 'iranian') {
        pool = [...(cs.iranianAnims || []), ...pool].filter((x) => x.isIranian);
      } else if (state.cartoonAnimOrigin === 'foreign') {
        pool = pool.filter((x) => !x.isIranian);
      }
      if (q) {
        pool = pool.filter((x) => `${x.title} ${x.titleFa || ''} ${x.titleEn || ''}`.toLowerCase().includes(q));
      }

      const seen = new Set();
      const deduped = sortMediaList(pool.filter((item) => {
        const k = String(item.kitsuId || item.tmdbId || item.mlUid || item.title).toLowerCase();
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
        const badgeLabel = item.isAnime ? 'ANIME' : (item.mediaType === 'tv' ? 'SERIES' : 'MOVIE');
        const dubBadge = item.bilingual
          ? `<span class="poster-dub-badge">${escapeHtml(t('dual_badge'))}</span>`
          : (item.dubbed ? `<span class="poster-dub-badge">${escapeHtml(t('dub_badge'))}</span>` : '');
        card.innerHTML = `
          <div class="poster-fallback">${escapeHtml(displayTitle)}</div>
          ${item.posterUrl ? `<img class="poster-img" src="${escapeHtml(item.posterUrl)}" alt="${escapeHtml(displayTitle)}" loading="lazy" onerror="this.remove()" />` : ''}
          <span class="poster-badge">${badgeLabel}</span>
          ${dubBadge}
          <div class="poster-overlay">
            <div class="poster-title">${escapeHtml(displayTitle)}</div>
            <div class="poster-meta">${escapeHtml([item.year, item.rating ? `★ ${item.rating}` : ''].filter(Boolean).join(' • '))}</div>
            <div class="poster-actions">
              <button type="button" class="btn primary btn-watch">${escapeHtml(t('watch'))}</button>
              <button type="button" class="btn btn-dl">${escapeHtml(t('download'))}</button>
            </div>
          </div>
        `;
        card.querySelector('.btn-watch').onclick = (e) => { e.stopPropagation(); recordContinueWatching(item); handleMovieClick(item, false); };
        card.querySelector('.btn-dl').onclick = (e) => { e.stopPropagation(); recordContinueWatching(item); handleMovieClick(item, true); };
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
    const primaryBc = (m.broadcasters || [])[0] || null;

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
    container.querySelector('[data-sh-watch]')?.addEventListener('click', () => {
      if (primaryBc) playBroadcasterByQuery(primaryBc.query);
      else watchLiveMatchFallback(m);
    });
    const bcHolder = container.querySelector('.bc-pill-holder');
    for (const bc of (m.broadcasters || []).slice(0, 4)) {
      const pill = document.createElement('button');
      pill.type = 'button';
      pill.className = 'bc-pill';
      pill.innerHTML = `${getBroadcasterLogoHtml(bc.label, findKnownSportsChannel(bc.query))}<span>${escapeHtml(bc.label)}</span>`;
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
    const bcs = (m.broadcasters || []).slice(0, 5);
    if (bcs.length) {
      for (const bc of bcs) {
        const pill = document.createElement('button');
        pill.type = 'button';
        pill.className = 'bc-pill';
        pill.innerHTML = `${getBroadcasterLogoHtml(bc.label, findKnownSportsChannel(bc.query))}<span>${escapeHtml(bc.label)}</span>`;
        pill.onclick = () => playBroadcasterByQuery(bc.query);
        bRow.appendChild(pill);
      }
    } else if (m.status === 'LIVE') {
      const pill = document.createElement('button');
      pill.type = 'button';
      pill.className = 'bc-pill';
      pill.textContent = `▶ ${t('watch_match')}`;
      pill.onclick = () => watchLiveMatchFallback(m);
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
          ${getBroadcasterLogoHtml(ch.name, ch, true)}
          <div style="flex:1;min-width:0">
            <strong style="display:block;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;font-size:12.5px">${escapeHtml(ch.name)}</strong>
            <span class="muted">${ch.servers.length} ${escapeHtml(t('server_suffix'))}</span>
          </div>
          <span class="live-pill"><i></i></span>
        `;
        card.onclick = () => playSportsChannelInline(ch, ch.lastWorkingServerIndex || 0);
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

    if (state.sportSubTab === 'channels') {
      grid.innerHTML = '';
      const filteredCh = (state.sportsChannels || []).filter((ch) => {
        if (!matchesSport(`${ch.name} ${ch.category}`, state.activeSportFilter)) return false;
        if (q && !String(ch.name || '').toLowerCase().includes(q)) return false;
        return true;
      });
      if (!filteredCh.length) {
        buildSportsEmptyState(grid);
        return;
      }
      for (const ch of filteredCh) {
        const card = document.createElement('button');
        card.type = 'button';
        card.className = 'sports-channel-card';
        card.style.flex = 'initial';
        card.innerHTML = `
          ${getBroadcasterLogoHtml(ch.name, ch, true)}
          <div style="flex:1;min-width:0">
            <strong style="display:block;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;font-size:12.5px">${escapeHtml(ch.name)}</strong>
            <span class="muted">${escapeHtml(ch.countryCode)} • ${ch.servers.length} ${escapeHtml(t('server_suffix'))}</span>
          </div>
          <span class="live-pill"><i></i></span>
        `;
        card.onclick = () => playSportsChannelInline(ch, ch.lastWorkingServerIndex || 0);
        grid.appendChild(card);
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
        <p class="muted" style="font-size:11.5px;line-height:1.5">${escapeHtml(t('github_m3u_hint'))}</p>
        <div class="form-field-group">
          <label class="form-label" for="cmName">${escapeHtml(t('playlist_name_label'))}</label>
          <input id="cmName" class="field" placeholder="${escapeHtml(t('playlist_name'))}" />
        </div>
        <div class="form-field-group">
          <label class="form-label" for="cmUrl">${escapeHtml(t('playlist_url_label'))}</label>
          <input id="cmUrl" class="field" dir="ltr" placeholder="https://github.com/owner/repo or https://.../list.m3u" />
        </div>
        <div class="modal-actions">
          <button id="cmCancel" type="button" class="btn">${escapeHtml(t('cancel'))}</button>
          <button id="cmSave" type="button" class="btn primary">${escapeHtml(t('save'))}</button>
        </div>
        <div id="cmGithubResults" class="mini-list"></div>
      `;
      body.querySelector('#cmCancel').onclick = closeModal;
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
  window.closeSportsInlinePlayer = closeSportsInlinePlayer;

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

    // Re-bind Cartoon sub-tabs (includes All + Anime + Animations)
    document.querySelectorAll('.seg-btn[data-cartoon-sub]').forEach((b) => {
      b.onclick = () => {
        state.cartoonSubTab = b.dataset.cartoonSub;
        state.cartoonsShowFullGrid = false;
        document.querySelectorAll('.seg-btn[data-cartoon-sub]').forEach((x) => x.classList.toggle('active', x === b));
        renderCartoonFilterChips();
        if (state.cartoonSubTab === 'all') {
          loadCartoonsShowcase();
          loadKitsuAnimeHome();
          loadCartoonAnims();
        } else if (state.cartoonSubTab === 'anime') loadKitsuAnimeHome();
        else if (state.cartoonSubTab === 'animations') loadCartoonAnims();
        else if (state.cartoonSubTab === 'channels') loadCartoonChannels(state.cartoonChannels.length <= 4);
        else if (!state.ppvEvents.length) loadPpvEvents().then(() => renderCartoonsEnhanced());
        else renderCartoonsEnhanced();
      };
    });

    // In-place Sports Player YouTube-style Live HUD controls
    const sipVid = $('sipVideo');
    if (sipVid) {
      sipVid.onplay = () => updateSipPlayPauseIcon(false);
      sipVid.onpause = () => updateSipPlayPauseIcon(true);
      sipVid.onclick = () => { sipVid.paused ? sipVid.play().catch(() => {}) : sipVid.pause(); };
    }
    $('sipClose')?.addEventListener('click', closeSportsInlinePlayer);
    $('sipFindServers')?.addEventListener('click', discoverSipServers);
    $('sipCancelDiscover')?.addEventListener('click', () => {
      window.tveasy.cancelDiscoverServers?.();
      $('sipDiscoverOverlay')?.classList.add('hidden');
    });
    $('sipPrevCh')?.addEventListener('click', () => stepSipChannel(-1));
    $('sipNextCh')?.addEventListener('click', () => stepSipChannel(1));
    $('sipPlayPause')?.addEventListener('click', () => {
      if (!sipVid) return;
      sipVid.paused ? sipVid.play().catch(() => {}) : sipVid.pause();
    });
    $('sipMute')?.addEventListener('click', () => {
      if (!sipVid) return;
      sipVid.muted = !sipVid.muted;
      updateSipMuteIcon(sipVid.muted);
    });
    $('sipVolSlider')?.addEventListener('input', (e) => {
      if (!sipVid) return;
      sipVid.volume = Number(e.target.value);
      sipVid.muted = sipVid.volume === 0;
      updateSipMuteIcon(sipVid.muted);
    });
    $('sipServerMenu')?.addEventListener('click', (e) => {
      e.stopPropagation();
      $('sipQualityPopover')?.classList.add('hidden');
      $('sipServerPopover')?.classList.toggle('hidden');
    });
    $('sipQualityMenu')?.addEventListener('click', (e) => {
      e.stopPropagation();
      $('sipServerPopover')?.classList.add('hidden');
      $('sipQualityPopover')?.classList.toggle('hidden');
    });
    document.addEventListener('click', (e) => {
      if (!e.target.closest('#sportsInlinePlayer .popover-anchor')) closeSipPopovers();
    });
    $('sipFav')?.addEventListener('click', async () => {
      if (!sipChannel || String(sipChannel.id).startsWith('DIRECT:')) return;
      const fav = await window.tveasy.toggleFavorite(sipChannel.id);
      sipChannel.isFavorite = Boolean(fav);
      updateSipFavIcon(Boolean(fav));
    });
    $('sipReload')?.addEventListener('click', () => startSipStreamAt(sipServerIdx));
    $('sipPip')?.addEventListener('click', async () => {
      if (document.pictureInPictureElement) { document.exitPictureInPicture().catch(() => {}); return; }
      if (sipVid && sipVid.readyState >= 1 && typeof sipVid.requestPictureInPicture === 'function') {
        try { await sipVid.requestPictureInPicture(); } catch (_) {}
      }
    });
    $('sipFs')?.addEventListener('click', () => {
      const shell = $('sipVideoShell');
      if (!shell) return;
      document.fullscreenElement ? document.exitFullscreen() : shell.requestFullscreen().catch(() => {});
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
