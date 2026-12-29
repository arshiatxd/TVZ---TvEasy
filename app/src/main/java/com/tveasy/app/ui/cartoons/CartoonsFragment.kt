package com.tveasy.app.ui.cartoons

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.tveasy.app.ui.common.TvEasyDropdown
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.data.KitsuAnimeClient
import com.tveasy.app.data.MovieLandApiClient
import com.tveasy.app.data.MovieLandSeason
import com.tveasy.app.data.PpvEvent
import com.tveasy.app.data.PpvStreamBucket
import com.tveasy.app.data.SweetFoxEmbedBuilder
import com.tveasy.app.data.SweetFoxItem
import com.tveasy.app.data.SweetFoxSeason
import com.tveasy.app.databinding.FragmentCartoonsBinding
import com.tveasy.app.databinding.ItemPpvEventBinding
import com.tveasy.app.databinding.ItemShelfPosterBinding
import com.tveasy.app.databinding.ItemShelfShowAllBinding
import com.tveasy.app.databinding.ItemSweetfoxBinding
import com.tveasy.app.model.Channel
import com.tveasy.app.ui.player.AudioRouteFixer
import com.tveasy.app.ui.player.PlayerActivity
import com.tveasy.app.ui.tv.ChannelRowAdapter
import com.tveasy.app.ui.web.WebPortalActivity
import com.tveasy.app.util.DeviceUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CartoonsFragment : Fragment() {

    private var _binding: FragmentCartoonsBinding? = null
    private val binding get() = _binding!!

    private lateinit var app: TvEasyApp
    private lateinit var liveAdapter: LiveCartoonAdapter
    private lateinit var channelAdapter: ChannelRowAdapter
    private lateinit var animAdapter: AnimAdapter

    private var activeSubTab = SUB_ALL
    private var animSubFilter = "all"
    private var animOriginFilter = "all"
    private var activeAnimeCategory = "ALL"
    private var activeSort = "popular"
    private var allLiveCartoons: List<PpvEvent> = emptyList()
    private var currentChannels: List<Channel> = emptyList()
    private var animItems: List<SweetFoxItem> = emptyList()
    private var iranianAnims: List<SweetFoxItem> = emptyList()
    private var dubbedCartoons: List<SweetFoxItem> = emptyList()
    private var animeItems: List<SweetFoxItem> = emptyList()
    private var animePopular: List<SweetFoxItem> = emptyList()
    private var animeTopRated: List<SweetFoxItem> = emptyList()
    private var animeAction: List<SweetFoxItem> = emptyList()
    private var animeAdventure: List<SweetFoxItem> = emptyList()
    private var animeComedy: List<SweetFoxItem> = emptyList()
    private var animeFantasy: List<SweetFoxItem> = emptyList()
    private var currentQuery: String = ""
    private var searchJob: Job? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCartoonsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        app = requireActivity().application as TvEasyApp

        val isTv = DeviceUtils.isTv(requireContext())
        val isLandscape = resources.configuration.screenWidthDp > resources.configuration.screenHeightDp
        if (isTv || isLandscape) {
            val padBot = (16 * resources.displayMetrics.density).toInt()
            binding.cartoonsShowcaseScroll.setPadding(0, 0, 0, padBot)
            binding.cartoonsLiveList.setPadding(0, 0, 0, padBot)
            binding.cartoonsChannelList.setPadding(0, 0, 0, padBot)
            binding.cartoonsAnimGrid.setPadding(0, 0, 0, padBot)
        }

        liveAdapter = LiveCartoonAdapter { ev -> openLiveCartoon(ev) }
        val liveLm = if (isTv || isLandscape) GridLayoutManager(requireContext(), 2) else LinearLayoutManager(requireContext())
        if (isTv || DeviceUtils.isLowRamModeActive(requireContext(), app.prefs)) {
            liveLm.isItemPrefetchEnabled = false
            binding.cartoonsLiveList.setItemViewCacheSize(2)
        }
        binding.cartoonsLiveList.layoutManager = liveLm
        binding.cartoonsLiveList.adapter = liveAdapter
        binding.cartoonsLiveList.itemAnimator = null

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
                    loadCartoonChannels()
                }
            }
        )
        val chLm = LinearLayoutManager(requireContext())
        if (isTv || DeviceUtils.isLowRamModeActive(requireContext(), app.prefs)) {
            chLm.isItemPrefetchEnabled = false
            binding.cartoonsChannelList.setItemViewCacheSize(2)
        }
        binding.cartoonsChannelList.layoutManager = chLm
        binding.cartoonsChannelList.adapter = channelAdapter
        binding.cartoonsChannelList.itemAnimator = null

        val cols = if (isTv || isLandscape) 5 else 2
        animAdapter = AnimAdapter(languageProvider = { app.prefs.language }) { item -> onAnimationSelected(item) }
        val animLm = GridLayoutManager(requireContext(), cols)
        if (isTv || DeviceUtils.isLowRamModeActive(requireContext(), app.prefs)) {
            animLm.isItemPrefetchEnabled = false
            binding.cartoonsAnimGrid.setItemViewCacheSize(2)
        }
        binding.cartoonsAnimGrid.layoutManager = animLm
        binding.cartoonsAnimGrid.adapter = animAdapter
        binding.cartoonsAnimGrid.itemAnimator = null

        binding.tabCartoonsAll.setOnClickListener { switchSubTab(SUB_ALL) }
        binding.tabCartoonsAnime.setOnClickListener { switchSubTab(SUB_ANIME) }
        binding.tabCartoonsAnimations.setOnClickListener { switchSubTab(SUB_ANIMATIONS) }
        binding.tabCartoonsChannels.setOnClickListener { switchSubTab(SUB_CHANNELS) }
        binding.tabCartoonsLive.setOnClickListener { switchSubTab(SUB_LIVE) }

        binding.btnRefreshCartoons.setOnClickListener {
            when (activeSubTab) {
                SUB_ALL -> { loadAnime(); loadAnimations(); loadCartoonChannels() }
                SUB_ANIME -> loadAnime()
                SUB_LIVE -> loadLiveCartoons()
                SUB_CHANNELS -> syncCartoonChannels()
                SUB_ANIMATIONS -> loadAnimations()
            }
        }
        binding.btnClearCartoonsSearch.setOnClickListener {
            binding.cartoonsSearchInput.setText("")
        }
        binding.cartoonsSearchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val q = s?.toString().orEmpty()
                binding.btnClearCartoonsSearch.visibility = if (q.isNotEmpty()) View.VISIBLE else View.GONE
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(220)
                    currentQuery = q.trim()
                    applyLiveFilter()
                    loadCartoonChannels()
                    if (activeSubTab == SUB_ANIMATIONS || activeSubTab == SUB_ALL) loadAnimations()
                    if (activeSubTab == SUB_ANIME || activeSubTab == SUB_ALL) loadAnime()
                }
            }
        })

        setupCartoonDropdowns()
        val legacyWv = AudioRouteFixer.detectWebViewMajorVersion(requireContext()) in 1..79
        switchSubTab(if (legacyWv) SUB_CHANNELS else SUB_ALL)

        viewLifecycleOwner.lifecycleScope.launch {
            app.repository.ensureStarterSeeded()
            loadCartoonChannels()
        }
        loadAnime()
        loadLiveCartoons()
        loadAnimations()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }

    private fun switchSubTab(tab: Int) {
        activeSubTab = tab
        binding.tabCartoonsAll.isSelected = tab == SUB_ALL
        binding.tabCartoonsAnime.isSelected = tab == SUB_ANIME
        binding.tabCartoonsLive.isSelected = tab == SUB_LIVE
        binding.tabCartoonsChannels.isSelected = tab == SUB_CHANNELS
        binding.tabCartoonsAnimations.isSelected = tab == SUB_ANIMATIONS
        binding.cartoonsLiveList.visibility = if (tab == SUB_LIVE) View.VISIBLE else View.GONE
        binding.cartoonsChannelList.visibility = if (tab == SUB_CHANNELS) View.VISIBLE else View.GONE
        val isMedia = tab == SUB_ALL || tab == SUB_ANIMATIONS || tab == SUB_ANIME
        binding.cartoonsFilterBar.visibility = if (isMedia) View.VISIBLE else View.GONE
        val useShowcase = currentQuery.isBlank() &&
            activeAnimeCategory == "ALL" && animSubFilter == "all" && animOriginFilter == "all" && isMedia
        binding.cartoonsShowcaseScroll.visibility = if (useShowcase) View.VISIBLE else View.GONE
        binding.cartoonsAnimGrid.visibility = if (!useShowcase && isMedia) View.VISIBLE else View.GONE
        if (tab == SUB_ALL || tab == SUB_ANIME) {
            if (animeItems.isEmpty()) loadAnime()
            if (tab == SUB_ALL && animItems.isEmpty()) loadAnimations()
            applyAnimeOrAnimGrid()
        } else if (tab == SUB_ANIMATIONS) {
            applyAnimFilter()
            if (useShowcase) renderCartoonShowcase()
        } else if (tab == SUB_CHANNELS && currentChannels.size <= 4) {
            syncCartoonChannels()
        }
        updateEmptyState()
    }

    private fun loadAnime() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.cartoonsProgress?.visibility = View.VISIBLE
            if (currentQuery.isNotBlank()) {
                val found = KitsuAnimeClient.search(app.network, currentQuery)
                if (_binding == null) return@launch
                binding.cartoonsProgress.visibility = View.INVISIBLE
                animeItems = found
                if (activeSubTab == SUB_ANIME) {
                    animAdapter.submit(sortCartoonItems(animeItems))
                    binding.cartoonsShowcaseScroll.visibility = View.GONE
                    binding.cartoonsAnimGrid.visibility = View.VISIBLE
                }
                updateEmptyState()
                return@launch
            }
            val animeResults = coroutineScope {
                val d1 = async { KitsuAnimeClient.fetchTrending(app.network, 14) }
                val d2 = async { KitsuAnimeClient.fetchTopAiring(app.network, 14) }
                val d3 = async { KitsuAnimeClient.fetchPopular(app.network, 14) }
                val d4 = async { KitsuAnimeClient.fetchTopRated(app.network, 14) }
                val d5 = async { KitsuAnimeClient.fetchByCategory(app.network, "action", 14) }
                val d6 = async { KitsuAnimeClient.fetchByCategory(app.network, "adventure", 14) }
                val d7 = async { KitsuAnimeClient.fetchByCategory(app.network, "comedy", 14) }
                val d8 = async { KitsuAnimeClient.fetchByCategory(app.network, "fantasy", 14) }
                listOf(d1.await(), d2.await(), d3.await(), d4.await(), d5.await(), d6.await(), d7.await(), d8.await())
            }
            if (_binding == null) return@launch
            binding.cartoonsProgress.visibility = View.INVISIBLE
            animeItems = (animeResults[0] + animeResults[1]).distinctBy { it.title.lowercase() }
            animePopular = animeResults[2]
            animeTopRated = animeResults[3]
            animeAction = animeResults[4]
            animeAdventure = animeResults[5]
            animeComedy = animeResults[6]
            animeFantasy = animeResults[7]
            if (activeSubTab == SUB_ALL || activeSubTab == SUB_ANIME) {
                val showSc = currentQuery.isBlank() && activeAnimeCategory == "ALL" && animSubFilter == "all" && animOriginFilter == "all" && animeItems.isNotEmpty()
                binding.cartoonsShowcaseScroll.visibility = if (showSc) View.VISIBLE else View.GONE
                binding.cartoonsAnimGrid.visibility = if (showSc) View.GONE else View.VISIBLE
                if (showSc) renderCartoonShowcase() else applyAnimeOrAnimGrid()
            }
            updateEmptyState()
        }
    }

    private fun sortCartoonItems(list: List<SweetFoxItem>): List<SweetFoxItem> = when (activeSort) {
        "newest" -> list.sortedByDescending { it.year.toIntOrNull() ?: 0 }
        "rating" -> list.sortedByDescending { it.rating.toDoubleOrNull() ?: 0.0 }
        else -> list
    }

    private fun updateCartoonDropdownLabels() {
        val b = _binding ?: return
        b.btnCartoonCategory.text = if (animSubFilter == "dubbed") {
            getString(R.string.media_dubbed)
        } else {
            getString(
                when (activeAnimeCategory) {
                    "action" -> R.string.anime_action
                    "adventure" -> R.string.anime_adventure
                    "comedy" -> R.string.anime_comedy
                    "fantasy" -> R.string.anime_fantasy
                    else -> R.string.media_all
                }
            )
        }
        b.btnCartoonCategory.isSelected = animSubFilter == "dubbed" || activeAnimeCategory != "ALL"

        b.btnCartoonSort.text = getString(
            when (activeSort) {
                "newest" -> R.string.sort_newest
                "rating" -> R.string.sort_rating
                else -> R.string.sort_popular
            }
        )
        b.btnCartoonSort.isSelected = activeSort != "popular"

        b.btnCartoonOrigin.text = getString(
            when (animOriginFilter) {
                "iranian" -> R.string.media_iranian
                "foreign" -> R.string.media_foreign
                else -> R.string.media_all
            }
        )
        b.btnCartoonOrigin.isSelected = animOriginFilter != "all"
    }

    private fun setupCartoonDropdowns() {
        updateCartoonDropdownLabels()

        binding.btnCartoonCategory.setOnClickListener { anchor ->
            val opts = listOf(
                Triple("ALL", "all", R.string.media_all),
                Triple("action", "all", R.string.anime_action),
                Triple("adventure", "all", R.string.anime_adventure),
                Triple("comedy", "all", R.string.anime_comedy),
                Triple("fantasy", "all", R.string.anime_fantasy),
                Triple("ALL", "dubbed", R.string.media_dubbed)
            )
            val selIdx = opts.indexOfFirst { (cat, sub, _) ->
                if (animSubFilter == "dubbed") sub == "dubbed" else (sub == "all" && cat == activeAnimeCategory)
            }
            TvEasyDropdown.show(anchor, opts.map { getString(it.third) }, selIdx) { idx ->
                val (cat, sub, _) = opts[idx]
                activeAnimeCategory = cat
                animSubFilter = sub
                updateCartoonDropdownLabels()
                applyAnimeOrAnimGrid()
            }
        }

        binding.btnCartoonSort.setOnClickListener { anchor ->
            val opts = listOf(
                "popular" to R.string.sort_popular,
                "newest" to R.string.sort_newest,
                "rating" to R.string.sort_rating
            )
            val selIdx = opts.indexOfFirst { it.first == activeSort }
            TvEasyDropdown.show(anchor, opts.map { getString(it.second) }, selIdx) { idx ->
                activeSort = opts[idx].first
                updateCartoonDropdownLabels()
                if (binding.cartoonsShowcaseScroll.visibility == View.VISIBLE) renderCartoonShowcase()
                else applyAnimeOrAnimGrid()
            }
        }

        binding.btnCartoonOrigin.setOnClickListener { anchor ->
            val opts = listOf(
                "all" to R.string.media_all,
                "iranian" to R.string.media_iranian,
                "foreign" to R.string.media_foreign
            )
            val selIdx = opts.indexOfFirst { it.first == animOriginFilter }
            TvEasyDropdown.show(anchor, opts.map { getString(it.second) }, selIdx) { idx ->
                animOriginFilter = opts[idx].first
                updateCartoonDropdownLabels()
                applyAnimeOrAnimGrid()
            }
        }
    }

    private fun applyAnimeOrAnimGrid() {
        val noFilter = currentQuery.isBlank() && activeAnimeCategory == "ALL" && animSubFilter == "all" && animOriginFilter == "all"
        if (noFilter && (activeSubTab == SUB_ALL || activeSubTab == SUB_ANIME || activeSubTab == SUB_ANIMATIONS)) {
            binding.cartoonsShowcaseScroll.visibility = View.VISIBLE
            binding.cartoonsAnimGrid.visibility = View.GONE
            renderCartoonShowcase()
            return
        }
        if (activeSubTab == SUB_ANIMATIONS) {
            applyAnimFilter()
            return
        }
        binding.cartoonsShowcaseScroll.visibility = View.GONE
        binding.cartoonsAnimGrid.visibility = View.VISIBLE
        val base = when {
            animSubFilter == "dubbed" -> (dubbedCartoons + animItems.filter { it.dubbed || it.bilingual })
            activeAnimeCategory == "action" -> animeAction
            activeAnimeCategory == "adventure" -> animeAdventure
            activeAnimeCategory == "comedy" -> animeComedy
            activeAnimeCategory == "fantasy" -> animeFantasy
            activeSubTab == SUB_ALL -> iranianAnims + dubbedCartoons + animeItems + animItems + animePopular
            else -> animeItems + animePopular + animeTopRated
        }
        val filtered = sortCartoonItems(base.filter {
            (animOriginFilter != "iranian" || it.isIranian) && (animOriginFilter != "foreign" || !it.isIranian)
        }.distinctBy { MovieLandApiClient.normalizeTitleKey(it.titleEn.ifBlank { it.title }) })
        animAdapter.submit(filtered)
        updateEmptyState()
    }

    private fun loadLiveCartoons() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.cartoonsProgress?.visibility = View.VISIBLE
            val res = app.ppvClient.fetchCartoonEvents()
            if (_binding == null) return@launch
            binding.cartoonsProgress.visibility = View.INVISIBLE
            res.onSuccess { list ->
                allLiveCartoons = list
                applyLiveFilter()
            }
            updateEmptyState()
        }
    }

    private fun applyLiveFilter() {
        val q = currentQuery.lowercase()
        val filtered = if (q.isBlank()) allLiveCartoons else allLiveCartoons.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q) || it.tag.lowercase().contains(q)
        }
        liveAdapter.submit(filtered)
        updateEmptyState()
    }

    private fun loadCartoonChannels() {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = app.repository.getKidsChannels(currentQuery)
            currentChannels = list
            if (_binding != null) {
                channelAdapter.submitList(list)
                updateEmptyState()
            }
        }
    }

    private fun syncCartoonChannels() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.cartoonsProgress?.visibility = View.VISIBLE
            app.repository.syncKidsChannels()
            if (_binding != null) binding.cartoonsProgress.visibility = View.INVISIBLE
            loadCartoonChannels()
        }
    }

    private fun loadAnimations() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.cartoonsProgress?.visibility = View.VISIBLE
            val q = currentQuery
            val (sfList, mlList, irTmdb, mlDubbed) = coroutineScope {
                val sfDef = async {
                    if (animOriginFilter == "iranian" || (q.isNotBlank() && MovieLandApiClient.hasPersian(q))) emptyList()
                    else if (q.isNotBlank()) app.sweetFoxClient.searchTitles(q, 1).getOrDefault(emptyList())
                        .filter { it.genreIds.contains(16) || it.genreIds.isEmpty() }
                    else app.sweetFoxClient.fetchCatalogPage("all", 16, 1).getOrDefault(emptyList())
                }
                val mlDef = async {
                    if (q.isNotBlank()) app.movieLandClient.searchTitles(q, 1).getOrDefault(emptyList())
                    else app.movieLandClient.fetchCatalog("all", 16, 1, 18, animOriginFilter).getOrDefault(emptyList())
                }
                val irDef = async {
                    if (q.isNotBlank()) emptyList()
                    else app.sweetFoxClient.fetchIranianAnimations().getOrDefault(emptyList())
                }
                val dubDef = async {
                    if (q.isNotBlank()) emptyList()
                    else app.movieLandClient.fetchDubbedCartoons(18).getOrDefault(emptyList())
                }
                listOf(sfDef.await(), mlDef.await(), irDef.await(), dubDef.await())
            }
            if (_binding == null) return@launch
            binding.cartoonsProgress.visibility = View.INVISIBLE
            animItems = app.sweetFoxClient.enrichBrokenPosters(MovieLandApiClient.mergeAndDedupeMedia(sfList, mlList), 24)
            if (q.isBlank()) {
                iranianAnims = app.sweetFoxClient.enrichBrokenPosters(irTmdb, 16)
                    .distinctBy { MovieLandApiClient.normalizeTitleKey(it.titleEn.ifBlank { it.title }) }
                    .let { list ->
                        val seenPosters = mutableSetOf<String>()
                        list.filter { item ->
                            val p = item.posterUrl.trim()
                            p.isBlank() || seenPosters.add(p)
                        }
                    }
                dubbedCartoons = app.sweetFoxClient.enrichBrokenPosters(mlDubbed, 20)
            }
            if (activeSubTab == SUB_ALL) {
                val showSc = currentQuery.isBlank() && activeAnimeCategory == "ALL" && animSubFilter == "all" && animOriginFilter == "all"
                if (showSc) renderCartoonShowcase() else applyAnimeOrAnimGrid()
            } else {
                applyAnimFilter()
            }
        }
    }

    private fun applyAnimFilter() {
        val src = if (animSubFilter == "dubbed") (dubbedCartoons + animItems) else (iranianAnims + animItems)
        val filtered = src.filter { item ->
            val subOk = when (animSubFilter) {
                "dubbed" -> item.dubbed || item.bilingual
                else -> true
            }
            val originOk = when (animOriginFilter) {
                "iranian" -> item.isIranian
                "foreign" -> !item.isIranian
                else -> true
            }
            subOk && originOk
        }.distinctBy { MovieLandApiClient.normalizeTitleKey(it.titleEn.ifBlank { it.title }) }
        animAdapter.submit(filtered)
        if (activeSubTab == SUB_ANIMATIONS) {
            val showSc = currentQuery.isBlank() && activeAnimeCategory == "ALL" && animSubFilter == "all" && animOriginFilter == "all" && filtered.isNotEmpty()
            binding.cartoonsShowcaseScroll.visibility = if (showSc) View.VISIBLE else View.GONE
            binding.cartoonsAnimGrid.visibility = if (showSc) View.GONE else View.VISIBLE
            if (showSc) renderCartoonShowcase()
        }
        updateEmptyState()
    }

    private fun renderCartoonShowcase() {
        val b = _binding ?: return
        val heroPool = when (activeSubTab) {
            SUB_ANIME -> animeItems
            SUB_ANIMATIONS -> iranianAnims + animItems
            else -> animeItems.take(3) + iranianAnims.take(1) + dubbedCartoons.take(2) + animItems
        }
        val hero = heroPool.firstOrNull { MovieLandApiClient.isReliablePosterUrl(it.backdropUrl.ifBlank { it.posterUrl }) }
            ?: heroPool.firstOrNull()
            ?: return
        b.cartoonsShowcaseHeroTitle.text = MovieLandApiClient.pickLocalizedTitle(hero, app.prefs.language)
        b.cartoonsShowcaseHeroMeta.text = listOf(hero.type, hero.year, if (hero.rating.isNotBlank()) "★ ${hero.rating}" else "")
            .filter { it.isNotBlank() }.joinToString(" • ")
        val heroImg = hero.backdropUrl.ifBlank { hero.posterUrl }
        if (heroImg.isNotBlank()) b.cartoonsShowcaseHeroImg.load(heroImg) { size(900, 420) }
        else b.cartoonsShowcaseHeroImg.setImageDrawable(null)
        b.btnCartoonsHeroWatch.setOnClickListener { onAnimationSelected(hero) }

        val container = b.cartoonsShelvesContainer
        container.removeAllViews()
        val half = (animeItems.size + 1) / 2
        val showGrid = { cat: String ->
            activeAnimeCategory = cat
            updateCartoonDropdownLabels()
            applyAnimeOrAnimGrid()
        }
        if (activeSubTab == SUB_ALL || activeSubTab == SUB_ANIMATIONS) {
            addCartoonShelf(container, getString(R.string.iranian_animations), sortCartoonItems(iranianAnims)) {
                animOriginFilter = "iranian"; updateCartoonDropdownLabels(); applyAnimeOrAnimGrid()
            }
            addCartoonShelf(container, getString(R.string.dubbed_cartoons), sortCartoonItems(dubbedCartoons.ifEmpty { animItems.filter { it.dubbed || it.bilingual } })) {
                animSubFilter = "dubbed"; updateCartoonDropdownLabels(); applyAnimeOrAnimGrid()
            }
        }
        if (activeSubTab == SUB_ALL || activeSubTab == SUB_ANIME) {
            addCartoonShelf(container, getString(R.string.kitsu_trending), sortCartoonItems(animeItems.take(half))) { showGrid("ALL") }
            addCartoonShelf(container, getString(R.string.kitsu_airing), sortCartoonItems(animeItems.drop(half))) { showGrid("ALL") }
            addCartoonShelf(container, getString(R.string.anime_popular), sortCartoonItems(animePopular.ifEmpty { animeItems })) { showGrid("ALL") }
            addCartoonShelf(container, getString(R.string.anime_top_rated), sortCartoonItems(animeTopRated.ifEmpty { animeItems.sortedByDescending { it.rating.toDoubleOrNull() ?: 0.0 } })) { showGrid("ALL") }
            addCartoonShelf(container, getString(R.string.anime_action), sortCartoonItems(animeAction)) { showGrid("action") }
            addCartoonShelf(container, getString(R.string.anime_adventure), sortCartoonItems(animeAdventure)) { showGrid("adventure") }
            addCartoonShelf(container, getString(R.string.anime_comedy), sortCartoonItems(animeComedy)) { showGrid("comedy") }
            addCartoonShelf(container, getString(R.string.anime_fantasy), sortCartoonItems(animeFantasy)) { showGrid("fantasy") }
        }
        addCartoonShelf(container, getString(R.string.featured_animations), sortCartoonItems(animItems)) { switchSubTab(SUB_ANIMATIONS) }
        if (activeSubTab == SUB_ANIME) {
            addCartoonShelf(container, getString(R.string.dubbed_cartoons), sortCartoonItems(dubbedCartoons.ifEmpty { animItems.filter { it.dubbed || it.bilingual } })) {
                animSubFilter = "dubbed"; updateCartoonDropdownLabels(); applyAnimeOrAnimGrid()
            }
        }
    }

    private fun addCartoonShelf(parent: LinearLayout, title: String, list: List<SweetFoxItem>, onSeeAll: () -> Unit) {
        if (list.isEmpty()) return
        val ctx = requireContext()
        val d = resources.displayMetrics.density
        val headerRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, (4 * d).toInt(), 0, (6 * d).toInt())
        }
        headerRow.addView(TextView(ctx).apply {
            text = title
            textSize = 15f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        val seeAllTop = TextView(ctx).apply {
            text = "${getString(R.string.show_all)} ›"
            textSize = 12f
            setTextColor(ContextCompat.getColor(ctx, R.color.accent_primary))
            setPadding((8 * d).toInt(), (4 * d).toInt(), (4 * d).toInt(), (4 * d).toInt())
            setOnClickListener { onSeeAll() }
        }
        headerRow.addView(seeAllTop)
        parent.addView(headerRow)

        val shelfAdapter = CartoonShelfAdapter(list.take(12), { app.prefs.language }, { onAnimationSelected(it) }, onSeeAll)
        parent.addView(RecyclerView(ctx).apply {
            layoutManager = LinearLayoutManager(ctx, LinearLayoutManager.HORIZONTAL, false)
            isNestedScrollingEnabled = false
            itemAnimator = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (14 * d).toInt() }
            adapter = shelfAdapter
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    val range = recyclerView.computeHorizontalScrollRange() - recyclerView.computeHorizontalScrollExtent()
                    if (range <= 24) return
                    val progress = (recyclerView.computeHorizontalScrollOffset().toFloat() / range.toFloat()).coerceIn(0f, 1f)
                    val k = ((progress - 0.6f) / 0.4f).coerceIn(0f, 1f)
                    seeAllTop.alpha = 1f - k
                    seeAllTop.translationX = k * 14f * d
                    shelfAdapter.updateEndCardAlpha(0.45f + 0.55f * k)
                }
            })
        })
    }

    private class CartoonShelfAdapter(
        private val items: List<SweetFoxItem>,
        private val languageProvider: () -> String,
        private val onClick: (SweetFoxItem) -> Unit,
        private val onShowAll: () -> Unit
    ) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        private var endAlpha = 0.45f
        private var lastEndView: View? = null
        fun updateEndCardAlpha(a: Float) {
            endAlpha = a
            lastEndView?.let {
                it.alpha = a
                val s = 0.92f + 0.08f * ((a - 0.45f) / 0.55f).coerceIn(0f, 1f)
                it.scaleX = s; it.scaleY = s
            }
        }
        override fun getItemViewType(position: Int) = if (position == items.size) 1 else 0
        override fun getItemCount() = items.size + 1
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inf = LayoutInflater.from(parent.context)
            return if (viewType == 1) ShowAllVH(ItemShelfShowAllBinding.inflate(inf, parent, false))
            else VH(ItemShelfPosterBinding.inflate(inf, parent, false))
        }
        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            if (holder is ShowAllVH) {
                lastEndView = holder.binding.root
                holder.binding.root.alpha = endAlpha
                holder.binding.root.setOnClickListener { onShowAll() }
                return
            }
            val vh = holder as VH
            val item = items[position]
            val displayTitle = MovieLandApiClient.pickLocalizedTitle(item, languageProvider())
            vh.binding.shelfTitle.text = displayTitle
            vh.binding.shelfPosterFallback.text = displayTitle
            vh.binding.shelfPosterFallback.visibility = View.VISIBLE
            vh.binding.shelfMeta.text = listOf(item.type, item.year).filter { it.isNotBlank() }.joinToString(" • ")
            if (item.rating.isNotBlank()) {
                vh.binding.shelfRating.visibility = View.VISIBLE
                vh.binding.shelfRating.text = "★ ${item.rating}"
            } else vh.binding.shelfRating.visibility = View.GONE
            vh.binding.shelfBadge.visibility = View.GONE
            if (item.posterUrl.isNotBlank()) {
                vh.binding.shelfPosterImg.load(item.posterUrl) {
                    size(232, 340)
                    listener(
                        onSuccess = { _, _ -> vh.binding.shelfPosterFallback.visibility = View.GONE },
                        onError = { _, _ -> vh.binding.shelfPosterFallback.visibility = View.VISIBLE }
                    )
                }
            } else {
                vh.binding.shelfPosterImg.setImageDrawable(null)
            }
            vh.binding.root.setOnClickListener { onClick(item) }
            vh.binding.root.setOnFocusChangeListener { v, hasFocus ->
                val scale = if (hasFocus) 1.06f else 1.0f
                v.animate().scaleX(scale).scaleY(scale).setDuration(130L).start()
                v.elevation = if (hasFocus) 10f else 0f
            }
        }
        class VH(val binding: ItemShelfPosterBinding) : RecyclerView.ViewHolder(binding.root)
        class ShowAllVH(val binding: ItemShelfShowAllBinding) : RecyclerView.ViewHolder(binding.root)
    }

    private fun updateEmptyState() {
        if (_binding == null) return
        val count = when (activeSubTab) {
            SUB_LIVE -> liveAdapter.itemCount
            SUB_CHANNELS -> channelAdapter.itemCount
            else -> if (binding.cartoonsShowcaseScroll.visibility == View.VISIBLE) {
                binding.cartoonsShelvesContainer.childCount
            } else {
                animAdapter.itemCount
            }
        }
        binding.cartoonsEmptyText.visibility =
            if (count == 0 && binding.cartoonsProgress.visibility != View.VISIBLE) View.VISIBLE else View.GONE
    }

    private fun openLiveCartoon(event: PpvEvent) {
        val altUrls = ArrayList<String>()
        val altLabels = ArrayList<String>()
        val primaryLabel = event.sourceTag.ifBlank { "Server 1 (JW)" }
        fun addClappr(url: String, baseLabel: String) {
            if (url.contains("streamer.st/embed/", ignoreCase = true) && !url.contains("#player=clappr", ignoreCase = true)) {
                altUrls.add("${url.substringBefore('#')}#player=clappr")
                altLabels.add("$baseLabel (Clappr)")
            }
        }
        addClappr(event.iframeUrl, primaryLabel)
        event.substreams.forEachIndexed { idx, sub ->
            val lbl = sub.label.ifBlank { "Server ${idx + 2}" }
            altUrls.add(sub.iframeUrl)
            altLabels.add(lbl)
            addClappr(sub.iframeUrl, lbl)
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

    private fun onAnimationSelected(item: SweetFoxItem) {
        val displayTitle = MovieLandApiClient.pickLocalizedTitle(item, app.prefs.language)
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.cartoonsProgress?.visibility = View.VISIBLE
            val (mlItem, sfItem) = coroutineScope {
                val mlDef = async {
                    if (!item.mlUid.isNullOrBlank() || !item.mlSlug.isNullOrBlank()) item
                    else runCatching {
                        app.movieLandClient.findMatch(item.titleEn.ifBlank { item.title }, item.titleFa, item.mediaType, item.year)
                    }.getOrNull()
                }
                val sfDef = async {
                    if (item.tmdbId != null && item.tmdbId > 0) item
                    else runCatching { app.sweetFoxClient.resolveTmdbMatch(item) }.getOrNull()
                }
                mlDef.await() to sfDef.await()
            }
            if (_binding == null || !isAdded) return@launch
            binding.cartoonsProgress.visibility = View.INVISIBLE

            val hasMl = mlItem != null && (!mlItem.mlUid.isNullOrBlank() || !mlItem.mlSlug.isNullOrBlank())
            val hasSf = sfItem?.tmdbId != null && sfItem.tmdbId > 0
            if (!hasMl && !hasSf) {
                val base = app.prefs.sweetfoxUrl.trimEnd('/')
                startActivity(
                    Intent(requireContext(), WebPortalActivity::class.java).apply {
                        putExtra(WebPortalActivity.EXTRA_TITLE, displayTitle)
                        putExtra(WebPortalActivity.EXTRA_URL, "$base/search/${Uri.encode(item.titleEn.ifBlank { item.title })}")
                        putExtra(WebPortalActivity.EXTRA_REFERER, app.prefs.sweetfoxUrl)
                    }
                )
                return@launch
            }

            data class Opt(val title: String, val sub: String, val isIran: Boolean)
            val opts = mutableListOf<Opt>()
            if (hasMl) opts.add(Opt(getString(R.string.server_iran_movieland) + " *", getString(R.string.server_iran_movieland_sub), true))
            if (hasSf) opts.add(Opt(getString(R.string.server_foreign_sweetfox), getString(R.string.server_foreign_sweetfox_sub), false))
            if (app.prefs.preferIranHalfPrice) opts.sortByDescending { it.isIran }

            val ctx = requireContext()
            val d = resources.displayMetrics.density
            val padH = (16 * d).toInt()
            val adapter = object : ArrayAdapter<Opt>(ctx, android.R.layout.simple_list_item_1, opts) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val opt = opts[position]
                    val row = LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        setPadding(padH, (12 * d).toInt(), padH, (12 * d).toInt())
                    }
                    if (opt.isIran) {
                        row.addView(ImageView(context).apply {
                            setImageResource(R.drawable.ic_flag_ir)
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            layoutParams = LinearLayout.LayoutParams((28 * d).toInt(), (18 * d).toInt()).apply { marginEnd = (12 * d).toInt() }
                        })
                    }
                    val col = LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    }
                    col.addView(TextView(context).apply {
                        text = opt.title; textSize = 14f; setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                    })
                    col.addView(TextView(context).apply {
                        text = opt.sub; textSize = 11.5f; setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    })
                    row.addView(col)
                    return row
                }
            }
            val note = TextView(ctx).apply {
                text = getString(R.string.iran_half_price_note); textSize = 11.5f
                setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
                setPadding(padH, (8 * d).toInt(), padH, (10 * d).toInt())
            }
            val dialog = AlertDialog.Builder(ctx)
                .setTitle("$displayTitle — ${getString(R.string.choose_movie_server)}")
                .setAdapter(adapter) { dlg, which ->
                    dlg.dismiss()
                    if (opts[which].isIran && mlItem != null) openMovieLand(displayTitle, mlItem, sfItem)
                    else if (sfItem?.tmdbId != null) openSweetFox(displayTitle, sfItem)
                }
                .setNegativeButton(R.string.cancel, null)
                .create()
            dialog.listView.addFooterView(note, null, false)
            dialog.show()
        }
    }

    private fun openMovieLand(displayTitle: String, mlItem: SweetFoxItem, fallbackSf: SweetFoxItem?) {
        if (mlItem.mediaType.equals("tv", true) && !mlItem.mlSlug.isNullOrBlank()) {
            viewLifecycleOwner.lifecycleScope.launch {
                val seasons = app.movieLandClient.fetchSeriesSeasons(mlItem.mlSlug).getOrNull().orEmpty()
                if (_binding == null || !isAdded) return@launch
                if (seasons.isEmpty()) { fallbackSf?.let { openSweetFox(displayTitle, it) }; return@launch }
                showMlSeasonPicker(displayTitle, seasons, fallbackSf)
            }
        } else if (!mlItem.mlUid.isNullOrBlank()) {
            viewLifecycleOwner.lifecycleScope.launch {
                val stream = app.movieLandClient.fetchMovieStream(mlItem.mlUid).getOrNull()
                if (_binding == null || !isAdded) return@launch
                if (stream == null || stream.url.isBlank()) { fallbackSf?.let { openSweetFox(displayTitle, it) }; return@launch }
                startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                    putExtra(PlayerActivity.EXTRA_DIRECT_URL, stream.url)
                    putExtra(PlayerActivity.EXTRA_DIRECT_TITLE, displayTitle)
                    putExtra(PlayerActivity.EXTRA_REFERER, stream.referer)
                    putExtra(PlayerActivity.EXTRA_USER_AGENT, app.prefs.customUserAgent)
                    putExtra(PlayerActivity.EXTRA_IS_VOD, true)
                })
            }
        }
    }

    private fun showMlSeasonPicker(title: String, seasons: List<MovieLandSeason>, fallbackSf: SweetFoxItem?) {
        if (seasons.size == 1) {
            showMlEpisodePicker(title, seasons.first(), fallbackSf); return
        }
        val labels = seasons.map { "${getString(R.string.season_number, it.seasonNumber)} (${getString(R.string.episodes_count, it.episodeCount)})" }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("$title — ${getString(R.string.select_season)}")
            .setItems(labels) { d, w -> d.dismiss(); showMlEpisodePicker(title, seasons[w], fallbackSf) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showMlEpisodePicker(title: String, season: MovieLandSeason, fallbackSf: SweetFoxItem?) {
        val labels = season.episodes.map { getString(R.string.episode_number, it.number) }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("$title — S${season.seasonNumber}")
            .setItems(labels) { d, w ->
                d.dismiss()
                val ep = season.episodes[w]
                viewLifecycleOwner.lifecycleScope.launch {
                    val st = app.movieLandClient.fetchEpisodeStream(ep.uid).getOrNull()
                    if (_binding == null || !isAdded) return@launch
                    if (st == null || st.url.isBlank()) { fallbackSf?.let { openSweetFox(title, it) }; return@launch }
                    startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                        putExtra(PlayerActivity.EXTRA_DIRECT_URL, st.url)
                        putExtra(PlayerActivity.EXTRA_DIRECT_TITLE, "$title (S${season.seasonNumber} E${ep.number})")
                        putExtra(PlayerActivity.EXTRA_REFERER, st.referer)
                        putExtra(PlayerActivity.EXTRA_USER_AGENT, app.prefs.customUserAgent)
                        putExtra(PlayerActivity.EXTRA_IS_VOD, true)
                    })
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openSweetFox(title: String, sfItem: SweetFoxItem) {
        val id = sfItem.tmdbId ?: return
        if (sfItem.mediaType.equals("tv", true)) {
            viewLifecycleOwner.lifecycleScope.launch {
                val seasons = app.sweetFoxClient.fetchTvSeasons(id).getOrNull().orEmpty()
                    .ifEmpty { listOf(SweetFoxSeason(1, 20, getString(R.string.season_number, 1))) }
                if (_binding == null || !isAdded) return@launch
                val s = seasons.first()
                launchSweetFoxEmbed("$title (S${s.seasonNumber} E1)", "tv", id, s.seasonNumber, 1)
            }
        } else {
            launchSweetFoxEmbed(title, "movie", id, 1, 1)
        }
    }

    private fun launchSweetFoxEmbed(title: String, type: String, tmdbId: Int, s: Int, e: Int) {
        val legacyWv = AudioRouteFixer.detectWebViewMajorVersion(requireContext()) in 1..79
        val srvs = SweetFoxEmbedBuilder.buildServers(type, tmdbId, s, e, forLegacyWebView = legacyWv)
        if (srvs.isEmpty()) return
        startActivity(Intent(requireContext(), WebPortalActivity::class.java).apply {
            putExtra(WebPortalActivity.EXTRA_TITLE, title)
            putExtra(WebPortalActivity.EXTRA_URL, srvs.first().url)
            putExtra(WebPortalActivity.EXTRA_REFERER, app.prefs.sweetfoxUrl)
            putExtra(WebPortalActivity.EXTRA_WRAP_IN_IFRAME, true)
            putExtra(WebPortalActivity.EXTRA_IS_VOD, true)
            putStringArrayListExtra(WebPortalActivity.EXTRA_ALT_URLS, ArrayList(srvs.drop(1).map { it.url }))
            putStringArrayListExtra(WebPortalActivity.EXTRA_ALT_LABELS, ArrayList(srvs.drop(1).map { it.label }))
        })
    }

    private class LiveCartoonAdapter(private val onClick: (PpvEvent) -> Unit) :
        RecyclerView.Adapter<LiveCartoonAdapter.VH>() {
        private var items: List<PpvEvent> = emptyList()
        fun submit(newItems: List<PpvEvent>) { items = newItems; notifyDataSetChanged() }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(ItemPpvEventBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        override fun getItemCount() = items.size
        override fun onBindViewHolder(holder: VH, position: Int) {
            val ev = items[position]
            val ctx = holder.binding.root.context
            holder.binding.eventTitle.text = ev.name
            holder.binding.eventCategory.text = ctx.getString(R.string.nav_cartoons)
            holder.binding.eventLiveBadge.visibility = if (ev.isLiveNow()) View.VISIBLE else View.GONE
            holder.binding.eventMeta.text = listOf(ev.sourceTag, if (ev.viewers.isNotBlank() && ev.viewers != "0") ctx.getString(R.string.ppv_viewers, ev.viewers) else "")
                .filter { it.isNotBlank() }.joinToString(" • ")
            if (ev.posterUrl.isNotBlank()) holder.binding.eventPoster.load(ev.posterUrl) { size(240, 140) }
            else holder.binding.eventPoster.setImageResource(R.drawable.ic_nav_cartoons)
            holder.binding.root.setOnClickListener { onClick(ev) }
        }
        class VH(val binding: ItemPpvEventBinding) : RecyclerView.ViewHolder(binding.root)
    }

    private class AnimAdapter(
        private val languageProvider: () -> String,
        private val onClick: (SweetFoxItem) -> Unit
    ) : RecyclerView.Adapter<AnimAdapter.VH>() {
        private var items: List<SweetFoxItem> = emptyList()
        fun submit(newItems: List<SweetFoxItem>) { items = newItems; notifyDataSetChanged() }
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            VH(ItemSweetfoxBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        override fun getItemCount() = items.size
        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val ctx = holder.binding.root.context
            val displayTitle = MovieLandApiClient.pickLocalizedTitle(item, languageProvider())
            holder.binding.movieTitle.text = displayTitle
            holder.binding.moviePosterFallback.text = displayTitle
            holder.binding.moviePosterFallback.visibility = View.VISIBLE
            holder.binding.movieMeta.text = listOf(item.type, item.year, if (item.rating.isNotBlank()) "★ ${item.rating}" else "")
                .filter { it.isNotBlank() }.joinToString(" • ")
            val badge = when {
                item.bilingual -> ctx.getString(R.string.badge_dual)
                item.dubbed -> ctx.getString(R.string.badge_dub)
                item.isIranian -> ctx.getString(R.string.badge_ir)
                else -> ""
            }
            holder.binding.movieBadge.visibility = if (badge.isNotBlank()) View.VISIBLE else View.GONE
            holder.binding.movieBadge.text = badge
            if (item.posterUrl.isNotBlank()) {
                holder.binding.moviePoster.load(item.posterUrl) {
                    size(220, 320)
                    listener(
                        onSuccess = { _, _ -> holder.binding.moviePosterFallback.visibility = View.GONE },
                        onError = { _, _ -> holder.binding.moviePosterFallback.visibility = View.VISIBLE }
                    )
                }
            } else {
                holder.binding.moviePoster.setImageDrawable(null)
            }
            holder.binding.root.setOnClickListener { onClick(item) }
        }
        class VH(val binding: ItemSweetfoxBinding) : RecyclerView.ViewHolder(binding.root)
    }

    companion object {
        private const val SUB_LIVE = 0
        private const val SUB_CHANNELS = 1
        private const val SUB_ANIMATIONS = 2
        private const val SUB_ANIME = 3
        private const val SUB_ALL = 4
    }
}
