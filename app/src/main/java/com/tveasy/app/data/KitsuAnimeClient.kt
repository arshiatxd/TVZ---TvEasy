package com.tveasy.app.data

import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder

object KitsuAnimeClient {

    private const val CACHE_TTL_MS = 10 * 60 * 1000L
    @Volatile private var trendingAt = 0L
    @Volatile private var trendingCache: List<SweetFoxItem> = emptyList()
    @Volatile private var airingAt = 0L
    @Volatile private var airingCache: List<SweetFoxItem> = emptyList()

    private fun fastClient(network: NetworkModule) = network.okHttpClient().newBuilder()
        .callTimeout(4500, java.util.concurrent.TimeUnit.MILLISECONDS)
        .connectTimeout(3000, java.util.concurrent.TimeUnit.MILLISECONDS)
        .readTimeout(4000, java.util.concurrent.TimeUnit.MILLISECONDS)
        .build()

    suspend fun fetchTrending(network: NetworkModule, limit: Int = 18, force: Boolean = false): List<SweetFoxItem> {
        val now = System.currentTimeMillis()
        if (!force && trendingCache.isNotEmpty() && now - trendingAt < CACHE_TTL_MS) return trendingCache
        val list = fetchList(network, "https://kitsu.io/api/edge/trending/anime?limit=$limit")
        if (list.isNotEmpty()) { trendingCache = list; trendingAt = System.currentTimeMillis() }
        return list
    }

    suspend fun fetchTopAiring(network: NetworkModule, limit: Int = 18, page: Int = 1, force: Boolean = false): List<SweetFoxItem> {
        val now = System.currentTimeMillis()
        if (!force && page == 1 && airingCache.isNotEmpty() && now - airingAt < CACHE_TTL_MS) return airingCache
        val offset = (page.coerceAtLeast(1) - 1) * limit
        val list = fetchList(network, "https://kitsu.io/api/edge/anime?filter[status]=current&sort=popularityRank&page[limit]=$limit&page[offset]=$offset")
        if (page == 1 && list.isNotEmpty()) { airingCache = list; airingAt = System.currentTimeMillis() }
        return list
    }

    private val extraCache = mutableMapOf<String, Pair<Long, List<SweetFoxItem>>>()

    suspend fun fetchPopular(network: NetworkModule, limit: Int = 14, force: Boolean = false): List<SweetFoxItem> =
        fetchCached(network, "popular", "https://kitsu.io/api/edge/anime?sort=popularityRank&page[limit]=$limit", force)

    suspend fun fetchTopRated(network: NetworkModule, limit: Int = 14, force: Boolean = false): List<SweetFoxItem> =
        fetchCached(network, "topRated", "https://kitsu.io/api/edge/anime?sort=-averageRating&page[limit]=$limit", force)

    suspend fun fetchByCategory(network: NetworkModule, category: String, limit: Int = 14, force: Boolean = false): List<SweetFoxItem> {
        val cat = URLEncoder.encode(category.trim().lowercase(), "UTF-8")
        return fetchCached(network, "cat:$cat", "https://kitsu.io/api/edge/anime?filter[categories]=$cat&sort=popularityRank&page[limit]=$limit", force)
    }

    private suspend fun fetchCached(network: NetworkModule, key: String, url: String, force: Boolean): List<SweetFoxItem> {
        val now = System.currentTimeMillis()
        val hit = synchronized(extraCache) { extraCache[key] }
        if (!force && hit != null && hit.second.isNotEmpty() && now - hit.first < CACHE_TTL_MS) return hit.second
        val list = fetchList(network, url)
        if (list.isNotEmpty()) synchronized(extraCache) { extraCache[key] = System.currentTimeMillis() to list }
        return list
    }

    suspend fun search(network: NetworkModule, query: String, limit: Int = 18): List<SweetFoxItem> {
        val q = URLEncoder.encode(query.trim(), "UTF-8")
        return fetchList(network, "https://kitsu.io/api/edge/anime?filter[text]=$q&page[limit]=$limit")
    }

    private suspend fun fetchList(network: NetworkModule, url: String): List<SweetFoxItem> = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/vnd.api+json")
                .header("User-Agent", "TvEasy-Android")
                .build()
            fastClient(network).newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                parseAnimeJson(resp.body?.string().orEmpty())
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseAnimeJson(rawJson: String): List<SweetFoxItem> {
        if (rawJson.isBlank()) return emptyList()
        return try {
            val arr = JSONObject(rawJson).optJSONArray("data") ?: return emptyList()
            val out = mutableListOf<SweetFoxItem>()
            for (i in 0 until arr.length()) {
                val row = arr.optJSONObject(i) ?: continue
                val attrs = row.optJSONObject("attributes") ?: continue
                val titles = attrs.optJSONObject("titles")
                val title = titles?.optString("en").takeIf { !it.isNullOrBlank() }
                    ?: titles?.optString("en_jp").takeIf { !it.isNullOrBlank() }
                    ?: attrs.optString("canonicalTitle").ifBlank { "Anime" }
                val startDate = attrs.optString("startDate")
                val year = if (startDate.length >= 4) startDate.take(4) else ""
                val avg = attrs.optDouble("averageRating", 0.0)
                val rating = if (avg > 0.0) String.format(java.util.Locale.US, "%.1f", avg / 10.0) else ""
                val posterObj = attrs.optJSONObject("posterImage")
                val posterUrl = posterObj?.optString("medium").takeIf { !it.isNullOrBlank() && it != "null" }
                    ?: posterObj?.optString("small").takeIf { !it.isNullOrBlank() && it != "null" }
                    ?: posterObj?.optString("large").takeIf { !it.isNullOrBlank() && it != "null" }
                    ?: posterObj?.optString("original").takeIf { !it.isNullOrBlank() && it != "null" }
                    .orEmpty()
                val coverObj = attrs.optJSONObject("coverImage")
                val backdropUrl = coverObj?.optString("large").takeIf { !it.isNullOrBlank() && it != "null" }
                    ?: coverObj?.optString("small").takeIf { !it.isNullOrBlank() && it != "null" }
                    ?: posterUrl
                val subtype = attrs.optString("subtype", "TV")
                val mediaType = if (subtype.equals("movie", true)) "movie" else "tv"

                out.add(
                    SweetFoxItem(
                        id = row.optString("id").toIntOrNull() ?: i,
                        tmdbId = null,
                        title = title,
                        titleEn = title,
                        posterUrl = posterUrl,
                        backdropUrl = backdropUrl,
                        rating = rating,
                        type = "Anime",
                        year = year,
                        flag = "JP",
                        mediaType = mediaType,
                        source = "kitsu",
                        isIranian = false,
                        dubbed = false
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }
}
