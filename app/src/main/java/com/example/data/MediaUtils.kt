package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

object MediaUtils {

    private val YOUTUBE_PATTERNS = listOf(
        Regex("""(?:youtube\.com/watch\?(?:.*&)?v=|youtu\.be/|youtube\.com/embed/|youtube\.com/shorts/|youtube\.com/live/|m\.youtube\.com/watch\?(?:.*&)?v=)([A-Za-z0-9_-]{11})""")
    )

    fun extractYouTubeVideoId(rawUrl: String): String? {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return null
        for (pattern in YOUTUBE_PATTERNS) {
            val match = pattern.find(trimmed)
            if (match != null) return match.groupValues[1]
        }
        return null
    }

    fun youTubeThumbnailUrl(videoId: String): String =
        "https://img.youtube.com/vi/$videoId/hqdefault.jpg"

    fun youTubeEmbedUrl(videoId: String): String =
        "https://www.youtube.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1&enablejsapi=1&origin=https://www.youtube.com"

    fun youTubeEmbedHtml(videoId: String): String {
        val safeId = videoId.replace(Regex("[^A-Za-z0-9_-]"), "")
        val src = youTubeEmbedUrl(safeId)
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no"/>
              <style>
                html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #000000; overflow: hidden; }
                iframe { border: 0; width: 100%; height: 100%; display: block; }
              </style>
            </head>
            <body>
              <iframe
                src="$src"
                title="YouTube video player"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                referrerpolicy="strict-origin-when-cross-origin"
                allowfullscreen>
              </iframe>
            </body>
            </html>
        """.trimIndent()
    }

    fun isSafeHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        return trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
    }

    /**
     * Compresses a selected image from the zero-permission Android Photo Picker
     * into a compact Base64 JPEG string (< 160 KB) so it syncs across all devices
     * in realtime inside Firestore without requiring broad storage permissions.
     */
    suspend fun compressUriToBase64(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(IllegalArgumentException("Could not open selected image."))
            val original = inputStream.use { BitmapFactory.decodeStream(it) }
                ?: return@withContext Result.failure(IllegalArgumentException("Unsupported image format."))
            val encoded = encodeBitmapToCompactBase64(original)
            original.recycle()
            encoded
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun encodeBitmapToCompactBase64(original: Bitmap): Result<String> {
        val maxDim = 640f
        val scale = minOf(maxDim / original.width, maxDim / original.height, 1f)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt().coerceAtLeast(1),
                (original.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }

        var quality = 62
        var bytes: ByteArray
        do {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            bytes = out.toByteArray()
            quality -= 12
        } while (bytes.size > 110_000 && quality >= 24)

        if (scaled != original) scaled.recycle()

        if (bytes.size > 140_000) {
            return Result.failure(IllegalArgumentException("Image is too large even after compression. Please pick a smaller image."))
        }
        return Result.success(Base64.encodeToString(bytes, Base64.NO_WRAP))
    }

    /**
     * Reads a compact video clip picked via Android Photo Picker (VideoOnly) for inline sharing
     * without requiring broad storage permissions, and extracts its first-frame JPEG thumbnail.
     * Returns Pair(videoBase64, thumbnailImageBase64).
     */
    suspend fun readCompactVideoToBase64(
        context: Context,
        uri: Uri,
        maxRawBytes: Int = 330_000
    ): Result<Pair<String, String>> = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(IllegalArgumentException("Could not open selected video."))
            val rawBytes = inputStream.use { stream ->
                val buffer = ByteArrayOutputStream()
                val chunk = ByteArray(16_384)
                var total = 0
                while (true) {
                    val read = stream.read(chunk)
                    if (read <= 0) break
                    total += read
                    if (total > maxRawBytes) {
                        return@withContext Result.failure(
                            IllegalArgumentException("Video clip exceeds 330 KB inline limit. Choose a short clip or paste a YouTube / MP4 link.")
                        )
                    }
                    buffer.write(chunk, 0, read)
                }
                buffer.toByteArray()
            }
            if (rawBytes.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("Selected video file is empty."))
            }

            val videoB64 = Base64.encodeToString(rawBytes, Base64.NO_WRAP)
            if (videoB64.length > 480_000) {
                return@withContext Result.failure(
                    IllegalArgumentException("Encoded clip is too large for inline post. Use a shorter clip or paste a link.")
                )
            }

            val thumbB64 = extractVideoThumbnailBase64(context, uri)
            Result.success(videoB64 to thumbB64)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractVideoThumbnailBase64(context: Context, uri: Uri): String {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: return ""
            val encoded = encodeBitmapToCompactBase64(frame).getOrDefault("")
            frame.recycle()
            encoded
        } catch (_: Exception) {
            ""
        } finally {
            runCatching { retriever.release() }
        }
    }

    suspend fun writeBase64VideoToTempFile(
        context: Context,
        videoBase64: String,
        key: String
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = Base64.decode(videoBase64, Base64.DEFAULT)
            val safeKey = key.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "clip" }
            val file = File(context.cacheDir, "feed_clip_$safeKey.mp4")
            file.writeBytes(bytes)
            file
        }
    }

    fun decodeBase64ToBitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }
}

