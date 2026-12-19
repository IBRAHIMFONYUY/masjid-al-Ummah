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
                    body = body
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
                    body = body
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
                    body = "${dawah.body} (${dawah.source})"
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
                    body = body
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
