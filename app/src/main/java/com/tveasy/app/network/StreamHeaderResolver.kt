package com.tveasy.app.network

import java.net.URI
import java.util.Locale

object StreamHeaderResolver {

    private val BROADCASTER_REFERERS: List<Pair<String, String>> = listOf(
        "dogus.daioncdn.net/startv" to "https://www.startv.com.tr/",
        "dogus.daioncdn.net/ntv" to "https://www.ntv.com.tr/",
        "dogus.daioncdn.net/tlc" to "https://www.tlctv.com.tr/",
        "dogus.daioncdn.net/dmax" to "https://www.dmax.com.tr/",
        "dogus.daioncdn.net/kral" to "https://www.kralmuzik.com.tr/",
        "dogus.daioncdn.net" to "https://www.startv.com.tr/",
        "demiroren.daioncdn.net/kanald" to "https://www.kanald.com.tr/",
        "demiroren.daioncdn.net/cnnturk" to "https://www.cnnturk.com/",
        "demiroren.daioncdn.net/teve2" to "https://www.teve2.com.tr/",
        "demiroren.daioncdn.net" to "https://www.kanald.com.tr/",
        "ciner.daioncdn.net/showtv" to "https://www.showtv.com.tr/",
        "ciner.daioncdn.net/haberturk" to "https://www.haberturk.com/",
        "ciner.daioncdn.net/ht-spor" to "https://www.htspor.com/",
        "ciner.daioncdn.net/bloomberg" to "https://www.bloomberght.com/",
        "ciner.daioncdn.net" to "https://www.showtv.com.tr/",
        "tv8.daioncdn.net" to "https://www.tv8.com.tr/",
        "trt.daioncdn.net" to "https://www.trtizle.com/",
        "medya.trt.com.tr" to "https://www.trtizle.com/",
        "kanal7-live.daioncdn.net" to "https://www.kanal7.com/",
        "halktv-live.daioncdn.net" to "https://halktv.com.tr/",
        "beyaztv-live.daioncdn.net" to "https://www.beyaztv.com.tr/"
    )

    fun resolveDefaultHeaders(url: String, existingReferer: String?): Map<String, String> {
        val headers = LinkedHashMap<String, String>()
        val ref = existingReferer?.trim()?.takeIf { it.isNotBlank() } ?: matchBroadcasterReferer(url)
        if (!ref.isNullOrBlank()) {
            headers["Referer"] = ref
            extractOrigin(ref)?.let { headers["Origin"] = it }
        }
        return headers
    }

    private fun matchBroadcasterReferer(url: String): String? {
        val lower = url.lowercase(Locale.ROOT)
        return BROADCASTER_REFERERS.firstOrNull { (pattern, _) ->
            lower.contains(pattern)
        }?.second
    }

    private fun extractOrigin(referer: String): String? {
        return try {
            val uri = URI(referer)
            val scheme = uri.scheme ?: return null
            val host = uri.host ?: return null
            val port = uri.port
            if (port > 0 && port != 80 && port != 443) {
                "$scheme://$host:$port"
            } else {
                "$scheme://$host"
            }
        } catch (_: Exception) {
            null
        }
    }
}
