package com.tveasy.app.ui.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VlcOptionsBuilderTest {

    @Test
    fun openSlEsFlagAndStereoModeAreSetForLegacyTv() {
        val opts = VlcOptionsBuilder.buildLibVlcOptions(useOpenSlEs = true, lowRam = true)
        assertTrue(opts.contains("--aout=opensles"))
        assertFalse(opts.contains("--aout=android_audiotrack"))
        assertTrue(opts.contains("--stereo-mode=1"))
        assertTrue(opts.contains("--avcodec-hw=any"))
        assertTrue(opts.contains("--avcodec-fast"))
        assertTrue(opts.contains("--avcodec-skiploopfilter=2"))
        assertTrue(opts.contains("--network-caching=2500"))
        assertTrue(opts.contains("--live-caching=2500"))
    }

    @Test
    fun audioTrackFlagAndStandardCachingWorkForNonLowRam() {
        val opts = VlcOptionsBuilder.buildLibVlcOptions(useOpenSlEs = false, lowRam = false)
        assertTrue(opts.contains("--aout=android_audiotrack"))
        assertFalse(opts.contains("--aout=opensles"))
        assertFalse(opts.contains("--avcodec-fast"))
        assertTrue(opts.contains("--network-caching=1800"))
        assertTrue(opts.contains("--live-caching=1800"))
    }

    @Test
    fun mediaOptionsSanitizeNewlinesAndSkipBlankReferer() {
        val withRef = VlcOptionsBuilder.buildMediaOptions(
            userAgent = "Mozilla/5.0\r\nInjected",
            referer = "https://example.com/embed\n",
            cookie = "sid=123"
        )
        assertEquals(
            listOf(
                ":http-user-agent=Mozilla/5.0Injected",
                ":http-referrer=https://example.com/embed"
            ),
            withRef
        )

        val noRef = VlcOptionsBuilder.buildMediaOptions(
            userAgent = "CustomUA",
            referer = "   ",
            cookie = null
        )
        assertEquals(listOf(":http-user-agent=CustomUA"), noRef)
    }
}
