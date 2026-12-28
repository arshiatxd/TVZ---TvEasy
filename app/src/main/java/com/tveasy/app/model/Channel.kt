package com.tveasy.app.model

data class Channel(
    val id: String,
    val name: String,
    val normalizedKey: String,
    val logoUrl: String = "",
    val countryCode: String,
    val category: ChannelCategory = ChannelCategory.GENERAL,
    val servers: List<ServerStream>,
    val isFavorite: Boolean = false,
    val lastWorkingServerIndex: Int = 0,
    val lastWatchedAt: Long = 0L,
    val isCustom: Boolean = false
)
