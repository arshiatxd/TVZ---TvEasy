package com.tveasy.app.data

import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

data class SweetFoxItem(
    val id: Int,
    val title: String,
    val posterUrl: String,
    val rating: String,
    val type: String,
    val year: String,
    val flag: String,
    val tmdbId: Int? = null,
    val mediaType: String = "movie",
    val genreIds: List<Int> = emptyList(),
    val titleFa: String = "",
    val titleEn: String = "",
    val mlUid: String? = null,
    val mlSlug: String? = null,
    val dubbed: Boolean = false,
    val bilingual: Boolean = false,
    val isIranian: Boolean = false,
    val countryName: String = "",
    val source: String = "sweetfox",
    val backdropUrl: String = ""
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
        forLegacyWebView: Boolean = false
    ): List<SweetFoxEmbedServer> {
        if (tmdbId <= 0) return emptyList()
        val isTv = mediaType.equals("tv", ignoreCase = true) || mediaType.equals("series", ignoreCase = true)
        val s = season.coerceAtLeast(1)
        val e = episode.coerceAtLeast(1)
        val path = if (isTv) "tv/$tmdbId/$s/$e" else "movie/$tmdbId"
        val vidBoltExtra = if (isTv) "&nextEpisodeButton=false&episodesButton=false" else ""

        val standard = listOf(
            SweetFoxEmbedServer("VidQueen", "https://player.vidqueen.st/embed/$path?autoplay=true"),
            SweetFoxEmbedServer("VidGold", "https://player.vidgold.net/embed/$path?autoplay=true"),
            SweetFoxEmbedServer("VidRift", "https://embed.vidrift.net/embed/$path?brandColor=ffffff&hide=next,episodes"),
            SweetFoxEmbedServer("Cinezo", "https://player.cinezo.live/embed/$path"),
            SweetFoxEmbedServer("VidCine", "https://player.vidcine.net/embed/$path?autoplay=true&color=ffffff"),
            SweetFoxEmbedServer("VidMario", "https://player.vidmario.net/embed/$path?autoplay=true"),
            SweetFoxEmbedServer("VidBolt", "https://vidbolt.pro/$path?autoPlay=true&theme=ffffff$vidBoltExtra"),
            SweetFoxEmbedServer("Vidora", "https://vidora.ac/$path?autoplay=true"),
            SweetFoxEmbedServer("VidLink Pro", "https://vidlink.pro/$path?autoplay=true"),
            SweetFoxEmbedServer("VidUp", "https://vidup.to/$path?autoPlay=true"),
            SweetFoxEmbedServer("VsEmbed", "https://vsembed.ru/embed/$path")
        )
        if (!forLegacyWebView) return standard
        val legacyOrder = listOf(
            "VsEmbed", "Vidora", "VidRift", "VidLink Pro", "Cinezo",
            "VidUp", "VidBolt", "VidQueen", "VidGold", "VidMario", "VidCine"
        )
        return legacyOrder.mapNotNull { name -> standard.firstOrNull { it.label == name } }
    }
}

class SweetFoxApiClient(
    private val network: NetworkModule,
    private val prefs: PrefsManager
) {
    suspend fun fetchTrending(page: Int = 1): Result<List<SweetFoxItem>> = fetchCatalogPage("all", null, page)

    suspend fun fetchCatalogPage(
        mediaFilter: String = "all",
        genreId: Int? = null,
        page: Int = 1
    ): Result<List<SweetFoxItem>> = withContext(Dispatchers.IO) {
        val base = prefs.sweetfoxUrl.trimEnd('/')
        val p = page.coerceAtLeast(1)

        fun fetchList(endpoint: String): List<SweetFoxItem> {
            return try {
                val request = Request.Builder()
                    .url("$base$endpoint")
                    .header("User-Agent", prefs.customUserAgent)
                    .header("Referer", "$base/")
                    .header("Accept", "application/json")
                    .build()
                network.okHttpClient().newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) return emptyList()
                    parseTmdbResultsJson(resp.body?.string().orEmpty())
                }
            } catch (_: Throwable) {
                emptyList()
            }
        }

        val combined = when (mediaFilter.lowercase(Locale.ROOT)) {
            "movie" -> {
                val g = if (genreId != null && genreId > 0) "&with_genres=$genreId" else ""
                fetchList("/tmdb/discover/movie?language=en-US&sort_by=popularity.desc&page=$p$g")
                    .map { it.copy(mediaType = "movie", type = "Movie") }
            }
            "tv" -> {
                val tvGenre = genreId?.takeIf { it > 0 }?.let { mapGenreForTv(it) }
                val g = if (tvGenre != null) "&with_genres=$tvGenre" else ""
                fetchList("/tmdb/discover/tv?language=en-US&sort_by=popularity.desc&page=$p$g")
                    .map { it.copy(mediaType = "tv", type = "Series") }
            }
            else -> {
                val movies = if (genreId != null && genreId > 0) {
                    fetchList("/tmdb/discover/movie?language=en-US&sort_by=popularity.desc&page=$p&with_genres=$genreId")
                        .map { it.copy(mediaType = "movie", type = "Movie") }
                } else {
                    fetchList("/tmdb/trending/all/week?language=en-US&page=$p")
                }
                val tvGenre = genreId?.takeIf { it > 0 }?.let { mapGenreForTv(it) }
                val g = if (tvGenre != null) "&with_genres=$tvGenre" else ""
                val series = fetchList("/tmdb/discover/tv?language=en-US&sort_by=popularity.desc&page=$p$g")
                    .map { it.copy(mediaType = "tv", type = "Series") }

                interleaveAndDedupe(movies, series)
            }
        }

        if (combined.isNotEmpty()) {
            Result.success(combined)
        } else if (p == 1) {
            fetchCatalog()
        } else {
            Result.success(emptyList())
        }
    }

    suspend fun fetchIranianAnimations(): Result<List<SweetFoxItem>> = withContext(Dispatchers.IO) {
        val base = prefs.sweetfoxUrl.trimEnd('/')
        fun getList(endpoint: String, isTv: Boolean): List<SweetFoxItem> = try {
            val req = Request.Builder()
                .url("$base$endpoint")
                .header("User-Agent", prefs.customUserAgent)
                .header("Referer", "$base/")
                .header("Accept", "application/json")
                .build()
            network.okHttpClient().newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use emptyList()
                parseTmdbResultsJson(resp.body?.string().orEmpty()).map {
                    it.copy(
                        mediaType = if (isTv) "tv" else "movie",
                        type = if (isTv) "Series" else "Movie",
                        isIranian = true,
                        flag = "IR"
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
        val (movies, tv) = coroutineScope {
            val m = async { getList("/tmdb/discover/movie?language=fa-IR&with_genres=16&with_original_language=fa&sort_by=popularity.desc&page=1", false) }
            val s = async { getList("/tmdb/discover/tv?language=fa-IR&with_genres=16&with_original_language=fa&sort_by=popularity.desc&page=1", true) }
            m.await() to s.await()
        }
        Result.success(interleaveAndDedupe(movies, tv))
    }

    suspend fun searchTitles(query: String, page: Int = 1): Result<List<SweetFoxItem>> =
        searchTitlesLocalized(query = query, language = "en-US", page = page)

    suspend fun searchTitlesLocalized(query: String, language: String = "en-US", page: Int = 1): Result<List<SweetFoxItem>> =
        withContext(Dispatchers.IO) {
            val trimmed = query.trim()
            if (trimmed.isBlank()) return@withContext fetchCatalogPage("all", null, page)
            val base = prefs.sweetfoxUrl.trimEnd('/')
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val url = "$base/tmdb/search/multi?language=$language&query=$encoded&page=${page.coerceAtLeast(1)}"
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

    suspend fun enrichBrokenPosters(items: List<SweetFoxItem>, maxLookups: Int = 28): List<SweetFoxItem> =
        withContext(Dispatchers.IO) {
            if (items.isEmpty()) return@withContext items
            val now = System.currentTimeMillis()
            val cleaned = items.map { item ->
                val p = if (MovieLandApiClient.isBrokenPosterUrl(item.posterUrl)) "" else item.posterUrl
                val b = if (MovieLandApiClient.isBrokenPosterUrl(item.backdropUrl)) "" else item.backdropUrl
                if (p != item.posterUrl || b != item.backdropUrl) item.copy(posterUrl = p, backdropUrl = b) else item
            }

            fun cacheKeyFor(item: SweetFoxItem): String? {
                val isIr = item.isIranian
                val term = if (isIr) item.titleFa.ifBlank { item.title }.ifBlank { item.titleEn }.trim()
                else item.titleEn.ifBlank { item.title }.ifBlank { item.titleFa }.trim()
                if (term.isBlank()) return null
                return "${if (isIr) "ir" else "gl"}:${if (item.mediaType.equals("tv", true)) "tv" else "movie"}:${MovieLandApiClient.normalizeTitleKey(term)}"
            }

            suspend fun pickBest(searchTerm: String, lang: String, item: SweetFoxItem, isIr: Boolean): SweetFoxItem? {
                val wantTv = item.mediaType.equals("tv", true)
                val targetYear = item.year.toIntOrNull() ?: 0
                val targetKeys = listOf(item.titleFa, item.titleEn, item.title, searchTerm)
                    .map { MovieLandApiClient.normalizeTitleKey(it) }
                    .filter { it.length >= 2 }
                val faTargetKey = MovieLandApiClient.normalizeTitleKey(item.titleFa.ifBlank { if (isIr) item.title else "" })
                var candidates = runCatching { searchTitlesLocalized(searchTerm, lang, page = 1).getOrDefault(emptyList()) }
                    .getOrDefault(emptyList())
                    .filter { it.posterUrl.isNotBlank() }
                if (isIr) candidates = candidates.filter { it.isIranian }

                var best: SweetFoxItem? = null
                var bestScore = -1
                for (c in candidates) {
                    var score = 0
                    val cKeys = listOf(c.title, c.titleFa, c.titleEn)
                        .map { MovieLandApiClient.normalizeTitleKey(it) }
                        .filter { it.length >= 2 }
                    val exactTitle = cKeys.any { targetKeys.contains(it) }
                    val exactFa = faTargetKey.isNotBlank() && cKeys.contains(faTargetKey)
                    val partialTitle = !exactTitle && cKeys.any { ck -> targetKeys.any { tk -> ck.contains(tk) || tk.contains(ck) } }
                    if (exactTitle) score += 12
                    else if (partialTitle) score += 5
                    if (c.mediaType.equals("tv", true) == wantTv) score += 4
                    val cy = c.year.toIntOrNull() ?: 0
                    if (targetYear > 0 && cy > 0) {
                        if (targetYear == cy) score += 8
                        else if (abs(targetYear - cy) <= 1) score += 6
                    }
                    if (c.backdropUrl.isNotBlank() && c.backdropUrl != c.posterUrl) score += 2
                    val ok = if (isIr) (exactFa || score >= 10) else (score >= 8)
                    if (ok && score > bestScore) {
                        bestScore = score
                        best = c
                    }
                }
                return best
            }

            val keysToLookup = LinkedHashMap<String, SweetFoxItem>()
            for (item in cleaned) {
                if (item.posterUrl.isNotBlank() && MovieLandApiClient.isReliablePosterUrl(item.posterUrl)) continue
                if (item.posterUrl.isNotBlank() && !MovieLandApiClient.isBrokenPosterUrl(item.posterUrl)) continue
                val key = cacheKeyFor(item) ?: continue
                val cached = posterCache[key]
                if (cached != null && now - cached.ts < POSTER_CACHE_TTL_MS) continue
                if (!keysToLookup.containsKey(key) && keysToLookup.size < maxLookups) {
                    keysToLookup[key] = item
                }
            }

            if (keysToLookup.isNotEmpty()) {
                val sem = Semaphore(7)
                coroutineScope {
                    keysToLookup.map { (key, item) ->
                        async {
                            sem.withPermit {
                                val isIr = item.isIranian
                                val primaryTerm = if (isIr) item.titleFa.ifBlank { item.title }.ifBlank { item.titleEn }.trim()
                                else item.titleEn.ifBlank { item.title }.ifBlank { item.titleFa }.trim()
                                var best = pickBest(primaryTerm, if (isIr) "fa-IR" else "en-US", item, isIr)
                                if (best == null && isIr && item.titleEn.isNotBlank() && item.titleEn.trim() != primaryTerm) {
                                    best = pickBest(item.titleEn.trim(), "fa-IR", item, true)
                                }
                                posterCache[key] = TmdbArtHit(
                                    ts = System.currentTimeMillis(),
                                    posterUrl = best?.posterUrl.orEmpty(),
                                    backdropUrl = best?.backdropUrl.orEmpty().ifBlank { best?.posterUrl.orEmpty() },
                                    tmdbId = best?.tmdbId
                                )
                            }
                        }
                    }.forEach { it.await() }
                }
            }

            cleaned.map { item ->
                if (item.posterUrl.isNotBlank() && MovieLandApiClient.isReliablePosterUrl(item.backdropUrl.ifBlank { item.posterUrl })) {
                    return@map item
                }
                val key = cacheKeyFor(item) ?: return@map item
                val hit = posterCache[key] ?: return@map item
                if (hit.posterUrl.isBlank()) return@map item
                item.copy(
                    posterUrl = item.posterUrl.ifBlank { hit.posterUrl },
                    backdropUrl = item.backdropUrl.ifBlank { hit.backdropUrl.ifBlank { hit.posterUrl } },
                    tmdbId = item.tmdbId ?: hit.tmdbId
                )
            }
        }

    companion object {
        private const val TMDB_BASE = "https://image.tmdb.org/t/p/w342/"
        private const val TMDB_BACKDROP_BASE = "https://image.tmdb.org/t/p/w1280/"
        private const val POSTER_CACHE_TTL_MS = 6L * 60L * 60L * 1000L

        private data class TmdbArtHit(
            val ts: Long,
            val posterUrl: String,
            val backdropUrl: String,
            val tmdbId: Int?
        )

        private val posterCache = ConcurrentHashMap<String, TmdbArtHit>()

        fun mapGenreForTv(movieGenreId: Int): Int {
            return when (movieGenreId) {
                28, 12 -> 10759 // Action & Adventure
                878, 14 -> 10765 // Sci-Fi & Fantasy
                53, 27 -> 9648 // Mystery / Thriller
                10749 -> 18 // Drama
                else -> movieGenreId
            }
        }

        private fun interleaveAndDedupe(first: List<SweetFoxItem>, second: List<SweetFoxItem>): List<SweetFoxItem> {
            val out = ArrayList<SweetFoxItem>(first.size + second.size)
            val seen = HashSet<String>()
            val max = maxOf(first.size, second.size)
            for (i in 0 until max) {
                if (i < first.size) {
                    val item = first[i]
                    if (seen.add("${item.mediaType}:${item.tmdbId ?: item.id}")) out.add(item)
                }
                if (i < second.size) {
                    val item = second[i]
                    if (seen.add("${item.mediaType}:${item.tmdbId ?: item.id}")) out.add(item)
                }
            }
            return out
        }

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
                val originalTitle = obj.optString("original_title", "").ifBlank { obj.optString("original_name", "") }.trim()
                if (title.isBlank()) continue

                val posterPath = obj.optString("poster_path", "").trim()
                    .ifBlank { obj.optString("backdrop_path", "").trim() }
                    .trimStart('/')
                val backdropPath = obj.optString("backdrop_path", "").trim()
                    .ifBlank { obj.optString("poster_path", "").trim() }
                    .trimStart('/')
                val poster = when {
                    posterPath.startsWith("http://", true) || posterPath.startsWith("https://", true) -> posterPath
                    posterPath.isNotBlank() && posterPath != "null" -> TMDB_BASE + posterPath
                    else -> ""
                }
                val backdrop = when {
                    backdropPath.startsWith("http://", true) || backdropPath.startsWith("https://", true) -> backdropPath
                    backdropPath.isNotBlank() && backdropPath != "null" -> TMDB_BACKDROP_BASE + backdropPath
                    else -> poster
                }

                val dateStr = obj.optString("release_date", "")
                    .ifBlank { obj.optString("first_air_date", "") }
                val year = if (dateStr.length >= 4 && dateStr != "null") dateStr.substring(0, 4) else ""

                val voteAvg = obj.optDouble("vote_average", 0.0)
                val rating = if (voteAvg > 0.0) String.format(Locale.US, "%.1f", voteAvg) else ""
                val genresArr = obj.optJSONArray("genre_ids")
                val genreIds = if (genresArr != null) {
                    List(genresArr.length()) { idx -> genresArr.optInt(idx, 0) }.filter { it > 0 }
                } else {
                    emptyList()
                }

                val origLangIsFa = obj.optString("original_language", "").equals("fa", ignoreCase = true)
                val parsedTitleFa = when {
                    origLangIsFa && originalTitle.isNotBlank() -> originalTitle
                    MovieLandApiClient.hasPersian(title) -> title
                    else -> ""
                }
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
                        mediaType = mediaType,
                        genreIds = genreIds,
                        titleFa = parsedTitleFa,
                        titleEn = if (!MovieLandApiClient.hasPersian(title)) title else originalTitle,
                        isIranian = origLangIsFa,
                        backdropUrl = backdrop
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
