package com.tveasy.app.data

import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale

data class SweetFoxItem(
    val id: Int,
    val title: String,
    val posterUrl: String,
    val rating: String,
    val type: String,
    val year: String,
    val flag: String,
    val tmdbId: Int? = null,
    val mediaType: String = "movie"
)

data class SweetFoxSeason(
    val seasonNumber: Int,
    val episodeCount: Int,
    val name: String
)

data class SweetFoxEmbedServer(
    val label: String,
    val url: String
)

object SweetFoxEmbedBuilder {

    fun buildServers(
        mediaType: String,
        tmdbId: Int,
        season: Int = 1,
        episode: Int = 1,
        legacyWebView: Boolean = false
    ): List<SweetFoxEmbedServer> {
        if (tmdbId <= 0) return emptyList()
        val isTv = mediaType.equals("tv", ignoreCase = true) || mediaType.equals("series", ignoreCase = true)
        val s = season.coerceAtLeast(1)
        val e = episode.coerceAtLeast(1)
        val path = if (isTv) "tv/$tmdbId/$s/$e" else "movie/$tmdbId"
        val vidBoltExtra = if (isTv) "&nextEpisodeButton=false&episodesButton=false" else ""

        val vidQueen = SweetFoxEmbedServer("VidQueen", "https://player.vidqueen.st/embed/$path?autoplay=true")
        val vidGold = SweetFoxEmbedServer("VidGold", "https://player.vidgold.net/embed/$path?autoplay=true")
        val vidRift = SweetFoxEmbedServer("VidRift", "https://embed.vidrift.net/embed/$path?brandColor=ffffff&hide=next,episodes")
        val cinezo = SweetFoxEmbedServer("Cinezo", "https://player.cinezo.live/embed/$path")
        val vidCine = SweetFoxEmbedServer("VidCine", "https://player.vidcine.net/embed/$path?autoplay=true&color=ffffff")
        val vidMario = SweetFoxEmbedServer("VidMario", "https://player.vidmario.net/embed/$path?autoplay=true")
        val vidBolt = SweetFoxEmbedServer("VidBolt", "https://vidbolt.pro/$path?autoPlay=true&theme=ffffff$vidBoltExtra")
        val vidora = SweetFoxEmbedServer("Vidora", "https://vidora.ac/$path?autoplay=true")
        val vidLinkPro = SweetFoxEmbedServer("VidLink Pro", "https://vidlink.pro/$path?autoplay=true")
        val vidUp = SweetFoxEmbedServer("VidUp", "https://vidup.to/$path?autoPlay=true")
        val vsEmbed = SweetFoxEmbedServer("VsEmbed", "https://vsembed.ru/embed/$path")

        return if (legacyWebView) {
            listOf(vsEmbed, vidora, vidRift, vidCine, cinezo, vidLinkPro, vidBolt, vidQueen, vidGold, vidMario, vidUp)
        } else {
            listOf(vidQueen, vidGold, vidRift, cinezo, vidCine, vidMario, vidBolt, vidora, vidLinkPro, vidUp, vsEmbed)
        }
    }
}

class SweetFoxApiClient(
    private val network: NetworkModule,
    private val prefs: PrefsManager
) {
    suspend fun fetchTrending(): Result<List<SweetFoxItem>> = withContext(Dispatchers.IO) {
        val base = prefs.sweetfoxUrl.trimEnd('/')
        val trendingUrl = "$base/tmdb/trending/all/week?language=en-US"
        try {
            val request = Request.Builder()
                .url(trendingUrl)
                .header("User-Agent", prefs.customUserAgent)
                .header("Referer", "$base/")
                .header("Accept", "application/json")
                .build()
            network.okHttpClient().newCall(request).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    val items = parseTmdbResultsJson(body)
                    if (items.isNotEmpty()) {
                        return@withContext Result.success(items)
                    }
                }
            }
        } catch (_: Throwable) {
            // Fall through to catalog.js fallback
        }
        fetchCatalog()
    }

    suspend fun searchTitles(query: String): Result<List<SweetFoxItem>> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext fetchTrending()
        val base = prefs.sweetfoxUrl.trimEnd('/')
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val url = "$base/tmdb/search/multi?language=en-US&query=$encoded"
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", prefs.customUserAgent)
                .header("Referer", "$base/")
                .header("Accept", "application/json")
                .build()
            network.okHttpClient().newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}"))
                }
                val body = resp.body?.string().orEmpty()
                Result.success(parseTmdbResultsJson(body))
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun resolveTmdbMatch(item: SweetFoxItem): SweetFoxItem? {
        if (item.tmdbId != null && item.tmdbId > 0) return item
        val candidates = searchTitles(item.title).getOrNull().orEmpty()
        if (candidates.isEmpty()) return null
        val targetTitle = item.title.trim().lowercase(Locale.ROOT)
        val wantTv = item.mediaType.equals("tv", ignoreCase = true) ||
            item.type.equals("Series", ignoreCase = true) ||
            item.type.equals("TV", ignoreCase = true)

        return candidates.maxByOrNull { c ->
            var score = 0
            val cTitle = c.title.trim().lowercase(Locale.ROOT)
            if (cTitle == targetTitle) score += 10
            else if (cTitle.contains(targetTitle) || targetTitle.contains(cTitle)) score += 4
            if (item.year.isNotBlank() && c.year == item.year) score += 5
            if ((c.mediaType == "tv") == wantTv) score += 3
            score
        }
    }

    suspend fun fetchTvSeasons(tmdbId: Int): Result<List<SweetFoxSeason>> = withContext(Dispatchers.IO) {
        val base = prefs.sweetfoxUrl.trimEnd('/')
        val url = "$base/tmdb/tv/$tmdbId?language=en-US"
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", prefs.customUserAgent)
                .header("Referer", "$base/")
                .header("Accept", "application/json")
                .build()
            network.okHttpClient().newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}"))
                }
                val body = resp.body?.string().orEmpty()
                Result.success(parseTvSeasonsJson(body))
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun fetchCatalog(): Result<List<SweetFoxItem>> = withContext(Dispatchers.IO) {
        val base = prefs.sweetfoxUrl.trimEnd('/')
        val catalogUrl = "$base/catalog.js"
        try {
            val request = Request.Builder()
                .url(catalogUrl)
                .header("User-Agent", prefs.customUserAgent)
                .header("Referer", "$base/")
                .build()
            network.okHttpClient().newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}"))
                }
                val text = resp.body?.string().orEmpty()
                val items = parseCatalogJs(text)
                if (items.isNotEmpty()) {
                    Result.success(items)
                } else {
                    Result.failure(IllegalStateException("Empty SweetFox catalog"))
                }
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    companion object {
        private const val TMDB_BASE = "https://image.tmdb.org/t/p/w342/"

        fun parseTmdbResultsJson(rawJson: String): List<SweetFoxItem> {
            if (rawJson.isBlank()) return emptyList()
            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("results") ?: return emptyList()
            val items = ArrayList<SweetFoxItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val mediaTypeRaw = obj.optString("media_type", "").trim().lowercase(Locale.ROOT)
                val mediaType = when {
                    mediaTypeRaw == "person" -> continue
                    mediaTypeRaw == "tv" -> "tv"
                    mediaTypeRaw == "movie" -> "movie"
                    obj.has("first_air_date") || (obj.has("name") && !obj.has("title")) -> "tv"
                    else -> "movie"
                }
                val tmdbId = obj.optInt("id", 0)
                if (tmdbId <= 0) continue

                val title = obj.optString("title", "").ifBlank { obj.optString("name", "") }.trim()
                if (title.isBlank()) continue

                val posterPath = obj.optString("poster_path", "").trim()
                    .ifBlank { obj.optString("backdrop_path", "").trim() }
                    .trimStart('/')
                val poster = when {
                    posterPath.startsWith("http://", true) || posterPath.startsWith("https://", true) -> posterPath
                    posterPath.isNotBlank() && posterPath != "null" -> TMDB_BASE + posterPath
                    else -> ""
                }

                val dateStr = obj.optString("release_date", "")
                    .ifBlank { obj.optString("first_air_date", "") }
                val year = if (dateStr.length >= 4 && dateStr != "null") dateStr.substring(0, 4) else ""

                val voteAvg = obj.optDouble("vote_average", 0.0)
                val rating = if (voteAvg > 0.0) String.format(Locale.US, "%.1f", voteAvg) else ""

                items.add(
                    SweetFoxItem(
                        id = tmdbId,
                        title = title,
                        posterUrl = poster,
                        rating = rating,
                        type = if (mediaType == "tv") "Series" else "Movie",
                        year = year,
                        flag = "",
                        tmdbId = tmdbId,
                        mediaType = mediaType
                    )
                )
            }
            return items
        }

        fun parseTvSeasonsJson(rawJson: String): List<SweetFoxSeason> {
            if (rawJson.isBlank()) return emptyList()
            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("seasons") ?: return emptyList()
            val seasons = ArrayList<SweetFoxSeason>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val seasonNum = obj.optInt("season_number", 0)
                val epCount = obj.optInt("episode_count", 0)
                if (seasonNum <= 0 || epCount <= 0) continue
                val name = obj.optString("name", "").trim().ifBlank { "Season $seasonNum" }
                seasons.add(SweetFoxSeason(seasonNum, epCount, name))
            }
            return seasons.sortedBy { it.seasonNumber }
        }

        fun parseCatalogJs(rawJs: String): List<SweetFoxItem> {
            val startIdx = rawJs.indexOf('[')
            val endIdx = rawJs.lastIndexOf(']')
            if (startIdx < 0 || endIdx <= startIdx) return emptyList()

            val jsonText = rawJs.substring(startIdx, endIdx + 1)
            val arr = JSONArray(jsonText)
            val items = ArrayList<SweetFoxItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val title = obj.optString("title", "").trim()
                if (title.isBlank()) continue
                val imgFile = obj.optString("img", "").trim().trimStart('/')
                val poster = when {
                    imgFile.startsWith("http://", true) || imgFile.startsWith("https://", true) -> imgFile
                    imgFile.isNotBlank() -> TMDB_BASE + imgFile
                    else -> ""
                }
                val typeStr = obj.optString("type", "Movie").trim()
                val mediaType = if (typeStr.equals("Series", ignoreCase = true) || typeStr.equals("TV", ignoreCase = true)) {
                    "tv"
                } else {
                    "movie"
                }
                items.add(
                    SweetFoxItem(
                        id = obj.optInt("id", i),
                        title = title,
                        posterUrl = poster,
                        rating = obj.optString("rating", "").trim(),
                        type = typeStr,
                        year = obj.optString("year", "").trim(),
                        flag = obj.optString("flag", "").trim(),
                        tmdbId = null,
                        mediaType = mediaType
                    )
                )
            }
            return items
        }
    }
}
