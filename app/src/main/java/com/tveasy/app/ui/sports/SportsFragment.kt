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
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.data.PpvEvent
import com.tveasy.app.databinding.FragmentSportsBinding
import com.tveasy.app.databinding.ItemPpvEventBinding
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
    private lateinit var channelAdapter: ChannelRowAdapter

    private var showingPpvEvents = true
    private var allPpvEvents: List<PpvEvent> = emptyList()
    private var filteredPpvEvents: List<PpvEvent> = emptyList()
    private var currentChannels: List<Channel> = emptyList()
    private var currentQuery: String = ""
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

        binding.tabPpvEvents.setOnClickListener { switchTab(true) }
        binding.tabSportsChannels.setOnClickListener { switchTab(false) }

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
            if (showingPpvEvents) loadPpvEvents() else syncSportsChannels()
        }

        // WebView < 80 (e.g. Chrome 61 on old Smart TVs) cannot parse streamer.st JS optional chaining,
        // so default to native Sports TV channels (played via LibVLC) while keeping PPV.ST one click away.
        val legacyWv = AudioRouteFixer.detectWebViewMajorVersion(requireContext()) in 1..79
        switchTab(!legacyWv)
        viewLifecycleOwner.lifecycleScope.launch {
            app.repository.ensureStarterSeeded()
            loadChannels()
        }
        loadPpvEvents()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }

    private fun switchTab(showPpv: Boolean) {
        showingPpvEvents = showPpv
        binding.tabPpvEvents.isSelected = showPpv
        binding.tabSportsChannels.isSelected = !showPpv
        binding.ppvList.visibility = if (showPpv) View.VISIBLE else View.GONE
        binding.sportsList.visibility = if (!showPpv) View.VISIBLE else View.GONE
        updateEmptyState()
        if (!showPpv && app.repository.isSyncStale(CountryCatalog.CODE_SPORTS)) {
            syncSportsChannels()
        }
    }

    private fun applyPpvFilter() {
        val q = currentQuery.lowercase()
        filteredPpvEvents = if (q.isBlank()) {
            allPpvEvents
        } else {
            allPpvEvents.filter { ev ->
                ev.name.lowercase().contains(q) ||
                    ev.category.lowercase().contains(q) ||
                    ev.tag.lowercase().contains(q) ||
                    ev.sourceTag.lowercase().contains(q)
            }
        }
        ppvAdapter.submit(filteredPpvEvents)
        updateEmptyState()
    }

    private fun updateEmptyState() {
        if (_binding == null) return
        val isEmpty = if (showingPpvEvents) filteredPpvEvents.isEmpty() else currentChannels.isEmpty()
        binding.sportsEmptyText.visibility = if (isEmpty && binding.sportsProgress.visibility != View.VISIBLE) {
            View.VISIBLE
        } else {
            View.GONE
        }
        val msg = when {
            showingPpvEvents && currentQuery.isNotBlank() -> R.string.ppv_no_search_results
            showingPpvEvents -> R.string.ppv_empty
            else -> R.string.empty_channels
        }
        binding.sportsEmptyText.setText(msg)
    }

    private fun loadPpvEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.sportsProgress?.visibility = View.VISIBLE
            _binding?.sportsEmptyText?.visibility = View.GONE
            val res = app.ppvClient.fetchLiveEvents()
            if (_binding == null) return@launch
            binding.sportsProgress.visibility = View.INVISIBLE
            res.onSuccess { list ->
                allPpvEvents = list
                applyPpvFilter()
            }
            updateEmptyState()
        }
    }

    private fun loadChannels() {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = app.repository.getSportsChannels(currentQuery)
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
            holder.binding.eventTitle.text = ev.name
            holder.binding.eventCategory.text = ev.category
            val metaParts = mutableListOf<String>()
            if (ev.sourceTag.isNotBlank()) metaParts.add(ev.sourceTag)
            else if (ev.tag.isNotBlank()) metaParts.add(ev.tag)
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
}
