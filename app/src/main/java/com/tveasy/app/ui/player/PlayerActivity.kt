package com.tveasy.app.ui.player

import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.drawable.Icon
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Rational
import android.view.Gravity
import android.view.KeyEvent
import android.view.SurfaceHolder
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import com.tveasy.app.R
import com.tveasy.app.TvEasyApp
import com.tveasy.app.data.PrefsManager
import com.tveasy.app.databinding.ActivityPlayerBinding
import com.tveasy.app.model.Channel
import com.tveasy.app.model.CountryCatalog
import com.tveasy.app.model.ServerStream
import com.tveasy.app.network.StreamHeaderResolver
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
    private var systemPlayer: MediaPlayer? = null
    private var vlcController: VlcPlayerController? = null
    private val tvReport by lazy { if (DeviceUtils.isTv(this)) TvAudioReport() else null }
    private var started = false
    private var systemPrepared = false
    private var systemSurfaceReady = false
    private var pendingSystemStart: Pair<ServerStream, String?>? = null
    private var systemVideoWidth = 0
    private var systemVideoHeight = 0

    private lateinit var audioFocusController: TvAudioFocusController
    private var activeEngine: PrefsManager.PlayerEngine = PrefsManager.PlayerEngine.EXO_DEFAULT
    private var pipSupported = false
    private var directCookieGlobal: String? = null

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

    private val pipReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                ACTION_PIP_TOGGLE_PLAY -> {
                    togglePlayPause()
                    if (isInPictureInPictureMode) updatePipParams()
                }
                ACTION_PIP_NEXT_CHANNEL -> {
                    zapChannel(1)
                }
            }
        }
    }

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

    private val surfaceCallback = object : SurfaceHolder.Callback {
        override fun surfaceCreated(holder: SurfaceHolder) {
            systemSurfaceReady = true
            systemPlayer?.setDisplay(holder)
            pendingSystemStart?.let { (stream, cookie) ->
                pendingSystemStart = null
                startSystemMediaPlayer(stream, cookie)
            }
        }

        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            applySystemSurfaceAspect()
        }

        override fun surfaceDestroyed(holder: SurfaceHolder) {
            systemSurfaceReady = false
            try {
                systemPlayer?.setDisplay(null)
            } catch (_: Exception) {
                // Safe detach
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
        app.releaseUiMemoryForPlayback()
        audioFocusController = TvAudioFocusController(this)
        volumeControlStream = AudioManager.STREAM_MUSIC
        audioFocusController.acquire(this)
        activeEngine = app.prefs.playerEngine
        pipSupported = !DeviceUtils.isTv(this) &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)

        binding.systemSurfaceView.holder.addCallback(surfaceCallback)
        registerPipReceiver()
        bindControls()
        initActivePlayer()
        handleIntentPayload(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntentPayload(intent)
    }

    private fun handleIntentPayload(targetIntent: Intent) {
        val directUrl = targetIntent.getStringExtra(EXTRA_DIRECT_URL)
        if (!directUrl.isNullOrBlank()) {
            isDirectStream = true
            directCookieGlobal = targetIntent.getStringExtra(EXTRA_COOKIE)
            val title = targetIntent.getStringExtra(EXTRA_DIRECT_TITLE).orEmpty().ifBlank { "Stream" }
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
                        userAgent = targetIntent.getStringExtra(EXTRA_USER_AGENT),
                        referer = targetIntent.getStringExtra(EXTRA_REFERER)
                    )
                )
            )
            binding.btnHudFav.visibility = View.GONE
            binding.btnPrevChannel.visibility = View.GONE
            binding.btnNextChannel.visibility = View.GONE
            updateHudFocusChain()
            playChannel(directChannel, directCookie = directCookieGlobal)
        } else {
            isDirectStream = false
            directCookieGlobal = null
            binding.btnHudFav.visibility = View.VISIBLE
            binding.btnPrevChannel.visibility = View.VISIBLE
            binding.btnNextChannel.visibility = View.VISIBLE
            updateHudFocusChain()
            val channelId = targetIntent.getStringExtra(EXTRA_CHANNEL_ID) ?: run {
                finish()
                return
            }
            channelListIds = targetIntent.getStringArrayListExtra(EXTRA_CHANNEL_IDS) ?: listOf(channelId)
            currentChannelPos = channelListIds.indexOf(channelId).coerceAtLeast(0)
            loadAndPlayChannelById(channelId)
        }
    }

    override fun onStart() {
        super.onStart()
        started = true
        audioFocusController.acquire(this)
        if (!isUserPaused) {
            if (isVlcEngine()) {
                vlcController?.setPaused(false)
            }
            if (systemPrepared) {
                try {
                    systemPlayer?.start()
                } catch (_: IllegalStateException) {
                    systemPrepared = false
                    failover?.let { playServerAt(it.currentIndex) }
                }
            }
            player?.playWhenReady = true
        }
    }

    override fun onStop() {
        started = false
        tvReport?.releaseTone()
        super.onStop()
        cancelTimers()
        player?.playWhenReady = false
        if (isVlcEngine()) {
            vlcController?.setPaused(true)
        }
        try {
            if (systemPrepared && systemPlayer?.isPlaying == true) systemPlayer?.pause()
        } catch (_: Exception) {
            // Safe pause
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelTimers()
        try {
            unregisterReceiver(pipReceiver)
        } catch (_: Exception) {
            // Already unregistered
        }
        binding.systemSurfaceView.holder.removeCallback(surfaceCallback)
        audioFocusController.release()
        releaseAllPlayers()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (pipSupported && !isUserPaused && currentChannel != null) {
            enterMiniPlayer()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        if (isInPictureInPictureMode) {
            handler.removeCallbacks(hideHudRunnable)
            binding.hudOverlay.visibility = View.GONE
            binding.loadingOverlay.visibility = View.GONE
            binding.errorOverlay.visibility = View.GONE
        } else {
            hideSystemBars()
            updatePlayPauseIcon()
        }
    }

    private fun registerPipReceiver() {
        val filter = IntentFilter().apply {
            addAction(ACTION_PIP_TOGGLE_PLAY)
            addAction(ACTION_PIP_NEXT_CHANNEL)
        }
        ContextCompat.registerReceiver(this, pipReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    private fun buildPipActions(): ArrayList<RemoteAction> {
        val actions = ArrayList<RemoteAction>(2)
        val playPauseIcon = Icon.createWithResource(
            this,
            if (isUserPaused) R.drawable.ic_play else R.drawable.ic_pause
        )
        val playPauseIntent = PendingIntent.getBroadcast(
            this,
            101,
            Intent(ACTION_PIP_TOGGLE_PLAY).setPackage(packageName),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        actions.add(
            RemoteAction(
                playPauseIcon,
                getString(R.string.play_pause),
                getString(R.string.play_pause),
                playPauseIntent
            )
        )
        if (!isDirectStream && channelListIds.size > 1) {
            val nextIcon = Icon.createWithResource(this, R.drawable.ic_skip_next)
            val nextIntent = PendingIntent.getBroadcast(
                this,
                102,
                Intent(ACTION_PIP_NEXT_CHANNEL).setPackage(packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            actions.add(
                RemoteAction(
                    nextIcon,
                    getString(R.string.next_channel),
                    getString(R.string.next_channel),
                    nextIntent
                )
            )
        }
        return actions
    }

    private fun buildPipParams(): PictureInPictureParams {
        return PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .setActions(buildPipActions())
            .build()
    }

    private fun enterMiniPlayer() {
        if (!pipSupported) return
        try {
            enterPictureInPictureMode(buildPipParams())
        } catch (_: Exception) {
            // Device refused PiP transition
        }
    }

    private fun updatePipParams() {
        if (!pipSupported) return
        try {
            setPictureInPictureParams(buildPipParams())
        } catch (_: Exception) {
            // Ignore when PiP not active
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, binding.root).let { ctrl ->
            ctrl.hide(WindowInsetsCompat.Type.systemBars())
            ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun isVlcEngine(engine: PrefsManager.PlayerEngine = activeEngine): Boolean {
        return engine == PrefsManager.PlayerEngine.LIBVLC_OPENSL ||
            engine == PrefsManager.PlayerEngine.LIBVLC_AUDIOTRACK
    }

    private fun initActivePlayer() {
        releaseAllPlayers()
        activeEngine = app.prefs.playerEngine
        when (activeEngine) {
            PrefsManager.PlayerEngine.LIBVLC_OPENSL,
            PrefsManager.PlayerEngine.LIBVLC_AUDIOTRACK -> {
                binding.playerView.visibility = View.GONE
                binding.systemSurfaceView.visibility = View.GONE
                binding.vlcVideoLayout.visibility = View.VISIBLE
                val lowRam = DeviceUtils.isLowRamModeActive(this, app.prefs)
                val useOpenSlEs = activeEngine == PrefsManager.PlayerEngine.LIBVLC_OPENSL
                val ctrl = VlcPlayerController(
                    context = this,
                    onBuffering = {
                        if (!isUserPaused && !isInPictureInPictureMode) {
                            binding.loadingOverlay.visibility = View.VISIBLE
                            scheduleBufferingTimeout()
                        }
                    },
                    onPlaying = {
                        binding.loadingOverlay.visibility = View.GONE
                        binding.errorOverlay.visibility = View.GONE
                        handler.removeCallbacks(bufferingTimeoutRunnable)
                        if (!isUserPaused) {
                            handler.removeCallbacks(markWorkingRunnable)
                            handler.postDelayed(markWorkingRunnable, 3_000L)
                        }
                        updatePlayPauseIcon()
                    },
                    onError = {
                        handler.removeCallbacks(bufferingTimeoutRunnable)
                        handler.removeCallbacks(markWorkingRunnable)
                        if (!isUserPaused) {
                            triggerFailover(isImmediate = true)
                        }
                    },
                    onEnded = {
                        if (!isUserPaused) {
                            triggerFailover(isImmediate = true)
                        }
                    }
                )
                if (ctrl.init(binding.vlcVideoLayout, useOpenSlEs = useOpenSlEs, lowRam = lowRam)) {
                    vlcController = ctrl
                    ctrl.setAspectMode(aspectIndex)
                } else {
                    // Clean fallback to ExoPlayer + FFmpeg if native LibVLC cannot initialize
                    activeEngine = PrefsManager.PlayerEngine.EXO_FFMPEG_TV
                    binding.vlcVideoLayout.visibility = View.GONE
                    binding.playerView.visibility = View.VISIBLE
                    initExoPlayer(TvSafeRenderersFactory.Mode.FFMPEG_PCM)
                }
            }
            PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER -> {
                binding.playerView.visibility = View.GONE
                binding.vlcVideoLayout.visibility = View.GONE
                binding.systemSurfaceView.visibility = View.VISIBLE
            }
            else -> {
                binding.systemSurfaceView.visibility = View.GONE
                binding.vlcVideoLayout.visibility = View.GONE
                binding.playerView.visibility = View.VISIBLE
                val factoryMode = when (activeEngine) {
                    PrefsManager.PlayerEngine.EXO_FFMPEG_TV -> TvSafeRenderersFactory.Mode.FFMPEG_PCM
                    PrefsManager.PlayerEngine.EXO_TV_SAFE -> TvSafeRenderersFactory.Mode.SOFTWARE_CODEC_PCM
                    else -> TvSafeRenderersFactory.Mode.DEFAULT
                }
                initExoPlayer(factoryMode)
            }
        }
    }

    private fun initExoPlayer(factoryMode: TvSafeRenderersFactory.Mode) {
        val lowRam = DeviceUtils.isLowRamModeActive(this, app.prefs)
        val isTvSafe = factoryMode != TvSafeRenderersFactory.Mode.DEFAULT

        val renderersFactory = TvSafeRenderersFactory(this, mode = factoryMode)

        val loadControl = if (lowRam) {
            DefaultLoadControl.Builder()
                .setBufferDurationsMs(8_000, 18_000, 2_000, 4_000)
                .setTargetBufferBytes(12 * 1024 * 1024)
                .setBackBuffer(0, false)
                .setPrioritizeTimeOverSizeThresholds(true)
                .build()
        } else {
            DefaultLoadControl.Builder()
                .setBufferDurationsMs(8_000, 24_000, 2_000, 4_000)
                .build()
        }

        val selector = DefaultTrackSelector(this)
        selector.setParameters(
            selector.buildUponParameters()
                .setTunnelingEnabled(false)
                .apply {
                    if (isTvSafe) {
                        setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
                        setMaxAudioChannelCount(2)
                        setPreferredAudioMimeTypes(MimeTypes.AUDIO_AAC, MimeTypes.AUDIO_MPEG)
                    }
                }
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
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        // TvAudioFocusController holds legacy STREAM_MUSIC AUDIOFOCUS_GAIN for Android 8.0 TV HALs,
        // so ExoPlayer's internal AudioFocusManager does not duck/mute to 0f on TV-safe engines.
        val handleAudioFocus = factoryMode == TvSafeRenderersFactory.Mode.DEFAULT

        val exo = ExoPlayer.Builder(this, renderersFactory)
            .setLoadControl(loadControl)
            .setTrackSelector(selector)
            .setAudioAttributes(audioAttributes, handleAudioFocus)
            .build()
        exo.volume = if (isMuted) 0f else 1.0f

        tvReport?.let { exo.addAnalyticsListener(it) }
        exo.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        if (!isUserPaused && !isInPictureInPictureMode) {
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
            "480P" -> builder
                .setMaxVideoSize(854, 480)
                .setMaxVideoBitrate(1_200_000)
                .setExceedVideoConstraintsIfNecessary(true)
            "720P" -> builder
                .setMaxVideoSize(1280, 720)
                .setMaxVideoBitrate(2_800_000)
                .setExceedVideoConstraintsIfNecessary(true)
            "1080P" -> builder
                .setMaxVideoSize(1920, 1080)
                .setMaxVideoBitrate(Int.MAX_VALUE)
                .setMaxVideoFrameRate(Int.MAX_VALUE)
                .setExceedVideoConstraintsIfNecessary(true)
            "MAX" -> builder
                .clearVideoSizeConstraints()
                .setMaxVideoBitrate(Int.MAX_VALUE)
                .setMaxVideoFrameRate(Int.MAX_VALUE)
            else -> {
                if (lowRam) {
                    builder
                        .setMaxVideoSize(1280, 720)
                        .setMaxVideoBitrate(2_200_000)
                        .setMaxVideoFrameRate(30)
                        .setExceedVideoConstraintsIfNecessary(true)
                } else {
                    builder
                        .clearVideoSizeConstraints()
                        .setMaxVideoBitrate(Int.MAX_VALUE)
                        .setMaxVideoFrameRate(Int.MAX_VALUE)
                }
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
        trackSelector?.let { it.setParameters(it.buildUponParameters().clearOverridesOfType(C.TRACK_TYPE_AUDIO)) }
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
        if (!isInPictureInPictureMode) {
            showHud(focusControls = true)
        }
    }

    private fun playServerAt(index: Int, directCookie: String? = directCookieGlobal) {
        val ch = currentChannel ?: return
        val stream = ch.servers.getOrNull(index) ?: return
        tvReport?.reset()

        isUserPaused = false
        handler.removeCallbacks(bufferingTimeoutRunnable)
        handler.removeCallbacks(markWorkingRunnable)

        binding.errorOverlay.visibility = View.GONE
        if (!isInPictureInPictureMode) {
            binding.loadingOverlay.visibility = View.VISIBLE
            binding.loadingText.text = getString(R.string.server_switching, index + 1, ch.servers.size)
        }
        updateHudInfo()
        updatePlayPauseIcon()

        if (isVlcEngine()) {
            audioFocusController.acquire(this)
            val ctrl = vlcController ?: return
            val ua = stream.userAgent?.takeIf { it.isNotBlank() && !it.contains("TvEasy/") }
                ?: app.prefs.customUserAgent
            val resolvedHeaders = StreamHeaderResolver.resolveDefaultHeaders(stream.url, stream.referer)
            val effectiveRef = stream.referer?.takeIf { it.isNotBlank() } ?: resolvedHeaders["Referer"]
            val ok = ctrl.play(
                url = stream.url,
                userAgent = ua,
                referer = effectiveRef,
                cookie = directCookie,
                muted = isMuted
            )
            if (ok) {
                if (!started) ctrl.setPaused(true)
                scheduleBufferingTimeout()
            } else if (!isUserPaused) {
                triggerFailover(isImmediate = true)
            }
            return
        }

        if (activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER) {
            if (!systemSurfaceReady) {
                pendingSystemStart = stream to directCookie
                scheduleBufferingTimeout()
                return
            }
            startSystemMediaPlayer(stream, directCookie)
            return
        }

        audioFocusController.acquire(this)
        val exo = player ?: return
        val dsFactory = app.network.createExoPlayerDataSourceFactory(
            userAgent = stream.userAgent,
            referer = stream.referer,
            cookie = directCookie,
            streamUrl = stream.url
        )
        val mediaItem = MediaItem.fromUri(stream.url)
        val lowerUrl = stream.url.lowercase()
        val mediaSource = if (lowerUrl.contains(".m3u8") || lowerUrl.contains("/hls/")) {
            HlsMediaSource.Factory(dsFactory)
                // Some IPTV master playlists omit the audio codec. Inspect a real segment on TV.
                .setAllowChunklessPreparation(!DeviceUtils.isTv(this))
                .createMediaSource(mediaItem)
        } else {
            DefaultMediaSourceFactory(dsFactory).createMediaSource(mediaItem)
        }

        exo.stop()
        exo.volume = if (isMuted) 0f else 1f
        exo.setMediaSource(mediaSource)
        exo.prepare()
        exo.playWhenReady = started
        scheduleBufferingTimeout()
    }

    @Suppress("DEPRECATION")
    private fun startSystemMediaPlayer(stream: ServerStream, directCookie: String?) {
        audioFocusController.acquire(this)
        releaseSystemPlayer()
        val mp = MediaPlayer()
        systemPlayer = mp
        try {
            mp.setAudioStreamType(AudioManager.STREAM_MUSIC)
            val headers = HashMap<String, String>()
            val ua = stream.userAgent?.takeIf { it.isNotBlank() && !it.contains("TvEasy/") }
                ?: app.prefs.customUserAgent
            headers["User-Agent"] = ua
            headers.putAll(StreamHeaderResolver.resolveDefaultHeaders(stream.url, stream.referer))
            if (!directCookie.isNullOrBlank()) headers["Cookie"] = directCookie

            mp.setDisplay(binding.systemSurfaceView.holder)
            mp.setDataSource(this, Uri.parse(stream.url), headers)
            mp.setScreenOnWhilePlaying(true)
            mp.setOnVideoSizeChangedListener { _, w, h ->
                systemVideoWidth = w
                systemVideoHeight = h
                applySystemSurfaceAspect()
            }
            mp.setOnPreparedListener { readyMp ->
                if (systemPlayer !== readyMp) return@setOnPreparedListener
                systemPrepared = true
                if (DeviceUtils.isTv(this)) selectSystemAudioIfMissing(readyMp)
                binding.loadingOverlay.visibility = View.GONE
                binding.errorOverlay.visibility = View.GONE
                handler.removeCallbacks(bufferingTimeoutRunnable)
                val vol = if (isMuted) 0f else 1f
                readyMp.setVolume(vol, vol)
                if (started && !isUserPaused) {
                    readyMp.start()
                    readyMp.setVolume(vol, vol)
                    handler.removeCallbacks(markWorkingRunnable)
                    handler.postDelayed(markWorkingRunnable, 3_000L)
                }
                updatePlayPauseIcon()
            }
            mp.setOnInfoListener { _, what, _ ->
                when (what) {
                    MediaPlayer.MEDIA_INFO_BUFFERING_START -> {
                        if (!isUserPaused && !isInPictureInPictureMode) {
                            binding.loadingOverlay.visibility = View.VISIBLE
                            scheduleBufferingTimeout()
                        }
                    }
                    MediaPlayer.MEDIA_INFO_BUFFERING_END,
                    MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START -> {
                        binding.loadingOverlay.visibility = View.GONE
                        handler.removeCallbacks(bufferingTimeoutRunnable)
                    }
                }
                false
            }
            mp.setOnErrorListener { failed, _, _ ->
                if (systemPlayer !== failed) return@setOnErrorListener true
                systemPrepared = false
                handler.removeCallbacks(bufferingTimeoutRunnable)
                handler.removeCallbacks(markWorkingRunnable)
                if (!isUserPaused) {
                    triggerFailover(isImmediate = true)
                }
                true
            }
            mp.setOnCompletionListener { completed ->
                if (systemPlayer !== completed) return@setOnCompletionListener
                if (!isUserPaused) {
                    triggerFailover(isImmediate = true)
                }
            }
            mp.prepareAsync()
            scheduleBufferingTimeout()
        } catch (_: Exception) {
            releaseSystemPlayer()
            if (!isUserPaused) {
                triggerFailover(isImmediate = true)
            }
        }
    }

    private fun selectSystemAudioIfMissing(mp: MediaPlayer) {
        try {
            val audio = MediaPlayer.TrackInfo.MEDIA_TRACK_TYPE_AUDIO
            if (mp.getSelectedTrack(audio) >= 0) return
            val first = mp.trackInfo.indexOfFirst { it.trackType == audio }
            if (first >= 0) mp.selectTrack(first)
        } catch (_: RuntimeException) {
            // Some vendor HLS players cannot enumerate tracks; keep video and native selection.
            Toast.makeText(this, R.string.tv_audio_not_selected, Toast.LENGTH_SHORT).show()
        }
    }

    private fun applySystemSurfaceAspect() {
        val sv = binding.systemSurfaceView
        val parentW = binding.playerRoot.width
        val parentH = binding.playerRoot.height
        if (parentW <= 0 || parentH <= 0) return

        val lp = sv.layoutParams as? FrameLayout.LayoutParams ?: return
        val mode = aspectModes[aspectIndex]
        if (mode == AspectRatioFrameLayout.RESIZE_MODE_FILL || systemVideoWidth <= 0 || systemVideoHeight <= 0) {
            lp.width = FrameLayout.LayoutParams.MATCH_PARENT
            lp.height = FrameLayout.LayoutParams.MATCH_PARENT
        } else {
            val videoRatio = if (mode == AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH) {
                16f / 9f
            } else {
                systemVideoWidth.toFloat() / systemVideoHeight.toFloat()
            }
            val screenRatio = parentW.toFloat() / parentH.toFloat()
            val useZoom = mode == AspectRatioFrameLayout.RESIZE_MODE_ZOOM
            if ((videoRatio > screenRatio) xor useZoom) {
                lp.width = parentW
                lp.height = (parentW / videoRatio).toInt()
            } else {
                lp.height = parentH
                lp.width = (parentH * videoRatio).toInt()
            }
        }
        lp.gravity = Gravity.CENTER
        sv.layoutParams = lp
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
                if (!isInPictureInPictureMode) {
                    binding.errorOverlay.visibility = View.VISIBLE
                    binding.btnErrorRetry.requestFocus()
                }
            }
            is ServerFailoverController.FailoverAction.StayOnCurrent -> Unit
        }
    }

    private fun bindControls() {
        binding.btnHudPip.visibility = if (pipSupported) View.VISIBLE else View.GONE
        updateHudFocusChain()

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
        binding.btnHudPip.setOnClickListener { enterMiniPlayer() }
        binding.btnHudExternal.setOnClickListener { openCurrentInExternalPlayer() }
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

    private fun updateHudFocusChain() {
        val afterAspectId = if (pipSupported) R.id.btnHudPip else R.id.btnHudExternal
        val beforeExternalId = if (pipSupported) R.id.btnHudPip else R.id.btnHudAspect
        val afterExternalId = if (isDirectStream) R.id.btnHudReload else R.id.btnHudFav
        val beforeReloadId = if (isDirectStream) R.id.btnHudExternal else R.id.btnHudFav
        val afterReloadId = if (isDirectStream) R.id.btnPlayPause else R.id.btnPrevChannel
        val beforePlayId = if (isDirectStream) R.id.btnHudReload else R.id.btnPrevChannel
        val afterPlayId = if (isDirectStream) R.id.btnMute else R.id.btnNextChannel
        val beforeMuteId = if (isDirectStream) R.id.btnPlayPause else R.id.btnNextChannel

        binding.btnHudAspect.nextFocusRightId = afterAspectId
        binding.btnHudExternal.nextFocusLeftId = beforeExternalId
        binding.btnHudExternal.nextFocusRightId = afterExternalId
        binding.btnHudReload.nextFocusLeftId = beforeReloadId
        binding.btnHudReload.nextFocusRightId = afterReloadId
        binding.btnPlayPause.nextFocusLeftId = beforePlayId
        binding.btnPlayPause.nextFocusRightId = afterPlayId
        binding.btnMute.nextFocusLeftId = beforeMuteId
    }

    private fun openCurrentInExternalPlayer() {
        val ch = currentChannel ?: return
        val idx = failover?.currentIndex ?: 0
        val stream = ch.servers.getOrNull(idx) ?: return
        val launched = ExternalPlayerLauncher.open(
            context = this,
            url = stream.url,
            title = ch.name,
            userAgent = stream.userAgent ?: app.prefs.customUserAgent,
            referer = stream.referer,
            cookie = directCookieGlobal
        )
        if (launched) {
            pauseForExternalPlayback()
        }
    }

    private fun pauseForExternalPlayback() {
        isUserPaused = true
        player?.playWhenReady = false
        if (isVlcEngine()) {
            vlcController?.setPaused(true)
        }
        try {
            if (systemPrepared && systemPlayer?.isPlaying == true) systemPlayer?.pause()
        } catch (_: Exception) {
            // Safe pause
        }
        handler.removeCallbacks(bufferingTimeoutRunnable)
        binding.loadingOverlay.visibility = View.GONE
        updatePlayPauseIcon()
    }

    private fun togglePlayPause() {
        isUserPaused = !isUserPaused
        when {
            isVlcEngine() -> {
                vlcController?.setPaused(isUserPaused)
                if (!isUserPaused) {
                    vlcController?.setMuted(isMuted)
                }
            }
            activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER -> {
                try {
                    if (isUserPaused) {
                        if (systemPrepared && systemPlayer?.isPlaying == true) systemPlayer?.pause()
                    } else {
                        if (systemPrepared && started) systemPlayer?.start()
                        val vol = if (isMuted) 0f else 1f
                        systemPlayer?.setVolume(vol, vol)
                    }
                } catch (_: Exception) {
                    // Safe toggle
                }
            }
            else -> {
                val exo = player ?: return
                if (isUserPaused) {
                    exo.playWhenReady = false
                } else {
                    exo.playWhenReady = true
                    exo.volume = if (isMuted) 0f else 1f
                }
            }
        }

        if (isUserPaused) {
            handler.removeCallbacks(bufferingTimeoutRunnable)
            handler.removeCallbacks(hideHudRunnable)
            binding.loadingOverlay.visibility = View.GONE
            if (!isInPictureInPictureMode) binding.hudOverlay.visibility = View.VISIBLE
        } else {
            resetHudTimer()
        }
        updatePlayPauseIcon()
        if (isInPictureInPictureMode) updatePipParams()
    }

    private fun updatePlayPauseIcon() {
        binding.btnPlayPause.setImageResource(
            if (isUserPaused) R.drawable.ic_play else R.drawable.ic_pause
        )
    }

    private fun toggleMute() {
        isMuted = !isMuted
        val vol = if (isMuted) 0f else 1f
        player?.volume = vol
        vlcController?.setMuted(isMuted)
        try {
            systemPlayer?.setVolume(vol, vol)
        } catch (_: Exception) {
            // Ignore when uninitialized
        }
        binding.btnMute.setImageResource(
            if (isMuted) R.drawable.ic_volume_off else R.drawable.ic_volume_up
        )
    }

    private fun showHud(focusControls: Boolean) {
        if (isInPictureInPictureMode) return
        binding.hudOverlay.visibility = View.VISIBLE
        if (focusControls) {
            binding.btnPlayPause.post { binding.btnPlayPause.requestFocus() }
        }
        resetHudTimer()
    }

    private fun toggleHud() {
        if (isInPictureInPictureMode) return
        if (binding.hudOverlay.visibility == View.VISIBLE && !isUserPaused) {
            binding.hudOverlay.visibility = View.GONE
            handler.removeCallbacks(hideHudRunnable)
        } else {
            showHud(focusControls = true)
        }
    }

    private fun resetHudTimer() {
        handler.removeCallbacks(hideHudRunnable)
        if (!isUserPaused && !isInPictureInPictureMode) {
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
        val qualityKeys = arrayOf("AUTO", "480p", "720p", "1080p", "MAX")
        val qualityLabels = listOf(
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_auto)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_480)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_720)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_1080)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_max)}"
        )

        val engineValues = arrayOf(
            PrefsManager.PlayerEngine.LIBVLC_OPENSL,
            PrefsManager.PlayerEngine.LIBVLC_AUDIOTRACK,
            PrefsManager.PlayerEngine.EXO_FFMPEG_TV,
            PrefsManager.PlayerEngine.EXO_TV_SAFE,
            PrefsManager.PlayerEngine.EXO_DEFAULT,
            PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER
        )
        val enginePrefix = getString(R.string.settings_player_engine)
        val engineLabels = listOf(
            "$enginePrefix: ${getString(R.string.engine_libvlc_opensl)}" +
                if (activeEngine == PrefsManager.PlayerEngine.LIBVLC_OPENSL) " ✓" else "",
            "$enginePrefix: ${getString(R.string.engine_libvlc_audiotrack)}" +
                if (activeEngine == PrefsManager.PlayerEngine.LIBVLC_AUDIOTRACK) " ✓" else "",
            "$enginePrefix: ${getString(R.string.engine_exo_ffmpeg)}" +
                if (activeEngine == PrefsManager.PlayerEngine.EXO_FFMPEG_TV) " ✓" else "",
            "$enginePrefix: ${getString(R.string.engine_exo_tv_safe)}" +
                if (activeEngine == PrefsManager.PlayerEngine.EXO_TV_SAFE) " ✓" else "",
            "$enginePrefix: ${getString(R.string.engine_exo_default)}" +
                if (activeEngine == PrefsManager.PlayerEngine.EXO_DEFAULT) " ✓" else "",
            "$enginePrefix: ${getString(R.string.engine_system_mp)}" +
                if (activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER) " ✓" else ""
        )

        val items = mutableListOf<String>()
        items.addAll(qualityLabels.mapIndexed { idx, label ->
            if (app.prefs.maxQuality.equals(qualityKeys[idx], ignoreCase = true)) "$label ✓" else label
        })
        items.addAll(engineLabels)

        val audioGroups = mutableListOf<Pair<Tracks.Group, Int>>()
        val vlcAudioTracks = mutableListOf<Int>()
        val exo = player
        var currentAudioSummary: String? = null
        if (isVlcEngine()) {
            val ctrl = vlcController
            currentAudioSummary = ctrl?.getCurrentAudioSummary()
            val activeId = ctrl?.getCurrentAudioTrackId() ?: -1
            ctrl?.getAudioTracks()?.forEach { (id, name) ->
                val selectedMark = if (id == activeId) " ✓" else ""
                items.add("${getString(R.string.audio_track_label)}: $name$selectedMark")
                vlcAudioTracks.add(id)
            }
        } else if (exo != null) {
            val af = exo.audioFormat
            if (af != null) {
                currentAudioSummary = "${af.sampleMimeType ?: "?"} ${af.sampleRate}Hz ${af.channelCount}ch"
            }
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
        }

        items.add(0, getString(R.string.settings_audio_diag))
        val qualityCount = qualityKeys.size
        val engineEnd = qualityCount + engineValues.size

        AlertDialog.Builder(this)
            .setTitle(R.string.playback_settings_title)
            .setItems(items.toTypedArray()) { dialog, position ->
                val which = position - 1
                when {
                    which < 0 -> AudioDiagnosticDialog.show(
                        context = this,
                        scope = lifecycleScope,
                        activeEngine = activeEngine,
                        currentAudioSummary = currentAudioSummary
                    )
                    which < qualityCount -> {
                        val chosen = qualityKeys[which]
                        app.prefs.maxQuality = chosen
                        trackSelector?.let {
                            applyQualityCap(
                                it,
                                chosen,
                                DeviceUtils.isLowRamModeActive(this, app.prefs)
                            )
                        }
                        Toast.makeText(this, qualityLabels[which], Toast.LENGTH_SHORT).show()
                    }
                    which < engineEnd -> {
                        val chosenEngine = engineValues[which - qualityCount]
                        if (chosenEngine != activeEngine) {
                            app.prefs.playerEngine = chosenEngine
                            val currentIdx = failover?.currentIndex ?: 0
                            initActivePlayer()
                            playServerAt(currentIdx)
                        }
                        Toast.makeText(this, engineLabels[which - qualityCount].replace(" ✓", ""), Toast.LENGTH_SHORT).show()
                    }
                    isVlcEngine() -> {
                        val audioIdx = which - engineEnd
                        if (audioIdx in vlcAudioTracks.indices) {
                            vlcController?.selectAudioTrack(vlcAudioTracks[audioIdx])
                            Toast.makeText(this, items[position], Toast.LENGTH_SHORT).show()
                        }
                    }
                    else -> {
                        val selector = trackSelector
                        val audioIdx = which - engineEnd
                        if (selector != null && audioIdx in audioGroups.indices) {
                            val (grp, trackIdx) = audioGroups[audioIdx]
                            selector.setParameters(
                                selector.buildUponParameters()
                                    .setOverrideForType(TrackSelectionOverride(grp.mediaTrackGroup, trackIdx))
                            )
                            Toast.makeText(this, items[position], Toast.LENGTH_SHORT).show()
                        }
                    }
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
        vlcController?.setAspectMode(aspectIndex)
        applySystemSurfaceAspect()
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

    private fun releaseSystemPlayer() {
        systemPrepared = false
        val mp = systemPlayer ?: return
        systemPlayer = null
        try {
            mp.reset()
            mp.release()
        } catch (_: Exception) {
            // Safe teardown
        }
    }

    private fun releaseAllPlayers() {
        pendingSystemStart = null
        tvReport?.reset()
        tvReport?.let { player?.removeAnalyticsListener(it) }
        binding.playerView.player = null
        player?.release()
        player = null
        trackSelector = null
        vlcController?.release()
        vlcController = null
        releaseSystemPlayer()
    }

    companion object {
        const val EXTRA_CHANNEL_ID = "channel_id"
        const val EXTRA_CHANNEL_IDS = "channel_ids"
        const val EXTRA_DIRECT_URL = "direct_url"
        const val EXTRA_DIRECT_TITLE = "direct_title"
        const val EXTRA_REFERER = "referer"
        const val EXTRA_USER_AGENT = "user_agent"
        const val EXTRA_COOKIE = "cookie"

        private const val ACTION_PIP_TOGGLE_PLAY = "com.tveasy.app.PIP_TOGGLE_PLAY"
        private const val ACTION_PIP_NEXT_CHANNEL = "com.tveasy.app.PIP_NEXT_CHANNEL"
    }
}
