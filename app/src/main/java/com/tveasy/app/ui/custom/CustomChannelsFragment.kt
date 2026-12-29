package com.tveasy.app.ui.custom

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.databinding.FragmentCustomBinding
import com.tveasy.app.model.Channel
import com.tveasy.app.model.ChannelCategory
import com.tveasy.app.model.CountryCatalog
import com.tveasy.app.ui.player.PlayerActivity
import com.tveasy.app.ui.tv.ChannelRowAdapter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CustomChannelsFragment : Fragment() {

    private var _binding: FragmentCustomBinding? = null
    private val binding get() = _binding!!

    private lateinit var app: TvEasyApp
    private lateinit var channelAdapter: ChannelRowAdapter
    private var currentChannels: List<Channel> = emptyList()
    private var currentQuery = ""
    private var searchJob: Job? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCustomBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        app = requireActivity().application as TvEasyApp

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
            onLongClick = { ch -> showChannelOptionsDialog(ch) }
        )
        binding.customChannelList.layoutManager = LinearLayoutManager(requireContext())
        binding.customChannelList.adapter = channelAdapter
        binding.customChannelList.itemAnimator = null

        binding.btnAddCustomChannel.setOnClickListener { showAddChannelDialog() }
        binding.btnAddCustomM3u.setOnClickListener { showAddM3uDialog() }
        binding.customSearchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val q = s?.toString().orEmpty()
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(180)
                    currentQuery = q.trim()
                    loadChannels()
                }
            }
        })

        renderPlaylistsStrip()
        loadChannels()
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            renderPlaylistsStrip()
            loadChannels()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        _binding = null
    }

    private fun loadChannels() {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = app.repository.getChannels(CountryCatalog.CODE_CUSTOM, ChannelCategory.ALL, currentQuery)
            currentChannels = list
            if (_binding == null) return@launch
            channelAdapter.submitList(list)
            binding.customEmptyText.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun renderPlaylistsStrip() {
        val strip = _binding?.customPlaylistsStrip ?: return
        strip.removeAllViews()
        val playlists = app.repository.getCustomPlaylists()
        if (playlists.isEmpty()) {
            strip.visibility = View.GONE
            return
        }
        strip.visibility = View.VISIBLE
        val ctx = requireContext()
        val d = resources.displayMetrics.density
        playlists.forEach { pl ->
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_panel)
                setPadding((12 * d).toInt(), (8 * d).toInt(), (10 * d).toInt(), (8 * d).toInt())
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = (6 * d).toInt() }
            }
            val tv = TextView(ctx).apply {
                text = "${pl.name} (${pl.channelCount})\n${pl.url}"
                textSize = 12f
                setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val del = TextView(ctx).apply {
                text = getString(R.string.delete)
                textSize = 12f
                setTextColor(ContextCompat.getColor(ctx, R.color.danger))
                setPadding((12 * d).toInt(), (6 * d).toInt(), (12 * d).toInt(), (6 * d).toInt())
                setBackgroundResource(R.drawable.bg_focusable_nav)
                isFocusable = true
                isClickable = true
                setOnClickListener {
                    app.repository.deleteCustomPlaylist(pl.id)
                    renderPlaylistsStrip()
                    loadChannels()
                }
            }
            row.addView(tv)
            row.addView(del)
            strip.addView(row)
        }
    }

    private fun showChannelOptionsDialog(ch: Channel) {
        val actions = mutableListOf(
            getString(R.string.custom_play),
            getString(if (ch.isFavorite) R.string.removed_favorite else R.string.added_favorite)
        )
        if (ch.isCustom) actions.add(getString(R.string.delete))
        AlertDialog.Builder(requireContext())
            .setTitle(ch.name)
            .setItems(actions.toTypedArray()) { d, which ->
                d.dismiss()
                when (which) {
                    0 -> {
                        val ids = ArrayList(currentChannels.take(250).map { it.id })
                        startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                            putExtra(PlayerActivity.EXTRA_CHANNEL_ID, ch.id)
                            putStringArrayListExtra(PlayerActivity.EXTRA_CHANNEL_IDS, ids)
                        })
                    }
                    1 -> viewLifecycleOwner.lifecycleScope.launch {
                        val fav = app.repository.toggleFavorite(ch.id)
                        Toast.makeText(requireContext(), if (fav) R.string.added_favorite else R.string.removed_favorite, Toast.LENGTH_SHORT).show()
                        loadChannels()
                    }
                    2 -> {
                        AlertDialog.Builder(requireContext())
                            .setMessage(getString(R.string.custom_delete_confirm, ch.name))
                            .setPositiveButton(R.string.delete) { _, _ ->
                                viewLifecycleOwner.lifecycleScope.launch {
                                    app.repository.deleteCustomChannel(ch.id)
                                    Toast.makeText(requireContext(), R.string.custom_channel_deleted, Toast.LENGTH_SHORT).show()
                                    loadChannels()
                                }
                            }
                            .setNegativeButton(R.string.cancel, null)
                            .show()
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showAddChannelDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 24, 40, 12)
        }
        val nameInput = EditText(ctx).apply { hint = getString(R.string.channel_name_hint) }
        val urlsInput = EditText(ctx).apply {
            hint = getString(R.string.channel_urls_hint)
            minLines = 3
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }
        val logoInput = EditText(ctx).apply { hint = getString(R.string.channel_logo_hint) }
        val catLabel = TextView(ctx).apply {
            text = getString(R.string.custom_category_label)
            textSize = 12f
            setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
            setPadding(0, 12, 0, 4)
        }
        val cats = ChannelCategory.entries.filter { it != ChannelCategory.ALL }
        val catSpinner = Spinner(ctx).apply {
            adapter = ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, cats.map { getString(it.labelRes) })
        }
        layout.addView(nameInput)
        layout.addView(urlsInput)
        layout.addView(logoInput)
        layout.addView(catLabel)
        layout.addView(catSpinner)

        AlertDialog.Builder(ctx)
            .setTitle(R.string.custom_add_channel)
            .setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = nameInput.text.toString().trim()
                val urls = urlsInput.text.toString().lines().map { it.trim() }
                    .filter { it.startsWith("http://", true) || it.startsWith("https://", true) }
                if (name.isBlank() || urls.isEmpty()) {
                    Toast.makeText(ctx, R.string.invalid_url, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val cat = cats.getOrElse(catSpinner.selectedItemPosition) { ChannelCategory.GENERAL }
                viewLifecycleOwner.lifecycleScope.launch {
                    app.repository.addCustomChannel(name, urls, logoInput.text.toString(), cat)
                    Toast.makeText(ctx, R.string.channel_added, Toast.LENGTH_SHORT).show()
                    loadChannels()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showAddM3uDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 24, 40, 12)
        }
        val nameInput = EditText(ctx).apply { hint = getString(R.string.playlist_name_hint) }
        val urlInput = EditText(ctx).apply { hint = getString(R.string.playlist_url_hint) }
        layout.addView(nameInput)
        layout.addView(urlInput)

        AlertDialog.Builder(ctx)
            .setTitle(R.string.custom_add_m3u)
            .setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                val url = urlInput.text.toString().trim()
                val name = nameInput.text.toString().trim().ifBlank { "My M3U" }
                if (!url.startsWith("http://", true) && !url.startsWith("https://", true)) {
                    Toast.makeText(ctx, R.string.invalid_url, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                binding.customProgress.visibility = View.VISIBLE
                viewLifecycleOwner.lifecycleScope.launch {
                    val res = app.repository.addCustomPlaylist(name, url)
                    if (_binding != null) binding.customProgress.visibility = View.INVISIBLE
                    res.onSuccess { count ->
                        Toast.makeText(ctx, getString(R.string.sync_complete, count), Toast.LENGTH_SHORT).show()
                        renderPlaylistsStrip()
                        loadChannels()
                    }.onFailure {
                        Toast.makeText(ctx, R.string.sync_failed, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
