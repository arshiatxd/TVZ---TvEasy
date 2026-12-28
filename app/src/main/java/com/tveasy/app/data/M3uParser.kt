package com.tveasy.app.data

import com.tveasy.app.model.RawM3uEntry
import java.io.BufferedReader
import java.io.Reader
import java.net.URLDecoder

object M3uParser {

    private val ATTR_REGEX = Regex("""([a-zA-Z0-9_-]+)\s*=\s*"([^"]*)"""")
    private val QUALITY_REGEX = Regex("""\b(2160p|4K|UHD|1080p|FHD|720p|HD|576p|480p|360p|SD)\b""", RegexOption.IGNORE_CASE)
    private val PAREN_CLEAN_REGEX = Regex("""\s*[\(\[](?:2160p|4K|UHD|1080p|FHD|720p|HD|576p|480p|360p|SD|Geo-blocked|Not 24/7|Online)[\)\]]""", RegexOption.IGNORE_CASE)
    private val SYMBOL_GEO_REGEX = Regex("""[ⒼⓈ]""")

    fun parse(content: String, sourceName: String = ""): List<RawM3uEntry> {
        return parse(content.reader(), sourceName)
    }

    fun parse(reader: Reader, sourceName: String = ""): List<RawM3uEntry> {
        val results = mutableListOf<RawM3uEntry>()
        val buffered = reader as? BufferedReader ?: BufferedReader(reader, 16 * 1024)

        var pendingTvgId = ""
        var pendingName = ""
        var pendingLogo = ""
        var pendingGroup = ""
        var pendingUa: String? = null
        var pendingReferer: String? = null
        var pendingQuality = ""
        var pendingGeo = false
        var hasExtInf = false

        buffered.forEachLine { rawLine ->
            val line = rawLine.trim().removePrefix("\uFEFF")
            if (line.isEmpty()) return@forEachLine

            when {
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    hasExtInf = true
                    pendingUa = null
                    pendingReferer = null

                    val attrs = mutableMapOf<String, String>()
                    ATTR_REGEX.findAll(line).forEach { match ->
                        attrs[match.groupValues[1].lowercase()] = match.groupValues[2].trim()
                    }

                    pendingTvgId = attrs["tvg-id"].orEmpty()
                    pendingLogo = attrs["tvg-logo"].orEmpty()
                    pendingGroup = attrs["group-title"].orEmpty()
                    pendingUa = attrs["http-user-agent"]?.takeIf { it.isNotBlank() }
                    pendingReferer = attrs["http-referrer"]?.takeIf { it.isNotBlank() }
                        ?: attrs["http-referer"]?.takeIf { it.isNotBlank() }

                    val commaIdx = findDisplayNameCommaIndex(line)
                    val rawTitle = if (commaIdx >= 0 && commaIdx + 1 < line.length) {
                        line.substring(commaIdx + 1).trim()
                    } else {
                        attrs["tvg-name"].orEmpty()
                    }

                    pendingGeo = rawTitle.contains("Geo-blocked", ignoreCase = true) ||
                        rawTitle.contains('Ⓖ') ||
                        pendingGroup.contains("Geo-blocked", ignoreCase = true)

                    pendingQuality = QUALITY_REGEX.find(rawTitle)?.groupValues?.get(1)?.uppercase().orEmpty()
                    pendingName = cleanDisplayName(rawTitle.ifBlank { attrs["tvg-name"].orEmpty() })
                }

                line.startsWith("#EXTVLCOPT:", ignoreCase = true) -> {
                    val opt = line.substringAfter(":", "").trim()
                    when {
                        opt.startsWith("http-user-agent=", ignoreCase = true) -> {
                            pendingUa = opt.substringAfter("=").trim().takeIf { it.isNotBlank() }
                        }
                        opt.startsWith("http-referrer=", ignoreCase = true) ||
                            opt.startsWith("http-referer=", ignoreCase = true) -> {
                            pendingReferer = opt.substringAfter("=").trim().takeIf { it.isNotBlank() }
                        }
                    }
                }

                line.startsWith("#") -> {
                    // Ignore other comments/metadata directives
                }

                hasExtInf -> {
                    val (cleanUrl, pipeUa, pipeReferer) = splitPipeHeaders(line)
                    if (isSupportedStreamUrl(cleanUrl)) {
                        results.add(
                            RawM3uEntry(
                                tvgId = pendingTvgId,
                                name = pendingName.ifBlank { fallbackNameFromUrl(cleanUrl) },
                                logoUrl = pendingLogo,
                                groupTitle = pendingGroup,
                                url = cleanUrl,
                                userAgent = pipeUa ?: pendingUa,
                                referer = pipeReferer ?: pendingReferer,
                                qualityHint = pendingQuality,
                                geoBlockedHint = pendingGeo,
                                sourceName = sourceName
                            )
                        )
                    }
                    hasExtInf = false
                    pendingTvgId = ""
                    pendingName = ""
                    pendingLogo = ""
                    pendingGroup = ""
                    pendingUa = null
                    pendingReferer = null
                    pendingQuality = ""
                    pendingGeo = false
                }
            }
        }
        return results
    }

    private fun findDisplayNameCommaIndex(extInfLine: String): Int {
        var inQuotes = false
        for (i in extInfLine.indices) {
            val ch = extInfLine[i]
            if (ch == '"') inQuotes = !inQuotes
            if (ch == ',' && !inQuotes) return i
        }
        return extInfLine.lastIndexOf(',')
    }

    private fun cleanDisplayName(raw: String): String {
        return raw
            .replace(PAREN_CLEAN_REGEX, "")
            .replace(SYMBOL_GEO_REGEX, "")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()
    }

    private fun splitPipeHeaders(rawUrl: String): Triple<String, String?, String?> {
        val pipeIdx = rawUrl.indexOf('|')
        if (pipeIdx < 0) return Triple(rawUrl, null, null)

        val baseUrl = rawUrl.substring(0, pipeIdx).trim()
        val headerPart = rawUrl.substring(pipeIdx + 1)
        var ua: String? = null
        var referer: String? = null

        headerPart.split('&').forEach { pair ->
            val eqIdx = pair.indexOf('=')
            if (eqIdx > 0) {
                val key = pair.substring(0, eqIdx).trim().lowercase()
                val rawVal = pair.substring(eqIdx + 1).trim()
                val decoded = try {
                    URLDecoder.decode(rawVal, "UTF-8")
                } catch (_: Exception) {
                    rawVal
                }
                when (key) {
                    "user-agent", "http-user-agent" -> ua = decoded.takeIf { it.isNotBlank() }
                    "referer", "referrer", "http-referer", "http-referrer" -> referer = decoded.takeIf { it.isNotBlank() }
                }
            }
        }
        return Triple(baseUrl, ua, referer)
    }

    private fun isSupportedStreamUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.startsWith("http://") || lower.startsWith("https://")
    }

    private fun fallbackNameFromUrl(url: String): String {
        return url.substringAfterLast('/').substringBefore('?').ifBlank { "Channel" }
    }
}
