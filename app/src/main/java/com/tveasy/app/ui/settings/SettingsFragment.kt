package com.tveasy.app.ui.settings

import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.Coil
import coil.annotation.ExperimentalCoilApi
import com.tveasy.app.BuildConfig
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.data.GithubM3uResolver
import com.tveasy.app.data.GithubM3uResult
import com.tveasy.app.data.PrefsManager
import com.tveasy.app.databinding.FragmentSettingsBinding
import com.tveasy.app.model.ChannelCategory
import com.tveasy.app.ui.player.AudioRouteFixer
import com.tveasy.app.update.UpdateDialogController
import com.tveasy.app.util.DeviceUtils
import com.tveasy.app.util.ThemeHelper
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var app: TvEasyApp

    private val downloadFolderPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri != null) {
                try {
                    val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    requireContext().contentResolver.takePersistableUriPermission(uri, flags)
                } catch (_: Exception) {
                }
                app.prefs.customDownloadTreeUri = uri.toString()
                refreshLabels()
            }
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        app = requireActivity().application as TvEasyApp

        refreshLabels()
        bindActions()
        renderCustomPlaylists()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun refreshLabels() {
        val prefs = app.prefs
        val ctx = requireContext()
        binding.rowSweetfoxUrl.text = "${getString(R.string.settings_sweetfox_url)}: ${prefs.sweetfoxUrl}"
        binding.rowPpvUrl.text = "${getString(R.string.settings_ppv_url)}: ${prefs.ppvUrl}"
        binding.switchPreferIranHalfPrice.isChecked = prefs.preferIranHalfPrice
        binding.switchDoh.isChecked = prefs.dohEnabled
        binding.switchWebDohProxy.isChecked = prefs.webDohProxyEnabled

        val proxyLabel = if (prefs.proxyType == PrefsManager.ProxyType.NONE || prefs.proxyHost.isBlank()) {
            getString(R.string.settings_proxy_none)
        } else {
            "${prefs.proxyType.value} • ${prefs.proxyHost}:${prefs.proxyPort}"
        }
        binding.rowProxy.text = "${getString(R.string.settings_proxy)}: $proxyLabel"
        binding.rowUserAgent.text = "${getString(R.string.settings_user_agent)}: ${prefs.customUserAgent.take(48)}…"

        binding.switchAutoFailover.isChecked = prefs.autoFailover
        binding.switchAutoHandoff.isChecked = prefs.tvAutoHandoffStream
        binding.rowFailoverTimeout.text =
            "${getString(R.string.settings_failover_timeout)}: ${getString(R.string.settings_failover_seconds, prefs.failoverTimeoutSeconds)}"
        val engineLabel = when (prefs.playerEngine) {
            PrefsManager.PlayerEngine.LIBVLC_OPENSL -> getString(R.string.engine_vlc_opensl)
            PrefsManager.PlayerEngine.LIBVLC_AUDIOTRACK -> getString(R.string.engine_vlc_audiotrack)
            PrefsManager.PlayerEngine.EXO_TV_SAFE -> getString(R.string.engine_exo_tv_safe)
            PrefsManager.PlayerEngine.EXO_DEFAULT -> getString(R.string.engine_exo_default)
            PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER -> getString(R.string.engine_system_mp)
        }
        binding.rowPlayerEngine.text = "${getString(R.string.settings_player_engine)}: $engineLabel"
        binding.rowMaxQuality.text = "${getString(R.string.settings_max_quality)}: ${prefs.maxQuality}"
        binding.creditGithubLink.paintFlags = binding.creditGithubLink.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        val hwLow = DeviceUtils.isHardwareLowRam(ctx)
        val lowRamText = when (prefs.lowRamMode) {
            PrefsManager.LowRamMode.AUTO -> getString(R.string.settings_low_ram_auto, getString(if (hwLow) R.string.state_on else R.string.state_off))
            PrefsManager.LowRamMode.FORCE_ON -> getString(R.string.settings_low_ram_on)
            PrefsManager.LowRamMode.OFF -> getString(R.string.settings_low_ram_off)
        }
        binding.rowLowRam.text = "${getString(R.string.settings_low_ram)}: $lowRamText"

        val themeLabel = when (prefs.themeMode) {
            PrefsManager.AppThemeMode.DARK -> getString(R.string.theme_dark)
            PrefsManager.AppThemeMode.LIGHT -> getString(R.string.theme_light)
            PrefsManager.AppThemeMode.SYSTEM -> getString(R.string.theme_system)
        }
        binding.rowTheme.text = "${getString(R.string.settings_theme)}: $themeLabel"
        val fontPct = (prefs.fontScale * 100).toInt()
        binding.rowFontSize.text = "${getString(R.string.settings_font_size)}: $fontPct%"
        val dlFolderLabel = if (prefs.customDownloadTreeUri.isBlank()) {
            getString(R.string.download_folder_default)
        } else {
            Uri.decode(prefs.customDownloadTreeUri.substringAfterLast(':')).ifBlank { prefs.customDownloadTreeUri }
        }
        binding.rowDownloadFolder.text = "${getString(R.string.settings_download_folder)}: $dlFolderLabel"
        val langName = if (prefs.language == "en") getString(R.string.lang_en) else getString(R.string.lang_fa)
        binding.rowLanguage.text = "${getString(R.string.settings_language)}: $langName"

        val ramMb = DeviceUtils.getTotalRamMb(ctx)
        val mode = getString(if (DeviceUtils.isTv(ctx)) R.string.mode_tv else R.string.mode_phone)
        val activeLow = getString(if (DeviceUtils.isLowRamModeActive(ctx, prefs)) R.string.state_on else R.string.state_off)
        val ver = getString(R.string.version_label, BuildConfig.VERSION_NAME)
        val flavorTag = if (BuildConfig.IS_TV_FLAVOR) "TV" else "Phone"
        binding.rowCheckUpdate.text = "${getString(R.string.settings_check_update)} ($ver • $flavorTag)"
        binding.deviceInfoText.text = "$ver ($flavorTag) • " + getString(R.string.device_info_format, ramMb, mode, activeLow, Build.VERSION.RELEASE)
    }

    private fun bindActions() {
        binding.rowAddM3u.setOnClickListener { showAddM3uDialog() }
        binding.rowAddChannel.setOnClickListener { showAddChannelDialog() }
        binding.rowSyncAll.setOnClickListener { syncAllEnabled() }

        binding.rowSweetfoxUrl.setOnClickListener {
            showEditTextDialog(R.string.settings_sweetfox_url, app.prefs.sweetfoxUrl) {
                app.prefs.sweetfoxUrl = it
                refreshLabels()
            }
        }
        binding.rowPpvUrl.setOnClickListener {
            showEditTextDialog(R.string.settings_ppv_url, app.prefs.ppvUrl) {
                app.prefs.ppvUrl = it
                refreshLabels()
            }
        }
        binding.rowResetUrls.setOnClickListener {
            app.prefs.resetPortalUrls()
            refreshLabels()
        }

        binding.rowPreferIranHalfPrice.setOnClickListener {
            app.prefs.preferIranHalfPrice = !app.prefs.preferIranHalfPrice
            refreshLabels()
            viewLifecycleOwner.lifecycleScope.launch {
                app.repository.resortCachedServersByTrafficPreference()
            }
        }
        binding.rowDohToggle.setOnClickListener {
            app.prefs.dohEnabled = !app.prefs.dohEnabled
            app.network.rebuild()
            refreshLabels()
        }
        binding.rowWebDohProxy.setOnClickListener {
            app.prefs.webDohProxyEnabled = !app.prefs.webDohProxyEnabled
            refreshLabels()
        }
        binding.rowProxy.setOnClickListener { showProxyDialog() }
        binding.rowUserAgent.setOnClickListener {
            showEditTextDialog(R.string.settings_user_agent, app.prefs.customUserAgent) {
                app.prefs.customUserAgent = it
                refreshLabels()
            }
        }

        binding.rowAutoFailover.setOnClickListener {
            app.prefs.autoFailover = !app.prefs.autoFailover
            refreshLabels()
        }
        binding.rowFailoverTimeout.setOnClickListener { showTimeoutDialog() }
        binding.rowPlayerEngine.setOnClickListener { showPlayerEngineDialog() }
        binding.rowAudioDiagnostic.setOnClickListener { showAudioDiagnosticDialog() }
        binding.rowAutoHandoff.setOnClickListener {
            app.prefs.tvAutoHandoffStream = !app.prefs.tvAutoHandoffStream
            refreshLabels()
        }
        binding.rowMaxQuality.setOnClickListener { showMaxQualityDialog() }
        binding.rowLowRam.setOnClickListener { showLowRamDialog() }
        binding.rowDownloadFolder.setOnClickListener { showDownloadFolderDialog() }
        binding.rowClearCache.setOnClickListener { clearCache() }
        binding.rowTheme.setOnClickListener { showThemeDialog() }
        binding.rowFontSize.setOnClickListener { showFontSizeDialog() }
        binding.rowLanguage.setOnClickListener { showLanguageDialog() }
        binding.rowCheckUpdate.setOnClickListener { checkForUpdatesManually() }
        binding.rowGithubCredit.setOnClickListener { openGithubRepo() }
    }

    private fun showFontSizeDialog() {
        val ctx = requireContext()
        val d = resources.displayMetrics.density
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((20 * d).toInt(), (14 * d).toInt(), (20 * d).toInt(), (8 * d).toInt())
        }

        var selectedPct = (((app.prefs.fontScale * 100f) / 5f).toInt() * 5).coerceIn(60, 200)
        val readout = TextView(ctx).apply {
            text = "${getString(R.string.font_custom_label)}: $selectedPct%"
            textSize = 15f
            setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
            setPadding(0, 0, 0, (8 * d).toInt())
        }
        val seekBar = SeekBar(ctx).apply {
            max = 28 // 60% .. 200% in 5% steps
            progress = ((selectedPct - 60) / 5).coerceIn(0, 28)
        }
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                selectedPct = 60 + progress * 5
                readout.text = "${getString(R.string.font_custom_label)}: $selectedPct%"
            }
            override fun onStartTrackingTouch(sb: SeekBar?) = Unit
            override fun onStopTrackingTouch(sb: SeekBar?) = Unit
        })

        val presetsRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, (12 * d).toInt(), 0, (4 * d).toInt())
        }
        for (preset in intArrayOf(75, 100, 125, 150, 175)) {
            val btn = TextView(ctx).apply {
                text = "$preset%"
                textSize = 12f
                gravity = Gravity.CENTER
                setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
                setBackgroundResource(R.drawable.bg_focusable_chip)
                setPadding((10 * d).toInt(), (8 * d).toInt(), (10 * d).toInt(), (8 * d).toInt())
                isFocusable = true
                isClickable = true
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = (4 * d).toInt()
                }
                setOnClickListener {
                    selectedPct = preset
                    seekBar.progress = ((preset - 60) / 5).coerceIn(0, 28)
                    readout.text = "${getString(R.string.font_custom_label)}: $selectedPct%"
                }
            }
            presetsRow.addView(btn)
        }

        container.addView(readout)
        container.addView(seekBar)
        container.addView(presetsRow)

        AlertDialog.Builder(ctx)
            .setTitle(R.string.settings_font_size)
            .setView(container)
            .setPositiveButton(R.string.save) { dialog, _ ->
                app.prefs.fontScale = (selectedPct / 100f).coerceIn(0.60f, 2.00f)
                dialog.dismiss()
                requireActivity().recreate()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showDownloadFolderDialog() {
        val actions = arrayOf(
            getString(R.string.download_folder_choose),
            getString(R.string.download_folder_reset)
        )
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_download_folder)
            .setItems(actions) { dialog, which ->
                dialog.dismiss()
                if (which == 0) {
                    try {
                        downloadFolderPicker.launch(null)
                    } catch (_: Exception) {
                        Toast.makeText(requireContext(), R.string.download_failed, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    app.prefs.customDownloadTreeUri = ""
                    refreshLabels()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun checkForUpdatesManually() {
        val ctx = requireContext()
        Toast.makeText(ctx, R.string.update_checking, Toast.LENGTH_SHORT).show()
        viewLifecycleOwner.lifecycleScope.launch {
            val res = app.updater.checkForUpdate(BuildConfig.VERSION_NAME, BuildConfig.IS_TV_FLAVOR)
            if (_binding == null) return@launch
            res.onSuccess { info ->
                if (info != null) {
                    UpdateDialogController.showUpdateAvailable(ctx, viewLifecycleOwner.lifecycleScope, app, info)
                } else {
                    Toast.makeText(ctx, getString(R.string.update_up_to_date, "v${BuildConfig.VERSION_NAME}"), Toast.LENGTH_SHORT).show()
                }
            }.onFailure {
                Toast.makeText(ctx, R.string.update_check_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun renderCustomPlaylists() {
        val container = binding.customPlaylistsContainer
        container.removeAllViews()
        val ctx = requireContext()
        val playlists = app.repository.getCustomPlaylists()
        if (playlists.isEmpty()) {
            val tv = TextView(ctx).apply {
                text = getString(R.string.settings_no_custom_playlists)
                setTextColor(ContextCompat.getColor(ctx, R.color.text_muted))
                textSize = 12f
                setPadding(16, 8, 16, 8)
            }
            container.addView(tv)
            return
        }
        playlists.forEach { pl ->
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(12, 8, 12, 8)
            }
            val title = TextView(ctx).apply {
                text = "${pl.name} (${pl.channelCount})\n${pl.url}"
                setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val deleteBtn = TextView(ctx).apply {
                text = getString(R.string.delete)
                setTextColor(ContextCompat.getColor(ctx, R.color.danger))
                textSize = 12f
                setPadding(16, 8, 16, 8)
                isFocusable = true
                isClickable = true
                setBackgroundResource(R.drawable.bg_focusable_nav)
                setOnClickListener {
                    app.repository.deleteCustomPlaylist(pl.id)
                    renderCustomPlaylists()
                }
            }
            row.addView(title)
            row.addView(deleteBtn)
            container.addView(row)
        }
    }

    private fun showAddM3uDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 24, 40, 12)
        }
        val nameInput = EditText(ctx).apply { hint = getString(R.string.playlist_name_hint) }
        val urlInput = EditText(ctx).apply { hint = getString(R.string.github_m3u_hint) }
        layout.addView(nameInput)
        layout.addView(urlInput)

        AlertDialog.Builder(ctx)
            .setTitle(R.string.settings_add_m3u)
            .setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                val rawUrl = urlInput.text.toString().trim()
                val name = nameInput.text.toString().trim()
                if (!rawUrl.startsWith("http://", true) && !rawUrl.startsWith("https://", true)) {
                    Toast.makeText(ctx, R.string.invalid_url, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                Toast.makeText(ctx, R.string.syncing, Toast.LENGTH_SHORT).show()
                viewLifecycleOwner.lifecycleScope.launch {
                    val gh = GithubM3uResolver.resolve(rawUrl, app.network)
                    when (gh) {
                        is GithubM3uResult.Discovered -> {
                            if (gh.files.isEmpty()) {
                                Toast.makeText(ctx, R.string.sync_failed, Toast.LENGTH_SHORT).show()
                                return@launch
                            }
                            val labels = gh.files.map { it.name }.toTypedArray()
                            AlertDialog.Builder(ctx)
                                .setTitle(gh.repoName)
                                .setItems(labels) { d, which ->
                                    d.dismiss()
                                    val pick = gh.files[which]
                                    viewLifecycleOwner.lifecycleScope.launch {
                                        val r = app.repository.addCustomPlaylist(pick.name, pick.rawUrl)
                                        r.onSuccess { c ->
                                            Toast.makeText(ctx, getString(R.string.sync_complete, c), Toast.LENGTH_SHORT).show()
                                            renderCustomPlaylists()
                                        }.onFailure { Toast.makeText(ctx, R.string.sync_failed, Toast.LENGTH_SHORT).show() }
                                    }
                                }
                                .setNegativeButton(R.string.cancel, null)
                                .show()
                        }
                        is GithubM3uResult.RawUrl -> {
                            val res = app.repository.addCustomPlaylist(name.ifBlank { gh.suggestedName }, gh.url)
                            res.onSuccess { count ->
                                Toast.makeText(ctx, getString(R.string.sync_complete, count), Toast.LENGTH_SHORT).show()
                                renderCustomPlaylists()
                            }.onFailure { Toast.makeText(ctx, R.string.sync_failed, Toast.LENGTH_SHORT).show() }
                        }
                        null -> {
                            val res = app.repository.addCustomPlaylist(name.ifBlank { "My M3U" }, rawUrl)
                            res.onSuccess { count ->
                                Toast.makeText(ctx, getString(R.string.sync_complete, count), Toast.LENGTH_SHORT).show()
                                renderCustomPlaylists()
                            }.onFailure { Toast.makeText(ctx, R.string.sync_failed, Toast.LENGTH_SHORT).show() }
                        }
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
        layout.addView(nameInput)
        layout.addView(urlsInput)
        layout.addView(logoInput)

        AlertDialog.Builder(ctx)
            .setTitle(R.string.settings_add_channel)
            .setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                val name = nameInput.text.toString().trim()
                val urls = urlsInput.text.toString().lines().map { it.trim() }
                    .filter { it.startsWith("http://", true) || it.startsWith("https://", true) }
                if (name.isBlank() || urls.isEmpty()) {
                    Toast.makeText(ctx, R.string.invalid_url, Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                viewLifecycleOwner.lifecycleScope.launch {
                    app.repository.addCustomChannel(name, urls, logoInput.text.toString(), ChannelCategory.GENERAL)
                    Toast.makeText(ctx, R.string.channel_added, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun syncAllEnabled() {
        val ctx = requireContext()
        Toast.makeText(ctx, R.string.syncing, Toast.LENGTH_SHORT).show()
        viewLifecycleOwner.lifecycleScope.launch {
            var total = 0
            app.repository.getEnabledCountryCodes().forEach { code ->
                app.repository.syncCountry(code).onSuccess { total += it }
            }
            Toast.makeText(ctx, getString(R.string.sync_complete, total), Toast.LENGTH_SHORT).show()
        }
    }

    private fun showProxyDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 24, 40, 12)
        }
        val group = RadioGroup(ctx).apply { orientation = RadioGroup.HORIZONTAL }
        val rbNone = RadioButton(ctx).apply { text = "NONE"; id = View.generateViewId() }
        val rbHttp = RadioButton(ctx).apply { text = "HTTP"; id = View.generateViewId() }
        val rbSocks = RadioButton(ctx).apply { text = "SOCKS"; id = View.generateViewId() }
        group.addView(rbNone); group.addView(rbHttp); group.addView(rbSocks)
        when (app.prefs.proxyType) {
            PrefsManager.ProxyType.NONE -> rbNone.isChecked = true
            PrefsManager.ProxyType.HTTP -> rbHttp.isChecked = true
            PrefsManager.ProxyType.SOCKS -> rbSocks.isChecked = true
        }
        val hostInput = EditText(ctx).apply {
            hint = getString(R.string.proxy_host_hint)
            setText(app.prefs.proxyHost)
        }
        val portInput = EditText(ctx).apply {
            hint = getString(R.string.proxy_port_hint)
            inputType = InputType.TYPE_CLASS_NUMBER
            if (app.prefs.proxyPort > 0) setText(app.prefs.proxyPort.toString())
        }
        layout.addView(group)
        layout.addView(hostInput)
        layout.addView(portInput)

        AlertDialog.Builder(ctx)
            .setTitle(R.string.settings_proxy)
            .setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                app.prefs.proxyType = when (group.checkedRadioButtonId) {
                    rbHttp.id -> PrefsManager.ProxyType.HTTP
                    rbSocks.id -> PrefsManager.ProxyType.SOCKS
                    else -> PrefsManager.ProxyType.NONE
                }
                app.prefs.proxyHost = hostInput.text.toString().trim()
                app.prefs.proxyPort = portInput.text.toString().toIntOrNull() ?: 0
                app.network.rebuild()
                refreshLabels()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showTimeoutDialog() {
        val options = arrayOf(5, 8, 12, 15, 20)
        val labels = options.map { getString(R.string.settings_failover_seconds, it) }.toTypedArray()
        val currentIdx = options.indexOf(app.prefs.failoverTimeoutSeconds).coerceAtLeast(0)
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_failover_timeout)
            .setSingleChoiceItems(labels, currentIdx) { dialog, which ->
                app.prefs.failoverTimeoutSeconds = options[which]
                refreshLabels()
                dialog.dismiss()
            }
            .show()
    }

    private fun showPlayerEngineDialog() {
        val values = arrayOf(
            PrefsManager.PlayerEngine.LIBVLC_OPENSL,
            PrefsManager.PlayerEngine.LIBVLC_AUDIOTRACK,
            PrefsManager.PlayerEngine.EXO_TV_SAFE,
            PrefsManager.PlayerEngine.EXO_DEFAULT,
            PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER
        )
        val labels = arrayOf(
            getString(R.string.engine_vlc_opensl),
            getString(R.string.engine_vlc_audiotrack),
            getString(R.string.engine_exo_tv_safe),
            getString(R.string.engine_exo_default),
            getString(R.string.engine_system_mp)
        )
        val currentIdx = values.indexOf(app.prefs.playerEngine).coerceAtLeast(0)
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_player_engine)
            .setSingleChoiceItems(labels, currentIdx) { dialog, which ->
                app.prefs.playerEngine = values[which]
                refreshLabels()
                dialog.dismiss()
            }
            .show()
    }

    private fun showAudioDiagnosticDialog() {
        val ctx = requireContext()
        val diag = AudioRouteFixer.getDiagnostics(ctx)
        val actions = arrayOf(
            getString(R.string.audio_test_music_track),
            getString(R.string.audio_test_legacy_track),
            getString(R.string.audio_test_tone_gen)
        )
        AlertDialog.Builder(ctx)
            .setTitle(R.string.settings_audio_diagnostic)
            .setMessage(diag)
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> AudioRouteFixer.playTestToneAudioTrack(useLegacyStream = false, sampleRate = 48_000)
                    1 -> AudioRouteFixer.playTestToneAudioTrack(useLegacyStream = true, sampleRate = 48_000)
                    2 -> AudioRouteFixer.playTestToneGenerator()
                }
                Toast.makeText(ctx, R.string.audio_test_playing, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.done, null)
            .show()
    }

    private fun openGithubRepo() {
        val ctx = requireContext()
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/arshiatxd/TVZ---TvEasy")))
        } catch (_: Exception) {
            Toast.makeText(ctx, R.string.web_no_browser, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showMaxQualityDialog() {
        val options = arrayOf("AUTO", "480p", "720p", "1080p", "MAX")
        val currentIdx = options.indexOfFirst { it.equals(app.prefs.maxQuality, ignoreCase = true) }.coerceAtLeast(0)
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_max_quality)
            .setSingleChoiceItems(options, currentIdx) { dialog, which ->
                app.prefs.maxQuality = options[which]
                refreshLabels()
                dialog.dismiss()
            }
            .show()
    }

    private fun showLowRamDialog() {
        val labels = arrayOf(
            getString(R.string.settings_low_ram_auto, getString(if (DeviceUtils.isHardwareLowRam(requireContext())) R.string.state_on else R.string.state_off)),
            getString(R.string.settings_low_ram_on),
            getString(R.string.settings_low_ram_off)
        )
        val values = arrayOf(PrefsManager.LowRamMode.AUTO, PrefsManager.LowRamMode.FORCE_ON, PrefsManager.LowRamMode.OFF)
        val currentIdx = values.indexOf(app.prefs.lowRamMode).coerceAtLeast(0)
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_low_ram)
            .setSingleChoiceItems(labels, currentIdx) { dialog, which ->
                app.prefs.lowRamMode = values[which]
                refreshLabels()
                dialog.dismiss()
            }
            .show()
    }

    private fun showThemeDialog() {
        val values = arrayOf(
            PrefsManager.AppThemeMode.DARK,
            PrefsManager.AppThemeMode.LIGHT,
            PrefsManager.AppThemeMode.SYSTEM
        )
        val labels = arrayOf(
            getString(R.string.theme_dark),
            getString(R.string.theme_light),
            getString(R.string.theme_system)
        )
        val currentIdx = values.indexOf(app.prefs.themeMode).coerceAtLeast(0)
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_theme)
            .setSingleChoiceItems(labels, currentIdx) { dialog, which ->
                val chosen = values[which]
                if (chosen != app.prefs.themeMode) {
                    app.prefs.themeMode = chosen
                    dialog.dismiss()
                    ThemeHelper.apply(chosen)
                } else {
                    dialog.dismiss()
                }
            }
            .show()
    }

    private fun showLanguageDialog() {
        val labels = arrayOf(getString(R.string.lang_fa), getString(R.string.lang_en))
        val values = arrayOf("fa", "en")
        val currentIdx = if (app.prefs.language == "en") 1 else 0
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.settings_language)
            .setSingleChoiceItems(labels, currentIdx) { dialog, which ->
                val chosen = values[which]
                if (chosen != app.prefs.language) {
                    app.prefs.language = chosen
                    dialog.dismiss()
                    requireActivity().recreate()
                } else {
                    dialog.dismiss()
                }
            }
            .show()
    }

    @OptIn(ExperimentalCoilApi::class)
    private fun clearCache() {
        viewLifecycleOwner.lifecycleScope.launch {
            app.repository.clearCacheAndReseed()
            Coil.imageLoader(requireContext()).memoryCache?.clear()
            Coil.imageLoader(requireContext()).diskCache?.clear()
            Toast.makeText(requireContext(), R.string.settings_cache_cleared, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showEditTextDialog(titleRes: Int, current: String, onSave: (String) -> Unit) {
        val ctx = requireContext()
        val input = EditText(ctx).apply {
            setText(current)
            setPadding(36, 28, 36, 28)
        }
        AlertDialog.Builder(ctx)
            .setTitle(titleRes)
            .setView(input)
            .setPositiveButton(R.string.save) { _, _ -> onSave(input.text.toString().trim()) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
