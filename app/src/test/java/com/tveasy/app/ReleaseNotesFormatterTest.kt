package com.tveasy.app

import com.tveasy.app.update.NoteBlock
import com.tveasy.app.update.ReleaseNotesFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseNotesFormatterTest {

    private val bilingualNotes = """
        <div dir="rtl">

        ### فارسی (Patch Notes)
        - **بهبود اتصال کانال‌های ماهواره‌ای:** افزودن **Multi-DoH** و دور زدن `10.10.34.*`.
          - اولویت‌بندی **BBC Persian** روی HLS.
        - مستندات را در [گیتهاب](https://github.com/arshiatxd/TVZ---TvEasy) ببینید.

        </div>

        <div dir="ltr">

        ### English (Patch Notes)
        - **Iran IP Satellite Fixes:** Added **Multi-DoH** and bypass for `10.10.34.*`.
          - Prioritized **BBC Persian** HLS mirrors.
        - See docs on [GitHub](https://github.com/arshiatxd/TVZ---TvEasy).

        </div>
    """.trimIndent()

    @Test
    fun extractsPersianSectionWithoutHtmlOrOppositeLanguage() {
        val fa = ReleaseNotesFormatter.extractLocalizedSection(bilingualNotes, "fa")
        assertTrue(fa.contains("بهبود اتصال"))
        assertFalse(fa.contains("<div"))
        assertFalse(fa.contains("</div>"))
        assertFalse(fa.contains("Iran IP Satellite Fixes"))
        assertFalse(fa.contains("فارسی (Patch Notes)"))

        val blocks = ReleaseNotesFormatter.parseBlocks(fa)
        assertEquals(3, blocks.size)
        val first = blocks[0] as NoteBlock.Bullet
        assertEquals(0, first.indentLevel)
        assertTrue(first.runs.any { it.isBold && it.text.contains("بهبود اتصال") })
        assertTrue(first.runs.any { it.isCode && it.text == "10.10.34.*" })
        assertFalse(first.runs.any { it.text.contains("**") || it.text.contains("`") })

        val nested = blocks[1] as NoteBlock.Bullet
        assertEquals(1, nested.indentLevel)

        val linkLine = blocks[2] as NoteBlock.Bullet
        val joined = linkLine.runs.joinToString("") { it.text }
        assertTrue(joined.contains("گیتهاب"))
        assertFalse(joined.contains("https://"))
    }

    @Test
    fun extractsEnglishSectionWithoutHtmlOrOppositeLanguage() {
        val en = ReleaseNotesFormatter.extractLocalizedSection(bilingualNotes, "en")
        assertTrue(en.contains("Iran IP Satellite Fixes"))
        assertFalse(en.contains("<div"))
        assertFalse(en.contains("</div>"))
        assertFalse(en.contains("بهبود اتصال"))
        assertFalse(en.contains("English (Patch Notes)"))

        val blocks = ReleaseNotesFormatter.parseBlocks(en)
        assertEquals(3, blocks.size)
        val first = blocks[0] as NoteBlock.Bullet
        assertTrue(first.runs.any { it.isCode && it.text == "10.10.34.*" })
        assertTrue(first.runs.any { it.isBold && it.text == "Multi-DoH" })
    }

    @Test
    fun handlesHeadingOnlyBilingualNotes() {
        val md = """
            # تغییرات نسخه 0.8
            - رفع باگ فونت در `BaseActivity`.

            ---

            # Release Notes 0.8
            - Fixed font scaling in `BaseActivity`.
        """.trimIndent()

        val fa = ReleaseNotesFormatter.extractLocalizedSection(md, "fa")
        val en = ReleaseNotesFormatter.extractLocalizedSection(md, "en")
        assertTrue(fa.contains("رفع باگ فونت"))
        assertFalse(fa.contains("Fixed font scaling"))
        assertTrue(en.contains("Fixed font scaling"))
        assertFalse(en.contains("رفع باگ فونت"))
    }

    @Test
    fun handlesSingleLanguageFallbackAndUnclosedDivAndEntities() {
        val singleFa = """
            <div dir="rtl">
            ## تغییرات مهم
            - پشتیبانی از **فیلم &amp; سریال** با `TvEasy`.
        """.trimIndent()

        val fa = ReleaseNotesFormatter.extractLocalizedSection(singleFa, "fa")
        assertTrue(fa.contains("فیلم & سریال"))
        assertFalse(fa.contains("<div"))

        val enFallback = ReleaseNotesFormatter.extractLocalizedSection(singleFa, "en")
        assertTrue(enFallback.contains("فیلم & سریال"))
        assertFalse(enFallback.contains("<div"))
    }

    @Test
    fun parsesCodeNestedInsideBoldWithoutLeakingBackticks() {
        val runs = ReleaseNotesFormatter.parseInlineRuns("اضافه شدن **حالت `TV Jumbo` ویژه**")
        assertTrue(runs.any { it.isBold && it.isCode && it.text == "TV Jumbo" })
        assertFalse(runs.any { it.text.contains("`") || it.text.contains("**") })
    }
}
