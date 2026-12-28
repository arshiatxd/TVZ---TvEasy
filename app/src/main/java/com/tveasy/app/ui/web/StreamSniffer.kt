package com.tveasy.app.ui.web

import java.util.Locale

data class SniffedStream(
    val url: String,
    val referer: String?,
    val userAgent: String?,
    val cookie: String?
)

object StreamSniffer {

    private val IGNORED_EXTENSIONS = listOf(
        ".png", ".jpg", ".jpeg", ".webp", ".gif", ".svg", ".ico",
        ".css", ".js", ".woff", ".woff2", ".ttf", ".json", ".xml", ".vtt", ".srt", ".ts"
    )

    private val STREAM_PATTERNS = listOf(
        ".m3u8",
        ".mpd",
        ".mp4",
        "/hls/",
        "master.m3u8",
        "index.m3u8",
        "playlist.m3u8"
    )

    private val EMBED_CDN_HINTS = listOf(
        "/hls", "/stream", "/video", "/media", "/vod", "/cdn",
        "vsembed", "vidora", "vidrift", "vidcine", "vidqueen", "streamer.st"
    )

    fun isStreamUrl(url: String): Boolean {
        if (url.isBlank()) return false
        val lower = url.lowercase(Locale.ROOT)
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false
        if (AdBlockEngine.shouldBlock(lower)) return false

        val pathOnly = lower.substringBefore('?').substringBefore('#')
        if (IGNORED_EXTENSIONS.any { pathOnly.endsWith(it) }) return false

        // Ignore tiny tracking/preview videos commonly used by ad networks
        if (lower.contains("favicon") || lower.contains("sprite") || lower.contains("thumb") || lower.contains("analytics")) {
            return false
        }

        // Common obfuscated HLS master playlist served as master.txt on video embed CDNs
        if (pathOnly.endsWith("/master.txt") && EMBED_CDN_HINTS.any { lower.contains(it) }) {
            return true
        }

        // Direct playlist/manifest/video match
        if (STREAM_PATTERNS.any { lower.contains(it) }) {
            // Avoid generic non-stream paths containing "mp4" as substring in domain unless ending in .mp4
            if (lower.contains("mp4") && !pathOnly.endsWith(".mp4") && !lower.contains(".mp4?") && !lower.contains(".m3u8")) {
                return false
            }
            return true
        }
        return false
    }

    fun isStreamMimeType(contentType: String?): Boolean {
        if (contentType.isNullOrBlank()) return false
        val mime = contentType.substringBefore(';').trim().lowercase(Locale.ROOT)
        return mime == "application/vnd.apple.mpegurl" ||
            mime == "application/x-mpegurl" ||
            mime == "audio/mpegurl" ||
            mime == "audio/x-mpegurl" ||
            mime == "application/dash+xml" ||
            mime == "video/mp4"
    }
}
