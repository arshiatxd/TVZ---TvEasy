package com.tveasy.app.util

import android.app.ActivityManager
import android.content.Context
import com.tveasy.app.BuildConfig
import com.tveasy.app.data.PrefsManager

object DeviceUtils {

    private const val LOW_RAM_THRESHOLD_BYTES = 1_600_000_000L

    fun isTv(context: Context): Boolean = BuildConfig.IS_TV_FLAVOR

    fun getTotalRamMb(context: Context): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return 0
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return (info.totalMem / (1024L * 1024L)).toInt()
    }

    fun isHardwareLowRam(context: Context): Boolean {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
        if (am.isLowRamDevice) return true
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return info.totalMem in 1L..LOW_RAM_THRESHOLD_BYTES
    }

    fun isLowRamModeActive(context: Context, prefs: PrefsManager): Boolean {
        return when (prefs.lowRamMode) {
            PrefsManager.LowRamMode.FORCE_ON -> true
            PrefsManager.LowRamMode.OFF -> false
            PrefsManager.LowRamMode.AUTO -> isHardwareLowRam(context)
        }
    }
}
