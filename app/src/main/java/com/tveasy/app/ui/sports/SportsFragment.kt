package com.tveasy.app.ui.sports

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.data.AparatLiveItem
import com.tveasy.app.data.PpvEvent
import com.tveasy.app.data.PpvStreamBucket
import com.tveasy.app.data.ScheduledMatch
import com.tveasy.app.data.SportsScheduleClient
import com.tveasy.app.databinding.FragmentSportsBinding
import com.tveasy.app.databinding.ItemPpvEventBinding
import com.tveasy.app.databinding.ItemSportsHeroCardBinding
import com.tveasy.app.databinding.ItemSportsMatchCardBinding
import com.tveasy.app.model.Channel
import com.tveasy.app.model.CountryCatalog
import com.tveasy.app.ui.common.TvEasyDropdown
import com.tveasy.app.ui.player.AudioRouteFixer
import com.tveasy.app.ui.player.PlayerActivity
import com.tveasy.app.ui.tv.ChannelRowAdapter
import com.tveasy.app.ui.web.WebPortalActivity
import com.tveasy.app.util.DeviceUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SportsFragment : Fragment() {

    private var _binding: FragmentSportsBinding? = null
    private val binding get() = _binding!!

    private lateinit var app: TvEasyApp
    private lateinit var ppvAdapter: PpvEventAdapter
    private lateinit var matchAdapter: ScheduledMatchAdapter
    private lateinit var channelAdapter: ChannelRowAdapter

    private var isWideLayout = false
    private var activeTab = TAB_SCHEDULE
    private var showingPpvEvents = false
    private var allPpvEvents: List<PpvEvent> = emptyList()
    private var filteredPpvEvents: List<PpvEvent> = emptyList()
    private var scheduledMatches: List<ScheduledMatch> = emptyList()
    private var aparatItems: List<AparatLiveItem> = emptyList()
    private var currentChannels: List<Channel> = emptyList()
    private var currentQuery: String = ""
    private var activeSportFilter: String = "ALL"
    private var activeStatusFilter: String = "all"
    private var activeSportSort: String = "live_first"
    private var searchJob: Job? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSportsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        app = requireActivity().application as TvEasyApp

        val isTv = DeviceUtils.isTv(requireContext())
        val isLandscape = resources.configuration.screenWidthDp > resources.configuration.screenHeightDp
        isWideLayout = isTv || isLandscape
        val d = resources.displayMetrics.density

        if (isWideLayout) {
            val p = (8 * d).toInt()
            binding.sportsRoot.setPadding(p, p, p, p)
            binding.sportsSearchBox.visibility = View.GONE
            val padBot = (16 * d).toInt()
            binding.ppvList.setPadding(0, 0, 0, padBot)
            binding.sportsList.setPadding(0, 0, 0, padBot)
        }

        ppvAdapter = PpvEventAdapter { event -> openPpvEvent(event) }
        matchAdapter = ScheduledMatchAdapter { match -> openScheduledMatch(match) }

        val ppvLm = if (isWideLayout) {
            GridLayoutManager(requireContext(), 2).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int {
                        return if (binding.ppvList.adapter === matchAdapter && matchAdapter.isHeroAt(position)) 2 else 1
                    }
                }
            }
        } else {
            LinearLayoutManager(requireContext())
        }
        if (isTv || DeviceUtils.isLowRamModeActive(requireContext(), app.prefs)) {
            ppvLm.isItemPrefetchEnabled = false
            binding.ppvList.setItemViewCacheSize(2)
        }
        binding.ppvList.layoutManager = ppvLm
        binding.ppvList.adapter = matchAdapter
        binding.ppvList.itemAnimator = null

        channelAdapter = ChannelRowAdapter(
            onClick = { ch ->
                val ids = ArrayList(currentChannels.take(250).map { it.id })
                startActivity(
                    Intent(requireContext(), PlayerActivity::class.java).apply {
                        putExtra(PlayerActivity.EXTRA_CHANNEL_ID, ch.id)
                        putStringArrayListExtra(PlayerActivity.EXTRA_CHANNEL_IDS, ids)
                    }
                )
            },
            onLongClick = { ch ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val fav = app.repository.toggleFavorite(ch.id)
                    Toast.makeText(
                        requireContext(),
                        if (fav) R.string.added_favorite else R.string.removed_favorite,
                        Toast.LENGTH_SHORT
                    ).show()
                    loadChannels()
                }
            }
        )
        val sportsLm = if (isWideLayout) {
            GridLayoutManager(requireContext(), 2)
        } else {
            LinearLayoutManager(requireContext())
        }
        if (isTv || DeviceUtils.isLowRamModeActive(requireContext(), app.prefs)) {
            sportsLm.isItemPrefetchEnabled = false
            binding.sportsList.setItemViewCacheSize(2)
        }
        binding.sportsList.layoutManager = sportsLm
        binding.sportsList.adapter = channelAdapter
        binding.sportsList.itemAnimator = null

        binding.tabSportSchedule.setOnClickListener { switchSportTab(TAB_SCHEDULE) }
        binding.tabPpvEvents.setOnClickListener { switchSportTab(TAB_EVENTS) }
        binding.tabSportAparat.setOnClickListener { switchSportTab(TAB_APARAT) }
        binding.tabSportsChannels.setOnClickListener { switchSportTab(TAB_CHANNELS) }

        binding.btnToggleSportsSearch.setOnClickListener {
            if (isWideLayout) {
                val show = binding.sportsSearchBox.visibility != View.VISIBLE
                binding.sportsSearchBox.visibility = if (show) View.VISIBLE else View.GONE
                if (show) binding.sportsSearchInput.requestFocus()
                else if (currentQuery.isNotEmpty()) binding.sportsSearchInput.setText("")
            } else {
                binding.sportsSearchInput.requestFocus()
            }
        }
        binding.btnClearSportsSearch.setOnClickListener {
            binding.sportsSearchInput.setText("")
        }
        binding.sportsSearchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val q = s?.toString().orEmpty()
                binding.btnClearSportsSearch.visibility = if (q.isNotEmpty()) View.VISIBLE else View.GONE
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(180)
                    currentQuery = q.trim()
                    applyActiveFilter()
                    loadChannels()
                }
            }
        })

        binding.btnOpenPpvSite.setOnClickListener {
            startActivity(
                Intent(requireContext(), WebPortalActivity::class.java).apply {
                    putExtra(WebPortalActivity.EXTRA_URL, app.prefs.ppvUrl)
                    putExtra(WebPortalActivity.EXTRA_TITLE, getString(R.string.ppv_title))
                    putExtra(WebPortalActivity.EXTRA_REFERER, app.prefs.ppvUrl)
                }
            )
        }
        binding.btnEditPpv.setOnClickListener { showEditPpvUrlDialog() }
        binding.btnRefreshSports.setOnClickListener {
            when (activeTab) {
                TAB_SCHEDULE -> loadSchedule()
                TAB_EVENTS -> loadPpvEvents()
                TAB_APARAT -> loadAparatLives()
                else -> syncSportsChannels()
            }
        }
        binding.btnSportsShowAll.setOnClickListener {
            activeStatusFilter = "all"
            activeSportFilter = "ALL"
            updateSportsDropdownLabels()
            switchSportTab(TAB_SCHEDULE)
        }

        setupSportsDropdowns()
        val legacyWv = AudioRouteFixer.detectWebViewMajorVersion(requireContext()) in 1..79
        switchSportTab(if (legacyWv) TAB_CHANNELS else TAB_SCHEDULE)
        viewLifecycleOwner.lifecycleScope.launch {
            app.repository.ensureStarterSeeded()
            loadChannels()
        }
        loadSchedule()
        loadPpvEvents()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }

    private fun sportCategoryOptions(): List<Pair<String, Int>> = listOf(
        "ALL" to R.string.sport_all,
        "FOOTBALL" to R.string.sport_football,
        "BASKETBALL" to R.string.sport_basketball,
        "UFC" to R.string.sport_ufc,
        "WRESTLING" to R.string.sport_wrestling,
        "TENNIS" to R.string.sport_tennis,
        "MOTORSPORT" to R.string.sport_motorsport,
        "OTHER" to R.string.sport_hockey
    )

    private fun statusOptions(): List<Pair<String, Int>> = listOf(
        "all" to R.string.sport_status_all,
        "live" to R.string.sport_live_only,
        "upcoming" to R.string.sport_status_upcoming
    )

    private fun sortOptions(): List<Pair<String, Int>> = listOf(
        "live_first" to R.string.sport_sort_live_first,
        "kickoff" to R.string.sport_sort_kickoff,
        "league" to R.string.sport_sort_league,
        "name" to R.string.sport_sort_name
    )

    private fun currentLiveCount(): Int = when (activeTab) {
        TAB_SCHEDULE -> scheduledMatches.count { it.status == "LIVE" }
        TAB_EVENTS -> allPpvEvents.count { it.isLiveNow() }
        TAB_CHANNELS -> currentChannels.size
        else -> aparatItems.size
    }

    private fun updateSportsDropdownLabels() {
        val b = _binding ?: return
        val catRes = sportCategoryOptions().firstOrNull { it.first == activeSportFilter }?.second ?: R.string.sport_all
        b.btnSportCategory.text = getString(catRes)
        b.btnSportCategory.isSelected = activeSportFilter != "ALL"

        val liveCount = currentLiveCount()
        b.btnSportStatus.text = when (activeStatusFilter) {
            "live" -> if (liveCount > 0) "${getString(R.string.sport_live_only)} ($liveCount)" else getString(R.string.sport_live_only)
            "upcoming" -> getString(R.string.sport_status_upcoming)
            else -> if (liveCount > 0) "${getString(R.string.sport_status_all)} ($liveCount)" else getString(R.string.sport_status_all)
        }
        b.btnSportStatus.isSelected = activeStatusFilter != "all"

        val sortRes = sortOptions().firstOrNull { it.first == activeSportSort }?.second ?: R.string.sport_sort_live_first
        b.btnSportSort.text = getString(sortRes)
        b.btnSportSort.isSelected = activeSportSort != "live_first"
    }

    private fun setupSportsDropdowns() {
        updateSportsDropdownLabels()

        binding.btnSportCategory.setOnClickListener { anchor ->
            val opts = sportCategoryOptions()
            val selIdx = opts.indexOfFirst { it.first == activeSportFilter }
            TvEasyDropdown.show(anchor, opts.map { getString(it.second) }, selIdx) { idx ->
                activeSportFilter = opts[idx].first
                updateSportsDropdownLabels()
                applyActiveFilter()
                loadChannels()
            }
        }

        binding.btnSportStatus.setOnClickListener { anchor ->
            val opts = statusOptions()
            val liveCount = currentLiveCount()
            val labels = opts.map { (key, res) ->
                if (key == "live" && liveCount > 0) "${getString(res)} ($liveCount)" else getString(res)
            }
            val selIdx = opts.indexOfFirst { it.first == activeStatusFilter }
            TvEasyDropdown.show(anchor, labels, selIdx) { idx ->
                activeStatusFilter = opts[idx].first
                updateSportsDropdownLabels()
                applyActiveFilter()
                loadChannels()
            }
        }

        binding.btnSportSort.setOnClickListener { anchor ->
            val opts = sortOptions()
            val selIdx = opts.indexOfFirst { it.first == activeSportSort }
            TvEasyDropdown.show(anchor, opts.map { getString(it.second) }, selIdx) { idx ->
                activeSportSort = opts[idx].first
                updateSportsDropdownLabels()
                applyActiveFilter()
                loadChannels()
            }
        }
    }

    private fun applyActiveFilter() {
        when (activeTab) {
            TAB_SCHEDULE -> applyScheduleFilter()
            TAB_EVENTS -> applyPpvFilter()
            TAB_APARAT -> renderAparatList()
            TAB_CHANNELS -> loadChannels()
        }
    }

    private fun switchSportTab(tab: Int) {
        activeTab = tab
        showingPpvEvents = tab == TAB_EVENTS
        binding.tabSportSchedule.isSelected = tab == TAB_SCHEDULE
        binding.tabPpvEvents.isSelected = tab == TAB_EVENTS
        binding.tabSportAparat.isSelected = tab == TAB_APARAT
        binding.tabSportsChannels.isSelected = tab == TAB_CHANNELS
        binding.ppvList.visibility = if (tab != TAB_CHANNELS) View.VISIBLE else View.GONE
        binding.sportsList.visibility = if (tab == TAB_CHANNELS) View.VISIBLE else View.GONE
        binding.sportsFilterBar.visibility = if (tab == TAB_APARAT) View.GONE else View.VISIBLE
        when (tab) {
            TAB_SCHEDULE -> {
                binding.ppvList.adapter = matchAdapter
                if (scheduledMatches.isEmpty()) loadSchedule() else applyScheduleFilter()
            }
            TAB_EVENTS -> {
                binding.ppvList.adapter = ppvAdapter
                applyPpvFilter()
            }
            TAB_APARAT -> {
                binding.ppvList.adapter = ppvAdapter
                if (aparatItems.isEmpty()) loadAparatLives() else renderAparatList()
            }
            TAB_CHANNELS -> {
                loadChannels()
                if (app.repository.isSyncStale(CountryCatalog.CODE_SPORTS)) syncSportsChannels()
            }
        }
        updateSportsDropdownLabels()
        updateEmptyState()
    }

    private fun loadSchedule() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.sportsProgress?.visibility = View.VISIBLE
            val list = SportsScheduleClient.fetchSchedule(app.network)
            if (_binding == null) return@launch
            binding.sportsProgress.visibility = View.INVISIBLE
            scheduledMatches = list
            updateSportsDropdownLabels()
            if (activeTab == TAB_SCHEDULE) applyScheduleFilter()
        }
    }

    private fun applyScheduleFilter() {
        val q = currentQuery.lowercase()
        val filtered = scheduledMatches.filter { m ->
            val statusOk = when (activeStatusFilter) {
                "live" -> m.status == "LIVE"
                "upcoming" -> m.status != "LIVE"
                else -> true
            }
            statusOk &&
                matchesSportFilter("${m.league} ${m.sport} ${m.title}") &&
                (q.isBlank() || m.title.lowercase().contains(q) || m.league.lowercase().contains(q))
        }
        val sorted = when (activeSportSort) {
            "kickoff" -> filtered.sortedBy { it.dateIso }
            "league" -> filtered.sortedWith(compareBy({ it.league.lowercase() }, { it.dateIso }))
            "name" -> filtered.sortedBy { it.title.lowercase() }
            else -> filtered.sortedWith(compareByDescending<ScheduledMatch> { it.status == "LIVE" }.thenBy { it.dateIso })
        }
        matchAdapter.submit(sorted, showHero = currentQuery.isBlank() && sorted.isNotEmpty())
        updateSportsDropdownLabels()
        updateEmptyState()
    }

    private fun mapBroadcasterCountry(query: String): String {
        val s = query.lowercase()
        return when {
            "varzesh" in s || "irib" in s || "tv3" in s || "shabake" in s -> CountryCatalog.CODE_IR
            "persiana" in s || "gem" in s || "manoto" in s -> CountryCatalog.CODE_IR_SAT
            "bein" in s || "trt" in s || "spor" in s || "tv8" in s -> "TR"
            "espn" in s || "nbc" in s || "peacock" in s || "usa" in s || "cbs" in s || "fox" in s || "universo" in s -> "US"
            "sky" in s || "tnt" in s || "bbc" in s || "itv" in s -> "UK"
            "iraqia" in s -> "IQ"
            "dubai" in s || "abu dhabi" in s || "ssc" in s -> "AE"
            else -> CountryCatalog.CODE_SPORTS
        }
    }

    private fun openScheduledMatch(match: ScheduledMatch) {
        val firstBc = match.broadcasters.firstOrNull()
        if (firstBc == null) {
            val h = match.homeTeam.lowercase().trim()
            val a = match.awayTeam.lowercase().trim()
            val evHit = allPpvEvents.firstOrNull { ev ->
                val n = ev.name.lowercase()
                (h.length >= 3 && n.contains(h)) || (a.length >= 3 && n.contains(a))
            }
            if (evHit != null) openPpvEvent(evHit)
            else switchSportTab(TAB_EVENTS)
            return
        }
        val query = firstBc.query
        val label = firstBc.label.ifBlank { query }
        val keyWord = query.substringBefore(" ").trim()
        val localHit = currentChannels.firstOrNull { ch ->
            keyWord.isNotBlank() && ch.name.contains(keyWord, ignoreCase = true)
        }
        if (localHit != null) {
            startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                putExtra(PlayerActivity.EXTRA_CHANNEL_ID, localHit.id)
                putStringArrayListExtra(PlayerActivity.EXTRA_CHANNEL_IDS, ArrayList(currentChannels.take(250).map { it.id }))
            })
            return
        }
        val syncCode = mapBroadcasterCountry(query.ifBlank { label })
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.sportsProgress?.visibility = View.VISIBLE
            if (isAdded) Toast.makeText(requireContext(), getString(R.string.syncing_broadcaster, syncCode), Toast.LENGTH_SHORT).show()
            val cached = app.repository.getChannels(syncCode, com.tveasy.app.model.ChannelCategory.ALL, keyWord)
                .ifEmpty {
                    app.repository.syncCountry(syncCode)
                    app.repository.getChannels(syncCode, com.tveasy.app.model.ChannelCategory.ALL, keyWord)
                }
                .ifEmpty { app.repository.getSportsChannels(keyWord) }
            if (_binding == null || !isAdded) return@launch
            binding.sportsProgress.visibility = View.INVISIBLE
            val hit = cached.firstOrNull() ?: currentChannels.firstOrNull()
            if (hit != null) {
                val pool = (cached + currentChannels).distinctBy { it.id }.take(250)
                startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                    putExtra(PlayerActivity.EXTRA_CHANNEL_ID, hit.id)
                    putStringArrayListExtra(PlayerActivity.EXTRA_CHANNEL_IDS, ArrayList(pool.map { it.id }))
                })
            } else {
                Toast.makeText(requireContext(), R.string.discover_servers_none, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadAparatLives() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.sportsProgress?.visibility = View.VISIBLE
            val items = SportsScheduleClient.fetchAparatSportLives(app.network)
            if (_binding == null) return@launch
            binding.sportsProgress.visibility = View.INVISIBLE
            aparatItems = items
            if (activeTab == TAB_APARAT) renderAparatList()
        }
    }

    private fun renderAparatList() {
        val portals = listOf(
            PpvEvent(
                id = "aparat-sport-portal",
                name = "Aparat Sport (آپارات اسپرت) — انتخاب گزارشگر",
                category = "Iran Half-Price *",
                iframeUrl = "https://www.aparatsport.com/",
                posterUrl = "",
                tag = "IR",
                sourceTag = "Aparat Sport",
                viewers = "",
                alwaysLive = true,
                substreams = emptyList(),
                bucket = PpvStreamBucket.SPORTS
            ),
            PpvEvent(
                id = "anten-portal",
                name = "Anten (آنتن) — انتخاب گزارشگر فارسی/اصلی",
                category = "Iran Half-Price *",
                iframeUrl = "https://www.anten.ir/",
                posterUrl = "",
                tag = "IR",
                sourceTag = "Anten",
                viewers = "",
                alwaysLive = true,
                substreams = emptyList(),
                bucket = PpvStreamBucket.SPORTS
            )
        ) + aparatItems.map { a ->
            PpvEvent(
                id = "aparat:${a.id}",
                name = a.title,
                category = a.profileName,
                iframeUrl = a.url,
                posterUrl = "",
                tag = "Aparat",
                sourceTag = "Aparat",
                viewers = a.viewers.toString(),
                alwaysLive = true,
                substreams = emptyList(),
                bucket = PpvStreamBucket.SPORTS
            )
        }
        ppvAdapter.submit(portals)
        _binding?.sportsEmptyWrap?.visibility = View.GONE
    }

    private fun matchesSportFilter(text: String): Boolean {
        val hay = text.lowercase()
        return when (activeSportFilter) {
            "ALL" -> true
            "FOOTBALL" -> hay.contains("football") && !hay.contains("american football") ||
                hay.contains("soccer") || hay.contains("liga") || hay.contains("premier") ||
                hay.contains("champions") || hay.contains("serie a") || hay.contains("bundesliga") ||
                hay.contains("varzesh") || hay.contains("bein") || hay.contains("madrid") || hay.contains("fifa")
            "BASKETBALL" -> hay.contains("basket") || hay.contains("nba") || hay.contains("euroleague")
            "UFC" -> hay.contains("ufc") || hay.contains("mma") || hay.contains("fight") || hay.contains("box") || hay.contains("combat")
            "WRESTLING" -> hay.contains("wrestl") || hay.contains("wwe") || hay.contains("aew")
            "TENNIS" -> hay.contains("tennis") || hay.contains("atp") || hay.contains("wta")
            "MOTORSPORT" -> hay.contains("f1") || hay.contains("formula") || hay.contains("moto") || hay.contains("nascar") || hay.contains("racing") || hay.contains("rally")
            "OTHER" -> hay.contains("hockey") || hay.contains("nhl") || hay.contains("cricket") ||
                hay.contains("american football") || hay.contains("nfl") || hay.contains("rugby") ||
                hay.contains("baseball") || hay.contains("darts") || hay.contains("australian football") ||
                hay.contains("footy") || hay.contains("golf") || hay.contains("volleyball")
            else -> true
        }
    }

    private fun applyPpvFilter() {
        val q = currentQuery.lowercase()
        val nowSec = System.currentTimeMillis() / 1000L
        val filtered = allPpvEvents.filter { ev ->
            val isLive = ev.isLiveNow(nowSec)
            val statusOk = when (activeStatusFilter) {
                "live" -> isLive
                "upcoming" -> !isLive
                else -> true
            }
            val sportOk = matchesSportFilter("${ev.category} ${ev.name} ${ev.tag}")
            val queryOk = q.isBlank() ||
                ev.name.lowercase().contains(q) ||
                ev.category.lowercase().contains(q) ||
                ev.tag.lowercase().contains(q) ||
                ev.sourceTag.lowercase().contains(q)
            statusOk && sportOk && queryOk
        }
        filteredPpvEvents = when (activeSportSort) {
            "kickoff" -> filtered.sortedBy { if (it.startsAt > 0L) it.startsAt else Long.MAX_VALUE }
            "league" -> filtered.sortedWith(compareBy({ it.category.lowercase() }, { it.name.lowercase() }))
            "name" -> filtered.sortedBy { it.name.lowercase() }
            else -> filtered.sortedWith(compareByDescending<PpvEvent> { it.isLiveNow(nowSec) }.thenBy { if (it.startsAt > 0L) it.startsAt else Long.MAX_VALUE })
        }
        ppvAdapter.submit(filteredPpvEvents)
        updateSportsDropdownLabels()
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (_binding == null) return
        val isEmpty = when (activeTab) {
            TAB_SCHEDULE -> matchAdapter.matchCount == 0
            TAB_EVENTS -> filteredPpvEvents.isEmpty()
            TAB_APARAT -> false
            else -> currentChannels.isEmpty()
        }
        binding.sportsEmptyWrap.visibility = if (isEmpty && binding.sportsProgress.visibility != View.VISIBLE) {
            View.VISIBLE
        } else {
            View.GONE
        }
        val isFilteredLive = activeStatusFilter == "live"
        binding.btnSportsShowAll.visibility = if (isEmpty && isFilteredLive && activeTab == TAB_SCHEDULE) View.VISIBLE else View.GONE
        val msg = when {
            activeTab == TAB_SCHEDULE && isFilteredLive -> R.string.sports_no_live_title
            showingPpvEvents && currentQuery.isNotBlank() -> R.string.ppv_no_search_results
            showingPpvEvents -> R.string.ppv_empty
            else -> R.string.empty_channels
        }
        binding.sportsEmptyText.setText(msg)
    }

    private fun loadPpvEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.sportsProgress?.visibility = View.VISIBLE
            _binding?.sportsEmptyWrap?.visibility = View.GONE
            val res = app.ppvClient.fetchLiveEvents()
            if (_binding == null) return@launch
            binding.sportsProgress.visibility = View.INVISIBLE
            res.onSuccess { list ->
                allPpvEvents = list.filter { it.bucket == PpvStreamBucket.SPORTS }
                updateSportsDropdownLabels()
                if (activeTab == TAB_EVENTS) applyPpvFilter()
            }
            updateEmptyState()
        }
    }

    private fun loadChannels() {
        viewLifecycleOwner.lifecycleScope.launch {
            val rawList = app.repository.getSportsChannels(currentQuery)
            val filtered = if (activeSportFilter == "ALL") rawList else rawList.filter { matchesSportFilter(it.name) }
            val list = when (activeSportSort) {
                "name" -> filtered.sortedBy { it.name.lowercase() }
                "league" -> filtered.sortedWith(compareBy({ it.countryCode }, { it.name.lowercase() }))
                "kickoff" -> filtered.sortedByDescending { it.servers.size }
                else -> filtered
            }
            currentChannels = list
            if (_binding != null) {
                channelAdapter.submitList(list)
                updateSportsDropdownLabels()
                updateEmptyState()
            }
        }
    }

    private fun syncSportsChannels() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.sportsProgress?.visibility = View.VISIBLE
            app.repository.syncCountry(CountryCatalog.CODE_SPORTS)
            if (_binding != null) binding.sportsProgress.visibility = View.INVISIBLE
            loadChannels()
        }
    }

    private fun openPpvEvent(event: PpvEvent) {
        if (event.iframeUrl.isBlank()) {
            val firstBc = event.tag.split("•").map { it.trim() }.firstOrNull().orEmpty()
            val match = currentChannels.firstOrNull { ch ->
                firstBc.isNotBlank() && ch.name.contains(firstBc.substringBefore(" "), ignoreCase = true)
            } ?: currentChannels.firstOrNull()
            if (match != null) {
                startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                    putExtra(PlayerActivity.EXTRA_CHANNEL_ID, match.id)
                    putStringArrayListExtra(PlayerActivity.EXTRA_CHANNEL_IDS, ArrayList(currentChannels.take(250).map { it.id }))
                })
            } else {
                switchSportTab(TAB_CHANNELS)
            }
            return
        }
        val altUrls = ArrayList<String>()
        val altLabels = ArrayList<String>()
        val primaryLabel = event.sourceTag.ifBlank { "Server 1 (JW)" }

        fun addClapprVariant(rawUrl: String, baseLabel: String) {
            if (rawUrl.contains("streamer.st/embed/", ignoreCase = true) && !rawUrl.contains("#player=clappr", ignoreCase = true)) {
                altUrls.add("${rawUrl.substringBefore('#')}#player=clappr")
                altLabels.add("$baseLabel (Clappr)")
            }
        }

        addClapprVariant(event.iframeUrl, primaryLabel)
        event.substreams.forEachIndexed { idx, sub ->
            val subLabel = sub.label.ifBlank { "Server ${idx + 2}" }
            altUrls.add(sub.iframeUrl)
            altLabels.add(subLabel)
            addClapprVariant(sub.iframeUrl, subLabel)
        }

        startActivity(
            Intent(requireContext(), WebPortalActivity::class.java).apply {
                putExtra(WebPortalActivity.EXTRA_URL, event.iframeUrl)
                putExtra(WebPortalActivity.EXTRA_TITLE, event.name)
                putExtra(WebPortalActivity.EXTRA_REFERER, app.prefs.ppvUrl)
                putExtra(WebPortalActivity.EXTRA_WRAP_IN_IFRAME, true)
                putStringArrayListExtra(WebPortalActivity.EXTRA_ALT_URLS, altUrls)
                putStringArrayListExtra(WebPortalActivity.EXTRA_ALT_LABELS, altLabels)
            }
        )
    }

    private fun showEditPpvUrlDialog() {
        val ctx = requireContext()
        val input = EditText(ctx).apply {
            setText(app.prefs.ppvUrl)
            hint = getString(R.string.portal_url_hint)
            setPadding(36, 28, 36, 28)
        }
        AlertDialog.Builder(ctx)
            .setTitle(R.string.settings_ppv_url)
            .setView(input)
            .setPositiveButton(R.string.save) { _, _ -> app.prefs.ppvUrl = input.text.toString() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private class ScheduledMatchAdapter(
        private val onClick: (ScheduledMatch) -> Unit
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        private var items: List<ScheduledMatch> = emptyList()
        private var showHero: Boolean = false

        val matchCount: Int get() = items.size
        fun isHeroAt(position: Int): Boolean = showHero && position == 0

        fun submit(newItems: List<ScheduledMatch>, showHero: Boolean) {
            items = newItems
            this.showHero = showHero && newItems.isNotEmpty()
            notifyDataSetChanged()
        }

        override fun getItemViewType(position: Int): Int =
            if (isHeroAt(position)) VIEW_TYPE_HERO else VIEW_TYPE_CARD

        override fun getItemCount(): Int = items.size + (if (showHero) 1 else 0)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inf = LayoutInflater.from(parent.context)
            return if (viewType == VIEW_TYPE_HERO) {
                HeroVH(ItemSportsHeroCardBinding.inflate(inf, parent, false))
            } else {
                CardVH(ItemSportsMatchCardBinding.inflate(inf, parent, false))
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            if (holder is HeroVH) {
                val m = items.firstOrNull() ?: return
                val b = holder.binding
                val ctx = b.root.context
                b.sportsHeroLeague.text = m.league
                val isLive = m.status == "LIVE"
                b.sportsHeroStatus.text = if (isLive) ctx.getString(R.string.sport_live_only) else m.dateIso.take(16).replace("T", " ")
                b.sportsHeroStatus.setBackgroundResource(if (isLive) R.drawable.bg_live_pill else R.drawable.bg_pill_subtle)
                val home = m.homeTeam.ifBlank { m.title.substringBefore(" vs ").trim() }
                val away = m.awayTeam.ifBlank { m.title.substringAfter(" vs ", "").trim() }
                b.sportsHeroHomeName.text = home
                b.sportsHeroAwayName.text = away
                b.sportsHeroScoreVs.text = m.score.ifBlank { "VS" }
                if (m.homeLogo.isNotBlank()) b.sportsHeroHomeLogo.load(m.homeLogo) { size(96, 96) }
                else b.sportsHeroHomeLogo.setImageResource(R.drawable.ic_nav_sports)
                if (m.awayLogo.isNotBlank()) b.sportsHeroAwayLogo.load(m.awayLogo) { size(96, 96) }
                else b.sportsHeroAwayLogo.setImageResource(R.drawable.ic_nav_sports)
                b.sportsHeroBroadcasters.text = m.broadcasters.joinToString(" • ") { it.label }
                b.btnSportsHeroWatch.setOnClickListener { onClick(m) }
                b.root.setOnClickListener { onClick(m) }
                return
            }

            val cardVH = holder as CardVH
            val idx = if (showHero) position - 1 else position
            val m = items.getOrNull(idx) ?: return
            val ctx = cardVH.binding.root.context
            cardVH.binding.matchLeague.text = m.league
            val isLive = m.status == "LIVE"
            cardVH.binding.matchStatusBadge.text = if (isLive) ctx.getString(R.string.sport_live_only) else m.dateIso.take(16).replace("T", " ")
            cardVH.binding.matchStatusBadge.setBackgroundResource(if (isLive) R.drawable.bg_live_pill else R.drawable.bg_pill_subtle)
            cardVH.binding.matchStatusBadge.setTextColor(if (isLive) 0xFFFFFFFF.toInt() else ContextCompat.getColor(ctx, R.color.text_primary))
            val home = m.homeTeam.ifBlank { m.title.substringBefore(" vs ").trim() }
            val away = m.awayTeam.ifBlank { m.title.substringAfter(" vs ", "").trim() }
            cardVH.binding.matchHomeName.text = home
            cardVH.binding.matchAwayName.text = away
            cardVH.binding.matchScoreOrVs.text = m.score.ifBlank { "VS" }
            if (m.homeLogo.isNotBlank()) cardVH.binding.matchHomeLogo.load(m.homeLogo) { size(64, 64) }
            else cardVH.binding.matchHomeLogo.setImageResource(R.drawable.ic_nav_sports)
            if (m.awayLogo.isNotBlank()) cardVH.binding.matchAwayLogo.load(m.awayLogo) { size(64, 64) }
            else cardVH.binding.matchAwayLogo.setImageResource(R.drawable.ic_nav_sports)
            if (m.broadcasters.isEmpty()) {
                cardVH.binding.matchBroadcasters.visibility = View.GONE
            } else {
                cardVH.binding.matchBroadcasters.visibility = View.VISIBLE
                val sb = android.text.SpannableStringBuilder()
                m.broadcasters.take(5).forEachIndexed { bi, bc ->
                    if (bi > 0) sb.append("  ")
                    val start = sb.length
                    sb.append("● ")
                    val dotColor = when {
                        "bein" in bc.label.lowercase() -> 0xFF7C3AED.toInt()
                        "espn" in bc.label.lowercase() -> 0xFFDC2626.toInt()
                        "varzesh" in bc.label.lowercase() -> 0xFF16A34A.toInt()
                        "irib" in bc.label.lowercase() || "tv3" in bc.label.lowercase() -> 0xFF0891B2.toInt()
                        "persiana" in bc.label.lowercase() -> 0xFF2563EB.toInt()
                        "nbc" in bc.label.lowercase() || "peacock" in bc.label.lowercase() -> 0xFF1D4ED8.toInt()
                        "trt" in bc.label.lowercase() -> 0xFFB91C1C.toInt()
                        else -> 0xFF3B82F6.toInt()
                    }
                    sb.setSpan(android.text.style.ForegroundColorSpan(dotColor), start, start + 1, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    sb.append(bc.label)
                }
                cardVH.binding.matchBroadcasters.text = sb
            }
            cardVH.binding.root.setOnClickListener { onClick(m) }
            cardVH.binding.root.setOnFocusChangeListener { v, hasFocus ->
                val sc = if (hasFocus) 1.04f else 1.0f
                v.animate().scaleX(sc).scaleY(sc).setDuration(120L).start()
                v.elevation = if (hasFocus) 8f else 0f
            }
        }

        class HeroVH(val binding: ItemSportsHeroCardBinding) : RecyclerView.ViewHolder(binding.root)
        class CardVH(val binding: ItemSportsMatchCardBinding) : RecyclerView.ViewHolder(binding.root)

        companion object {
            const val VIEW_TYPE_HERO = 0
            const val VIEW_TYPE_CARD = 1
        }
    }

    private class PpvEventAdapter(
        private val onClick: (PpvEvent) -> Unit
    ) : RecyclerView.Adapter<PpvEventAdapter.VH>() {

        private var items: List<PpvEvent> = emptyList()

        fun submit(newItems: List<PpvEvent>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            return VH(ItemPpvEventBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val ev = items[position]
            val ctx = holder.binding.root.context
            val isLive = ev.isLiveNow()
            holder.binding.eventTitle.text = ev.name
            holder.binding.eventCategory.text = ev.category
            holder.binding.eventLiveBadge.visibility = if (isLive) View.VISIBLE else View.GONE
            val metaParts = mutableListOf<String>()
            if (ev.sourceTag.isNotBlank()) metaParts.add(ev.sourceTag)
            else if (!isLive && ev.startsAt > 0L) {
                val timeStr = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date(ev.startsAt * 1000L))
                metaParts.add(ctx.getString(R.string.sport_upcoming, timeStr))
            } else if (ev.tag.isNotBlank()) metaParts.add(ev.tag)
            if (ev.viewers.isNotBlank() && ev.viewers != "0") {
                metaParts.add(ctx.getString(R.string.ppv_viewers, ev.viewers))
            }
            if (ev.substreams.isNotEmpty()) {
                metaParts.add(ctx.getString(R.string.servers_count, ev.substreams.size + 1))
            }
            holder.binding.eventMeta.text = metaParts.joinToString(" • ")

            if (ev.posterUrl.isNotBlank()) {
                holder.binding.eventPoster.load(ev.posterUrl) {
                    size(240, 140)
                }
            } else {
                holder.binding.eventPoster.setImageResource(R.drawable.ic_flag_sports)
            }
            holder.binding.root.setOnClickListener { onClick(ev) }
        }

        class VH(val binding: ItemPpvEventBinding) : RecyclerView.ViewHolder(binding.root)
    }

    companion object {
        private const val TAB_SCHEDULE = 0
        private const val TAB_EVENTS = 1
        private const val TAB_APARAT = 2
        private const val TAB_CHANNELS = 3
    }
}
