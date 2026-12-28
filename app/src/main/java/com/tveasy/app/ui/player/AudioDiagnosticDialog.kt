package com.tveasy.app.ui.player

import android.content.Context
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer as AndroidMediaPlayer
import android.media.ToneGenerator
import android.net.Uri
import android.util.TypedValue
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import com.tveasy.app.R
import com.tveasy.app.data.PrefsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.videolan.libvlc.LibVLC
import org.videolan.libvlc.Media
import org.videolan.libvlc.MediaPlayer as VlcMediaPlayer
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.sin

object AudioDiagnosticDialog {

    fun show(
        context: Context,
        scope: CoroutineScope,
        activeEngine: PrefsManager.PlayerEngine,
        currentAudioSummary: String? = null
    ) {
        val controller = TvAudioFocusController(context)
        val density = context.resources.displayMetrics.density
        fun dp(v: Int): Int = (v * density).toInt()

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(12))
        }

        val titleView = TextView(context).apply {
            text = context.getString(R.string.audio_diag_title)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            setTypeface(typeface, Typeface.BOLD)
        }
        root.addView(titleView)

        val telemetryView = TextView(context).apply {
            setBackgroundResource(R.drawable.bg_panel)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setTextIsSelectable(true)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(12)
                bottomMargin = dp(12)
            }
        }
        fun refreshTelemetry() {
            telemetryView.text = buildString {
                appendLine("Engine: ${activeEngine.value}")
                if (!currentAudioSummary.isNullOrBlank()) {
                    appendLine("Stream Audio: $currentAudioSummary")
                }
                append(controller.getDiagnostics(context))
            }
        }
        refreshTelemetry()
        root.addView(telemetryView)

        val buttonItems: List<Pair<Int, () -> Unit>> = listOf(
            R.string.audio_diag_test_opensl to {
                playOpenSlVlcBeep(context, scope, controller) { refreshTelemetry() }
            },
            R.string.audio_diag_test_stream_at to {
                playAudioTrackStreamBeep(context, scope, controller) { refreshTelemetry() }
            },
            R.string.audio_diag_test_mp_wav to {
                playMediaPlayerWavBeep(context, scope, controller) { refreshTelemetry() }
            },
            R.string.audio_diag_test_multi_reset to {
                playMultiStreamResetBeep(context, scope, controller) { refreshTelemetry() }
            }
        )

        var firstButton: AppCompatButton? = null
        buttonItems.forEach { (labelRes, action) ->
            val btn = AppCompatButton(context).apply {
                text = context.getString(labelRes)
                isAllCaps = false
                setBackgroundResource(R.drawable.bg_focusable_button)
                setTextColor(ContextCompat.getColorStateList(context, R.color.focus_button_text))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setPadding(dp(14), dp(8), dp(14), dp(8))
                isFocusable = true
                isClickable = true
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(8)
                }
                setOnClickListener { action() }
            }
            if (firstButton == null) firstButton = btn
            root.addView(btn)
        }

        val scroll = ScrollView(context).apply {
            addView(root)
        }

        val dialog = AlertDialog.Builder(context, R.style.ThemeOverlay_TvEasy_GlassDialog)
            .setView(scroll)
            .setNegativeButton(R.string.done, null)
            .show()

        firstButton?.post { firstButton?.requestFocus() }
        dialog.setOnDismissListener { controller.release() }
    }

    private fun playOpenSlVlcBeep(
        context: Context,
        scope: CoroutineScope,
        controller: TvAudioFocusController,
        onDone: () -> Unit
    ) {
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                var vlc: LibVLC? = null
                var mp: VlcMediaPlayer? = null
                try {
                    controller.forceUnmuteAndEnsureVolume(80)
                    val wavFile = ensureDoubleToneWav(context.applicationContext)
                    vlc = LibVLC(context.applicationContext, arrayListOf("--aout=opensles", "--stereo-mode=1"))
                    mp = VlcMediaPlayer(vlc)
                    val media = Media(vlc, Uri.fromFile(wavFile))
                    mp.media = media
                    media.release()
                    mp.setVolume(100)
                    mp.play()
                    Thread.sleep(1_100L)
                    true
                } catch (_: Throwable) {
                    false
                } finally {
                    try {
                        mp?.stop()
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
            }
            onDone()
            Toast.makeText(
                context,
                if (ok) R.string.audio_diag_beep_sent else R.string.audio_diag_beep_failed,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun playAudioTrackStreamBeep(
        context: Context,
        scope: CoroutineScope,
        controller: TvAudioFocusController,
        onDone: () -> Unit
    ) {
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                var track: AudioTrack? = null
                try {
                    controller.forceUnmuteAndEnsureVolume(80)
                    val sampleRate = AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC)
                        .takeIf { it in 32_000..96_000 } ?: 48_000
                    val pcm = generateDoubleToneStereoPcm(sampleRate)
                    val byteLen = pcm.size * 2
                    val minBuf = AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_STEREO,
                        AudioFormat.ENCODING_PCM_16BIT
                    ).coerceAtLeast(4_096)

                    track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .build()
                        )
                        .setBufferSizeInBytes(maxOf(minBuf * 2, byteLen.coerceAtMost(minBuf * 4)))
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()

                    track.setVolume(1.0f)
                    track.play()
                    var offset = 0
                    val chunk = 4_096
                    while (offset < pcm.size) {
                        val count = minOf(chunk, pcm.size - offset)
                        track.write(pcm, offset, count)
                        offset += count
                    }
                    Thread.sleep(250L)
                    true
                } catch (_: Throwable) {
                    false
                } finally {
                    try {
                        track?.stop()
                        track?.release()
                    } catch (_: Throwable) {
                        // Safe release
                    }
                }
            }
            onDone()
            Toast.makeText(
                context,
                if (ok) R.string.audio_diag_beep_sent else R.string.audio_diag_beep_failed,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun playMediaPlayerWavBeep(
        context: Context,
        scope: CoroutineScope,
        controller: TvAudioFocusController,
        onDone: () -> Unit
    ) {
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                var mp: AndroidMediaPlayer? = null
                try {
                    controller.forceUnmuteAndEnsureVolume(80)
                    val wavFile = ensureDoubleToneWav(context.applicationContext)
                    mp = AndroidMediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        setDataSource(wavFile.absolutePath)
                        setVolume(1.0f, 1.0f)
                        prepare()
                        start()
                    }
                    Thread.sleep(900L)
                    true
                } catch (_: Throwable) {
                    false
                } finally {
                    try {
                        mp?.stop()
                        mp?.release()
                    } catch (_: Throwable) {
                        // Safe release
                    }
                }
            }
            onDone()
            Toast.makeText(
                context,
                if (ok) R.string.audio_diag_beep_sent else R.string.audio_diag_beep_failed,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun playMultiStreamResetBeep(
        context: Context,
        scope: CoroutineScope,
        controller: TvAudioFocusController,
        onDone: () -> Unit
    ) {
        scope.launch {
            val focusRes = withContext(Dispatchers.IO) {
                val res = controller.forceUnmuteAndEnsureVolume(80)
                val streams = intArrayOf(AudioManager.STREAM_MUSIC, AudioManager.STREAM_ALARM)
                streams.forEach { stream ->
                    var tg: ToneGenerator? = null
                    try {
                        tg = ToneGenerator(stream, 100)
                        tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 350)
                        Thread.sleep(450L)
                    } catch (_: Throwable) {
                        // Continue to next stream
                    } finally {
                        try {
                            tg?.release()
                        } catch (_: Throwable) {
                            // Safe release
                        }
                    }
                }
                res
            }
            onDone()
            val msg = if (focusRes == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                context.getString(R.string.audio_diag_reset_done)
            } else {
                context.getString(R.string.audio_diag_focus_failed)
            }
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    private fun generateDoubleToneStereoPcm(sampleRate: Int = 48_000): ShortArray {
        val totalSamples = (sampleRate * 0.7).toInt()
        val half = totalSamples / 2
        val pcm = ShortArray(totalSamples * 2)
        for (i in 0 until totalSamples) {
            val freq = if (i < half) 440.0 else 880.0
            val sample = (sin(2.0 * PI * freq * i / sampleRate) * 24_000).toInt().toShort()
            pcm[i * 2] = sample
            pcm[i * 2 + 1] = sample
        }
        return pcm
    }

    private fun ensureDoubleToneWav(context: Context): File {
        val file = File(context.cacheDir, "diag_beep.wav")
        val sampleRate = 48_000
        val channels = 2
        val bitsPerSample = 16
        val pcm = generateDoubleToneStereoPcm(sampleRate)
        val dataSize = pcm.size * 2
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = channels * bitsPerSample / 8

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1) // PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }
        val pcmBytes = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        pcm.forEach { pcmBytes.putShort(it) }

        FileOutputStream(file).use { out ->
            out.write(header.array())
            out.write(pcmBytes.array())
        }
        return file
    }
}
