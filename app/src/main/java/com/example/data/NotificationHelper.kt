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
    const val CHANNEL_SPIRITUAL = "masjid_adhkar_dawah"

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_PRAYER_TIME = "extra_prayer_time"
    const val EXTRA_PRAYER_24H = "extra_prayer_24h"
    const val EXTRA_PRAYER_INDEX = "extra_prayer_index"

    const val EXTRA_ALARM_TYPE = "extra_alarm_type"
    const val ALARM_TYPE_PRAYER = "PRAYER"
    const val ALARM_TYPE_ADHKAR_MORNING = "ADHKAR_MORNING"
    const val ALARM_TYPE_ADHKAR_EVENING = "ADHKAR_EVENING"
    const val ALARM_TYPE_DAWAH = "DAWAH_DAILY"
    const val ALARM_TYPE_EVENT_REMINDER = "EVENT_REMINDER"
    const val ALARM_TYPE_JUMUAH_REMINDER = "JUMUAH_WEEKLY_REMINDER"

    const val EXTRA_EVENT_ID = "extra_event_id"
    const val EXTRA_EVENT_TITLE = "extra_event_title"
    const val EXTRA_EVENT_WHEN = "extra_event_when"
    const val EXTRA_EVENT_LOCATION = "extra_event_location"

    const val EXTRA_NAV_TARGET = "extra_nav_target"
    const val EXTRA_NAV_REF_ID = "extra_nav_ref_id"

    const val NAV_TARGET_HOME = "HOME"
    const val NAV_TARGET_FEED = "FEED"
    const val NAV_TARGET_PROGRAMS = "PROGRAMS"
    const val NAV_TARGET_BAITUL_MAL = "BAITUL_MAL"
    const val NAV_TARGET_MANAGE = "MANAGE"
    const val NAV_TARGET_IMAM_INBOX = "IMAM_INBOX"
    const val NAV_TARGET_CALENDAR = "CALENDAR"
    const val NAV_TARGET_NOTIFICATIONS = "NOTIFICATIONS"

    data class NotificationDeepLink(
        val target: String,
        val refId: String = "",
        val eventId: Long = System.nanoTime()
    )

    fun navTargetForType(type: String): String = when (type.uppercase()) {
        "IMAM_REPLY", "IMAM_REQUEST" -> NAV_TARGET_IMAM_INBOX
        "FEED_POST" -> NAV_TARGET_FEED
        "PROGRAM" -> NAV_TARGET_PROGRAMS
        "DONATION_STATUS", "CAMPAIGN" -> NAV_TARGET_BAITUL_MAL
        "EVENT_REMINDER" -> NAV_TARGET_CALENDAR
        "ADMIN_ALERT", "ADMIN_APPROVAL" -> NAV_TARGET_MANAGE
        "PRAYER", "JUMUAH", "ADHKAR", "DAWAH" -> NAV_TARGET_HOME
        "POST_LIKE", "COMMENT_REPLY", "ANNOUNCEMENT", "INTERNAL_NOTICE", "ROLE_UPDATED", "SYSTEM" -> NAV_TARGET_NOTIFICATIONS
        else -> NAV_TARGET_NOTIFICATIONS
    }

    fun parseDeepLink(intent: Intent?): NotificationDeepLink? {
        if (intent == null) return null
        val explicitTarget = intent.getStringExtra(EXTRA_NAV_TARGET)?.trim().orEmpty()
        val fcmType = intent.getStringExtra("type")?.trim().orEmpty()
        val target = when {
            explicitTarget.isNotBlank() -> explicitTarget
            fcmType.isNotBlank() -> navTargetForType(fcmType)
            else -> return null
        }
        val refId = intent.getStringExtra(EXTRA_NAV_REF_ID)
            ?: intent.getStringExtra("refId")
            ?: ""
        return NotificationDeepLink(target = target, refId = refId)
    }

    fun clearDeepLinkExtras(intent: Intent?) {
        intent?.removeExtra(EXTRA_NAV_TARGET)
        intent?.removeExtra(EXTRA_NAV_REF_ID)
        intent?.removeExtra("type")
        intent?.removeExtra("refId")
    }

    private const val REQ_CODE_ADHKAR_MORNING = 4101
    private const val REQ_CODE_ADHKAR_EVENING = 4102
    private const val REQ_CODE_DAWAH = 4103
    private const val REQ_CODE_JUMUAH = 4005

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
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
                },
                NotificationChannel(
                    CHANNEL_SPIRITUAL,
                    "Daily Adhkar & Da'wah Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Morning/Evening Adhkar and daily Da'wah inspiration even offline"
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
        body: String,
        navTarget: String = NAV_TARGET_NOTIFICATIONS,
        navRefId: String = ""
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAV_TARGET, navTarget)
            if (navRefId.isNotBlank()) {
                putExtra(EXTRA_NAV_REF_ID, navRefId)
            }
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
                if (channelId == CHANNEL_COMMUNITY || channelId == CHANNEL_SPIRITUAL) {
                    NotificationCompat.PRIORITY_DEFAULT
                } else {
                    NotificationCompat.PRIORITY_HIGH
                }
            )
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun schedulePrayerAlerts(context: Context, prayers: List<PrayerScheduleItem>) {
        ensureChannels(context)
        prayers.forEachIndexed { index, prayer ->
            if (prayer.name.equals("Jumu'ah", ignoreCase = true)) {
                scheduleJumuahReminder(
                    context = context,
                    prayerTime = prayer.adhanTime,
                    adhan24h = prayer.adhan24h,
                    forceNextWeek = false
                )
            } else {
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
    }

    fun scheduleJumuahReminder(
        context: Context,
        prayerTime: String,
        adhan24h: String,
        forceNextWeek: Boolean = false
    ) {
        val parsed = parse24Hour(adhan24h) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = Calendar.getInstance()
        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, parsed.first)
            set(Calendar.MINUTE, parsed.second)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, -30)
            if (forceNextWeek) {
                add(Calendar.WEEK_OF_YEAR, 1)
            }
            while (get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY || !after(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_TYPE, ALARM_TYPE_JUMUAH_REMINDER)
            putExtra(EXTRA_PRAYER_TIME, prayerTime)
            putExtra(EXTRA_PRAYER_24H, adhan24h)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQ_CODE_JUMUAH,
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

    fun scheduleSinglePrayerAlert(
        context: Context,
        index: Int,
        prayerName: String,
        prayerTime: String,
        adhan24h: String,
        forceTomorrow: Boolean = false
    ) {
        val parsed = parse24Hour(adhan24h) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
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
            putExtra(EXTRA_ALARM_TYPE, ALARM_TYPE_PRAYER)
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
            val showIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val showPendingIntent = PendingIntent.getActivity(
                context,
                4200 + index,
                showIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val alarmInfo = AlarmManager.AlarmClockInfo(triggerCal.timeInMillis, showPendingIntent)
            alarmManager.setAlarmClock(alarmInfo, pendingIntent)
        }.onFailure {
            runCatching {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerCal.timeInMillis,
                    pendingIntent
                )
            }
        }
    }

    fun cancelPrayerAlerts(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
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

    fun scheduleAdhkarAlerts(context: Context, forceTomorrow: Boolean = false) {
        ensureChannels(context)
        scheduleDailySpiritualAlarm(
            context = context,
            requestCode = REQ_CODE_ADHKAR_MORNING,
            alarmType = ALARM_TYPE_ADHKAR_MORNING,
            hour = 6,
            minute = 15,
            forceTomorrow = forceTomorrow
        )
        scheduleDailySpiritualAlarm(
            context = context,
            requestCode = REQ_CODE_ADHKAR_EVENING,
            alarmType = ALARM_TYPE_ADHKAR_EVENING,
            hour = 17,
            minute = 30,
            forceTomorrow = forceTomorrow
        )
    }

    fun cancelAdhkarAlerts(context: Context) {
        cancelSpiritualAlarm(context, REQ_CODE_ADHKAR_MORNING)
        cancelSpiritualAlarm(context, REQ_CODE_ADHKAR_EVENING)
    }

    fun scheduleDawahReminder(context: Context, forceTomorrow: Boolean = false) {
        ensureChannels(context)
        scheduleDailySpiritualAlarm(
            context = context,
            requestCode = REQ_CODE_DAWAH,
            alarmType = ALARM_TYPE_DAWAH,
            hour = 12,
            minute = 45,
            forceTomorrow = forceTomorrow
        )
    }

    fun cancelDawahReminder(context: Context) {
        cancelSpiritualAlarm(context, REQ_CODE_DAWAH)
    }

    fun scheduleDailySpiritualAlarm(
        context: Context,
        requestCode: Int,
        alarmType: String,
        hour: Int,
        minute: Int,
        forceTomorrow: Boolean = false
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = Calendar.getInstance()
        val triggerCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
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
            putExtra(EXTRA_ALARM_TYPE, alarmType)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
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

    private fun cancelSpiritualAlarm(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    fun scheduleEventReminderAlert(
        context: Context,
        eventId: String,
        title: String,
        whenLabel: String,
        location: String,
        triggerAtMillis: Long
    ) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()
        // Remind 30 minutes before start if enough time remains, else 15 seconds from now if event is imminent/today
        val desiredTrigger = (triggerAtMillis - 30L * 60L * 1000L).let { pre ->
            if (pre > now + 5_000L) pre
            else if (triggerAtMillis > now + 5_000L) triggerAtMillis
            else now + 60_000L
        }
        val reqCode = 6000 + (eventId.hashCode() and 0x0FFF)
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_TYPE, ALARM_TYPE_EVENT_REMINDER)
            putExtra(EXTRA_EVENT_ID, eventId)
            putExtra(EXTRA_EVENT_TITLE, title)
            putExtra(EXTRA_EVENT_WHEN, whenLabel)
            putExtra(EXTRA_EVENT_LOCATION, location)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager.cancel(pendingIntent)
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                desiredTrigger,
                pendingIntent
            )
        }
    }

    fun cancelEventReminderAlert(context: Context, eventId: String) {
        val reqCode = 6000 + (eventId.hashCode() and 0x0FFF)
        cancelSpiritualAlarm(context, reqCode)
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
