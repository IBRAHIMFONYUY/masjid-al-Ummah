package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * Coordinates Firebase Cloud Messaging (FCM) topic subscriptions and per-device
 * registration token sync to Firestore so background push notifications work
 * even when the app is completely closed.
 */
object FcmTokenManager {
    const val TOPIC_ANNOUNCEMENTS = "masjid_announcements"
    const val TOPIC_COMMUNITY = "masjid_community"
    const val TOPIC_ADMINS = "masjid_admins"

    private const val TAG = "FcmTokenManager"

    suspend fun syncTopics(feedAlertsEnabled: Boolean, isAdmin: Boolean) {
        val messaging = runCatching { FirebaseMessaging.getInstance() }.getOrNull() ?: return
        runCatching {
            if (feedAlertsEnabled) {
                messaging.subscribeToTopic(TOPIC_ANNOUNCEMENTS).await()
                messaging.subscribeToTopic(TOPIC_COMMUNITY).await()
            } else {
                messaging.unsubscribeFromTopic(TOPIC_ANNOUNCEMENTS).await()
                messaging.unsubscribeFromTopic(TOPIC_COMMUNITY).await()
            }
            if (isAdmin) {
                messaging.subscribeToTopic(TOPIC_ADMINS).await()
            } else {
                messaging.unsubscribeFromTopic(TOPIC_ADMINS).await()
            }
        }.onFailure { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "Topic sync failed: ${err.message}")
        }
    }

    suspend fun syncTokenToFirestore(
        context: Context,
        repository: MasjidRepository,
        isAdmin: Boolean,
        feedAlertsEnabled: Boolean,
        tokenOverride: String? = null
    ): Result<String> {
        if (FirebaseAuth.getInstance().currentUser == null) {
            return Result.failure(IllegalStateException("Not signed in"))
        }
        return try {
            val token = tokenOverride?.takeIf { it.isNotBlank() }
                ?: FirebaseMessaging.getInstance().token.await()
            if (token.isBlank()) {
                return Result.failure(IllegalStateException("Empty FCM token"))
            }
            val deviceId = PrayerTimesService(context.applicationContext).getOrCreateDeviceId()
            repository.upsertFcmToken(
                deviceId = deviceId,
                token = token,
                feedAlertsEnabled = feedAlertsEnabled,
                isAdmin = isAdmin
            ).getOrThrow()
            syncTopics(feedAlertsEnabled = feedAlertsEnabled, isAdmin = isAdmin)
            Result.success(token)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "FCM token sync failed: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun clearOnSignOut(context: Context, repository: MasjidRepository) {
        if (FirebaseAuth.getInstance().currentUser == null) return
        runCatching {
            val messaging = FirebaseMessaging.getInstance()
            messaging.unsubscribeFromTopic(TOPIC_ADMINS).await()
            messaging.unsubscribeFromTopic(TOPIC_ANNOUNCEMENTS).await()
            messaging.unsubscribeFromTopic(TOPIC_COMMUNITY).await()
        }
        runCatching {
            val deviceId = PrayerTimesService(context.applicationContext).getOrCreateDeviceId()
            repository.deleteFcmToken(deviceId)
        }
    }
}
