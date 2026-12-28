package com.tveasy.app.ui.player

/**
 * Pure Kotlin builder for LibVLC initialization and per-media options.
 * Keeps option construction unit-testable and safe against header injection.
 */
object VlcOptionsBuilder {

    fun buildLibVlcOptions(useOpenSlEs: Boolean, lowRam: Boolean): ArrayList<String> {
        val options = ArrayList<String>(12)
        options.add(if (useOpenSlEs) "--aout=opensles" else "--aout=android_audiotrack")
        // Force 2-channel stereo output for built-in TV speakers (e.g. MStar MSD6A358 / CV358H)
        options.add("--stereo-mode=1")
        // Hardware video decode keeps Cortex-A35 CPU usage low while audio runs via OpenSL ES
        options.add("--avcodec-hw=any")
        options.add("--drop-late-frames")
        options.add("--skip-frames")
        options.add("--http-reconnect")
        if (lowRam) {
            options.add("--avcodec-fast")
            options.add("--avcodec-skiploopfilter=2")
            options.add("--network-caching=2500")
            options.add("--live-caching=2500")
            options.add("--file-caching=2000")
        } else {
            options.add("--network-caching=1800")
            options.add("--live-caching=1800")
            options.add("--file-caching=1500")
        }
        return options
    }

    fun buildMediaOptions(
        userAgent: String,
        referer: String?,
        cookie: String?
    ): List<String> {
        val options = ArrayList<String>(3)
        val cleanUa = sanitizeOptionValue(userAgent)
        if (cleanUa.isNotEmpty()) {
            options.add(":http-user-agent=$cleanUa")
        }
        val cleanRef = referer?.let { sanitizeOptionValue(it) }.orEmpty()
        if (cleanRef.isNotEmpty()) {
            options.add(":http-referrer=$cleanRef")
        }
        // LibVLC's HTTP module does not expose a generic Cookie header option in 3.6.x;
        // retain parameter in signature so callers pass cookies uniformly.
        @Suppress("UNUSED_VARIABLE")
        val unusedCookie = cookie
        return options
    }

    private fun sanitizeOptionValue(raw: String): String {
        return raw.replace("\r", "").replace("\n", "").trim()
    }
}
