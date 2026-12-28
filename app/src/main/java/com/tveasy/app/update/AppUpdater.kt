package com.tveasy.app.update

import android.content.Context
import com.tveasy.app.data.PrefsManager
import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class ReleaseAsset(
    val name: String,
    val downloadUrl: String,
    val sizeBytes: Long
)

data class ReleaseInfo(
    val tagName: String,
    val title: String,
    val notes: String,
    val htmlUrl: String,
    val asset: ReleaseAsset
)

class AppUpdater(
    private val context: Context,
    private val network: NetworkModule,
    private val prefs: PrefsManager
) {
    suspend fun checkForUpdate(currentVersion: String, isTvFlavor: Boolean): Result<ReleaseInfo?> =
        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(GITHUB_LATEST_RELEASE_URL)
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "TvEasy-Updater")
                    .build()

                network.okHttpClient().newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}"))
                    }
                    val body = resp.body?.string().orEmpty()
                    val info = parseLatestReleaseJson(body, isTvFlavor)
                        ?: return@withContext Result.success(null)

                    prefs.lastUpdateCheckAt = System.currentTimeMillis()
                    if (isNewerVersion(info.tagName, currentVersion)) {
                        Result.success(info)
                    } else {
                        Result.success(null)
                    }
                }
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }

    fun shouldRunSilentStartupCheck(): Boolean {
        val elapsed = System.currentTimeMillis() - prefs.lastUpdateCheckAt
        return elapsed >= CHECK_INTERVAL_MS
    }

    suspend fun downloadApk(
        url: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val updatesDir = File(context.cacheDir, UPDATES_DIR_NAME).apply { mkdirs() }
            val tempFile = File(updatesDir, "tveasy-update.apk.part")
            val finalFile = File(updatesDir, "tveasy-update.apk")
            if (tempFile.exists()) tempFile.delete()
            if (finalFile.exists()) finalFile.delete()

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "TvEasy-Updater")
                .build()

            network.okHttpClient().newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}"))
                }
                val body = resp.body ?: return@withContext Result.failure(IllegalStateException("Empty body"))
                val total = body.contentLength()
                var downloaded = 0L
                var lastReportMs = 0L

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastReportMs >= 120L || (total > 0L && downloaded >= total)) {
                                lastReportMs = now
                                onProgress(downloaded, total)
                            }
                        }
                        output.flush()
                    }
                }
            }

            if (!tempFile.renameTo(finalFile)) {
                tempFile.copyTo(finalFile, overwrite = true)
                tempFile.delete()
            }
            Result.success(finalFile)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    companion object {
        const val GITHUB_LATEST_RELEASE_URL =
            "https://api.github.com/repos/arshiatxd/TVZ---TvEasy/releases/latest"
        private const val UPDATES_DIR_NAME = "updates"
        private const val CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L // 6 hours

        fun cleanupOldUpdates(context: Context) {
            try {
                val dir = File(context.cacheDir, UPDATES_DIR_NAME)
                if (dir.exists()) {
                    dir.listFiles()?.forEach { it.delete() }
                }
            } catch (_: Exception) {
                // Safe cleanup
            }
        }

        fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
            val remoteParts = parseVersionParts(remoteTag)
            val currentParts = parseVersionParts(currentVersion)
            if (remoteParts.isEmpty()) return false

            val maxLen = maxOf(remoteParts.size, currentParts.size)
            for (i in 0 until maxLen) {
                val r = remoteParts.getOrElse(i) { 0 }
                val c = currentParts.getOrElse(i) { 0 }
                if (r > c) return true
                if (r < c) return false
            }
            return false
        }

        private fun parseVersionParts(raw: String): List<Int> {
            val cleaned = raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore('-')
                .substringBefore('+')
            return cleaned.split('.').mapNotNull { seg ->
                seg.trim().takeWhile { it.isDigit() }.toIntOrNull()
            }
        }

        fun selectAssetForFlavor(assets: List<ReleaseAsset>, isTvFlavor: Boolean): ReleaseAsset? {
            val apks = assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
            if (apks.isEmpty()) return null

            val nonDebug = apks.filterNot { it.name.contains("debug", ignoreCase = true) }
            val candidates = nonDebug.ifEmpty { apks }

            return if (isTvFlavor) {
                candidates.firstOrNull { it.name.contains("tv", ignoreCase = true) && !it.name.contains("phone", ignoreCase = true) }
                    ?: candidates.firstOrNull { !it.name.contains("phone", ignoreCase = true) }
            } else {
                candidates.firstOrNull { it.name.contains("phone", ignoreCase = true) || it.name.contains("mobile", ignoreCase = true) }
                    ?: candidates.firstOrNull { !it.name.contains("-tv", ignoreCase = true) && !it.name.contains("_tv", ignoreCase = true) }
            }
        }

        fun parseLatestReleaseJson(rawJson: String, isTvFlavor: Boolean): ReleaseInfo? {
            if (rawJson.isBlank()) return null
            val root = JSONObject(rawJson)
            val tag = root.optString("tag_name", "").trim()
            if (tag.isBlank()) return null
            if (root.optBoolean("draft", false)) return null

            val assetsArr = root.optJSONArray("assets") ?: return null
            val assets = mutableListOf<ReleaseAsset>()
            for (i in 0 until assetsArr.length()) {
                val a = assetsArr.optJSONObject(i) ?: continue
                val name = a.optString("name", "").trim()
                val url = a.optString("browser_download_url", "").trim()
                val size = a.optLong("size", 0L)
                if (name.isNotBlank() && url.isNotBlank()) {
                    assets.add(ReleaseAsset(name = name, downloadUrl = url, sizeBytes = size))
                }
            }

            val chosen = selectAssetForFlavor(assets, isTvFlavor) ?: return null
            return ReleaseInfo(
                tagName = tag,
                title = root.optString("name", tag).ifBlank { tag },
                notes = root.optString("body", "").trim(),
                htmlUrl = root.optString("html_url", "").trim(),
                asset = chosen
            )
        }
    }
}
