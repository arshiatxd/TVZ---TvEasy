package com.tveasy.app.ui.sports

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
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
import com.tveasy.app.databinding.ItemSportsMatchCardBinding
import com.tveasy.app.model.Channel
import com.tveasy.app.model.CountryCatalog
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

    private var activeTab = TAB_SCHEDULE
    private var showingPpvEvents = false
    private var allPpvEvents: List<PpvEvent> = emptyList()
    private var filteredPpvEvents: List<PpvEvent> = emptyList()
    private var scheduledMatches: List<ScheduledMatch> = emptyList()
    private var aparatItems: List<AparatLiveItem> = emptyList()
    private var currentChannels: List<Channel> = emptyList()
    private var currentQuery: String = ""
    private var activeSportFilter: String = "ALL"
    private var liveOnly: Boolean = false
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

        ppvAdapter = PpvEventAdapter { event -> openPpvEvent(event) }
        matchAdapter = ScheduledMatchAdapter { match -> openScheduledMatch(match) }
        val ppvLm = if (isTv || isLandscape) GridLayoutManager(requireContext(), 2) else LinearLayoutManager(requireContext())
        if (isTv || DeviceUtils.isLowRamModeActive(requireContext(), app.prefs)) {
            ppvLm.isItemPrefetchEnabled = false
            binding.ppvList.setItemViewCacheSize(2)
        }
        binding.ppvList.layoutManager = ppvLm
        binding.ppvList.adapter = ppvAdapter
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
        val sportsLm = LinearLayoutManager(requireContext())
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
            binding.sportsSearchInput.requestFocus()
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
                    applyPpvFilter()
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
            liveOnly = false
            activeSportFilter = "ALL"
            renderSportFilterChips()
            switchSportTab(TAB_SCHEDULE)
        }

        val legacyWv = AudioRouteFixer.detectWebViewMajorVersion(requireContext()) in 1..79
        renderSportFilterChips()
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

    private fun switchSportTab(tab: Int) {
        activeTab = tab
        showingPpvEvents = tab == TAB_EVENTS
        binding.tabSportSchedule.isSelected = tab == TAB_SCHEDULE
        binding.tabPpvEvents.isSelected = tab == TAB_EVENTS
        binding.tabSportAparat.isSelected = tab == TAB_APARAT
        binding.tabSportsChannels.isSelected = tab == TAB_CHANNELS
        binding.ppvList.visibility = if (tab != TAB_CHANNELS) View.VISIBLE else View.GONE
        binding.sportsList.visibility = if (tab == TAB_CHANNELS) View.VISIBLE else View.GONE
        binding.sportsHeroCard.visibility = if (tab == TAB_SCHEDULE && scheduledMatches.isNotEmpty()) View.VISIBLE else View.GONE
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
                if (app.repository.isSyncStale(CountryCatalog.CODE_SPORTS)) syncSportsChannels()
            }
        }
        updateEmptyState()
    }

    private fun loadSchedule() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.sportsProgress?.visibility = View.VISIBLE
            val list = SportsScheduleClient.fetchSchedule(app.network)
            if (_binding == null) return@launch
            binding.sportsProgress.visibility = View.INVISIBLE
            scheduledMatches = list
            if (activeTab == TAB_SCHEDULE) applyScheduleFilter()
        }
    }

    private fun applyScheduleFilter() {
        val q = currentQuery.lowercase()
        val list = scheduledMatches.filter { m ->
            (!liveOnly || m.status == "LIVE") &&
                matchesSportFilter("${m.league} ${m.sport} ${m.title}") &&
                (q.isBlank() || m.title.lowercase().contains(q) || m.league.lowercase().contains(q))
        }
        matchAdapter.submit(list)
        val heroMatch = list.firstOrNull()
        updateSportsHero(heroMatch)
        if (_binding != null) {
            val isEmpty = list.isEmpty() && binding.sportsProgress.visibility != View.VISIBLE
            binding.sportsEmptyWrap.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.sportsEmptyText.setText(if (liveOnly) R.string.sports_no_live_title else R.string.ppv_empty)
            binding.btnSportsShowAll.visibility = if (isEmpty && liveOnly) View.VISIBLE else View.GONE
        }
    }

    private fun updateSportsHero(match: ScheduledMatch?) {
        val b = _binding ?: return
        if (match == null || activeTab != TAB_SCHEDULE || currentQuery.isNotBlank()) {
            b.sportsHeroCard.visibility = View.GONE
            return
        }
        b.sportsHeroCard.visibility = View.VISIBLE
        b.sportsHeroLeague.text = match.league
        b.sportsHeroStatus.text = if (match.status == "LIVE") getString(R.string.sport_live_only) else match.dateIso.take(16).replace("T", " ")
        val home = match.homeTeam.ifBlank { match.title.substringBefore(" vs ").trim() }
        val away = match.awayTeam.ifBlank { match.title.substringAfter(" vs ", "").trim() }
        b.sportsHeroHomeName.text = home
        b.sportsHeroAwayName.text = away
        b.sportsHeroScoreVs.text = match.score.ifBlank { "VS" }
        if (match.homeLogo.isNotBlank()) b.sportsHeroHomeLogo.load(match.homeLogo) { size(96, 96) }
        else b.sportsHeroHomeLogo.setImageResource(R.drawable.ic_nav_sports)
        if (match.awayLogo.isNotBlank()) b.sportsHeroAwayLogo.load(match.awayLogo) { size(96, 96) }
        else b.sportsHeroAwayLogo.setImageResource(R.drawable.ic_nav_sports)
        b.sportsHeroBroadcasters.text = match.broadcasters.joinToString(" • ") { it.label }
        b.btnSportsHeroWatch.setOnClickListener { openScheduledMatch(match) }
    }

    private fun openScheduledMatch(match: ScheduledMatch) {
        val firstBc = match.broadcasters.firstOrNull()?.query.orEmpty()
        val chMatch = currentChannels.firstOrNull { ch ->
            firstBc.isNotBlank() && ch.name.contains(firstBc.substringBefore(" "), ignoreCase = true)
        } ?: currentChannels.firstOrNull()
        if (chMatch != null) {
            startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                putExtra(PlayerActivity.EXTRA_CHANNEL_ID, chMatch.id)
                putStringArrayListExtra(PlayerActivity.EXTRA_CHANNEL_IDS, ArrayList(currentChannels.take(250).map { it.id }))
            })
        } else {
            switchSportTab(TAB_CHANNELS)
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
        if (_binding != null) {
            binding.sportsEmptyWrap.visibility = View.GONE
        }
    }

    private fun renderSportFilterChips() {
        val container = _binding?.sportFilterChips ?: return
        container.removeAllViews()
        val ctx = requireContext()
        val density = resources.displayMetrics.density
        val marginEnd = (6 * density).toInt()
        val padH = (12 * density).toInt()

        val filters = listOf(
            "ALL" to R.string.sport_all,
            "FOOTBALL" to R.string.sport_football,
            "BASKETBALL" to R.string.sport_basketball,
            "UFC" to R.string.sport_ufc,
            "WRESTLING" to R.string.sport_wrestling,
            "TENNIS" to R.string.sport_tennis,
            "MOTORSPORT" to R.string.sport_motorsport,
            "OTHER" to R.string.sport_hockey
        )

        val liveCount = if (showingPpvEvents) allPpvEvents.count { it.isLiveNow() } else currentChannels.size
        val liveBtn = AppCompatButton(ctx).apply {
            text = if (liveCount > 0) "${getString(R.string.sport_live_only)} ($liveCount)" else getString(R.string.sport_live_only)
            isAllCaps = false
            textSize = 11.5f
            isSelected = liveOnly
            setTextColor(if (liveOnly) 0xFFFFFFFF.toInt() else ContextCompat.getColor(ctx, R.color.text_primary))
            setBackgroundResource(if (liveOnly) R.drawable.bg_live_pill else R.drawable.bg_focusable_chip)
            setPadding(padH, 0, padH, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                (32 * density).toInt()
            ).apply { setMargins(0, 0, marginEnd, 0) }
            setOnClickListener {
                liveOnly = !liveOnly
                renderSportFilterChips()
                when (activeTab) {
                    TAB_SCHEDULE -> applyScheduleFilter()
                    TAB_EVENTS -> applyPpvFilter()
                    else -> loadChannels()
                }
            }
        }
        container.addView(liveBtn)

        filters.forEach { (key, labelRes) ->
            val btn = AppCompatButton(ctx).apply {
                text = getString(labelRes)
                isAllCaps = false
                textSize = 11.5f
                isSelected = activeSportFilter == key
                setTextColor(ContextCompat.getColorStateList(ctx, R.color.focus_button_text))
                setBackgroundResource(R.drawable.bg_focusable_chip)
                setPadding(padH, 0, padH, 0)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    (32 * density).toInt()
                ).apply { setMargins(0, 0, marginEnd, 0) }
                setOnClickListener {
                    activeSportFilter = key
                    renderSportFilterChips()
                    applyPpvFilter()
                    loadChannels()
                }
            }
            container.addView(btn)
        }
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
        filteredPpvEvents = allPpvEvents.filter { ev ->
            val liveOk = !liveOnly || ev.isLiveNow(nowSec)
            val sportOk = matchesSportFilter("${ev.category} ${ev.name} ${ev.tag}")
            val queryOk = q.isBlank() ||
                ev.name.lowercase().contains(q) ||
                ev.category.lowercase().contains(q) ||
                ev.tag.lowercase().contains(q) ||
                ev.sourceTag.lowercase().contains(q)
            liveOk && sportOk && queryOk
        }
        ppvAdapter.submit(filteredPpvEvents)
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (_binding == null) return
        val isEmpty = when (activeTab) {
            TAB_SCHEDULE -> matchAdapter.itemCount == 0
            TAB_EVENTS -> filteredPpvEvents.isEmpty()
            TAB_APARAT -> false
            else -> currentChannels.isEmpty()
        }
        binding.sportsEmptyWrap.visibility = if (isEmpty && binding.sportsProgress.visibility != View.VISIBLE) {
            View.VISIBLE
        } else {
            View.GONE
        }
        binding.btnSportsShowAll.visibility = if (isEmpty && liveOnly && activeTab == TAB_SCHEDULE) View.VISIBLE else View.GONE
        val msg = when {
            activeTab == TAB_SCHEDULE && liveOnly -> R.string.sports_no_live_title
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
                renderSportFilterChips()
                applyPpvFilter()
            }
            updateEmptyState()
        }
    }

    private fun loadChannels() {
        viewLifecycleOwner.lifecycleScope.launch {
            val rawList = app.repository.getSportsChannels(currentQuery)
            val list = if (activeSportFilter == "ALL") rawList else rawList.filter { matchesSportFilter(it.name) }
            currentChannels = list
            if (_binding != null) {
                channelAdapter.submitList(list)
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
            // Schedule item — open matching sports TV channel or switch to Sports TV tab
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

        // First add Clappr fallback for primary streamer.st URL
        addClapprVariant(event.iframeUrl, primaryLabel)

        // Then add substreams + their Clappr variants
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
    ) : RecyclerView.Adapter<ScheduledMatchAdapter.VH>() {
        private var items: List<ScheduledMatch> = emptyList()
        fun submit(newItems: List<ScheduledMatch>) { items = newItems; notifyDataSetChanged() }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(ItemSportsMatchCardBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        override fun getItemCount() = items.size
        override fun onBindViewHolder(holder: VH, position: Int) {
            val m = items[position]
            val ctx = holder.binding.root.context
            holder.binding.matchLeague.text = m.league
            val isLive = m.status == "LIVE"
            holder.binding.matchStatusBadge.text = if (isLive) ctx.getString(R.string.sport_live_only) else m.dateIso.take(16).replace("T", " ")
            holder.binding.matchStatusBadge.setBackgroundResource(if (isLive) R.drawable.bg_live_pill else R.drawable.bg_pill_subtle)
            holder.binding.matchStatusBadge.setTextColor(if (isLive) 0xFFFFFFFF.toInt() else ContextCompat.getColor(ctx, R.color.text_primary))
            val home = m.homeTeam.ifBlank { m.title.substringBefore(" vs ").trim() }
            val away = m.awayTeam.ifBlank { m.title.substringAfter(" vs ", "").trim() }
            holder.binding.matchHomeName.text = home
            holder.binding.matchAwayName.text = away
            holder.binding.matchScoreOrVs.text = m.score.ifBlank { "VS" }
            if (m.homeLogo.isNotBlank()) holder.binding.matchHomeLogo.load(m.homeLogo) { size(64, 64) }
            else holder.binding.matchHomeLogo.setImageResource(R.drawable.ic_nav_sports)
            if (m.awayLogo.isNotBlank()) holder.binding.matchAwayLogo.load(m.awayLogo) { size(64, 64) }
            else holder.binding.matchAwayLogo.setImageResource(R.drawable.ic_nav_sports)
            holder.binding.matchBroadcasters.text = m.broadcasters.joinToString(" • ") { "📺 ${it.label}" }
            holder.binding.root.setOnClickListener { onClick(m) }
        }
        class VH(val binding: ItemSportsMatchCardBinding) : RecyclerView.ViewHolder(binding.root)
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
