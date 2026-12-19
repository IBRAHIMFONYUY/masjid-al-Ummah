package com.example.data

import android.content.Context
import android.content.Intent
import android.icu.util.IslamicCalendar
import android.provider.CalendarContract
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class IslamicCalendarDay(
    val dateKey: String,
    val dayOfMonth: Int,
    val month: Int,
    val year: Int,
    val timeMillis: Long,
    val hijriDay: Int,
    val hijriMonth: Int, // 0-based (0 = Muharram, 8 = Ramadan, 9 = Shawwal, 11 = Dhu al-Hijjah)
    val hijriYear: Int,
    val hijriMonthNameEn: String,
    val hijriMonthNameFr: String,
    val hijriMonthNameAr: String,
    val isInCurrentMonth: Boolean,
    val isToday: Boolean,
    val isFriday: Boolean,
    val isWhiteDay: Boolean,
    val specialEventEn: String? = null,
    val specialEventFr: String? = null,
    val specialEventAr: String? = null,
    val isMajorHoliday: Boolean = false
)

object IslamicCalendarHelper {

    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )
    private val hijriMonthsFr = listOf(
        "Mouharram", "Safar", "Rabia al-Awwal", "Rabia al-Thani",
        "Joumada al-Oula", "Joumada al-Thani", "Rajab", "Cha'ban",
        "Ramadan", "Chawwal", "Dhou al-Qi'da", "Dhou al-Hijja"
    )
    private val hijriMonthsAr = listOf(
        "مُحَرَّم", "صَفَر", "رَبِيع الأَوَّل", "رَبِيع الثَّانِي",
        "جُمَادَى الأُولَى", "جُمَادَى الثَّانِيَة", "رَجَب", "شَعْبَان",
        "رَمَضَان", "شَوَّال", "ذُو القَعْدَة", "ذُو الحِجَّة"
    )

    fun dateKeyFor(calendar: Calendar): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun monthTitle(year: Int, month: Int, locale: Locale = Locale.getDefault()): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return SimpleDateFormat("MMMM yyyy", locale).format(cal.time)
    }

    fun buildMonthDays(year: Int, month: Int): List<IslamicCalendarDay> {
        val todayKey = todayDateKey()
        val firstDay = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val leadingOffset = firstDay.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
        val daysInMonth = firstDay.getActualMaximum(Calendar.DAY_OF_MONTH)
        val totalCells = if (leadingOffset + daysInMonth > 35) 42 else 35

        val cursor = firstDay.clone() as Calendar
        cursor.add(Calendar.DAY_OF_MONTH, -leadingOffset)

        val result = ArrayList<IslamicCalendarDay>(totalCells)
        val islamic = IslamicCalendar()

        repeat(totalCells) {
            val timeMs = cursor.timeInMillis
            islamic.timeInMillis = timeMs
            val hDay = islamic.get(IslamicCalendar.DAY_OF_MONTH)
            val hMonth = islamic.get(IslamicCalendar.MONTH).coerceIn(0, 11)
            val hYear = islamic.get(IslamicCalendar.YEAR)
            val key = dateKeyFor(cursor)
            val isFriday = cursor.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
            val special = resolveSpecialOccasion(hMonth, hDay)

            result.add(
                IslamicCalendarDay(
                    dateKey = key,
                    dayOfMonth = cursor.get(Calendar.DAY_OF_MONTH),
                    month = cursor.get(Calendar.MONTH),
                    year = cursor.get(Calendar.YEAR),
                    timeMillis = timeMs,
                    hijriDay = hDay,
                    hijriMonth = hMonth,
                    hijriYear = hYear,
                    hijriMonthNameEn = hijriMonthsEn[hMonth],
                    hijriMonthNameFr = hijriMonthsFr[hMonth],
                    hijriMonthNameAr = hijriMonthsAr[hMonth],
                    isInCurrentMonth = cursor.get(Calendar.MONTH) == month && cursor.get(Calendar.YEAR) == year,
                    isToday = key == todayKey,
                    isFriday = isFriday,
                    isWhiteDay = hDay in 13..15 && hMonth != 8,
                    specialEventEn = special?.en,
                    specialEventFr = special?.fr,
                    specialEventAr = special?.ar,
                    isMajorHoliday = special?.isMajor == true
                )
            )
            cursor.add(Calendar.DAY_OF_MONTH, 1)
        }
        return result
    }

    private data class SpecialOccasion(
        val en: String,
        val fr: String,
        val ar: String,
        val isMajor: Boolean
    )

    private fun resolveSpecialOccasion(hMonth: Int, hDay: Int): SpecialOccasion? = when (hMonth to hDay) {
        0 to 1 -> SpecialOccasion("Islamic New Year", "Nouvel An hégirien", "رأس السنة الهجرية", true)
        0 to 9 -> SpecialOccasion("Tasu'a (Sunnah Fast)", "Tassoua (Jeûne)", "تاسوعاء (صيام سنة)", false)
        0 to 10 -> SpecialOccasion("Day of Ashura", "Jour d'Achoura", "يوم عاشوراء", true)
        2 to 12 -> SpecialOccasion("Mawlid al-Nabi", "Mawlid an-Nabawi", "المولد النبوي الشريف", false)
        6 to 27 -> SpecialOccasion("Al-Isra' wal-Mi'raj", "Isra et Mi'raj", "الإسراء والمعراج", false)
        7 to 15 -> SpecialOccasion("Mid-Sha'ban", "Mi-Cha'ban", "ليلة النصف من شعبان", false)
        8 to 1 -> SpecialOccasion("First Day of Ramadan", "Début du Ramadan", "أول أيام رمضان", true)
        8 to 21, 8 to 23, 8 to 25, 8 to 29 -> SpecialOccasion("Odd Night (Laylatul Qadr)", "Nuit impaire (Qadr)", "ليلة وترية (ليلة القدر)", false)
        8 to 27 -> SpecialOccasion("Laylatul Qadr (27th)", "Laylatul Qadr (27e)", "ليلة القدر (٢٧ رمضان)", true)
        9 to 1 -> SpecialOccasion("Eid al-Fitr", "Aïd al-Fitr", "عيد الفطر المبارك", true)
        11 to 8 -> SpecialOccasion("Day of Tarwiyah", "Jour de Tarwiyah", "يوم التروية", false)
        11 to 9 -> SpecialOccasion("Day of Arafah", "Jour d'Arafat", "يوم عرفة", true)
        11 to 10 -> SpecialOccasion("Eid al-Adha", "Aïd al-Adha", "عيد الأضحى المبارك", true)
        11 to 11, 11 to 12, 11 to 13 -> SpecialOccasion("Days of Tashreeq", "Jours de Tachriq", "أيام التشريق", false)
        else -> null
    }

    fun hijriSpanLabel(days: List<IslamicCalendarDay>, langCode: String): String {
        val inMonth = days.filter { it.isInCurrentMonth }
        if (inMonth.isEmpty()) return ""
        val first = inMonth.first()
        val last = inMonth.last()
        val nameFn: (IslamicCalendarDay) -> String = { d ->
            when (langCode) {
                "fr" -> d.hijriMonthNameFr
                "ar" -> d.hijriMonthNameAr
                else -> d.hijriMonthNameEn
            }
        }
        return if (first.hijriMonth == last.hijriMonth) {
            "${nameFn(first)} ${first.hijriYear} AH"
        } else {
            "${nameFn(first)} – ${nameFn(last)} ${last.hijriYear} AH"
        }
    }

    fun parseEventDateMillis(dateLabel: String): Long = parseEventStartMillis(dateLabel, "")

    fun parseEventStartMillis(dateLabel: String, timeLabel: String): Long {
        val (hour, minute) = parseTimeOfDay(timeLabel)
        val patterns = listOf("MMM d, yyyy", "MMMM d, yyyy", "yyyy-MM-dd", "dd/MM/yyyy", "EEE, MMM d")
        for (pattern in patterns) {
            runCatching {
                val parsed = SimpleDateFormat(pattern, Locale.US).parse(dateLabel.trim())
                if (parsed != null) {
                    val cal = Calendar.getInstance().apply {
                        time = parsed
                        if (get(Calendar.YEAR) < 2000) {
                            set(Calendar.YEAR, Calendar.getInstance().get(Calendar.YEAR))
                        }
                        set(Calendar.HOUR_OF_DAY, hour)
                        set(Calendar.MINUTE, minute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    return cal.timeInMillis
                }
            }
        }
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun parseTimeOfDay(timeLabel: String): Pair<Int, Int> {
        val clean = timeLabel.trim()
        if (clean.isBlank()) return 10 to 0
        val amPmMatch = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)""", RegexOption.IGNORE_CASE).find(clean)
        if (amPmMatch != null) {
            var h = amPmMatch.groupValues[1].toIntOrNull() ?: 10
            val m = (amPmMatch.groupValues[2].toIntOrNull() ?: 0).coerceIn(0, 59)
            val period = amPmMatch.groupValues[3].uppercase(Locale.US)
            if (period == "PM" && h < 12) h += 12
            if (period == "AM" && h == 12) h = 0
            return h.coerceIn(0, 23) to m
        }
        val h24Match = Regex("""\b(\d{1,2}):(\d{2})\b""").find(clean)
        if (h24Match != null) {
            val h = (h24Match.groupValues[1].toIntOrNull() ?: 10).coerceIn(0, 23)
            val m = (h24Match.groupValues[2].toIntOrNull() ?: 0).coerceIn(0, 59)
            return h to m
        }
        val lower = clean.lowercase(Locale.US)
        return when {
            "fajr" in lower -> 5 to 30
            "jumuah" in lower || "jumu'ah" in lower || "friday" in lower -> 12 to 45
            "dhuhr" in lower -> 12 to 30
            "asr" in lower -> 15 to 45
            "maghrib" in lower -> 18 to 30
            "isha" in lower -> 20 to 0
            else -> 10 to 0
        }
    }

    fun launchAddToCalendar(
        context: Context,
        title: String,
        description: String,
        location: String,
        startMillis: Long,
        endMillis: Long = startMillis + 60 * 60 * 1000L
    ): Boolean {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            putExtra(CalendarContract.Events.EVENT_LOCATION, location.ifBlank { "Masjidul Umar" })
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMillis)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMillis)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun pastDateKeys(count: Int): List<String> {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        return (0 until count).map { offset ->
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_MONTH, -offset)
            fmt.format(c.time)
        }
    }

    fun shortDayLabel(dateKey: String, locale: Locale = Locale.getDefault()): String {
        return runCatching {
            val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey) ?: return dateKey
            SimpleDateFormat("MMM d", locale).format(d)
        }.getOrDefault(dateKey)
    }

    fun weekdayLetter(dateKey: String, locale: Locale = Locale.getDefault()): String {
        return runCatching {
            val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey) ?: return ""
            SimpleDateFormat("EEEEE", locale).format(d)
        }.getOrDefault("")
    }
}
