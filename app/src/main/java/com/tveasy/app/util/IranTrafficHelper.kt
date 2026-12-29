package com.tveasy.app.util

import java.net.URI
import java.util.Locale

object IranTrafficHelper {

    private val HALF_PRICE_HOST_SUFFIXES = listOf(
        ".ir",
        "telewebion.com",
        "telewebion.ir",
        "aparat.com",
        "filimo.com",
        "namava.ir",
        "irib.ir",
        "movieland.af",
        "arvanvod.ir",
        "arvancloud.ir",
        "arvanlive.ir",
        "lenz.ir",
        "rubika.ir",
        "tva.ir",
        "abrha.ir",
        "shatel.ir",
        "asiatech.ir"
    )

    private val IRAN_IP_PREFIXES = listOf(
        "185.9.2.",
        "185.105.",
        "185.110.",
        "185.143.",
        "185.55.",
        "185.206.",
        "5.144.",
        "5.160.",
        "5.202.",
        "37.152.",
        "37.32.",
        "79.127.",
        "91.98.",
        "94.182.",
        "194.5.",
        "217.218.",
        "217.219."
    )

    fun isHalfPriceUrl(url: String?, label: String? = null): Boolean {
        val raw = url.orEmpty().trim()
        val labelLower = label.orEmpty().lowercase(Locale.ROOT)
        if (labelLower.contains("iran server") || labelLower.contains("سرور ایران") || labelLower.contains("نیم‌بها") || labelLower.contains("نیم بها")) {
            return true
        }
        if (raw.isBlank()) return false
        val host = extractHost(raw)
        if (host.isBlank()) return false
        if (host.contains("sima.")) return true
        if (HALF_PRICE_HOST_SUFFIXES.any { suffix ->
                if (suffix.startsWith(".")) host.endsWith(suffix)
                else host == suffix || host.endsWith(".$suffix")
            }
        ) {
            return true
        }
        return IRAN_IP_PREFIXES.any { host.startsWith(it) }
    }

    private fun extractHost(url: String): String {
        return try {
            URI(url).host.orEmpty().lowercase(Locale.ROOT).removePrefix("www.")
        } catch (_: Throwable) {
            url.substringAfter("://", "")
                .substringBefore('/')
                .substringBefore(':')
                .lowercase(Locale.ROOT)
                .removePrefix("www.")
        }
    }
}
