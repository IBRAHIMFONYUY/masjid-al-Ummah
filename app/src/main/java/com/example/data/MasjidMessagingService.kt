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
                val savedRole = prayerService.getSavedRole()
                val isAdmin = isVerifiedAdminEmail(user.email, user.isEmailVerified) || savedRole == MemberRole.ADMIN
                val repository = MasjidRepository(appContext)
                FcmTokenManager.syncTokenToFirestore(
                    context = appContext,
                    repository = repository,
                    isAdmin = isAdmin,
                    feedAlertsEnabled = feedAlerts,
                    role = savedRole,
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

        val isPersonalDirectAlert = isPersonalDirectAlertType(type)

        val channelId = when (data["channelId"]) {
            NotificationHelper.CHANNEL_PRAYERS -> NotificationHelper.CHANNEL_PRAYERS
            NotificationHelper.CHANNEL_COMMUNITY -> NotificationHelper.CHANNEL_COMMUNITY
            NotificationHelper.CHANNEL_ANNOUNCEMENTS -> NotificationHelper.CHANNEL_ANNOUNCEMENTS
            NotificationHelper.CHANNEL_SPIRITUAL -> NotificationHelper.CHANNEL_SPIRITUAL
            else -> when (type) {
                "FEED_POST", "POST_LIKE", "COMMENT_REPLY" -> NotificationHelper.CHANNEL_COMMUNITY
                "PRAYER" -> NotificationHelper.CHANNEL_PRAYERS
                else -> NotificationHelper.CHANNEL_ANNOUNCEMENTS
            }
        }

        val refId = data["refId"].orEmpty()
        val navTarget = data["navTarget"]?.takeIf { it.isNotBlank() }
            ?: NotificationHelper.navTargetForType(type)

        val notifId = when (type) {
            "ADMIN_APPROVAL" -> 7001
            "ROLE_UPDATED" -> 7002
            "INTERNAL_NOTICE" -> 7100 + (refId.ifBlank { title }).hashCode().and(0x03FF)
            "DONATION_STATUS" -> 8000 + (refId.ifBlank { title }).hashCode().and(0x03FF)
            "ADMIN_ALERT", "IMAM_REQUEST" -> 7200 + (refId.ifBlank { title }).hashCode().and(0x03FF)
            "IMAM_REPLY", "POST_LIKE", "COMMENT_REPLY" -> 9500 + (refId.ifBlank { title }).hashCode().and(0x03FF)
            "ANNOUNCEMENT" -> 1000 + (refId.ifBlank { title }).hashCode().and(0x0FFF)
            "CAMPAIGN" -> 2000 + (refId.ifBlank { title }).hashCode().and(0x0FFF)
            "FEED_POST" -> 5000 + (refId.ifBlank { title }).hashCode().and(0x0FFF)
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
                body = body,
                navTarget = navTarget,
                navRefId = refId
            )
        }
    }

    internal companion object {
        private const val TAG = "MasjidMessagingService"

        fun isPersonalDirectAlertType(type: String): Boolean = when (type.uppercase()) {
            "ADMIN_APPROVAL",
            "DONATION_STATUS",
            "ADMIN_ALERT",
            "ROLE_UPDATED",
            "INTERNAL_NOTICE",
            "IMAM_REPLY",
            "IMAM_REQUEST",
            "POST_LIKE",
            "COMMENT_REPLY" -> true
            else -> false
        }
    }
}
