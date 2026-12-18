package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/**
 * Coordinates Firebase Cloud Messaging (FCM) topic subscriptions and per-device
 * registration token sync to Firestore so role-targeted push notifications work
 * both online and when the app is completely closed.
 */
object FcmTokenManager {
    const val TOPIC_ANNOUNCEMENTS = "masjid_announcements"
    const val TOPIC_COMMUNITY = "masjid_community"
    const val TOPIC_ADMINS = "masjid_admins"

    const val TOPIC_ROLE_MEMBER = "masjid_role_member"
    const val TOPIC_ROLE_VOLUNTEER = "masjid_role_volunteer"
    const val TOPIC_ROLE_EDUCATOR = "masjid_role_educator"
    const val TOPIC_ROLE_TREASURER = "masjid_role_treasurer"

    private const val TAG = "FcmTokenManager"

    fun topicForRole(role: MemberRole): String = when (role) {
        MemberRole.VOLUNTEER -> TOPIC_ROLE_VOLUNTEER
        MemberRole.EDUCATOR -> TOPIC_ROLE_EDUCATOR
        MemberRole.TREASURER -> TOPIC_ROLE_TREASURER
        MemberRole.ADMIN -> TOPIC_ADMINS
        MemberRole.MEMBER -> TOPIC_ROLE_MEMBER
    }

    suspend fun syncTopics(
        feedAlertsEnabled: Boolean,
        isAdmin: Boolean,
        role: MemberRole = if (isAdmin) MemberRole.ADMIN else MemberRole.MEMBER
    ) {
        val messaging = runCatching { FirebaseMessaging.getInstance() }.getOrNull() ?: return
        val effectiveRole = if (isAdmin) MemberRole.ADMIN else role
        runCatching {
            if (feedAlertsEnabled) {
                messaging.subscribeToTopic(TOPIC_ANNOUNCEMENTS).await()
                messaging.subscribeToTopic(TOPIC_COMMUNITY).await()
            } else {
                messaging.unsubscribeFromTopic(TOPIC_ANNOUNCEMENTS).await()
                messaging.unsubscribeFromTopic(TOPIC_COMMUNITY).await()
            }

            if (isAdmin || effectiveRole == MemberRole.ADMIN) {
                messaging.subscribeToTopic(TOPIC_ADMINS).await()
            } else {
                messaging.unsubscribeFromTopic(TOPIC_ADMINS).await()
            }

            val roleTopics = listOf(
                MemberRole.MEMBER to TOPIC_ROLE_MEMBER,
                MemberRole.VOLUNTEER to TOPIC_ROLE_VOLUNTEER,
                MemberRole.EDUCATOR to TOPIC_ROLE_EDUCATOR,
                MemberRole.TREASURER to TOPIC_ROLE_TREASURER
            )
            roleTopics.forEach { (candidateRole, topic) ->
                if (effectiveRole == candidateRole) {
                    messaging.subscribeToTopic(topic).await()
                } else {
                    messaging.unsubscribeFromTopic(topic).await()
                }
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
        role: MemberRole = if (isAdmin) MemberRole.ADMIN else MemberRole.MEMBER,
        tokenOverride: String? = null
    ): Result<String> {
        if (FirebaseAuth.getInstance().currentUser == null) {
            return Result.failure(IllegalStateException("Not signed in"))
        }
        val effectiveRole = if (isAdmin) MemberRole.ADMIN else role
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
                isAdmin = isAdmin,
                role = effectiveRole
            ).getOrThrow()
            syncTopics(feedAlertsEnabled = feedAlertsEnabled, isAdmin = isAdmin, role = effectiveRole)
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
            listOf(
                TOPIC_ADMINS,
                TOPIC_ANNOUNCEMENTS,
                TOPIC_COMMUNITY,
                TOPIC_ROLE_MEMBER,
                TOPIC_ROLE_VOLUNTEER,
                TOPIC_ROLE_EDUCATOR,
                TOPIC_ROLE_TREASURER
            ).forEach { topic ->
                messaging.unsubscribeFromTopic(topic).await()
            }
        }
        runCatching {
            val deviceId = PrayerTimesService(context.applicationContext).getOrCreateDeviceId()
            repository.deleteFcmToken(deviceId)
        }
    }
}
