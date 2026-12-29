package com.tveasy.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.tveasy.app.model.Channel
import com.tveasy.app.model.ChannelCategory
import com.tveasy.app.model.CountryCatalog
import com.tveasy.app.model.CustomPlaylist
import com.tveasy.app.model.ServerStream
import com.tveasy.app.model.WebPortalBookmark

class TvEasyDatabase(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE channels (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                normalized_key TEXT NOT NULL,
                logo_url TEXT NOT NULL DEFAULT '',
                country_code TEXT NOT NULL,
                category TEXT NOT NULL,
                is_custom INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_channels_country_cat ON channels(country_code, category)")
        db.execSQL("CREATE INDEX idx_channels_name ON channels(name)")

        db.execSQL(
            """
            CREATE TABLE channel_servers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                channel_id TEXT NOT NULL,
                sort_order INTEGER NOT NULL,
                url TEXT NOT NULL,
                label TEXT NOT NULL DEFAULT '',
                quality_hint TEXT NOT NULL DEFAULT '',
                source_name TEXT NOT NULL DEFAULT '',
                user_agent TEXT,
                referer TEXT,
                geo_blocked INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_servers_channel ON channel_servers(channel_id, sort_order)")

        db.execSQL(
            """
            CREATE TABLE country_sync (
                country_code TEXT PRIMARY KEY,
                last_synced_at INTEGER NOT NULL,
                channel_count INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE favorites (
                channel_id TEXT PRIMARY KEY,
                added_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE watch_history (
                channel_id TEXT PRIMARY KEY,
                last_watched_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE server_memory (
                channel_id TEXT PRIMARY KEY,
                server_index INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE custom_playlists (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                url TEXT NOT NULL UNIQUE,
                country_code TEXT NOT NULL DEFAULT 'CUSTOM',
                last_synced_at INTEGER NOT NULL DEFAULT 0,
                channel_count INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE enabled_countries (
                country_code TEXT PRIMARY KEY,
                sort_order INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE web_bookmarks (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                url TEXT NOT NULL,
                section TEXT NOT NULL DEFAULT 'MOVIES'
            )
            """.trimIndent()
        )

        // Seed default pinned countries
        CountryCatalog.pinnedDefaults.forEachIndexed { index, country ->
            val cv = ContentValues().apply {
                put("country_code", country.code)
                put("sort_order", index)
            }
            db.insertWithOnConflict("enabled_countries", null, cv, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Fresh schema migration for future versions
        db.execSQL("DROP TABLE IF EXISTS channel_servers")
        db.execSQL("DROP TABLE IF EXISTS channels")
        db.execSQL("DROP TABLE IF EXISTS country_sync")
        db.execSQL("DROP TABLE IF EXISTS favorites")
        db.execSQL("DROP TABLE IF EXISTS watch_history")
        db.execSQL("DROP TABLE IF EXISTS server_memory")
        db.execSQL("DROP TABLE IF EXISTS custom_playlists")
        db.execSQL("DROP TABLE IF EXISTS enabled_countries")
        db.execSQL("DROP TABLE IF EXISTS web_bookmarks")
        onCreate(db)
    }

    fun replaceCountryChannels(countryCode: String, channels: List<Channel>, updateSyncTime: Boolean = true) {
        val code = countryCode.uppercase()
        val db = writableDatabase
        db.beginTransaction()
        try {
            // Preserve custom channels added manually
            db.execSQL(
                "DELETE FROM channel_servers WHERE channel_id IN (SELECT id FROM channels WHERE country_code = ? AND is_custom = 0)",
                arrayOf(code)
            )
            db.delete("channels", "country_code = ? AND is_custom = 0", arrayOf(code))

            val chStmt = db.compileStatement(
                "INSERT OR REPLACE INTO channels (id, name, normalized_key, logo_url, country_code, category, is_custom) VALUES (?, ?, ?, ?, ?, ?, 0)"
            )
            val srvStmt = db.compileStatement(
                "INSERT INTO channel_servers (channel_id, sort_order, url, label, quality_hint, source_name, user_agent, referer, geo_blocked) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)"
            )

            for (ch in channels) {
                chStmt.clearBindings()
                chStmt.bindString(1, ch.id)
                chStmt.bindString(2, ch.name)
                chStmt.bindString(3, ch.normalizedKey)
                chStmt.bindString(4, ch.logoUrl)
                chStmt.bindString(5, code)
                chStmt.bindString(6, ch.category.key)
                chStmt.executeInsert()

                ch.servers.forEachIndexed { idx, srv ->
                    srvStmt.clearBindings()
                    srvStmt.bindString(1, ch.id)
                    srvStmt.bindLong(2, idx.toLong())
                    srvStmt.bindString(3, srv.url)
                    srvStmt.bindString(4, srv.label)
                    srvStmt.bindString(5, srv.qualityHint)
                    srvStmt.bindString(6, srv.sourceName)
                    if (srv.userAgent != null) srvStmt.bindString(7, srv.userAgent) else srvStmt.bindNull(7)
                    if (srv.referer != null) srvStmt.bindString(8, srv.referer) else srvStmt.bindNull(8)
                    srvStmt.bindLong(9, if (srv.geoBlockedHint) 1L else 0L)
                    srvStmt.executeInsert()
                }
            }

            if (updateSyncTime) {
                val cv = ContentValues().apply {
                    put("country_code", code)
                    put("last_synced_at", System.currentTimeMillis())
                    put("channel_count", channels.size)
                }
                db.insertWithOnConflict("country_sync", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun insertCustomChannel(channel: Channel) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val cv = ContentValues().apply {
                put("id", channel.id)
                put("name", channel.name)
                put("normalized_key", channel.normalizedKey)
                put("logo_url", channel.logoUrl)
                put("country_code", channel.countryCode.uppercase())
                put("category", channel.category.key)
                put("is_custom", 1)
            }
            db.insertWithOnConflict("channels", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            db.delete("channel_servers", "channel_id = ?", arrayOf(channel.id))
            channel.servers.forEachIndexed { idx, srv ->
                val scv = ContentValues().apply {
                    put("channel_id", channel.id)
                    put("sort_order", idx)
                    put("url", srv.url)
                    put("label", srv.label)
                    put("quality_hint", srv.qualityHint)
                    put("source_name", srv.sourceName)
                    put("user_agent", srv.userAgent)
                    put("referer", srv.referer)
                    put("geo_blocked", if (srv.geoBlockedHint) 1 else 0)
                }
                db.insert("channel_servers", null, scv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getLastSyncedAt(countryCode: String): Long {
        readableDatabase.rawQuery(
            "SELECT last_synced_at FROM country_sync WHERE country_code = ?",
            arrayOf(countryCode.uppercase())
        ).use { c ->
            return if (c.moveToFirst()) c.getLong(0) else 0L
        }
    }

    fun getChannels(
        countryCode: String,
        category: ChannelCategory = ChannelCategory.ALL,
        query: String = ""
    ): List<Channel> {
        val upper = countryCode.uppercase()
        val favs = getFavoriteIds()
        val mem = getServerMemoryMap()
        val hist = getWatchHistoryMap()

        val sql = StringBuilder(
            "SELECT id, name, normalized_key, logo_url, country_code, category, is_custom FROM channels WHERE country_code = ?"
        )
        val args = mutableListOf(upper)
        if (category != ChannelCategory.ALL) {
            sql.append(" AND category = ?")
            args.add(category.key)
        }
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotBlank()) {
            sql.append(" AND name LIKE ?")
            args.add("%$trimmedQuery%")
        }
        return readChannelsWithServers(sql.toString(), args.toTypedArray(), favs, mem, hist)
            .sortedWith(
                compareByDescending<Channel> { it.isFavorite }
                    .thenBy { ChannelPriorityRanker.rank(it.countryCode, it.normalizedKey, it.name) }
                    .thenByDescending { it.isCustom }
                    .thenBy { it.name.lowercase() }
            )
    }

    fun getSportsChannels(query: String = ""): List<Channel> {
        val favs = getFavoriteIds()
        val mem = getServerMemoryMap()
        val hist = getWatchHistoryMap()

        val sql = StringBuilder(
            "SELECT id, name, normalized_key, logo_url, country_code, category, is_custom FROM channels WHERE (category = ? OR country_code = ?)"
        )
        val args = mutableListOf(ChannelCategory.SPORTS.key, CountryCatalog.CODE_SPORTS)
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotBlank()) {
            sql.append(" AND name LIKE ?")
            args.add("%$trimmedQuery%")
        }
        return readChannelsWithServers(sql.toString(), args.toTypedArray(), favs, mem, hist)
            .sortedWith(
                compareByDescending<Channel> { it.isFavorite }
                    .thenBy { countrySportsRank(it.countryCode) }
                    .thenBy { ChannelPriorityRanker.rank(it.countryCode, it.normalizedKey, it.name) }
                    .thenBy { it.name.lowercase() }
            )
    }

    fun getKidsChannels(query: String = ""): List<Channel> {
        val favs = getFavoriteIds()
        val mem = getServerMemoryMap()
        val hist = getWatchHistoryMap()

        val sql = StringBuilder(
            "SELECT id, name, normalized_key, logo_url, country_code, category, is_custom FROM channels WHERE (category = ? OR country_code = ?)"
        )
        val args = mutableListOf(ChannelCategory.KIDS.key, "KIDS")
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotBlank()) {
            sql.append(" AND name LIKE ?")
            args.add("%$trimmedQuery%")
        }
        return readChannelsWithServers(sql.toString(), args.toTypedArray(), favs, mem, hist)
            .sortedWith(
                compareByDescending<Channel> { it.isFavorite }
                    .thenBy { countryKidsRank(it.countryCode) }
                    .thenBy { ChannelPriorityRanker.rank(it.countryCode, it.normalizedKey, it.name) }
                    .thenBy { it.name.lowercase() }
            )
    }

    private fun countryKidsRank(code: String): Int {
        return when (code.uppercase()) {
            "IR" -> 0
            "IR_SAT" -> 1
            "TR" -> 2
            "KIDS" -> 3
            else -> 4
        }
    }

    fun deleteCustomChannel(channelId: String): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        return try {
            db.delete("channel_servers", "channel_id = ?", arrayOf(channelId))
            val deleted = db.delete("channels", "id = ? AND is_custom = 1", arrayOf(channelId))
            if (deleted > 0) {
                db.delete("favorites", "channel_id = ?", arrayOf(channelId))
                db.delete("watch_history", "channel_id = ?", arrayOf(channelId))
                db.delete("server_memory", "channel_id = ?", arrayOf(channelId))
            }
            db.setTransactionSuccessful()
            deleted > 0
        } finally {
            db.endTransaction()
        }
    }

    private fun countrySportsRank(code: String): Int {
        return when (code.uppercase()) {
            "IR_SAT" -> 0
            "IR" -> 1
            "TR" -> 2
            "SPORTS" -> 3
            else -> 4
        }
    }

    fun getFavoriteChannels(query: String = ""): List<Channel> {
        val favs = getFavoriteIds()
        if (favs.isEmpty()) return emptyList()
        val mem = getServerMemoryMap()
        val hist = getWatchHistoryMap()
        val sql = StringBuilder(
            "SELECT c.id, c.name, c.normalized_key, c.logo_url, c.country_code, c.category, c.is_custom " +
                "FROM channels c INNER JOIN favorites f ON c.id = f.channel_id"
        )
        val args = mutableListOf<String>()
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotBlank()) {
            sql.append(" WHERE c.name LIKE ?")
            args.add("%$trimmedQuery%")
        }
        sql.append(" ORDER BY f.added_at DESC")
        return readChannelsWithServers(sql.toString(), args.toTypedArray(), favs, mem, hist)
    }

    fun getRecentChannels(query: String = "", limit: Int = 60): List<Channel> {
        val favs = getFavoriteIds()
        val mem = getServerMemoryMap()
        val hist = getWatchHistoryMap()
        val sql = StringBuilder(
            "SELECT c.id, c.name, c.normalized_key, c.logo_url, c.country_code, c.category, c.is_custom " +
                "FROM channels c INNER JOIN watch_history h ON c.id = h.channel_id"
        )
        val args = mutableListOf<String>()
        val trimmedQuery = query.trim()
        if (trimmedQuery.isNotBlank()) {
            sql.append(" WHERE c.name LIKE ?")
            args.add("%$trimmedQuery%")
        }
        sql.append(" ORDER BY h.last_watched_at DESC LIMIT $limit")
        return readChannelsWithServers(sql.toString(), args.toTypedArray(), favs, mem, hist)
    }

    fun getChannelById(channelId: String): Channel? {
        val favs = getFavoriteIds()
        val mem = getServerMemoryMap()
        val hist = getWatchHistoryMap()
        return readChannelsWithServers(
            "SELECT id, name, normalized_key, logo_url, country_code, category, is_custom FROM channels WHERE id = ? LIMIT 1",
            arrayOf(channelId),
            favs,
            mem,
            hist
        ).firstOrNull()
    }

    private fun readChannelsWithServers(
        sql: String,
        args: Array<String>,
        favs: Set<String>,
        mem: Map<String, Int>,
        hist: Map<String, Long>
    ): List<Channel> {
        val db = readableDatabase
        data class BaseRow(
            val id: String,
            val name: String,
            val key: String,
            val logo: String,
            val country: String,
            val category: ChannelCategory,
            val isCustom: Boolean
        )

        val rows = mutableListOf<BaseRow>()
        db.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                rows.add(
                    BaseRow(
                        id = c.getString(0),
                        name = c.getString(1),
                        key = c.getString(2),
                        logo = c.getString(3),
                        country = c.getString(4),
                        category = ChannelCategory.fromKey(c.getString(5)),
                        isCustom = c.getInt(6) == 1
                    )
                )
            }
        }
        if (rows.isEmpty()) return emptyList()

        // Batch-load servers in chunks of 400 to respect SQLite bind limits and low-RAM
        val serversByChannel = HashMap<String, MutableList<ServerStream>>(rows.size)
        rows.chunked(400).forEach { chunk ->
            val placeholders = chunk.joinToString(",") { "?" }
            val ids = chunk.map { it.id }.toTypedArray()
            db.rawQuery(
                "SELECT channel_id, url, label, quality_hint, source_name, user_agent, referer, geo_blocked " +
                    "FROM channel_servers WHERE channel_id IN ($placeholders) ORDER BY channel_id, sort_order ASC",
                ids
            ).use { sc ->
                while (sc.moveToNext()) {
                    val cid = sc.getString(0)
                    val stream = ServerStream(
                        url = sc.getString(1),
                        label = sc.getString(2),
                        qualityHint = sc.getString(3),
                        sourceName = sc.getString(4),
                        userAgent = if (sc.isNull(5)) null else sc.getString(5),
                        referer = if (sc.isNull(6)) null else sc.getString(6),
                        geoBlockedHint = sc.getInt(7) == 1
                    )
                    serversByChannel.getOrPut(cid) { mutableListOf() }.add(stream)
                }
            }
        }

        return rows.mapNotNull { row ->
            val list = serversByChannel[row.id] ?: return@mapNotNull null
            if (list.isEmpty()) return@mapNotNull null
            val savedIdx = (mem[row.id] ?: 0).coerceIn(0, list.lastIndex)
            Channel(
                id = row.id,
                name = row.name,
                normalizedKey = row.key,
                logoUrl = row.logo,
                countryCode = row.country,
                category = row.category,
                servers = list,
                isFavorite = favs.contains(row.id),
                lastWorkingServerIndex = savedIdx,
                lastWatchedAt = hist[row.id] ?: 0L,
                isCustom = row.isCustom
            )
        }
    }

    fun toggleFavorite(channelId: String): Boolean {
        val db = writableDatabase
        val exists = db.rawQuery("SELECT 1 FROM favorites WHERE channel_id = ?", arrayOf(channelId)).use {
            it.moveToFirst()
        }
        return if (exists) {
            db.delete("favorites", "channel_id = ?", arrayOf(channelId))
            false
        } else {
            val cv = ContentValues().apply {
                put("channel_id", channelId)
                put("added_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("favorites", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            true
        }
    }

    fun getFavoriteIds(): Set<String> {
        val set = hashSetOf<String>()
        readableDatabase.rawQuery("SELECT channel_id FROM favorites", null).use { c ->
            while (c.moveToNext()) set.add(c.getString(0))
        }
        return set
    }

    fun recordWatch(channelId: String) {
        val cv = ContentValues().apply {
            put("channel_id", channelId)
            put("last_watched_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("watch_history", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getWatchHistoryMap(): Map<String, Long> {
        val map = hashMapOf<String, Long>()
        readableDatabase.rawQuery("SELECT channel_id, last_watched_at FROM watch_history", null).use { c ->
            while (c.moveToNext()) map[c.getString(0)] = c.getLong(1)
        }
        return map
    }

    fun saveWorkingServerIndex(channelId: String, serverIndex: Int) {
        val cv = ContentValues().apply {
            put("channel_id", channelId)
            put("server_index", serverIndex)
        }
        writableDatabase.insertWithOnConflict("server_memory", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getServerMemoryMap(): Map<String, Int> {
        val map = hashMapOf<String, Int>()
        readableDatabase.rawQuery("SELECT channel_id, server_index FROM server_memory", null).use { c ->
            while (c.moveToNext()) map[c.getString(0)] = c.getInt(1)
        }
        return map
    }

    fun getEnabledCountryCodes(): List<String> {
        val list = mutableListOf<String>()
        readableDatabase.rawQuery("SELECT country_code FROM enabled_countries ORDER BY sort_order ASC", null).use { c ->
            while (c.moveToNext()) list.add(c.getString(0))
        }
        return list
    }

    fun setCountryEnabled(code: String, enabled: Boolean) {
        val upper = code.uppercase()
        val db = writableDatabase
        if (enabled) {
            val maxOrder = db.rawQuery("SELECT COALESCE(MAX(sort_order), 0) FROM enabled_countries", null).use {
                if (it.moveToFirst()) it.getInt(0) else 0
            }
            val cv = ContentValues().apply {
                put("country_code", upper)
                put("sort_order", maxOrder + 1)
            }
            db.insertWithOnConflict("enabled_countries", null, cv, SQLiteDatabase.CONFLICT_IGNORE)
        } else {
            db.delete("enabled_countries", "country_code = ?", arrayOf(upper))
        }
    }

    fun getCustomPlaylists(): List<CustomPlaylist> {
        val list = mutableListOf<CustomPlaylist>()
        readableDatabase.rawQuery(
            "SELECT id, name, url, country_code, last_synced_at, channel_count FROM custom_playlists ORDER BY id DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    CustomPlaylist(
                        id = c.getLong(0),
                        name = c.getString(1),
                        url = c.getString(2),
                        countryCode = c.getString(3),
                        lastSyncedAt = c.getLong(4),
                        channelCount = c.getInt(5)
                    )
                )
            }
        }
        return list
    }

    fun upsertCustomPlaylist(name: String, url: String, countryCode: String = "CUSTOM"): Long {
        val cv = ContentValues().apply {
            put("name", name.trim())
            put("url", url.trim())
            put("country_code", countryCode.uppercase())
        }
        return writableDatabase.insertWithOnConflict("custom_playlists", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun updateCustomPlaylistStats(id: Long, count: Int) {
        val cv = ContentValues().apply {
            put("last_synced_at", System.currentTimeMillis())
            put("channel_count", count)
        }
        writableDatabase.update("custom_playlists", cv, "id = ?", arrayOf(id.toString()))
    }

    fun deleteCustomPlaylist(id: Long) {
        val db = writableDatabase
        db.delete("custom_playlists", "id = ?", arrayOf(id.toString()))
        val code = "PL_$id"
        db.execSQL("DELETE FROM channel_servers WHERE channel_id IN (SELECT id FROM channels WHERE country_code = ?)", arrayOf(code))
        db.delete("channels", "country_code = ?", arrayOf(code))
    }

    fun getWebBookmarks(section: String): List<WebPortalBookmark> {
        val list = mutableListOf<WebPortalBookmark>()
        readableDatabase.rawQuery(
            "SELECT id, name, url, section FROM web_bookmarks WHERE section = ? ORDER BY id ASC",
            arrayOf(section)
        ).use { c ->
            while (c.moveToNext()) {
                list.add(WebPortalBookmark(c.getLong(0), c.getString(1), c.getString(2), c.getString(3)))
            }
        }
        return list
    }

    fun addWebBookmark(name: String, url: String, section: String): Long {
        val cv = ContentValues().apply {
            put("name", name.trim())
            put("url", url.trim())
            put("section", section)
        }
        return writableDatabase.insert("web_bookmarks", null, cv)
    }

    fun deleteWebBookmark(id: Long) {
        writableDatabase.delete("web_bookmarks", "id = ?", arrayOf(id.toString()))
    }

    fun clearPlaylistCache() {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL("DELETE FROM channel_servers WHERE channel_id IN (SELECT id FROM channels WHERE is_custom = 0)")
            db.delete("channels", "is_custom = 0", null)
            db.delete("country_sync", null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun hasChannelsForCountry(countryCode: String): Boolean {
        readableDatabase.rawQuery(
            "SELECT 1 FROM channels WHERE country_code = ? LIMIT 1",
            arrayOf(countryCode.uppercase())
        ).use { return it.moveToFirst() }
    }

    companion object {
        private const val DB_NAME = "tveasy.db"
        private const val DB_VERSION = 3
    }
}
