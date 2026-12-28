package com.tveasy.app.model

data class CustomPlaylist(
    val id: Long,
    val name: String,
    val url: String,
    val countryCode: String = "CUSTOM",
    val lastSyncedAt: Long = 0L,
    val channelCount: Int = 0
)

data class WebPortalBookmark(
    val id: Long,
    val name: String,
    val url: String,
    val section: String = "MOVIES" // "MOVIES" or "SPORTS"
)

data class RawM3uEntry(
    val tvgId: String = "",
    val name: String,
    val logoUrl: String = "",
    val groupTitle: String = "",
    val url: String,
    val userAgent: String? = null,
    val referer: String? = null,
    val qualityHint: String = "",
    val geoBlockedHint: Boolean = false,
    val sourceName: String = ""
)
