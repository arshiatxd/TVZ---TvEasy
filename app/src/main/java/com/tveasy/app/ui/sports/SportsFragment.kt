package com.tveasy.app.ui.sports

import android.content.Intent
import android.os.Bundle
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
import com.tveasy.app.ui.player.PlayerActivity
import com.tveasy.app.ui.tv.ChannelRowAdapter
import com.tveasy.app.ui.web.WebPortalActivity
import com.tveasy.app.util.DeviceUtils
import kotlinx.coroutines.launch

class SportsFragment : Fragment() {

    private var _binding: FragmentSportsBinding? = null
    private val binding get() = _binding!!

    private lateinit var app: TvEasyApp
    private lateinit var ppvAdapter: PpvEventAdapter
    private lateinit var channelAdapter: ChannelRowAdapter

    private var showingPpvEvents = true
    private var currentChannels: List<Channel> = emptyList()
    private var ppvEvents: List<PpvEvent> = emptyList()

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
        binding.ppvList.layoutManager = if (isTv || isLandscape) {
            GridLayoutManager(requireContext(), 2)
        } else {
            LinearLayoutManager(requireContext())
        }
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
        binding.sportsList.layoutManager = LinearLayoutManager(requireContext())
        binding.sportsList.adapter = channelAdapter
        binding.sportsList.itemAnimator = null

        binding.tabPpvEvents.setOnClickListener { switchTab(true) }
        binding.tabSportsChannels.setOnClickListener { switchTab(false) }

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

        switchTab(true)
        viewLifecycleOwner.lifecycleScope.launch {
            app.repository.ensureStarterSeeded()
            loadChannels()
        }
        loadPpvEvents()
    }

    override fun onDestroyView() {
        super.onDestroyView()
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

    private fun updateEmptyState() {
        val isEmpty = if (showingPpvEvents) ppvEvents.isEmpty() else currentChannels.isEmpty()
        binding.sportsEmptyText.visibility = if (isEmpty && binding.sportsProgress.visibility != View.VISIBLE) {
            View.VISIBLE
        } else {
            View.GONE
        }
        binding.sportsEmptyText.setText(if (showingPpvEvents) R.string.ppv_empty else R.string.empty_channels)
    }

    private fun loadPpvEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            _binding?.sportsProgress?.visibility = View.VISIBLE
            _binding?.sportsEmptyText?.visibility = View.GONE
            val res = app.ppvClient.fetchLiveEvents()
            if (_binding == null) return@launch
            binding.sportsProgress.visibility = View.INVISIBLE
            res.onSuccess { list ->
                ppvEvents = list
                ppvAdapter.submit(list)
            }
            updateEmptyState()
        }
    }

    private fun loadChannels() {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = app.repository.getSportsChannels("")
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
        val altUrls = ArrayList(event.substreams.map { it.iframeUrl })
        val altLabels = ArrayList(event.substreams.map { it.label })
        startActivity(
            Intent(requireContext(), WebPortalActivity::class.java).apply {
                putExtra(WebPortalActivity.EXTRA_URL, event.iframeUrl)
                putExtra(WebPortalActivity.EXTRA_TITLE, event.name)
                putExtra(WebPortalActivity.EXTRA_REFERER, app.prefs.ppvUrl)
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
