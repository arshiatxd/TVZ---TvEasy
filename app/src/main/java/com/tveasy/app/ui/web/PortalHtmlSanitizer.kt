package com.tveasy.app.ui.web

object PortalHtmlSanitizer {

    private val SCRIPT_TAG_REGEX = Regex(
        """<script\b[^>]*>[\s\S]*?</script>""",
        setOf(RegexOption.IGNORE_CASE)
    )

    private val ADWARE_MARKERS = listOf(
        "x4g9tq",
        "zpqw9xklmn8c3vr3",
        "aclib.runpop",
        "wpnxiswpuyrfn",
        "vbcojhroxkoaf",
        "popads",
        "adsterra"
    )

    /**
     * Strips streamer.st's ~265KB obfuscated adware inline script blocks that contain
     * Chrome 74+ private class fields (`#i`, `#t`, etc.) which throw SyntaxError on
     * Android 8.0 WebView 61 and leave the entire player page blank/black.
     * Preserves `<div id="player">` and the clean `bundle-jw.js` / `bundle.js` loader.
     */
    fun sanitizeStreamerHtml(html: String): String {
        if (html.isBlank()) return html
        return SCRIPT_TAG_REGEX.replace(html) { match ->
            val lower = match.value.lowercase()
            if (ADWARE_MARKERS.any { lower.contains(it) }) {
                ""
            } else {
                match.value
            }
        }
    }
}
