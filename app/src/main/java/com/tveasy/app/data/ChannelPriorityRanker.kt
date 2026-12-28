package com.tveasy.app.data

import java.util.Locale

/**
 * Assigns priority rank 1..25 for each country's primary popular channels so they appear
 * immediately at the top of the list without scrolling. Remaining channels get UNRANKED (1000)
 * and sort cleanly alphabetically afterwards.
 */
object ChannelPriorityRanker {

    const val UNRANKED = 1000

    private val IR_SAT_TOP: List<List<String>> = listOf(
        listOf("iraninternational", "iranintl"),
        listOf("persianacinema"),
        listOf("persianaseries"),
        listOf("persianasport", "persianafight"),
        listOf("persianairanian"),
        listOf("persianafamily"),
        listOf("persianacomedy"),
        listOf("persianaturkiye"),
        listOf("bbcpersian", "bbcfarsi"),
        listOf("voapersian", "voafarsi"),
        listOf("manoto"),
        listOf("gemtv", "gemseries", "gembollywood", "gemriver"),
        listOf("4utv"),
        listOf("avang"),
        listOf("pmc"),
        listOf("tapesh", "pbctapesh"),
        listOf("radiojavan", "rjtv"),
        listOf("afrafilm"),
        listOf("afraseries"),
        listOf("avaseries"),
        listOf("4music"),
        listOf("247box"),
        listOf("cafefilm"),
        listOf("persianajunior"),
        listOf("persianadocs", "persianavibe", "persianafolk", "persiananostalgia")
    )

    private val IR_TOP: List<List<String>> = listOf(
        listOf("irib1", "iribtv1", "tv1ir"),
        listOf("irib2", "iribtv2", "tv2ir"),
        listOf("irib3", "iribtv3", "tv3ir"),
        listOf("nasim", "iribnasim"),
        listOf("varzesh", "iribvarzesh"),
        listOf("namayesh", "iribnamayesh"),
        listOf("ifilmpersian", "ifilmfa", "ifilm"),
        listOf("mostanad", "iribmostanad"),
        listOf("irib4", "iribtv4", "tv4ir"),
        listOf("irib5", "iribtv5", "tehrantv"),
        listOf("pooya", "iribpooya", "nahal"),
        listOf("tamasha", "iribtamasha"),
        listOf("ofogh", "iribofogh"),
        listOf("irinn", "khabar"),
        listOf("salamat", "iribsalamat"),
        listOf("amoozesh", "amouzesh"),
        listOf("omid", "iribomid"),
        listOf("quran", "iribquran"),
        listOf("iribuhd", "faratar"),
        listOf("jamejam"),
        listOf("sahartv"),
        listOf("presstv"),
        listOf("farstv"),
        listOf("esfahan", "isfahan"),
        listOf("khorasan", "tabriz", "sahand", "abadan")
    )

    private val TR_TOP: List<List<String>> = listOf(
        listOf("trt1"),
        listOf("atv"),
        listOf("kanald"),
        listOf("showtv"),
        listOf("startv"),
        listOf("now", "foxturkiye", "foxtr"),
        listOf("tv8"),
        listOf("kanal7"),
        listOf("trtspor1", "trtspor"),
        listOf("trtsporyildiz", "trtspor2"),
        listOf("aspor"),
        listOf("htspor"),
        listOf("tivibuspor"),
        listOf("trthaber"),
        listOf("cnnturk"),
        listOf("ntv"),
        listOf("haberturk"),
        listOf("ahaber"),
        listOf("beyaztv"),
        listOf("tlc"),
        listOf("dmax"),
        listOf("tv85", "tv8bucuk"),
        listOf("a2tv"),
        listOf("trtbelgesel"),
        listOf("trtcocuk", "trt2", "teve2", "360", "24tv")
    )

    private val SPORTS_TOP: List<List<String>> = listOf(
        listOf("persianasport", "persianafight"),
        listOf("iribvarzesh", "varzesh"),
        listOf("irib3", "iribtv3"),
        listOf("trtspor1", "trtspor"),
        listOf("trtsporyildiz", "trtspor2"),
        listOf("aspor"),
        listOf("htspor"),
        listOf("tivibuspor"),
        listOf("beinsportsxtra", "beinsports", "bein"),
        listOf("cbssportsgolazo", "cbssports"),
        listOf("fifaplus", "fifa"),
        listOf("realmadridtv"),
        listOf("eurosport1", "eurosport"),
        listOf("eurosport2"),
        listOf("redbulltv", "redbull"),
        listOf("skysports"),
        listOf("espn"),
        listOf("dazn"),
        listOf("foxsports"),
        listOf("aliraqiasport"),
        listOf("sharjahsports"),
        listOf("ksasports"),
        listOf("fbtv"),
        listOf("tjktv")
    )

    private val US_TOP: List<List<String>> = listOf(
        listOf("cnn"), listOf("abc"), listOf("nbc"), listOf("cbs"), listOf("fox"),
        listOf("espn"), listOf("pbs"), listOf("bloomberg"), listOf("cnbc"), listOf("msnbc"),
        listOf("hbo"), listOf("discovery"), listOf("natgeo", "nationalgeographic"), listOf("cartoonnetwork"), listOf("mtv")
    )

    private val UK_TOP: List<List<String>> = listOf(
        listOf("bbcone", "bbc1"), listOf("bbctwo", "bbc2"), listOf("bbcnews"), listOf("itv1", "itv"),
        listOf("channel4"), listOf("channel5"), listOf("skynews"), listOf("skysports"),
        listOf("dave"), listOf("e4"), listOf("film4"), listOf("cbbc"), listOf("cbeebies")
    )

    private val DE_TOP: List<List<String>> = listOf(
        listOf("daserste", "ard"), listOf("zdf"), listOf("rtl"), listOf("prosieben", "pro7"),
        listOf("sat1"), listOf("vox"), listOf("kabel1"), listOf("ntv"), listOf("welt"),
        listOf("arte"), listOf("3sat"), listOf("sport1"), listOf("eurosport"), listOf("kika")
    )

    private val FR_TOP: List<List<String>> = listOf(
        listOf("tf1"), listOf("france2"), listOf("france3"), listOf("france5"), listOf("m6"),
        listOf("arte"), listOf("bfmtv"), listOf("cnews"), listOf("lci"), listOf("france24"),
        listOf("tv5monde"), listOf("canalplus", "canal"), listOf("lequipe")
    )

    private val AE_TOP: List<List<String>> = listOf(
        listOf("dubaitv"), listOf("abudhabitv"), listOf("mbc1"), listOf("mbc2"), listOf("mbc4"),
        listOf("mbcaction"), listOf("mbcdrama"), listOf("alarabiya"), listOf("skynewsarabia"),
        listOf("dubaisports"), listOf("adtv"), listOf("sharjah")
    )

    private val COUNTRY_MAP: Map<String, List<List<String>>> = mapOf(
        "IR_SAT" to IR_SAT_TOP,
        "IR" to IR_TOP,
        "TR" to TR_TOP,
        "SPORTS" to SPORTS_TOP,
        "US" to US_TOP,
        "UK" to UK_TOP,
        "DE" to DE_TOP,
        "FR" to FR_TOP,
        "AE" to AE_TOP
    )

    private val NON_ALNUM = Regex("""[^\p{L}\p{N}]+""")

    fun rank(countryCode: String, normalizedKey: String, displayName: String): Int {
        val list = COUNTRY_MAP[countryCode.uppercase(Locale.ROOT)] ?: return UNRANKED
        val keyClean = normalizedKey.lowercase(Locale.ROOT).replace(NON_ALNUM, "")
        val nameClean = displayName.lowercase(Locale.ROOT).replace(NON_ALNUM, "")

        for (i in list.indices) {
            val aliases = list[i]
            for (alias in aliases) {
                if (alias.length <= 3) {
                    if (keyClean == alias || nameClean == alias || nameClean.startsWith(alias)) {
                        // Avoid matching "now" inside "nowhere"
                        if (alias == "now" && nameClean != "now" && !nameClean.startsWith("nowtv")) continue
                        if (alias == "atv" && nameClean != "atv" && !nameClean.startsWith("atvtr") && !nameClean.startsWith("atvturk")) continue
                        if (alias == "ntv" && nameClean != "ntv" && !nameClean.startsWith("ntvtr")) continue
                        if (alias == "360" && nameClean != "360" && nameClean != "360tv") continue
                        return i + 1
                    }
                } else {
                    if (keyClean.startsWith(alias) || nameClean.startsWith(alias) || keyClean.contains(alias)) {
                        return i + 1
                    }
                }
            }
        }
        return UNRANKED
    }
}
