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
        Regex("""(?:youtube(?:-nocookie)?\.com/watch\?(?:.*&)?v=|youtu\.be/|youtube(?:-nocookie)?\.com/embed/|youtube\.com/shorts/|youtube\.com/live/|m\.youtube\.com/watch\?(?:.*&)?v=|youtube\.com/v/)([A-Za-z0-9_-]{11})""")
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

    fun youTubeEmbedUrl(videoId: String, origin: String = "https://com.aistudio.masjidumar.kqzmwx"): String {
        val safeId = videoId.replace(Regex("[^A-Za-z0-9_-]"), "")
        val encodedOrigin = java.net.URLEncoder.encode(origin, "UTF-8")
        return "https://www.youtube.com/embed/$safeId?autoplay=1&playsinline=1&rel=0&modestbranding=1&fs=1&enablejsapi=1&origin=$encodedOrigin"
    }

    fun youTubeMobileWatchUrl(videoId: String): String {
        val safeId = videoId.replace(Regex("[^A-Za-z0-9_-]"), "")
        return "https://m.youtube.com/watch?v=$safeId"
    }

    fun youTubeEmbedHtml(videoId: String, origin: String = "https://com.aistudio.masjidumar.kqzmwx"): String {
        val safeId = videoId.replace(Regex("[^A-Za-z0-9_-]"), "")
        val encodedOrigin = java.net.URLEncoder.encode(origin, "UTF-8")
        val iframeSrc = "https://www.youtube.com/embed/$safeId?playsinline=1&rel=0&modestbranding=1&fs=1&enablejsapi=1&origin=$encodedOrigin"
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8"/>
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no"/>
              <meta name="referrer" content="strict-origin-when-cross-origin"/>
              <style>
                html, body { margin: 0; padding: 0; width: 100%; height: 100%; background: #071A14; overflow: hidden; }
                #player, iframe { position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: 0; display: block; }
              </style>
            </head>
            <body>
              <div id="player"></div>
              <script>
                var reported = false;
                function notifyReady() {
                  if (window.AndroidYouTube && window.AndroidYouTube.onReady) {
                    window.AndroidYouTube.onReady();
                  }
                }
                function notifyError(code) {
                  if (!reported && window.AndroidYouTube && window.AndroidYouTube.onError) {
                    reported = true;
                    window.AndroidYouTube.onError(String(code || 'embed_error'));
                  }
                }
                var iframeFallbackTimer = setTimeout(function() {
                  var playerEl = document.getElementById('player');
                  if (playerEl && playerEl.tagName.toLowerCase() !== 'iframe') {
                    playerEl.innerHTML = '<iframe src="$iframeSrc" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin" allowfullscreen onload="notifyReady()" onerror="notifyError(153)"></iframe>';
                  }
                }, 2500);
                var tag = document.createElement('script');
                tag.src = 'https://www.youtube.com/iframe_api';
                tag.onerror = function() {
                  clearTimeout(iframeFallbackTimer);
                  document.getElementById('player').innerHTML = '<iframe src="$iframeSrc" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin" allowfullscreen onload="notifyReady()" onerror="notifyError(153)"></iframe>';
                };
                var firstScriptTag = document.getElementsByTagName('script')[0];
                firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

                var ytPlayer;
                function onYouTubeIframeAPIReady() {
                  clearTimeout(iframeFallbackTimer);
                  try {
                    ytPlayer = new YT.Player('player', {
                      width: '100%',
                      height: '100%',
                      videoId: '$safeId',
                      host: 'https://www.youtube.com',
                      playerVars: {
                        playsinline: 1,
                        autoplay: 1,
                        rel: 0,
                        modestbranding: 1,
                        fs: 1,
                        origin: '$origin'
                      },
                      events: {
                        onReady: function(event) {
                          notifyReady();
                          try { event.target.playVideo(); } catch (e) {}
                        },
                        onStateChange: function(event) {
                          if (event.data === 1 || event.data === 3) notifyReady();
                        },
                        onError: function(event) {
                          notifyError(event.data);
                        }
                      }
                    });
                  } catch (e) {
                    notifyError(153);
                  }
                }
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    fun isSafeHttpsUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        return trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
    }

    fun isCloudinaryUrl(rawUrl: String): Boolean =
        rawUrl.trim().contains("res.cloudinary.com/", ignoreCase = true)

    fun optimizeCloudinaryUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (!isCloudinaryUrl(trimmed)) return trimmed
        if ("/video/upload/" in trimmed) return optimizeCloudinaryVideoUrl(trimmed)
        if ("/upload/f_" in trimmed || "/upload/q_" in trimmed) return trimmed
        val marker = "/image/upload/"
        val idx = trimmed.indexOf(marker)
        if (idx < 0) return trimmed
        val after = trimmed.substring(idx + marker.length)
        if (after.startsWith("f_auto") || after.startsWith("q_auto")) return trimmed
        return trimmed.substring(0, idx + marker.length) + "f_auto,q_auto/" + after
    }

    fun optimizeCloudinaryVideoUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (!isCloudinaryUrl(trimmed)) return trimmed
        if ("/upload/f_" in trimmed || "/upload/q_" in trimmed || "/upload/so_" in trimmed) return trimmed
        val marker = "/video/upload/"
        val idx = trimmed.indexOf(marker)
        if (idx < 0) return trimmed
        val after = trimmed.substring(idx + marker.length)
        return trimmed.substring(0, idx + marker.length) + "f_auto,q_auto,w_720,c_limit/" + after
    }

    fun cloudinaryVideoPosterUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (!isCloudinaryUrl(trimmed) || "/video/upload/" !in trimmed) return trimmed
        val withTransforms = run {
            val marker = "/video/upload/"
            val idx = trimmed.indexOf(marker)
            val prefix = trimmed.substring(0, idx + marker.length)
            val after = trimmed.substring(idx + marker.length)
            val strippedAfter = if (after.startsWith("f_") || after.startsWith("q_") || after.startsWith("so_") || after.startsWith("w_")) {
                after.substringAfter('/', after)
            } else {
                after
            }
            "${prefix}so_0,f_auto,q_auto,w_720,c_limit/$strippedAfter"
        }
        val query = withTransforms.substringAfter('?', "")
        val basePath = withTransforms.substringBefore('?')
        val jpgPath = basePath.replace(Regex("""\.[A-Za-z0-9]{2,5}$"""), ".jpg")
        return if (query.isNotEmpty()) "$jpgPath?$query" else jpgPath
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

