package com.tveasy.app

import com.tveasy.app.data.ChannelAggregator
import com.tveasy.app.model.ChannelCategory
import com.tveasy.app.model.RawM3uEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChannelAggregatorTest {

    @Test
    fun groupsMultiServerDuplicatesAndPrioritizesNonGeoBlockedForIran() {
        val entries = listOf(
            RawM3uEntry(
                tvgId = "VarzeshTV.ir@SD",
                name = "IRIB Varzesh",
                groupTitle = "Sports",
                url = "https://ncdn.telewebion.ir/varzesh/live/playlist.m3u8",
                qualityHint = "1080P",
                geoBlockedHint = false,
                sourceName = "Free-TV"
            ),
            RawM3uEntry(
                tvgId = "VarzeshTV.ir@HD",
                name = "IRIB Varzesh (720p)",
                groupTitle = "Sports",
                url = "https://geo.example.com/varzesh.m3u8",
                qualityHint = "1080P",
                geoBlockedHint = true,
                sourceName = "iptv-org"
            ),
            RawM3uEntry(
                tvgId = "VarzeshTV.ir@SD",
                name = "IRIB Varzesh",
                groupTitle = "Sports",
                url = "https://mirror.global/varzesh.m3u8",
                qualityHint = "720P",
                geoBlockedHint = false,
                sourceName = "Starter"
            ),
            // Exact duplicate URL should be deduplicated
            RawM3uEntry(
                tvgId = "VarzeshTV.ir@SD",
                name = "IRIB Varzesh",
                groupTitle = "Sports",
                url = "https://mirror.global/varzesh.m3u8",
                qualityHint = "720P",
                geoBlockedHint = false,
                sourceName = "Duplicate"
            )
        )

        val channels = ChannelAggregator.aggregate(entries, countryCode = "IR")
        assertEquals(1, channels.size)
        val ch = channels[0]
        assertEquals(ChannelCategory.SPORTS, ch.category)
        assertEquals(3, ch.servers.size)
        // Non-geoblocked global mirror must precede telewebion.ir and geo-blocked server for Turkey IP
        assertEquals("https://mirror.global/varzesh.m3u8", ch.servers[0].url)
        assertEquals("https://ncdn.telewebion.ir/varzesh/live/playlist.m3u8", ch.servers[1].url)
        assertTrue(ch.servers[2].geoBlockedHint)
    }

    @Test
    fun remembersFavoriteAndServerMemoryIndex() {
        val entries = listOf(
            RawM3uEntry(tvgId = "TRT1.tr@HD", name = "TRT 1", url = "https://a.example/1.m3u8"),
            RawM3uEntry(tvgId = "TRT1.tr@SD", name = "TRT 1", url = "https://b.example/2.m3u8")
        )
        val id = "TR:${ChannelAggregator.normalizeKey("TRT1.tr@HD", "TRT 1")}"
        val channels = ChannelAggregator.aggregate(
            entries = entries,
            countryCode = "TR",
            favoriteIds = setOf(id),
            serverMemory = mapOf(id to 1)
        )
        assertTrue(channels[0].isFavorite)
        assertEquals(1, channels[0].lastWorkingServerIndex)
    }

    @Test
    fun mergesAcrossSourcesStrippingCountryTldAndAliases() {
        val trEntries = listOf(
            RawM3uEntry(tvgId = "TRT1.tr@HD", name = "TRT 1", url = "https://a.example/trt1.m3u8", sourceName = "iptv-org"),
            RawM3uEntry(tvgId = "", name = "TRT 1 (1080p)", url = "https://b.example/trt1.m3u8", sourceName = "streams"),
            RawM3uEntry(tvgId = "", name = "TRT 1 (Turkiye)", url = "https://c.example/trt1.m3u8", sourceName = "Free-TV")
        )
        val trChannels = ChannelAggregator.aggregate(trEntries, countryCode = "TR")
        assertEquals(1, trChannels.size)
        assertEquals(3, trChannels[0].servers.size)

        val irEntries = listOf(
            RawM3uEntry(tvgId = "IRIB1.ir@SD", name = "IRIB 1", url = "https://a.example/irib1.m3u8"),
            RawM3uEntry(tvgId = "", name = "IRIB TV1", url = "https://b.example/irib1.m3u8"),
            RawM3uEntry(tvgId = "VarzeshTV.ir@SD", name = "Varzesh TV", url = "https://a.example/v.m3u8"),
            RawM3uEntry(tvgId = "", name = "IRIB Varzesh", url = "https://b.example/v.m3u8")
        )
        val irChannels = ChannelAggregator.aggregate(irEntries, countryCode = "IR")
        assertEquals(2, irChannels.size)
        assertTrue(irChannels.all { it.servers.size == 2 })
    }

    @Test
    fun mergesPersianAliasesAndPrioritizesTurkishFilboxMirrors() {
        val faEntries = listOf(
            RawM3uEntry(tvgId = "IRIB1.ir@SD", name = "IRIB TV1", url = "https://a.example/1.m3u8"),
            RawM3uEntry(tvgId = "", name = "شبکه 1", url = "https://b.example/1.m3u8"),
            RawM3uEntry(tvgId = "VarzeshTV.ir@SD", name = "IRIB Varzesh", url = "https://a.example/v.m3u8"),
            RawM3uEntry(tvgId = "", name = "ورزش", url = "https://b.example/v.m3u8")
        )
        val faChannels = ChannelAggregator.aggregate(faEntries, countryCode = "IR")
        assertEquals(2, faChannels.size)
        assertTrue(faChannels.all { it.servers.size == 2 })

        val trEntries = listOf(
            RawM3uEntry(
                tvgId = "StarTV.tr",
                name = "Star TV",
                url = "https://dogus.daioncdn.net/startv/startv_720p.m3u8",
                qualityHint = "720P",
                sourceName = "Daion"
            ),
            RawM3uEntry(
                tvgId = "StarTV.tr",
                name = "Star TV",
                url = "https://raw.githubusercontent.com/yaskar661-lgtm/stream/refs/heads/main/filbox/startvhd.m3u8",
                qualityHint = "1080P",
                sourceName = "Filbox"
            )
        )
        val trChannels = ChannelAggregator.aggregate(trEntries, countryCode = "TR")
        assertEquals(1, trChannels.size)
        assertEquals(2, trChannels[0].servers.size)
        assertTrue(trChannels[0].servers[0].url.contains("filbox/"))
    }
}
