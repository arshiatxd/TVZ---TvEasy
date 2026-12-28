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
}
