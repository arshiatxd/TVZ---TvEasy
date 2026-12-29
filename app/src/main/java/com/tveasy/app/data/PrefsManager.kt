package com.tveasy.app.data

import android.content.Context
import android.content.SharedPreferences
import com.tveasy.app.BuildConfig

class PrefsManager(context: Context) {

    enum class LowRamMode(val value: String) {
        AUTO("AUTO"),
        FORCE_ON("ON"),
        OFF("OFF");

        companion object {
            fun from(raw: String?): LowRamMode = entries.firstOrNull { it.value == raw } ?: AUTO
        }
    }

    enum class ProxyType(val value: String) {
        NONE("NONE"),
        HTTP("HTTP"),
        SOCKS("SOCKS");

        companion object {
            fun from(raw: String?): ProxyType = entries.firstOrNull { it.value == raw } ?: NONE
        }
    }

    enum class PlayerEngine(val value: String) {
        LIBVLC_OPENSL("LIBVLC_OPENSL"),
        LIBVLC_AUDIOTRACK("LIBVLC_AUDIOTRACK"),
        EXO_TV_SAFE("EXO_TV_SAFE"),
        EXO_DEFAULT("EXO_DEFAULT"),
        SYSTEM_MEDIA_PLAYER("SYSTEM_MEDIA_PLAYER");

        companion object {
            fun from(raw: String?, defaultEngine: PlayerEngine): PlayerEngine =
                entries.firstOrNull { it.value == raw } ?: defaultEngine
        }
    }

    enum class AppThemeMode(val value: String) {
        DARK("DARK"),
        LIGHT("LIGHT"),
        SYSTEM("SYSTEM");

        companion object {
            fun from(raw: String?): AppThemeMode = entries.firstOrNull { it.value == raw } ?: DARK
        }
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var language: String
        get() = prefs.getString(KEY_LANGUAGE, "fa") ?: "fa"
        set(value) = prefs.edit().putString(KEY_LANGUAGE, value).apply()

    var themeMode: AppThemeMode
        get() = AppThemeMode.from(prefs.getString(KEY_THEME_MODE, AppThemeMode.DARK.value))
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value.value).apply()

    var dohEnabled: Boolean
        get() = prefs.getBoolean(KEY_DOH_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_DOH_ENABLED, value).apply()

    var webDohProxyEnabled: Boolean
        get() = prefs.getBoolean(KEY_WEB_DOH_PROXY, true)
        set(value) = prefs.edit().putBoolean(KEY_WEB_DOH_PROXY, value).apply()

    var playerEngine: PlayerEngine
        get() {
            val defaultEngine = if (BuildConfig.IS_TV_FLAVOR) {
                PlayerEngine.LIBVLC_OPENSL
            } else {
                PlayerEngine.EXO_DEFAULT
            }
            return PlayerEngine.from(prefs.getString(KEY_PLAYER_ENGINE, null), defaultEngine)
        }
        set(value) = prefs.edit().putString(KEY_PLAYER_ENGINE, value.value).apply()

    var tvAutoHandoffStream: Boolean
        get() = prefs.getBoolean(KEY_AUTO_HANDOFF_STREAM, BuildConfig.IS_TV_FLAVOR)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_HANDOFF_STREAM, value).apply()

    var proxyType: ProxyType
        get() = ProxyType.from(prefs.getString(KEY_PROXY_TYPE, ProxyType.NONE.value))
        set(value) = prefs.edit().putString(KEY_PROXY_TYPE, value.value).apply()

    var proxyHost: String
        get() = prefs.getString(KEY_PROXY_HOST, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PROXY_HOST, value.trim()).apply()

    var proxyPort: Int
        get() = prefs.getInt(KEY_PROXY_PORT, 0)
        set(value) = prefs.edit().putInt(KEY_PROXY_PORT, value).apply()

    var customUserAgent: String
        get() = prefs.getString(KEY_USER_AGENT, DEFAULT_USER_AGENT) ?: DEFAULT_USER_AGENT
        set(value) = prefs.edit().putString(KEY_USER_AGENT, value.trim().ifBlank { DEFAULT_USER_AGENT }).apply()

    var autoFailover: Boolean
        get() = prefs.getBoolean(KEY_AUTO_FAILOVER, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_FAILOVER, value).apply()

    var failoverTimeoutSeconds: Int
        get() = prefs.getInt(KEY_FAILOVER_TIMEOUT, 12).coerceIn(4, 30)
        set(value) = prefs.edit().putInt(KEY_FAILOVER_TIMEOUT, value.coerceIn(4, 30)).apply()

    var maxQuality: String
        get() = prefs.getString(KEY_MAX_QUALITY, "AUTO") ?: "AUTO"
        set(value) = prefs.edit().putString(KEY_MAX_QUALITY, value).apply()

    var lowRamMode: LowRamMode
        get() = LowRamMode.from(prefs.getString(KEY_LOW_RAM_MODE, LowRamMode.AUTO.value))
        set(value) = prefs.edit().putString(KEY_LOW_RAM_MODE, value.value).apply()

    var sweetfoxUrl: String
        get() = prefs.getString(KEY_SWEETFOX_URL, DEFAULT_SWEETFOX_URL) ?: DEFAULT_SWEETFOX_URL
        set(value) = prefs.edit().putString(KEY_SWEETFOX_URL, normalizePortalUrl(value, DEFAULT_SWEETFOX_URL)).apply()

    var ppvUrl: String
        get() = prefs.getString(KEY_PPV_URL, DEFAULT_PPV_URL) ?: DEFAULT_PPV_URL
        set(value) = prefs.edit().putString(KEY_PPV_URL, normalizePortalUrl(value, DEFAULT_PPV_URL)).apply()

    var starterSeededVersion: Int
        get() = prefs.getInt(KEY_STARTER_SEEDED, 0)
        set(value) = prefs.edit().putInt(KEY_STARTER_SEEDED, value).apply()

    var lastSelectedCountry: String
        get() = prefs.getString(KEY_LAST_COUNTRY, "IR_SAT") ?: "IR_SAT"
        set(value) = prefs.edit().putString(KEY_LAST_COUNTRY, value).apply()

    var lastUpdateCheckAt: Long
        get() = prefs.getLong(KEY_LAST_UPDATE_CHECK, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_UPDATE_CHECK, value).apply()

    var dismissedUpdateTag: String
        get() = prefs.getString(KEY_DISMISSED_UPDATE_TAG, "") ?: ""
        set(value) = prefs.edit().putString(KEY_DISMISSED_UPDATE_TAG, value).apply()

    var downloadedUpdateTag: String
        get() = prefs.getString(KEY_DOWNLOADED_UPDATE_TAG, "") ?: ""
        set(value) = prefs.edit().putString(KEY_DOWNLOADED_UPDATE_TAG, value).apply()

    var downloadedUpdateSize: Long
        get() = prefs.getLong(KEY_DOWNLOADED_UPDATE_SIZE, 0L)
        set(value) = prefs.edit().putLong(KEY_DOWNLOADED_UPDATE_SIZE, value).apply()

    var fontScale: Float
        get() = prefs.getFloat(KEY_FONT_SCALE, 1.0f).coerceIn(0.85f, 1.30f)
        set(value) = prefs.edit().putFloat(KEY_FONT_SCALE, value.coerceIn(0.85f, 1.30f)).apply()

    var customDownloadTreeUri: String
        get() = prefs.getString(KEY_CUSTOM_DOWNLOAD_TREE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CUSTOM_DOWNLOAD_TREE, value.trim()).apply()

    var preferIranHalfPrice: Boolean
        get() = prefs.getBoolean(KEY_PREFER_IRAN_HALF_PRICE, false)
        set(value) = prefs.edit().putBoolean(KEY_PREFER_IRAN_HALF_PRICE, value).apply()

    fun resetPortalUrls() {
        sweetfoxUrl = DEFAULT_SWEETFOX_URL
        ppvUrl = DEFAULT_PPV_URL
    }

    private fun normalizePortalUrl(raw: String, fallback: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return fallback
        return if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    companion object {
        private const val PREFS_NAME = "tveasy_prefs"
        const val DEFAULT_SWEETFOX_URL = "https://sweetfox.st/"
        const val DEFAULT_PPV_URL = "https://ppv.st/"
        const val DEFAULT_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        private const val KEY_LANGUAGE = "language"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_DOH_ENABLED = "doh_enabled"
        private const val KEY_WEB_DOH_PROXY = "web_doh_proxy_enabled"
        private const val KEY_PLAYER_ENGINE = "player_engine"
        private const val KEY_AUTO_HANDOFF_STREAM = "auto_handoff_stream"
        private const val KEY_PROXY_TYPE = "proxy_type"
        private const val KEY_PROXY_HOST = "proxy_host"
        private const val KEY_PROXY_PORT = "proxy_port"
        private const val KEY_USER_AGENT = "user_agent"
        private const val KEY_AUTO_FAILOVER = "auto_failover"
        private const val KEY_FAILOVER_TIMEOUT = "failover_timeout"
        private const val KEY_MAX_QUALITY = "max_quality"
        private const val KEY_LOW_RAM_MODE = "low_ram_mode"
        private const val KEY_SWEETFOX_URL = "sweetfox_url"
        private const val KEY_PPV_URL = "ppv_url"
        private const val KEY_STARTER_SEEDED = "starter_seeded_version"
        private const val KEY_LAST_COUNTRY = "last_country"
        private const val KEY_LAST_UPDATE_CHECK = "last_update_check_at"
        private const val KEY_DISMISSED_UPDATE_TAG = "dismissed_update_tag"
        private const val KEY_DOWNLOADED_UPDATE_TAG = "downloaded_update_tag"
        private const val KEY_DOWNLOADED_UPDATE_SIZE = "downloaded_update_size"
        private const val KEY_FONT_SCALE = "font_scale"
        private const val KEY_CUSTOM_DOWNLOAD_TREE = "custom_download_tree_uri"
        private const val KEY_PREFER_IRAN_HALF_PRICE = "prefer_iran_half_price"
    }
}
