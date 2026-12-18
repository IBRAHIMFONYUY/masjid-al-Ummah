package com.example.data

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Receives Firebase Cloud Messaging pushes even when the app is closed or backgrounded,
 * and keeps refreshed registration tokens synced to Firestore.
 */
class MasjidMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        if (token.isBlank()) return
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val appContext = applicationContext
        serviceScope.launch {
            runCatching {
                val prayerService = PrayerTimesService(appContext)
                val feedAlerts = prayerService.getFeedAlertsEnabled()
                val isAdmin = isVerifiedAdminEmail(user.email, user.isEmailVerified)
                val repository = MasjidRepository(appContext)
                FcmTokenManager.syncTokenToFirestore(
                    context = appContext,
                    repository = repository,
                    isAdmin = isAdmin,
                    feedAlertsEnabled = feedAlerts,
                    tokenOverride = token
                )
            }.onFailure { err ->
                Log.w(TAG, "Failed to persist refreshed FCM token: ${err.message}")
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val data = remoteMessage.data
        val type = data["type"].orEmpty()
        val title = remoteMessage.notification?.title
            ?: data["title"]
            ?: "Masjidul Umar"
        val body = remoteMessage.notification?.body
            ?: data["body"]
            ?: return

        val isPersonalDirectAlert = type == "ADMIN_APPROVAL" ||
            type == "DONATION_STATUS" ||
            type == "ADMIN_ALERT"

        val channelId = when (data["channelId"]) {
            NotificationHelper.CHANNEL_PRAYERS -> NotificationHelper.CHANNEL_PRAYERS
            NotificationHelper.CHANNEL_COMMUNITY -> NotificationHelper.CHANNEL_COMMUNITY
            NotificationHelper.CHANNEL_ANNOUNCEMENTS -> NotificationHelper.CHANNEL_ANNOUNCEMENTS
            else -> when (type) {
                "FEED_POST" -> NotificationHelper.CHANNEL_COMMUNITY
                "PRAYER" -> NotificationHelper.CHANNEL_PRAYERS
                else -> NotificationHelper.CHANNEL_ANNOUNCEMENTS
            }
        }

        val notifId = when (type) {
            "ADMIN_APPROVAL" -> 7001
            "DONATION_STATUS" -> 8000 + (data["refId"] ?: title).hashCode().and(0x03FF)
            "ADMIN_ALERT" -> 7200 + (data["refId"] ?: title).hashCode().and(0x03FF)
            "ANNOUNCEMENT" -> 1000 + (data["refId"] ?: title).hashCode().and(0x0FFF)
            "CAMPAIGN" -> 2000 + (data["refId"] ?: title).hashCode().and(0x0FFF)
            "FEED_POST" -> 5000 + (data["refId"] ?: title).hashCode().and(0x0FFF)
            else -> 6000 + (remoteMessage.messageId ?: title).hashCode().and(0x0FFF)
        }

        val appContext = applicationContext
        serviceScope.launch {
            if (!isPersonalDirectAlert) {
                val allowed = runCatching { PrayerTimesService(appContext).getFeedAlertsEnabled() }
                    .getOrDefault(true)
                if (!allowed) return@launch
            }
            NotificationHelper.showNotification(
                context = appContext,
                channelId = channelId,
                notificationId = notifId,
                title = title,
                body = body
            )
        }
    }

    private companion object {
        const val TAG = "MasjidMessagingService"
    }
}
