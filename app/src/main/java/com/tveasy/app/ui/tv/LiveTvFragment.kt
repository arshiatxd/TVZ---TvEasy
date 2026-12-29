package com.tveasy.app.ui.tv

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.model.Channel
import com.tveasy.app.model.ChannelCategory
import com.tveasy.app.model.CountryCatalog
import com.tveasy.app.ui.player.PlayerActivity
import com.tveasy.app.util.DeviceUtils
import com.tveasy.app.util.ViewUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LiveTvFragment : Fragment() {

    private lateinit var app: TvEasyApp
    private var isTvLayout = false

    private lateinit var countryStrip: RecyclerView
    private lateinit var channelList: RecyclerView
    private lateinit var activeCountryTitle: TextView
    private lateinit var btnCategoryFilter: Button
    private lateinit var btnToggleSearch: ImageButton
    private lateinit var btnRefresh: ImageButton
    private lateinit var searchBox: View
    private lateinit var searchInput: EditText
    private lateinit var btnClearSearch: ImageButton
    private lateinit var syncProgress: ProgressBar
    private lateinit var emptyText: TextView

    // TV-only right spotlight panel views
    private var spotlightName: TextView? = null
    private var spotlightMeta: TextView? = null
    private var spotlightServers: TextView? = null
    private var spotlightLogo: ImageView? = null
    private var spotlightMonogram: TextView? = null
    private var spotlightFlag: ImageView? = null
    private var btnSpotlightWatch: Button? = null
    private var btnSpotlightFav: Button? = null

    private lateinit var countryAdapter: CountryCircleAdapter
    private lateinit var channelAdapter: ChannelRowAdapter

    private var selectedCountry: String = CountryCatalog.CODE_IR_SAT
    private var selectedCategory: ChannelCategory = ChannelCategory.ALL
    private var currentQuery: String = ""
    private var currentChannels: List<Channel> = emptyList()
    private var focusedChannel: Channel? = null
    private var searchJob: Job? = null
    private var syncJob: Job? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        isTvLayout = DeviceUtils.isTv(requireContext())

        val layoutRes = if (isTvLayout) R.layout.fragment_live_tv_tv else R.layout.fragment_live_tv_phone
        return inflater.inflate(layoutRes, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        app = requireActivity().application as TvEasyApp
        selectedCountry = app.prefs.lastSelectedCountry.ifBlank { CountryCatalog.CODE_IR_SAT }

        bindViews(view)
        setupCountryStrip()
        setupChannelList()
        setupControls()
        updateCategoryButtonLabel()

        viewLifecycleOwner.lifecycleScope.launch {
            app.repository.ensureStarterSeeded()
            rebuildCountryItems(0)
            loadChannels(triggerAutoSync = true)
        }
    }

    override fun onResume() {
        super.onResume()
        if (view != null) loadChannels(triggerAutoSync = false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        searchJob?.cancel()
        syncJob?.cancel()
    }

    private fun bindViews(v: View) {
        countryStrip = v.findViewById(R.id.countryStrip)
        channelList = v.findViewById(R.id.channelList)
        activeCountryTitle = v.findViewById(R.id.activeCountryTitle)
        btnCategoryFilter = v.findViewById(R.id.btnCategoryFilter)
        btnToggleSearch = v.findViewById(R.id.btnToggleSearch)
        btnRefresh = v.findViewById(R.id.btnRefresh)
        searchBox = v.findViewById(R.id.searchBox)
        searchInput = v.findViewById(R.id.searchInput)
        btnClearSearch = v.findViewById(R.id.btnClearSearch)
        syncProgress = v.findViewById(R.id.syncProgress)
        emptyText = v.findViewById(R.id.emptyText)

        if (isTvLayout) {
            spotlightName = v.findViewById(R.id.spotlightName)
            spotlightMeta = v.findViewById(R.id.spotlightMeta)
            spotlightServers = v.findViewById(R.id.spotlightServers)
            spotlightLogo = v.findViewById(R.id.spotlightLogo)
            spotlightMonogram = v.findViewById(R.id.spotlightMonogram)
            spotlightFlag = v.findViewById<ImageView>(R.id.spotlightFlag)?.also { ViewUtils.applyCircleClip(it) }
            btnSpotlightWatch = v.findViewById(R.id.btnSpotlightWatch)
            btnSpotlightFav = v.findViewById(R.id.btnSpotlightFav)

            btnSpotlightWatch?.setOnClickListener { focusedChannel?.let { openPlayer(it) } }
            btnSpotlightFav?.setOnClickListener { focusedChannel?.let { toggleFavorite(it) } }
        }
    }

    private fun setupCountryStrip() {
        countryAdapter = CountryCircleAdapter(isVerticalRail = isTvLayout) { item ->
            if (item.isAction) {
                showCountryPickerDialog()
            } else {
                selectedCountry = item.code
                app.prefs.lastSelectedCountry = item.code
                countryAdapter.setSelected(item.code)
                loadChannels(triggerAutoSync = true)
            }
        }
        countryStrip.layoutManager = LinearLayoutManager(
            requireContext(),
            if (isTvLayout) RecyclerView.VERTICAL else RecyclerView.HORIZONTAL,
            false
        )
        countryStrip.adapter = countryAdapter
    }

    private fun rebuildCountryItems(activeCount: Int) {
        val ctx = context ?: return
        val enabledCodes = app.repository.getEnabledCountryCodes().ifEmpty {
            CountryCatalog.pinnedDefaults.map { it.code }
        }
        val countStr = if (activeCount > 0) ctx.getString(R.string.channels_count, activeCount) else ""

        val list = mutableListOf<CountryCircleItem>()
        list.add(
            CountryCircleItem(
                code = CountryCatalog.CODE_FAVORITES,
                label = ctx.getString(R.string.filter_favorites),
                flagRes = R.drawable.ic_star_filled,
                countText = if (selectedCountry == CountryCatalog.CODE_FAVORITES) countStr else ""
            )
        )
        list.add(
            CountryCircleItem(
                code = CountryCatalog.CODE_RECENT,
                label = ctx.getString(R.string.filter_recent),
                flagRes = R.drawable.ic_history,
                countText = if (selectedCountry == CountryCatalog.CODE_RECENT) countStr else ""
            )
        )
        enabledCodes.forEach { code ->
            CountryCatalog.findByCode(code)?.let { src ->
                list.add(
                    CountryCircleItem(
                        code = src.code,
                        label = ctx.getString(src.nameRes),
                        flagRes = src.flagRes,
                        countText = if (selectedCountry.equals(src.code, true)) countStr else ""
                    )
                )
            }
        }
        list.add(
            CountryCircleItem(
                code = ACTION_MORE,
                label = ctx.getString(R.string.add_country),
                flagRes = R.drawable.ic_add,
                isAction = true
            )
        )
        countryAdapter.submit(list, selectedCountry)
        activeCountryTitle.text = labelForCountry(selectedCountry)
    }

    private fun labelForCountry(code: String): String {
        val ctx = context ?: return code
        return when (code.uppercase()) {
            CountryCatalog.CODE_FAVORITES -> ctx.getString(R.string.filter_favorites)
            CountryCatalog.CODE_RECENT -> ctx.getString(R.string.filter_recent)
            CountryCatalog.CODE_CUSTOM -> ctx.getString(R.string.settings_custom_playlists)
            else -> CountryCatalog.findByCode(code)?.let { ctx.getString(it.nameRes) } ?: code
        }
    }

    private fun setupChannelList() {
        channelAdapter = ChannelRowAdapter(
            onClick = { channel -> openPlayer(channel) },
            onLongClick = { channel -> toggleFavorite(channel) },
            onFocused = { channel -> updateSpotlight(channel) }
        )
        val chLm = LinearLayoutManager(requireContext())
        if (isTvLayout || DeviceUtils.isLowRamModeActive(requireContext(), app.prefs)) {
            chLm.isItemPrefetchEnabled = false
            channelList.setItemViewCacheSize(2)
        }
        channelList.layoutManager = chLm
        channelList.adapter = channelAdapter
        channelList.itemAnimator = null
    }

    private fun setupControls() {
        btnCategoryFilter.setOnClickListener { showCategoryDialog() }

        btnToggleSearch.setOnClickListener {
            val showing = searchBox.visibility == View.VISIBLE
            if (showing) {
                searchBox.visibility = View.GONE
                searchInput.setText("")
                currentQuery = ""
                loadChannels(triggerAutoSync = false)
            } else {
                searchBox.visibility = View.VISIBLE
                searchInput.requestFocus()
            }
        }

        btnClearSearch.setOnClickListener {
            searchInput.setText("")
            currentQuery = ""
            btnClearSearch.visibility = View.GONE
            loadChannels(triggerAutoSync = false)
        }

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString().orEmpty()
                btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
                searchJob?.cancel()
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(200)
                    currentQuery = query
                    loadChannels(triggerAutoSync = false)
                }
            }
        })

        btnRefresh.setOnClickListener { syncCurrentCountry(force = true) }
    }

    private fun updateCategoryButtonLabel() {
        val catName = getString(selectedCategory.labelRes)
        btnCategoryFilter.text = getString(R.string.filter_category_label, catName)
    }

    private fun showCategoryDialog() {
        val categories = ChannelCategory.entries
        val labels = categories.map { getString(it.labelRes) }.toTypedArray()
        val currentIdx = categories.indexOf(selectedCategory).coerceAtLeast(0)
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.select_category)
            .setSingleChoiceItems(labels, currentIdx) { dialog, which ->
                selectedCategory = categories[which]
                updateCategoryButtonLabel()
                loadChannels(triggerAutoSync = false)
                dialog.dismiss()
            }
            .show()
    }

    private fun loadChannels(triggerAutoSync: Boolean) {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = app.repository.getChannels(selectedCountry, selectedCategory, currentQuery)
            currentChannels = list
            if (view == null) return@launch

            channelAdapter.submitList(list)
            rebuildCountryItems(list.size)

            if (list.isEmpty()) {
                emptyText.visibility = View.VISIBLE
                val isThirdCountry = selectedCountry !in setOf(
                    CountryCatalog.CODE_FAVORITES,
                    CountryCatalog.CODE_RECENT,
                    CountryCatalog.CODE_CUSTOM,
                    CountryCatalog.CODE_IR_SAT,
                    CountryCatalog.CODE_IR,
                    CountryCatalog.CODE_TR,
                    CountryCatalog.CODE_SPORTS,
                    "US", "UK", "DE", "FR", "IT", "ES", "CA"
                ) && currentQuery.isBlank()
                emptyText.setText(
                    when {
                        selectedCountry == CountryCatalog.CODE_FAVORITES -> R.string.empty_favorites
                        selectedCountry == CountryCatalog.CODE_RECENT -> R.string.empty_recent
                        isThirdCountry -> R.string.third_country_note
                        else -> R.string.empty_channels
                    }
                )
            } else {
                emptyText.visibility = View.GONE
                if (isTvLayout && (focusedChannel == null || list.none { it.id == focusedChannel?.id })) {
                    updateSpotlight(list.first())
                }
            }

            if (triggerAutoSync && app.repository.isSyncStale(selectedCountry)) {
                syncCurrentCountry(force = false)
            }
        }
    }

    private fun updateSpotlight(channel: Channel) {
        if (!isTvLayout || context == null) return
        focusedChannel = channel
        val ctx = requireContext()

        spotlightName?.text = channel.name
        spotlightFlag?.setImageResource(CountryCatalog.flagResFor(channel.countryCode))
        spotlightMeta?.text = "${labelForCountry(channel.countryCode)} • ${ctx.getString(channel.category.labelRes)}"
        spotlightServers?.text = if (channel.servers.size > 1) {
            ctx.getString(R.string.servers_count, channel.servers.size)
        } else {
            ctx.getString(R.string.single_server)
        }
        btnSpotlightFav?.setCompoundDrawablesRelativeWithIntrinsicBounds(
            if (channel.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline,
            0, 0, 0
        )

        val initials = channel.name.split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifBlank { "TV" }
        spotlightMonogram?.text = initials
        spotlightMonogram?.visibility = View.VISIBLE

        if (channel.logoUrl.isNotBlank()) {
            spotlightLogo?.visibility = View.VISIBLE
            spotlightLogo?.load(channel.logoUrl) {
                size(240, 160)
                listener(
                    onSuccess = { _, _ -> spotlightMonogram?.visibility = View.INVISIBLE },
                    onError = { _, _ ->
                        spotlightLogo?.visibility = View.INVISIBLE
                        spotlightMonogram?.visibility = View.VISIBLE
                    }
                )
            }
        } else {
            spotlightLogo?.setImageDrawable(null)
            spotlightLogo?.visibility = View.INVISIBLE
        }
    }

    private fun syncCurrentCountry(force: Boolean) {
        val code = selectedCountry
        if (code == CountryCatalog.CODE_FAVORITES || code == CountryCatalog.CODE_RECENT || code == CountryCatalog.CODE_CUSTOM) {
            return
        }
        syncJob?.cancel()
        syncJob = viewLifecycleOwner.lifecycleScope.launch {
            syncProgress.visibility = View.VISIBLE
            val result = app.repository.syncCountry(code)
            if (view != null) syncProgress.visibility = View.INVISIBLE
            result.onSuccess { count ->
                if (code == selectedCountry && view != null) {
                    loadChannels(triggerAutoSync = false)
                    if (force) {
                        Toast.makeText(requireContext(), getString(R.string.sync_complete, count), Toast.LENGTH_SHORT).show()
                    }
                }
            }.onFailure {
                if (force && context != null) {
                    Toast.makeText(requireContext(), getString(R.string.sync_failed), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun toggleFavorite(channel: Channel) {
        viewLifecycleOwner.lifecycleScope.launch {
            val isNowFav = app.repository.toggleFavorite(channel.id)
            val msg = if (isNowFav) R.string.added_favorite else R.string.removed_favorite
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            if (focusedChannel?.id == channel.id) {
                focusedChannel = channel.copy(isFavorite = isNowFav)
                updateSpotlight(focusedChannel!!)
            }
            loadChannels(triggerAutoSync = false)
        }
    }

    private fun openPlayer(channel: Channel) {
        val ids = ArrayList(currentChannels.take(250).map { it.id })
        startActivity(
            Intent(requireContext(), PlayerActivity::class.java).apply {
                putExtra(PlayerActivity.EXTRA_CHANNEL_ID, channel.id)
                putStringArrayListExtra(PlayerActivity.EXTRA_CHANNEL_IDS, ids)
            }
        )
    }

    private fun showCountryPickerDialog() {
        val ctx = requireContext()
        val prevEnabled = app.repository.getEnabledCountryCodes().toSet()
        val enabled = prevEnabled.toMutableSet()
        val cols = if (isTvLayout) 4 else 3
        val rv = RecyclerView(ctx).apply {
            layoutManager = androidx.recyclerview.widget.GridLayoutManager(ctx, cols)
            setPadding(20, 16, 20, 16)
            adapter = CountryPickerAdapter(CountryCatalog.allCountries, enabled) { _, _ -> }
        }
        AlertDialog.Builder(ctx)
            .setTitle(R.string.add_country)
            .setView(rv)
            .setPositiveButton(R.string.apply) { _, _ ->
                for (c in CountryCatalog.allCountries) {
                    app.repository.setCountryEnabled(c.code, enabled.contains(c.code))
                }
                val added = enabled.firstOrNull { it !in prevEnabled }
                if (added != null) {
                    selectedCountry = added
                    app.prefs.lastSelectedCountry = added
                } else if (selectedCountry !in enabled && selectedCountry != CountryCatalog.CODE_FAVORITES && selectedCountry != CountryCatalog.CODE_RECENT) {
                    selectedCountry = enabled.firstOrNull() ?: CountryCatalog.CODE_FAVORITES
                    app.prefs.lastSelectedCountry = selectedCountry
                }
                rebuildCountryItems(currentChannels.size)
                loadChannels(triggerAutoSync = true)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    companion object {
        private const val ACTION_MORE = "__MORE__"
    }
}
