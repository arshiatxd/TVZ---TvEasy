package com.tveasy.app.ui.player

import android.app.Activity
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import android.webkit.WebView
import com.tveasy.app.util.DeviceUtils
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin

object AudioRouteFixer {

    fun prepareTvAudio(activity: Activity): AudioFocusRequest? {
        activity.volumeControlStream = AudioManager.STREAM_MUSIC
        val am = activity.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return null

        try {
            if (am.mode != AudioManager.MODE_NORMAL) {
                am.mode = AudioManager.MODE_NORMAL
            }
        } catch (_: Exception) {
            // Some firmwares restrict setMode
        }

        if (DeviceUtils.isTv(activity)) {
            try {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
            } catch (_: Exception) {
                // Safe unmute attempt on TV
            }

            try {
                val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
                val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                if (current == 0 && max > 0) {
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, maxOf(1, max / 2), 0)
                }
            } catch (_: Exception) {
                // Safe volume check on TV
            }
        }

        return try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(true)
                .setOnAudioFocusChangeListener { /* Keep audio routing active on TV */ }
                .build()
            am.requestAudioFocus(req)
            req
        } catch (_: Exception) {
            null
        }
    }

    fun abandonFocus(context: Context, req: AudioFocusRequest?) {
        if (req == null) return
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            am.abandonAudioFocusRequest(req)
        } catch (_: Exception) {
            // Safe cleanup
        }
    }

    fun getWebViewVersionString(context: Context): String {
        return try {
            WebView.getCurrentWebViewPackage()?.versionName ?: "Unknown"
        } catch (_: Exception) {
            "Unknown"
        }
    }

    fun detectWebViewMajorVersion(context: Context): Int {
        val ver = getWebViewVersionString(context)
        return ver.substringBefore('.').toIntOrNull() ?: 0
    }

    fun getDiagnostics(context: Context): String {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val vol = am?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: -1
        val maxVol = am?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: -1
        val muted = try {
            am?.isStreamMute(AudioManager.STREAM_MUSIC) ?: false
        } catch (_: Exception) {
            false
        }
        val modeName = when (am?.mode) {
            AudioManager.MODE_NORMAL -> "NORMAL"
            AudioManager.MODE_RINGTONE -> "RINGTONE"
            AudioManager.MODE_IN_CALL -> "IN_CALL"
            AudioManager.MODE_IN_COMMUNICATION -> "IN_COMM"
            else -> am?.mode?.toString() ?: "?"
        }
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
        val ramMb = DeviceUtils.getTotalRamMb(context)
        val wvVer = getWebViewVersionString(context)

        return buildString {
            append("Model: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n')
            append("Android: ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n")
            append("RAM: ").append(ramMb).append(" MB • ABI: ").append(abi).append('\n')
            append("WebView: ").append(wvVer).append('\n')
            append("STREAM_MUSIC: ").append(vol).append('/').append(maxVol)
                .append(" • Muted: ").append(if (muted) "YES" else "NO").append('\n')
            append("Audio Mode: ").append(modeName)
        }
    }

    fun playTestToneAudioTrack(useLegacyStream: Boolean, sampleRate: Int = 48_000) {
        thread(isDaemon = true, name = "TvEasyAudioTest") {
            var track: AudioTrack? = null
            try {
                val durationSec = 1.0
                val freqHz = 440.0
                val numFrames = (sampleRate * durationSec).toInt()
                val samples = ShortArray(numFrames * 2) // Stereo 16-bit PCM
                for (i in 0 until numFrames) {
                    val env = when {
                        i < 1000 -> i / 1000.0
                        i > numFrames - 1000 -> (numFrames - i) / 1000.0
                        else -> 1.0
                    }
                    val v = (sin(2.0 * PI * freqHz * i / sampleRate) * 20_000.0 * env).toInt().toShort()
                    samples[i * 2] = v
                    samples[i * 2 + 1] = v
                }

                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)
                val bufBytes = maxOf(minBuf, samples.size * 2)

                track = if (useLegacyStream) {
                    @Suppress("DEPRECATION")
                    AudioTrack(
                        AudioManager.STREAM_MUSIC,
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_STEREO,
                        AudioFormat.ENCODING_PCM_16BIT,
                        bufBytes,
                        AudioTrack.MODE_STATIC
                    )
                } else {
                    val attrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                    val format = AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build()
                    AudioTrack.Builder()
                        .setAudioAttributes(attrs)
                        .setAudioFormat(format)
                        .setBufferSizeInBytes(bufBytes)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()
                }

                track.write(samples, 0, samples.size)
                track.setVolume(1.0f)
                track.play()
                Thread.sleep(1150L)
                track.stop()
            } catch (_: Exception) {
                // Ignore audio hardware error during diagnostic test
            } finally {
                try {
                    track?.release()
                } catch (_: Exception) {
                    // Safe release
                }
            }
        }
    }

    fun playTestToneGenerator() {
        thread(isDaemon = true, name = "TvEasyToneGen") {
            var gen: ToneGenerator? = null
            try {
                gen = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
                gen.startTone(ToneGenerator.TONE_PROP_BEEP2, 900)
                Thread.sleep(1050L)
            } catch (_: Exception) {
                // Ignore
            } finally {
                try {
                    gen?.release()
                } catch (_: Exception) {
                    // Safe release
                }
            }
        }
    }
}
