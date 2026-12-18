package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_NAME) ?: "Prayer"
        val prayerTime = intent.getStringExtra(NotificationHelper.EXTRA_PRAYER_TIME) ?: ""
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
    }
}
