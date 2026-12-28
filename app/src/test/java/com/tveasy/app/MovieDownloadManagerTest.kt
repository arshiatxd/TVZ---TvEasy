package com.tveasy.app

import com.tveasy.app.data.MovieDownloadManager
import com.tveasy.app.ui.web.StreamSniffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieDownloadManagerTest {

    @Test
    fun sanitizesFileNamesAndAvoidsDoubleExtensions() {
        assertEquals("Interstellar 2014.mp4", MovieDownloadManager.sanitizeFileName("Interstellar: 2014?.mp4", "mp4"))
        assertEquals("Breaking Bad S1 E1.ts", MovieDownloadManager.sanitizeFileName("Breaking/Bad*S1|E1", ".TS"))
        val fallback = MovieDownloadManager.sanitizeFileName("///:::***", "mkv")
        assertTrue(fallback.startsWith("TvEasy_Video_"))
        assertTrue(fallback.endsWith(".mkv"))
    }

    @Test
    fun guessesExtensionsFromDispositionUrlAndMime() {
        assertEquals(
            "mkv",
            MovieDownloadManager.guessExtension(
                "https://cdn.example.com/download?id=42",
                "application/octet-stream",
                "attachment; filename=\"Inception.2010.mkv\""
            )
        )
        assertEquals(
            "webm",
            MovieDownloadManager.guessExtension("https://cdn.example.com/video/clip.webm?token=abc", null, null)
        )
        assertEquals(
            "ts",
            MovieDownloadManager.guessExtension("https://cdn.example.com/hls/master.m3u8", "application/vnd.apple.mpegurl", null)
        )
        assertEquals(
            "mp4",
            MovieDownloadManager.guessExtension("https://cdn.example.com/stream", "video/mp4; codecs=avc1", null)
        )
    }

    @Test
    fun parsesHlsMasterAndSelectsHighestBandwidthVariant() {
        val master = """
            #EXTM3U
            #EXT-X-STREAM-INF:BANDWIDTH=800000,RESOLUTION=640x360
            360p/index.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=3500000,RESOLUTION=1920x1080
            1080p/index.m3u8
            #EXT-X-STREAM-INF:BANDWIDTH=1800000,RESOLUTION=1280x720
            720p/index.m3u8
        """.trimIndent()
        val best = MovieDownloadManager.parseHlsMasterBestVariant(master, "https://cdn.example.com/vod/master.m3u8")
        assertEquals("https://cdn.example.com/vod/1080p/index.m3u8", best)
    }

    @Test
    fun parsesHlsMediaSegmentsWithAesKeyAndRelativeUrls() {
        val media = """
            #EXTM3U
            #EXT-X-VERSION:3
            #EXT-X-MEDIA-SEQUENCE:10
            #EXT-X-KEY:METHOD=AES-128,URI="keys/enc.key",IV=0x0000000000000000000000000000000A
            #EXTINF:6.0,
            seg_10.ts
            #EXTINF:6.0,
            seg_11.ts
            #EXT-X-KEY:METHOD=NONE
            #EXTINF:6.0,
            https://other.cdn.test/seg_12.ts
            #EXT-X-ENDLIST
        """.trimIndent()
        val parsed = MovieDownloadManager.parseHlsMediaSegments(media, "https://cdn.example.com/vod/1080p/index.m3u8")
        assertEquals(10L, parsed.mediaSequence)
        assertEquals(3, parsed.segments.size)
        assertEquals("https://cdn.example.com/vod/1080p/seg_10.ts", parsed.segments[0].url)
        assertEquals("https://cdn.example.com/vod/1080p/keys/enc.key", parsed.segments[0].keyUri)
        assertEquals("0000000000000000000000000000000A", parsed.segments[0].keyIvHex)
        assertEquals(11L, parsed.segments[1].sequence)
        assertNotNull(parsed.segments[1].keyUri)
        assertEquals("https://other.cdn.test/seg_12.ts", parsed.segments[2].url)
        assertEquals(null, parsed.segments[2].keyUri)
    }

    @Test
    fun snifferDetectsHlsAndExtendedVideoFormats() {
        assertTrue(StreamSniffer.isHlsUrl("https://cdn.example.com/live/master.m3u8?token=1"))
        assertFalse(StreamSniffer.isHlsUrl("https://cdn.example.com/movie.mp4"))
        assertTrue(StreamSniffer.isStreamUrl("https://cdn.example.com/movie.mkv"))
        assertTrue(StreamSniffer.isStreamUrl("https://cdn.example.com/clip.webm"))
        assertTrue(StreamSniffer.isStreamMimeType("video/x-matroska"))
        assertTrue(StreamSniffer.isStreamMimeType("video/webm"))
    }
}
