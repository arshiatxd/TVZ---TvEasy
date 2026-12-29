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
import android.media.AudioFocusRequest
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
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import java.util.Locale
import androidx.annotation.OptIn
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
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
import com.tveasy.app.ui.BaseActivity
import com.tveasy.app.util.DeviceUtils
import com.tveasy.app.util.IranTrafficHelper
import com.tveasy.app.util.ViewUtils
import kotlinx.coroutines.launch
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer as VlcMediaPlayer

@OptIn(UnstableApi::class)
class PlayerActivity : BaseActivity() {

    private lateinit var binding: ActivityPlayerBinding
    private lateinit var app: TvEasyApp

    private var player: ExoPlayer? = null
    private var trackSelector: DefaultTrackSelector? = null
    private var systemPlayer: MediaPlayer? = null
    private var libVlc: LibVLC? = null
    private var vlcPlayer: VlcMediaPlayer? = null
    private var audioFocusReq: AudioFocusRequest? = null

    private var systemSurfaceReady = false
    private var pendingSurfaceStart: Pair<ServerStream, String?>? = null
    private var systemVideoWidth = 0
    private var systemVideoHeight = 0

    private var activeEngine: PrefsManager.PlayerEngine = PrefsManager.PlayerEngine.EXO_DEFAULT
    private var pipSupported = false
    private var directCookieGlobal: String? = null

    private var channelListIds: List<String> = emptyList()
    private var currentChannelPos: Int = 0
    private var currentChannel: Channel? = null
    private var isDirectStream: Boolean = false
    private var isVodMode: Boolean = false
    private var isSeekingVod: Boolean = false
    private var playbackSpeed: Float = 1.0f
    private var seriesTitle: String = ""
    private var seriesSeasonsJson: String = ""
    private var seriesSeasonNumber: Int = 1
    private var seriesEpisodeNumber: Int = 1
    private data class MlEpRef(val number: Int, val uid: String)
    private data class MlSeasonRef(val seasonNumber: Int, val episodes: List<MlEpRef>)
    private var seriesSeasons: List<MlSeasonRef> = emptyList()
    private var triedDohExoFallbackForChannel: Boolean = false
    private var discoverTriedForChannelId: String? = null
    private val discoverCancelled = java.util.concurrent.atomic.AtomicBoolean(false)
    private var discoverJob: kotlinx.coroutines.Job? = null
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
                ACTION_PIP_NEXT_CHANNEL -> zapChannel(1)
            }
        }
    }

    private val hideHudRunnable = Runnable {
        if (!isUserPaused) binding.hudOverlay.visibility = View.GONE
    }

    private val bufferingTimeoutRunnable = Runnable {
        if (!isUserPaused) triggerFailover(isImmediate = false)
    }

    private val markWorkingRunnable = Runnable {
        val ch = currentChannel ?: return@Runnable
        val ctrl = failover ?: return@Runnable
        ctrl.markWorking()
        if (!isDirectStream) {
            lifecycleScope.launch { app.repository.saveWorkingServer(ch.id, ctrl.currentIndex) }
        }
    }

    private val vodProgressRunnable = object : Runnable {
        override fun run() {
            if (!isVodMode || isFinishing || isDestroyed) return
            updateVodProgress()
            handler.postDelayed(this, 500L)
        }
    }

    private val surfaceCallback = object : SurfaceHolder.Callback {
        override fun surfaceCreated(holder: SurfaceHolder) {
            systemSurfaceReady = true
            if (isVlcEngine()) {
                attachVlcSurface()
            } else if (activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER) {
                systemPlayer?.setDisplay(holder)
            }
            pendingSurfaceStart?.let { (stream, cookie) ->
                pendingSurfaceStart = null
                startSurfaceEngineStream(stream, cookie)
            }
        }

        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            if (isVlcEngine()) {
                vlcPlayer?.vlcVout?.setWindowSize(width, height)
            } else {
                applySystemSurfaceAspect()
            }
        }

        override fun surfaceDestroyed(holder: SurfaceHolder) {
            systemSurfaceReady = false
            try {
                vlcPlayer?.vlcVout?.detachViews()
            } catch (_: Exception) {
                // Safe detach
            }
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
        val hudTopBaseLeft = binding.hudTopBar.paddingLeft
        val hudTopBaseTop = binding.hudTopBar.paddingTop
        val hudTopBaseRight = binding.hudTopBar.paddingRight
        val hudTopBaseBottom = binding.hudTopBar.paddingBottom
        val hudBotBaseLeft = binding.hudBottomBar.paddingLeft
        val hudBotBaseTop = binding.hudBottomBar.paddingTop
        val hudBotBaseRight = binding.hudBottomBar.paddingRight
        val hudBotBaseBottom = binding.hudBottomBar.paddingBottom
        val loadingBaseTopMargin = (14 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.hudOverlay) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            binding.hudTopBar.setPadding(
                hudTopBaseLeft + bars.left,
                hudTopBaseTop + bars.top,
                hudTopBaseRight + bars.right,
                hudTopBaseBottom
            )
            binding.hudBottomBar.setPadding(
                hudBotBaseLeft + bars.left,
                hudBotBaseTop,
                hudBotBaseRight + bars.right,
                hudBotBaseBottom + bars.bottom
            )
            (binding.loadingOverlay.layoutParams as? FrameLayout.LayoutParams)?.let { lp ->
                lp.topMargin = loadingBaseTopMargin + bars.top
                binding.loadingOverlay.layoutParams = lp
            }
            insets
        }
        ViewCompat.requestApplyInsets(binding.hudOverlay)
        ViewUtils.applyCircleClip(binding.hudFlag)

        app = application as TvEasyApp
        audioFocusReq = AudioRouteFixer.prepareTvAudio(this)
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

    private fun isVlcEngine(): Boolean =
        activeEngine == PrefsManager.PlayerEngine.LIBVLC_OPENSL ||
            activeEngine == PrefsManager.PlayerEngine.LIBVLC_AUDIOTRACK

    private fun handleIntentPayload(targetIntent: Intent) {
        val directUrl = targetIntent.getStringExtra(EXTRA_DIRECT_URL)
        if (!directUrl.isNullOrBlank()) {
            isDirectStream = true
            directCookieGlobal = targetIntent.getStringExtra(EXTRA_COOKIE)
            val refererExtra = targetIntent.getStringExtra(EXTRA_REFERER)
            isVodMode = targetIntent.getBooleanExtra(EXTRA_IS_VOD, false) ||
                directUrl.contains("movieland.af", ignoreCase = true) ||
                refererExtra.orEmpty().contains("movieland.af", ignoreCase = true)
            playbackSpeed = 1.0f
            val title = targetIntent.getStringExtra(EXTRA_DIRECT_TITLE).orEmpty().ifBlank { "Stream" }
            val directChannel = Channel(
                id = "DIRECT:$directUrl",
                name = title,
                normalizedKey = "direct",
                countryCode = if (isVodMode) "IR" else "SPORTS",
                servers = listOf(
                    ServerStream(
                        url = directUrl,
                        label = if (isVodMode) getString(R.string.server_iran_movieland) else "Sniffed Stream",
                        sourceName = if (isVodMode) "VOD" else "WebPortal",
                        userAgent = targetIntent.getStringExtra(EXTRA_USER_AGENT),
                        referer = refererExtra
                    )
                )
            )
            binding.btnHudFav.visibility = View.GONE
            initSeriesSwitcher(targetIntent)
            applyVodChrome()
            updateHudFocusChain()
            playChannel(directChannel, directCookie = directCookieGlobal)
        } else {
            isDirectStream = false
            isVodMode = false
            playbackSpeed = 1.0f
            directCookieGlobal = null
            binding.btnHudFav.visibility = View.VISIBLE
            applyVodChrome()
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

    private fun applyVodChrome() {
        handler.removeCallbacks(vodProgressRunnable)
        if (isVodMode) {
            binding.hudLiveBar.visibility = View.GONE
            binding.hudLiveIndicator.visibility = View.GONE
            binding.vodSeekRow.visibility = View.VISIBLE
            binding.btnStopVod.visibility = View.VISIBLE
            binding.btnPrevChannel.visibility = View.VISIBLE
            binding.btnNextChannel.visibility = View.VISIBLE
            binding.btnPrevChannel.setImageResource(R.drawable.ic_replay_10)
            binding.btnPrevChannel.contentDescription = getString(R.string.rewind_10)
            binding.btnNextChannel.setImageResource(R.drawable.ic_forward_10)
            binding.btnNextChannel.contentDescription = getString(R.string.forward_10)
            binding.btnHudAudio.visibility = View.VISIBLE
            binding.vodCurrentTime.text = "00:00"
            binding.vodTotalTime.text = "00:00"
            binding.vodSeekBar.progress = 0
            handler.post(vodProgressRunnable)
        } else {
            binding.hudLiveBar.visibility = View.VISIBLE
            binding.hudLiveIndicator.visibility = View.VISIBLE
            binding.vodSeekRow.visibility = View.GONE
            binding.btnStopVod.visibility = View.GONE
            binding.btnPrevChannel.setImageResource(R.drawable.ic_skip_previous)
            binding.btnPrevChannel.contentDescription = getString(R.string.prev_channel)
            binding.btnNextChannel.setImageResource(R.drawable.ic_skip_next)
            binding.btnNextChannel.contentDescription = getString(R.string.next_channel)
            binding.btnPrevChannel.visibility = if (isDirectStream) View.GONE else View.VISIBLE
            binding.btnNextChannel.visibility = if (isDirectStream) View.GONE else View.VISIBLE
        }
    }

    override fun onStart() {
        super.onStart()
        if (!isUserPaused) {
            when {
                isVlcEngine() -> try {
                    vlcPlayer?.play()
                } catch (_: Exception) {
                }
                activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER -> try {
                    systemPlayer?.start()
                } catch (_: Exception) {
                }
                else -> player?.playWhenReady = true
            }
        }
    }

    override fun onStop() {
        super.onStop()
        cancelTimers()
        player?.playWhenReady = false
        try {
            if (systemPlayer?.isPlaying == true) systemPlayer?.pause()
        } catch (_: Exception) {
        }
        try {
            if (vlcPlayer?.isPlaying == true) vlcPlayer?.pause()
        } catch (_: Exception) {
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cancelTimers()
        try {
            unregisterReceiver(pipReceiver)
        } catch (_: Exception) {
        }
        binding.systemSurfaceView.holder.removeCallback(surfaceCallback)
        releaseAllPlayers()
        AudioRouteFixer.abandonFocus(this, audioFocusReq)
        audioFocusReq = null
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (pipSupported && !isUserPaused && currentChannel != null) enterMiniPlayer()
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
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
        actions.add(RemoteAction(playPauseIcon, getString(R.string.play_pause), getString(R.string.play_pause), playPauseIntent))
        if (!isDirectStream && channelListIds.size > 1) {
            val nextIcon = Icon.createWithResource(this, R.drawable.ic_skip_next)
            val nextIntent = PendingIntent.getBroadcast(
                this,
                102,
                Intent(ACTION_PIP_NEXT_CHANNEL).setPackage(packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            actions.add(RemoteAction(nextIcon, getString(R.string.next_channel), getString(R.string.next_channel), nextIntent))
        }
        return actions
    }

    private fun buildPipParams(): PictureInPictureParams =
        PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9)).setActions(buildPipActions()).build()

    private fun enterMiniPlayer() {
        if (!pipSupported) return
        try {
            enterPictureInPictureMode(buildPipParams())
        } catch (_: Exception) {
        }
    }

    private fun updatePipParams() {
        if (!pipSupported) return
        try {
            setPictureInPictureParams(buildPipParams())
        } catch (_: Exception) {
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, binding.root).let { ctrl ->
            ctrl.hide(WindowInsetsCompat.Type.systemBars())
            ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun initActivePlayer() {
        releaseAllPlayers()
        activeEngine = app.prefs.playerEngine
        when {
            isVlcEngine() -> {
                binding.playerView.visibility = View.GONE
                binding.systemSurfaceView.visibility = View.VISIBLE
                initLibVlcPlayer(useOpenSl = activeEngine == PrefsManager.PlayerEngine.LIBVLC_OPENSL)
            }
            activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER -> {
                binding.playerView.visibility = View.GONE
                binding.systemSurfaceView.visibility = View.VISIBLE
            }
            else -> {
                binding.systemSurfaceView.visibility = View.GONE
                binding.playerView.visibility = View.VISIBLE
                initExoPlayer(preferSoftwareAudio = activeEngine == PrefsManager.PlayerEngine.EXO_TV_SAFE)
            }
        }
    }

    private fun initLibVlcPlayer(useOpenSl: Boolean) {
        try {
            val aout = if (useOpenSl) "--aout=opensles" else "--aout=android_audiotrack"
            val args = arrayListOf(
                aout,
                "--network-caching=2500",
                "--live-caching=2500",
                "--avcodec-fast",
                "--avcodec-skiploopfilter=2",
                "--no-audio-time-stretch",
                "--drop-late-frames",
                "--skip-frames",
                "--http-reconnect",
                "--stereo-mode=1",
                "--audio-resampler=ugly",
                "--no-stats"
            )
            val vlc = LibVLC(this, args)
            val mp = VlcMediaPlayer(vlc)
            mp.setEventListener { event ->
                runOnUiThread {
                    if (isFinishing || isDestroyed || vlcPlayer !== mp) return@runOnUiThread
                    when (event.type) {
                        VlcMediaPlayer.Event.Buffering -> {
                            if (event.buffering >= 99.5f) {
                                binding.loadingOverlay.visibility = View.GONE
                                binding.errorOverlay.visibility = View.GONE
                                handler.removeCallbacks(bufferingTimeoutRunnable)
                                if (!isUserPaused) {
                                    handler.removeCallbacks(markWorkingRunnable)
                                    handler.postDelayed(markWorkingRunnable, 3_000L)
                                }
                            } else if (!isUserPaused && !isInPictureInPictureMode) {
                                binding.loadingOverlay.visibility = View.VISIBLE
                                scheduleBufferingTimeout()
                            }
                        }
                        VlcMediaPlayer.Event.Playing -> {
                            binding.loadingOverlay.visibility = View.GONE
                            binding.errorOverlay.visibility = View.GONE
                            handler.removeCallbacks(bufferingTimeoutRunnable)
                            mp.volume = if (isMuted) 0 else 100
                            if (isVodMode) {
                                try { mp.rate = playbackSpeed } catch (_: Exception) {}
                                handler.removeCallbacks(vodProgressRunnable)
                                handler.post(vodProgressRunnable)
                            }
                            updatePlayPauseIcon()
                            updateAudioButtonVisibility()
                            if (!isUserPaused) {
                                handler.removeCallbacks(markWorkingRunnable)
                                handler.postDelayed(markWorkingRunnable, 3_000L)
                            }
                        }
                        VlcMediaPlayer.Event.ESAdded -> {
                            updateAudioButtonVisibility()
                        }
                        VlcMediaPlayer.Event.Vout -> {
                            if (event.voutCount > 0) applyVlcAspect()
                        }
                        VlcMediaPlayer.Event.EndReached -> {
                            handler.removeCallbacks(bufferingTimeoutRunnable)
                            handler.removeCallbacks(markWorkingRunnable)
                            if (isVodMode) {
                                isUserPaused = true
                                updatePlayPauseIcon()
                                showHud(focusControls = true)
                            } else if (!isUserPaused) {
                                triggerFailover(isImmediate = true)
                            }
                        }
                        VlcMediaPlayer.Event.EncounteredError -> {
                            handler.removeCallbacks(bufferingTimeoutRunnable)
                            handler.removeCallbacks(markWorkingRunnable)
                            if (!isUserPaused) triggerFailover(isImmediate = true)
                        }
                    }
                }
            }
            libVlc = vlc
            vlcPlayer = mp
            if (systemSurfaceReady) attachVlcSurface()
        } catch (_: Throwable) {
            Toast.makeText(this, R.string.vlc_init_fallback, Toast.LENGTH_SHORT).show()
            activeEngine = PrefsManager.PlayerEngine.EXO_TV_SAFE
            app.prefs.playerEngine = activeEngine
            binding.systemSurfaceView.visibility = View.GONE
            binding.playerView.visibility = View.VISIBLE
            initExoPlayer(preferSoftwareAudio = true)
        }
    }

    private fun attachVlcSurface() {
        val mp = vlcPlayer ?: return
        val vout = mp.vlcVout
        try {
            if (!vout.areViewsAttached()) {
                val sv = binding.systemSurfaceView
                vout.setVideoView(sv)
                val w = sv.width.takeIf { it > 0 } ?: resources.displayMetrics.widthPixels
                val h = sv.height.takeIf { it > 0 } ?: resources.displayMetrics.heightPixels
                vout.setWindowSize(w, h)
                vout.attachViews()
            }
        } catch (_: Exception) {
        }
    }

    private fun applyVlcAspect() {
        val mp = vlcPlayer ?: return
        when (aspectModes[aspectIndex]) {
            AspectRatioFrameLayout.RESIZE_MODE_FILL -> {
                val w = binding.playerRoot.width
                val h = binding.playerRoot.height
                if (w > 0 && h > 0) mp.aspectRatio = "$w:$h"
                mp.scale = 0f
            }
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> {
                mp.aspectRatio = null
                mp.scale = 1.25f
            }
            AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH -> {
                mp.aspectRatio = "16:9"
                mp.scale = 0f
            }
            else -> {
                mp.aspectRatio = null
                mp.scale = 0f
            }
        }
    }

    private fun initExoPlayer(preferSoftwareAudio: Boolean) {
        val lowRam = DeviceUtils.isLowRamModeActive(this, app.prefs) || DeviceUtils.isTv(this)
        val renderersFactory = TvSafeRenderersFactory(this, preferSoftwareAudio = preferSoftwareAudio)

        val loadControl = if (lowRam) {
            DefaultLoadControl.Builder()
                .setBufferDurationsMs(10_000, 24_000, 2_500, 5_000)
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
                .setExceedAudioConstraintsIfNecessary(true)
                .setExceedRendererCapabilitiesIfNecessary(true)
                .setAllowAudioMixedMimeTypeAdaptiveness(true)
                .setAllowAudioMixedSampleRateAdaptiveness(true)
                .setAllowAudioMixedChannelCountAdaptiveness(true)
        )
        applyQualityCap(selector, app.prefs.maxQuality, lowRam)
        trackSelector = selector

        // CONTENT_TYPE_MUSIC prevents MStar/Realtek Android 8 TV HALs from routing audio to silent Dolby cinema sinks
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val exo = ExoPlayer.Builder(this, renderersFactory)
            .setLoadControl(loadControl)
            .setTrackSelector(selector)
            .setAudioAttributes(audioAttributes, true)
            .build()
        exo.volume = if (isMuted) 0f else 1.0f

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
                        if (isVodMode) {
                            exo.setPlaybackSpeed(playbackSpeed)
                            handler.removeCallbacks(vodProgressRunnable)
                            handler.post(vodProgressRunnable)
                        }
                        if (!isUserPaused) {
                            handler.removeCallbacks(markWorkingRunnable)
                            handler.postDelayed(markWorkingRunnable, 3_000L)
                        }
                    }
                    Player.STATE_ENDED -> {
                        if (isVodMode) {
                            isUserPaused = true
                            exo.playWhenReady = false
                            updatePlayPauseIcon()
                            showHud(focusControls = true)
                        } else if (!isUserPaused) {
                            triggerFailover(isImmediate = true)
                        }
                    }
                    Player.STATE_IDLE -> Unit
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updatePlayPauseIcon()
            }

            override fun onTracksChanged(tracks: Tracks) {
                updateAudioButtonVisibility()
            }

            override fun onPlayerError(error: PlaybackException) {
                handler.removeCallbacks(bufferingTimeoutRunnable)
                handler.removeCallbacks(markWorkingRunnable)
                if (!isUserPaused) triggerFailover(isImmediate = true)
            }
        })

        player = exo
        binding.playerView.player = exo
    }

    private fun applyQualityCap(selector: DefaultTrackSelector, quality: String, lowRam: Boolean) {
        val builder = selector.buildUponParameters()
        when (quality.uppercase()) {
            "240P" -> builder.setMaxVideoSize(426, 240).setMaxVideoBitrate(450_000).setExceedVideoConstraintsIfNecessary(true)
            "360P" -> builder.setMaxVideoSize(640, 360).setMaxVideoBitrate(800_000).setExceedVideoConstraintsIfNecessary(true)
            "480P" -> builder.setMaxVideoSize(854, 480).setMaxVideoBitrate(1_200_000).setExceedVideoConstraintsIfNecessary(true)
            "720P" -> builder.setMaxVideoSize(1280, 720).setMaxVideoBitrate(2_800_000).setExceedVideoConstraintsIfNecessary(true)
            "1080P" -> builder.setMaxVideoSize(1920, 1080).setMaxVideoBitrate(Int.MAX_VALUE).setMaxVideoFrameRate(Int.MAX_VALUE).setExceedVideoConstraintsIfNecessary(true)
            "MAX" -> builder.clearVideoSizeConstraints().setMaxVideoBitrate(Int.MAX_VALUE).setMaxVideoFrameRate(Int.MAX_VALUE)
            else -> {
                if (lowRam) {
                    builder.setMaxVideoSize(1280, 720).setMaxVideoBitrate(2_800_000).setMaxVideoFrameRate(30).setExceedVideoConstraintsIfNecessary(true)
                } else {
                    builder.clearVideoSizeConstraints().setMaxVideoBitrate(Int.MAX_VALUE).setMaxVideoFrameRate(Int.MAX_VALUE)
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
        triedDohExoFallbackForChannel = false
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
        if (!isInPictureInPictureMode) showHud(focusControls = true)
    }

    private fun playServerAt(index: Int, directCookie: String? = directCookieGlobal) {
        val ch = currentChannel ?: return
        val stream = ch.servers.getOrNull(index) ?: return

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

        if (isVlcEngine() || activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER) {
            if (!systemSurfaceReady) {
                pendingSurfaceStart = stream to directCookie
                scheduleBufferingTimeout()
                return
            }
            startSurfaceEngineStream(stream, directCookie)
            return
        }

        val exo = player ?: return
        val dsFactory = app.network.createExoPlayerDataSourceFactory(
            userAgent = stream.userAgent,
            referer = stream.referer,
            cookie = directCookie
        )
        val mediaItem = MediaItem.fromUri(stream.url)
        val lowerUrl = stream.url.lowercase()
        val mediaSource = if (lowerUrl.contains(".m3u8") || lowerUrl.contains("/hls/")) {
            HlsMediaSource.Factory(dsFactory).setAllowChunklessPreparation(true).createMediaSource(mediaItem)
        } else {
            DefaultMediaSourceFactory(dsFactory).createMediaSource(mediaItem)
        }

        exo.stop()
        exo.volume = if (isMuted) 0f else 1f
        exo.setMediaSource(mediaSource)
        exo.prepare()
        exo.playWhenReady = true
        scheduleBufferingTimeout()
    }

    private fun startSurfaceEngineStream(stream: ServerStream, directCookie: String?) {
        if (isVlcEngine()) {
            startLibVlcStream(stream, directCookie)
        } else {
            startSystemMediaPlayer(stream, directCookie)
        }
    }

    private fun startLibVlcStream(stream: ServerStream, directCookie: String?) {
        val vlc = libVlc ?: return
        val mp = vlcPlayer ?: return
        try {
            attachVlcSurface()
            mp.stop()
            val media = Media(vlc, Uri.parse(stream.url))
            media.setHWDecoderEnabled(true, false)
            val ua = stream.userAgent?.takeIf { it.isNotBlank() && !it.contains("TvEasy/") }
                ?: app.prefs.customUserAgent
            media.addOption(":http-user-agent=$ua")
            if (!stream.referer.isNullOrBlank()) media.addOption(":http-referrer=${stream.referer}")
            if (!directCookie.isNullOrBlank()) media.addOption(":http-cookie=$directCookie")
            if (app.prefs.proxyType == PrefsManager.ProxyType.HTTP && app.prefs.proxyHost.isNotBlank() && app.prefs.proxyPort in 1..65535) {
                media.addOption(":http-proxy=http://${app.prefs.proxyHost}:${app.prefs.proxyPort}")
            }
            media.addOption(":network-caching=2500")
            media.addOption(":live-caching=2500")
            media.addOption(":http-reconnect")
            mp.media = media
            media.release()
            mp.volume = if (isMuted) 0 else 100
            mp.play()
            scheduleBufferingTimeout()
        } catch (_: Throwable) {
            if (!isUserPaused) triggerFailover(isImmediate = true)
        }
    }

    private fun startSystemMediaPlayer(stream: ServerStream, directCookie: String?) {
        releaseSystemPlayer()
        val mp = MediaPlayer()
        systemPlayer = mp
        try {
            mp.setAudioAttributes(
                android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            val headers = HashMap<String, String>()
            val ua = stream.userAgent?.takeIf { it.isNotBlank() && !it.contains("TvEasy/") }
                ?: app.prefs.customUserAgent
            headers["User-Agent"] = ua
            if (!stream.referer.isNullOrBlank()) headers["Referer"] = stream.referer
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
                binding.loadingOverlay.visibility = View.GONE
                binding.errorOverlay.visibility = View.GONE
                handler.removeCallbacks(bufferingTimeoutRunnable)
                val vol = if (isMuted) 0f else 1f
                readyMp.setVolume(vol, vol)
                if (!isUserPaused) {
                    readyMp.start()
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
            mp.setOnErrorListener { _, _, _ ->
                handler.removeCallbacks(bufferingTimeoutRunnable)
                handler.removeCallbacks(markWorkingRunnable)
                if (!isUserPaused) triggerFailover(isImmediate = true)
                true
            }
            mp.setOnCompletionListener {
                if (isVodMode) {
                    isUserPaused = true
                    updatePlayPauseIcon()
                    showHud(focusControls = true)
                } else if (!isUserPaused) {
                    triggerFailover(isImmediate = true)
                }
            }
            mp.prepareAsync()
            scheduleBufferingTimeout()
        } catch (_: Exception) {
            releaseSystemPlayer()
            if (!isUserPaused) triggerFailover(isImmediate = true)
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
            val videoRatio = if (mode == AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH) 16f / 9f
            else systemVideoWidth.toFloat() / systemVideoHeight.toFloat()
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
            is ServerFailoverController.FailoverAction.SwitchTo -> playServerAt(action.serverIndex)
            is ServerFailoverController.FailoverAction.AllServersFailed -> {
                if (isVlcEngine() && !triedDohExoFallbackForChannel) {
                    triedDohExoFallbackForChannel = true
                    Toast.makeText(this, R.string.doh_engine_fallback, Toast.LENGTH_SHORT).show()
                    releaseAllPlayers()
                    activeEngine = PrefsManager.PlayerEngine.EXO_TV_SAFE
                    binding.systemSurfaceView.visibility = View.GONE
                    binding.playerView.visibility = View.VISIBLE
                    initExoPlayer(preferSoftwareAudio = true)
                    playServerAt(ctrl.resetAll())
                    return
                }
                val ch = currentChannel
                if (ch != null && !isDirectStream && !isVodMode && !isInPictureInPictureMode && discoverTriedForChannelId != ch.id) {
                    startAutoDiscoverServers(ch)
                    return
                }
                binding.loadingOverlay.visibility = View.GONE
                val isIrSat = currentChannel?.countryCode.equals("IR_SAT", ignoreCase = true)
                binding.errorSubtitle.setText(
                    if (isIrSat) R.string.all_servers_failed_ir_sat else R.string.all_servers_failed_sub
                )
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
            if (isVodMode) seekByMs(-10_000L) else zapChannel(-1)
            resetHudTimer()
        }
        binding.btnPlayPause.setOnClickListener { togglePlayPause() }
        binding.btnStopVod.setOnClickListener { stopAndFinishVod() }
        binding.btnNextChannel.setOnClickListener {
            if (isVodMode) seekByMs(10_000L) else zapChannel(1)
            resetHudTimer()
        }
        binding.btnMute.setOnClickListener { toggleMute(); resetHudTimer() }

        binding.vodSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isSeekingVod = true
                handler.removeCallbacks(hideHudRunnable)
            }

            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val dur = getDurationMs()
                    if (dur > 0L) {
                        binding.vodCurrentTime.text = formatTimeMs(dur * progress / 1000L)
                    }
                }
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val dur = getDurationMs()
                val prog = seekBar?.progress ?: 0
                if (dur > 0L) seekToMs(dur * prog / 1000L)
                isSeekingVod = false
                resetHudTimer()
            }
        })

        binding.btnHudServers.setOnClickListener { showServersDialog() }
        binding.btnHudPrevEp.setOnClickListener { stepSeriesEpisode(-1) }
        binding.btnHudEpisode.setOnClickListener { showInPlayerSeriesDialog() }
        binding.btnHudNextEp.setOnClickListener { stepSeriesEpisode(1) }
        binding.btnHudAudio.setOnClickListener { showAudioAndSubtitleDialog() }
        binding.btnHudQuality.setOnClickListener { showQualityAndAudioDialog() }
        binding.btnHudAspect.setOnClickListener { cycleAspectRatio() }
        binding.btnHudPip.setOnClickListener { enterMiniPlayer() }
        binding.btnHudExternal.setOnClickListener { openCurrentInExternalPlayer() }
        binding.btnHudFav.setOnClickListener { toggleFavorite() }
        binding.btnHudReload.setOnClickListener { failover?.let { playServerAt(it.currentIndex) } }

        binding.btnErrorRetry.setOnClickListener { failover?.let { playServerAt(it.resetAll()) } }
        binding.btnErrorFindServers.setOnClickListener {
            currentChannel?.let { ch ->
                discoverTriedForChannelId = null
                startAutoDiscoverServers(ch)
            }
        }
        binding.btnCancelDiscover.setOnClickListener {
            discoverCancelled.set(true)
            discoverJob?.cancel()
            binding.discoverOverlay.visibility = View.GONE
            binding.errorOverlay.visibility = View.VISIBLE
            binding.btnErrorRetry.requestFocus()
        }
        binding.btnErrorPickServer.setOnClickListener { showServersDialog() }
        binding.btnErrorBack.setOnClickListener { finish() }
    }

    private fun startAutoDiscoverServers(ch: Channel) {
        discoverJob?.cancel()
        discoverCancelled.set(false)
        discoverTriedForChannelId = ch.id
        binding.loadingOverlay.visibility = View.GONE
        binding.errorOverlay.visibility = View.GONE
        binding.discoverProgressText.text = getString(R.string.discover_servers_title)
        binding.discoverOverlay.visibility = View.VISIBLE
        binding.btnCancelDiscover.requestFocus()

        discoverJob = lifecycleScope.launch {
            val found = app.repository.discoverAndTestServers(
                channel = ch,
                onProgress = { tested, total, workingCount ->
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed && !discoverCancelled.get()) {
                            binding.discoverProgressText.text = if (workingCount > 0) {
                                getString(R.string.discover_servers_found, workingCount)
                            } else {
                                getString(R.string.discover_servers_testing, tested, total)
                            }
                        }
                    }
                },
                isCancelled = { discoverCancelled.get() }
            )
            if (isFinishing || isDestroyed || discoverCancelled.get()) return@launch
            binding.discoverOverlay.visibility = View.GONE
            if (found.isNotEmpty()) {
                val updated = ch.copy(servers = (ch.servers + found).distinctBy { it.url }.take(15))
                currentChannel = updated
                val startIdx = (updated.servers.size - found.size).coerceAtLeast(0)
                failover = ServerFailoverController(
                    serverCount = updated.servers.size,
                    initialIndex = startIdx,
                    autoFailoverEnabled = app.prefs.autoFailover
                )
                Toast.makeText(
                    this@PlayerActivity,
                    getString(R.string.discover_servers_found, found.size),
                    Toast.LENGTH_SHORT
                ).show()
                playServerAt(startIdx)
            } else {
                Toast.makeText(this@PlayerActivity, R.string.discover_servers_none, Toast.LENGTH_SHORT).show()
                val isIrSat = ch.countryCode.equals("IR_SAT", ignoreCase = true)
                binding.errorSubtitle.setText(
                    if (isIrSat) R.string.all_servers_failed_ir_sat else R.string.all_servers_failed_sub
                )
                binding.errorOverlay.visibility = View.VISIBLE
                binding.btnErrorRetry.requestFocus()
            }
        }
    }

    private fun updateHudFocusChain() {
        val audioVisible = binding.btnHudAudio.visibility == View.VISIBLE
        val hasSeek = isVodMode
        val stopVisible = isVodMode
        val showSkip = !isDirectStream || isVodMode

        binding.btnHudServers.nextFocusRightId = if (audioVisible) R.id.btnHudAudio else R.id.btnHudQuality
        binding.btnHudQuality.nextFocusLeftId = if (audioVisible) R.id.btnHudAudio else R.id.btnHudServers
        binding.btnHudAspect.nextFocusRightId = if (pipSupported) R.id.btnHudPip else R.id.btnHudExternal
        binding.btnHudExternal.nextFocusLeftId = if (pipSupported) R.id.btnHudPip else R.id.btnHudAspect
        binding.btnHudExternal.nextFocusRightId = if (isDirectStream) R.id.btnHudReload else R.id.btnHudFav
        binding.btnHudReload.nextFocusLeftId = if (isDirectStream) R.id.btnHudExternal else R.id.btnHudFav
        binding.btnHudReload.nextFocusRightId = if (showSkip) R.id.btnPrevChannel else R.id.btnPlayPause
        binding.btnPlayPause.nextFocusLeftId = if (showSkip) R.id.btnPrevChannel else R.id.btnHudReload
        binding.btnPlayPause.nextFocusRightId = when {
            stopVisible -> R.id.btnStopVod
            showSkip -> R.id.btnNextChannel
            else -> R.id.btnMute
        }
        binding.btnStopVod.nextFocusLeftId = R.id.btnPlayPause
        binding.btnStopVod.nextFocusRightId = R.id.btnNextChannel
        binding.btnNextChannel.nextFocusLeftId = if (stopVisible) R.id.btnStopVod else R.id.btnPlayPause
        binding.btnMute.nextFocusLeftId = if (showSkip) R.id.btnNextChannel else R.id.btnPlayPause

        val upTarget = if (hasSeek) R.id.vodSeekBar else R.id.btnBackHud
        binding.btnPrevChannel.nextFocusUpId = upTarget
        binding.btnPlayPause.nextFocusUpId = upTarget
        binding.btnStopVod.nextFocusUpId = upTarget
        binding.btnNextChannel.nextFocusUpId = upTarget
        binding.btnMute.nextFocusUpId = upTarget
        binding.btnHudServers.nextFocusUpId = upTarget
        binding.btnHudAudio.nextFocusUpId = upTarget
        binding.btnHudQuality.nextFocusUpId = upTarget
    }

    private fun getDurationMs(): Long = when {
        isVlcEngine() -> try { vlcPlayer?.length ?: 0L } catch (_: Exception) { 0L }
        activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER -> try { systemPlayer?.duration?.toLong() ?: 0L } catch (_: Exception) { 0L }
        else -> {
            val d = player?.duration ?: C.TIME_UNSET
            if (d == C.TIME_UNSET || d < 0L) 0L else d
        }
    }

    private fun getPositionMs(): Long = when {
        isVlcEngine() -> try { vlcPlayer?.time ?: 0L } catch (_: Exception) { 0L }
        activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER -> try { systemPlayer?.currentPosition?.toLong() ?: 0L } catch (_: Exception) { 0L }
        else -> (player?.currentPosition ?: 0L).coerceAtLeast(0L)
    }

    private fun seekToMs(posMs: Long) {
        val dur = getDurationMs()
        val target = if (dur > 0L) posMs.coerceIn(0L, dur) else posMs.coerceAtLeast(0L)
        when {
            isVlcEngine() -> try { vlcPlayer?.time = target } catch (_: Exception) {}
            activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER -> try { systemPlayer?.seekTo(target.toInt()) } catch (_: Exception) {}
            else -> player?.seekTo(target)
        }
        updateVodProgress()
    }

    private fun seekByMs(deltaMs: Long) {
        seekToMs(getPositionMs() + deltaMs)
        if (!isInPictureInPictureMode) showHud(focusControls = false)
    }

    private fun stopAndFinishVod() {
        isUserPaused = true
        handler.removeCallbacks(vodProgressRunnable)
        releaseAllPlayers()
        finish()
    }

    private fun formatTimeMs(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600L
        val m = (totalSec % 3600L) / 60L
        val s = totalSec % 60L
        return if (h > 0L) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
        else String.format(Locale.US, "%02d:%02d", m, s)
    }

    private fun updateVodProgress() {
        if (!isVodMode || isSeekingVod) return
        val dur = getDurationMs()
        val pos = getPositionMs()
        binding.vodCurrentTime.text = formatTimeMs(pos)
        binding.vodTotalTime.text = if (dur > 0L) formatTimeMs(dur) else "--:--"
        binding.vodSeekBar.progress = if (dur > 0L) ((pos * 1000L) / dur).toInt().coerceIn(0, 1000) else 0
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
        if (launched) pauseForExternalPlayback()
    }

    private fun pauseForExternalPlayback() {
        isUserPaused = true
        player?.playWhenReady = false
        try {
            if (systemPlayer?.isPlaying == true) systemPlayer?.pause()
        } catch (_: Exception) {
        }
        try {
            if (vlcPlayer?.isPlaying == true) vlcPlayer?.pause()
        } catch (_: Exception) {
        }
        handler.removeCallbacks(bufferingTimeoutRunnable)
        binding.loadingOverlay.visibility = View.GONE
        updatePlayPauseIcon()
    }

    private fun togglePlayPause() {
        isUserPaused = !isUserPaused
        when {
            isVlcEngine() -> try {
                if (isUserPaused) vlcPlayer?.pause() else {
                    vlcPlayer?.play()
                    vlcPlayer?.volume = if (isMuted) 0 else 100
                }
            } catch (_: Exception) {
            }
            activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER -> try {
                if (isUserPaused) {
                    if (systemPlayer?.isPlaying == true) systemPlayer?.pause()
                } else {
                    systemPlayer?.start()
                    val vol = if (isMuted) 0f else 1f
                    systemPlayer?.setVolume(vol, vol)
                }
            } catch (_: Exception) {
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
        binding.btnPlayPause.setImageResource(if (isUserPaused) R.drawable.ic_play else R.drawable.ic_pause)
    }

    private fun toggleMute() {
        isMuted = !isMuted
        val vol = if (isMuted) 0f else 1f
        player?.volume = vol
        try {
            systemPlayer?.setVolume(vol, vol)
        } catch (_: Exception) {
        }
        try {
            vlcPlayer?.volume = if (isMuted) 0 else 100
        } catch (_: Exception) {
        }
        binding.btnMute.setImageResource(if (isMuted) R.drawable.ic_volume_off else R.drawable.ic_volume_up)
    }

    private fun showHud(focusControls: Boolean) {
        if (isInPictureInPictureMode) return
        binding.hudOverlay.visibility = View.VISIBLE
        if (focusControls) binding.btnPlayPause.post { binding.btnPlayPause.requestFocus() }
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
        if (!isUserPaused && !isInPictureInPictureMode) handler.postDelayed(hideHudRunnable, 6_000L)
    }

    private fun updateHudInfo() {
        val ch = currentChannel ?: return
        val ctrl = failover ?: return
        val activeSrv = ch.servers.getOrNull(ctrl.currentIndex)
        val isHalfPrice = activeSrv != null && IranTrafficHelper.isHalfPriceUrl(activeSrv.url, activeSrv.label)
        binding.hudChannelName.text = ch.name
        binding.hudFlag.setImageResource(CountryCatalog.flagResFor(ch.countryCode))
        binding.hudHalfPriceFlag.visibility = if (isHalfPrice) View.VISIBLE else View.GONE
        binding.hudServerBadge.text = getString(R.string.server_label, ctrl.currentIndex + 1, ch.servers.size) +
            if (isHalfPrice) " *" else ""
        binding.btnHudServers.text = "${ctrl.currentIndex + 1}/${ch.servers.size}"
        binding.btnHudFav.setImageResource(if (ch.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline)
        updateAudioButtonVisibility()
    }

    private fun formatFriendlyTrackLabel(rawLabel: String?, rawLang: String?, isSubtitle: Boolean = false): String {
        val combined = "${rawLabel.orEmpty()} ${rawLang.orEmpty()}".lowercase()
        return when {
            combined.contains("persian") || combined.contains("farsi") || combined.contains("fa") || combined.contains("فارسی") ->
                if (isSubtitle) getString(R.string.lang_fa) else getString(R.string.audio_persian_dub)
            combined.contains("english") || combined.contains("eng") || combined.contains("en") || combined.contains("انگلیسی") ->
                if (isSubtitle) getString(R.string.lang_en) else getString(R.string.audio_english_orig)
            !rawLabel.isNullOrBlank() -> rawLabel
            !rawLang.isNullOrBlank() -> rawLang
            else -> "Track"
        }
    }

    private fun countAvailableAudioAndSubTracks(): Pair<Int, Int> {
        val exo = player
        if (exo != null) {
            var audioCount = 0
            var subCount = 0
            for (group in exo.currentTracks.groups) {
                if (group.type == C.TRACK_TYPE_AUDIO) {
                    for (i in 0 until group.length) if (group.isTrackSupported(i)) audioCount++
                } else if (group.type == C.TRACK_TYPE_TEXT) {
                    for (i in 0 until group.length) if (group.isTrackSupported(i)) subCount++
                }
            }
            return audioCount to subCount
        }
        if (isVlcEngine()) {
            val mp = vlcPlayer
            val audioCount = try { mp?.audioTracks?.count { it.id >= 0 } ?: 0 } catch (_: Exception) { 0 }
            val subCount = try { mp?.spuTracks?.count { it.id >= 0 } ?: 0 } catch (_: Exception) { 0 }
            return audioCount to subCount
        }
        return 0 to 0
    }

    private fun updateAudioButtonVisibility() {
        val (audioCount, subCount) = countAvailableAudioAndSubTracks()
        val show = isVodMode || audioCount > 1 || subCount > 0
        binding.btnHudAudio.visibility = if (show) View.VISIBLE else View.GONE
        updateHudFocusChain()
    }

    private fun showAudioAndSubtitleDialog() {
        val items = mutableListOf<String>()
        val actions = mutableListOf<() -> Unit>()

        val exo = player
        if (exo != null) {
            val ts = trackSelector
            for (group in exo.currentTracks.groups) {
                if (group.type == C.TRACK_TYPE_AUDIO) {
                    for (i in 0 until group.length) {
                        if (!group.isTrackSupported(i)) continue
                        val fmt = group.getTrackFormat(i)
                        val label = formatFriendlyTrackLabel(fmt.label, fmt.language)
                        val mark = if (group.isTrackSelected(i)) " ✓" else ""
                        items.add("${getString(R.string.audio_track_label)}: $label$mark")
                        actions.add {
                            ts?.setParameters(
                                ts.buildUponParameters()
                                    .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, i))
                            )
                        }
                    }
                }
            }
            var hasSubs = false
            for (group in exo.currentTracks.groups) {
                if (group.type == C.TRACK_TYPE_TEXT) {
                    for (i in 0 until group.length) {
                        if (!group.isTrackSupported(i)) continue
                        hasSubs = true
                        val fmt = group.getTrackFormat(i)
                        val label = formatFriendlyTrackLabel(fmt.label, fmt.language, isSubtitle = true)
                        val mark = if (group.isTrackSelected(i)) " ✓" else ""
                        items.add("${getString(R.string.subtitle_label)}: $label$mark")
                        actions.add {
                            ts?.setParameters(
                                ts.buildUponParameters()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                    .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, i))
                            )
                        }
                    }
                }
            }
            if (hasSubs) {
                items.add("${getString(R.string.subtitle_label)}: ${getString(R.string.subtitle_off)}")
                actions.add {
                    ts?.setParameters(
                        ts.buildUponParameters()
                            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                    )
                }
            }
        } else if (isVlcEngine()) {
            val mp = vlcPlayer
            val activeAudio = try { mp?.audioTrack ?: -1 } catch (_: Exception) { -1 }
            try { mp?.audioTracks } catch (_: Exception) { null }?.forEach { t ->
                if (t.id < 0) return@forEach
                val label = formatFriendlyTrackLabel(t.name, null)
                val mark = if (t.id == activeAudio) " ✓" else ""
                items.add("${getString(R.string.audio_track_label)}: $label$mark")
                actions.add { mp?.setAudioTrack(t.id) }
            }
            val activeSub = try { mp?.spuTrack ?: -1 } catch (_: Exception) { -1 }
            val subs = try { mp?.spuTracks } catch (_: Exception) { null }?.filter { it.id >= 0 }.orEmpty()
            subs.forEach { t ->
                val label = formatFriendlyTrackLabel(t.name, null, isSubtitle = true)
                val mark = if (t.id == activeSub) " ✓" else ""
                items.add("${getString(R.string.subtitle_label)}: $label$mark")
                actions.add { mp?.setSpuTrack(t.id) }
            }
            if (subs.isNotEmpty()) {
                val offMark = if (activeSub == -1) " ✓" else ""
                items.add("${getString(R.string.subtitle_label)}: ${getString(R.string.subtitle_off)}$offMark")
                actions.add { mp?.setSpuTrack(-1) }
            }
        }

        if (items.isEmpty()) {
            Toast.makeText(this, R.string.no_extra_tracks, Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.btn_audio_tracks)
            .setItems(items.toTypedArray()) { dialog, which ->
                actions.getOrNull(which)?.invoke()
                Toast.makeText(this, items[which].replace(" ✓", ""), Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                resetHudTimer()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun initSeriesSwitcher(targetIntent: Intent) {
        seriesTitle = targetIntent.getStringExtra(EXTRA_SERIES_TITLE).orEmpty()
        seriesSeasonsJson = targetIntent.getStringExtra(EXTRA_SERIES_SEASONS_JSON).orEmpty()
        seriesSeasonNumber = targetIntent.getIntExtra(EXTRA_SERIES_SEASON, 1)
        seriesEpisodeNumber = targetIntent.getIntExtra(EXTRA_SERIES_EPISODE, 1)
        seriesSeasons = parseSeriesSeasons(seriesSeasonsJson)
        updateSeriesSwitcherUi()
    }

    private fun parseSeriesSeasons(raw: String): List<MlSeasonRef> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = org.json.JSONArray(raw)
            val out = mutableListOf<MlSeasonRef>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val sn = obj.optInt("seasonNumber", i + 1)
                val epsArr = obj.optJSONArray("episodes") ?: continue
                val eps = mutableListOf<MlEpRef>()
                for (j in 0 until epsArr.length()) {
                    val eo = epsArr.optJSONObject(j) ?: continue
                    val uid = eo.optString("uid")
                    if (uid.isNotBlank()) eps.add(MlEpRef(eo.optInt("number", j + 1), uid))
                }
                if (eps.isNotEmpty()) out.add(MlSeasonRef(sn, eps))
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun updateSeriesSwitcherUi() {
        val show = seriesSeasons.isNotEmpty()
        binding.btnHudPrevEp.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnHudEpisode.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnHudNextEp.visibility = if (show) View.VISIBLE else View.GONE
        if (show) {
            binding.btnHudEpisode.text = "S${seriesSeasonNumber} E${seriesEpisodeNumber} ▾"
        }
    }

    private fun stepSeriesEpisode(delta: Int) {
        if (seriesSeasons.isEmpty()) return
        val sIdx = seriesSeasons.indexOfFirst { it.seasonNumber == seriesSeasonNumber }.coerceAtLeast(0)
        val curSeason = seriesSeasons[sIdx]
        val eIdx = curSeason.episodes.indexOfFirst { it.number == seriesEpisodeNumber }.coerceAtLeast(0)
        var ns = sIdx
        var ne = eIdx + delta
        if (ne < 0) {
            if (ns > 0) { ns -= 1; ne = seriesSeasons[ns].episodes.lastIndex } else return
        } else if (ne >= curSeason.episodes.size) {
            if (ns < seriesSeasons.lastIndex) { ns += 1; ne = 0 } else return
        }
        switchToMlEpisode(seriesSeasons[ns].seasonNumber, seriesSeasons[ns].episodes[ne])
    }

    private fun showInPlayerSeriesDialog() {
        if (seriesSeasons.isEmpty()) return
        val sLabels = seriesSeasons.map { "${getString(R.string.season_number, it.seasonNumber)} (${it.episodes.size})" }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("$seriesTitle — ${getString(R.string.select_season)}")
            .setItems(sLabels) { d, sIdx ->
                d.dismiss()
                val season = seriesSeasons[sIdx]
                val eLabels = season.episodes.map { getString(R.string.episode_number, it.number) }.toTypedArray()
                AlertDialog.Builder(this)
                    .setTitle("$seriesTitle — S${season.seasonNumber}")
                    .setItems(eLabels) { d2, eIdx ->
                        d2.dismiss()
                        switchToMlEpisode(season.seasonNumber, season.episodes[eIdx])
                    }
                    .setNegativeButton(R.string.cancel, null)
                    .show()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun switchToMlEpisode(seasonNumber: Int, ep: MlEpRef) {
        lifecycleScope.launch {
            binding.loadingOverlay.visibility = View.VISIBLE
            binding.loadingText.text = "S${seasonNumber} E${ep.number}…"
            val stream = app.movieLandClient.fetchEpisodeStream(ep.uid).getOrNull()
            if (stream == null || stream.url.isBlank()) {
                binding.loadingOverlay.visibility = View.GONE
                Toast.makeText(this@PlayerActivity, R.string.all_servers_failed, Toast.LENGTH_SHORT).show()
                return@launch
            }
            seriesSeasonNumber = seasonNumber
            seriesEpisodeNumber = ep.number
            updateSeriesSwitcherUi()
            val newTitle = "$seriesTitle (S${seasonNumber} E${ep.number})"
            val nextChannel = Channel(
                id = "DIRECT:${stream.url}",
                name = newTitle,
                normalizedKey = "direct",
                countryCode = "IR",
                servers = listOf(
                    ServerStream(
                        url = stream.url,
                        label = getString(R.string.server_iran_movieland),
                        sourceName = "VOD",
                        userAgent = app.prefs.customUserAgent,
                        referer = stream.referer
                    )
                )
            )
            playChannel(nextChannel, directCookie = directCookieGlobal)
        }
    }

    private fun showServersDialog() {
        val ch = currentChannel ?: return
        val ctrl = failover ?: return
        val density = resources.displayMetrics.density
        val padH = (16 * density).toInt()
        val padV = (12 * density).toInt()

        val adapter = object : ArrayAdapter<ServerStream>(this, android.R.layout.simple_list_item_1, ch.servers) {
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                val srv = ch.servers[position]
                val isHalfPrice = IranTrafficHelper.isHalfPriceUrl(srv.url, srv.label)
                val isActive = position == ctrl.currentIndex
                val row = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(padH, padV, padH, padV)
                }
                if (isHalfPrice) {
                    val flag = ImageView(context).apply {
                        setImageResource(R.drawable.ic_flag_ir)
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        layoutParams = LinearLayout.LayoutParams(
                            (24 * density).toInt(),
                            (16 * density).toInt()
                        ).apply { marginEnd = (10 * density).toInt() }
                    }
                    row.addView(flag)
                }
                val base = getString(R.string.server_item_title, position + 1)
                val detail = srv.label.ifBlank { srv.sourceName }
                val star = if (isHalfPrice) " *" else ""
                val activeTag = if (isActive) " [${getString(R.string.server_active)}]" else ""
                val tv = TextView(context).apply {
                    text = if (detail.isNotBlank()) "$base — $detail$star$activeTag" else "$base$star$activeTag"
                    textSize = 14f
                    setTextColor(
                        ContextCompat.getColor(
                            context,
                            if (isActive) R.color.accent_primary else R.color.text_primary
                        )
                    )
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                }
                row.addView(tv)
                return row
            }
        }

        val noteView = TextView(this).apply {
            text = getString(R.string.iran_half_price_note)
            textSize = 11.5f
            setTextColor(ContextCompat.getColor(this@PlayerActivity, R.color.text_secondary))
            setPadding(padH, (8 * density).toInt(), padH, (10 * density).toInt())
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("${ch.name} — ${getString(R.string.btn_servers)}")
            .setAdapter(adapter) { d, which ->
                d.dismiss()
                playServerAt(ctrl.selectManually(which))
                resetHudTimer()
            }
            .setNegativeButton(R.string.cancel, null)
            .create()
        dialog.listView.addFooterView(noteView, null, false)
        dialog.show()
    }

    private fun showQualityAndAudioDialog() {
        val qualityKeys = arrayOf("AUTO", "240p", "360p", "480p", "720p", "1080p", "MAX")
        val qualityLabels = listOf(
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_auto)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_240)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_360)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_480)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_720)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_1080)}",
            "${getString(R.string.btn_quality)}: ${getString(R.string.quality_max)}"
        )

        val speedValues = if (isVodMode) floatArrayOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f) else floatArrayOf()
        val speedPrefix = getString(R.string.playback_speed_label)
        val speedLabels = speedValues.map { spd ->
            val txt = if (spd == spd.toInt().toFloat()) "${spd.toInt()}x" else "${spd}x"
            "$speedPrefix: $txt" + if (kotlin.math.abs(playbackSpeed - spd) < 0.01f) " ✓" else ""
        }

        val engineValues = arrayOf(
            PrefsManager.PlayerEngine.LIBVLC_OPENSL,
            PrefsManager.PlayerEngine.LIBVLC_AUDIOTRACK,
            PrefsManager.PlayerEngine.EXO_TV_SAFE,
            PrefsManager.PlayerEngine.EXO_DEFAULT,
            PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER
        )
        val enginePrefix = getString(R.string.settings_player_engine)
        val engineLabels = listOf(
            "$enginePrefix: ${getString(R.string.engine_vlc_opensl)}" + if (activeEngine == PrefsManager.PlayerEngine.LIBVLC_OPENSL) " ✓" else "",
            "$enginePrefix: ${getString(R.string.engine_vlc_audiotrack)}" + if (activeEngine == PrefsManager.PlayerEngine.LIBVLC_AUDIOTRACK) " ✓" else "",
            "$enginePrefix: ${getString(R.string.engine_exo_tv_safe)}" + if (activeEngine == PrefsManager.PlayerEngine.EXO_TV_SAFE) " ✓" else "",
            "$enginePrefix: ${getString(R.string.engine_exo_default)}" + if (activeEngine == PrefsManager.PlayerEngine.EXO_DEFAULT) " ✓" else "",
            "$enginePrefix: ${getString(R.string.engine_system_mp)}" + if (activeEngine == PrefsManager.PlayerEngine.SYSTEM_MEDIA_PLAYER) " ✓" else ""
        )

        val items = mutableListOf<String>()
        items.addAll(qualityLabels.mapIndexed { idx, label ->
            if (app.prefs.maxQuality.equals(qualityKeys[idx], ignoreCase = true)) "$label ✓" else label
        })
        items.addAll(speedLabels)
        items.addAll(engineLabels)

        val exoAudioGroups = mutableListOf<Pair<Tracks.Group, Int>>()
        val vlcAudioIds = mutableListOf<Int>()

        val exo = player
        if (exo != null) {
            for (group in exo.currentTracks.groups) {
                if (group.type == C.TRACK_TYPE_AUDIO) {
                    for (i in 0 until group.length) {
                        if (group.isTrackSupported(i)) {
                            val fmt = group.getTrackFormat(i)
                            val label = fmt.label ?: fmt.language ?: "Track"
                            val selectedMark = if (group.isTrackSelected(i)) " ✓" else ""
                            items.add("${getString(R.string.audio_track_label)}: $label$selectedMark")
                            exoAudioGroups.add(group to i)
                        }
                    }
                }
            }
        } else if (isVlcEngine()) {
            val mp = vlcPlayer
            val tracks = try { mp?.audioTracks } catch (_: Exception) { null }
            val activeId = try { mp?.audioTrack ?: -1 } catch (_: Exception) { -1 }
            tracks?.forEach { t ->
                val mark = if (t.id == activeId) " ✓" else ""
                items.add("${getString(R.string.audio_track_label)}: ${t.name}$mark")
                vlcAudioIds.add(t.id)
            }
        }

        val qualityCount = qualityKeys.size
        val speedEnd = qualityCount + speedValues.size
        val engineEnd = speedEnd + engineValues.size

        AlertDialog.Builder(this)
            .setTitle(R.string.playback_settings_title)
            .setItems(items.toTypedArray()) { dialog, which ->
                when {
                    which < qualityCount -> {
                        val chosen = qualityKeys[which]
                        app.prefs.maxQuality = chosen
                        trackSelector?.let {
                            applyQualityCap(it, chosen, DeviceUtils.isLowRamModeActive(this, app.prefs) || DeviceUtils.isTv(this))
                        }
                        Toast.makeText(this, qualityLabels[which], Toast.LENGTH_SHORT).show()
                    }
                    which < speedEnd -> {
                        val spd = speedValues[which - qualityCount]
                        playbackSpeed = spd
                        player?.setPlaybackSpeed(spd)
                        try { vlcPlayer?.rate = spd } catch (_: Exception) {}
                        Toast.makeText(this, speedLabels[which - qualityCount].replace(" ✓", ""), Toast.LENGTH_SHORT).show()
                    }
                    which < engineEnd -> {
                        val chosenEngine = engineValues[which - speedEnd]
                        if (chosenEngine != activeEngine) {
                            app.prefs.playerEngine = chosenEngine
                            val currentIdx = failover?.currentIndex ?: 0
                            initActivePlayer()
                            playServerAt(currentIdx)
                        }
                        Toast.makeText(this, engineLabels[which - speedEnd].replace(" ✓", ""), Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        val audioIdx = which - engineEnd
                        if (isVlcEngine() && audioIdx in vlcAudioIds.indices) {
                            vlcPlayer?.setAudioTrack(vlcAudioIds[audioIdx])
                            Toast.makeText(this, items[which], Toast.LENGTH_SHORT).show()
                        } else if (trackSelector != null && audioIdx in exoAudioGroups.indices) {
                            val (grp, trackIdx) = exoAudioGroups[audioIdx]
                            trackSelector?.setParameters(
                                trackSelector!!.buildUponParameters()
                                    .setOverrideForType(TrackSelectionOverride(grp.mediaTrackGroup, trackIdx))
                            )
                            Toast.makeText(this, items[which], Toast.LENGTH_SHORT).show()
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
        if (isVlcEngine()) applyVlcAspect() else applySystemSurfaceAspect()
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
            Toast.makeText(this@PlayerActivity, if (nowFav) R.string.added_favorite else R.string.removed_favorite, Toast.LENGTH_SHORT).show()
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
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_SPACE -> { togglePlayPause(); return true }
                KeyEvent.KEYCODE_MEDIA_STOP -> if (isVodMode) { stopAndFinishVod(); return true }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> if (!hudVisible && !errorVisible) { showHud(true); return true }
                KeyEvent.KEYCODE_CHANNEL_UP -> { if (!isVodMode) zapChannel(1); return true }
                KeyEvent.KEYCODE_CHANNEL_DOWN -> { if (!isVodMode) zapChannel(-1); return true }
                KeyEvent.KEYCODE_DPAD_UP -> if (!hudVisible && !errorVisible) { if (!isVodMode) zapChannel(1); return true }
                KeyEvent.KEYCODE_DPAD_DOWN -> if (!hudVisible && !errorVisible) { if (!isVodMode) zapChannel(-1); return true }
                KeyEvent.KEYCODE_DPAD_RIGHT -> if (!hudVisible && !errorVisible) {
                    if (isVodMode) seekByMs(10_000L) else failover?.let { playServerAt(it.nextServerManual()) }
                    return true
                }
                KeyEvent.KEYCODE_DPAD_LEFT -> if (!hudVisible && !errorVisible) {
                    if (isVodMode) seekByMs(-10_000L) else failover?.let { playServerAt(it.prevServerManual()) }
                    return true
                }
                KeyEvent.KEYCODE_MENU -> { showServersDialog(); return true }
                KeyEvent.KEYCODE_BACK -> if (hudVisible && !isUserPaused) { binding.hudOverlay.visibility = View.GONE; return true }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun cancelTimers() {
        handler.removeCallbacks(hideHudRunnable)
        handler.removeCallbacks(bufferingTimeoutRunnable)
        handler.removeCallbacks(markWorkingRunnable)
        handler.removeCallbacks(vodProgressRunnable)
    }

    private fun releaseSystemPlayer() {
        val mp = systemPlayer ?: return
        systemPlayer = null
        try { mp.reset(); mp.release() } catch (_: Exception) {}
    }

    private fun releaseVlcPlayer() {
        val mp = vlcPlayer
        vlcPlayer = null
        val vlc = libVlc
        libVlc = null
        try {
            mp?.stop()
            mp?.vlcVout?.detachViews()
            mp?.release()
        } catch (_: Exception) {}
        try { vlc?.release() } catch (_: Exception) {}
    }

    private fun releaseAllPlayers() {
        binding.playerView.player = null
        player?.release()
        player = null
        trackSelector = null
        releaseSystemPlayer()
        releaseVlcPlayer()
    }

    companion object {
        const val EXTRA_CHANNEL_ID = "channel_id"
        const val EXTRA_CHANNEL_IDS = "channel_ids"
        const val EXTRA_DIRECT_URL = "direct_url"
        const val EXTRA_DIRECT_TITLE = "direct_title"
        const val EXTRA_REFERER = "referer"
        const val EXTRA_USER_AGENT = "user_agent"
        const val EXTRA_COOKIE = "cookie"
        const val EXTRA_IS_VOD = "is_vod"
        const val EXTRA_SERIES_TITLE = "series_title"
        const val EXTRA_SERIES_SEASONS_JSON = "series_seasons_json"
        const val EXTRA_SERIES_SEASON = "series_season"
        const val EXTRA_SERIES_EPISODE = "series_episode"

        private const val ACTION_PIP_TOGGLE_PLAY = "com.tveasy.app.PIP_TOGGLE_PLAY"
        private const val ACTION_PIP_NEXT_CHANNEL = "com.tveasy.app.PIP_NEXT_CHANNEL"
    }
}
