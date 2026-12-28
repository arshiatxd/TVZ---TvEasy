package com.tveasy.app

import com.tveasy.app.update.AppUpdater
import com.tveasy.app.update.ReleaseAsset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdaterTest {

    @Test
    fun comparesSemanticVersionsCorrectly() {
        assertTrue(AppUpdater.isNewerVersion("v0.2", "0.1"))
        assertTrue(AppUpdater.isNewerVersion("v0.4", "0.3"))
        assertTrue(AppUpdater.isNewerVersion("v0.4.1", "0.4"))
        assertTrue(AppUpdater.isNewerVersion("v0.5", "0.4.1"))
        assertTrue(AppUpdater.isNewerVersion("0.10", "0.2"))
        assertTrue(AppUpdater.isNewerVersion("v1.0", "0.9"))
        assertTrue(AppUpdater.isNewerVersion("0.2.1", "0.2"))
        assertFalse(AppUpdater.isNewerVersion("v0.2", "0.2"))
        assertFalse(AppUpdater.isNewerVersion("v0.1", "0.2"))
        assertFalse(AppUpdater.isNewerVersion("0.2.0", "0.2"))
    }

    @Test
    fun selectsCorrectApkAssetForTvAndPhoneFlavors() {
        val assets = listOf(
            ReleaseAsset("TvEasy-TV-v0.2-debug.apk", "https://ex/tv-dbg.apk", 10_000_000),
            ReleaseAsset("TvEasy-TV-v0.2.apk", "https://ex/tv.apk", 3_800_000),
            ReleaseAsset("TvEasy-Phone-v0.2-debug.apk", "https://ex/ph-dbg.apk", 10_000_000),
            ReleaseAsset("TvEasy-Phone-v0.2.apk", "https://ex/ph.apk", 3_800_000)
        )

        val tv = AppUpdater.selectAssetForFlavor(assets, isTvFlavor = true)
        assertNotNull(tv)
        assertEquals("TvEasy-TV-v0.2.apk", tv?.name)

        val phone = AppUpdater.selectAssetForFlavor(assets, isTvFlavor = false)
        assertNotNull(phone)
        assertEquals("TvEasy-Phone-v0.2.apk", phone?.name)
    }

    @Test
    fun parsesGitHubLatestReleaseJson() {
        val json = """
            {
              "tag_name": "v0.2",
              "name": "TvEasy v0.2",
              "body": "Added auto-updater",
              "draft": false,
              "html_url": "https://github.com/arshiatxd/TVZ---TvEasy/releases/tag/v0.2",
              "assets": [
                {"name": "TvEasy-TV-v0.2.apk", "browser_download_url": "https://github.com/ex/TvEasy-TV-v0.2.apk", "size": 3900000},
                {"name": "TvEasy-Phone-v0.2.apk", "browser_download_url": "https://github.com/ex/TvEasy-Phone-v0.2.apk", "size": 3900000}
              ]
            }
        """.trimIndent()

        val tvInfo = AppUpdater.parseLatestReleaseJson(json, isTvFlavor = true)
        assertNotNull(tvInfo)
        assertEquals("v0.2", tvInfo?.tagName)
        assertEquals("TvEasy-TV-v0.2.apk", tvInfo?.asset?.name)

        val draftJson = json.replace("\"draft\": false", "\"draft\": true")
        assertNull(AppUpdater.parseLatestReleaseJson(draftJson, isTvFlavor = true))
    }

    @Test
    fun cleansUpCachedUpdateOnlyAfterInstallOrWhenBlank() {
        assertTrue(AppUpdater.shouldCleanupCachedUpdate("", "0.4.1"))
        assertTrue(AppUpdater.shouldCleanupCachedUpdate("v0.4.1", "0.4.1"))
        assertTrue(AppUpdater.shouldCleanupCachedUpdate("v0.4", "0.4.1"))
        assertFalse(AppUpdater.shouldCleanupCachedUpdate("v0.5", "0.4.1"))
        assertEquals("v0.4.1-beta_1", AppUpdater.sanitizeTag("v0.4.1-beta/1"))
    }
}
