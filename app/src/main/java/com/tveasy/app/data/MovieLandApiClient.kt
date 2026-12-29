package com.tveasy.app.data

import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs

data class MovieLandEpisode(
    val uid: String,
    val number: Int
)

data class MovieLandSeason(
    val seasonNumber: Int,
    val episodeCount: Int,
    val name: String,
    val episodes: List<MovieLandEpisode>
)

data class MovieLandStreamResult(
    val url: String,
    val title: String,
    val referer: String = "${MovieLandApiClient.MOVIELAND_BASE}/"
)

class MovieLandApiClient(
    private val network: NetworkModule,
    private val prefs: PrefsManager
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun executeGraphQl(query: String, variables: JSONObject): JSONObject {
        val payload = JSONObject()
            .put("query", query)
            .put("variables", variables)
            .toString()
        val request = Request.Builder()
            .url(MOVIELAND_GRAPHQL)
            .header("Content-Type", "application/json")
            .header("User-Agent", prefs.customUserAgent)
            .header("Origin", MOVIELAND_BASE)
            .header("Referer", "$MOVIELAND_BASE/")
            .post(payload.toRequestBody(jsonMediaType))
            .build()
        network.okHttpClient().newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("MovieLand HTTP ${resp.code}")
            }
            val body = resp.body?.string().orEmpty()
            val root = JSONObject(body)
            val data = root.optJSONObject("data")
            if (data == null) {
                val errMsg = root.optJSONArray("errors")
                    ?.optJSONObject(0)
                    ?.optString("message")
                    ?.ifBlank { "GraphQL error" }
                    ?: "Empty response"
                throw IllegalStateException(errMsg)
            }
            return data
        }
    }

    suspend fun fetchCatalog(
        filter: String = "all",
        genreId: Int? = null,
        page: Int = 1,
        pageSize: Int = 18,
        originFilter: String = "all"
    ): Result<List<SweetFoxItem>> = withContext(Dispatchers.IO) {
        try {
            val p = page.coerceAtLeast(1)
            val f = filter.lowercase(Locale.ROOT)
            val origin = originFilter.lowercase(Locale.ROOT)
            val filterInput = JSONObject()
            val mlGenre = genreId?.let { mapTmdbGenreToMlSlug(it) }
            if (mlGenre != null) {
                filterInput.put("genreSlugs", org.json.JSONArray().put(mlGenre))
            }
            if (origin == "iranian" || f == "iranian") {
                filterInput.put("countrySlugs", org.json.JSONArray().put("iran"))
            }
            if (f == "dubbed") {
                filterInput.put("dubbed", true)
            }

            fun applyOrigin(list: List<SweetFoxItem>): List<SweetFoxItem> = when (origin) {
                "iranian" -> list.filter { it.isIranian }
                "foreign" -> list.filter { !it.isIranian }
                else -> list
            }

            val movieQuery = """
                query(${'$'}filterInput: MediaFilterInput!, ${'$'}page: Int!, ${'$'}pageSize: Int!) {
                  movies(filterInput: ${'$'}filterInput, paginationInput: { page: ${'$'}page, pageSize: ${'$'}pageSize }, sortingInput: {}) {
                    movies { id uid imdb_id title secondary_title slug release_year rating dubbed bilingual thumbnail_url cover_url country { name } }
                  }
                }
            """.trimIndent()
            val seriesQuery = """
                query(${'$'}filterInput: MediaFilterInput!, ${'$'}page: Int!, ${'$'}pageSize: Int!) {
                  series(filterInput: ${'$'}filterInput, paginationInput: { page: ${'$'}page, pageSize: ${'$'}pageSize }, sortingInput: {}) {
                    series { id imdb_id title secondary_title slug release_year rating dubbed thumbnail_url cover_url country { name } }
                  }
                }
            """.trimIndent()

            when (f) {
                "movie" -> {
                    val vars = JSONObject().put("filterInput", filterInput).put("page", p).put("pageSize", pageSize)
                    val arr = executeGraphQl(movieQuery, vars).optJSONObject("movies")?.optJSONArray("movies")
                    val list = applyOrigin(parseItemArray(arr, "movie"))
                    Result.success(list)
                }
                "tv" -> {
                    val vars = JSONObject().put("filterInput", filterInput).put("page", p).put("pageSize", pageSize)
                    val arr = executeGraphQl(seriesQuery, vars).optJSONObject("series")?.optJSONArray("series")
                    val list = applyOrigin(parseItemArray(arr, "tv"))
                    Result.success(list)
                }
                else -> coroutineScope {
                    val half = (pageSize + 1) / 2 + 2
                    val moviesDef = async {
                        runCatching {
                            val vars = JSONObject().put("filterInput", filterInput).put("page", p).put("pageSize", half)
                            parseItemArray(executeGraphQl(movieQuery, vars).optJSONObject("movies")?.optJSONArray("movies"), "movie")
                        }.getOrDefault(emptyList())
                    }
                    val seriesDef = async {
                        runCatching {
                            val vars = JSONObject().put("filterInput", filterInput).put("page", p).put("pageSize", half)
                            parseItemArray(executeGraphQl(seriesQuery, vars).optJSONObject("series")?.optJSONArray("series"), "tv")
                        }.getOrDefault(emptyList())
                    }
                    Result.success(applyOrigin(mergeAndDedupeMedia(seriesDef.await(), moviesDef.await())))
                }
            }
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun fetchDubbedCartoons(pageSize: Int = 18): Result<List<SweetFoxItem>> = withContext(Dispatchers.IO) {
        try {
            val movieQuery = """
                query(${'$'}filterInput: MediaFilterInput!, ${'$'}page: Int!, ${'$'}pageSize: Int!) {
                  movies(filterInput: ${'$'}filterInput, paginationInput: { page: ${'$'}page, pageSize: ${'$'}pageSize }, sortingInput: {}) {
                    movies { id uid imdb_id title secondary_title slug release_year rating dubbed bilingual thumbnail_url cover_url country { name } }
                  }
                }
            """.trimIndent()
            val seriesQuery = """
                query(${'$'}filterInput: MediaFilterInput!, ${'$'}page: Int!, ${'$'}pageSize: Int!) {
                  series(filterInput: ${'$'}filterInput, paginationInput: { page: ${'$'}page, pageSize: ${'$'}pageSize }, sortingInput: {}) {
                    series { id imdb_id title secondary_title slug release_year rating dubbed thumbnail_url cover_url country { name } }
                  }
                }
            """.trimIndent()
            suspend fun fetchSlug(slug: String): List<SweetFoxItem> = coroutineScope {
                val filter = JSONObject()
                    .put("genreSlugs", org.json.JSONArray().put(slug))
                    .put("dubbed", true)
                val vars = JSONObject().put("filterInput", filter).put("page", 1).put("pageSize", pageSize)
                val m = async {
                    runCatching {
                        parseItemArray(executeGraphQl(movieQuery, vars).optJSONObject("movies")?.optJSONArray("movies"), "movie")
                    }.getOrDefault(emptyList())
                }
                val s = async {
                    runCatching {
                        parseItemArray(executeGraphQl(seriesQuery, vars).optJSONObject("series")?.optJSONArray("series"), "tv")
                    }.getOrDefault(emptyList())
                }
                mergeAndDedupeMedia(s.await(), m.await())
            }
            val (anim, anime) = coroutineScope {
                val a1 = async { fetchSlug("animation") }
                val a2 = async { fetchSlug("anime") }
                a1.await() to a2.await()
            }
            Result.success(mergeAndDedupeMedia(anim, anime))
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun searchTitles(query: String, page: Int = 1, pageSize: Int = 18): Result<List<SweetFoxItem>> =
        withContext(Dispatchers.IO) {
            val term = query.trim()
            if (term.isBlank()) return@withContext Result.success(emptyList())
            try {
                val gql = """
                    query(${'$'}term: String, ${'$'}page: Int!, ${'$'}pageSize: Int!) {
                      search(filterInput: {}, paginationInput: { page: ${'$'}page, pageSize: ${'$'}pageSize }, sortingInput: {}, term: ${'$'}term) {
                        result {
                          __typename
                          ... on MoviesEntity { id uid title secondary_title slug release_year rating dubbed bilingual thumbnail_url cover_url country { name } }
                          ... on SeriesEntity { id title secondary_title slug release_year rating dubbed thumbnail_url cover_url country { name } }
                        }
                      }
                    }
                """.trimIndent()
                val vars = JSONObject()
                    .put("term", term)
                    .put("page", page.coerceAtLeast(1))
                    .put("pageSize", pageSize)
                val arr = executeGraphQl(gql, vars).optJSONObject("search")?.optJSONArray("result")
                Result.success(parseItemArray(arr, null))
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }

    suspend fun fetchMovieStream(uidOrId: String): Result<MovieLandStreamResult?> = withContext(Dispatchers.IO) {
        if (uidOrId.isBlank()) return@withContext Result.success(null)
        try {
            val gql = """query(${'$'}id: String!) { movieById(id: ${'$'}id) { id uid title online_url online_url_type } }"""
            val vars = JSONObject().put("id", uidOrId)
            val m = executeGraphQl(gql, vars).optJSONObject("movieById") ?: return@withContext Result.success(null)
            val url = m.optString("online_url", "").trim()
            if (url.isBlank() || url == "null") return@withContext Result.success(null)
            Result.success(MovieLandStreamResult(url = url, title = m.optString("title", "")))
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun fetchSeriesSeasons(slug: String): Result<List<MovieLandSeason>> = withContext(Dispatchers.IO) {
        if (slug.isBlank()) return@withContext Result.success(emptyList())
        try {
            val gql = """
                query(${'$'}slug: String!) {
                  seriesDetails(slug: ${'$'}slug) {
                    id title secondary_title
                    seasonsWithEpisodes {
                      id number
                      episodes { id uid number }
                    }
                  }
                }
            """.trimIndent()
            val vars = JSONObject().put("slug", slug)
            val seasonsArr = executeGraphQl(gql, vars)
                .optJSONObject("seriesDetails")
                ?.optJSONArray("seasonsWithEpisodes")
                ?: return@withContext Result.success(emptyList())
            val out = mutableListOf<MovieLandSeason>()
            for (i in 0 until seasonsArr.length()) {
                val sObj = seasonsArr.optJSONObject(i) ?: continue
                val num = sObj.optInt("number", 1).coerceAtLeast(1)
                val epsArr = sObj.optJSONArray("episodes")
                val eps = mutableListOf<MovieLandEpisode>()
                if (epsArr != null) {
                    for (j in 0 until epsArr.length()) {
                        val eObj = epsArr.optJSONObject(j) ?: continue
                        val uid = eObj.optString("uid", "").ifBlank { eObj.optString("id", "") }.trim()
                        if (uid.isBlank() || uid == "null") continue
                        eps.add(MovieLandEpisode(uid = uid, number = eObj.optInt("number", j + 1).coerceAtLeast(1)))
                    }
                }
                eps.sortBy { it.number }
                out.add(MovieLandSeason(num, eps.size, "Season $num", eps))
            }
            out.sortBy { it.seasonNumber }
            Result.success(out)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun fetchEpisodeStream(idOrUid: String): Result<MovieLandStreamResult?> = withContext(Dispatchers.IO) {
        if (idOrUid.isBlank()) return@withContext Result.success(null)
        try {
            val gql = """query(${'$'}id: String!) { episode(id: ${'$'}id) { id uid number online_url } }"""
            val vars = JSONObject().put("id", idOrUid)
            val ep = executeGraphQl(gql, vars).optJSONObject("episode") ?: return@withContext Result.success(null)
            val url = ep.optString("online_url", "").trim()
            if (url.isBlank() || url == "null") return@withContext Result.success(null)
            Result.success(MovieLandStreamResult(url = url, title = "E${ep.optInt("number", 1)}"))
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun findMatch(titleEn: String, titleFa: String, mediaType: String, year: String): SweetFoxItem? {
        val candidates = mutableListOf<SweetFoxItem>()
        listOf(titleEn, titleFa).filter { it.isNotBlank() }.distinct().forEach { term ->
            searchTitles(term, page = 1, pageSize = 8).getOrNull()?.let { candidates.addAll(it) }
        }
        return selectBestMatch(candidates, titleEn, titleFa, mediaType, year)
    }

    companion object {
        const val MOVIELAND_BASE = "https://movieland.af"
        const val MOVIELAND_GRAPHQL = "https://api.movieland.af/graphql"

        private val PERSIAN_CHAR_REGEX = Regex("""[\u0600-\u06FF]""")
        private val CLEAN_KEY_REGEX = Regex("""[^\p{L}\p{N}]+""")
        private val IRAN_COUNTRY_REGEX = Regex("""ایران|iran""", RegexOption.IGNORE_CASE)

        private val TMDB_GENRE_TO_SLUG = mapOf(
            28 to "action",
            35 to "comedy",
            18 to "drama",
            878 to "science-fiction",
            53 to "thriller",
            27 to "horror",
            80 to "crime",
            10749 to "romance",
            16 to "animation",
            99 to "documentary",
            10751 to "family"
        )

        private val BROKEN_POSTER_REGEX = Regex("""^https?://cdn\d*\.movieland\.af/""", RegexOption.IGNORE_CASE)
        private val RELIABLE_POSTER_REGEX = Regex("""^https?://(image\.tmdb\.org|media\.kitsu\.(app|io))/""", RegexOption.IGNORE_CASE)

        fun hasPersian(str: String?): Boolean = !str.isNullOrBlank() && PERSIAN_CHAR_REGEX.containsMatchIn(str)

        fun isBrokenPosterUrl(url: String?): Boolean = !url.isNullOrBlank() && BROKEN_POSTER_REGEX.containsMatchIn(url.trim())

        fun isReliablePosterUrl(url: String?): Boolean = !url.isNullOrBlank() && RELIABLE_POSTER_REGEX.containsMatchIn(url.trim())

        fun pickBestImageUrl(a: String?, b: String?): String {
            val first = a.orEmpty().trim()
            val second = b.orEmpty().trim()
            if (isReliablePosterUrl(first)) return first
            if (isReliablePosterUrl(second)) return second
            if (first.isNotBlank() && !isBrokenPosterUrl(first)) return first
            if (second.isNotBlank() && !isBrokenPosterUrl(second)) return second
            return ""
        }

        private val ZWNJ_DIACRITICS_REGEX = Regex("""[\u200c\u200d\u200e\u200f\u064b-\u065f\u0670]""")

        fun normalizeTitleKey(str: String?): String =
            str.orEmpty()
                .replace('ي', 'ی')
                .replace('ك', 'ک')
                .replace(ZWNJ_DIACRITICS_REGEX, "")
                .trim()
                .lowercase(Locale.ROOT)
                .replace(CLEAN_KEY_REGEX, "")

        fun mapTmdbGenreToMlSlug(genreId: Int): String? = TMDB_GENRE_TO_SLUG[genreId]

        fun parseItemArray(arr: org.json.JSONArray?, forcedMediaType: String?): List<SweetFoxItem> {
            if (arr == null) return emptyList()
            val list = ArrayList<SweetFoxItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                parseMovieLandItem(obj, forcedMediaType)?.let { list.add(it) }
            }
            return list
        }

        fun parseMovieLandItem(obj: JSONObject, forcedMediaType: String? = null): SweetFoxItem? {
            val rawType = (forcedMediaType ?: obj.optString("__typename", "")).lowercase(Locale.ROOT)
            val isTv = rawType.contains("series") || rawType == "tv"
            val mediaType = if (isTv) "tv" else "movie"

            val t1 = obj.optString("title", "").trim().takeIf { it != "null" }.orEmpty()
            val t2 = obj.optString("secondary_title", "").trim().takeIf { it != "null" }.orEmpty()
            if (t1.isBlank() && t2.isBlank()) return null

            val titleFa = when {
                hasPersian(t1) -> t1
                hasPersian(t2) -> t2
                else -> ""
            }
            val titleEn = when {
                t1.isNotBlank() && !hasPersian(t1) -> t1
                t2.isNotBlank() && !hasPersian(t2) -> t2
                else -> ""
            }
            val countryName = obj.optJSONObject("country")?.optString("name", "")?.trim().orEmpty()
            val isIranian = IRAN_COUNTRY_REGEX.containsMatchIn(countryName)
            val yearInt = obj.optInt("release_year", 0)
            val year = if (yearInt > 0) yearInt.toString() else ""
            val ratingDouble = obj.optDouble("rating", 0.0)
            val rating = if (ratingDouble > 0.0) String.format(Locale.US, "%.1f", ratingDouble) else ""
            val rawThumb = obj.optString("thumbnail_url", "").trim().takeIf { it != "null" && it.isNotBlank() }.orEmpty()
            val rawCover = obj.optString("cover_url", "").trim().takeIf { it != "null" && it.isNotBlank() }.orEmpty()
            val poster = pickBestImageUrl(rawThumb, rawCover)
            val backdrop = pickBestImageUrl(rawCover, rawThumb)
            val uid = obj.optString("uid", "").trim().takeIf { it != "null" && it.isNotBlank() }
                ?: obj.optString("id", "").trim().takeIf { it != "null" && it.isNotBlank() }
            val slug = obj.optString("slug", "").trim().takeIf { it != "null" && it.isNotBlank() }
            val stableId = (uid ?: slug ?: titleEn.ifBlank { titleFa }).hashCode()

            return SweetFoxItem(
                id = stableId,
                title = titleEn.ifBlank { titleFa },
                posterUrl = poster,
                rating = rating,
                type = if (isTv) "Series" else "Movie",
                year = year,
                flag = if (isIranian) "IR" else "",
                tmdbId = null,
                mediaType = mediaType,
                genreIds = emptyList(),
                titleFa = titleFa,
                titleEn = titleEn.ifBlank { t1.ifBlank { t2 } },
                mlUid = uid,
                mlSlug = slug,
                dubbed = obj.optBoolean("dubbed", false),
                bilingual = obj.optBoolean("bilingual", false),
                isIranian = isIranian,
                countryName = countryName,
                source = "movieland",
                backdropUrl = backdrop
            )
        }

        fun pickLocalizedTitle(item: SweetFoxItem, lang: String): String {
            if (lang.equals("fa", ignoreCase = true) && item.titleFa.isNotBlank() && hasPersian(item.titleFa)) {
                return item.titleFa
            }
            if (lang.equals("en", ignoreCase = true) && item.titleEn.isNotBlank()) {
                return item.titleEn
            }
            return item.title.ifBlank { item.titleEn }.ifBlank { item.titleFa }
        }

        private fun candidateKeys(item: SweetFoxItem): List<String> {
            val mt = if (item.mediaType.equals("tv", ignoreCase = true)) "tv" else "movie"
            val keys = mutableListOf<String>()
            if (item.tmdbId != null && item.tmdbId > 0) keys.add("tmdb:$mt:${item.tmdbId}")
            if (!item.mlSlug.isNullOrBlank()) keys.add("ml:$mt:${item.mlSlug}")
            listOf(item.titleEn, item.titleFa, item.title).forEach { raw ->
                val k = normalizeTitleKey(raw)
                if (k.length >= 2) keys.add("title:$mt:$k")
            }
            return keys
        }

        private fun mergeItems(existing: SweetFoxItem, incoming: SweetFoxItem): SweetFoxItem {
            val mergedTmdb = existing.tmdbId ?: incoming.tmdbId
            val mergedUid = existing.mlUid ?: incoming.mlUid
            val mergedSlug = existing.mlSlug ?: incoming.mlSlug
            val mergedTitleEn = existing.titleEn.ifBlank { incoming.titleEn }.ifBlank { existing.title }.ifBlank { incoming.title }
            val mergedTitleFa = existing.titleFa.ifBlank { incoming.titleFa }
            val mergedSource = if (mergedTmdb != null && (mergedUid != null || mergedSlug != null)) {
                "both"
            } else {
                existing.source.ifBlank { incoming.source }
            }
            return existing.copy(
                tmdbId = mergedTmdb,
                mlUid = mergedUid,
                mlSlug = mergedSlug,
                titleEn = mergedTitleEn,
                titleFa = mergedTitleFa,
                title = mergedTitleEn,
                posterUrl = pickBestImageUrl(existing.posterUrl, incoming.posterUrl),
                backdropUrl = pickBestImageUrl(existing.backdropUrl.ifBlank { existing.posterUrl }, incoming.backdropUrl.ifBlank { incoming.posterUrl }),
                rating = existing.rating.ifBlank { incoming.rating },
                year = existing.year.ifBlank { incoming.year },
                dubbed = existing.dubbed || incoming.dubbed,
                bilingual = existing.bilingual || incoming.bilingual,
                isIranian = existing.isIranian || incoming.isIranian,
                countryName = existing.countryName.ifBlank { incoming.countryName },
                genreIds = existing.genreIds.ifEmpty { incoming.genreIds },
                source = mergedSource
            )
        }

        fun mergeAndDedupeMedia(sweetfoxItems: List<SweetFoxItem>, movielandItems: List<SweetFoxItem>): List<SweetFoxItem> {
            val result = mutableListOf<SweetFoxItem>()
            val keyToIdx = HashMap<String, Int>()

            fun addItem(raw: SweetFoxItem) {
                val norm = raw.copy(
                    titleEn = raw.titleEn.ifBlank { if (!hasPersian(raw.title)) raw.title else "" },
                    titleFa = raw.titleFa.ifBlank { if (hasPersian(raw.title)) raw.title else "" },
                    mediaType = if (raw.mediaType.equals("tv", ignoreCase = true)) "tv" else "movie"
                )
                val keys = candidateKeys(norm)
                var hitIdx = -1
                for (k in keys) {
                    val existingIdx = keyToIdx[k] ?: continue
                    val existing = result[existingIdx]
                    val y1 = existing.year.toIntOrNull() ?: 0
                    val y2 = norm.year.toIntOrNull() ?: 0
                    if (y1 == 0 || y2 == 0 || abs(y1 - y2) <= 1 || k.startsWith("tmdb:") || k.startsWith("ml:")) {
                        hitIdx = existingIdx
                        break
                    }
                }
                if (hitIdx >= 0) {
                    val merged = mergeItems(result[hitIdx], norm)
                    result[hitIdx] = merged
                    candidateKeys(merged).forEach { keyToIdx[it] = hitIdx }
                } else {
                    val idx = result.size
                    result.add(norm)
                    keys.forEach { keyToIdx[it] = idx }
                }
            }

            val maxLen = maxOf(sweetfoxItems.size, movielandItems.size)
            for (i in 0 until maxLen) {
                if (i < movielandItems.size) addItem(movielandItems[i])
                if (i < sweetfoxItems.size) addItem(sweetfoxItems[i])
            }
            return result
        }

        fun selectBestMatch(
            candidates: List<SweetFoxItem>,
            titleEn: String,
            titleFa: String,
            mediaType: String,
            year: String
        ): SweetFoxItem? {
            val wantTv = mediaType.equals("tv", ignoreCase = true)
            val kEn = normalizeTitleKey(titleEn)
            val kFa = normalizeTitleKey(titleFa)
            val targetYear = year.toIntOrNull() ?: 0

            var best: SweetFoxItem? = null
            var bestScore = -1
            for (c in candidates) {
                var score = 0
                if (c.mediaType.equals("tv", ignoreCase = true) == wantTv) score += 5
                val ckEn = normalizeTitleKey(c.titleEn)
                val ckFa = normalizeTitleKey(c.titleFa)
                if ((kEn.isNotBlank() && ckEn == kEn) || (kFa.isNotBlank() && ckFa == kFa)) {
                    score += 12
                } else if ((kEn.isNotBlank() && ckEn.isNotBlank() && (ckEn.contains(kEn) || kEn.contains(ckEn))) ||
                    (kFa.isNotBlank() && ckFa.isNotBlank() && ckFa.contains(kFa))
                ) {
                    score += 5
                }
                val cy = c.year.toIntOrNull() ?: 0
                if (targetYear > 0 && cy > 0 && abs(targetYear - cy) <= 1) score += 4
                if (score > bestScore && score >= 9) {
                    bestScore = score
                    best = c
                }
            }
            return best
        }

        fun dedupeKey(item: SweetFoxItem): String {
            val mt = if (item.mediaType.equals("tv", ignoreCase = true)) "tv" else "movie"
            return when {
                item.tmdbId != null && item.tmdbId > 0 -> "tmdb:$mt:${item.tmdbId}"
                !item.mlSlug.isNullOrBlank() -> "ml:$mt:${item.mlSlug}"
                else -> "t:$mt:${normalizeTitleKey(item.titleEn.ifBlank { item.titleFa }.ifBlank { item.title })}"
            }
        }
    }
}
