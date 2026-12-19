package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

data class CloudinaryUploadResult(
    val secureUrl: String,
    val optimizedUrl: String,
    val resourceType: String,
    val bytes: Long
)

object CloudinaryService {
    const val CLOUD_NAME = "nc7iqf5b"
    const val UPLOAD_PRESET = "feed_uploads"
    const val UPLOAD_FOLDER = "masjidul_umar/feed"
    const val UPLOAD_ENDPOINT = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/auto/upload"

    private const val MAX_IMAGE_BYTES = 15L * 1024L * 1024L
    private const val MAX_VIDEO_BYTES = 60L * 1024L * 1024L
    private const val MAX_AUDIO_BYTES = 60L * 1024L * 1024L

    private val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "aac", "wav", "ogg", "opus", "flac")

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    suspend fun uploadAudioUri(
        context: Context,
        uri: Uri
    ): Result<CloudinaryUploadResult> = uploadInternal(
        context = context,
        uri = uri,
        isVideo = false,
        isAudio = true
    )

    suspend fun uploadMediaUri(
        context: Context,
        uri: Uri,
        isVideo: Boolean
    ): Result<CloudinaryUploadResult> = uploadInternal(
        context = context,
        uri = uri,
        isVideo = isVideo,
        isAudio = false
    )

    private suspend fun uploadInternal(
        context: Context,
        uri: Uri,
        isVideo: Boolean,
        isAudio: Boolean
    ): Result<CloudinaryUploadResult> = withContext(Dispatchers.IO) {
        var tempFile: File? = null
        try {
            val defaultMime = when {
                isAudio -> "audio/mpeg"
                isVideo -> "video/mp4"
                else -> "image/jpeg"
            }
            val mimeType = context.contentResolver.getType(uri)
                ?.takeIf { it.isNotBlank() }
                ?: defaultMime

            val maxAllowed = when {
                isAudio -> MAX_AUDIO_BYTES
                isVideo -> MAX_VIDEO_BYTES
                else -> MAX_IMAGE_BYTES
            }
            val defaultExt = when {
                isAudio -> "mp3"
                isVideo -> "mp4"
                else -> "jpg"
            }
            val displayName = resolveFileName(context, uri, isVideo, isAudio)
            val ext = displayName.substringAfterLast('.', defaultExt)
                .replace(Regex("[^a-zA-Z0-9]"), "")
                .ifBlank { defaultExt }

            val copied = File.createTempFile("cloudinary_upload_", ".$ext", context.cacheDir)
            tempFile = copied

            val stream = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(IllegalArgumentException("Unable to open selected file."))

            var totalBytes = 0L
            stream.use { input ->
                FileOutputStream(copied).use { output ->
                    val buffer = ByteArray(32_768)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > maxAllowed) {
                            val limitMb = maxAllowed / (1024L * 1024L)
                            return@withContext Result.failure(
                                IllegalArgumentException("Selected file exceeds the $limitMb MB upload limit.")
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }

            if (totalBytes <= 0L) {
                return@withContext Result.failure(IllegalArgumentException("Selected media file is empty."))
            }

            val mediaBody = copied.asRequestBody(mimeType.toMediaTypeOrNull())
            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", displayName, mediaBody)
                .addFormDataPart("upload_preset", UPLOAD_PRESET)
                .build()

            val request = Request.Builder()
                .url(UPLOAD_ENDPOINT)
                .post(multipart)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errMsg = runCatching {
                        JSONObject(bodyString).optJSONObject("error")?.optString("message")
                    }.getOrNull()?.takeIf { !it.isNullOrBlank() }
                        ?: "Upload failed (HTTP ${response.code})."
                    return@withContext Result.failure(IllegalStateException(errMsg))
                }
                parseUploadResponse(bodyString, isAudioOverride = isAudio)
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { tempFile?.delete() }
        }
    }

    fun parseUploadResponse(
        jsonBody: String,
        isAudioOverride: Boolean = false
    ): Result<CloudinaryUploadResult> {
        return runCatching {
            val root = JSONObject(jsonBody)
            val errObj = root.optJSONObject("error")
            if (errObj != null) {
                throw IllegalStateException(errObj.optString("message", "Cloudinary upload rejected."))
            }
            val secureUrl = root.optString("secure_url").trim()
            if (!secureUrl.startsWith("https://", ignoreCase = true)) {
                throw IllegalStateException("Cloudinary response missing secure_url.")
            }
            val resourceType = root.optString("resource_type", "image").trim()
            val format = root.optString("format", "").trim().lowercase()
            val isAudioAsset = isAudioOverride ||
                root.optBoolean("is_audio", false) ||
                format in AUDIO_EXTENSIONS ||
                secureUrl.substringBefore('?').substringAfterLast('.', "").lowercase() in AUDIO_EXTENSIONS
            val bytes = root.optLong("bytes", 0L)
            val optimizedUrl = when {
                isAudioAsset -> secureUrl
                resourceType.equals("video", ignoreCase = true) -> MediaUtils.optimizeCloudinaryVideoUrl(secureUrl)
                resourceType.equals("image", ignoreCase = true) -> MediaUtils.optimizeCloudinaryUrl(secureUrl)
                else -> secureUrl
            }
            CloudinaryUploadResult(
                secureUrl = secureUrl,
                optimizedUrl = optimizedUrl,
                resourceType = if (isAudioAsset) "audio" else resourceType,
                bytes = bytes
            )
        }
    }

    private fun resolveFileName(
        context: Context,
        uri: Uri,
        isVideo: Boolean,
        isAudio: Boolean = false
    ): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)?.trim()
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        }
        return when {
            isAudio -> "khutbah_${System.currentTimeMillis()}.mp3"
            isVideo -> "feed_video_${System.currentTimeMillis()}.mp4"
            else -> "feed_photo_${System.currentTimeMillis()}.jpg"
        }
    }
}
