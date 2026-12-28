package com.tveasy.app.ui.movies

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.data.MovieDownloadManager
import com.tveasy.app.data.SweetFoxEmbedBuilder
import com.tveasy.app.data.SweetFoxItem
import com.tveasy.app.data.SweetFoxSeason
import com.tveasy.app.databinding.FragmentMoviesBinding
import com.tveasy.app.databinding.ItemPortalBookmarkBinding
import com.tveasy.app.databinding.ItemSweetfoxBinding
import com.tveasy.app.model.WebPortalBookmark
import com.tveasy.app.ui.player.AudioRouteFixer
import com.tveasy.app.ui.player.PlayerActivity
import com.tveasy.app.ui.web.WebPortalActivity
import com.tveasy.app.util.DeviceUtils
import kotlinx.coroutines.Job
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
    private var currentQuery: String = ""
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
                    sweetFoxAdapter.submit(trendingItems)
                    binding.moviesEmptyText.visibility = View.GONE
                    return
                }
                if (currentQuery.length >= 2) {
                    searchJob = viewLifecycleOwner.lifecycleScope.launch {
                        delay(400)
                        executeLiveSearch(currentQuery, openWebOnEmpty = false)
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
        loadTrendingCatalog()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }

    private fun showMovieActionsDialog(item: SweetFoxItem) {
        val options = arrayOf(
            getString(R.string.movie_action_watch),
            getString(R.string.movie_action_download)
        )
        AlertDialog.Builder(requireContext(), R.style.ThemeOverlay_TvEasy_GlassDialog)
            .setTitle(item.title)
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
        viewLifecycleOwner.lifecycleScope.launch {
            val resolved = if (item.tmdbId != null && item.tmdbId > 0) {
                item
            } else {
                _binding?.moviesProgress?.visibility = View.VISIBLE
                val match = app.sweetFoxClient.resolveTmdbMatch(item)
                _binding?.moviesProgress?.visibility = View.INVISIBLE
                match
            }

            if (_binding == null || !isAdded) return@launch

            val tmdbId = resolved?.tmdbId
            if (tmdbId == null || tmdbId <= 0) {
                val base = app.prefs.sweetfoxUrl.trimEnd('/')
                openPortal(item.title, "$base/search/${Uri.encode(item.title)}", wrapInIframe = false)
                return@launch
            }

            if (resolved.mediaType.equals("tv", ignoreCase = true)) {
                showTvSeasonPicker(resolved.title, tmdbId, autoDownload)
            } else {
                openDirectMoviePlayer(resolved.title, "movie", tmdbId, 1, 1, autoDownload)
            }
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
                showEpisodePicker(seriesTitle, tmdbId, effectiveSeasons.first(), autoDownload)
                return@launch
            }

            val labels = effectiveSeasons.map {
                "${it.name} (${getString(R.string.episodes_count, it.episodeCount)})"
            }.toTypedArray()

            AlertDialog.Builder(requireContext())
                .setTitle("$seriesTitle — ${getString(R.string.select_season)}")
                .setItems(labels) { dialog, which ->
                    dialog.dismiss()
                    showEpisodePicker(seriesTitle, tmdbId, effectiveSeasons[which], autoDownload)
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }

    private fun showEpisodePicker(seriesTitle: String, tmdbId: Int, season: SweetFoxSeason, autoDownload: Boolean) {
        val count = season.episodeCount.coerceIn(1, 200)
        val labels = Array(count) { idx ->
            getString(R.string.episode_number, idx + 1)
        }
        AlertDialog.Builder(requireContext())
            .setTitle("$seriesTitle — S${season.seasonNumber}")
            .setItems(labels) { dialog, which ->
                dialog.dismiss()
                val ep = which + 1
                openDirectMoviePlayer("$seriesTitle (S${season.seasonNumber} E$ep)", "tv", tmdbId, season.seasonNumber, ep, autoDownload)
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
        autoDownload: Boolean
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
                putExtra(WebPortalActivity.EXTRA_AUTO_DOWNLOAD, autoDownload)
                putStringArrayListExtra(WebPortalActivity.EXTRA_ALT_URLS, altUrls)
                putStringArrayListExtra(WebPortalActivity.EXTRA_ALT_LABELS, altLabels)
            }
        )
    }

    private fun executeLiveSearch(query: String, openWebOnEmpty: Boolean) {
        if (query.isBlank()) {
            sweetFoxAdapter.submit(trendingItems)
            binding.moviesEmptyText.visibility = View.GONE
            if (openWebOnEmpty) {
                openPortal(getString(R.string.sweetfox_title), app.prefs.sweetfoxUrl, wrapInIframe = false)
            }
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.moviesProgress?.visibility = View.VISIBLE
            _binding?.moviesEmptyText?.visibility = View.GONE
            val res = app.sweetFoxClient.searchTitles(query)
            if (_binding == null) return@launch
            binding.moviesProgress.visibility = View.INVISIBLE

            res.onSuccess { list ->
                if (list.isNotEmpty()) {
                    sweetFoxAdapter.submit(list)
                    binding.moviesEmptyText.visibility = View.GONE
                } else {
                    sweetFoxAdapter.submit(emptyList())
                    binding.moviesEmptyText.setText(R.string.sweetfox_no_local_results)
                    binding.moviesEmptyText.visibility = View.VISIBLE
                    if (openWebOnEmpty) {
                        val base = app.prefs.sweetfoxUrl.trimEnd('/')
                        openPortal("SweetFox: $query", "$base/search/${Uri.encode(query)}", wrapInIframe = false)
                    }
                }
            }.onFailure {
                applyLocalFallbackFilter()
                if (openWebOnEmpty) {
                    val base = app.prefs.sweetfoxUrl.trimEnd('/')
                    openPortal("SweetFox: $query", "$base/search/${Uri.encode(query)}", wrapInIframe = false)
                }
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
                    it.type.lowercase().contains(q) ||
                    it.year.contains(q)
            }
        }
        sweetFoxAdapter.submit(filtered)
        binding.moviesEmptyText.setText(R.string.sweetfox_no_local_results)
        binding.moviesEmptyText.visibility =
            if (filtered.isEmpty() && currentQuery.isNotBlank() && binding.moviesProgress.visibility != View.VISIBLE) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    private fun loadTrendingCatalog() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.moviesProgress?.visibility = View.VISIBLE
            val res = app.sweetFoxClient.fetchTrending()
            if (_binding == null) return@launch
            binding.moviesProgress.visibility = View.INVISIBLE
            res.onSuccess { list ->
                trendingItems = list
                if (currentQuery.isBlank()) {
                    sweetFoxAdapter.submit(list)
                    binding.moviesEmptyText.visibility = View.GONE
                }
            }
        }
    }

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
            holder.binding.movieTitle.text = item.title
            val meta = listOf(item.type, item.year, if (item.rating.isNotBlank()) "★ ${item.rating}" else "")
                .filter { it.isNotBlank() }
                .joinToString(" • ")
            holder.binding.movieMeta.text = meta
            if (item.posterUrl.isNotBlank()) {
                holder.binding.moviePoster.load(item.posterUrl) {
                    size(220, 320)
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
