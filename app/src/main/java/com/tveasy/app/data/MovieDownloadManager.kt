package com.tveasy.app.data

import android.app.DownloadManager
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import com.tveasy.app.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.net.URLDecoder
import java.nio.ByteBuffer
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

data class DownloadedMovie(
    val name: String,
    val uriString: String,
    val filePath: String?,
    val sizeBytes: Long,
    val lastModified: Long
)

data class HlsVariant(
    val url: String,
    val bandwidth: Int,
    val resolution: String
)

data class HlsSegment(
    val url: String,
    val sequence: Long,
    val keyUri: String?,
    val keyIvHex: String?
)

data class HlsMediaPlaylist(
    val mediaSequence: Long,
    val segments: List<HlsSegment>
)

object MovieDownloadManager {

    private const val SUBDIR_NAME = "TvEasy"
    private val KNOWN_EXTENSIONS = setOf(
        "mp4", "mkv", "webm", "ts", "avi", "mov", "m4v", "flv", "srt", "vtt", "ass", "zip"
    )
    private val BANDWIDTH_REGEX = Regex("""BANDWIDTH=(\d+)""", RegexOption.IGNORE_CASE)
    private val RESOLUTION_REGEX = Regex("""RESOLUTION=([0-9xX]+)""", RegexOption.IGNORE_CASE)
    private val ATTR_URI_REGEX = Regex("""URI="([^"]+)"""")
    private val ATTR_IV_REGEX = Regex("""IV=0[xX]([0-9a-fA-F]+)""")
    private val ATTR_METHOD_REGEX = Regex("""METHOD=([^,\s]+)""", RegexOption.IGNORE_CASE)
    private val ILLEGAL_NAME_CHARS = Regex("""[\\/:*?"<>|\r\n\t]+""")
    private val CONTENT_DISP_STAR_REGEX = Regex("""filename\*\s*=\s*[^']*'[^']*'([^;\r\n]+)""", RegexOption.IGNORE_CASE)
    private val CONTENT_DISP_REGEX = Regex("""filename\s*=\s*"?([^";\r\n]+)"?""", RegexOption.IGNORE_CASE)

    fun sanitizeFileName(rawTitle: String, ext: String): String {
        val cleanExt = ext.trim().trimStart('.').lowercase(Locale.ROOT).ifBlank { "mp4" }
        var base = rawTitle.trim()
            .replace(ILLEGAL_NAME_CHARS, " ")
            .replace(Regex("""\s+"""), " ")
            .trim(' ', '.', '_')
        if (base.endsWith(".$cleanExt", ignoreCase = true)) {
            base = base.dropLast(cleanExt.length + 1).trim(' ', '.', '_')
        }
        if (base.isBlank()) {
            base = "TvEasy_Video_${System.currentTimeMillis()}"
        }
        if (base.length > 80) {
            base = base.substring(0, 80).trim(' ', '.', '_')
        }
        return "$base.$cleanExt"
    }

    fun guessExtension(url: String, mimeType: String?, contentDisposition: String?): String {
        if (!contentDisposition.isNullOrBlank()) {
            val star = CONTENT_DISP_STAR_REGEX.find(contentDisposition)?.groupValues?.get(1)?.trim()
            val plain = CONTENT_DISP_REGEX.find(contentDisposition)?.groupValues?.get(1)?.trim()
            val candidate = (star?.let {
                try { URLDecoder.decode(it, "UTF-8") } catch (_: Exception) { it }
            } ?: plain).orEmpty()
            val ext = candidate.substringAfterLast('.', "").lowercase(Locale.ROOT)
            if (ext in KNOWN_EXTENSIONS) return ext
        }

        val pathOnly = url.substringBefore('?').substringBefore('#')
        val urlExt = pathOnly.substringAfterLast('.', "").lowercase(Locale.ROOT)
        if (urlExt == "m3u8" || pathOnly.contains("/hls/", ignoreCase = true)) return "ts"
        if (urlExt in KNOWN_EXTENSIONS) return urlExt

        val mime = mimeType.orEmpty().substringBefore(';').trim().lowercase(Locale.ROOT)
        return when (mime) {
            "video/x-matroska" -> "mkv"
            "video/webm" -> "webm"
            "video/mp2t" -> "ts"
            "application/vnd.apple.mpegurl", "application/x-mpegurl", "audio/mpegurl", "audio/x-mpegurl" -> "ts"
            "video/quicktime" -> "mov"
            "video/mp4" -> "mp4"
            else -> "mp4"
        }
    }

    fun resolveRelativeUrl(baseUrl: String, relativeOrAbsolute: String): String {
        val trimmed = relativeOrAbsolute.trim()
        if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) return trimmed
        return try {
            URI(baseUrl).resolve(trimmed).toString()
        } catch (_: Exception) {
            trimmed
        }
    }

    fun parseHlsMasterVariants(playlistText: String, baseUrl: String): List<HlsVariant> {
        val lines = playlistText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        val variants = mutableListOf<HlsVariant>()
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            if (line.startsWith("#EXT-X-STREAM-INF", ignoreCase = true)) {
                val bw = BANDWIDTH_REGEX.find(line)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                val res = RESOLUTION_REGEX.find(line)?.groupValues?.get(1).orEmpty()
                var j = i + 1
                while (j < lines.size && lines[j].startsWith("#")) j++
                if (j < lines.size) {
                    variants.add(HlsVariant(resolveRelativeUrl(baseUrl, lines[j]), bw, res))
                    i = j
                }
            }
            i++
        }
        return variants
    }

    fun parseHlsMasterBestVariant(playlistText: String, baseUrl: String): String? {
        return parseHlsMasterVariants(playlistText, baseUrl)
            .maxByOrNull { it.bandwidth }
            ?.url
    }

    fun parseHlsMediaSegments(playlistText: String, baseUrl: String): HlsMediaPlaylist {
        val lines = playlistText.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        var mediaSeq = 0L
        var activeKeyUri: String? = null
        var activeKeyIv: String? = null
        var segIndex = 0L
        val segments = mutableListOf<HlsSegment>()

        for (line in lines) {
            when {
                line.startsWith("#EXT-X-MEDIA-SEQUENCE:", ignoreCase = true) -> {
                    mediaSeq = line.substringAfter(':').trim().toLongOrNull() ?: 0L
                }
                line.startsWith("#EXT-X-KEY:", ignoreCase = true) -> {
                    val method = ATTR_METHOD_REGEX.find(line)?.groupValues?.get(1).orEmpty()
                    if (method.equals("AES-128", ignoreCase = true)) {
                        val rawUri = ATTR_URI_REGEX.find(line)?.groupValues?.get(1)
                        activeKeyUri = rawUri?.let { resolveRelativeUrl(baseUrl, it) }
                        activeKeyIv = ATTR_IV_REGEX.find(line)?.groupValues?.get(1)
                    } else if (method.equals("NONE", ignoreCase = true)) {
                        activeKeyUri = null
                        activeKeyIv = null
                    }
                }
                line.startsWith("#") -> Unit
                else -> {
                    segments.add(
                        HlsSegment(
                            url = resolveRelativeUrl(baseUrl, line),
                            sequence = mediaSeq + segIndex,
                            keyUri = activeKeyUri,
                            keyIvHex = activeKeyIv
                        )
                    )
                    segIndex++
                }
            }
        }
        return HlsMediaPlaylist(mediaSeq, segments)
    }

    fun getAppDownloadsDir(context: Context): File {
        val base = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
        return File(base, SUBDIR_NAME).apply { mkdirs() }
    }

    fun enqueueDirectDownload(
        context: Context,
        url: String,
        title: String,
        userAgent: String? = null,
        referer: String? = null,
        cookie: String? = null,
        mimeType: String? = null,
        contentDisposition: String? = null
    ): Result<String> {
        return try {
            val ext = guessExtension(url, mimeType, contentDisposition)
            val fileName = sanitizeFileName(title, ext)
            val req = DownloadManager.Request(Uri.parse(url))
                .setTitle(title.ifBlank { fileName })
                .setDescription("TvEasy")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            if (!mimeType.isNullOrBlank()) req.setMimeType(mimeType.substringBefore(';').trim())
            if (!userAgent.isNullOrBlank()) req.addRequestHeader("User-Agent", userAgent)
            if (!referer.isNullOrBlank()) req.addRequestHeader("Referer", referer)
            if (!cookie.isNullOrBlank()) req.addRequestHeader("Cookie", cookie)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "$SUBDIR_NAME/$fileName")
            } else {
                // Avoid WRITE_EXTERNAL_STORAGE on API 26-28 by writing into app-scoped Downloads/TvEasy
                req.setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "$SUBDIR_NAME/$fileName")
            }

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(req)
            Result.success(fileName)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun downloadHlsStream(
        context: Context,
        network: NetworkModule,
        streamUrl: String,
        title: String,
        userAgent: String? = null,
        referer: String? = null,
        cookie: String? = null,
        onProgress: (done: Int, total: Int, bytes: Long) -> Unit
    ): Result<DownloadedMovie> = withContext(Dispatchers.IO) {
        val downloadsDir = getAppDownloadsDir(context)
        val fileName = sanitizeFileName(title, "ts")
        val partFile = File(downloadsDir, "$fileName.part")
        val finalFile = File(downloadsDir, fileName)

        try {
            val client = network.okHttpClient()

            fun buildGet(url: String): Request {
                val b = Request.Builder().url(url)
                if (!userAgent.isNullOrBlank()) b.header("User-Agent", userAgent)
                if (!referer.isNullOrBlank()) b.header("Referer", referer)
                if (!cookie.isNullOrBlank()) b.header("Cookie", cookie)
                return b.build()
            }

            var targetUrl = streamUrl
            var playlistText = client.newCall(buildGet(targetUrl)).execute().use { resp ->
                if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                resp.body?.string().orEmpty()
            }
            if (playlistText.contains("#EXT-X-STREAM-INF", ignoreCase = true)) {
                val best = parseHlsMasterBestVariant(playlistText, targetUrl)
                    ?: throw IllegalStateException("No playable HLS variant")
                targetUrl = best
                playlistText = client.newCall(buildGet(targetUrl)).execute().use { resp ->
                    if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                    resp.body?.string().orEmpty()
                }
            }

            val media = parseHlsMediaSegments(playlistText, targetUrl)
            if (media.segments.isEmpty()) {
                throw IllegalStateException("No HLS segments found")
            }

            val keyCache = HashMap<String, ByteArray>()
            if (partFile.exists()) partFile.delete()
            var totalBytes = 0L

            FileOutputStream(partFile).use { out ->
                val total = media.segments.size
                media.segments.forEachIndexed { idx, seg ->
                    currentCoroutineContext().ensureActive()
                    val segBytes = client.newCall(buildGet(seg.url)).execute().use { resp ->
                        if (!resp.isSuccessful) throw IllegalStateException("Segment HTTP ${resp.code}")
                        resp.body?.bytes() ?: ByteArray(0)
                    }
                    val decrypted = if (!seg.keyUri.isNullOrBlank()) {
                        val keyBytes = keyCache.getOrPut(seg.keyUri) {
                            client.newCall(buildGet(seg.keyUri)).execute().use { kResp ->
                                if (!kResp.isSuccessful) throw IllegalStateException("Key HTTP ${kResp.code}")
                                kResp.body?.bytes() ?: throw IllegalStateException("Empty key")
                            }
                        }
                        decryptAes128(segBytes, keyBytes, seg.keyIvHex, seg.sequence)
                    } else {
                        segBytes
                    }
                    out.write(decrypted)
                    totalBytes += decrypted.size
                    onProgress(idx + 1, total, totalBytes)
                }
                out.flush()
            }

            val customTree = PrefsManager(context).customDownloadTreeUri
            if (customTree.isNotBlank()) {
                val safUri = publishToSafTree(context, Uri.parse(customTree), partFile, fileName, "video/mp2t")
                if (safUri != null) {
                    partFile.delete()
                    return@withContext Result.success(
                        DownloadedMovie(
                            name = fileName,
                            uriString = safUri.toString(),
                            filePath = null,
                            sizeBytes = totalBytes,
                            lastModified = System.currentTimeMillis()
                        )
                    )
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val insertedUri = publishToMediaStore(context, partFile, fileName, "video/mp2t")
                if (insertedUri != null) {
                    partFile.delete()
                    return@withContext Result.success(
                        DownloadedMovie(
                            name = fileName,
                            uriString = insertedUri.toString(),
                            filePath = null,
                            sizeBytes = totalBytes,
                            lastModified = System.currentTimeMillis()
                        )
                    )
                }
            }

            if (finalFile.exists()) finalFile.delete()
            if (!partFile.renameTo(finalFile)) {
                partFile.copyTo(finalFile, overwrite = true)
                partFile.delete()
            }
            Result.success(
                DownloadedMovie(
                    name = finalFile.name,
                    uriString = Uri.fromFile(finalFile).toString(),
                    filePath = finalFile.absolutePath,
                    sizeBytes = finalFile.length(),
                    lastModified = finalFile.lastModified()
                )
            )
        } catch (t: Throwable) {
            if (partFile.exists()) partFile.delete()
            Result.failure(t)
        }
    }

    private fun decryptAes128(data: ByteArray, keyBytes: ByteArray, ivHex: String?, sequence: Long): ByteArray {
        val ivBytes = if (!ivHex.isNullOrBlank()) {
            val padded = ivHex.padStart(32, '0').takeLast(32)
            ByteArray(16) { i -> padded.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
        } else {
            ByteBuffer.allocate(16).putLong(8, sequence).array()
        }
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), IvParameterSpec(ivBytes))
        return cipher.doFinal(data)
    }

    private fun publishToSafTree(
        context: Context,
        treeUri: Uri,
        source: File,
        fileName: String,
        mimeType: String
    ): Uri? {
        return try {
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            val created = DocumentsContract.createDocument(context.contentResolver, parentDocUri, mimeType, fileName)
                ?: return null
            context.contentResolver.openOutputStream(created)?.use { out ->
                source.inputStream().use { inp -> inp.copyTo(out) }
            } ?: run {
                try { DocumentsContract.deleteDocument(context.contentResolver, created) } catch (_: Exception) {}
                return null
            }
            created
        } catch (_: Exception) {
            null
        }
    }

    private fun publishToMediaStore(context: Context, source: File, fileName: String, mimeType: String): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val resolver = context.contentResolver
        return try {
            val cv = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/$SUBDIR_NAME")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv) ?: return null
            resolver.openOutputStream(uri)?.use { out ->
                source.inputStream().use { inp -> inp.copyTo(out) }
            } ?: run {
                resolver.delete(uri, null, null)
                return null
            }
            val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
            resolver.update(uri, done, null, null)
            uri
        } catch (_: Exception) {
            null
        }
    }

    fun listDownloadedMovies(context: Context): List<DownloadedMovie> {
        val items = mutableListOf<DownloadedMovie>()
        val seenNames = HashSet<String>()

        val customTree = PrefsManager(context).customDownloadTreeUri
        if (customTree.isNotBlank()) {
            try {
                val treeUri = Uri.parse(customTree)
                val docId = DocumentsContract.getTreeDocumentId(treeUri)
                val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
                val proj = arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_SIZE,
                    DocumentsContract.Document.COLUMN_LAST_MODIFIED,
                    DocumentsContract.Document.COLUMN_MIME_TYPE
                )
                context.contentResolver.query(childrenUri, proj, null, null, null)?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE)
                    val modCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                    val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    while (cursor.moveToNext()) {
                        val mime = cursor.getString(mimeCol).orEmpty()
                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) continue
                        val name = cursor.getString(nameCol) ?: continue
                        if (name.endsWith(".part", ignoreCase = true)) continue
                        val childId = cursor.getString(idCol)
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId)
                        if (seenNames.add(name.lowercase(Locale.ROOT))) {
                            items.add(
                                DownloadedMovie(
                                    name = name,
                                    uriString = docUri.toString(),
                                    filePath = null,
                                    sizeBytes = cursor.getLong(sizeCol),
                                    lastModified = cursor.getLong(modCol)
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                // Safe fallback to MediaStore / app dir
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val projection = arrayOf(
                    MediaStore.Downloads._ID,
                    MediaStore.Downloads.DISPLAY_NAME,
                    MediaStore.Downloads.SIZE,
                    MediaStore.Downloads.DATE_MODIFIED,
                    MediaStore.Downloads.RELATIVE_PATH
                )
                context.contentResolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection,
                    "${MediaStore.Downloads.RELATIVE_PATH} LIKE ?",
                    arrayOf("%$SUBDIR_NAME%"),
                    "${MediaStore.Downloads.DATE_MODIFIED} DESC"
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.SIZE)
                    val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DATE_MODIFIED)
                    while (cursor.moveToNext()) {
                        val name = cursor.getString(nameCol) ?: continue
                        if (name.endsWith(".part", ignoreCase = true)) continue
                        val id = cursor.getLong(idCol)
                        val size = cursor.getLong(sizeCol)
                        val modified = cursor.getLong(dateCol) * 1000L
                        val contentUri = ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, id)
                        if (seenNames.add(name.lowercase(Locale.ROOT))) {
                            items.add(DownloadedMovie(name, contentUri.toString(), null, size, modified))
                        }
                    }
                }
            } catch (_: Exception) {
                // Safe fallback to app directory scan
            }
        }

        val appDir = getAppDownloadsDir(context)
        appDir.listFiles()
            ?.filter { it.isFile && !it.name.endsWith(".part", ignoreCase = true) }
            ?.forEach { f ->
                if (seenNames.add(f.name.lowercase(Locale.ROOT))) {
                    items.add(DownloadedMovie(f.name, Uri.fromFile(f).toString(), f.absolutePath, f.length(), f.lastModified()))
                }
            }

        return items.sortedByDescending { it.lastModified }
    }

    fun deleteDownloadedMovie(context: Context, item: DownloadedMovie): Boolean {
        return try {
            if (!item.filePath.isNullOrBlank()) {
                File(item.filePath).delete()
            } else {
                context.contentResolver.delete(Uri.parse(item.uriString), null, null) > 0
            }
        } catch (_: Exception) {
            false
        }
    }
}
