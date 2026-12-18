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
    val englishText: String
) {
    val audioUrl: String
        get() = audioUrlFor(QuranReciter.ALAFASY)

    fun audioUrlFor(reciter: QuranReciter): String =
        "https://cdn.islamic.network/quran/audio/128/${reciter.cdnId}/$globalNumber.mp3"
}

data class QuranSurahContent(
    val summary: QuranSurahSummary,
    val ayahs: List<QuranAyah>,
    val isOfflineCached: Boolean = false
)

class QuranApiService(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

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
        val cached = context.quranCache.data.first()[surahKey(number)]
        val url = "https://api.alquran.cloud/v1/surah/$number/editions/quran-uthmani,en.sahih"
        try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
                val body = response.body?.string() ?: throw IllegalStateException("Empty response")
                val content = parseSurahContent(body, isCached = false)
                context.quranCache.edit { it[surahKey(number)] = body }
                return@withContext Result.success(content)
            }
        } catch (e: Exception) {
            if (!cached.isNullOrBlank()) {
                return@withContext runCatching { parseSurahContent(cached, isCached = true) }
            }
            Result.failure(e)
        }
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

    private fun parseSurahContent(json: String, isCached: Boolean): QuranSurahContent {
        val editions = JSONObject(json).getJSONArray("data")
        val arEdition = editions.getJSONObject(0)
        val enEdition = editions.getJSONObject(1)
        val arAyahs = arEdition.getJSONArray("ayahs")
        val enAyahs = enEdition.getJSONArray("ayahs")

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
            QuranAyah(
                numberInSurah = ar.getInt("numberInSurah"),
                globalNumber = ar.getInt("number"),
                arabicText = ar.optString("text"),
                englishText = en.optString("text")
            )
        }

        return QuranSurahContent(summary = summary, ayahs = ayahs, isOfflineCached = isCached)
    }
}
