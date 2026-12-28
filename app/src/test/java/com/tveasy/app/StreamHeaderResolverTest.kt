package com.tveasy.app

import com.tveasy.app.network.StreamHeaderResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamHeaderResolverTest {

    @Test
    fun resolvesOfficialTurkishBroadcasterRefererAndOrigin() {
        val star = StreamHeaderResolver.resolveDefaultHeaders(
            "https://dogus.daioncdn.net/startv/startv.m3u8?app=startv_web",
            existingReferer = null
        )
        assertEquals("https://www.startv.com.tr/", star["Referer"])
        assertEquals("https://www.startv.com.tr", star["Origin"])

        val kanalD = StreamHeaderResolver.resolveDefaultHeaders(
            "https://demiroren.daioncdn.net/kanald/kanald.m3u8?app=kanald_web&ce=3",
            existingReferer = null
        )
        assertEquals("https://www.kanald.com.tr/", kanalD["Referer"])

        val showTv = StreamHeaderResolver.resolveDefaultHeaders(
            "https://ciner.daioncdn.net/showtv/showtv.m3u8?app=showtv_web",
            existingReferer = null
        )
        assertEquals("https://www.showtv.com.tr/", showTv["Referer"])

        val tv8 = StreamHeaderResolver.resolveDefaultHeaders(
            "https://tv8.daioncdn.net/tv8/tv8.m3u8?app=tv8_web",
            existingReferer = null
        )
        assertEquals("https://www.tv8.com.tr/", tv8["Referer"])

        val trt = StreamHeaderResolver.resolveDefaultHeaders(
            "https://tv-trt1.medya.trt.com.tr/master.m3u8",
            existingReferer = null
        )
        assertEquals("https://www.trtizle.com/", trt["Referer"])
    }

    @Test
    fun preservesExplicitCustomRefererAndSkipsUnknownHost() {
        val custom = StreamHeaderResolver.resolveDefaultHeaders(
            "https://dogus.daioncdn.net/startv/startv.m3u8",
            existingReferer = "https://custom.example/watch"
        )
        assertEquals("https://custom.example/watch", custom["Referer"])
        assertEquals("https://custom.example", custom["Origin"])

        val unknown = StreamHeaderResolver.resolveDefaultHeaders(
            "https://cdn.unrelated.example/live.m3u8",
            existingReferer = null
        )
        assertTrue(unknown.isEmpty())
    }
}
