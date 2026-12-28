package com.tveasy.app.util

import android.content.Context
import android.content.res.Configuration
import com.tveasy.app.data.PrefsManager
import java.util.Locale

object LocaleHelper {

    fun wrap(context: Context): Context {
        val prefs = try { PrefsManager(context) } catch (_: Exception) { null }
        val lang = prefs?.language ?: "fa"
        val fontScale = prefs?.fontScale ?: 1.0f
        val locale = if (lang == "en") Locale("en") else Locale("fa")
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        config.fontScale = fontScale
        return context.createConfigurationContext(config)
    }
}
