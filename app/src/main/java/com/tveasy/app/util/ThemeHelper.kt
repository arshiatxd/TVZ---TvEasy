package com.tveasy.app.util

import androidx.appcompat.app.AppCompatDelegate
import com.tveasy.app.data.PrefsManager

object ThemeHelper {
    fun apply(mode: PrefsManager.AppThemeMode) {
        val nightMode = when (mode) {
            PrefsManager.AppThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
            PrefsManager.AppThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            PrefsManager.AppThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }
}
