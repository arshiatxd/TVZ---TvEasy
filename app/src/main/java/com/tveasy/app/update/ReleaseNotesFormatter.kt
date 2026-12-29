package com.tveasy.app.update

import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.LeadingMarginSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import java.util.Locale

data class InlineRun(
    val text: String,
    val isBold: Boolean = false,
    val isCode: Boolean = false
)

sealed class NoteBlock {
    data class Heading(val level: Int, val runs: List<InlineRun>) : NoteBlock()
    data class Bullet(val indentLevel: Int, val runs: List<InlineRun>) : NoteBlock()
    data class Paragraph(val runs: List<InlineRun>) : NoteBlock()
}

object ReleaseNotesFormatter {

    private val DIV_RTL_REGEX = Regex(
        """<div\b[^>]*\bdir\s*=\s*["']?rtl["']?[^>]*>([\s\S]*?)(?:</div>|$)""",
        RegexOption.IGNORE_CASE
    )
    private val DIV_LTR_REGEX = Regex(
        """<div\b[^>]*\bdir\s*=\s*["']?ltr["']?[^>]*>([\s\S]*?)(?:</div>|$)""",
        RegexOption.IGNORE_CASE
    )
    private val HTML_TAG_REGEX = Regex("""</?[a-zA-Z][^>]*>""")
    private val HORIZONTAL_RULE_REGEX = Regex("""^\s*([-*_])\1{2,}\s*$""")
    private val HEADING_REGEX = Regex("""^\s*(#{1,6})\s+(.+?)\s*$""")
    private val BULLET_REGEX = Regex("""^(\s*)(?:[-*•])\s+(.+?)\s*$""")
    private val PERSIAN_CHAR_REGEX = Regex("""[\u0600-\u06FF\uFB50-\uFDFF\uFE70-\uFEFF]""")
    private val LATIN_CHAR_REGEX = Regex("""[A-Za-z]""")
    private val LINK_REGEX = Regex("""\[([^\]]+)\]\((https?://[^)\s]+)\)""")

    private val WRAPPER_HEADING_FA_REGEX = Regex(
        """^(?:فارسی|یادداشت\s*نسخه|patch\s*notes|release\s*notes)(?:\s*\(.*?\))?\s*:?$""",
        RegexOption.IGNORE_CASE
    )
    private val WRAPPER_HEADING_EN_REGEX = Regex(
        """^(?:english|patch\s*notes|release\s*notes)(?:\s*\(.*?\))?\s*:?$""",
        RegexOption.IGNORE_CASE
    )

    private val SECTION_MARKER_FA_REGEX = Regex(
        """^\s*#{1,6}\s*(?:فارسی|یادداشت\s*نسخه|تغییرات\s*نسخه)\b""",
        RegexOption.IGNORE_CASE
    )
    private val SECTION_MARKER_EN_REGEX = Regex(
        """^\s*#{1,6}\s*(?:english|release\s*notes|patch\s*notes|what['’]?s\s*new|changelog)\b""",
        RegexOption.IGNORE_CASE
    )

    fun extractLocalizedSection(rawNotes: String, language: String): String {
        val normalized = rawNotes.replace("\r\n", "\n").replace("\r", "\n").trim()
        if (normalized.isEmpty()) return ""

        val isFa = language.lowercase(Locale.ROOT).startsWith("fa")
        val targetDivRegex = if (isFa) DIV_RTL_REGEX else DIV_LTR_REGEX
        val divMatches = targetDivRegex.findAll(normalized)
            .map { it.groupValues[1].trim() }
            .filter { it.isNotEmpty() }
            .toList()

        val selected = if (divMatches.isNotEmpty()) {
            divMatches.joinToString("\n\n")
        } else {
            extractByHeadingSection(normalized, isFa) ?: normalized
        }

        return cleanExtractedMarkdown(selected, isFa)
    }

    private fun extractByHeadingSection(normalized: String, isFa: Boolean): String? {
        val lines = normalized.split('\n')
        var faStart = -1
        var enStart = -1
        lines.forEachIndexed { idx, line ->
            val stripped = stripHtmlAndEntities(line)
            if (faStart < 0 && SECTION_MARKER_FA_REGEX.containsMatchIn(stripped)) {
                faStart = idx
            } else if (enStart < 0 && SECTION_MARKER_EN_REGEX.containsMatchIn(stripped)) {
                enStart = idx
            }
        }

        // Only split if both language sections clearly exist
        if (faStart >= 0 && enStart >= 0) {
            val slice = if (isFa) {
                if (faStart < enStart) lines.subList(faStart, enStart)
                else lines.subList(faStart, lines.size)
            } else {
                if (enStart < faStart) lines.subList(enStart, faStart)
                else lines.subList(enStart, lines.size)
            }
            return slice.joinToString("\n").trim()
        }

        // Fallback split on horizontal rule if one half is strongly Persian and the other strongly English
        val hrParts = normalized.split(Regex("""\n\s*---+\s*\n"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (hrParts.size >= 2) {
            val faPart = hrParts.firstOrNull { isPredominantlyPersian(it) }
            val enPart = hrParts.firstOrNull { isPredominantlyEnglish(it) }
            if (faPart != null && enPart != null && faPart != enPart) {
                return if (isFa) faPart else enPart
            }
        }

        return null
    }

    private fun isPredominantlyPersian(text: String): Boolean {
        val clean = stripHtmlAndEntities(text)
        val faCount = PERSIAN_CHAR_REGEX.findAll(clean).count()
        val enCount = LATIN_CHAR_REGEX.findAll(clean).count()
        return faCount >= 12 && faCount * 2 >= enCount
    }

    private fun isPredominantlyEnglish(text: String): Boolean {
        val clean = stripHtmlAndEntities(text)
        val faCount = PERSIAN_CHAR_REGEX.findAll(clean).count()
        val enCount = LATIN_CHAR_REGEX.findAll(clean).count()
        return enCount >= 20 && enCount > faCount * 3
    }

    private fun cleanExtractedMarkdown(text: String, isFa: Boolean): String {
        val withBreaks = text
            .replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("""</p\s*>""", RegexOption.IGNORE_CASE), "\n\n")
            .replace(Regex("""<p\b[^>]*>""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""</li\s*>""", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("""<li\b[^>]*>""", RegexOption.IGNORE_CASE), "- ")

        val stripped = stripHtmlAndEntities(withBreaks)
        val wrapperRegex = if (isFa) WRAPPER_HEADING_FA_REGEX else WRAPPER_HEADING_EN_REGEX

        val outLines = mutableListOf<String>()
        var lastWasBlank = true
        for (rawLine in stripped.split('\n')) {
            val trimmedEnd = rawLine.trimEnd()
            if (trimmedEnd.isBlank()) {
                if (!lastWasBlank) {
                    outLines.add("")
                    lastWasBlank = true
                }
                continue
            }
            if (HORIZONTAL_RULE_REGEX.matches(trimmedEnd)) continue

            val headingMatch = HEADING_REGEX.matchEntire(trimmedEnd)
            if (headingMatch != null) {
                val headingText = headingMatch.groupValues[2].trim()
                if (wrapperRegex.matches(headingText)) continue
            }

            outLines.add(trimmedEnd)
            lastWasBlank = false
        }
        return outLines.joinToString("\n").trim()
    }

    private fun stripHtmlAndEntities(raw: String): String {
        return raw
            .replace(HTML_TAG_REGEX, "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
    }

    fun parseBlocks(cleanMarkdown: String): List<NoteBlock> {
        val blocks = mutableListOf<NoteBlock>()
        for (rawLine in cleanMarkdown.replace("\r\n", "\n").split('\n')) {
            if (rawLine.isBlank() || HORIZONTAL_RULE_REGEX.matches(rawLine)) continue

            val headingMatch = HEADING_REGEX.matchEntire(rawLine)
            if (headingMatch != null) {
                val level = headingMatch.groupValues[1].length
                val text = headingMatch.groupValues[2].trim()
                if (text.isNotEmpty()) {
                    blocks.add(NoteBlock.Heading(level, parseInlineRuns(text)))
                }
                continue
            }

            val bulletMatch = BULLET_REGEX.matchEntire(rawLine)
            if (bulletMatch != null) {
                val indentSpaces = bulletMatch.groupValues[1].replace("\t", "  ").length
                val indentLevel = (indentSpaces / 2).coerceIn(0, 2)
                val text = bulletMatch.groupValues[2].trim()
                if (text.isNotEmpty()) {
                    blocks.add(NoteBlock.Bullet(indentLevel, parseInlineRuns(text)))
                }
                continue
            }

            val trimmed = rawLine.trim()
            if (trimmed.isNotEmpty()) {
                blocks.add(NoteBlock.Paragraph(parseInlineRuns(trimmed)))
            }
        }
        return blocks
    }

    fun parseInlineRuns(rawText: String): List<InlineRun> {
        val withoutLinks = LINK_REGEX.replace(rawText) { it.groupValues[1] }
        val runs = mutableListOf<InlineRun>()
        parseRunsRecursive(withoutLinks, isBold = false, out = runs)
        return runs
    }

    private fun parseRunsRecursive(text: String, isBold: Boolean, out: MutableList<InlineRun>) {
        var i = 0
        val buf = StringBuilder()

        fun flushBuf() {
            if (buf.isNotEmpty()) {
                out.add(InlineRun(buf.toString(), isBold = isBold, isCode = false))
                buf.setLength(0)
            }
        }

        while (i < text.length) {
            if (text[i] == '`') {
                val closeIdx = text.indexOf('`', i + 1)
                if (closeIdx > i) {
                    flushBuf()
                    val codeText = text.substring(i + 1, closeIdx)
                    if (codeText.isNotEmpty()) {
                        out.add(InlineRun(codeText, isBold = isBold, isCode = true))
                    }
                    i = closeIdx + 1
                    continue
                }
            }
            if (text.startsWith("**", i)) {
                val closeIdx = text.indexOf("**", i + 2)
                if (closeIdx > i + 2) {
                    flushBuf()
                    val inner = text.substring(i + 2, closeIdx)
                    parseRunsRecursive(inner, isBold = true, out = out)
                    i = closeIdx + 2
                    continue
                } else {
                    // Drop stray unmatched ** marker
                    i += 2
                    continue
                }
            }
            buf.append(text[i])
            i++
        }
        flushBuf()
    }

    fun formatForTextView(
        rawNotes: String,
        language: String,
        headingColor: Int,
        boldColor: Int,
        codeBgColor: Int,
        codeTextColor: Int,
        density: Float = 1f
    ): CharSequence {
        val clean = extractLocalizedSection(rawNotes, language)
        val blocks = parseBlocks(clean)
        if (blocks.isEmpty()) return ""

        val ssb = SpannableStringBuilder()
        blocks.forEachIndexed { idx, block ->
            if (idx > 0) {
                val prev = blocks[idx - 1]
                when (block) {
                    is NoteBlock.Heading -> ssb.append("\n\n")
                    is NoteBlock.Paragraph -> ssb.append("\n\n")
                    is NoteBlock.Bullet -> ssb.append(if (prev is NoteBlock.Bullet) "\n" else "\n")
                }
            }

            val blockStart = ssb.length
            when (block) {
                is NoteBlock.Heading -> {
                    appendRuns(ssb, block.runs, forceBold = true, boldColor = headingColor, codeBgColor = codeBgColor, codeTextColor = codeTextColor)
                    val scale = when (block.level) {
                        1 -> 1.18f
                        2 -> 1.10f
                        else -> 1.04f
                    }
                    ssb.setSpan(StyleSpan(Typeface.BOLD), blockStart, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    ssb.setSpan(RelativeSizeSpan(scale), blockStart, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    ssb.setSpan(ForegroundColorSpan(headingColor), blockStart, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }

                is NoteBlock.Bullet -> {
                    val marker = if (block.indentLevel == 0) "• " else "◦ "
                    val markerStart = ssb.length
                    ssb.append(marker)
                    ssb.setSpan(ForegroundColorSpan(codeTextColor), markerStart, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    ssb.setSpan(StyleSpan(Typeface.BOLD), markerStart, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    appendRuns(ssb, block.runs, forceBold = false, boldColor = boldColor, codeBgColor = codeBgColor, codeTextColor = codeTextColor)
                    val firstPx = ((if (block.indentLevel == 0) 2 else 14) * density).toInt()
                    val restPx = ((if (block.indentLevel == 0) 14 else 26) * density).toInt()
                    ssb.setSpan(LeadingMarginSpan.Standard(firstPx, restPx), blockStart, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }

                is NoteBlock.Paragraph -> {
                    appendRuns(ssb, block.runs, forceBold = false, boldColor = boldColor, codeBgColor = codeBgColor, codeTextColor = codeTextColor)
                }
            }
        }
        return ssb
    }

    private fun appendRuns(
        ssb: SpannableStringBuilder,
        runs: List<InlineRun>,
        forceBold: Boolean,
        boldColor: Int,
        codeBgColor: Int,
        codeTextColor: Int
    ) {
        for (run in runs) {
            if (run.text.isEmpty()) continue
            val start = ssb.length
            ssb.append(run.text)
            val end = ssb.length
            if (run.isCode) {
                ssb.setSpan(TypefaceSpan("monospace"), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ssb.setSpan(BackgroundColorSpan(codeBgColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ssb.setSpan(ForegroundColorSpan(codeTextColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ssb.setSpan(RelativeSizeSpan(0.92f), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            } else if (run.isBold || forceBold) {
                ssb.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                ssb.setSpan(ForegroundColorSpan(boldColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }
}
