package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Restores scheduled prayer reminders after device reboot, app update,
 * manual clock change, or timezone shift.
 */
class PrayerBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val supported = action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        if (!supported) return

        val appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val prayerService = PrayerTimesService(appContext)
                if (prayerService.getPrayerAlertsEnabled()) {
                    val data = prayerService.getCachedOrFallbackPrayerData()
                    NotificationHelper.schedulePrayerAlerts(appContext, data.prayers)
                    Log.i(TAG, "Rescheduled ${data.prayers.size} prayer alerts after $action")
                }
                if (prayerService.getAdhkarAlertsEnabled()) {
                    NotificationHelper.scheduleAdhkarAlerts(appContext)
                }
                if (prayerService.getDawahAlertsEnabled()) {
                    NotificationHelper.scheduleDawahReminder(appContext)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Could not reschedule alerts after $action: ${e.message}")
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        const val TAG = "PrayerBootReceiver"
    }
}
