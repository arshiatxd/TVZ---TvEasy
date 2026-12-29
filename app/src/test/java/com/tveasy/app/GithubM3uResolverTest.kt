package com.tveasy.app

import com.tveasy.app.data.GithubM3uResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GithubM3uResolverTest {

    @Test
    fun rewritesGithubBlobToRaw() {
        val raw = GithubM3uResolver.rewriteBlobToRaw("https://github.com/iptv-org/iptv/blob/master/streams/ir.m3u")
        assertEquals("https://raw.githubusercontent.com/iptv-org/iptv/master/streams/ir.m3u", raw)
    }

    @Test
    fun leavesRawUrlUntouchedAndRejectsNonGithub() {
        val url = "https://raw.githubusercontent.com/user/repo/main/list.m3u"
        assertEquals(url, GithubM3uResolver.rewriteBlobToRaw(url))
        assertNull(GithubM3uResolver.rewriteBlobToRaw("https://example.com/list.m3u"))
    }

    @Test
    fun detectsRepoAndTreeUrls() {
        assertTrue(GithubM3uResolver.isGithubRepoOrTreeUrl("https://github.com/arshiatxd/demo-iptv"))
        assertTrue(GithubM3uResolver.isGithubRepoOrTreeUrl("https://github.com/arshiatxd/demo-iptv/tree/main/lists"))
        assertFalse(GithubM3uResolver.isGithubRepoOrTreeUrl("https://github.com/arshiatxd/demo-iptv/blob/main/a.m3u"))
    }
}
