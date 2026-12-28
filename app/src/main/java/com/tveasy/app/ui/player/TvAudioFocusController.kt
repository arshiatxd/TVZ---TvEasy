package com.tveasy.app.ui.player

import android.app.Activity
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.AudioTrack
import com.tveasy.app.util.DeviceUtils

class TvAudioFocusController(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager =
        appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    @Volatile
    var lastFocusResult: Int = -999
        private set

    private var focusRequest: AudioFocusRequest? = null

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        lastFocusResult = change
    }

    fun acquire(activity: Activity? = null): Int {
        activity?.volumeControlStream = AudioManager.STREAM_MUSIC
        try {
            if (audioManager.mode != AudioManager.MODE_NORMAL) {
                audioManager.mode = AudioManager.MODE_NORMAL
            }
        } catch (_: Exception) {
            // Restricted TV HAL may reject setMode
        }

        val result = try {
            val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                        .build()
                )
                .setAcceptsDelayedFocusGain(true)
                .setWillPauseWhenDucked(false)
                .setOnAudioFocusChangeListener(focusListener)
                .build()
                .also { focusRequest = it }
            audioManager.requestAudioFocus(req)
        } catch (_: Exception) {
            AudioManager.AUDIOFOCUS_REQUEST_FAILED
        }
        lastFocusResult = result

        try {
            if (audioManager.isStreamMute(AudioManager.STREAM_MUSIC)) {
                audioManager.adjustStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.ADJUST_UNMUTE,
                    0
                )
            }
            if (DeviceUtils.isTv(appContext)) {
                val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                if (max > 0 && cur <= 0) {
                    val target = ((max * 75) / 100).coerceIn(1, max)
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                }
            }
        } catch (_: Exception) {
            // Safe unmute attempt on restricted TV HALs
        }
        return result
    }

    fun forceUnmuteAndEnsureVolume(minPercent: Int = 80): Int {
        try {
            audioManager.mode = AudioManager.MODE_NORMAL
        } catch (_: Exception) {
            // Ignore mode restriction
        }
        val result = acquire(null)
        try {
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_UNMUTE,
                0
            )
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val target = ((max * minPercent) / 100).coerceIn(1, max.coerceAtLeast(1))
            if (max > 0 && current < target) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            }
        } catch (_: Exception) {
            // Ignore volume restriction
        }
        return result
    }

    fun release() {
        try {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } catch (_: Exception) {
            // Safe release
        }
    }

    fun getDiagnostics(context: Context): String {
        val am = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val musicLine = streamLine(am, AudioManager.STREAM_MUSIC, "STREAM_MUSIC")
        val alarmLine = streamLine(am, AudioManager.STREAM_ALARM, "STREAM_ALARM")
        val systemLine = streamLine(am, AudioManager.STREAM_SYSTEM, "STREAM_SYSTEM")
        val nativeRate = try {
            AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC)
        } catch (_: Exception) {
            -1
        }
        val musicActive = try {
            am.isMusicActive
        } catch (_: Exception) {
            false
        }
        val mode = when (am.mode) {
            AudioManager.MODE_NORMAL -> "NORMAL"
            AudioManager.MODE_RINGTONE -> "RINGTONE"
            AudioManager.MODE_IN_CALL -> "IN_CALL"
            AudioManager.MODE_IN_COMMUNICATION -> "IN_COMM"
            else -> "MODE_${am.mode}"
        }
        val devices = try {
            am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
                .map { deviceTypeLabel(it.type) }
                .distinct()
                .joinToString(", ")
                .ifBlank { "none" }
        } catch (_: Exception) {
            "unknown"
        }
        val focusLabel = when (lastFocusResult) {
            AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> "GRANTED"
            AudioManager.AUDIOFOCUS_REQUEST_FAILED -> "FAILED"
            AudioManager.AUDIOFOCUS_LOSS -> "LOSS"
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> "LOSS_TRANSIENT"
            -999 -> "NOT_REQUESTED"
            else -> lastFocusResult.toString()
        }
        return buildString {
            appendLine(musicLine)
            appendLine(alarmLine)
            appendLine(systemLine)
            appendLine("NativeSampleRate: ${nativeRate}Hz | isMusicActive: $musicActive")
            appendLine("Audio Mode: $mode | Focus: $focusLabel")
            append("Output Devices: $devices")
        }
    }

    private fun streamLine(am: AudioManager, stream: Int, label: String): String {
        val cur = am.getStreamVolume(stream)
        val max = am.getStreamMaxVolume(stream)
        val muted = try {
            am.isStreamMute(stream)
        } catch (_: Exception) {
            false
        }
        return "$label: $cur / $max (muted=$muted)"
    }

    private fun deviceTypeLabel(type: Int): String = when (type) {
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "SPEAKER"
        AudioDeviceInfo.TYPE_HDMI -> "HDMI"
        AudioDeviceInfo.TYPE_HDMI_ARC -> "HDMI_ARC"
        AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "HEADPHONES"
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "BLUETOOTH"
        AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_HEADSET -> "USB"
        AudioDeviceInfo.TYPE_LINE_DIGITAL -> "SPDIF"
        AudioDeviceInfo.TYPE_LINE_ANALOG -> "LINE_OUT"
        else -> "TYPE_$type"
    }
}
