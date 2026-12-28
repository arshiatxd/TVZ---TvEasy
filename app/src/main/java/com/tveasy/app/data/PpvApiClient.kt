package com.tveasy.app.data

import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject

data class PpvSubStream(
    val label: String,
    val iframeUrl: String
)

data class PpvEvent(
    val id: String,
    val name: String,
    val category: String,
    val tag: String,
    val sourceTag: String,
    val posterUrl: String,
    val viewers: String,
    val alwaysLive: Boolean,
    val iframeUrl: String,
    val substreams: List<PpvSubStream>,
    val startsAt: Long = 0L,
    val endsAt: Long = 0L
) {
    fun isLiveNow(nowEpochSec: Long = System.currentTimeMillis() / 1000L): Boolean {
        if (alwaysLive) return true
        val viewersNum = viewers.toIntOrNull() ?: 0
        if (startsAt > 0L && nowEpochSec >= startsAt && (endsAt <= 0L || nowEpochSec <= endsAt)) {
            return true
        }
        return viewersNum > 0 && (startsAt <= 0L || nowEpochSec >= startsAt - 900L)
    }
}

class PpvApiClient(
    private val network: NetworkModule,
    private val prefs: PrefsManager
) {
    suspend fun fetchLiveEvents(): Result<List<PpvEvent>> = withContext(Dispatchers.IO) {
        val endpoints = listOf(
            "https://api.ppv.st/api/streams",
            "https://api.ppv.tj/api/streams"
        )
        var lastError: Throwable? = null
        for (url in endpoints) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", prefs.customUserAgent)
                    .header("Referer", prefs.ppvUrl)
                    .header("Accept", "application/json")
                    .build()
                network.okHttpClient().newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        lastError = IllegalStateException("HTTP ${resp.code} from $url")
                        return@use
                    }
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use
                    val events = parseStreamsJson(body)
                    if (events.isNotEmpty()) {
                        return@withContext Result.success(events)
                    }
                }
            } catch (t: Throwable) {
                lastError = t
            }
        }
        Result.failure(lastError ?: IllegalStateException("No PPV.ST events available"))
    }

    companion object {
        private val CATEGORY_ORDER = listOf(
            "Football",
            "24/7 Streams",
            "Basketball",
            "American Football",
            "Tennis",
            "Ice Hockey",
            "Wrestling",
            "Cricket"
        )

        fun parseStreamsJson(rawJson: String): List<PpvEvent> {
            val root = JSONObject(rawJson)
            val categories = root.optJSONArray("streams") ?: return emptyList()
            val results = mutableListOf<PpvEvent>()

            for (i in 0 until categories.length()) {
                val catObj = categories.optJSONObject(i) ?: continue
                val catName = catObj.optString("category", "Sports")
                val streamsArr = catObj.optJSONArray("streams") ?: continue

                for (j in 0 until streamsArr.length()) {
                    val item = streamsArr.optJSONObject(j) ?: continue
                    val iframe = item.optString("iframe", "").trim()
                    if (iframe.isBlank()) continue

                    val subs = mutableListOf<PpvSubStream>()
                    val subsArr = item.optJSONArray("substreams")
                    if (subsArr != null) {
                        for (k in 0 until subsArr.length()) {
                            val sub = subsArr.optJSONObject(k) ?: continue
                            val subIframe = sub.optString("iframe", "").trim()
                            if (subIframe.isNotBlank()) {
                                val label = sub.optString("source_tag", "").ifBlank {
                                    sub.optString("name", "Server ${k + 2}")
                                }
                                subs.add(PpvSubStream(label = label, iframeUrl = subIframe))
                            }
                        }
                    }

                    results.add(
                        PpvEvent(
                            id = item.optString("id", "${catName}_$j"),
                            name = item.optString("name", "Live Event").trim(),
                            category = item.optString("category_name", catName).ifBlank { catName },
                            tag = item.optString("tag", "").trim(),
                            sourceTag = item.optString("source_tag", "").trim(),
                            posterUrl = item.optString("poster", "").trim(),
                            viewers = item.optString("viewers", "").trim(),
                            alwaysLive = item.optInt("always_live", 0) == 1 || item.optBoolean("always_live", false),
                            iframeUrl = iframe,
                            substreams = subs,
                            startsAt = item.optLong("starts_at", 0L),
                            endsAt = item.optLong("ends_at", 0L)
                        )
                    )
                }
            }

            val nowSec = System.currentTimeMillis() / 1000L
            return results.sortedWith(
                compareByDescending<PpvEvent> { it.isLiveNow(nowSec) }
                    .thenBy { ev ->
                        val idx = CATEGORY_ORDER.indexOfFirst { it.equals(ev.category, ignoreCase = true) }
                        if (idx >= 0) idx else CATEGORY_ORDER.size + 1
                    }
                    .thenByDescending { it.viewers.toIntOrNull() ?: 0 }
                    .thenBy { it.name.lowercase() }
            )
        }
    }
}
