package com.tveasy.app.model

data class ServerStream(
    val url: String,
    val label: String = "",
    val qualityHint: String = "",
    val sourceName: String = "",
    val userAgent: String? = null,
    val referer: String? = null,
    val geoBlockedHint: Boolean = false
)
