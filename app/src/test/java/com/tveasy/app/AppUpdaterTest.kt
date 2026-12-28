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

    @Test
    fun selectsExactArm64AndArm32ApkAndKeepsUniversalFirstForLegacyClients() {
        val sortedReleaseAssets = listOf(
            ReleaseAsset("TvEasy-Phone-v0.5.apk", "https://ex/ph-uni.apk", 92_000_000),
            ReleaseAsset("TvEasy-Phone-v0.5_arm32.apk", "https://ex/ph32.apk", 48_000_000),
            ReleaseAsset("TvEasy-Phone-v0.5_arm64.apk", "https://ex/ph64.apk", 50_000_000),
            ReleaseAsset("TvEasy-TV-v0.5.apk", "https://ex/tv-uni.apk", 92_000_000),
            ReleaseAsset("TvEasy-TV-v0.5_arm32.apk", "https://ex/tv32.apk", 48_000_000),
            ReleaseAsset("TvEasy-TV-v0.5_arm64.apk", "https://ex/tv64.apk", 50_000_000)
        )

        // Confirm alphabetical order guarantees '.' (46) sorts before '_' (95) so v0.4.1 picks Universal
        assertEquals(
            sortedReleaseAssets.map { it.name }.sorted(),
            sortedReleaseAssets.map { it.name }
        )
        val firstTvAssetForV041 = sortedReleaseAssets.first {
            it.name.contains("tv", ignoreCase = true) && !it.name.contains("phone", ignoreCase = true)
        }
        val firstPhoneAssetForV041 = sortedReleaseAssets.first {
            it.name.contains("phone", ignoreCase = true)
        }
        assertEquals("TvEasy-TV-v0.5.apk", firstTvAssetForV041.name)
        assertEquals("TvEasy-Phone-v0.5.apk", firstPhoneAssetForV041.name)

        // v0.5+ clients select the exact smaller ABI build
        assertEquals("TvEasy-TV-v0.5_arm64.apk", AppUpdater.selectAssetForFlavor(sortedReleaseAssets, isTvFlavor = true, preferArm64 = true)?.name)
        assertEquals("TvEasy-TV-v0.5_arm32.apk", AppUpdater.selectAssetForFlavor(sortedReleaseAssets, isTvFlavor = true, preferArm64 = false)?.name)
        assertEquals("TvEasy-Phone-v0.5_arm64.apk", AppUpdater.selectAssetForFlavor(sortedReleaseAssets, isTvFlavor = false, preferArm64 = true)?.name)
        assertEquals("TvEasy-Phone-v0.5_arm32.apk", AppUpdater.selectAssetForFlavor(sortedReleaseAssets, isTvFlavor = false, preferArm64 = false)?.name)

        // Fallback to Universal when ABI-specific APKs are absent
        val universalOnly = listOf(
            ReleaseAsset("TvEasy-TV-v0.5.apk", "https://ex/tv-uni.apk", 92_000_000),
            ReleaseAsset("TvEasy-Phone-v0.5.apk", "https://ex/ph-uni.apk", 92_000_000)
        )
        assertEquals("TvEasy-TV-v0.5.apk", AppUpdater.selectAssetForFlavor(universalOnly, isTvFlavor = true, preferArm64 = true)?.name)
        assertEquals("TvEasy-Phone-v0.5.apk", AppUpdater.selectAssetForFlavor(universalOnly, isTvFlavor = false, preferArm64 = false)?.name)
    }

    @Test
    fun ignoresWindowsExeAssetsWhenSelectingAndroidApk() {
        val mixedAssets = listOf(
            ReleaseAsset("TvEasy-Phone-v0.6.apk", "https://ex/ph-uni.apk", 92_000_000),
            ReleaseAsset("TvEasy-Phone-v0.6_arm64.apk", "https://ex/ph64.apk", 54_000_000),
            ReleaseAsset("TvEasy-TV-v0.6.apk", "https://ex/tv-uni.apk", 92_000_000),
            ReleaseAsset("TvEasy-TV-v0.6_arm32.apk", "https://ex/tv32.apk", 42_000_000),
            ReleaseAsset("TvEasy-Windows-v0.6-Portable.exe", "https://ex/win.exe", 85_000_000)
        )
        assertEquals("TvEasy-TV-v0.6_arm32.apk", AppUpdater.selectAssetForFlavor(mixedAssets, isTvFlavor = true, preferArm64 = false)?.name)
        assertEquals("TvEasy-Phone-v0.6_arm64.apk", AppUpdater.selectAssetForFlavor(mixedAssets, isTvFlavor = false, preferArm64 = true)?.name)
    }
}
