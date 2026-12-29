package com.tveasy.app.data

import com.tveasy.app.model.Channel
import com.tveasy.app.model.ChannelCategory
import com.tveasy.app.model.RawM3uEntry
import com.tveasy.app.model.ServerStream
import com.tveasy.app.util.IranTrafficHelper
import java.util.Locale

object ChannelAggregator {

    private const val MAX_SERVERS_PER_CHANNEL = 15
    private val ID_SUFFIX_REGEX = Regex("""@[a-z0-9_-]+$""", RegexOption.IGNORE_CASE)
    private val ID_COUNTRY_TLD_REGEX = Regex("""\.[a-z]{2}$""", RegexOption.IGNORE_CASE)
    private val NON_ALNUM_REGEX = Regex("""[^\p{L}\p{N}]+""")
    private val QUALITY_TAIL_REGEX = Regex("""\s*(?:\(\s*(?:2160p|4k|uhd|1080p|fhd|720p|hd|576p|480p|360p|sd)\s*\)|\[\s*(?:2160p|4k|uhd|1080p|fhd|720p|hd|576p|480p|360p|sd)\s*\]|\b(?:2160p|4k|uhd|1080p|fhd|720p|hd|576p|480p|360p|sd)\b)\s*$""", RegexOption.IGNORE_CASE)
    private val COUNTRY_PAREN_REGEX = Regex("""\s*\((?:turkiye|turkey|iran|usa|united states|uk|germany|france)\)\s*$""", RegexOption.IGNORE_CASE)

    private val CANONICAL_ALIASES = mapOf(
        "iribtv1" to "irib1",
        "tv1ir" to "irib1",
        "iribtv2" to "irib2",
        "tv2ir" to "irib2",
        "iribtv3" to "irib3",
        "tv3ir" to "irib3",
        "iribtv4" to "irib4",
        "tv4ir" to "irib4",
        "iribtv5" to "irib5",
        "iribtv5tehrantv" to "irib5",
        "tehrantv" to "irib5",
        "varzeshtv" to "iribvarzesh",
        "namayeshtv" to "iribnamayesh",
        "nasim" to "iribnasim",
        "mostanad" to "iribmostanad",
        "pooya" to "iribpooya",
        "pooyatv" to "iribpooya",
        "iribpooyanahal" to "iribpooya",
        "trtspor1" to "trtspor",
        "trtspor2" to "trtsporyildiz",
        "asporsd" to "aspor",
        "htsportv" to "htspor",
        "360tv" to "360",
        "persianasport" to "persianasportfight",
        "persianafight" to "persianasportfight",
        "persianasportfight" to "persianasportfight",
        "شبکه1" to "irib1",
        "شبکه۱" to "irib1",
        "شبکه2" to "irib2",
        "شبکه۲" to "irib2",
        "شبکه3" to "irib3",
        "شبکه۳" to "irib3",
        "شبکه4" to "irib4",
        "شبکه۴" to "irib4",
        "شبکه5" to "irib5",
        "شبکه۵" to "irib5",
        "شبکهتهران" to "irib5",
        "ورزش" to "iribvarzesh",
        "نسیم" to "iribnasim",
        "نمایش" to "iribnamayesh",
        "تماشا" to "iribtamasha",
        "پویا" to "iribpooya",
        "خبر" to "irinn",
        "مستند" to "iribmostanad",
        "قرآن" to "iribquran",
        "سلامت" to "iribsalamat",
        "آموزش" to "iribamouzesh",
        "افق" to "iribofogh",
        "ifilm" to "ifilmpersian",
        "family" to "persianafamily",
        "cinema" to "persianacinema",
        "series" to "persianaseries",
        "comedy" to "persianacomedy",
        "iranian" to "persianairan",
        "persianairan" to "persianairan",
        "persianairanian" to "persianairan",
        "nowtv" to "now",
        "startvhd" to "startv",
        "kanaldhd" to "kanald",
        "showtvhd" to "showtv",
        "atvhd" to "atv",
        "tv8hd" to "tv8",
        "ntvhd" to "ntv",
        "cnnturkhd" to "cnnturk",
        "haberturkhd" to "haberturktv",
        "haberturk" to "haberturktv"
    )

    fun aggregate(
        entries: List<RawM3uEntry>,
        countryCode: String,
        favoriteIds: Set<String> = emptySet(),
        serverMemory: Map<String, Int> = emptyMap(),
        watchHistory: Map<String, Long> = emptyMap(),
        preferIranHalfPrice: Boolean = false
    ): List<Channel> {
        val upperCountry = countryCode.uppercase(Locale.ROOT)
        val grouped = linkedMapOf<String, MutableList<RawM3uEntry>>()

        for (entry in entries) {
            val key = normalizeKey(entry.tvgId, entry.name)
            if (key.isBlank()) continue
            grouped.getOrPut(key) { mutableListOf() }.add(entry)
        }

        val channels = ArrayList<Channel>(grouped.size)
        for ((key, group) in grouped) {
            val firstWithLogo = group.firstOrNull { it.logoUrl.isNotBlank() }?.logoUrl.orEmpty()
            val displayName = pickBestName(group)
            val category = pickBestCategory(group, displayName, upperCountry)
            val channelId = "${upperCountry}:$key"

            val seenUrls = hashSetOf<String>()
            val uniqueStreams = mutableListOf<ServerStream>()
            for (item in group) {
                val trimmedUrl = item.url.trim()
                if (seenUrls.add(trimmedUrl)) {
                    uniqueStreams.add(
                        ServerStream(
                            url = trimmedUrl,
                            label = buildStreamLabel(item),
                            qualityHint = item.qualityHint,
                            sourceName = item.sourceName,
                            userAgent = item.userAgent,
                            referer = item.referer,
                            geoBlockedHint = item.geoBlockedHint
                        )
                    )
                }
            }

            if (uniqueStreams.isEmpty()) continue

            val sortedStreams = sortServersForTurkeyIp(uniqueStreams, upperCountry, preferIranHalfPrice)
                .take(MAX_SERVERS_PER_CHANNEL)

            val savedIdx = (serverMemory[channelId] ?: 0).coerceIn(0, sortedStreams.lastIndex)
            channels.add(
                Channel(
                    id = channelId,
                    name = displayName,
                    normalizedKey = key,
                    logoUrl = firstWithLogo,
                    countryCode = upperCountry,
                    category = category,
                    servers = sortedStreams,
                    isFavorite = favoriteIds.contains(channelId),
                    lastWorkingServerIndex = savedIdx,
                    lastWatchedAt = watchHistory[channelId] ?: 0L
                )
            )
        }

        // Sort: Favorites first, then Top ~25 popular channels per country, then alphabetically
        return channels.sortedWith(
            compareByDescending<Channel> { it.isFavorite }
                .thenBy { ChannelPriorityRanker.rank(it.countryCode, it.normalizedKey, it.name) }
                .thenBy { it.name.lowercase(Locale.ROOT) }
        )
    }

    fun normalizeKey(tvgId: String?, name: String): String {
        val cleanId = tvgId.orEmpty()
            .trim()
            .replace(ID_SUFFIX_REGEX, "")
            .replace(ID_COUNTRY_TLD_REGEX, "")
            .lowercase(Locale.ROOT)
        val rawKey = if (cleanId.isNotBlank()) {
            cleanId.replace(NON_ALNUM_REGEX, "")
        } else {
            name.trim()
                .replace(COUNTRY_PAREN_REGEX, "")
                .replace(QUALITY_TAIL_REGEX, "")
                .lowercase(Locale.ROOT)
                .replace(NON_ALNUM_REGEX, "")
        }
        return CANONICAL_ALIASES[rawKey] ?: rawKey
    }

    fun sortServersForTurkeyIp(
        servers: List<ServerStream>,
        countryCode: String,
        preferIranHalfPrice: Boolean = false
    ): List<ServerStream> {
        val isTurkey = countryCode.equals("TR", ignoreCase = true)
        return servers.sortedWith(
            compareBy<ServerStream> { stream ->
                if (preferIranHalfPrice && IranTrafficHelper.isHalfPriceUrl(stream.url, stream.label)) {
                    return@compareBy -1
                }
                val lowerUrl = stream.url.lowercase(Locale.ROOT)
                when {
                    // For Turkey IP: prioritize non-license-blocked filbox / yaskar661 & TRT official mirrors
                    // ahead of dogus.daioncdn.net / tv8.daioncdn.net which often show copyright slates.
                    isTurkey -> when {
                        lowerUrl.contains("dygvideo.dygdigital.com") || lowerUrl.contains("medya.trt.com.tr") || lowerUrl.contains("filbox/") -> 0
                        stream.geoBlockedHint -> 2
                        lowerUrl.contains("daioncdn.net") && lowerUrl.contains("sid=") -> 2
                        else -> 1
                    }
                    // For Iran & international channels from Turkey/Germany/Diaspora IPs: prefer global non-geoblocked CDNs!
                    stream.geoBlockedHint -> 2
                    // Heuristic: telewebion.ir sometimes restricts non-IR IPs on sports/popular events
                    countryCode.equals("IR", ignoreCase = true) &&
                        lowerUrl.contains("telewebion.ir") -> 1
                    !preferIranHalfPrice && listOf(
                        "akamaized.net", "cloudfront.net", "cdn77.org", "persiana.live",
                        "ard-mcdn.de", "antik.sk", "cdn-redge.media", "wns.live", "4utv.live", "247box.live"
                    ).any { lowerUrl.contains(it) } -> -1
                    else -> 0
                }
            }
                .thenByDescending { it.url.startsWith("https://", ignoreCase = true) }
                .thenByDescending { qualityScore(it.qualityHint) }
                .thenBy { if (it.sourceName.contains("starter", ignoreCase = true)) 0 else 1 }
        )
    }

    private fun qualityScore(hint: String): Int {
        return when (hint.uppercase(Locale.ROOT)) {
            "4K", "2160P", "UHD" -> 4
            "1080P", "FHD" -> 3
            "720P", "HD" -> 2
            "576P", "480P", "SD" -> 1
            else -> 0
        }
    }

    private fun pickBestName(group: List<RawM3uEntry>): String {
        return group
            .map { it.name.trim() }
            .filter { it.isNotBlank() }
            .minByOrNull { name ->
                // Prefer clean readable names without noise
                val penalty = if (name.length > 35) 10 else 0
                penalty + name.length
            } ?: "Channel"
    }

    private fun pickBestCategory(group: List<RawM3uEntry>, name: String, countryCode: String): ChannelCategory {
        if (countryCode == "SPORTS") return ChannelCategory.SPORTS
        for (entry in group) {
            val cat = ChannelCategory.classify(entry.groupTitle, name)
            if (cat != ChannelCategory.GENERAL) return cat
        }
        return ChannelCategory.GENERAL
    }

    private fun buildStreamLabel(entry: RawM3uEntry): String {
        val parts = mutableListOf<String>()
        if (entry.qualityHint.isNotBlank()) parts.add(entry.qualityHint)
        if (entry.sourceName.isNotBlank()) parts.add(entry.sourceName)
        if (entry.geoBlockedHint) parts.add("Geo")
        return parts.joinToString(" • ")
    }
}
