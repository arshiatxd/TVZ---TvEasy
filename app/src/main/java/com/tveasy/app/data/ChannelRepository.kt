package com.tveasy.app.data

import android.content.Context
import com.tveasy.app.model.Channel
import com.tveasy.app.model.ChannelCategory
import com.tveasy.app.model.CountryCatalog
import com.tveasy.app.model.CustomPlaylist
import com.tveasy.app.model.RawM3uEntry
import com.tveasy.app.model.ServerStream
import com.tveasy.app.model.WebPortalBookmark
import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.URI

class ChannelRepository(
    private val context: Context,
    private val db: TvEasyDatabase,
    private val prefs: PrefsManager,
    private val network: NetworkModule
) {
    private val syncTtlMs = 12L * 60L * 60L * 1000L // 12 hours
    private val starterVersion = 13

    suspend fun ensureStarterSeeded() = withContext(Dispatchers.IO) {
        if (prefs.starterSeededVersion >= starterVersion && db.hasChannelsForCountry("IR_SAT")) {
            return@withContext
        }
        val byCountry = loadStarterEntriesByCountry()
        val favs = db.getFavoriteIds()
        val mem = db.getServerMemoryMap()
        val hist = db.getWatchHistoryMap()
        val preferIr = prefs.preferIranHalfPrice
        val refreshCountries = byCountry.keys

        byCountry.forEach { (country, entries) ->
            if (!db.hasChannelsForCountry(country) || country in refreshCountries) {
                val aggregated = ChannelAggregator.aggregate(entries, country, favs, mem, hist, preferIr)
                db.replaceCountryChannels(country, aggregated, updateSyncTime = false)
            }
        }
        prefs.starterSeededVersion = starterVersion
    }

    suspend fun resortCachedServersByTrafficPreference() = withContext(Dispatchers.IO) {
        val preferIr = prefs.preferIranHalfPrice
        val codes = (CountryCatalog.allCountries.map { it.code } +
            db.getCustomPlaylists().map { "PL_${it.id}" }).distinct()
        for (code in codes) {
            val existing = db.getChannels(code, ChannelCategory.ALL, "")
            if (existing.isEmpty()) continue
            val resorted = existing.map { ch ->
                val sorted = ChannelAggregator.sortServersForTurkeyIp(ch.servers, ch.countryCode, preferIr)
                if (sorted.firstOrNull()?.url != ch.servers.firstOrNull()?.url) {
                    db.saveWorkingServerIndex(ch.id, 0)
                }
                ch.copy(servers = sorted, lastWorkingServerIndex = 0)
            }
            db.replaceCountryChannels(code, resorted, updateSyncTime = false)
        }
    }

    suspend fun getChannels(
        countryCode: String,
        category: ChannelCategory = ChannelCategory.ALL,
        query: String = ""
    ): List<Channel> = withContext(Dispatchers.IO) {
        when (countryCode.uppercase()) {
            CountryCatalog.CODE_FAVORITES -> db.getFavoriteChannels(query)
            CountryCatalog.CODE_RECENT -> db.getRecentChannels(query)
            CountryCatalog.CODE_CUSTOM -> getCustomAndPlaylistChannels(category, query)
            else -> db.getChannels(countryCode, category, query)
        }
    }

    private fun getCustomAndPlaylistChannels(category: ChannelCategory, query: String): List<Channel> {
        val result = mutableListOf<Channel>()
        result.addAll(db.getChannels("CUSTOM", category, query))
        db.getCustomPlaylists().forEach { pl ->
            result.addAll(db.getChannels("PL_${pl.id}", category, query))
        }
        return result.sortedWith(
            compareByDescending<Channel> { it.isFavorite }.thenBy { it.name.lowercase() }
        )
    }

    suspend fun getSportsChannels(query: String = ""): List<Channel> = withContext(Dispatchers.IO) {
        db.getSportsChannels(query)
    }

    suspend fun getKidsChannels(query: String = ""): List<Channel> = withContext(Dispatchers.IO) {
        db.getKidsChannels(query)
    }

    suspend fun syncKidsChannels(): Result<Int> = withContext(Dispatchers.IO) {
        val urls = listOf(
            "https://iptv-org.github.io/iptv/categories/kids.m3u",
            "https://iptv-org.github.io/iptv/categories/animation.m3u"
        )
        val collected = mutableListOf<RawM3uEntry>()
        var successCount = 0
        var lastError: Throwable? = null
        val client = network.okHttpClient()
        for (url in urls) {
            try {
                val req = Request.Builder().url(url).header("User-Agent", prefs.customUserAgent).build()
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body ?: return@use
                        BufferedReader(InputStreamReader(body.byteStream(), Charsets.UTF_8), 16 * 1024).use { reader ->
                            val parsed = M3uParser.parse(reader, sourceName = sourceHostLabel(url))
                                .filter { it.url.startsWith("https://", true) && !it.url.contains(".jpg", true) && !it.url.contains(".png", true) }
                                .map { it.copy(groupTitle = "Kids") }
                            collected.addAll(parsed.take(60))
                            successCount++
                        }
                    } else {
                        lastError = IllegalStateException("HTTP ${resp.code}")
                    }
                }
            } catch (t: Throwable) {
                lastError = t
            }
        }
        if (successCount == 0) {
            return@withContext Result.failure(lastError ?: IllegalStateException("Failed to fetch kids playlists"))
        }
        val aggregated = ChannelAggregator.aggregate(
            collected,
            "KIDS",
            db.getFavoriteIds(),
            db.getServerMemoryMap(),
            db.getWatchHistoryMap(),
            prefs.preferIranHalfPrice
        ).take(60)
        db.replaceCountryChannels("KIDS", aggregated, updateSyncTime = true)
        Result.success(aggregated.size)
    }

    suspend fun deleteCustomChannel(channelId: String): Boolean = withContext(Dispatchers.IO) {
        db.deleteCustomChannel(channelId)
    }

    suspend fun getChannelById(id: String): Channel? = withContext(Dispatchers.IO) {
        db.getChannelById(id)
    }

    fun isSyncStale(countryCode: String): Boolean {
        val upper = countryCode.uppercase()
        if (upper == CountryCatalog.CODE_FAVORITES || upper == CountryCatalog.CODE_RECENT || upper == CountryCatalog.CODE_CUSTOM) {
            return false
        }
        val last = db.getLastSyncedAt(upper)
        return last == 0L || (System.currentTimeMillis() - last) > syncTtlMs
    }

    suspend fun syncCountry(countryCode: String): Result<Int> = withContext(Dispatchers.IO) {
        val source = CountryCatalog.findByCode(countryCode)
            ?: return@withContext Result.failure(IllegalArgumentException("Unknown country: $countryCode"))

        val collected = mutableListOf<RawM3uEntry>()
        // Include starter pack mirrors so curated channels always have extra fallback servers
        collected.addAll(loadStarterEntriesByCountry()[source.code.uppercase()].orEmpty())

        var successCount = 0
        var lastError: Throwable? = null
        val client = network.okHttpClient()

        for (url in source.playlistUrls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", prefs.customUserAgent)
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body ?: return@use
                        val hostLabel = sourceHostLabel(url)
                        BufferedReader(InputStreamReader(body.byteStream(), Charsets.UTF_8), 16 * 1024).use { reader ->
                            val parsed = M3uParser.parse(reader, sourceName = hostLabel)
                            // Filter noisy secondary global sources cleanly BEFORE capping/collecting
                            val preFiltered = when {
                                source.code.equals(CountryCatalog.CODE_IR_SAT, true) && url.endsWith("/fr.m3u", true) ->
                                    parsed.filter { entry ->
                                        val hay = "${entry.tvgId} ${entry.name} ${entry.url}".lowercase()
                                        hay.contains("persiana") || hay.contains("4kurd") || hay.contains("4music") || hay.contains("iran")
                                    }
                                source.code.equals(CountryCatalog.CODE_SPORTS, true) && !url.contains("/categories/sports.m3u", true) ->
                                    parsed.filter { ChannelCategory.classify(it.groupTitle, it.name) == ChannelCategory.SPORTS }
                                else -> parsed
                            }
                            // Cap huge playlists (e.g., US ~3000 entries) mildly to keep 1GB TV snappy
                            collected.addAll(preFiltered.take(MAX_ENTRIES_PER_SOURCE))
                            successCount++
                        }
                    } else {
                        lastError = IllegalStateException("HTTP ${resp.code} for $url")
                    }
                }
            } catch (t: Throwable) {
                lastError = t
            }
        }

        if (successCount == 0) {
            return@withContext Result.failure(lastError ?: IllegalStateException("Failed to fetch playlists"))
        }

        val filtered = when (source.code.uppercase()) {
            CountryCatalog.CODE_IR -> collected.filter { IranChannelClassifier.isNationalIranChannel(it) }
            CountryCatalog.CODE_IR_SAT -> collected.filter { !IranChannelClassifier.isNationalIranChannel(it) }
            CountryCatalog.CODE_SPORTS -> collected.filter { ChannelCategory.classify(it.groupTitle, it.name) == ChannelCategory.SPORTS }
            else -> collected
        }

        val favs = db.getFavoriteIds()
        val mem = db.getServerMemoryMap()
        val hist = db.getWatchHistoryMap()
        val aggregated = ChannelAggregator.aggregate(filtered, source.code, favs, mem, hist, prefs.preferIranHalfPrice)
        db.replaceCountryChannels(source.code, aggregated, updateSyncTime = true)
        Result.success(aggregated.size)
    }

    suspend fun syncCustomPlaylist(playlistId: Long, name: String, url: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", prefs.customUserAgent)
                .build()
            val entries = network.okHttpClient().newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                val body = resp.body ?: throw IllegalStateException("Empty body")
                BufferedReader(InputStreamReader(body.byteStream(), Charsets.UTF_8), 16 * 1024).use { reader ->
                    M3uParser.parse(reader, sourceName = name.ifBlank { sourceHostLabel(url) })
                }
            }
            val code = "PL_$playlistId"
            val aggregated = ChannelAggregator.aggregate(
                entries,
                code,
                db.getFavoriteIds(),
                db.getServerMemoryMap(),
                db.getWatchHistoryMap(),
                prefs.preferIranHalfPrice
            )
            db.replaceCountryChannels(code, aggregated, updateSyncTime = true)
            db.updateCustomPlaylistStats(playlistId, aggregated.size)
            Result.success(aggregated.size)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun addCustomPlaylist(name: String, url: String): Result<Int> = withContext(Dispatchers.IO) {
        val cleanUrl = GithubM3uResolver.rewriteBlobToRaw(url) ?: url.trim()
        val id = db.upsertCustomPlaylist(name, cleanUrl, CountryCatalog.CODE_CUSTOM)
        if (id <= 0L) return@withContext Result.failure(IllegalStateException("Failed to save playlist"))
        syncCustomPlaylist(id, name, cleanUrl)
    }

    suspend fun addCustomChannel(name: String, urls: List<String>, logoUrl: String, category: ChannelCategory): Channel =
        withContext(Dispatchers.IO) {
            val cleanUrls = urls.map { it.trim() }.filter { it.startsWith("http://", true) || it.startsWith("https://", true) }
            val key = ChannelAggregator.normalizeKey(null, name) + "_" + System.currentTimeMillis()
            val servers = cleanUrls.mapIndexed { idx, u ->
                ServerStream(url = u, label = "Custom ${idx + 1}", sourceName = "Custom")
            }
            val channel = Channel(
                id = "CUSTOM:$key",
                name = name.trim(),
                normalizedKey = key,
                logoUrl = logoUrl.trim(),
                countryCode = "CUSTOM",
                category = category,
                servers = servers,
                isCustom = true
            )
            db.insertCustomChannel(channel)
            channel
        }

    suspend fun toggleFavorite(channelId: String): Boolean = withContext(Dispatchers.IO) {
        db.toggleFavorite(channelId)
    }

    suspend fun recordWatch(channelId: String) = withContext(Dispatchers.IO) {
        db.recordWatch(channelId)
    }

    suspend fun saveWorkingServer(channelId: String, index: Int) = withContext(Dispatchers.IO) {
        db.saveWorkingServerIndex(channelId, index)
    }

    suspend fun discoverAndTestServers(
        channel: Channel,
        onProgress: (tested: Int, total: Int, found: Int) -> Unit,
        isCancelled: () -> Boolean
    ): List<ServerStream> = withContext(Dispatchers.IO) {
        val existingUrls = channel.servers.map { it.url.trim() }.toMutableSet()
        val normTarget = channel.name.lowercase().replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "")
        val tokens = channel.name.lowercase().split(Regex("[^a-z0-9\\u0600-\\u06ff]+")).filter { it.length >= 2 }
        val countryUrls = CountryCatalog.findByCode(channel.countryCode)?.playlistUrls.orEmpty()
        val sportsUrls = CountryCatalog.findByCode(CountryCatalog.CODE_SPORTS)?.playlistUrls.orEmpty().take(3)
        val sources = (countryUrls + sportsUrls).distinct().take(7)

        val candidates = mutableListOf<RawM3uEntry>()
        val probeClient = network.okHttpClient().newBuilder()
            .callTimeout(3500, java.util.concurrent.TimeUnit.MILLISECONDS)
            .connectTimeout(2500, java.util.concurrent.TimeUnit.MILLISECONDS)
            .readTimeout(2800, java.util.concurrent.TimeUnit.MILLISECONDS)
            .build()

        for (srcUrl in sources) {
            if (isCancelled() || candidates.size >= 12) break
            runCatching {
                val req = Request.Builder().url(srcUrl).header("User-Agent", prefs.customUserAgent).build()
                probeClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    val body = resp.body ?: return@use
                    BufferedReader(InputStreamReader(body.byteStream(), Charsets.UTF_8), 16 * 1024).use { reader ->
                        val parsed = M3uParser.parse(reader, sourceName = sourceHostLabel(srcUrl))
                        for (ent in parsed) {
                            if (candidates.size >= 12) break
                            if (ent.url.isBlank() || !ent.url.startsWith("http", true) || ent.url in existingUrls) continue
                            val enNorm = ent.name.lowercase().replace(Regex("[^a-z0-9\\u0600-\\u06ff]+"), "")
                            val matched = (normTarget.length >= 3 && (enNorm.contains(normTarget) || normTarget.contains(enNorm))) ||
                                (tokens.size >= 2 && tokens.all { enNorm.contains(it) })
                            if (matched) {
                                existingUrls.add(ent.url)
                                candidates.add(ent)
                            }
                        }
                    }
                }
            }
        }

        if (candidates.isEmpty() || isCancelled()) return@withContext emptyList()
        val working = mutableListOf<ServerStream>()
        candidates.forEachIndexed { idx, ent ->
            if (isCancelled() || working.size >= 2) return@forEachIndexed
            val ok = runCatching {
                val req = Request.Builder()
                    .url(ent.url)
                    .header("User-Agent", prefs.customUserAgent)
                    .header("Range", "bytes=0-1024")
                    .build()
                probeClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful && resp.code != 206) return@use false
                    val ct = resp.header("Content-Type").orEmpty().lowercase()
                    if (ct.contains("mpegurl") || ct.contains("video/")) return@use true
                    val chunk = resp.body?.string().orEmpty().take(256)
                    chunk.contains("#EXTM3U")
                }
            }.getOrDefault(false)
            if (ok) {
                working.add(
                    ServerStream(
                        url = ent.url,
                        label = "Auto ${working.size + 1} (${ent.sourceName})",
                        qualityHint = ent.qualityHint,
                        sourceName = ent.sourceName
                    )
                )
            }
            onProgress(idx + 1, candidates.size, working.size)
        }

        if (working.isNotEmpty() && !channel.id.startsWith("DIRECT:")) {
            val updated = channel.copy(servers = (channel.servers + working).distinctBy { it.url }.take(15))
            val list = db.getChannels(channel.countryCode, ChannelCategory.ALL, "")
            if (list.isNotEmpty()) {
                val replaced = list.map { if (it.id == channel.id) updated else it }
                db.replaceCountryChannels(channel.countryCode, replaced, updateSyncTime = false)
            }
        }
        working
    }

    fun getEnabledCountryCodes(): List<String> = db.getEnabledCountryCodes()
    fun setCountryEnabled(code: String, enabled: Boolean) = db.setCountryEnabled(code, enabled)
    fun getCustomPlaylists(): List<CustomPlaylist> = db.getCustomPlaylists()
    fun deleteCustomPlaylist(id: Long) = db.deleteCustomPlaylist(id)
    fun getWebBookmarks(section: String): List<WebPortalBookmark> = db.getWebBookmarks(section)
    fun addWebBookmark(name: String, url: String, section: String): Long = db.addWebBookmark(name, url, section)
    fun deleteWebBookmark(id: Long) = db.deleteWebBookmark(id)

    suspend fun clearCacheAndReseed() = withContext(Dispatchers.IO) {
        db.clearPlaylistCache()
        prefs.starterSeededVersion = 0
        ensureStarterSeeded()
    }

    private fun loadStarterEntriesByCountry(): Map<String, List<RawM3uEntry>> {
        val result = mutableMapOf<String, MutableList<RawM3uEntry>>()
        try {
            val json = context.assets.open("starter_channels.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val country = obj.getString("country").uppercase()
                val name = obj.getString("name")
                val logo = obj.optString("logoUrl", "").ifBlank { obj.optString("logo", "") }
                val category = obj.optString("category", "General")
                val tvgId = obj.optString("tvgId", "")
                val serversArr = obj.getJSONArray("servers")
                for (j in 0 until serversArr.length()) {
                    val sObj = serversArr.getJSONObject(j)
                    result.getOrPut(country) { mutableListOf() }.add(
                        RawM3uEntry(
                            tvgId = tvgId,
                            name = name,
                            logoUrl = logo,
                            groupTitle = category,
                            url = sObj.getString("url"),
                            userAgent = sObj.optString("userAgent", "").ifBlank { null },
                            referer = sObj.optString("referer", "").ifBlank { null },
                            qualityHint = sObj.optString("qualityHint", "").ifBlank { sObj.optString("quality", "") },
                            geoBlockedHint = sObj.optBoolean("geoBlockedHint", sObj.optBoolean("geoBlocked", false)),
                            sourceName = sObj.optString("sourceName", "").ifBlank { sObj.optString("source", "Starter") }
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Gracefully ignore if asset missing
        }
        return result
    }

    private fun sourceHostLabel(url: String): String {
        return try {
            val host = URI(url).host.orEmpty().lowercase()
            when {
                host.contains("free-tv") || url.contains("Free-TV", true) -> "Free-TV"
                host.contains("iptv-org") -> "iptv-org"
                else -> host.removePrefix("www.")
            }
        } catch (_: Exception) {
            "Online"
        }
    }

    companion object {
        private const val MAX_ENTRIES_PER_SOURCE = 1200
    }
}
