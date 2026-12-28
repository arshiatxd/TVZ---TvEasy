package com.tveasy.app

import com.tveasy.app.ui.web.StreamSniffer
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamSnifferTest {

    @Test
    fun detectsHlsDashAndMp4Streams() {
        assertTrue(StreamSniffer.isStreamUrl("https://cdn.example.com/live/master.m3u8?token=abc"))
        assertTrue(StreamSniffer.isStreamUrl("https://edge.example.com/manifest.mpd"))
        assertTrue(StreamSniffer.isStreamUrl("https://vod.example.com/movie/1080p.mp4"))
        assertTrue(StreamSniffer.isStreamUrl("https://stream.example.com/hls/channel1"))
        assertTrue(StreamSniffer.isStreamUrl("https://cdn.vidora.example/hls/abc/master.txt?token=1"))
        assertFalse(StreamSniffer.isStreamUrl("https://example.com/docs/master.txt"))
    }

    @Test
    fun rejectsStaticAssetsSegmentsAndAds() {
        assertFalse(StreamSniffer.isStreamUrl("https://cdn.example.com/live/segment001.ts"))
        assertFalse(StreamSniffer.isStreamUrl("https://cdn.example.com/poster.jpg"))
        assertFalse(StreamSniffer.isStreamUrl("https://cdn.example.com/app.js"))
        assertFalse(StreamSniffer.isStreamUrl("https://popads.net/stream.m3u8"))
    }

    @Test
    fun detectsStreamMimeTypesAndRejectsNonMedia() {
        assertTrue(StreamSniffer.isStreamMimeType("application/vnd.apple.mpegurl"))
        assertTrue(StreamSniffer.isStreamMimeType("application/x-mpegURL; charset=utf-8"))
        assertTrue(StreamSniffer.isStreamMimeType("application/dash+xml"))
        assertTrue(StreamSniffer.isStreamMimeType("video/mp4"))
        assertFalse(StreamSniffer.isStreamMimeType("text/html; charset=utf-8"))
        assertFalse(StreamSniffer.isStreamMimeType("application/javascript"))
        assertFalse(StreamSniffer.isStreamMimeType("image/png"))
        assertFalse(StreamSniffer.isStreamMimeType(null))
    }
}
