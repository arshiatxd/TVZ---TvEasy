package com.tveasy.app.data

import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject

enum class PpvStreamBucket {
    SPORTS,
    CARTOONS,
    OTHER
}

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
    val endsAt: Long = 0L,
    val bucket: PpvStreamBucket = PpvStreamBucket.SPORTS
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

    suspend fun fetchSportsEvents(): Result<List<PpvEvent>> =
        fetchLiveEvents().map { list -> list.filter { it.bucket == PpvStreamBucket.SPORTS } }

    suspend fun fetchCartoonEvents(): Result<List<PpvEvent>> =
        fetchLiveEvents().map { list -> list.filter { it.bucket == PpvStreamBucket.CARTOONS } }

    companion object {
        private val CARTOON_REGEX = Regex(
            """\b(south\s*park|family\s*guy|simpsons|spongebob|cartoon|anime|rick\s*(?:and|&)\s*morty|futurama|american\s*dad|looney\s*tunes|tom\s*(?:and|&)\s*jerry|boomerang|nickelodeon|disney|kids|scooby|pokemon|ben\s*10|adventure\s*time|bluey|peppa|cocomelon|king\s*of\s*the\s*hill|bob'?s\s*burgers|animation|beavis)\b""",
            RegexOption.IGNORE_CASE
        )
        private val SPORT_CATEGORY_REGEX = Regex(
            """\b(football|soccer|basketball|american\s*football|australian\s*football|tennis|ice\s*hockey|hockey|wrestling|cricket|darts|rugby|motorsport|boxing|ufc|mma|fighting|combat|baseball|golf|volleyball|handball|cycling|snooker|athletics|olympics|f1|formula|motogp|racing|sports?)\b""",
            RegexOption.IGNORE_CASE
        )
        private val SPORT_KEYWORD_REGEX = Regex(
            """\b(rally|f1|formula|moto|nfl|nba|nhl|mlb|espn|bein|sky\s*sport|fox\s*sport|fox\s*footy|fox\s*cricket|fox\s*league|willow|tennis|golf|ufc|mma|wwe|aew|tna|boxing|racing|sports?|spor|soccer|football|varzesh|eurosport|dazn|red\s*bull)\b""",
            RegexOption.IGNORE_CASE
        )

        fun classifyStream(category: String, name: String, tag: String = ""): PpvStreamBucket {
            val allText = "$category $name $tag"
            if (CARTOON_REGEX.containsMatchIn(allText)) return PpvStreamBucket.CARTOONS
            if (SPORT_CATEGORY_REGEX.containsMatchIn(category)) return PpvStreamBucket.SPORTS
            val catLower = category.trim().lowercase()
            if (catLower.contains("24/7") || catLower.isBlank() || catLower == "streams" || catLower == "general") {
                if (SPORT_KEYWORD_REGEX.containsMatchIn("$name $tag")) return PpvStreamBucket.SPORTS
            }
            return PpvStreamBucket.OTHER
        }

        private val CATEGORY_ORDER = listOf(
            "Football",
            "Basketball",
            "UFC",
            "Boxing",
            "Wrestling",
            "Tennis",
            "Motorsport",
            "Ice Hockey",
            "American Football",
            "Cricket",
            "Rugby",
            "Australian Football",
            "Darts",
            "24/7 Streams"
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

                    val evName = item.optString("name", "Live Event").trim()
                    val evCategory = item.optString("category_name", catName).ifBlank { catName }
                    val evTag = item.optString("tag", "").trim()
                    results.add(
                        PpvEvent(
                            id = item.optString("id", "${catName}_$j"),
                            name = evName,
                            category = evCategory,
                            tag = evTag,
                            sourceTag = item.optString("source_tag", "").trim(),
                            posterUrl = item.optString("poster", "").trim(),
                            viewers = item.optString("viewers", "").trim(),
                            alwaysLive = item.optInt("always_live", 0) == 1 || item.optBoolean("always_live", false),
                            iframeUrl = iframe,
                            substreams = subs,
                            startsAt = item.optLong("starts_at", 0L),
                            endsAt = item.optLong("ends_at", 0L),
                            bucket = classifyStream(evCategory, evName, evTag)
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
