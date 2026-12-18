package com.example.data

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_PRAYERS = "masjid_prayer_alerts"
    const val CHANNEL_ANNOUNCEMENTS = "masjid_announcements"
    const val CHANNEL_COMMUNITY = "masjid_community"

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_PRAYER_TIME = "extra_prayer_time"
    const val EXTRA_PRAYER_24H = "extra_prayer_24h"
    const val EXTRA_PRAYER_INDEX = "extra_prayer_index"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_PRAYERS,
                    "Prayer Times & Jumu'ah",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Timely Adhan & prayer reminders from Masjidul Umar"
                },
                NotificationChannel(
                    CHANNEL_ANNOUNCEMENTS,
                    "Official Announcements & Campaigns",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Verified leadership notices and Baitul Mal Zakat updates"
                },
                NotificationChannel(
                    CHANNEL_COMMUNITY,
                    "Islamic Feed & Community",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "New posts, reminders, and reflections from members"
                }
            )
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pendingOpen)
            .setAutoCancel(true)
            .setPriority(
                if (channelId == CHANNEL_COMMUNITY) NotificationCompat.PRIORITY_DEFAULT
                else NotificationCompat.PRIORITY_HIGH
            )
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun schedulePrayerAlerts(context: Context, prayers: List<PrayerScheduleItem>) {
        ensureChannels(context)
        prayers.forEachIndexed { index, prayer ->
            scheduleSinglePrayerAlert(
                context = context,
                index = index,
                prayerName = prayer.name,
                prayerTime = prayer.adhanTime,
                adhan24h = prayer.adhan24h,
                forceTomorrow = false
            )
        }
    }

    fun scheduleSinglePrayerAlert(
        context: Context,
        index: Int,
        prayerName: String,
        prayerTime: String,
        adhan24h: String,
        forceTomorrow: Boolean = false
    ) {
        val parsed = parse24Hour(adhan24h) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = Calendar.getInstance()

        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, parsed.first)
            set(Calendar.MINUTE, parsed.second)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (forceTomorrow) {
                add(Calendar.DAY_OF_YEAR, 1)
                while (!after(now)) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            } else if (!after(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, prayerName)
            putExtra(EXTRA_PRAYER_TIME, prayerTime)
            putExtra(EXTRA_PRAYER_24H, adhan24h)
            putExtra(EXTRA_PRAYER_INDEX, index)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            4000 + index,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        runCatching {
            alarmManager.cancel(pendingIntent)
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerCal.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelPrayerAlerts(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (index in 0..6) {
            val intent = Intent(context, PrayerAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                4000 + index,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
            }
        }
    }

    private fun parse24Hour(raw: String): Pair<Int, Int>? {
        val clean = raw.substringBefore(' ').trim()
        val parts = clean.split(":")
        if (parts.size < 2) return null
        val hour = parts[0].toIntOrNull() ?: return null
        val minute = parts[1].toIntOrNull() ?: return null
        return hour to minute
    }
}
