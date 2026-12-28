package com.tveasy.app

import com.tveasy.app.data.M3uParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class M3uParserTest {

    @Test
    fun parsesStandardAttrsVlcOptsAndPipeHeaders() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="TRTSpor.tr@SD" tvg-logo="https://img/trt.png" group-title="Sports",TRT Spor (1080p) [Geo-blocked]
            #EXTVLCOPT:http-user-agent=CustomUA/1.0
            #EXTVLCOPT:http-referrer=https://www.trtspor.com.tr/
            https://tv-trtspor1.medya.trt.com.tr/master.m3u8

            #EXTINF:-1 tvg-id="IranInt.uk@SD" tvg-logo="" group-title="News",Iran International (720p)
            https://example.com/iran.m3u8|Referer=https://iranintl.com/&User-Agent=PipeUA%2F2.0

            #EXTINF:-1,Ignored Non HTTP
            rtmp://legacy.server/live/stream
        """.trimIndent()

        val entries = M3uParser.parse(m3u, sourceName = "iptv-org")
        assertEquals(2, entries.size)

        val first = entries[0]
        assertEquals("TRTSpor.tr@SD", first.tvgId)
        assertEquals("TRT Spor", first.name)
        assertEquals("1080P", first.qualityHint)
        assertTrue(first.geoBlockedHint)
        assertEquals("CustomUA/1.0", first.userAgent)
        assertEquals("https://www.trtspor.com.tr/", first.referer)

        val second = entries[1]
        assertEquals("https://example.com/iran.m3u8", second.url)
        assertEquals("https://iranintl.com/", second.referer)
        assertEquals("PipeUA/2.0", second.userAgent)
        assertEquals("720P", second.qualityHint)
    }

    @Test
    fun handlesCommaInsideQuotedAttributes() {
        val m3u = """
            #EXTM3U
            #EXTINF:-1 tvg-id="Test.ir" group-title="News, Sports" tvg-name="Alpha, Beta",My Clean Channel (720p)
            https://cdn.example.com/live.m3u8
        """.trimIndent()

        val entries = M3uParser.parse(m3u)
        assertEquals(1, entries.size)
        assertEquals("My Clean Channel", entries[0].name)
        assertEquals("News, Sports", entries[0].groupTitle)
    }
}
