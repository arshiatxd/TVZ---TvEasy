package com.tveasy.app

import com.tveasy.app.data.ChannelAggregator
import com.tveasy.app.model.ServerStream
import com.tveasy.app.util.IranTrafficHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IranTrafficHelperTest {

    @Test
    fun detectsHalfPriceDomainsAndLabels() {
        assertTrue(IranTrafficHelper.isHalfPriceUrl("https://cdn1.movieland.af/hls/master.m3u8"))
        assertTrue(IranTrafficHelper.isHalfPriceUrl("https://ncdn.telewebion.ir/tv3/live/playlist.m3u8"))
        assertTrue(IranTrafficHelper.isHalfPriceUrl("https://example.ir/stream.m3u8"))
        assertTrue(IranTrafficHelper.isHalfPriceUrl("https://other.example/live.m3u8", "Iran Server"))
        assertTrue(IranTrafficHelper.isHalfPriceUrl("https://other.example/live.m3u8", "سرور ایران نیم‌بها"))
        assertFalse(IranTrafficHelper.isHalfPriceUrl("https://medya.trt.com.tr/master.m3u8"))
        assertFalse(IranTrafficHelper.isHalfPriceUrl("https://sweetfox.st/tmdb/trending"))
    }

    @Test
    fun preferIranHalfPriceSortsDomesticServerFirst() {
        val foreign = ServerStream(url = "https://global.cdn.example/live.m3u8", label = "Global", qualityHint = "1080p")
        val domestic = ServerStream(url = "https://ncdn.telewebion.ir/live/playlist.m3u8", label = "Telewebion", qualityHint = "720p", geoBlockedHint = true)

        val defaultOrder = ChannelAggregator.sortServersForTurkeyIp(listOf(domestic, foreign), "IR", preferIranHalfPrice = false)
        assertEquals(foreign.url, defaultOrder.first().url)

        val iranOrder = ChannelAggregator.sortServersForTurkeyIp(listOf(foreign, domestic), "IR", preferIranHalfPrice = true)
        assertEquals(domestic.url, iranOrder.first().url)
    }
}
