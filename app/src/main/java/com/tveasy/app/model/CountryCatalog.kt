package com.tveasy.app.model

import com.tveasy.app.R

data class CountrySource(
    val code: String,
    val nameRes: Int,
    val flagRes: Int,
    val playlistUrls: List<String>,
    val isPinnedDefault: Boolean = false
)

object CountryCatalog {
    const val CODE_FAVORITES = "FAV"
    const val CODE_RECENT = "RECENT"
    const val CODE_IR_SAT = "IR_SAT"
    const val CODE_IR = "IR"
    const val CODE_TR = "TR"
    const val CODE_SPORTS = "SPORTS"
    const val CODE_CUSTOM = "CUSTOM"

    val pinnedDefaults: List<CountrySource> = listOf(
        CountrySource(
            code = "IR_SAT",
            nameRes = R.string.country_ir_sat,
            flagRes = R.drawable.ic_flag_ir,
            playlistUrls = listOf(
                "https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran-all-streams.m3u",
                "https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran.m3u",
                "https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran-compat.m3u",
                "https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/persiana.m3u",
                "https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/persian_all.m3u",
                "https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/stable.m3u",
                "https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/all.m3u",
                "https://iptv-org.github.io/iptv/languages/fas.m3u",
                "https://iptv-org.github.io/iptv/countries/ir.m3u",
                "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ir.m3u",
                "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/fr.m3u"
            ),
            isPinnedDefault = true
        ),
        CountrySource(
            code = "IR",
            nameRes = R.string.country_ir,
            flagRes = R.drawable.ic_flag_ir,
            playlistUrls = listOf(
                "https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran-all-streams.m3u",
                "https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran.m3u",
                "https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran-compat.m3u",
                "https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/irib.m3u",
                "https://raw.githubusercontent.com/Samhouston010/persiana-tv-epg/main/stable.m3u",
                "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_iran.m3u8",
                "https://iptv-org.github.io/iptv/countries/ir.m3u",
                "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ir.m3u",
                "https://iptv-org.github.io/iptv/languages/fas.m3u"
            ),
            isPinnedDefault = true
        ),
        CountrySource(
            code = "TR",
            nameRes = R.string.country_tr,
            flagRes = R.drawable.ic_flag_tr,
            playlistUrls = listOf(
                "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_turkey.m3u8",
                "https://raw.githubusercontent.com/merihfiliz/m3u-tv-list/main/tr-tv.m3u",
                "https://raw.githubusercontent.com/alpayaydemir-ui/tv-kanal-listesi/main/turkiye-ucretsiz.m3u",
                "https://raw.githubusercontent.com/McRizzz/German-Turkish-iptv-playlist/main/german-turkish-channels.m3u",
                "https://iptv-org.github.io/iptv/countries/tr.m3u",
                "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/tr.m3u",
                "https://iptv-org.github.io/iptv/languages/tur.m3u"
            ),
            isPinnedDefault = true
        ),
        CountrySource(
            code = "SPORTS",
            nameRes = R.string.country_sports,
            flagRes = R.drawable.ic_flag_sports,
            playlistUrls = listOf(
                "https://iptv-org.github.io/iptv/categories/sports.m3u",
                "https://raw.githubusercontent.com/shayanline/iptv-iran/main/playlists/iran-all-streams.m3u",
                "https://raw.githubusercontent.com/merihfiliz/m3u-tv-list/main/tr-tv.m3u",
                "https://raw.githubusercontent.com/alpayaydemir-ui/tv-kanal-listesi/main/turkiye-ucretsiz.m3u",
                "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8",
                "https://iptv-org.github.io/iptv/countries/tr.m3u",
                "https://iptv-org.github.io/iptv/countries/ir.m3u"
            ),
            isPinnedDefault = true
        ),
        CountrySource(
            code = "US",
            nameRes = R.string.country_us,
            flagRes = R.drawable.ic_flag_us,
            playlistUrls = listOf(
                "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_usa.m3u8",
                "https://iptv-org.github.io/iptv/countries/us.m3u",
                "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/us.m3u"
            ),
            isPinnedDefault = true
        ),
        CountrySource(
            code = "UK",
            nameRes = R.string.country_uk,
            flagRes = R.drawable.ic_flag_uk,
            playlistUrls = listOf(
                "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_uk.m3u8",
                "https://iptv-org.github.io/iptv/countries/uk.m3u",
                "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/uk.m3u"
            ),
            isPinnedDefault = true
        ),
        CountrySource(
            code = "DE",
            nameRes = R.string.country_de,
            flagRes = R.drawable.ic_flag_de,
            playlistUrls = listOf(
                "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_germany.m3u8",
                "https://raw.githubusercontent.com/McRizzz/German-Turkish-iptv-playlist/main/german-turkish-channels.m3u",
                "https://iptv-org.github.io/iptv/countries/de.m3u",
                "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/de.m3u"
            ),
            isPinnedDefault = true
        ),
        CountrySource(
            code = "FR",
            nameRes = R.string.country_fr,
            flagRes = R.drawable.ic_flag_fr,
            playlistUrls = listOf(
                "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_france.m3u8",
                "https://iptv-org.github.io/iptv/countries/fr.m3u",
                "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/fr.m3u"
            ),
            isPinnedDefault = true
        ),
        CountrySource(
            code = "AE",
            nameRes = R.string.country_ae,
            flagRes = R.drawable.ic_flag_ae,
            playlistUrls = listOf(
                "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_united_arab_emirates.m3u8",
                "https://iptv-org.github.io/iptv/countries/ae.m3u",
                "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ae.m3u"
            ),
            isPinnedDefault = true
        )
    )

    val optionalCountries: List<CountrySource> = listOf(
        CountrySource("ES", R.string.country_es, R.drawable.ic_flag_es, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_spain.m3u8", "https://iptv-org.github.io/iptv/countries/es.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/es.m3u")),
        CountrySource("IT", R.string.country_it, R.drawable.ic_flag_it, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_italy.m3u8", "https://iptv-org.github.io/iptv/countries/it.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/it.m3u")),
        CountrySource("RU", R.string.country_ru, R.drawable.ic_flag_ru, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_russia.m3u8", "https://iptv-org.github.io/iptv/countries/ru.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ru.m3u")),
        CountrySource("NL", R.string.country_nl, R.drawable.ic_flag_nl, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_netherlands.m3u8", "https://iptv-org.github.io/iptv/countries/nl.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/nl.m3u")),
        CountrySource("CA", R.string.country_ca, R.drawable.ic_flag_ca, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_canada.m3u8", "https://iptv-org.github.io/iptv/countries/ca.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ca.m3u")),
        CountrySource("AU", R.string.country_au, R.drawable.ic_flag_au, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_australia.m3u8", "https://iptv-org.github.io/iptv/countries/au.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/au.m3u")),
        CountrySource("BR", R.string.country_br, R.drawable.ic_flag_br, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_brazil.m3u8", "https://iptv-org.github.io/iptv/countries/br.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/br.m3u")),
        CountrySource("AR", R.string.country_ar, R.drawable.ic_flag_ar, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_argentina.m3u8", "https://iptv-org.github.io/iptv/countries/ar.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ar.m3u")),
        CountrySource("IN", R.string.country_in, R.drawable.ic_flag_in, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_india.m3u8", "https://iptv-org.github.io/iptv/countries/in.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/in.m3u")),
        CountrySource("JP", R.string.country_jp, R.drawable.ic_flag_jp, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_japan.m3u8", "https://iptv-org.github.io/iptv/countries/jp.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/jp.m3u")),
        CountrySource("KR", R.string.country_kr, R.drawable.ic_flag_kr, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_korea.m3u8", "https://iptv-org.github.io/iptv/countries/kr.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/kr.m3u")),
        CountrySource("SA", R.string.country_sa, R.drawable.ic_flag_sa, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_saudi_arabia.m3u8", "https://iptv-org.github.io/iptv/countries/sa.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/sa.m3u")),
        CountrySource("IQ", R.string.country_iq, R.drawable.ic_flag_iq, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_iraq.m3u8", "https://iptv-org.github.io/iptv/countries/iq.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/iq.m3u")),
        CountrySource("AF", R.string.country_af, R.drawable.ic_flag_af, listOf("https://iptv-org.github.io/iptv/countries/af.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/af.m3u")),
        CountrySource("AZ", R.string.country_az, R.drawable.ic_flag_az, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_azerbaijan.m3u8", "https://iptv-org.github.io/iptv/countries/az.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/az.m3u")),
        CountrySource("SE", R.string.country_se, R.drawable.ic_flag_se, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_sweden.m3u8", "https://iptv-org.github.io/iptv/countries/se.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/se.m3u")),
        CountrySource("CH", R.string.country_ch, R.drawable.ic_flag_ch, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_switzerland.m3u8", "https://iptv-org.github.io/iptv/countries/ch.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ch.m3u")),
        CountrySource("PL", R.string.country_pl, R.drawable.ic_flag_pl, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_poland.m3u8", "https://iptv-org.github.io/iptv/countries/pl.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/pl.m3u")),
        CountrySource("GR", R.string.country_gr, R.drawable.ic_flag_gr, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_greece.m3u8", "https://iptv-org.github.io/iptv/countries/gr.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/gr.m3u")),
        CountrySource("PT", R.string.country_pt, R.drawable.ic_flag_pt, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_portugal.m3u8", "https://iptv-org.github.io/iptv/countries/pt.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/pt.m3u")),
        CountrySource("EG", R.string.country_eg, R.drawable.ic_flag_globe, listOf("https://iptv-org.github.io/iptv/countries/eg.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/eg.m3u")),
        CountrySource("PK", R.string.country_pk, R.drawable.ic_flag_globe, listOf("https://iptv-org.github.io/iptv/countries/pk.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/pk.m3u")),
        CountrySource("MX", R.string.country_mx, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_mexico.m3u8", "https://iptv-org.github.io/iptv/countries/mx.m3u")),
        CountrySource("CN", R.string.country_cn, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_china.m3u8", "https://iptv-org.github.io/iptv/countries/cn.m3u")),
        CountrySource("NO", R.string.country_no, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_norway.m3u8", "https://iptv-org.github.io/iptv/countries/no.m3u")),
        CountrySource("FI", R.string.country_fi, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_finland.m3u8", "https://iptv-org.github.io/iptv/countries/fi.m3u")),
        CountrySource("AT", R.string.country_at, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_austria.m3u8", "https://iptv-org.github.io/iptv/countries/at.m3u")),
        CountrySource("BE", R.string.country_be, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_belgium.m3u8", "https://iptv-org.github.io/iptv/countries/be.m3u")),
        CountrySource("DK", R.string.country_dk, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_denmark.m3u8", "https://iptv-org.github.io/iptv/countries/dk.m3u")),
        CountrySource("IE", R.string.country_ie, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_ireland.m3u8", "https://iptv-org.github.io/iptv/countries/ie.m3u")),
        CountrySource("NZ", R.string.country_nz, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_new_zealand.m3u8", "https://iptv-org.github.io/iptv/countries/nz.m3u")),
        CountrySource("ZA", R.string.country_za, R.drawable.ic_flag_globe, listOf("https://iptv-org.github.io/iptv/countries/za.m3u", "https://raw.githubusercontent.com/iptv-org/iptv/master/streams/za.m3u")),
        CountrySource("UA", R.string.country_ua, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_ukraine.m3u8", "https://iptv-org.github.io/iptv/countries/ua.m3u")),
        CountrySource("RO", R.string.country_ro, R.drawable.ic_flag_globe, listOf("https://raw.githubusercontent.com/Free-TV/IPTV/master/playlists/playlist_romania.m3u8", "https://iptv-org.github.io/iptv/countries/ro.m3u"))
    )

    val allCountries: List<CountrySource> = pinnedDefaults + optionalCountries

    private val byCode: Map<String, CountrySource> = allCountries.associateBy { it.code.uppercase() }

    fun findByCode(code: String?): CountrySource? {
        if (code.isNullOrBlank()) return null
        return byCode[code.uppercase()]
    }

    fun flagResFor(code: String?): Int {
        return findByCode(code)?.flagRes ?: R.drawable.ic_flag_globe
    }
}
