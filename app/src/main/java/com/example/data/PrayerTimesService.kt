package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

private val Context.masjidPrefs by preferencesDataStore(name = "masjid_settings_cache")

data class LivePrayerData(
    val city: String,
    val country: String,
    val hijriDate: String,
    val gregorianDate: String,
    val prayers: List<PrayerScheduleItem>,
    val isLiveFromApi: Boolean,
    val updatedLabel: String,
    val latitude: Double = PrayerTimesService.DEFAULT_LATITUDE,
    val longitude: Double = PrayerTimesService.DEFAULT_LONGITUDE
)

data class NextPrayerCountdown(
    val name: String,
    val timeLabel: String,
    val countdownText: String,
    val shortCountdownText: String = countdownText
)

class PrayerTimesService(private val context: Context) {

    private val localDao: MasjidLocalDao? by lazy {
        runCatching { MasjidLocalDatabase.getDatabase(context.applicationContext).localDao() }.getOrNull()
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    companion object {
        private val KEY_CITY = stringPreferencesKey("prayer_city")
        private val KEY_COUNTRY = stringPreferencesKey("prayer_country")
        private val KEY_CACHED_JSON = stringPreferencesKey("prayer_cached_json")
        private val KEY_PRAYER_ALERTS = booleanPreferencesKey("prayer_alerts_enabled")
        private val KEY_FEED_ALERTS = booleanPreferencesKey("feed_alerts_enabled")
        private val KEY_ADHKAR_ALERTS = booleanPreferencesKey("adhkar_alerts_enabled")
        private val KEY_DAWAH_ALERTS = booleanPreferencesKey("dawah_alerts_enabled")
        private val KEY_SAVED_ROLE = stringPreferencesKey("saved_member_role")
        private val KEY_DEVICE_ID = stringPreferencesKey("fcm_device_install_id")
        private val KEY_APP_LANGUAGE = stringPreferencesKey("app_language_code")

        const val DEFAULT_CITY = "Yaounde"
        const val DEFAULT_COUNTRY = "Cameroon"
        const val DEFAULT_LATITUDE = 3.8480
        const val DEFAULT_LONGITUDE = 11.5021
    }

    suspend fun getSavedLocation(): Pair<String, String> {
        val prefs = context.masjidPrefs.data.first()
        val city = prefs[KEY_CITY] ?: DEFAULT_CITY
        val country = prefs[KEY_COUNTRY] ?: DEFAULT_COUNTRY
        return city to country
    }

    suspend fun getOrCreateDeviceId(): String {
        val existing = context.masjidPrefs.data.first()[KEY_DEVICE_ID]
        if (!existing.isNullOrBlank()) return existing
        val generated = "dev_" + java.util.UUID.randomUUID().toString().replace("-", "").take(24)
        context.masjidPrefs.edit { it[KEY_DEVICE_ID] = generated }
        return generated
    }

    suspend fun getPrayerAlertsEnabled(): Boolean =
        context.masjidPrefs.data.first()[KEY_PRAYER_ALERTS] ?: false

    suspend fun setPrayerAlertsEnabled(enabled: Boolean) {
        context.masjidPrefs.edit { it[KEY_PRAYER_ALERTS] = enabled }
    }

    suspend fun getFeedAlertsEnabled(): Boolean =
        context.masjidPrefs.data.first()[KEY_FEED_ALERTS] ?: true

    suspend fun setFeedAlertsEnabled(enabled: Boolean) {
        context.masjidPrefs.edit { it[KEY_FEED_ALERTS] = enabled }
    }

    suspend fun getAdhkarAlertsEnabled(): Boolean =
        context.masjidPrefs.data.first()[KEY_ADHKAR_ALERTS] ?: true

    suspend fun setAdhkarAlertsEnabled(enabled: Boolean) {
        context.masjidPrefs.edit { it[KEY_ADHKAR_ALERTS] = enabled }
    }

    suspend fun getDawahAlertsEnabled(): Boolean =
        context.masjidPrefs.data.first()[KEY_DAWAH_ALERTS] ?: true

    suspend fun setDawahAlertsEnabled(enabled: Boolean) {
        context.masjidPrefs.edit { it[KEY_DAWAH_ALERTS] = enabled }
    }

    suspend fun getSavedRole(): MemberRole {
        val raw = context.masjidPrefs.data.first()[KEY_SAVED_ROLE]
        return MemberRole.safeValueOf(raw)
    }

    suspend fun saveUserRole(role: MemberRole) {
        context.masjidPrefs.edit { it[KEY_SAVED_ROLE] = role.name }
    }

    suspend fun getAppLanguage(): AppLanguage {
        val code = context.masjidPrefs.data.first()[KEY_APP_LANGUAGE]
        return AppLanguage.fromCode(code)
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.masjidPrefs.edit { it[KEY_APP_LANGUAGE] = language.code }
    }

    /**
     * Reads cached prayer schedule from DataStore without waiting on network I/O.
     * Used by PrayerBootReceiver immediately after device restart or timezone change.
     */
    suspend fun getCachedOrFallbackPrayerData(): LivePrayerData = withContext(Dispatchers.IO) {
        val prefs = context.masjidPrefs.data.first()
        val targetCity = prefs[KEY_CITY] ?: DEFAULT_CITY
        val targetCountry = prefs[KEY_COUNTRY] ?: DEFAULT_COUNTRY
        runCatching {
            val roomCached = localDao?.getCachedPrayerTimesOnce().orEmpty()
                .toLivePrayerData(updatedLabel = "Cached offline · Room")
            if (roomCached != null && roomCached.city.equals(targetCity, ignoreCase = true)) {
                return@withContext roomCached
            }
        }
        val cached = prefs[KEY_CACHED_JSON]
        if (!cached.isNullOrBlank()) {
            runCatching {
                return@withContext parseAladhanResponse(cached, targetCity, targetCountry, isLive = false)
            }
        }
        LivePrayerData(
            city = targetCity,
            country = targetCountry,
            hijriDate = "Cached schedule",
            gregorianDate = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US).format(Calendar.getInstance().time),
            prayers = MosqueInfoData.prayerSchedule,
            isLiveFromApi = false,
            updatedLabel = "Offline schedule"
        )
    }

    suspend fun fetchPrayerTimes(
        city: String? = null,
        country: String? = null
    ): LivePrayerData = withContext(Dispatchers.IO) {
        val saved = getSavedLocation()
        val targetCity = city?.trim()?.takeIf { it.isNotEmpty() } ?: saved.first
        val targetCountry = country?.trim()?.takeIf { it.isNotEmpty() } ?: saved.second

        if (city != null || country != null) {
            context.masjidPrefs.edit {
                it[KEY_CITY] = targetCity
                it[KEY_COUNTRY] = targetCountry
            }
        }

        val encCity = URLEncoder.encode(targetCity, "UTF-8")
        val encCountry = URLEncoder.encode(targetCountry, "UTF-8")
        val url = "https://api.aladhan.com/v1/timingsByCity?city=$encCity&country=$encCountry&method=3"

        try {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
                val body = response.body?.string() ?: throw IllegalStateException("Empty body")
                val parsed = parseAladhanResponse(body, targetCity, targetCountry, isLive = true)
                context.masjidPrefs.edit { it[KEY_CACHED_JSON] = body }
                runCatching {
                    localDao?.replacePrayerTimes(parsed.toCachedEntities())
                }
                return@withContext parsed
            }
        } catch (_: Exception) {
            runCatching {
                val roomCached = localDao?.getCachedPrayerTimesOnce().orEmpty()
                    .toLivePrayerData(updatedLabel = "Cached offline · Room")
                if (roomCached != null && roomCached.city.equals(targetCity, ignoreCase = true)) {
                    return@withContext roomCached
                }
            }
            val cached = context.masjidPrefs.data.first()[KEY_CACHED_JSON]
            if (!cached.isNullOrBlank()) {
                runCatching {
                    return@withContext parseAladhanResponse(cached, targetCity, targetCountry, isLive = false)
                }
            }
            return@withContext LivePrayerData(
                city = targetCity,
                country = targetCountry,
                hijriDate = "Cached schedule",
                gregorianDate = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US).format(Calendar.getInstance().time),
                prayers = MosqueInfoData.prayerSchedule,
                isLiveFromApi = false,
                updatedLabel = "Offline fallback"
            )
        }
    }

    private fun parseAladhanResponse(
        jsonString: String,
        city: String,
        country: String,
        isLive: Boolean
    ): LivePrayerData {
        val root = JSONObject(jsonString)
        val data = root.getJSONObject("data")
        val timings = data.getJSONObject("timings")
        val date = data.getJSONObject("date")
        val meta = data.optJSONObject("meta")
        val parsedLat = meta?.optDouble("latitude", DEFAULT_LATITUDE)?.takeIf { !it.isNaN() } ?: DEFAULT_LATITUDE
        val parsedLon = meta?.optDouble("longitude", DEFAULT_LONGITUDE)?.takeIf { !it.isNaN() } ?: DEFAULT_LONGITUDE
        val hijri = date.getJSONObject("hijri")
        val hijriLabel = "${hijri.optString("day")} ${hijri.getJSONObject("month").optString("en")} ${hijri.optString("year")} AH"
        val gregLabel = date.optString("readable")

        fun clean24(key: String): String = timings.optString(key, "00:00").substringBefore(" ").trim()
        fun to12h(hhmm: String, addMinutes: Int = 0): String {
            val parts = hhmm.split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: return hhmm
            val m = parts.getOrNull(1)?.toIntOrNull() ?: return hhmm
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
                add(Calendar.MINUTE, addMinutes)
            }
            return SimpleDateFormat("h:mm a", Locale.US).format(cal.time)
        }

        val fajr24 = clean24("Fajr")
        val dhuhr24 = clean24("Dhuhr")
        val asr24 = clean24("Asr")
        val maghrib24 = clean24("Maghrib")
        val isha24 = clean24("Isha")

        val list = listOf(
            PrayerScheduleItem("Fajr", "الفجر", to12h(fajr24), to12h(fajr24, 20), false, fajr24),
            PrayerScheduleItem("Dhuhr", "الظهر", to12h(dhuhr24), to12h(dhuhr24, 15), false, dhuhr24),
            PrayerScheduleItem("Asr", "العصر", to12h(asr24), to12h(asr24, 15), false, asr24),
            PrayerScheduleItem("Maghrib", "المغرب", to12h(maghrib24), to12h(maghrib24, 7), true, maghrib24),
            PrayerScheduleItem("Isha", "العشاء", to12h(isha24), to12h(isha24, 20), true, isha24),
            PrayerScheduleItem("Jumu'ah", "الجمعة", to12h(dhuhr24, 30), to12h(dhuhr24, 45), true, dhuhr24)
        )

        return LivePrayerData(
            city = city,
            country = country,
            hijriDate = hijriLabel,
            gregorianDate = gregLabel,
            prayers = list,
            isLiveFromApi = isLive,
            updatedLabel = if (isLive) "Live · Aladhan" else "Cached offline",
            latitude = parsedLat,
            longitude = parsedLon
        )
    }

    fun computeNextPrayer(prayers: List<PrayerScheduleItem>): NextPrayerCountdown? {
        val daily = prayers.filter { it.name != "Jumu'ah" }
        if (daily.isEmpty()) return null
        val now = Calendar.getInstance()
        val nowMillis = now.timeInMillis

        for (p in daily) {
            val parts = p.adhan24h.substringBefore(' ').split(":")
            val h = parts.getOrNull(0)?.toIntOrNull() ?: continue
            val m = parts.getOrNull(1)?.toIntOrNull() ?: continue
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (target.timeInMillis > nowMillis) {
                return formatCountdown(p.name, p.adhanTime, target.timeInMillis - nowMillis)
            }
        }

        // Next prayer is tomorrow's Fajr
        val fajr = daily.first()
        val parts = fajr.adhan24h.substringBefore(' ').split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 5
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val tomorrow = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return formatCountdown(fajr.name, fajr.adhanTime, tomorrow.timeInMillis - nowMillis)
    }

    private fun formatCountdown(name: String, timeLabel: String, diffMs: Long): NextPrayerCountdown {
        val totalSec = (diffMs / 1000L).coerceAtLeast(0L)
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        val text = String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        val shortText = when {
            hours > 0L -> "in ${hours}h ${mins}m"
            mins > 0L -> "in ${mins}m"
            else -> "now"
        }
        return NextPrayerCountdown(
            name = name,
            timeLabel = timeLabel,
            countdownText = text,
            shortCountdownText = shortText
        )
    }
}
