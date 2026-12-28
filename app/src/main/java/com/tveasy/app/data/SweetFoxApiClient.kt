package com.tveasy.app.data

import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray

data class SweetFoxItem(
    val id: Int,
    val title: String,
    val posterUrl: String,
    val rating: String,
    val type: String,
    val year: String,
    val flag: String
)

class SweetFoxApiClient(
    private val network: NetworkModule,
    private val prefs: PrefsManager
) {
    suspend fun fetchCatalog(): Result<List<SweetFoxItem>> = withContext(Dispatchers.IO) {
        val base = prefs.sweetfoxUrl.trimEnd('/')
        val catalogUrl = "$base/catalog.js"
        try {
            val request = Request.Builder()
                .url(catalogUrl)
                .header("User-Agent", prefs.customUserAgent)
                .header("Referer", prefs.sweetfoxUrl)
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
                items.add(
                    SweetFoxItem(
                        id = obj.optInt("id", i),
                        title = title,
                        posterUrl = poster,
                        rating = obj.optString("rating", "").trim(),
                        type = obj.optString("type", "Movie").trim(),
                        year = obj.optString("year", "").trim(),
                        flag = obj.optString("flag", "").trim()
                    )
                )
            }
            return items
        }
    }
}
