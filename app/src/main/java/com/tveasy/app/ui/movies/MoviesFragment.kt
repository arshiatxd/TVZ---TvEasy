package com.tveasy.app.ui.movies

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.data.MovieDownloadManager
import com.tveasy.app.data.MovieLandApiClient
import com.tveasy.app.data.MovieLandSeason
import com.tveasy.app.data.SweetFoxApiClient
import com.tveasy.app.data.SweetFoxEmbedBuilder
import com.tveasy.app.data.SweetFoxItem
import com.tveasy.app.data.SweetFoxSeason
import com.tveasy.app.databinding.FragmentMoviesBinding
import com.tveasy.app.databinding.ItemPortalBookmarkBinding
import com.tveasy.app.databinding.ItemShelfPosterBinding
import com.tveasy.app.databinding.ItemShelfShowAllBinding
import com.tveasy.app.databinding.ItemSweetfoxBinding
import com.tveasy.app.model.WebPortalBookmark
import com.tveasy.app.ui.player.AudioRouteFixer
import com.tveasy.app.ui.player.PlayerActivity
import com.tveasy.app.ui.web.WebPortalActivity
import com.tveasy.app.util.DeviceUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class MoviesFragment : Fragment() {

    private var _binding: FragmentMoviesBinding? = null
    private val binding get() = _binding!!
    private lateinit var app: TvEasyApp
    private lateinit var sweetFoxAdapter: SweetFoxAdapter
    private lateinit var bookmarkAdapter: BookmarkAdapter

    private var trendingItems: List<SweetFoxItem> = emptyList()
    private var displayedItems: MutableList<SweetFoxItem> = mutableListOf()
    private var currentQuery: String = ""
    private var activeMediaFilter: String = "all"
    private var activeOriginFilter: String = "all"
    private var activeGenreId: Int? = null
    private var activeSort: String = "popular"
    private var currentPage: Int = 1
    private var isLoadingPage: Boolean = false
    private var hasMorePages: Boolean = true
    private var searchJob: Job? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMoviesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        app = requireActivity().application as TvEasyApp

        binding.btnOpenSweetfox.setOnClickListener {
            openPortal(getString(R.string.sweetfox_title), app.prefs.sweetfoxUrl, wrapInIframe = false)
        }
        binding.btnMovieDownloads.setOnClickListener { showDownloadsDialog() }
        binding.btnEditSweetfox.setOnClickListener { showEditSweetfoxDialog() }
        binding.btnAddPortal.setOnClickListener { showAddBookmarkDialog() }

        binding.btnSearchSweetfoxWeb.setOnClickListener {
            executeLiveSearch(binding.sweetfoxSearchInput.text?.toString().orEmpty().trim(), openWebOnEmpty = true)
        }
        binding.btnClearSweetfoxSearch.setOnClickListener {
            binding.sweetfoxSearchInput.setText("")
        }
        binding.sweetfoxSearchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                executeLiveSearch(binding.sweetfoxSearchInput.text?.toString().orEmpty().trim(), openWebOnEmpty = true)
                true
            } else {
                false
            }
        }
        binding.sweetfoxSearchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                currentQuery = s?.toString().orEmpty().trim()
                binding.btnClearSweetfoxSearch.visibility = if (currentQuery.isNotEmpty()) View.VISIBLE else View.GONE
                searchJob?.cancel()
                if (currentQuery.isBlank()) {
                    loadCatalogPage(reset = true)
                    return
                }
                if (currentQuery.length >= 2) {
                    searchJob = viewLifecycleOwner.lifecycleScope.launch {
                        delay(400)
                        executeLiveSearch(currentQuery, openWebOnEmpty = false, reset = true)
                    }
                } else {
                    applyLocalFallbackFilter()
                }
            }
        })

        val isTv = DeviceUtils.isTv(requireContext())
        val isLandscape = resources.configuration.screenWidthDp > resources.configuration.screenHeightDp
        val cols = if (isTv || isLandscape) 5 else 2

        sweetFoxAdapter = SweetFoxAdapter(
            languageProvider = { app.prefs.language },
            onClick = { item -> onItemSelected(item, autoDownload = false) },
            onLongClick = { item -> showMovieActionsDialog(item) }
        )
        val sfLm = GridLayoutManager(requireContext(), cols)
        if (isTv || DeviceUtils.isLowRamModeActive(requireContext(), app.prefs)) {
            sfLm.isItemPrefetchEnabled = false
            binding.sweetfoxGrid.setItemViewCacheSize(2)
        }
        binding.sweetfoxGrid.layoutManager = sfLm
        binding.sweetfoxGrid.adapter = sweetFoxAdapter
        binding.sweetfoxGrid.itemAnimator = null
        binding.sweetfoxGrid.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0 || isLoadingPage || !hasMorePages) return
                val total = sfLm.itemCount
                val lastVisible = sfLm.findLastVisibleItemPosition()
                if (total > 0 && lastVisible >= total - 6) {
                    if (currentQuery.isNotBlank()) {
                        executeLiveSearch(currentQuery, openWebOnEmpty = false, reset = false)
                    } else {
                        loadCatalogPage(reset = false)
                    }
                }
            }
        })

        setupFilterDropdowns()

        bookmarkAdapter = BookmarkAdapter(
            onClick = { bm -> openPortal(bm.name, bm.url, wrapInIframe = false) },
            onDelete = { bm ->
                app.repository.deleteWebBookmark(bm.id)
                loadBookmarks()
            }
        )
        binding.bookmarksList.layoutManager = LinearLayoutManager(requireContext())
        binding.bookmarksList.adapter = bookmarkAdapter

        loadBookmarks()
        loadCatalogPage(reset = true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }

    private fun showMovieActionsDialog(item: SweetFoxItem) {
        val displayTitle = MovieLandApiClient.pickLocalizedTitle(item, app.prefs.language)
        val options = arrayOf(
            getString(R.string.movie_action_watch),
            getString(R.string.movie_action_download)
        )
        AlertDialog.Builder(requireContext(), R.style.ThemeOverlay_TvEasy_GlassDialog)
            .setTitle(displayTitle)
            .setItems(options) { dialog, which ->
                dialog.dismiss()
                onItemSelected(item, autoDownload = which == 1)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showDownloadsDialog() {
        val ctx = requireContext()
        val items = MovieDownloadManager.listDownloadedMovies(ctx)
        if (items.isEmpty()) {
            AlertDialog.Builder(ctx, R.style.ThemeOverlay_TvEasy_GlassDialog)
                .setTitle(R.string.downloads_title)
                .setMessage(R.string.downloads_empty)
                .setPositiveButton(R.string.done, null)
                .show()
            return
        }
        val labels = items.map { movie ->
            val mb = String.format(Locale.US, "%.1f MB", movie.sizeBytes / (1024.0 * 1024.0))
            "${movie.name} ($mb)"
        }.toTypedArray()

        AlertDialog.Builder(ctx, R.style.ThemeOverlay_TvEasy_GlassDialog)
            .setTitle(R.string.downloads_title)
            .setItems(labels) { dialog, which ->
                dialog.dismiss()
                val chosen = items[which]
                val actions = arrayOf(getString(R.string.play_offline), getString(R.string.delete))
                AlertDialog.Builder(ctx, R.style.ThemeOverlay_TvEasy_GlassDialog)
                    .setTitle(chosen.name)
                    .setItems(actions) { d2, aIdx ->
                        d2.dismiss()
                        if (aIdx == 0) {
                            startActivity(
                                Intent(ctx, PlayerActivity::class.java).apply {
                                    putExtra(PlayerActivity.EXTRA_DIRECT_URL, chosen.uriString)
                                    putExtra(PlayerActivity.EXTRA_DIRECT_TITLE, chosen.name)
                                    putExtra(PlayerActivity.EXTRA_IS_VOD, true)
                                }
                            )
                        } else {
                            MovieDownloadManager.deleteDownloadedMovie(ctx, chosen)
                        }
                    }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
            .setNegativeButton(R.string.done, null)
            .show()
    }

    private fun onItemSelected(item: SweetFoxItem, autoDownload: Boolean) {
        val displayTitle = MovieLandApiClient.pickLocalizedTitle(item, app.prefs.language)
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.moviesProgress?.visibility = View.VISIBLE
            val (mlItem, sfItem) = coroutineScope {
                val mlDef = async {
                    if (!item.mlUid.isNullOrBlank() || !item.mlSlug.isNullOrBlank()) {
                        item
                    } else {
                        runCatching {
                            app.movieLandClient.findMatch(
                                titleEn = item.titleEn.ifBlank { item.title },
                                titleFa = item.titleFa,
                                mediaType = item.mediaType,
                                year = item.year
                            )
                        }.getOrNull()
                    }
                }
                val sfDef = async {
                    if (item.tmdbId != null && item.tmdbId > 0) {
                        item
                    } else {
                        runCatching { app.sweetFoxClient.resolveTmdbMatch(item) }.getOrNull()
                    }
                }
                mlDef.await() to sfDef.await()
            }
            if (_binding == null || !isAdded) return@launch
            binding.moviesProgress.visibility = View.INVISIBLE

            val hasMl = mlItem != null && (!mlItem.mlUid.isNullOrBlank() || !mlItem.mlSlug.isNullOrBlank())
            val hasSf = sfItem?.tmdbId != null && sfItem.tmdbId > 0

            if (!hasMl && !hasSf) {
                val base = app.prefs.sweetfoxUrl.trimEnd('/')
                openPortal(displayTitle, "$base/search/${Uri.encode(item.titleEn.ifBlank { item.title })}", wrapInIframe = false)
                return@launch
            }

            showSourceChooserDialog(
                displayTitle = displayTitle,
                mlItem = if (hasMl) mlItem else null,
                sfItem = if (hasSf) sfItem else null,
                autoDownload = autoDownload
            )
        }
    }

    private data class MovieServerOption(
        val title: String,
        val subtitle: String,
        val isIran: Boolean,
        val isMovieLand: Boolean
    )

    private fun showSourceChooserDialog(
        displayTitle: String,
        mlItem: SweetFoxItem?,
        sfItem: SweetFoxItem?,
        autoDownload: Boolean
    ) {
        val options = mutableListOf<MovieServerOption>()
        if (mlItem != null) {
            options.add(
                MovieServerOption(
                    title = getString(R.string.server_iran_movieland) + " *",
                    subtitle = getString(R.string.server_iran_movieland_sub),
                    isIran = true,
                    isMovieLand = true
                )
            )
        }
        if (sfItem != null) {
            options.add(
                MovieServerOption(
                    title = getString(R.string.server_foreign_sweetfox),
                    subtitle = getString(R.string.server_foreign_sweetfox_sub),
                    isIran = false,
                    isMovieLand = false
                )
            )
        }
        if (app.prefs.preferIranHalfPrice) {
            options.sortByDescending { it.isIran }
        }

        val ctx = requireContext()
        val density = resources.displayMetrics.density
        val padH = (16 * density).toInt()
        val padV = (12 * density).toInt()

        val adapter = object : ArrayAdapter<MovieServerOption>(ctx, android.R.layout.simple_list_item_1, options) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val opt = options[position]
                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(padH, padV, padH, padV)
                }
                if (opt.isIran) {
                    row.addView(
                        ImageView(context).apply {
                            setImageResource(R.drawable.ic_flag_ir)
                            scaleType = ImageView.ScaleType.CENTER_CROP
                            layoutParams = LinearLayout.LayoutParams(
                                (28 * density).toInt(),
                                (18 * density).toInt()
                            ).apply { marginEnd = (12 * density).toInt() }
                        }
                    )
                }
                val col = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                col.addView(
                    TextView(context).apply {
                        text = opt.title
                        textSize = 14f
                        setTextColor(ContextCompat.getColor(context, R.color.text_primary))
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                    }
                )
                col.addView(
                    TextView(context).apply {
                        text = opt.subtitle
                        textSize = 11.5f
                        setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
                    }
                )
                row.addView(col)
                return row
            }
        }

        val noteView = TextView(ctx).apply {
            text = getString(R.string.iran_half_price_note)
            textSize = 11.5f
            setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
            setPadding(padH, (8 * density).toInt(), padH, (10 * density).toInt())
        }

        val dialog = AlertDialog.Builder(ctx)
            .setTitle("$displayTitle — ${getString(R.string.choose_movie_server)}")
            .setAdapter(adapter) { d, which ->
                d.dismiss()
                val chosen = options[which]
                if (chosen.isMovieLand && mlItem != null) {
                    openMovieLandSelection(displayTitle, mlItem, sfItem, autoDownload)
                } else if (sfItem?.tmdbId != null) {
                    if (sfItem.mediaType.equals("tv", ignoreCase = true)) {
                        showTvSeasonPicker(displayTitle, sfItem.tmdbId, autoDownload)
                    } else {
                        openDirectMoviePlayer(displayTitle, "movie", sfItem.tmdbId, 1, 1, autoDownload)
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
        dialog.listView.addFooterView(noteView, null, false)
        dialog.show()
    }

    private fun openMovieLandSelection(
        displayTitle: String,
        mlItem: SweetFoxItem,
        fallbackSfItem: SweetFoxItem?,
        autoDownload: Boolean
    ) {
        if (mlItem.mediaType.equals("tv", ignoreCase = true)) {
            val slug = mlItem.mlSlug.orEmpty()
            if (slug.isBlank()) {
                fallbackToSweetFox(displayTitle, fallbackSfItem, autoDownload)
                return
            }
            viewLifecycleOwner.lifecycleScope.launch {
                _binding?.moviesProgress?.visibility = View.VISIBLE
                val seasons = app.movieLandClient.fetchSeriesSeasons(slug).getOrNull().orEmpty()
                if (_binding == null || !isAdded) return@launch
                binding.moviesProgress.visibility = View.INVISIBLE
                if (seasons.isEmpty()) {
                    fallbackToSweetFox(displayTitle, fallbackSfItem, autoDownload)
                    return@launch
                }
                if (seasons.size == 1) {
                    showMovieLandEpisodePicker(displayTitle, seasons, seasons.first(), fallbackSfItem, autoDownload)
                    return@launch
                }
                val labels = seasons.map {
                    "${getString(R.string.season_number, it.seasonNumber)} (${getString(R.string.episodes_count, it.episodeCount)})"
                }.toTypedArray()
                AlertDialog.Builder(requireContext())
                    .setTitle("$displayTitle — ${getString(R.string.select_season)}")
                    .setItems(labels) { dialog, which ->
                        dialog.dismiss()
                        showMovieLandEpisodePicker(displayTitle, seasons, seasons[which], fallbackSfItem, autoDownload)
                    }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
            return
        }

        val uid = mlItem.mlUid.orEmpty()
        if (uid.isBlank()) {
            fallbackToSweetFox(displayTitle, fallbackSfItem, autoDownload)
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.moviesProgress?.visibility = View.VISIBLE
            val stream = app.movieLandClient.fetchMovieStream(uid).getOrNull()
            if (_binding == null || !isAdded) return@launch
            binding.moviesProgress.visibility = View.INVISIBLE
            if (stream == null || stream.url.isBlank()) {
                fallbackToSweetFox(displayTitle, fallbackSfItem, autoDownload)
                return@launch
            }
            launchOrDownloadMovieLandStream(displayTitle, stream.url, stream.referer, autoDownload)
        }
    }

    private fun showMovieLandEpisodePicker(
        seriesTitle: String,
        allSeasons: List<MovieLandSeason>,
        season: MovieLandSeason,
        fallbackSfItem: SweetFoxItem?,
        autoDownload: Boolean
    ) {
        if (season.episodes.isEmpty()) {
            fallbackToSweetFox(seriesTitle, fallbackSfItem, autoDownload)
            return
        }
        val labels = season.episodes.map { getString(R.string.episode_number, it.number) }.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("$seriesTitle — S${season.seasonNumber}")
            .setItems(labels) { dialog, which ->
                dialog.dismiss()
                val ep = season.episodes[which]
                viewLifecycleOwner.lifecycleScope.launch {
                    _binding?.moviesProgress?.visibility = View.VISIBLE
                    val stream = app.movieLandClient.fetchEpisodeStream(ep.uid).getOrNull()
                    if (_binding == null || !isAdded) return@launch
                    binding.moviesProgress.visibility = View.INVISIBLE
                    if (stream == null || stream.url.isBlank()) {
                        fallbackToSweetFox(seriesTitle, fallbackSfItem, autoDownload)
                        return@launch
                    }
                    val seasonsJson = org.json.JSONArray().apply {
                        allSeasons.forEach { s ->
                            put(org.json.JSONObject().apply {
                                put("seasonNumber", s.seasonNumber)
                                put("episodes", org.json.JSONArray().apply {
                                    s.episodes.forEach { e ->
                                        put(org.json.JSONObject().apply {
                                            put("number", e.number)
                                            put("uid", e.uid)
                                        })
                                    }
                                })
                            })
                        }
                    }.toString()
                    launchOrDownloadMovieLandStream(
                        "$seriesTitle (S${season.seasonNumber} E${ep.number})",
                        stream.url,
                        stream.referer,
                        autoDownload,
                        seriesTitle,
                        seasonsJson,
                        season.seasonNumber,
                        ep.number
                    )
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun launchOrDownloadMovieLandStream(
        displayTitle: String,
        streamUrl: String,
        referer: String,
        autoDownload: Boolean,
        seriesTitle: String = "",
        seriesSeasonsJson: String = "",
        seriesSeason: Int = 1,
        seriesEpisode: Int = 1
    ) {
        if (autoDownload) {
            Toast.makeText(requireContext(), getString(R.string.download_started, displayTitle), Toast.LENGTH_SHORT).show()
            viewLifecycleOwner.lifecycleScope.launch {
                val res = MovieDownloadManager.downloadHlsStream(
                    context = requireContext(),
                    network = app.network,
                    streamUrl = streamUrl,
                    title = displayTitle,
                    userAgent = app.prefs.customUserAgent,
                    referer = referer
                ) { _, _, _ -> }
                if (!isAdded) return@launch
                res.onSuccess {
                    Toast.makeText(requireContext(), getString(R.string.download_complete, it.name), Toast.LENGTH_LONG).show()
                }.onFailure {
                    Toast.makeText(requireContext(), R.string.download_failed, Toast.LENGTH_SHORT).show()
                }
            }
            return
        }

        startActivity(
            Intent(requireContext(), PlayerActivity::class.java).apply {
                putExtra(PlayerActivity.EXTRA_DIRECT_URL, streamUrl)
                putExtra(PlayerActivity.EXTRA_DIRECT_TITLE, displayTitle)
                putExtra(PlayerActivity.EXTRA_REFERER, referer)
                putExtra(PlayerActivity.EXTRA_USER_AGENT, app.prefs.customUserAgent)
                putExtra(PlayerActivity.EXTRA_IS_VOD, true)
                if (seriesSeasonsJson.isNotBlank()) {
                    putExtra(PlayerActivity.EXTRA_SERIES_TITLE, seriesTitle)
                    putExtra(PlayerActivity.EXTRA_SERIES_SEASONS_JSON, seriesSeasonsJson)
                    putExtra(PlayerActivity.EXTRA_SERIES_SEASON, seriesSeason)
                    putExtra(PlayerActivity.EXTRA_SERIES_EPISODE, seriesEpisode)
                }
            }
        )
    }

    private fun fallbackToSweetFox(displayTitle: String, sfItem: SweetFoxItem?, autoDownload: Boolean) {
        if (sfItem?.tmdbId != null && sfItem.tmdbId > 0) {
            Toast.makeText(requireContext(), R.string.movieland_stream_unavailable, Toast.LENGTH_SHORT).show()
            if (sfItem.mediaType.equals("tv", ignoreCase = true)) {
                showTvSeasonPicker(displayTitle, sfItem.tmdbId, autoDownload)
            } else {
                openDirectMoviePlayer(displayTitle, "movie", sfItem.tmdbId, 1, 1, autoDownload)
            }
        } else {
            Toast.makeText(requireContext(), R.string.all_servers_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showTvSeasonPicker(seriesTitle: String, tmdbId: Int, autoDownload: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.moviesProgress?.visibility = View.VISIBLE
            val seasons = app.sweetFoxClient.fetchTvSeasons(tmdbId).getOrNull().orEmpty()
            if (_binding == null || !isAdded) return@launch
            binding.moviesProgress.visibility = View.INVISIBLE

            val effectiveSeasons = if (seasons.isNotEmpty()) {
                seasons
            } else {
                listOf(SweetFoxSeason(1, 20, getString(R.string.season_number, 1)))
            }

            if (effectiveSeasons.size == 1) {
                showEpisodePicker(seriesTitle, tmdbId, effectiveSeasons, effectiveSeasons.first(), autoDownload)
                return@launch
            }

            val labels = effectiveSeasons.map {
                "${it.name} (${getString(R.string.episodes_count, it.episodeCount)})"
            }.toTypedArray()

            AlertDialog.Builder(requireContext())
                .setTitle("$seriesTitle — ${getString(R.string.select_season)}")
                .setItems(labels) { dialog, which ->
                    dialog.dismiss()
                    showEpisodePicker(seriesTitle, tmdbId, effectiveSeasons, effectiveSeasons[which], autoDownload)
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    private fun showEpisodePicker(seriesTitle: String, tmdbId: Int, allSeasons: List<SweetFoxSeason>, season: SweetFoxSeason, autoDownload: Boolean) {
        val count = season.episodeCount.coerceIn(1, 200)
        val labels = Array(count) { idx ->
            getString(R.string.episode_number, idx + 1)
        }
        AlertDialog.Builder(requireContext())
            .setTitle("$seriesTitle — S${season.seasonNumber}")
            .setItems(labels) { dialog, which ->
                dialog.dismiss()
                val ep = which + 1
                val seasonsJson = org.json.JSONArray().apply {
                    allSeasons.forEach { s ->
                        put(org.json.JSONObject().apply {
                            put("seasonNumber", s.seasonNumber)
                            put("episodeCount", s.episodeCount)
                        })
                    }
                }.toString()
                openDirectMoviePlayer(
                    "$seriesTitle (S${season.seasonNumber} E$ep)",
                    "tv",
                    tmdbId,
                    season.seasonNumber,
                    ep,
                    autoDownload,
                    seriesTitle,
                    seasonsJson
                )
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openDirectMoviePlayer(
        displayTitle: String,
        mediaType: String,
        tmdbId: Int,
        season: Int,
        episode: Int,
        autoDownload: Boolean,
        seriesTitle: String = "",
        seriesSeasonsJson: String = ""
    ) {
        val legacyWv = AudioRouteFixer.detectWebViewMajorVersion(requireContext()) in 1..79
        val servers = SweetFoxEmbedBuilder.buildServers(mediaType, tmdbId, season, episode, forLegacyWebView = legacyWv)
        if (servers.isEmpty()) return
        val altUrls = ArrayList(servers.drop(1).map { it.url })
        val altLabels = ArrayList(servers.drop(1).map { it.label })

        startActivity(
            Intent(requireContext(), WebPortalActivity::class.java).apply {
                putExtra(WebPortalActivity.EXTRA_TITLE, displayTitle)
                putExtra(WebPortalActivity.EXTRA_URL, servers.first().url)
                putExtra(WebPortalActivity.EXTRA_REFERER, app.prefs.sweetfoxUrl)
                putExtra(WebPortalActivity.EXTRA_WRAP_IN_IFRAME, true)
                putExtra(WebPortalActivity.EXTRA_IS_VOD, true)
                putExtra(WebPortalActivity.EXTRA_AUTO_DOWNLOAD, autoDownload)
                putStringArrayListExtra(WebPortalActivity.EXTRA_ALT_URLS, altUrls)
                putStringArrayListExtra(WebPortalActivity.EXTRA_ALT_LABELS, altLabels)
                if (mediaType.equals("tv", true) && seriesSeasonsJson.isNotBlank()) {
                    putExtra(WebPortalActivity.EXTRA_SERIES_TITLE, seriesTitle)
                    putExtra(WebPortalActivity.EXTRA_SERIES_TMDB_ID, tmdbId)
                    putExtra(WebPortalActivity.EXTRA_SERIES_SEASONS_JSON, seriesSeasonsJson)
                    putExtra(WebPortalActivity.EXTRA_SERIES_SEASON, season)
                    putExtra(WebPortalActivity.EXTRA_SERIES_EPISODE, episode)
                }
            }
        )
    }

    private fun movieGenreOptions(): List<Pair<Int?, Int>> = listOf(
        null to R.string.genre_all,
        28 to R.string.genre_action,
        35 to R.string.genre_comedy,
        18 to R.string.genre_drama,
        878 to R.string.genre_scifi,
        53 to R.string.genre_thriller,
        27 to R.string.genre_horror,
        80 to R.string.genre_crime,
        10749 to R.string.genre_romance,
        16 to R.string.genre_animation,
        99 to R.string.genre_documentary,
        10751 to R.string.genre_family
    )

    private fun updateFilterDropdownLabels() {
        val b = _binding ?: return
        b.btnFilterType.text = getString(
            when (activeMediaFilter) {
                "movie" -> R.string.media_movies
                "tv" -> R.string.media_series
                "dubbed" -> R.string.media_dubbed
                else -> R.string.media_all
            }
        )
        b.btnFilterType.isSelected = activeMediaFilter != "all"

        b.btnFilterSort.text = getString(
            when (activeSort) {
                "newest" -> R.string.sort_newest
                "rating" -> R.string.sort_rating
                else -> R.string.sort_popular
            }
        )
        b.btnFilterSort.isSelected = activeSort != "popular"

        val genreRes = movieGenreOptions().firstOrNull { it.first == activeGenreId }?.second ?: R.string.genre_all
        b.btnFilterGenre.text = getString(genreRes)
        b.btnFilterGenre.isSelected = activeGenreId != null

        b.btnFilterOrigin.text = getString(
            when (activeOriginFilter) {
                "iranian" -> R.string.media_iranian
                "foreign" -> R.string.media_foreign
                else -> R.string.media_all
            }
        )
        b.btnFilterOrigin.isSelected = activeOriginFilter != "all"
    }

    private fun setupFilterDropdowns() {
        updateFilterDropdownLabels()
        val reload = {
            if (currentQuery.isNotBlank()) executeLiveSearch(currentQuery, openWebOnEmpty = false, reset = true)
            else loadCatalogPage(reset = true)
        }

        binding.btnFilterType.setOnClickListener { anchor ->
            val opts = listOf(
                "all" to R.string.media_all,
                "movie" to R.string.media_movies,
                "tv" to R.string.media_series,
                "dubbed" to R.string.media_dubbed
            )
            val popup = PopupMenu(requireContext(), anchor)
            opts.forEachIndexed { idx, (_, res) -> popup.menu.add(0, idx, idx, getString(res)) }
            popup.setOnMenuItemClickListener { item ->
                activeMediaFilter = opts[item.itemId].first
                updateFilterDropdownLabels()
                loadCatalogPage(reset = true)
                true
            }
            popup.show()
        }

        binding.btnFilterSort.setOnClickListener { anchor ->
            val opts = listOf(
                "popular" to R.string.sort_popular,
                "newest" to R.string.sort_newest,
                "rating" to R.string.sort_rating
            )
            val popup = PopupMenu(requireContext(), anchor)
            opts.forEachIndexed { idx, (_, res) -> popup.menu.add(0, idx, idx, getString(res)) }
            popup.setOnMenuItemClickListener { item ->
                activeSort = opts[item.itemId].first
                updateFilterDropdownLabels()
                if (binding.moviesShowcaseScroll.visibility == View.VISIBLE) renderPhoneShowcase(displayedItems.toList())
                else sweetFoxAdapter.submit(sortItems(displayedItems))
                true
            }
            popup.show()
        }

        binding.btnFilterGenre.setOnClickListener { anchor ->
            val opts = movieGenreOptions()
            val popup = PopupMenu(requireContext(), anchor)
            opts.forEachIndexed { idx, (_, res) -> popup.menu.add(0, idx, idx, getString(res)) }
            popup.setOnMenuItemClickListener { item ->
                activeGenreId = opts[item.itemId].first
                updateFilterDropdownLabels()
                loadCatalogPage(reset = true)
                true
            }
            popup.show()
        }

        binding.btnFilterOrigin.setOnClickListener { anchor ->
            val opts = listOf(
                "all" to R.string.media_all,
                "iranian" to R.string.media_iranian,
                "foreign" to R.string.media_foreign
            )
            val popup = PopupMenu(requireContext(), anchor)
            opts.forEachIndexed { idx, (_, res) -> popup.menu.add(0, idx, idx, getString(res)) }
            popup.setOnMenuItemClickListener { item ->
                activeOriginFilter = opts[item.itemId].first
                updateFilterDropdownLabels()
                reload()
                true
            }
            popup.show()
        }
    }

    private fun executeLiveSearch(query: String, openWebOnEmpty: Boolean, reset: Boolean = true) {
        if (query.isBlank()) {
            loadCatalogPage(reset = true)
            if (openWebOnEmpty) {
                openPortal(getString(R.string.sweetfox_title), app.prefs.sweetfoxUrl, wrapInIframe = false)
            }
            return
        }
        if (isLoadingPage && !reset) return
        val nextPage = if (reset) 1 else currentPage + 1
        isLoadingPage = true

        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.moviesProgress?.visibility = View.VISIBLE
            if (reset) _binding?.moviesEmptyText?.visibility = View.GONE
            val (sfList, mlList) = coroutineScope {
                val sfDef = async {
                    if (MovieLandApiClient.hasPersian(query)) emptyList()
                    else app.sweetFoxClient.searchTitles(query, nextPage).getOrDefault(emptyList())
                }
                val mlDef = async {
                    app.movieLandClient.searchTitles(query, nextPage).getOrDefault(emptyList())
                }
                sfDef.await() to mlDef.await()
            }
            isLoadingPage = false
            if (_binding == null) return@launch
            binding.moviesProgress.visibility = View.INVISIBLE

            val merged = app.sweetFoxClient.enrichBrokenPosters(MovieLandApiClient.mergeAndDedupeMedia(sfList, mlList), 28)
            val filtered = merged.filter { item ->
                val typeOk = when (activeMediaFilter) {
                    "movie" -> item.mediaType.equals("movie", true)
                    "tv" -> item.mediaType.equals("tv", true)
                    "dubbed" -> item.dubbed || item.bilingual
                    else -> true
                }
                val originOk = when (activeOriginFilter) {
                    "iranian" -> item.isIranian
                    "foreign" -> !item.isIranian
                    else -> true
                }
                val genreOk = activeGenreId == null || item.genreIds.isEmpty() ||
                    item.genreIds.contains(activeGenreId) ||
                    item.genreIds.contains(SweetFoxApiClient.mapGenreForTv(activeGenreId!!))
                typeOk && originOk && genreOk
            }
            if (reset) {
                displayedItems = filtered.toMutableList()
                currentPage = 1
            } else {
                val seen = displayedItems.map { MovieLandApiClient.dedupeKey(it) }.toHashSet()
                filtered.forEach { if (seen.add(MovieLandApiClient.dedupeKey(it))) displayedItems.add(it) }
                currentPage = nextPage
            }
            hasMorePages = sfList.isNotEmpty() || mlList.isNotEmpty()
            sweetFoxAdapter.submit(displayedItems.toList())
            binding.moviesShowcaseScroll.visibility = View.GONE
            binding.moviesGridWrap.visibility = View.VISIBLE
            binding.moviesHeroCard.visibility = View.GONE
            binding.moviesEmptyText.visibility = if (displayedItems.isEmpty()) View.VISIBLE else View.GONE
            if (displayedItems.isEmpty() && reset && openWebOnEmpty) {
                val base = app.prefs.sweetfoxUrl.trimEnd('/')
                openPortal("Movies: $query", "$base/search/${Uri.encode(query)}", wrapInIframe = false)
            }
        }
    }

    private fun applyLocalFallbackFilter() {
        if (_binding == null) return
        val q = currentQuery.lowercase()
        val filtered = if (q.isBlank()) {
            trendingItems
        } else {
            trendingItems.filter {
                it.title.lowercase().contains(q) ||
                    it.titleFa.lowercase().contains(q) ||
                    it.titleEn.lowercase().contains(q) ||
                    it.type.lowercase().contains(q) ||
                    it.year.contains(q)
            }
        }
        sweetFoxAdapter.submit(filtered)
        binding.moviesHeroCard.visibility = if (q.isBlank() && trendingItems.isNotEmpty()) View.VISIBLE else View.GONE
        binding.moviesEmptyText.setText(R.string.sweetfox_no_local_results)
        binding.moviesEmptyText.visibility =
            if (filtered.isEmpty() && currentQuery.isNotBlank() && binding.moviesProgress.visibility != View.VISIBLE) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    private fun loadCatalogPage(reset: Boolean) {
        if (isLoadingPage && !reset) return
        val nextPage = if (reset) 1 else currentPage + 1
        isLoadingPage = true
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.moviesProgress?.visibility = View.VISIBLE
            val mlOnly = activeOriginFilter == "iranian" || activeMediaFilter == "dubbed"
            val (sfList, mlList) = coroutineScope {
                val sfDef = async {
                    if (mlOnly) emptyList()
                    else app.sweetFoxClient.fetchCatalogPage(activeMediaFilter, activeGenreId, nextPage).getOrDefault(emptyList())
                }
                val mlDef = async {
                    app.movieLandClient.fetchCatalog(activeMediaFilter, activeGenreId, nextPage, 18, activeOriginFilter).getOrDefault(emptyList())
                }
                sfDef.await() to mlDef.await()
            }
            isLoadingPage = false
            if (_binding == null) return@launch
            binding.moviesProgress.visibility = View.INVISIBLE

            val rawList = app.sweetFoxClient.enrichBrokenPosters(MovieLandApiClient.mergeAndDedupeMedia(sfList, mlList), 28)
            val list = when (activeOriginFilter) {
                "iranian" -> rawList.filter { it.isIranian }
                "foreign" -> rawList.filter { !it.isIranian }
                else -> rawList
            }
            if (reset) {
                displayedItems = list.toMutableList()
                currentPage = 1
            } else {
                val seen = displayedItems.map { MovieLandApiClient.dedupeKey(it) }.toHashSet()
                list.forEach { if (seen.add(MovieLandApiClient.dedupeKey(it))) displayedItems.add(it) }
                currentPage = nextPage
            }
            if (activeMediaFilter == "all" && activeGenreId == null && reset) {
                trendingItems = displayedItems.toList()
            }
            hasMorePages = sfList.isNotEmpty() || mlList.isNotEmpty()
            if (currentQuery.isBlank()) {
                sweetFoxAdapter.submit(displayedItems.toList())
                val usePhoneShowcase = !DeviceUtils.isTv(requireContext()) &&
                    activeMediaFilter == "all" &&
                    activeOriginFilter == "all" &&
                    activeGenreId == null &&
                    displayedItems.isNotEmpty()
                if (usePhoneShowcase) {
                    binding.moviesShowcaseScroll.visibility = View.VISIBLE
                    binding.moviesGridWrap.visibility = View.GONE
                    renderPhoneShowcase(displayedItems.toList())
                } else {
                    binding.moviesShowcaseScroll.visibility = View.GONE
                    binding.moviesGridWrap.visibility = View.VISIBLE
                    updateHeroCard(displayedItems.firstOrNull())
                }
                binding.moviesEmptyText.visibility = if (displayedItems.isEmpty()) View.VISIBLE else View.GONE
            } else {
                binding.moviesShowcaseScroll.visibility = View.GONE
                binding.moviesGridWrap.visibility = View.VISIBLE
                binding.moviesHeroCard.visibility = View.GONE
            }
        }
    }

    private fun sortItems(items: List<SweetFoxItem>): List<SweetFoxItem> = when (activeSort) {
        "newest" -> items.sortedByDescending { it.year.toIntOrNull() ?: 0 }
        "rating" -> items.sortedByDescending { it.rating.toDoubleOrNull() ?: 0.0 }
        else -> items
    }

    private fun renderPhoneShowcase(items: List<SweetFoxItem>) {
        val b = _binding ?: return
        val hero = items.firstOrNull { MovieLandApiClient.isReliablePosterUrl(it.backdropUrl.ifBlank { it.posterUrl }) }
            ?: items.firstOrNull()
            ?: return
        b.moviesShowcaseHeroTitle.text = MovieLandApiClient.pickLocalizedTitle(hero, app.prefs.language)
        b.moviesShowcaseHeroMeta.text = listOf(hero.type, hero.year, if (hero.rating.isNotBlank()) "★ ${hero.rating}" else "")
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        val heroImg = hero.backdropUrl.ifBlank { hero.posterUrl }
        if (heroImg.isNotBlank()) {
            b.moviesShowcaseHeroImg.load(heroImg) {
                size(1000, 560)
                if (hero.posterUrl.isNotBlank() && hero.posterUrl != heroImg) {
                    listener(onError = { _, _ -> b.moviesShowcaseHeroImg.load(hero.posterUrl) { size(900, 480) } })
                }
            }
        } else {
            b.moviesShowcaseHeroImg.setImageDrawable(null)
        }
        b.btnShowcaseHeroWatch.setOnClickListener { onItemSelected(hero, autoDownload = false) }
        b.btnShowcaseHeroDownload.setOnClickListener { onItemSelected(hero, autoDownload = true) }

        val sorted = sortItems(items)
        val container = b.moviesShelvesContainer
        container.removeAllViews()
        val moviesOnly = sorted.filter { it.mediaType.equals("movie", true) }
        val seriesOnly = sorted.filter { it.mediaType.equals("tv", true) }
        val irOnly = sorted.filter { it.isIranian }
        val dubOnly = sorted.filter { it.dubbed || it.bilingual }
        val actionOnly = sorted.filter { it.genreIds.contains(28) || it.genreIds.contains(10759) }
        val comedyOnly = sorted.filter { it.genreIds.contains(35) }
        val dramaOnly = sorted.filter { it.genreIds.contains(18) }
        val scifiOnly = sorted.filter { it.genreIds.contains(878) || it.genreIds.contains(10765) }
        val topRated = items.sortedByDescending { it.rating.toDoubleOrNull() ?: 0.0 }

        fun openGenre(gid: Int?) {
            activeGenreId = gid
            updateFilterDropdownLabels()
            loadCatalogPage(reset = true)
        }

        addPhoneShelf(container, getString(R.string.trending_now), sorted) {
            binding.moviesShowcaseScroll.visibility = View.GONE
            binding.moviesGridWrap.visibility = View.VISIBLE
            sweetFoxAdapter.submit(sorted)
        }
        addPhoneShelf(container, getString(R.string.featured_movies), moviesOnly) {
            activeMediaFilter = "movie"; updateFilterDropdownLabels(); loadCatalogPage(reset = true)
        }
        addPhoneShelf(container, getString(R.string.featured_series), seriesOnly) {
            activeMediaFilter = "tv"; updateFilterDropdownLabels(); loadCatalogPage(reset = true)
        }
        addPhoneShelf(container, getString(R.string.iranian_cinema), irOnly) {
            activeOriginFilter = "iranian"; updateFilterDropdownLabels(); loadCatalogPage(reset = true)
        }
        addPhoneShelf(container, getString(R.string.persian_dubbed), dubOnly) {
            activeMediaFilter = "dubbed"; updateFilterDropdownLabels(); loadCatalogPage(reset = true)
        }
        addPhoneShelf(container, getString(R.string.genre_action), actionOnly.ifEmpty { sorted.drop(4) }) { openGenre(28) }
        addPhoneShelf(container, getString(R.string.genre_comedy), comedyOnly.ifEmpty { sorted.drop(6) }) { openGenre(35) }
        addPhoneShelf(container, getString(R.string.genre_drama), dramaOnly.ifEmpty { sorted.drop(8) }) { openGenre(18) }
        addPhoneShelf(container, getString(R.string.genre_scifi), scifiOnly.ifEmpty { sorted.reversed() }) { openGenre(878) }
        addPhoneShelf(container, getString(R.string.sort_rating), topRated) {
            activeSort = "rating"
            updateFilterDropdownLabels()
            binding.moviesShowcaseScroll.visibility = View.GONE
            binding.moviesGridWrap.visibility = View.VISIBLE
            sweetFoxAdapter.submit(topRated)
        }
    }

    private fun addPhoneShelf(parent: LinearLayout, title: String, list: List<SweetFoxItem>, onSeeAll: () -> Unit) {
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

        val shelfAdapter = ShelfPosterAdapter(
            items = list.take(12),
            languageProvider = { app.prefs.language },
            onClick = { onItemSelected(it, autoDownload = false) },
            onShowAll = onSeeAll
        )
        val rv = RecyclerView(ctx).apply {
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
        }
        parent.addView(rv)
    }

    private class ShelfPosterAdapter(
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
                it.scaleX = s
                it.scaleY = s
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
            val ctx = vh.binding.root.context
            val displayTitle = MovieLandApiClient.pickLocalizedTitle(item, languageProvider())
            vh.binding.shelfTitle.text = displayTitle
            vh.binding.shelfPosterFallback.text = displayTitle
            vh.binding.shelfPosterFallback.visibility = View.VISIBLE
            vh.binding.shelfMeta.text = listOf(item.type, item.year).filter { it.isNotBlank() }.joinToString(" • ")
            val badgeText = when {
                item.bilingual -> ctx.getString(R.string.badge_dual)
                item.dubbed -> ctx.getString(R.string.badge_dub)
                item.isIranian -> ctx.getString(R.string.badge_ir)
                else -> ""
            }
            vh.binding.shelfBadge.visibility = if (badgeText.isNotBlank()) View.VISIBLE else View.GONE
            vh.binding.shelfBadge.text = badgeText
            if (item.rating.isNotBlank()) {
                vh.binding.shelfRating.visibility = View.VISIBLE
                vh.binding.shelfRating.text = "★ ${item.rating}"
            } else {
                vh.binding.shelfRating.visibility = View.GONE
            }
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
        }
        class VH(val binding: ItemShelfPosterBinding) : RecyclerView.ViewHolder(binding.root)
        class ShowAllVH(val binding: ItemShelfShowAllBinding) : RecyclerView.ViewHolder(binding.root)
    }

    private fun updateHeroCard(item: SweetFoxItem?) {
        val b = _binding ?: return
        if (item == null || currentQuery.isNotBlank()) {
            b.moviesHeroCard.visibility = View.GONE
            return
        }
        b.moviesHeroCard.visibility = View.VISIBLE
        b.moviesHeroTitle.text = MovieLandApiClient.pickLocalizedTitle(item, app.prefs.language)
        b.moviesHeroMeta.text = listOf(item.type, item.year, if (item.rating.isNotBlank()) "★ ${item.rating}" else "")
            .filter { it.isNotBlank() }
            .joinToString(" • ")
        val imgUrl = item.backdropUrl.ifBlank { item.posterUrl }
        if (imgUrl.isNotBlank()) {
            b.moviesHeroBackdrop.load(imgUrl) { size(800, 320) }
        } else {
            b.moviesHeroBackdrop.setImageDrawable(null)
        }
        b.btnMoviesHeroWatch.setOnClickListener { onItemSelected(item, autoDownload = false) }
    }

    private fun loadTrendingCatalog() = loadCatalogPage(reset = true)

    private fun loadBookmarks() {
        val list = app.repository.getWebBookmarks("MOVIES")
        bookmarkAdapter.submit(list)
        binding.bookmarksList.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun openPortal(title: String, url: String, wrapInIframe: Boolean) {
        startActivity(
            Intent(requireContext(), WebPortalActivity::class.java).apply {
                putExtra(WebPortalActivity.EXTRA_TITLE, title)
                putExtra(WebPortalActivity.EXTRA_URL, url)
                putExtra(WebPortalActivity.EXTRA_REFERER, app.prefs.sweetfoxUrl)
                putExtra(WebPortalActivity.EXTRA_WRAP_IN_IFRAME, wrapInIframe)
            }
        )
    }

    private fun showEditSweetfoxDialog() {
        val ctx = requireContext()
        val input = EditText(ctx).apply {
            setText(app.prefs.sweetfoxUrl)
            hint = getString(R.string.portal_url_hint)
            setPadding(36, 28, 36, 28)
        }
        AlertDialog.Builder(ctx)
            .setTitle(R.string.settings_sweetfox_url)
            .setView(input)
            .setPositiveButton(R.string.save) { _, _ ->
                app.prefs.sweetfoxUrl = input.text.toString()
                loadTrendingCatalog()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showAddBookmarkDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 24, 40, 12)
        }
        val nameInput = EditText(ctx).apply { hint = getString(R.string.portal_name_hint) }
        val urlInput = EditText(ctx).apply { hint = getString(R.string.portal_url_hint) }
        layout.addView(nameInput)
        layout.addView(urlInput)

        AlertDialog.Builder(ctx)
            .setTitle(R.string.add_portal)
            .setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = nameInput.text.toString().trim()
                val rawUrl = urlInput.text.toString().trim()
                val url = if (rawUrl.startsWith("http://", true) || rawUrl.startsWith("https://", true)) rawUrl else "https://$rawUrl"
                if (name.isBlank() || url.length < 10) {
                    Toast.makeText(ctx, R.string.invalid_url, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                app.repository.addWebBookmark(name, url, "MOVIES")
                loadBookmarks()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private class SweetFoxAdapter(
        private val languageProvider: () -> String,
        private val onClick: (SweetFoxItem) -> Unit,
        private val onLongClick: (SweetFoxItem) -> Unit
    ) : RecyclerView.Adapter<SweetFoxAdapter.VH>() {

        private var items: List<SweetFoxItem> = emptyList()

        fun submit(newItems: List<SweetFoxItem>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            return VH(ItemSweetfoxBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val ctx = holder.binding.root.context
            val displayTitle = MovieLandApiClient.pickLocalizedTitle(item, languageProvider())
            holder.binding.movieTitle.text = displayTitle
            holder.binding.moviePosterFallback.text = displayTitle
            holder.binding.moviePosterFallback.visibility = View.VISIBLE
            val meta = listOf(item.type, item.year, if (item.rating.isNotBlank()) "★ ${item.rating}" else "")
                .filter { it.isNotBlank() }
                .joinToString(" • ")
            holder.binding.movieMeta.text = meta
            val badgeText = when {
                item.bilingual -> ctx.getString(R.string.badge_dual)
                item.dubbed -> ctx.getString(R.string.badge_dub)
                item.isIranian -> ctx.getString(R.string.badge_ir)
                else -> ""
            }
            if (badgeText.isNotBlank()) {
                holder.binding.movieBadge.visibility = View.VISIBLE
                holder.binding.movieBadge.text = badgeText
            } else {
                holder.binding.movieBadge.visibility = View.GONE
            }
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
            holder.binding.root.setOnLongClickListener {
                onLongClick(item)
                true
            }
        }

        class VH(val binding: ItemSweetfoxBinding) : RecyclerView.ViewHolder(binding.root)
    }

    private class BookmarkAdapter(
        private val onClick: (WebPortalBookmark) -> Unit,
        private val onDelete: (WebPortalBookmark) -> Unit
    ) : RecyclerView.Adapter<BookmarkAdapter.VH>() {

        private var items: List<WebPortalBookmark> = emptyList()

        fun submit(newItems: List<WebPortalBookmark>) {
            items = newItems
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            return VH(ItemPortalBookmarkBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val bm = items[position]
            holder.binding.bookmarkName.text = bm.name
            holder.binding.bookmarkUrl.text = bm.url
            holder.binding.root.setOnClickListener { onClick(bm) }
            holder.binding.btnDeleteBookmark.setOnClickListener { onDelete(bm) }
        }

        class VH(val binding: ItemPortalBookmarkBinding) : RecyclerView.ViewHolder(binding.root)
    }
}
