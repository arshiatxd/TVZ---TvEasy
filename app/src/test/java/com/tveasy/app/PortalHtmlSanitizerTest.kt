package com.tveasy.app

import com.tveasy.app.ui.web.PortalHtmlSanitizer
import com.tveasy.app.ui.web.WebViewCompatHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PortalHtmlSanitizerTest {

    @Test
    fun stripsStreamerAdwareScriptsAndPreservesPlayerLoader() {
        val html = """
            <!DOCTYPE html><html><head>
            <script>window['x4G9Tq2Kw6R7v1Dy3P0B5N8Lc9M2zF']={"adserverDomain":"wpnxiswpuyrfn.icu"};class A{#i=1;}</script>
            <script type="text/javascript">aclib.runPop({zoneId:"9785410"});</script>
            </head><body><div id="player"></div>
            <script>!function(){var e=document.createElement("script");e.setAttribute("src","/js/bundle-jw.js");document.body.appendChild(e)}()</script>
            </body></html>
        """.trimIndent()

        val cleaned = PortalHtmlSanitizer.sanitizeStreamerHtml(html)
        assertFalse(cleaned.contains("x4G9Tq"))
        assertFalse(cleaned.contains("wpnxiswpuyrfn"))
        assertFalse(cleaned.contains("aclib.runPop"))
        assertTrue(cleaned.contains("<div id=\"player\"></div>"))
        assertTrue(cleaned.contains("bundle-jw.js"))
    }

    @Test
    fun parsesWebViewMajorVersionAccurately() {
        assertEquals(61, WebViewCompatHelper.parseMajorVersion("61.0.3163.98"))
        assertEquals(126, WebViewCompatHelper.parseMajorVersion("126.0.6478.122"))
        assertEquals(-1, WebViewCompatHelper.parseMajorVersion(null))
        assertEquals(-1, WebViewCompatHelper.parseMajorVersion("unknown"))
    }
}
