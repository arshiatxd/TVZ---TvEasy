package com.tveasy.app.ui.player

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.appcompat.app.AlertDialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.databinding.ActivityPlayerBinding
import com.tveasy.app.model.Channel
import com.tveasy.app.model.CountryCatalog
import com.tveasy.app.model.ServerStream
import com.tveasy.app.ui.BaseActivity
import com.tveasy.app.util.DeviceUtils
import com.tveasy.app.util.ViewUtils
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class PlayerActivity : BaseActivity() {

    private lateinit var binding: ActivityPlayerBinding
    private lateinit var app: TvEasyApp

    private var player: ExoPlayer? = null
    private var trackSelector: DefaultTrackSelector? = null

    private var channelListIds: List<String> = emptyList()
    private var currentChannelPos: Int = 0
    private var currentChannel: Channel? = null
    private var isDirectStream: Boolean = false
    private var failover: ServerFailoverController? = null

    private var isUserPaused: Boolean = false
    private var isMuted: Boolean = false
    private val handler = Handler(Looper.getMainLooper())
    private var aspectIndex = 0
    private val aspectModes = intArrayOf(
        AspectRatioFrameLayout.RESIZE_MODE_FIT,
        AspectRatioFrameLayout.RESIZE_MODE_FILL,
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM,
        AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
    )
    private val aspectLabelRes = intArrayOf(
        R.string.aspect_fit,
        R.string.aspect_fill,
        R.string.aspect_zoom,
        R.string.aspect_16_9
    )

    private val hideHudRunnable = Runnable {
        if (!isUserPaused) {
            binding.hudOverlay.visibility = View.GONE
        }
    }

    private val bufferingTimeoutRunnable = Runnable {
        if (!isUserPaused) {
            triggerFailover(isImmediate = false)
        }
    }

    private val markWorkingRunnable = Runnable {
        val ch = currentChannel ?: return@Runnable
        val ctrl = failover ?: return@Runnable
        ctrl.markWorking()
        if (!isDirectStream) {
            lifecycleScope.launch {
                app.repository.saveWorkingServer(ch.id, ctrl.currentIndex)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hideSystemBars()
        ViewUtils.applyCircleClip(binding.hudFlag)

        app = application as TvEasyApp
        bindControls()
        initPlayer()

        val directUrl = intent.getStringExtra(EXTRA_DIRECT_URL)
        if (!directUrl.isNullOrBlank()) {
            isDirectStream = true
            val title = intent.getStringExtra(EXTRA_DIRECT_TITLE).orEmpty().ifBlank { "Stream" }
            val directChannel = Channel(
                id = "DIRECT:$directUrl",
                name = title,
                normalizedKey = "direct",
                countryCode = "SPORTS",
                servers = listOf(
                    ServerStream(
                        url = directUrl,
                        label = "Sniffed Stream",
                        sourceName = "WebPortal",
                        userAgent = intent.getStringExtra(EXTRA_USER_AGENT),
                        referer = intent.getStringExtra(EXTRA_REFERER)
                    )
                )
            )
            binding.btnHudFav.visibility = View.GONE
            binding.btnPrevChannel.visibility = View.GONE
            binding.btnNextChannel.visibility = View.GONE
            playChannel(directChannel, directCookie = intent.getStringExtra(EXTRA_COOKIE))
        } else {
            val channelId = intent.getStringExtra(EXTRA_CHANNEL_ID) ?: run {
                finish()
                return
            }
            channelListIds = intent.getStringArrayListExtra(EXTRA_CHANNEL_IDS) ?: listOf(channelId)
            currentChannelPos = channelListIds.indexOf(channelId).coerceAtLeast(0)
            loadAndPlayChannelById(channelId)
        }
    }

    override fun onStart() {
        super.onStart()
        if (!isUserPaused) {
            player?.playWhenReady = true
        }
    }

    override fun onStop() {
        super.onStop()
        cancelTimers()
        player?.playWhenReady = false
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelTimers()
        releasePlayer()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, binding.root).let { ctrl ->
            ctrl.hide(WindowInsetsCompat.Type.systemBars())
            ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun initPlayer() {
        val lowRam = DeviceUtils.isLowRamModeActive(this, app.prefs)

        // Enable decoder fallback so Android 8.0 Cortex-A35 TVs decode AAC/HE-AAC/AC3 audio reliably
        val renderersFactory = DefaultRenderersFactory(this)
            .setEnableDecoderFallback(true)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)

        val loadControl = if (lowRam) {
            DefaultLoadControl.Builder()
                .setBufferDurationsMs(4_000, 12_000, 1_500, 3_000)
                .setTargetBufferBytes(12 * 1024 * 1024)
                .setPrioritizeTimeOverSizeThresholds(false)
                .build()
        } else {
            DefaultLoadControl.Builder()
                .setBufferDurationsMs(6_000, 20_000, 1_500, 3_000)
                .build()
        }

        val selector = DefaultTrackSelector(this)
        selector.setParameters(
            selector.buildUponParameters()
                .setExceedAudioConstraintsIfNecessary(true)
                .setExceedRendererCapabilitiesIfNecessary(true)
                .setAllowAudioMixedMimeTypeAdaptiveness(true)
                .setAllowAudioMixedSampleRateAdaptiveness(true)
                .setAllowAudioMixedChannelCountAdaptiveness(true)
        )
        applyQualityCap(selector, app.prefs.maxQuality, lowRam)
        trackSelector = selector

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        val exo = ExoPlayer.Builder(this, renderersFactory)
            .setLoadControl(loadControl)
            .setTrackSelector(selector)
            .setAudioAttributes(audioAttributes, true)
            .build()
        exo.volume = 1.0f

        exo.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        if (!isUserPaused) {
                            binding.loadingOverlay.visibility = View.VISIBLE
                            scheduleBufferingTimeout()
                        }
                    }
                    Player.STATE_READY -> {
                        binding.loadingOverlay.visibility = View.GONE
                        binding.errorOverlay.visibility = View.GONE
                        handler.removeCallbacks(bufferingTimeoutRunnable)
                        if (!isUserPaused) {
                            handler.removeCallbacks(markWorkingRunnable)
                            handler.postDelayed(markWorkingRunnable, 3_000L)
                        }
                    }
                    Player.STATE_ENDED -> {
                        if (!isUserPaused) {
                            triggerFailover(isImmediate = true)
                        }
                    }
                    Player.STATE_IDLE -> Unit
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updatePlayPauseIcon()
            }

            override fun onPlayerError(error: PlaybackException) {
                handler.removeCallbacks(bufferingTimeoutRunnable)
                handler.removeCallbacks(markWorkingRunnable)
                if (!isUserPaused) {
                    triggerFailover(isImmediate = true)
                }
            }
        })

        player = exo
        binding.playerView.player = exo
    }

    private fun applyQualityCap(selector: DefaultTrackSelector, quality: String, lowRam: Boolean) {
        val builder = selector.buildUponParameters()
        when (quality.uppercase()) {
            "720P" -> builder.setMaxVideoSize(1280, 720)
            "1080P" -> builder.setMaxVideoSize(1920, 1080)
            "MAX" -> builder.clearVideoSizeConstraints()
            else -> {
                if (lowRam) builder.setMaxVideoSize(1920, 1080) else builder.clearVideoSizeConstraints()
            }
        }
        selector.setParameters(builder)
    }

    private fun loadAndPlayChannelById(channelId: String) {
        lifecycleScope.launch {
            val ch = app.repository.getChannelById(channelId)
            if (ch == null) {
                Toast.makeText(this@PlayerActivity, R.string.all_servers_failed, Toast.LENGTH_SHORT).show()
                return@launch
            }
            app.repository.recordWatch(ch.id)
            playChannel(ch)
        }
    }

    private fun playChannel(channel: Channel, directCookie: String? = null) {
        isUserPaused = false
        currentChannel = channel
        val ctrl = ServerFailoverController(
            serverCount = channel.servers.size,
            initialIndex = channel.lastWorkingServerIndex,
            autoFailoverEnabled = app.prefs.autoFailover
        )
        failover = ctrl

        updateHudInfo()
        updatePlayPauseIcon()
        binding.errorOverlay.visibility = View.GONE
        playServerAt(ctrl.currentIndex, directCookie)
        showHud(focusControls = true)
    }

    private fun playServerAt(index: Int, directCookie: String? = null) {
        val ch = currentChannel ?: return
        val exo = player ?: return
        val stream = ch.servers.getOrNull(index) ?: return

        isUserPaused = false
        handler.removeCallbacks(bufferingTimeoutRunnable)
        handler.removeCallbacks(markWorkingRunnable)

        binding.errorOverlay.visibility = View.GONE
        binding.loadingOverlay.visibility = View.VISIBLE
        binding.loadingText.text = getString(R.string.server_switching, index + 1, ch.servers.size)
        updateHudInfo()
        updatePlayPauseIcon()

        val dsFactory = app.network.createExoPlayerDataSourceFactory(
            userAgent = stream.userAgent,
            referer = stream.referer,
            cookie = directCookie
        )
        val mediaSourceFactory = DefaultMediaSourceFactory(dsFactory)
        val mediaItem = MediaItem.fromUri(stream.url)
        val mediaSource = mediaSourceFactory.createMediaSource(mediaItem)

        exo.stop()
        exo.volume = if (isMuted) 0f else 1f
        exo.setMediaSource(mediaSource)
        exo.prepare()
        exo.playWhenReady = true
        scheduleBufferingTimeout()
    }

    private fun scheduleBufferingTimeout() {
        handler.removeCallbacks(bufferingTimeoutRunnable)
        if (!isUserPaused && app.prefs.autoFailover && (currentChannel?.servers?.size ?: 0) > 1) {
            handler.postDelayed(bufferingTimeoutRunnable, app.prefs.failoverTimeoutSeconds * 1000L)
        }
    }

    private fun triggerFailover(isImmediate: Boolean) {
        val ctrl = failover ?: return
        when (val action = ctrl.onFailure(isImmediate)) {
            is ServerFailoverController.FailoverAction.SwitchTo -> {
                playServerAt(action.serverIndex)
            }
            is ServerFailoverController.FailoverAction.AllServersFailed -> {
                binding.loadingOverlay.visibility = View.GONE
                binding.errorOverlay.visibility = View.VISIBLE
                binding.btnErrorRetry.requestFocus()
            }
            is ServerFailoverController.FailoverAction.StayOnCurrent -> Unit
        }
    }

    private fun bindControls() {
        binding.playerRoot.setOnClickListener { toggleHud() }
        binding.btnBackHud.setOnClickListener { finish() }

        binding.btnPrevChannel.setOnClickListener {
            zapChannel(-1)
            resetHudTimer()
        }
        binding.btnPlayPause.setOnClickListener {
            togglePlayPause()
        }
        binding.btnNextChannel.setOnClickListener {
            zapChannel(1)
            resetHudTimer()
        }
        binding.btnMute.setOnClickListener {
            toggleMute()
            resetHudTimer()
        }

        binding.btnHudServers.setOnClickListener { showServersDialog() }
        binding.btnHudQuality.setOnClickListener { showQualityAndAudioDialog() }
        binding.btnHudAspect.setOnClickListener { cycleAspectRatio() }
        binding.btnHudFav.setOnClickListener { toggleFavorite() }
        binding.btnHudReload.setOnClickListener {
            failover?.let { playServerAt(it.currentIndex) }
        }

        binding.btnErrorRetry.setOnClickListener {
            failover?.let { playServerAt(it.resetAll()) }
        }
        binding.btnErrorPickServer.setOnClickListener { showServersDialog() }
        binding.btnErrorBack.setOnClickListener { finish() }
    }

    private fun togglePlayPause() {
        val exo = player ?: return
        isUserPaused = !isUserPaused
        if (isUserPaused) {
            exo.playWhenReady = false
            handler.removeCallbacks(bufferingTimeoutRunnable)
            handler.removeCallbacks(hideHudRunnable)
            binding.loadingOverlay.visibility = View.GONE
            binding.hudOverlay.visibility = View.VISIBLE
        } else {
            exo.playWhenReady = true
            exo.volume = if (isMuted) 0f else 1f
            resetHudTimer()
        }
        updatePlayPauseIcon()
    }

    private fun updatePlayPauseIcon() {
        binding.btnPlayPause.setImageResource(
            if (isUserPaused) R.drawable.ic_play else R.drawable.ic_pause
        )
    }

    private fun toggleMute() {
        isMuted = !isMuted
        player?.volume = if (isMuted) 0f else 1f
        binding.btnMute.setImageResource(
            if (isMuted) R.drawable.ic_volume_off else R.drawable.ic_volume_up
        )
    }

    private fun showHud(focusControls: Boolean) {
        binding.hudOverlay.visibility = View.VISIBLE
        if (focusControls) {
            binding.btnPlayPause.post { binding.btnPlayPause.requestFocus() }
        }
        resetHudTimer()
    }

    private fun toggleHud() {
        if (binding.hudOverlay.visibility == View.VISIBLE && !isUserPaused) {
            binding.hudOverlay.visibility = View.GONE
            handler.removeCallbacks(hideHudRunnable)
        } else {
            showHud(focusControls = true)
        }
    }

    private fun resetHudTimer() {
        handler.removeCallbacks(hideHudRunnable)
        if (!isUserPaused) {
            handler.postDelayed(hideHudRunnable, 6_000L)
        }
    }

    private fun updateHudInfo() {
        val ch = currentChannel ?: return
        val ctrl = failover ?: return
        binding.hudChannelName.text = ch.name
        binding.hudFlag.setImageResource(CountryCatalog.flagResFor(ch.countryCode))
        val srvText = getString(R.string.server_label, ctrl.currentIndex + 1, ch.servers.size)
        binding.hudServerBadge.text = srvText
        binding.btnHudServers.text = "${ctrl.currentIndex + 1}/${ch.servers.size}"
        binding.btnHudFav.setImageResource(
            if (ch.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline
        )
    }

    private fun showServersDialog() {
        val ch = currentChannel ?: return
        val ctrl = failover ?: return
        val labels = ch.servers.mapIndexed { idx, srv ->
            val base = getString(R.string.server_item_title, idx + 1)
            val detail = srv.label.ifBlank { srv.sourceName }
            val activeTag = if (idx == ctrl.currentIndex) " [${getString(R.string.server_active)}]" else ""
            if (detail.isNotBlank()) "$base — $detail$activeTag" else "$base$activeTag"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("${ch.name} — ${getString(R.string.btn_servers)}")
            .setSingleChoiceItems(labels, ctrl.currentIndex) { dialog, which ->
                dialog.dismiss()
                playServerAt(ctrl.selectManually(which))
                resetHudTimer()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showQualityAndAudioDialog() {
        val selector = trackSelector ?: return
        val exo = player ?: return

        val items = mutableListOf(
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_auto)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_720)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_1080)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_max)}"
        )
        val audioGroups = mutableListOf<Pair<Tracks.Group, Int>>()
        for (group in exo.currentTracks.groups) {
            if (group.type == C.TRACK_TYPE_AUDIO) {
                for (i in 0 until group.length) {
                    if (group.isTrackSupported(i)) {
                        val fmt = group.getTrackFormat(i)
                        val lang = fmt.language ?: "Track"
                        val label = fmt.label ?: lang
                        val selectedMark = if (group.isTrackSelected(i)) " ✓" else ""
                        items.add("${getString(R.string.audio_track_label)}: $label$selectedMark")
                        audioGroups.add(group to i)
                    }
                }
            }
        }

        val keys = arrayOf("AUTO", "720p", "1080p", "MAX")
        AlertDialog.Builder(this)
            .setTitle(R.string.btn_quality)
            .setItems(items.toTypedArray()) { dialog, which ->
                if (which < 4) {
                    val chosen = keys[which]
                    app.prefs.maxQuality = chosen
                    applyQualityCap(selector, chosen, DeviceUtils.isLowRamModeActive(this, app.prefs))
                    Toast.makeText(this, items[which], Toast.LENGTH_SHORT).show()
                } else {
                    val (grp, trackIdx) = audioGroups[which - 4]
                    selector.setParameters(
                        selector.buildUponParameters()
                            .setOverrideForType(TrackSelectionOverride(grp.mediaTrackGroup, trackIdx))
                    )
                    Toast.makeText(this, items[which], Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
                resetHudTimer()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun cycleAspectRatio() {
        aspectIndex = (aspectIndex + 1) % aspectModes.size
        binding.playerView.resizeMode = aspectModes[aspectIndex]
        Toast.makeText(this, aspectLabelRes[aspectIndex], Toast.LENGTH_SHORT).show()
        resetHudTimer()
    }

    private fun toggleFavorite() {
        val ch = currentChannel ?: return
        if (isDirectStream) return
        lifecycleScope.launch {
            val nowFav = app.repository.toggleFavorite(ch.id)
            currentChannel = ch.copy(isFavorite = nowFav)
            updateHudInfo()
            Toast.makeText(
                this@PlayerActivity,
                if (nowFav) R.string.added_favorite else R.string.removed_favorite,
                Toast.LENGTH_SHORT
            ).show()
            resetHudTimer()
        }
    }

    private fun zapChannel(delta: Int) {
        if (isDirectStream || channelListIds.size <= 1) return
        currentChannelPos = (currentChannelPos + delta + channelListIds.size) % channelListIds.size
        loadAndPlayChannelById(channelListIds[currentChannelPos])
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val hudVisible = binding.hudOverlay.visibility == View.VISIBLE
            val errorVisible = binding.errorOverlay.visibility == View.VISIBLE

            if (hudVisible) resetHudTimer()

            when (event.keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_SPACE -> {
                    togglePlayPause(); return true
                }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                    if (!hudVisible && !errorVisible) {
                        showHud(focusControls = true)
                        return true
                    }
                }
                KeyEvent.KEYCODE_CHANNEL_UP -> {
                    zapChannel(1); return true
                }
                KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                    zapChannel(-1); return true
                }
                KeyEvent.KEYCODE_DPAD_UP -> {
                    if (!hudVisible && !errorVisible) {
                        zapChannel(1); return true
                    }
                }
                KeyEvent.KEYCODE_DPAD_DOWN -> {
                    if (!hudVisible && !errorVisible) {
                        zapChannel(-1); return true
                    }
                }
                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                    if (!hudVisible && !errorVisible) {
                        failover?.let { playServerAt(it.nextServerManual()) }
                        return true
                    }
                }
                KeyEvent.KEYCODE_DPAD_LEFT -> {
                    if (!hudVisible && !errorVisible) {
                        failover?.let { playServerAt(it.prevServerManual()) }
                        return true
                    }
                }
                KeyEvent.KEYCODE_MENU -> {
                    showServersDialog(); return true
                }
                KeyEvent.KEYCODE_BACK -> {
                    if (hudVisible && !isUserPaused) {
                        binding.hudOverlay.visibility = View.GONE
                        return true
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun cancelTimers() {
        handler.removeCallbacks(hideHudRunnable)
        handler.removeCallbacks(bufferingTimeoutRunnable)
        handler.removeCallbacks(markWorkingRunnable)
    }

    private fun releasePlayer() {
        binding.playerView.player = null
        player?.release()
        player = null
        trackSelector = null
    }

    companion object {
        const val EXTRA_CHANNEL_ID = "channel_id"
        const val EXTRA_CHANNEL_IDS = "channel_ids"
        const val EXTRA_DIRECT_URL = "direct_url"
        const val EXTRA_DIRECT_TITLE = "direct_title"
        const val EXTRA_REFERER = "referer"
        const val EXTRA_USER_AGENT = "user_agent"
        const val EXTRA_COOKIE = "cookie"
    }
}
