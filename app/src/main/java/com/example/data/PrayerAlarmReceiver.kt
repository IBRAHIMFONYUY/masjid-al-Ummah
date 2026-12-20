package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmType = intent.getStringExtra(NotificationHelper.EXTRA_ALARM_TYPE)
            ?: NotificationHelper.ALARM_TYPE_PRAYER

        when (alarmType) {
            NotificationHelper.ALARM_TYPE_ADHKAR_MORNING -> {
                val sample = AdhkarDawahData.adhkarItems.firstOrNull {
                    it.period == AdhkarPeriod.MORNING
                }
                val body = if (sample != null) {
                    "${sample.transliteration} — \"${sample.translation}\" (${sample.reference})"
                } else {
                    "Begin your morning with remembrance of Allah at Masjidul Umar."
                }
                NotificationHelper.showNotification(
                    context = context,
                    channelId = NotificationHelper.CHANNEL_SPIRITUAL,
                    notificationId = 3201,
                    title = "Morning Adhkar · أذكار الصباح",
                    body = body,
                    navTarget = NotificationHelper.NAV_TARGET_HOME
                )
                NotificationHelper.scheduleDailySpiritualAlarm(
                    context = context,
                    requestCode = 4101,
                    alarmType = NotificationHelper.ALARM_TYPE_ADHKAR_MORNING,
                    hour = 6,
                    minute = 15,
                    forceTomorrow = true
                )
            }
            NotificationHelper.ALARM_TYPE_ADHKAR_EVENING -> {
                val sample = AdhkarDawahData.adhkarItems.firstOrNull {
                    it.period == AdhkarPeriod.EVENING
                }
                val body = if (sample != null) {
                    "${sample.transliteration} — \"${sample.translation}\" (${sample.reference})"
                } else {
                    "Pause for your Evening Adhkar and seek Allah's protection."
                }
                NotificationHelper.showNotification(
                    context = context,
                    channelId = NotificationHelper.CHANNEL_SPIRITUAL,
                    notificationId = 3202,
                    title = "Evening Adhkar · أذكار المساء",
                    body = body,
                    navTarget = NotificationHelper.NAV_TARGET_HOME
                )
                NotificationHelper.scheduleDailySpiritualAlarm(
                    context = context,
                    requestCode = 4102,
                    alarmType = NotificationHelper.ALARM_TYPE_ADHKAR_EVENING,
                    hour = 17,
                    minute = 30,
                    forceTomorrow = true
                )
            }
            NotificationHelper.ALARM_TYPE_DAWAH -> {
                val dawah = AdhkarDawahData.dawahReminderForToday()
                NotificationHelper.showNotification(
                    context = context,
                    channelId = NotificationHelper.CHANNEL_SPIRITUAL,
                    notificationId = 3203,
                    title = "Daily Da'wah · ${dawah.title}",
                    body = "${dawah.body} (${dawah.source})",
                    navTarget = NotificationHelper.NAV_TARGET_HOME
                )
                NotificationHelper.scheduleDailySpiritualAlarm(
                    context = context,
                    requestCode = 4103,
                    alarmType = NotificationHelper.ALARM_TYPE_DAWAH,
                    hour = 12,
                    minute = 45,
                    forceTomorrow = true
                )
            }
            NotificationHelper.ALARM_TYPE_EVENT_REMINDER -> {
                val eventId = intent.getStringExtra(NotificationHelper.EXTRA_EVENT_ID) ?: "event"
                val title = intent.getStringExtra(NotificationHelper.EXTRA_EVENT_TITLE)
                    ?.takeIf { it.isNotBlank() } ?: "Masjid Event Reminder"
                val whenLabel = intent.getStringExtra(NotificationHelper.EXTRA_EVENT_WHEN).orEmpty()
                val location = intent.getStringExtra(NotificationHelper.EXTRA_EVENT_LOCATION)
                    ?.takeIf { it.isNotBlank() } ?: "Masjidul Umar"
                val body = listOf(whenLabel, location).filter { it.isNotBlank() }.joinToString(" · ")
                    .ifBlank { "Starting soon at Masjidul Umar." }
                NotificationHelper.showNotification(
                    context = context,
                    channelId = NotificationHelper.CHANNEL_ANNOUNCEMENTS,
                    notificationId = 6000 + eventId.hashCode().and(0x0FFF),
                    title = "Reminder: $title",
                    body = body,
                    navTarget = NotificationHelper.NAV_TARGET_CALENDAR,
                    navRefId = eventId
                )
            }
            NotificationHelper.ALARM_TYPE_JUMUAH_REMINDER -> {
                val prayerTime = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_TIME) ?: "1:00 PM"
                val adhan24h = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_24H) ?: "12:30"
                NotificationHelper.showNotification(
                    context = context,
                    channelId = NotificationHelper.CHANNEL_PRAYERS,
                    notificationId = 3105,
                    title = "Jumu'ah Khutbah in 30 Minutes · صلاة الجمعة",
                    body = "Jumu'ah at $prayerTime · Arrive early for Sunnah, Surah Al-Kahf, and Khutbah.",
                    navTarget = NotificationHelper.NAV_TARGET_HOME
                )
                NotificationHelper.scheduleJumuahReminder(
                    context = context,
                    prayerTime = prayerTime,
                    adhan24h = adhan24h,
                    forceNextWeek = true
                )
            }
            else -> {
                val prayerName = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_NAME) ?: "Prayer"
                val prayerTime = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_TIME) ?: ""
                val adhan24h = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_24H) ?: ""
                val prayerIndex = intent.getIntExtra(NotificationHelper.EXTRA_PRAYER_INDEX, -1)

                val title = if (prayerName.equals("Jumu'ah", ignoreCase = true)) {
                    "Jumu'ah Prayer Reminder"
                } else {
                    "Time for $prayerName Prayer"
                }
                val body = if (prayerTime.isNotBlank()) {
                    "Adhan at $prayerTime · Masjidul Umar welcomes you to prayer."
                } else {
                    "Masjidul Umar invites you to join the congregation."
                }
                NotificationHelper.showNotification(
                    context = context,
                    channelId = NotificationHelper.CHANNEL_PRAYERS,
                    notificationId = 3000 + prayerName.hashCode().and(0x0FFF),
                    title = title,
                    body = body,
                    navTarget = NotificationHelper.NAV_TARGET_HOME
                )
                AdhanPlaybackService.startAdhan(
                    context = context,
                    prayerName = prayerName,
                    prayerTime = prayerTime
                )

                // Automatically queue the next day's reminder so prayer alerts keep firing even without opening the app.
                if (prayerIndex >= 0 && adhan24h.isNotBlank()) {
                    NotificationHelper.scheduleSinglePrayerAlert(
                        context = context,
                        index = prayerIndex,
                        prayerName = prayerName,
                        prayerTime = prayerTime,
                        adhan24h = adhan24h,
                        forceTomorrow = true
                    )
                }
            }
        }
    }
}
