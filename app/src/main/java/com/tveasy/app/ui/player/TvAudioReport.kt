package com.tveasy.app.ui.player

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.appcompat.app.AlertDialog
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import com.tveasy.app.R
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** One local report per TV player. No media, URLs or identifiers are sent anywhere. */
@OptIn(UnstableApi::class)
internal class TvAudioReport : AnalyticsListener, TeeAudioProcessor.AudioBufferSink {
    private var decoder: String? = null
    private var problem: Int? = null
    private var pcm16 = false
    @Volatile private var lastBuffer = -1L
    @Volatile private var lastSignal = -1L
    private val handler = Handler(Looper.getMainLooper())
    private var tone: ToneGenerator? = null
    private val stopTone = Runnable { releaseTone() }

    fun reset() {
        decoder = null
        problem = null
        lastBuffer = -1L
        lastSignal = -1L
    }

    override fun onAudioDecoderInitialized(
        eventTime: AnalyticsListener.EventTime, decoderName: String,
        initializedTimestampMs: Long, initializationDurationMs: Long
    ) {
        decoder = decoderName
        problem = null
    }

    override fun onAudioSinkError(eventTime: AnalyticsListener.EventTime, audioSinkError: Exception) {
        problem = R.string.tv_audio_output_error
    }

    override fun onAudioCodecError(eventTime: AnalyticsListener.EventTime, audioCodecError: Exception) {
        problem = R.string.tv_audio_decoder_error
    }

    override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
        pcm16 = encoding == C.ENCODING_PCM_16BIT
        lastBuffer = -1L
        lastSignal = -1L
    }

    override fun handleBuffer(buffer: ByteBuffer) {
        if (!pcm16 || buffer.remaining() < 2) return
        val now = SystemClock.elapsedRealtime()
        lastBuffer = now
        if (TvAudioPolicy.hasSignal(buffer.order(ByteOrder.nativeOrder()))) lastSignal = now
    }

    fun show(context: Context, exo: ExoPlayer?, system: MediaPlayer?, muted: Boolean, safe: Boolean) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val stream = AudioManager.STREAM_MUSIC
        val level = audio.getStreamVolume(stream)
        val flags = mutableListOf<String>()
        flags += context.getString(R.string.tv_audio_level, level, audio.getStreamMaxVolume(stream))
        if (level == 0 || audio.isStreamMute(stream)) flags += context.getString(R.string.tv_audio_device_muted)
        if (muted || exo?.volume == 0f) flags += context.getString(R.string.tv_audio_app_muted)
        if (exo != null) {
            val tracks = exo.currentTracks
            flags += context.getString(when {
                exo.playbackState != Player.STATE_READY -> R.string.tv_audio_wait
                !tracks.containsType(C.TRACK_TYPE_AUDIO) -> R.string.tv_audio_missing
                !tracks.isTypeSupported(C.TRACK_TYPE_AUDIO) -> R.string.tv_audio_unsupported
                !tracks.isTypeSelected(C.TRACK_TYPE_AUDIO) -> R.string.tv_audio_not_selected
                exo.playbackSuppressionReason != Player.PLAYBACK_SUPPRESSION_REASON_NONE -> R.string.tv_audio_suppressed
                else -> R.string.tv_audio_selected
            })
            listOfNotNull(exo.audioFormat?.sampleMimeType, decoder).joinToString(" · ")
                .takeIf { it.isNotEmpty() }?.let { flags += it }
            problem?.let { flags += context.getString(it) }
            if (safe && exo.isPlaying && tracks.isTypeSelected(C.TRACK_TYPE_AUDIO)) {
                val now = SystemClock.elapsedRealtime()
                flags += context.getString(when {
                    lastBuffer < 0 || now - lastBuffer > 4000 -> R.string.tv_audio_wait
                    lastSignal >= 0 && now - lastSignal <= 4000 -> R.string.tv_audio_signal
                    else -> R.string.tv_audio_quiet
                })
            }
        } else {
            val selected = try {
                system?.getSelectedTrack(MediaPlayer.TrackInfo.MEDIA_TRACK_TYPE_AUDIO)
            } catch (_: RuntimeException) { null }
            flags += context.getString(when {
                selected == null -> R.string.tv_audio_wait
                selected < 0 -> R.string.tv_audio_not_selected
                else -> R.string.tv_audio_selected
            })
        }
        flags += context.getString(R.string.tv_audio_tone_hint)
        val dialog = AlertDialog.Builder(context)
            .setTitle(R.string.tv_audio_test)
            .setMessage(flags.joinToString("\n"))
            .setPositiveButton(R.string.tv_audio_beep, null)
            .setNegativeButton(R.string.done, null)
            .setOnDismissListener { releaseTone() }
            .show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            releaseTone()
            val started = try {
                val generator = ToneGenerator(stream, 35)
                tone = generator
                generator.startTone(ToneGenerator.TONE_DTMF_5, 450)
            } catch (_: RuntimeException) { false }
            if (started) handler.postDelayed(stopTone, 600L) else {
                releaseTone()
                Toast.makeText(context, R.string.tv_audio_tone_error, Toast.LENGTH_LONG).show()
            }
        }
    }

    fun releaseTone() {
        handler.removeCallbacks(stopTone)
        tone?.release()
        tone = null
    }
}
