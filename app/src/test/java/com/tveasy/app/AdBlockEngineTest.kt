package com.tveasy.app

import com.tveasy.app.ui.web.AdBlockEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdBlockEngineTest {

    @Test
    fun blocksAdPopupsAndStreamerAdDomains() {
        assertTrue(AdBlockEngine.shouldBlock("https://sub.popads.net/pop.js"))
        assertTrue(AdBlockEngine.shouldBlock("https://cdn.adsterra.com/banner"))
        assertTrue(AdBlockEngine.shouldBlock("https://wpnxiswpuyrfn.icu/d3.php"))
        assertTrue(AdBlockEngine.shouldBlock("https://vbcojhroxkoaf.online/script/ut.js"))
        assertTrue(AdBlockEngine.shouldBlock("intent://spam.app/launch"))
        assertTrue(AdBlockEngine.shouldBlock("https://example.com/popunder/init.js"))
    }

    @Test
    fun allowsTrustedPortalsEmbedsAndVideoCdns() {
        assertFalse(AdBlockEngine.shouldBlock("https://sweetfox.st/"))
        assertFalse(AdBlockEngine.shouldBlock("https://ppv.st/live/football"))
        assertFalse(AdBlockEngine.shouldBlock("https://api.ppv.st/api/streams"))
        assertFalse(AdBlockEngine.shouldBlock("https://streamer.st/embed/ars-che"))
        assertFalse(AdBlockEngine.shouldBlock("https://player.vidqueen.st/embed/123"))
        assertFalse(AdBlockEngine.shouldBlock("https://image.tmdb.org/t/p/w342/abc.jpg"))
        assertFalse(AdBlockEngine.shouldBlock("https://cdn.videohost.example/hls/master.m3u8"))
        assertFalse(AdBlockEngine.shouldBlock("https://cdn.jsdelivr.net/npm/hls.js"))
        assertTrue(AdBlockEngine.isDohBridgeTarget("streamer.st"))
        assertFalse(AdBlockEngine.isDohBridgeTarget("popads.net"))
    }
}
