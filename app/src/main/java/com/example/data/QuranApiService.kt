package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

private val Context.quranCache by preferencesDataStore(name = "quran_offline_cache")

data class QuranSurahSummary(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int
)

enum class QuranReciter(
    val displayName: String,
    val shortName: String,
    val style: String,
    val cdnId: String
) {
    ALAFASY("Mishary Rashid Alafasy", "Alafasy", "Clear Murattal", "ar.alafasy"),
    HUSARY("Mahmoud Khalil Al-Husary", "Al-Husary", "Tajweed Learning", "ar.husary"),
    MINSHAWI("Muhammad Siddiq Al-Minshawi", "Al-Minshawi", "Melodic Murattal", "ar.minshawi"),
    MAHER("Maher Al Muaiqly", "Al-Muaiqly", "Haram Style", "ar.mahermuaiqly"),
    AJAMY("Ahmed ibn Ali al-Ajamy", "Al-Ajamy", "Expressive", "ar.ahmedajamy");

    companion object {
        fun safeValueOf(raw: String?): QuranReciter =
            entries.firstOrNull { it.cdnId == raw || it.name == raw } ?: ALAFASY
    }
}

data class QuranAyah(
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val englishText: String,
    val transliteration: String = "",
    val footnoteText: String = "",
    val tafsirText: String = ""
) {
    val audioUrl: String
        get() = audioUrlFor(QuranReciter.ALAFASY)

    fun audioUrlFor(reciter: QuranReciter): String =
        "https://cdn.islamic.network/quran/audio/128/${reciter.cdnId}/$globalNumber.mp3"
}

data class QuranSurahContent(
    val summary: QuranSurahSummary,
    val ayahs: List<QuranAyah>,
    val isOfflineCached: Boolean = false,
    val hasOfflineTafsir: Boolean = false
)

data class QuranAyahTafsir(
    val surahNumber: Int,
    val ayahNumber: Int,
    val tafsirText: String,
    val footnoteText: String,
    val sourceLabel: String,
    val isCachedOffline: Boolean = false
)

data class QuranOfflineSurahStatus(
    val surahNumber: Int,
    val hasText: Boolean = false,
    val hasTafsir: Boolean = false,
    val downloadedAyahs: Int = 0,
    val totalAyahs: Int = 0,
    val sizeBytes: Long = 0L
) {
    val isAudioComplete: Boolean get() = totalAyahs > 0 && downloadedAyahs >= totalAyahs
    val isFullyOffline: Boolean get() = hasText && isAudioComplete
}

class QuranApiService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val offlineRoot: File
        get() = File(context.filesDir, "quran_offline").apply { if (!exists()) mkdirs() }

    private val textDir: File
        get() = File(offlineRoot, "surahs").apply { if (!exists()) mkdirs() }

    private val tafsirDir: File
        get() = File(offlineRoot, "tafsir").apply { if (!exists()) mkdirs() }

    private fun surahAudioDir(reciter: QuranReciter, surahNumber: Int): File =
        File(offlineRoot, "audio/${reciter.cdnId}/$surahNumber").apply { if (!exists()) mkdirs() }

    private fun surahTextFile(number: Int): File = File(textDir, "surah_$number.json")
    private fun surahTafsirFile(number: Int): File = File(tafsirDir, "tafsir_$number.json")

    companion object {
        private val KEY_SURAH_LIST = stringPreferencesKey("surah_list_json")
        private val KEY_RECITER = stringPreferencesKey("selected_reciter_id")
        private fun surahKey(number: Int) = stringPreferencesKey("surah_content_$number")
    }

    suspend fun getSelectedReciter(): QuranReciter = withContext(Dispatchers.IO) {
        val raw = context.quranCache.data.first()[KEY_RECITER]
        QuranReciter.safeValueOf(raw)
    }

    suspend fun setSelectedReciter(reciter: QuranReciter) = withContext(Dispatchers.IO) {
        context.quranCache.edit { it[KEY_RECITER] = reciter.cdnId }
    }

    fun getLocalAyahAudioFile(reciter: QuranReciter, surahNumber: Int, globalNumber: Int): File? {
        val f = File(surahAudioDir(reciter, surahNumber), "$globalNumber.mp3")
        return if (f.exists() && f.length() > 1024L) f else null
    }

    fun getOfflineSurahStatus(
        surahNumber: Int,
        totalAyahs: Int,
        reciter: QuranReciter
    ): QuranOfflineSurahStatus {
        val textFile = surahTextFile(surahNumber)
        val tafsirFile = surahTafsirFile(surahNumber)
        val audioDir = File(offlineRoot, "audio/${reciter.cdnId}/$surahNumber")
        val audioFiles = if (audioDir.exists()) {
            audioDir.listFiles()?.filter { it.extension == "mp3" && it.length() > 1024L }.orEmpty()
        } else {
            emptyList()
        }
        val sizeBytes = (if (textFile.exists()) textFile.length() else 0L) +
            (if (tafsirFile.exists()) tafsirFile.length() else 0L) +
            audioFiles.sumOf { it.length() }

        return QuranOfflineSurahStatus(
            surahNumber = surahNumber,
            hasText = textFile.exists() && textFile.length() > 50L,
            hasTafsir = tafsirFile.exists() && tafsirFile.length() > 20L,
            downloadedAyahs = audioFiles.size,
            totalAyahs = totalAyahs,
            sizeBytes = sizeBytes
        )
    }

    fun getTotalOfflineStorageBytes(): Long {
        if (!offlineRoot.exists()) return 0L
        return offlineRoot.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    suspend fun deleteOfflineSurah(surahNumber: Int, reciter: QuranReciter) = withContext(Dispatchers.IO) {
        val audioDir = File(offlineRoot, "audio/${reciter.cdnId}/$surahNumber")
        if (audioDir.exists()) audioDir.deleteRecursively()
        surahTextFile(surahNumber).takeIf { it.exists() }?.delete()
        surahTafsirFile(surahNumber).takeIf { it.exists() }?.delete()
        Unit
    }

    suspend fun fetchSurahList(): Result<List<QuranSurahSummary>> = withContext(Dispatchers.IO) {
        val url = "https://api.alquran.cloud/v1/surah"
        try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
                val body = response.body?.string() ?: throw IllegalStateException("Empty response")
                val list = parseSurahList(body)
                context.quranCache.edit { it[KEY_SURAH_LIST] = body }
                return@withContext Result.success(list)
            }
        } catch (e: Exception) {
            val cached = context.quranCache.data.first()[KEY_SURAH_LIST]
            if (!cached.isNullOrBlank()) {
                return@withContext runCatching { parseSurahList(cached) }
            }
            Result.failure(e)
        }
    }

    suspend fun fetchSurah(number: Int): Result<QuranSurahContent> = withContext(Dispatchers.IO) {
        val localText = surahTextFile(number).takeIf { it.exists() && it.length() > 50L }?.readText()
        val cachedPrefs = context.quranCache.data.first()[surahKey(number)]
        val cachedTafsirMap = readCachedTafsirMap(number)
        val hasTafsir = cachedTafsirMap.isNotEmpty()

        // Fetch Arabic Uthmani, Sahih International, Asad explanatory notes & Transliteration in one call
        val url = "https://api.alquran.cloud/v1/surah/$number/editions/quran-uthmani,en.sahih,en.asad,en.transliteration"
        try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
                val body = response.body?.string() ?: throw IllegalStateException("Empty response")
                val content = parseSurahContent(
                    json = body,
                    isCached = false,
                    tafsirMap = cachedTafsirMap,
                    hasOfflineTafsir = hasTafsir
                )
                surahTextFile(number).writeText(body)
                context.quranCache.edit { it[surahKey(number)] = body }
                return@withContext Result.success(content)
            }
        } catch (e: Exception) {
            val fallbackJson = localText ?: cachedPrefs
            if (!fallbackJson.isNullOrBlank()) {
                return@withContext runCatching {
                    parseSurahContent(
                        json = fallbackJson,
                        isCached = true,
                        tafsirMap = cachedTafsirMap,
                        hasOfflineTafsir = hasTafsir
                    )
                }
            }
            Result.failure(e)
        }
    }

    suspend fun fetchSurahTafsir(surahNumber: Int): Result<Map<Int, QuranAyahTafsir>> = withContext(Dispatchers.IO) {
        val localFile = surahTafsirFile(surahNumber)
        // Primary: spa5k/tafsir_api (clean concise JSON of Ibn Kathir abridged per Surah)
        val url = "https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/en-tafisr-ibn-kathir/$surahNumber.json"
        try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
                val body = response.body?.string() ?: throw IllegalStateException("Empty tafsir")
                val parsed = parseIbnKathirSurahJson(surahNumber, body, isCached = false)
                if (parsed.isNotEmpty()) {
                    localFile.writeText(body)
                    return@withContext Result.success(parsed)
                }
            }
        } catch (_: Exception) {
            // Try local cache below
        }
        val cached = readCachedTafsirMap(surahNumber)
        if (cached.isNotEmpty()) {
            Result.success(cached)
        } else {
            Result.failure(IllegalStateException("Tafsir unavailable offline right now."))
        }
    }

    suspend fun fetchAyahTafsir(surahNumber: Int, ayahNumber: Int, fallbackFootnote: String = ""): QuranAyahTafsir =
        withContext(Dispatchers.IO) {
            val cachedMap = readCachedTafsirMap(surahNumber)
            cachedMap[ayahNumber]?.let {
                return@withContext it.copy(
                    footnoteText = it.footnoteText.ifBlank { fallbackFootnote },
                    isCachedOffline = true
                )
            }
            val fetched = fetchSurahTafsir(surahNumber).getOrNull()
            fetched?.get(ayahNumber)?.let {
                return@withContext it.copy(footnoteText = it.footnoteText.ifBlank { fallbackFootnote })
            }
            QuranAyahTafsir(
                surahNumber = surahNumber,
                ayahNumber = ayahNumber,
                tafsirText = "",
                footnoteText = fallbackFootnote,
                sourceLabel = if (fallbackFootnote.isNotBlank()) "Muhammad Asad Explanatory Translation" else "Offline Note",
                isCachedOffline = false
            )
        }

    /**
     * Convenience wrapper to download any Surah straight from the Surah list without opening it first.
     */
    suspend fun downloadSurahByNumber(
        surahNumber: Int,
        reciter: QuranReciter,
        onProgress: (downloadedAyahs: Int, totalAyahs: Int, statusMessage: String) -> Unit
    ): Result<QuranOfflineSurahStatus> = withContext(Dispatchers.IO) {
        onProgress(0, 1, "Fetching Surah text & transliteration...")
        val content = fetchSurah(surahNumber).getOrElse { return@withContext Result.failure(it) }
        downloadSurahForOffline(content, reciter, onProgress)
    }

    /**
     * Downloads a full Surah for offline reading and recitation:
     * 1. Arabic Uthmani + Sahih International + Asad explanatory footnotes
     * 2. Concise Ibn Kathir Tafsir (cached offline)
     * 3. Every Ayah MP3 for the chosen reciter
     */
    suspend fun downloadSurahForOffline(
        content: QuranSurahContent,
        reciter: QuranReciter,
        onProgress: (downloadedAyahs: Int, totalAyahs: Int, statusMessage: String) -> Unit
    ): Result<QuranOfflineSurahStatus> = withContext(Dispatchers.IO) {
        val surahNum = content.summary.number
        val total = content.ayahs.size
        onProgress(0, total, "Saving Arabic text & explanatory footnotes...")

        // Ensure text & Asad footnotes saved
        fetchSurah(surahNum)

        onProgress(0, total, "Saving Tafsir (Ibn Kathir abridged)...")
        fetchSurahTafsir(surahNum)

        val audioDir = surahAudioDir(reciter, surahNum)
        var doneCount = 0
        var failureCount = 0

        for (ayah in content.ayahs) {
            val target = File(audioDir, "${ayah.globalNumber}.mp3")
            if (target.exists() && target.length() > 1024L) {
                doneCount++
                onProgress(doneCount, total, "Audio $doneCount/$total (${reciter.shortName})")
                continue
            }
            val tmp = File(audioDir, "${ayah.globalNumber}.tmp")
            val ok = runCatching {
                val req = Request.Builder().url(ayah.audioUrlFor(reciter)).build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) throw IllegalStateException("HTTP ${resp.code}")
                    val body = resp.body ?: throw IllegalStateException("Empty mp3")
                    body.byteStream().use { input ->
                        FileOutputStream(tmp).use { output ->
                            input.copyTo(output)
                            output.flush()
                        }
                    }
                }
                if (tmp.length() <= 1024L) {
                    tmp.delete()
                    throw IllegalStateException("Short mp3")
                }
                if (target.exists()) target.delete()
                tmp.renameTo(target)
            }.isSuccess

            if (ok) {
                doneCount++
            } else {
                tmp.delete()
                failureCount++
            }
            onProgress(doneCount, total, "Audio $doneCount/$total (${reciter.shortName})")
        }

        val status = getOfflineSurahStatus(surahNum, total, reciter)
        if (doneCount == 0 && total > 0 && failureCount > 0) {
            Result.failure(IllegalStateException("Could not download audio. Check your internet connection."))
        } else {
            Result.success(status)
        }
    }

    private fun readCachedTafsirMap(surahNumber: Int): Map<Int, QuranAyahTafsir> {
        val file = surahTafsirFile(surahNumber)
        if (!file.exists()) return emptyMap()
        return runCatching {
            parseIbnKathirSurahJson(surahNumber, file.readText(), isCached = true)
        }.getOrDefault(emptyMap())
    }

    private fun parseIbnKathirSurahJson(
        surahNumber: Int,
        json: String,
        isCached: Boolean
    ): Map<Int, QuranAyahTafsir> {
        val arr = JSONObject(json).optJSONArray("ayahs") ?: return emptyMap()
        val map = mutableMapOf<Int, QuranAyahTafsir>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val ayahNum = obj.optInt("ayah", i + 1)
            val rawText = obj.optString("text", "")
                .replace(Regex("<[^>]*>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (rawText.isNotBlank()) {
                map[ayahNum] = QuranAyahTafsir(
                    surahNumber = surahNumber,
                    ayahNumber = ayahNum,
                    tafsirText = rawText,
                    footnoteText = "",
                    sourceLabel = "Tafsir Ibn Kathir (Abridged)",
                    isCachedOffline = isCached
                )
            }
        }
        return map
    }

    private fun parseSurahList(json: String): List<QuranSurahSummary> {
        val arr = JSONObject(json).getJSONArray("data")
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            QuranSurahSummary(
                number = obj.getInt("number"),
                arabicName = obj.optString("name"),
                englishName = obj.optString("englishName"),
                englishTranslation = obj.optString("englishNameTranslation"),
                revelationType = obj.optString("revelationType"),
                numberOfAyahs = obj.optInt("numberOfAyahs")
            )
        }
    }

    private fun parseSurahContent(
        json: String,
        isCached: Boolean,
        tafsirMap: Map<Int, QuranAyahTafsir>,
        hasOfflineTafsir: Boolean
    ): QuranSurahContent {
        val editions = JSONObject(json).getJSONArray("data")
        val arEdition = editions.getJSONObject(0)
        val enEdition = editions.getJSONObject(1)
        val asadEdition = editions.optJSONObject(2)
        val translitEdition = editions.optJSONObject(3)

        val arAyahs = arEdition.getJSONArray("ayahs")
        val enAyahs = enEdition.getJSONArray("ayahs")
        val asadAyahs = asadEdition?.optJSONArray("ayahs")
        val translitAyahs = translitEdition?.optJSONArray("ayahs")

        val summary = QuranSurahSummary(
            number = arEdition.getInt("number"),
            arabicName = arEdition.optString("name"),
            englishName = arEdition.optString("englishName"),
            englishTranslation = arEdition.optString("englishNameTranslation"),
            revelationType = arEdition.optString("revelationType"),
            numberOfAyahs = arEdition.optInt("numberOfAyahs")
        )

        val ayahs = List(minOf(arAyahs.length(), enAyahs.length())) { i ->
            val ar = arAyahs.getJSONObject(i)
            val en = enAyahs.getJSONObject(i)
            val asadText = asadAyahs?.optJSONObject(i)?.optString("text", "")?.trim().orEmpty()
            val translitText = translitAyahs?.optJSONObject(i)?.optString("text", "")?.trim().orEmpty()
            val numberInSurah = ar.getInt("numberInSurah")
            val footnote = if (asadText.isNotBlank() && asadText != en.optString("text").trim()) {
                asadText
            } else {
                ""
            }
            QuranAyah(
                numberInSurah = numberInSurah,
                globalNumber = ar.getInt("number"),
                arabicText = ar.optString("text"),
                englishText = en.optString("text"),
                transliteration = translitText,
                footnoteText = footnote,
                tafsirText = tafsirMap[numberInSurah]?.tafsirText.orEmpty()
            )
        }

        return QuranSurahContent(
            summary = summary,
            ayahs = ayahs,
            isOfflineCached = isCached,
            hasOfflineTafsir = hasOfflineTafsir
        )
    }
}
