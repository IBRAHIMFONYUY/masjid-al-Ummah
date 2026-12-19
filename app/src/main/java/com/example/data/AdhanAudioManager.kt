package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

private val Context.adhanPrefs by preferencesDataStore(name = "adhan_audio_prefs")

enum class AdhanReciter(
    val id: String,
    val displayName: String,
    val originLabel: String,
    val durationLabel: String,
    val primaryUrl: String,
    val fallbackUrl: String
) {
    MAKKAH(
        id = "makkah",
        displayName = "Masjid al-Haram (Makkah)",
        originLabel = "Ali Ahmed Mulla · Classic Haram",
        durationLabel = "~3:20",
        primaryUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3",
        fallbackUrl = "https://www.islamcan.com/audio/adhan/azan2.mp3"
    ),
    MADINAH(
        id = "madinah",
        displayName = "Masjid an-Nabawi (Madinah)",
        originLabel = "Serene Madani Style",
        durationLabel = "~3:10",
        primaryUrl = "https://www.islamcan.com/audio/adhan/azan2.mp3",
        fallbackUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3"
    ),
    ALAFASY(
        id = "alafasy",
        displayName = "Mishary Rashid Alafasy",
        originLabel = "Kuwait · Melodic Recitation",
        durationLabel = "~3:35",
        primaryUrl = "https://www.islamcan.com/audio/adhan/azan3.mp3",
        fallbackUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3"
    ),
    FAJR_SPECIAL(
        id = "fajr_makkah",
        displayName = "Fajr Adhan (As-Salatu Khayrun)",
        originLabel = "Dawn Call · Includes Fajr phrase",
        durationLabel = "~3:45",
        primaryUrl = "https://www.islamcan.com/audio/adhan/azan4.mp3",
        fallbackUrl = "https://www.islamcan.com/audio/adhan/azan2.mp3"
    );

    val localFileName: String get() = "adhan_${id}.mp3"

    companion object {
        fun safeValueOf(raw: String?): AdhanReciter =
            entries.firstOrNull { it.id == raw || it.name == raw } ?: MAKKAH
    }
}

class AdhanAudioManager(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val adhanDir: File
        get() = File(context.filesDir, "adhan_audio").apply { if (!exists()) mkdirs() }

    companion object {
        private val KEY_SELECTED_ADHAN = stringPreferencesKey("selected_adhan_reciter")
        private val KEY_ADHAN_AUDIO_ENABLED = booleanPreferencesKey("adhan_audio_enabled")
    }

    suspend fun getSelectedReciter(): AdhanReciter = withContext(Dispatchers.IO) {
        val raw = context.adhanPrefs.data.first()[KEY_SELECTED_ADHAN]
        AdhanReciter.safeValueOf(raw)
    }

    suspend fun setSelectedReciter(reciter: AdhanReciter) = withContext(Dispatchers.IO) {
        context.adhanPrefs.edit { it[KEY_SELECTED_ADHAN] = reciter.id }
    }

    suspend fun isAdhanAudioEnabled(): Boolean = withContext(Dispatchers.IO) {
        context.adhanPrefs.data.first()[KEY_ADHAN_AUDIO_ENABLED] ?: true
    }

    suspend fun setAdhanAudioEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.adhanPrefs.edit { it[KEY_ADHAN_AUDIO_ENABLED] = enabled }
    }

    fun getLocalFile(reciter: AdhanReciter): File = File(adhanDir, reciter.localFileName)

    fun isDownloaded(reciter: AdhanReciter): Boolean {
        val f = getLocalFile(reciter)
        return f.exists() && f.length() > 16_000L
    }

    fun downloadedSizeBytes(reciter: AdhanReciter): Long {
        val f = getLocalFile(reciter)
        return if (f.exists()) f.length() else 0L
    }

    fun deleteDownloaded(reciter: AdhanReciter): Boolean {
        val f = getLocalFile(reciter)
        return if (f.exists()) f.delete() else false
    }

    suspend fun downloadAdhan(
        reciter: AdhanReciter,
        onProgress: (Float) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {
        val target = getLocalFile(reciter)
        val tmp = File(adhanDir, "${reciter.localFileName}.tmp")
        val urls = listOf(reciter.primaryUrl, reciter.fallbackUrl).distinct()
        var lastError: Exception? = null

        for (url in urls) {
            try {
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "MasjidUmarApp/1.0")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                    val body = resp.body ?: throw IllegalStateException("Empty audio response")
                    val total = body.contentLength()
                    var downloaded = 0L
                    body.byteStream().use { input ->
                        FileOutputStream(tmp).use { output ->
                            val buf = ByteArray(8 * 1024)
                            while (true) {
                                val read = input.read(buf)
                                if (read == -1) break
                                output.write(buf, 0, read)
                                downloaded += read
                                if (total > 0L) {
                                    onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                                }
                            }
                            output.flush()
                        }
                    }
                    if (tmp.length() < 16_000L) {
                        tmp.delete()
                        throw IllegalStateException("Downloaded audio file was too small.")
                    }
                    if (target.exists()) target.delete()
                    tmp.renameTo(target)
                    onProgress(1f)
                    return@withContext Result.success(target)
                }
            } catch (e: Exception) {
                tmp.delete()
                lastError = e
            }
        }
        Result.failure(lastError ?: IllegalStateException("Unable to download Adhan audio."))
    }

    fun getBestPlayableSource(reciter: AdhanReciter, isFajr: Boolean): Pair<String, Boolean> {
        val effective = if (isFajr && isDownloaded(AdhanReciter.FAJR_SPECIAL)) {
            AdhanReciter.FAJR_SPECIAL
        } else {
            reciter
        }
        return if (isDownloaded(effective)) {
            getLocalFile(effective).absolutePath to true
        } else {
            effective.primaryUrl to false
        }
    }

    fun createConfiguredAlarmPlayer(
        source: String,
        isLocalFile: Boolean,
        useAlarmStream: Boolean,
        onPrepared: (MediaPlayer) -> Unit,
        onCompletion: () -> Unit,
        onError: () -> Unit
    ): MediaPlayer {
        val player = MediaPlayer()
        player.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(if (useAlarmStream) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        player.setOnPreparedListener { onPrepared(it) }
        player.setOnCompletionListener { onCompletion() }
        player.setOnErrorListener { _, _, _ ->
            onError()
            true
        }
        if (isLocalFile) {
            player.setDataSource(source)
        } else {
            player.setDataSource(source)
        }
        player.prepareAsync()
        return player
    }

    fun playSystemAlarmFallback(onCompletion: () -> Unit): MediaPlayer? = runCatching {
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return@runCatching null
        MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            setDataSource(context, uri)
            isLooping = false
            setOnCompletionListener { onCompletion() }
            setOnErrorListener { _, _, _ ->
                onCompletion()
                true
            }
            prepare()
            start()
        }
    }.getOrNull()
}

fun formatBytesLabel(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) String.format(java.util.Locale.US, "%.1f MB", mb) else "${(bytes / 1024L).coerceAtLeast(1L)} KB"
}
