package com.tveasy.app.util

import android.content.Context
import android.content.res.Configuration
import com.tveasy.app.data.PrefsManager
import java.util.Locale

object LocaleHelper {

    fun wrap(context: Context): Context {
        val lang = try {
            PrefsManager(context).language
        } catch (_: Exception) {
            "fa"
        }
        val locale = if (lang == "en") Locale("en") else Locale("fa")
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}
