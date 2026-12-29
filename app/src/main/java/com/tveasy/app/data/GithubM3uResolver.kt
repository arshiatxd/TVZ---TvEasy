package com.tveasy.app.data

import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import java.net.URI
import java.net.URLEncoder
import java.util.Locale

data class DiscoveredPlaylist(
    val name: String,
    val rawUrl: String
)

sealed class GithubM3uResult {
    data class RawUrl(val url: String, val suggestedName: String) : GithubM3uResult()
    data class Discovered(val repoName: String, val files: List<DiscoveredPlaylist>) : GithubM3uResult()
}

object GithubM3uResolver {

    fun rewriteBlobToRaw(rawInput: String): String? {
        val trimmed = rawInput.trim()
        val uri = try { URI(trimmed) } catch (_: Exception) { return null }
        val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
        if (host == "raw.githubusercontent.com") return trimmed
        if (host != "github.com" && host != "www.github.com") return null
        val parts = uri.path.trim('/').split('/').filter { it.isNotBlank() }
        if (parts.size >= 5 && (parts[2] == "blob" || parts[2] == "raw")) {
            val owner = parts[0]
            val repo = parts[1].removeSuffix(".git")
            val branch = parts[3]
            val filePath = parts.drop(4).joinToString("/")
            return "https://raw.githubusercontent.com/$owner/$repo/$branch/$filePath"
        }
        return null
    }

    fun isGithubRepoOrTreeUrl(rawInput: String): Boolean {
        val uri = try { URI(rawInput.trim()) } catch (_: Exception) { return false }
        val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
        if (host != "github.com" && host != "www.github.com") return false
        val parts = uri.path.trim('/').split('/').filter { it.isNotBlank() }
        if (parts.size == 2) return true
        return parts.size >= 4 && parts[2] == "tree"
    }

    suspend fun resolve(rawInput: String, network: NetworkModule): GithubM3uResult? = withContext(Dispatchers.IO) {
        val trimmed = rawInput.trim()
        val rawRewrite = rewriteBlobToRaw(trimmed)
        if (rawRewrite != null) {
            val fileName = rawRewrite.substringAfterLast('/').substringBefore('?')
                .substringBeforeLast('.').ifBlank { "GitHub Playlist" }
            return@withContext GithubM3uResult.RawUrl(rawRewrite, fileName)
        }
        if (!isGithubRepoOrTreeUrl(trimmed)) return@withContext null

        val uri = try { URI(trimmed) } catch (_: Exception) { return@withContext null }
        val parts = uri.path.trim('/').split('/').filter { it.isNotBlank() }
        val owner = parts[0]
        val repo = parts[1].removeSuffix(".git")
        val branch = if (parts.size >= 4 && parts[2] == "tree") parts[3] else ""
        val dir = if (parts.size >= 5 && parts[2] == "tree") parts.drop(4).joinToString("/") else ""
        val refQuery = if (branch.isNotBlank()) "?ref=${URLEncoder.encode(branch, "UTF-8")}" else ""

        val candidates = if (dir.isNotBlank()) listOf(dir) else listOf("", "playlists", "streams")
        val found = mutableListOf<DiscoveredPlaylist>()
        val seen = mutableSetOf<String>()

        for (sub in candidates) {
            val apiUrl = "https://api.github.com/repos/$owner/$repo/contents" +
                (if (sub.isNotBlank()) "/$sub" else "") + refQuery
            val files = fetchM3uEntries(apiUrl, network)
            for (f in files) {
                if (seen.add(f.rawUrl)) found.add(f)
            }
            if (found.isNotEmpty() && dir.isNotBlank()) break
        }
        GithubM3uResult.Discovered("$owner/$repo", found)
    }

    private fun fetchM3uEntries(apiUrl: String, network: NetworkModule): List<DiscoveredPlaylist> {
        val out = mutableListOf<DiscoveredPlaylist>()
        try {
            val req = Request.Builder()
                .url(apiUrl)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "TvEasy-M3U-Resolver")
                .build()
            network.okHttpClient().newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val text = resp.body?.string().orEmpty()
                if (!text.trimStart().startsWith("[")) return emptyList()
                val arr = JSONArray(text)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val type = obj.optString("type")
                    val name = obj.optString("name")
                    val dlUrl = obj.optString("download_url")
                    if (type == "file" &&
                        (name.endsWith(".m3u", true) || name.endsWith(".m3u8", true)) &&
                        dlUrl.startsWith("http", true)
                    ) {
                        out.add(DiscoveredPlaylist(name.substringBeforeLast('.'), dlUrl))
                    }
                }
            }
        } catch (_: Exception) {
        }
        return out
    }
}
