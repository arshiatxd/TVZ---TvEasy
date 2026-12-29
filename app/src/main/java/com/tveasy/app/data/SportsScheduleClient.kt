package com.tveasy.app.data

import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale

data class BroadcasterSuggestion(
    val label: String,
    val query: String
)

data class ScheduledMatch(
    val id: String,
    val league: String,
    val sport: String,
    val title: String,
    val homeTeam: String = "",
    val awayTeam: String = "",
    val homeLogo: String = "",
    val awayLogo: String = "",
    val score: String,
    val dateIso: String,
    val status: String, // LIVE, UPCOMING, FT
    val detail: String,
    val broadcasters: List<BroadcasterSuggestion>
)

data class AparatLiveItem(
    val id: String,
    val title: String,
    val profileName: String,
    val viewers: Int,
    val url: String
)

object SportsScheduleClient {

    private data class LeagueSpec(val key: String, val path: String, val name: String, val sport: String)

    private val leagues = listOf(
        LeagueSpec("eng.1", "soccer/eng.1", "Premier League", "FOOTBALL"),
        LeagueSpec("esp.1", "soccer/esp.1", "La Liga", "FOOTBALL"),
        LeagueSpec("ita.1", "soccer/ita.1", "Serie A", "FOOTBALL"),
        LeagueSpec("ger.1", "soccer/ger.1", "Bundesliga", "FOOTBALL"),
        LeagueSpec("fra.1", "soccer/fra.1", "Ligue 1", "FOOTBALL"),
        LeagueSpec("uefa.champions", "soccer/uefa.champions", "Champions League", "FOOTBALL"),
        LeagueSpec("tur.1", "soccer/tur.1", "Süper Lig", "FOOTBALL"),
        LeagueSpec("ksa.1", "soccer/ksa.1", "Saudi Pro League", "FOOTBALL"),
        LeagueSpec("nba", "basketball/nba", "NBA", "BASKETBALL"),
        LeagueSpec("ufc", "mma/ufc", "UFC", "UFC")
    )

    private const val CACHE_TTL_MS = 5 * 60 * 1000L
    @Volatile private var cachedScheduleAt = 0L
    @Volatile private var cachedSchedule: List<ScheduledMatch> = emptyList()
    @Volatile private var cachedAparatAt = 0L
    @Volatile private var cachedAparat: List<AparatLiveItem> = emptyList()

    private fun fastClient(network: NetworkModule) = network.okHttpClient().newBuilder()
        .callTimeout(4500, java.util.concurrent.TimeUnit.MILLISECONDS)
        .connectTimeout(3000, java.util.concurrent.TimeUnit.MILLISECONDS)
        .readTimeout(4000, java.util.concurrent.TimeUnit.MILLISECONDS)
        .build()

    suspend fun fetchSchedule(network: NetworkModule, force: Boolean = false): List<ScheduledMatch> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (!force && cachedSchedule.isNotEmpty() && now - cachedScheduleAt < CACHE_TTL_MS) {
            return@withContext cachedSchedule
        }
        val client = fastClient(network)
        coroutineScope {
            val all = leagues.map { lg ->
                async {
                    try {
                        val req = Request.Builder()
                            .url("https://site.api.espn.com/apis/site/v2/sports/${lg.path}/scoreboard")
                            .header("User-Agent", "TvEasy-Android")
                            .build()
                        client.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) emptyList()
                            else parseScoreboardJson(resp.body?.string().orEmpty(), lg.key, lg.name, lg.sport)
                        }
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
            }.awaitAll().flatten()

            val order = mapOf("LIVE" to 0, "UPCOMING" to 1, "FT" to 2)
            val sorted = all.sortedWith(compareBy({ order[it.status] ?: 9 }, { it.dateIso }))
            if (sorted.isNotEmpty()) {
                cachedSchedule = sorted
                cachedScheduleAt = System.currentTimeMillis()
            }
            sorted
        }
    }

    fun parseScoreboardJson(rawJson: String, leagueKey: String, leagueName: String, sport: String): List<ScheduledMatch> {
        if (rawJson.isBlank()) return emptyList()
        return try {
            val events = JSONObject(rawJson).optJSONArray("events") ?: return emptyList()
            val out = mutableListOf<ScheduledMatch>()
            for (i in 0 until events.length()) {
                val ev = events.optJSONObject(i) ?: continue
                val comp = ev.optJSONArray("competitions")?.optJSONObject(0)
                val statusType = ev.optJSONObject("status")?.optJSONObject("type")
                val stateRaw = statusType?.optString("state", "pre")?.lowercase(Locale.ROOT) ?: "pre"
                val status = when (stateRaw) {
                    "in" -> "LIVE"
                    "post" -> "FT"
                    else -> "UPCOMING"
                }

                val competitors = comp?.optJSONArray("competitors")
                val c0 = competitors?.optJSONObject(0)
                val c1 = competitors?.optJSONArraySafe(1)
                val home = if (c0?.optString("homeAway") == "home") c0 else c1 ?: c0
                val away = if (c0?.optString("homeAway") == "away") c0 else c1
                val homeName = home?.optJSONObject("team")?.optString("shortDisplayName")
                    .takeIf { !it.isNullOrBlank() } ?: home?.optJSONObject("team")?.optString("displayName").orEmpty()
                val awayName = away?.optJSONObject("team")?.optString("shortDisplayName")
                    .takeIf { !it.isNullOrBlank() } ?: away?.optJSONObject("team")?.optString("displayName").orEmpty()
                val homeLogo = home?.optJSONObject("team")?.optString("logo").orEmpty()
                val awayLogo = away?.optJSONObject("team")?.optString("logo").orEmpty()
                val title = if (homeName.isNotBlank() && awayName.isNotBlank()) "$homeName vs $awayName"
                else ev.optString("name", "Match")

                val score = if (status != "UPCOMING" && home?.has("score") == true && away?.has("score") == true) {
                    "${home.optString("score")} - ${away.optString("score")}"
                } else ""

                val bNames = mutableListOf<String>()
                val bArr = comp?.optJSONArray("broadcasts")
                if (bArr != null) {
                    for (j in 0 until bArr.length()) {
                        val names = bArr.optJSONObject(j)?.optJSONArray("names") ?: continue
                        for (k in 0 until names.length()) {
                            names.optString(k).takeIf { it.isNotBlank() }?.let(bNames::add)
                        }
                    }
                }
                val geoArr = comp?.optJSONArray("geoBroadcasts")
                if (geoArr != null) {
                    for (j in 0 until geoArr.length()) {
                        geoArr.optJSONObject(j)?.optJSONObject("media")?.optString("shortName")
                            ?.takeIf { it.isNotBlank() }?.let(bNames::add)
                    }
                }

                out.add(
                    ScheduledMatch(
                        id = "$leagueKey:${ev.optString("id", i.toString())}",
                        league = leagueName,
                        sport = sport,
                        title = title,
                        homeTeam = homeName,
                        awayTeam = awayName,
                        homeLogo = homeLogo,
                        awayLogo = awayLogo,
                        score = score,
                        dateIso = ev.optString("date"),
                        status = status,
                        detail = statusType?.optString("shortDetail").orEmpty(),
                        broadcasters = suggestBroadcasters(leagueKey, bNames)
                    )
                )
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun org.json.JSONArray.optJSONArraySafe(idx: Int): JSONObject? =
        if (idx in 0 until length()) optJSONObject(idx) else null

    private fun suggestBroadcasters(@Suppress("UNUSED_PARAMETER") leagueKey: String, rawNames: List<String>): List<BroadcasterSuggestion> {
        val out = mutableListOf<BroadcasterSuggestion>()
        val seen = mutableSetOf<String>()
        fun add(label: String, query: String) {
            val clean = label.trim()
            if (clean.isBlank()) return
            if (seen.add(clean.lowercase(Locale.ROOT))) out.add(BroadcasterSuggestion(clean, query))
        }

        for (n in rawNames) {
            val raw = n.trim()
            if (raw.isBlank()) continue
            val low = raw.lowercase(Locale.ROOT)
            when {
                "espn+" in low -> add("ESPN+", "espn")
                "espn2" in low -> add("ESPN2", "espn")
                "espn" in low -> add("ESPN", "espn")
                "cbs sports" in low -> add("CBS Sports", "cbs sports")
                "paramount" in low -> add("Paramount+", "paramount")
                "cbs" in low -> add("CBS", "cbs")
                "bein" in low -> add("beIN SPORTS", "bein")
                "dazn" in low -> add("DAZN", "dazn")
                "trt spor" in low -> add("TRT Spor", "trt spor")
                "trt" in low -> add("TRT", "trt")
                "a spor" in low -> add("A Spor", "a spor")
                "s sport" in low -> add("S Sport", "s sport")
                "fs1" in low -> add("FS1", "fs1")
                "fox" in low -> add("FOX Sports", "fox")
                "nbc sports" in low -> add("NBC Sports", "nbc sports")
                "peacock" in low -> add("Peacock", "peacock")
                "nbc" in low -> add("NBC", "nbc")
                "usa net" in low -> add("USA Network", "usa network")
                "universo" in low -> add("Universo", "universo")
                "telemundo" in low -> add("Telemundo", "telemundo")
                "tnt sports" in low -> add("TNT Sports", "tnt sports")
                "tnt" in low -> add("TNT", "tnt")
                "sky sport" in low -> add("Sky Sports", "sky sport")
                "sport1" in low -> add("Sport1", "sport1")
                "das erste" in low || "daserste" in low || low == "ard" -> add("Das Erste", "das erste")
                "zdf" in low -> add("ZDF", "zdf")
                "rtl" in low -> add("RTL", "rtl")
                "irib varzesh" in low || "varzesh" in low -> add("IRIB Varzesh", "varzesh")
                "irib tv3" in low || "tv3" in low -> add("IRIB TV3", "irib tv3")
                "persiana sport" in low -> add("Persiana Sport", "persiana sport")
                else -> add(raw.take(22), low)
            }
        }
        return out.take(6)
    }

    suspend fun fetchAparatSportLives(network: NetworkModule, force: Boolean = false): List<AparatLiveItem> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (!force && cachedAparat.isNotEmpty() && now - cachedAparatAt < CACHE_TTL_MS) {
            return@withContext cachedAparat
        }
        try {
            val req = Request.Builder()
                .url("https://www.aparat.com/api/fa/v1/live/live/list/type/sport")
                .header("User-Agent", "Mozilla/5.0 Chrome/133.0.0.0")
                .build()
            fastClient(network).newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val arr = JSONObject(resp.body?.string().orEmpty()).optJSONArray("data") ?: return@withContext emptyList()
                val kw = Regex("فوتبال|ورزش|لیگ|مسابقه|کشتی|والیبال|بسکتبال|دربی|sport|football|soccer|ufc|nba", RegexOption.IGNORE_CASE)
                val out = mutableListOf<AparatLiveItem>()
                for (i in 0 until arr.length()) {
                    val row = arr.optJSONObject(i) ?: continue
                    val attrs = row.optJSONObject("attributes") ?: continue
                    val title = decodeEntities(attrs.optString("title"))
                    val user = attrs.optString("username").ifBlank { attrs.optJSONObject("profile")?.optString("username").orEmpty() }
                    val profile = decodeEntities(attrs.optJSONObject("profile")?.optString("name").orEmpty().ifBlank { user })
                    val viewers = attrs.optJSONObject("stat")?.optInt("online_cnt", 0) ?: 0
                    if (title.isNotBlank() && kw.containsMatchIn("$title $profile ${attrs.optString("description")}")) {
                        out.add(
                            AparatLiveItem(
                                id = row.optString("id"),
                                title = title,
                                profileName = profile,
                                viewers = viewers,
                                url = if (user.isNotBlank()) "https://www.aparat.com/$user/live" else "https://www.aparat.com/live"
                            )
                        )
                    }
                }
                val result = out.take(12)
                if (result.isNotEmpty()) {
                    cachedAparat = result
                    cachedAparatAt = System.currentTimeMillis()
                }
                result
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun decodeEntities(s: String): String = s
        .replace("&ndash;", "–")
        .replace("&mdash;", "—")
        .replace("&zwnj;", "\u200c")
        .replace("&nbsp;", " ")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&amp;", "&")
        .trim()
}
