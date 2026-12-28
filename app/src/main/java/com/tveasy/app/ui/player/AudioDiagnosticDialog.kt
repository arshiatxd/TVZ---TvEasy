package com.tveasy.app.ui.player

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.tveasy.app.R
import com.tveasy.app.data.PrefsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
        val diag = buildString {
            appendLine("Engine: ${activeEngine.value}")
            if (!currentAudioSummary.isNullOrBlank()) {
                appendLine("Stream Audio: $currentAudioSummary")
            }
            append(controller.getDiagnostics(context))
        }

        val options = arrayOf(
            context.getString(R.string.audio_diag_test_pcm),
            context.getString(R.string.audio_diag_test_tone),
            context.getString(R.string.audio_diag_reset_focus)
        )

        AlertDialog.Builder(context, R.style.ThemeOverlay_TvEasy_GlassDialog)
            .setTitle(context.getString(R.string.audio_diag_title) + "\n\n" + diag)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> playPcmTestBeep(context, scope, controller)
                    1 -> playToneGeneratorBeep(context, scope, controller)
                    2 -> {
                        val res = controller.forceUnmuteAndEnsureVolume(40)
                        val msg = if (res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                            context.getString(R.string.audio_diag_reset_done)
                        } else {
                            context.getString(R.string.audio_diag_focus_failed)
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton(R.string.done, null)
            .show()
    }

    @Suppress("DEPRECATION")
    private fun playPcmTestBeep(
        context: Context,
        scope: CoroutineScope,
        controller: TvAudioFocusController
    ) {
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                var track: AudioTrack? = null
                try {
                    controller.forceUnmuteAndEnsureVolume(40)
                    val sampleRate = 48_000
                    val durationSec = 0.6
                    val numSamples = (sampleRate * durationSec).toInt()
                    val pcm = ShortArray(numSamples * 2) // stereo 16-bit
                    val freq = 440.0
                    for (i in 0 until numSamples) {
                        val sample = (sin(2.0 * PI * freq * i / sampleRate) * 20_000).toInt().toShort()
                        pcm[i * 2] = sample
                        pcm[i * 2 + 1] = sample
                    }
                    val bufferBytes = pcm.size * 2
                    track = AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_STEREO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufferBytes,
                        AudioTrack.MODE_STATIC
                    )
                    track.write(pcm, 0, pcm.size)
                    track.play()
                    Thread.sleep(700L)
                    true
                } catch (_: Exception) {
                    false
                } finally {
                    try {
                        track?.stop()
                        track?.release()
                    } catch (_: Exception) {
                        // Safe release
                    }
                }
            }
            Toast.makeText(
                context,
                if (ok) R.string.audio_diag_beep_sent else R.string.audio_diag_beep_failed,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun playToneGeneratorBeep(
        context: Context,
        scope: CoroutineScope,
        controller: TvAudioFocusController
    ) {
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                var tg: ToneGenerator? = null
                try {
                    controller.forceUnmuteAndEnsureVolume(40)
                    tg = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                    tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 500)
                    Thread.sleep(600L)
                    true
                } catch (_: Exception) {
                    false
                } finally {
                    try {
                        tg?.release()
                    } catch (_: Exception) {
                        // Safe release
                    }
                }
            }
            Toast.makeText(
                context,
                if (ok) R.string.audio_diag_beep_sent else R.string.audio_diag_beep_failed,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
