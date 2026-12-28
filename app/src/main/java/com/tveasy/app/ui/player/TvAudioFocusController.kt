package com.tveasy.app.ui.player

import android.app.Activity
import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager

class TvAudioFocusController(context: Context) {

    private val audioManager =
        context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    @Volatile
    var lastFocusResult: Int = -999
        private set

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        lastFocusResult = change
    }

    @Suppress("DEPRECATION")
    fun acquire(activity: Activity? = null): Int {
        activity?.volumeControlStream = AudioManager.STREAM_MUSIC
        val result = try {
            audioManager.requestAudioFocus(
                focusListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            )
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
        } catch (_: Exception) {
            // Safe unmute attempt on restricted TV HALs
        }
        return result
    }

    fun forceUnmuteAndEnsureVolume(minPercent: Int = 40): Int {
        val result = acquire(null)
        try {
            audioManager.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_UNMUTE,
                0
            )
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (max > 0 && current <= 0) {
                val target = ((max * minPercent) / 100).coerceIn(1, max)
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            }
        } catch (_: Exception) {
            // Ignore volume restriction
        }
        return result
    }

    @Suppress("DEPRECATION")
    fun release() {
        try {
            audioManager.abandonAudioFocus(focusListener)
        } catch (_: Exception) {
            // Safe release
        }
    }

    fun getDiagnostics(context: Context): String {
        val am = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val muted = try {
            am.isStreamMute(AudioManager.STREAM_MUSIC)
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
            appendLine("STREAM_MUSIC: $cur / $max (muted=$muted)")
            appendLine("Audio Mode: $mode | Focus: $focusLabel")
            append("Output Devices: $devices")
        }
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
