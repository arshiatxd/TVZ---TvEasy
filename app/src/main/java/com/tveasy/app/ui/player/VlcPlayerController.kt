package com.tveasy.app.ui.player

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer
import org.videolan.libvlc.util.VLCVideoLayout

/**
 * Wraps LibVLC (org.videolan.libvlc.MediaPlayer) in its own compilation unit so it never
 * collides with android.media.MediaPlayer inside PlayerActivity.
 */
class VlcPlayerController(
    private val context: Context,
    private val onBuffering: () -> Unit,
    private val onPlaying: () -> Unit,
    private val onError: () -> Unit,
    private val onEnded: () -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var libVlc: LibVLC? = null
    private var mediaPlayer: MediaPlayer? = null
    private var attachedLayout: VLCVideoLayout? = null
    private var currentAudioSummary: String? = null
    private var isInitialized = false

    fun init(layout: VLCVideoLayout, useOpenSlEs: Boolean, lowRam: Boolean): Boolean {
        release()
        return try {
            val options = VlcOptionsBuilder.buildLibVlcOptions(useOpenSlEs, lowRam)
            val vlc = LibVLC(context.applicationContext, options)
            val mp = MediaPlayer(vlc)
            mp.attachViews(layout, null, false, false)
            mp.setEventListener { event ->
                when (event.type) {
                    MediaPlayer.Event.Buffering -> {
                        if (event.buffering < 100f) {
                            mainHandler.post(onBuffering)
                        }
                    }
                    MediaPlayer.Event.Playing -> {
                        currentAudioSummary = buildAudioSummary(mp)
                        mainHandler.post(onPlaying)
                    }
                    MediaPlayer.Event.ESAdded -> {
                        currentAudioSummary = buildAudioSummary(mp)
                    }
                    MediaPlayer.Event.EncounteredError -> mainHandler.post(onError)
                    MediaPlayer.Event.EndReached -> mainHandler.post(onEnded)
                }
            }
            libVlc = vlc
            mediaPlayer = mp
            attachedLayout = layout
            isInitialized = true
            true
        } catch (_: Throwable) {
            release()
            false
        }
    }

    fun play(
        url: String,
        userAgent: String,
        referer: String?,
        cookie: String?,
        muted: Boolean
    ): Boolean {
        val vlc = libVlc ?: return false
        val mp = mediaPlayer ?: return false
        currentAudioSummary = null
        return try {
            mp.stop()
            val media = Media(vlc, Uri.parse(url))
            // Enable HW video decode while disabling Android 8.0 direct-rendering glitches on MStar
            media.setHWDecoderEnabled(true, false)
            VlcOptionsBuilder.buildMediaOptions(userAgent, referer, cookie).forEach { opt ->
                media.addOption(opt)
            }
            mp.media = media
            media.release()
            mp.setVolume(if (muted) 0 else 100)
            mp.play()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun setPaused(paused: Boolean) {
        val mp = mediaPlayer ?: return
        try {
            if (paused) {
                mp.pause()
            } else {
                mp.play()
            }
        } catch (_: Throwable) {
            // Safe state toggle
        }
    }

    fun setMuted(muted: Boolean) {
        val mp = mediaPlayer ?: return
        try {
            mp.setVolume(if (muted) 0 else 100)
        } catch (_: Throwable) {
            // Ignore when player not ready
        }
    }

    fun setAspectMode(index: Int) {
        val mp = mediaPlayer ?: return
        val scale = when (index) {
            1 -> MediaPlayer.ScaleType.SURFACE_FILL
            2 -> MediaPlayer.ScaleType.SURFACE_FIT_SCREEN
            3 -> MediaPlayer.ScaleType.SURFACE_16_9
            else -> MediaPlayer.ScaleType.SURFACE_BEST_FIT
        }
        try {
            mp.videoScale = scale
        } catch (_: Throwable) {
            // Safe scale change
        }
    }

    fun getAudioTracks(): List<Pair<Int, String>> {
        val mp = mediaPlayer ?: return emptyList()
        return try {
            mp.audioTracks?.mapNotNull { track ->
                if (track.id < 0) null else track.id to (track.name ?: "Track ${track.id}")
            }.orEmpty()
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun getCurrentAudioTrackId(): Int {
        return try {
            mediaPlayer?.audioTrack ?: -1
        } catch (_: Throwable) {
            -1
        }
    }

    fun selectAudioTrack(id: Int) {
        try {
            mediaPlayer?.audioTrack = id
        } catch (_: Throwable) {
            // Safe selection
        }
    }

    fun getCurrentAudioSummary(): String? = currentAudioSummary

    fun isReady(): Boolean = isInitialized && mediaPlayer != null

    fun release() {
        isInitialized = false
        currentAudioSummary = null
        mainHandler.removeCallbacksAndMessages(null)
        val mp = mediaPlayer
        mediaPlayer = null
        val vlc = libVlc
        libVlc = null
        attachedLayout = null
        try {
            mp?.setEventListener(null)
            mp?.stop()
            mp?.detachViews()
            mp?.release()
        } catch (_: Throwable) {
            // Safe teardown
        }
        try {
            vlc?.release()
        } catch (_: Throwable) {
            // Safe teardown
        }
    }

    private fun buildAudioSummary(mp: MediaPlayer): String? {
        return try {
            val activeId = mp.audioTrack
            val trackName = mp.audioTracks?.firstOrNull { it.id == activeId }?.name
            if (!trackName.isNullOrBlank()) {
                "VLC track#$activeId ($trackName)"
            } else if (activeId >= 0) {
                "VLC track#$activeId"
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        }
    }
}
