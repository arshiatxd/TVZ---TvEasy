package com.tveasy.app.data

import com.tveasy.app.model.RawM3uEntry
import java.util.Locale

object IranChannelClassifier {

    private val NATIONAL_URL_TOKENS = listOf(
        "telewebion.ir",
        "live.irib",
        "irib.ir",
        "185.9.2.18",
        "sedasima",
        "sima."
    )

    private val NATIONAL_NAME_OR_ID_TOKENS = listOf(
        "irib",
        "irinn",
        "ifilm",
        "nasim",
        "namayesh",
        "mostanad",
        "varzesh",
        "pooya",
        "nahal",
        "omid",
        "ofogh",
        "tamasha",
        "salamat",
        "amoozesh",
        "amouzesh",
        "quran",
        "tehran tv",
        "tehrantv",
        "khabar",
        "press tv",
        "presstv",
        "hispan tv",
        "hispantv",
        "alalam",
        "al-alam",
        "abadan",
        "aflak",
        "aftab",
        "alborz",
        "baran",
        "boushehr",
        "bushehr",
        "dena",
        "esfahan",
        "isfahan",
        "fars tv",
        "farstv",
        "golestan",
        "guilan",
        "hamedan",
        "hamadan",
        "ilam",
        "kerman",
        "kermanshah",
        "khalij",
        "khorasan",
        "khouzestan",
        "khuzestan",
        "kordestan",
        "lorestan",
        "mazandaran",
        "noor tv",
        "noortv",
        "qazvin",
        "qom",
        "sabalan",
        "sahand",
        "semnan",
        "shoma",
        "tabarestan",
        "yazd",
        "zagros",
        "zanjan",
        "sahartv",
        "sahar tv",
        "jamejam",
        "jam-e-jam",
        "sepehr"
    )

    fun isNationalIranChannel(entry: RawM3uEntry): Boolean {
        val urlLower = entry.url.lowercase(Locale.ROOT)
        if (NATIONAL_URL_TOKENS.any { urlLower.contains(it) }) return true

        val combined = "${entry.tvgId} ${entry.name}".lowercase(Locale.ROOT)
        return NATIONAL_NAME_OR_ID_TOKENS.any { combined.contains(it) }
    }
}
