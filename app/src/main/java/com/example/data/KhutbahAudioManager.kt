package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class KhutbahAudioManager(context: Context) {

    private val appContext = context.applicationContext
    private val audioDir: File = File(appContext.filesDir, "khutbah_audio").apply { mkdirs() }

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private fun safeKey(id: String): String =
        id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "recording" }.take(80)

    fun getLocalFile(recordingId: String): File =
        File(audioDir, "${safeKey(recordingId)}.mp3")

    fun isDownloaded(recordingId: String): Boolean {
        val file = getLocalFile(recordingId)
        return file.exists() && file.length() > 1024L
    }

    fun getDownloadedBytes(recordingId: String): Long {
        val file = getLocalFile(recordingId)
        return if (file.exists()) file.length() else 0L
    }

    fun getTotalOfflineBytes(): Long =
        audioDir.listFiles()?.filter { it.isFile && it.name.endsWith(".mp3") }?.sumOf { it.length() } ?: 0L

    fun getDownloadedIds(): Set<String> =
        audioDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".mp3") && it.length() > 1024L }
            ?.map { it.name.removeSuffix(".mp3") }
            ?.toSet()
            .orEmpty()

    fun isIdDownloaded(recordingId: String, downloadedKeys: Set<String>): Boolean =
        downloadedKeys.contains(safeKey(recordingId))

    fun getBestPlayableSource(recording: KhutbahRecording): Pair<String, Boolean> {
        val local = getLocalFile(recording.id)
        return if (local.exists() && local.length() > 1024L) {
            local.absolutePath to true
        } else {
            recording.audioUrl to false
        }
    }

    suspend fun downloadRecording(
        recording: KhutbahRecording,
        onProgress: (Float) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {
        val url = recording.audioUrl.trim()
        if (!url.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Only HTTPS audio links can be downloaded."))
        }
        val target = getLocalFile(recording.id)
        val temp = File(audioDir, "${safeKey(recording.id)}.tmp")
        try {
            val request = Request.Builder().url(url).get().build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("Download failed (HTTP ${response.code})."))
                }
                val body = response.body ?: return@withContext Result.failure(IllegalStateException("Empty audio response."))
                val totalLength = body.contentLength().takeIf { it > 0L } ?: -1L
                body.byteStream().use { input ->
                    FileOutputStream(temp).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var copied = 0L
                        var lastReport = -1
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            copied += read
                            if (totalLength > 0L) {
                                val pct = ((copied * 100L) / totalLength).toInt().coerceIn(0, 100)
                                if (pct != lastReport) {
                                    lastReport = pct
                                    onProgress(pct / 100f)
                                }
                            }
                        }
                        output.flush()
                    }
                }
            }
            if (temp.length() <= 1024L) {
                temp.delete()
                return@withContext Result.failure(IllegalStateException("Downloaded file is too small or invalid."))
            }
            if (target.exists()) target.delete()
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
            onProgress(1f)
            Result.success(target)
        } catch (e: Exception) {
            runCatching { temp.delete() }
            Result.failure(e)
        }
    }

    fun deleteLocalFile(recordingId: String): Boolean {
        val file = getLocalFile(recordingId)
        return !file.exists() || file.delete()
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) String.format(java.util.Locale.US, "%.1f MB", mb)
        else String.format(java.util.Locale.US, "%.0f KB", kb)
    }
}
