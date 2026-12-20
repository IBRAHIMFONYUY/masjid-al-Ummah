package com.example

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppNotification
import com.example.data.AppNotificationType
import com.example.data.CloudinaryService
import com.example.data.FeedComment
import com.example.data.FeedMediaType
import com.example.data.FeedPost
import com.example.data.FundType
import com.example.data.IslamicCalendarHelper
import com.example.data.LocationHelper
import com.example.data.MasjidLocalDatabase
import com.example.data.MediaUtils
import com.example.data.NoorulBayanData
import com.example.data.NoorulChallenge
import com.example.data.NoorulChallengeType
import com.example.data.NotificationHelper
import com.example.data.PaymentMethod
import com.example.data.PrayerAlarmReceiver
import com.example.data.PrayerTimesService
import com.example.data.QiblaCalculator
import com.example.data.toCachedEntity
import com.example.data.toFeedPost
import com.example.ui.components.CommentSortMode
import com.example.ui.components.FeedBookmarksStore
import com.example.ui.components.computeZakatBreakdown
import com.example.ui.components.extractTransactionRef
import com.example.ui.components.formatMoneyFromCents
import com.example.ui.components.groupFeedCommentsIntoThreads
import com.example.ui.screens.ArabicSpeechHelper
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RegressionFlowsTest {

    @Test
    fun feedComments_threadGroupingSortsTopNewestAndHandlesOrphans() {
        val parentLow = FeedComment(
            id = "c1",
            postId = "p1",
            authorId = "u1",
            authorName = "Amina",
            text = "JazakAllah Khair",
            likeCount = 1L,
            createdAt = Timestamp(2000L, 0)
        )
        val parentPopular = FeedComment(
            id = "c2",
            postId = "p1",
            authorId = "u2",
            authorName = "Musa",
            text = "Very helpful reminder!",
            likeCount = 4L,
            createdAt = Timestamp(1000L, 0)
        )
        val replyToPopular = FeedComment(
            id = "c3",
            postId = "p1",
            authorId = "u3",
            authorName = "Fatima",
            text = "Ameen!",
            parentCommentId = "c2",
            replyToName = "Musa",
            createdAt = Timestamp(1500L, 0)
        )
        val orphanReply = FeedComment(
            id = "c4",
            postId = "p1",
            authorId = "u4",
            authorName = "Zayd",
            text = "Follow up on earlier comment",
            parentCommentId = "deleted_parent",
            replyToName = "Someone",
            createdAt = Timestamp(3000L, 0)
        )

        val all = listOf(parentLow, parentPopular, replyToPopular, orphanReply)

        val (topRoots, topReplies) = groupFeedCommentsIntoThreads(all, CommentSortMode.TOP)
        assertEquals(3, topRoots.size)
        assertEquals("c2", topRoots.first().id) // 4 likes + 1 reply = score 5
        assertEquals(listOf("c3"), topReplies["c2"]?.map { it.id })
        assertTrue("Orphan reply should surface as root", topRoots.any { it.id == "c4" })

        val (newestRoots, _) = groupFeedCommentsIntoThreads(all, CommentSortMode.NEWEST)
        assertEquals(listOf("c4", "c1", "c2"), newestRoots.map { it.id })
    }

    @Test
    fun offlineFeedCacheAndBookmarks_persistAndClearCleanly() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, MasjidLocalDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.localDao()
            val samplePost = FeedPost(
                id = "post_offline_1",
                authorId = "uid_1",
                authorName = "Imam Yusuf",
                title = "Jumu'ah Reminder",
                content = "Recite Surah Al-Kahf on Friday.",
                mediaType = FeedMediaType.IMAGE.name,
                mediaUrl = "https://example.org/banner.jpg",
                imageBase64 = "abc123base64",
                likeCount = 9L,
                commentCount = 2L,
                createdAt = Timestamp(5000L, 0)
            )
            dao.replaceFeedPosts(listOf(samplePost.toCachedEntity()))
            val restored = dao.getCachedFeedPostsOnce().map { it.toFeedPost() }
            assertEquals(1, restored.size)
            assertEquals("abc123base64", restored.first().imageBase64)
            assertEquals("Jumu'ah Reminder", restored.first().title)

            dao.clearFeedPosts()
            assertTrue(dao.getCachedFeedPostsOnce().isEmpty())
        } finally {
            db.close()
        }

        FeedBookmarksStore.toggleBookmark(context, "post_offline_1")
        assertTrue("post_offline_1" in FeedBookmarksStore.observeSavedPostIds(context).first())
        FeedBookmarksStore.toggleBookmark(context, "post_offline_1")
        assertFalse("post_offline_1" in FeedBookmarksStore.observeSavedPostIds(context).first())
    }

    @Test
    fun noorulBayan_quizIntegrityAndSpeechFallbackMatchWorkReliably() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Speech helper lifecycle does not crash offline / without Google TTS engine
        val speechHelper = ArabicSpeechHelper(context)
        speechHelper.speakArabic("بِسْمِ اللَّهِ", fallbackLatin = "Bismillah", slow = true)
        speechHelper.stopAyahAudio()
        speechHelper.release()

        // Quiz structure integrity across all units
        val challenges = NoorulBayanData.units.flatMap { it.lessons }.flatMap { it.challenges }
        assertTrue(challenges.isNotEmpty())
        challenges.forEach { challenge ->
            when (challenge.type) {
                NoorulChallengeType.BUILD_WORD -> {
                    assertTrue("Builder tiles missing for ${challenge.id}", challenge.builderLetters.isNotEmpty())
                    assertTrue(challenge.correctOption.isNotBlank())
                }
                NoorulChallengeType.IDENTIFY_MEANING,
                NoorulChallengeType.LISTEN_CHOOSE -> {
                    assertTrue("Options missing for ${challenge.id}", challenge.options.size >= 2)
                    assertTrue(
                        "Correct option '${challenge.correctOption}' not in options for ${challenge.id}",
                        challenge.correctOption in challenge.options
                    )
                }
                NoorulChallengeType.SPEAK_REPEAT -> {
                    assertTrue(challenge.spokenText.isNotBlank())
                }
            }
        }

        // Partial Ayah overlap & transliteration fallback matching
        val fatihahAyah2 = NoorulChallenge(
            id = "fatihah_2",
            type = NoorulChallengeType.SPEAK_REPEAT,
            promptTitle = "Recite Ayah 2",
            displayArabic = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            spokenText = "الحمد لله رب العالمين",
            transliteration = "Alhamdulillahi Rabbil Alameen",
            tip = "Clear pronouncing of Ayn",
            acceptedAnswers = listOf("الحمد لله رب العالمين", "alhamdulillahi")
        )
        assertTrue(NoorulBayanData.matchSpokenArabic(listOf("الحمد لله رب"), fatihahAyah2))
        assertTrue(NoorulBayanData.matchSpokenArabic(listOf("Alhamdulillahi"), fatihahAyah2))
        assertFalse(NoorulBayanData.matchSpokenArabic(listOf("random words"), fatihahAyah2))
    }

    @Test
    fun giveAndZakatFlows_computeNisabAndParseReceiptsAccurately() {
        val nisabXaf = 500_000.0
        val below = computeZakatBreakdown(
            cash = 350_000.0,
            goldAndSilver = 100_000.0,
            investments = 100_000.0,
            debts = 100_000.0,
            nisabAmount = nisabXaf
        )
        assertEquals(450_000.0, below.netZakatable, 0.01)
        assertFalse(below.meetsNisab)
        assertEquals(0.0, below.zakatDue, 0.01)

        val above = computeZakatBreakdown(
            cash = 1_200_000.0,
            goldAndSilver = 300_000.0,
            investments = 500_000.0,
            debts = 200_000.0,
            nisabAmount = nisabXaf
        )
        assertEquals(1_800_000.0, above.netZakatable, 0.01)
        assertTrue(above.meetsNisab)
        assertEquals(45_000.0, above.zakatDue, 0.01)

        // Safe clamping on negative entries
        val clamped = computeZakatBreakdown(-100.0, 0.0, 0.0, 50.0, 100.0)
        assertEquals(0.0, clamped.netZakatable, 0.01)
        assertFalse(clamped.meetsNisab)

        // Receipt ref parsing
        assertEquals("882736451", extractTransactionRef("MTN MoMo: Transfer of 25000 XAF TxID: 882736451 successful"))
        assertEquals("MP251219.1042.C88211", extractTransactionRef("Orange Money Ref MP251219.1042.C88211 confirmed"))
        assertEquals("", extractTransactionRef("No reference here"))

        // Currency formatting
        assertTrue(formatMoneyFromCents(2_500_000L, "XAF").endsWith("FCFA"))
        assertTrue(formatMoneyFromCents(2_500L, "USD").contains("$25.00"))
        assertTrue(FundType.entries.contains(FundType.ZAKAT_AL_MAL))
        assertTrue(PaymentMethod.entries.contains(PaymentMethod.ORANGE_MONEY))
    }

    @Test
    fun notificationsAndDynamicLocationAndCalendar_workEndToEnd() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Notification type parsing & defaults
        assertEquals(AppNotificationType.POST_LIKE, AppNotificationType.safeValueOf("POST_LIKE"))
        assertEquals(AppNotificationType.DONATION_STATUS, AppNotificationType.safeValueOf("DONATION_STATUS"))
        assertEquals(AppNotificationType.SYSTEM, AppNotificationType.safeValueOf("UNKNOWN"))
        val note = AppNotification(id = "n1", title = "Test", body = "Body")
        assertFalse(note.read)

        // Event reminder alarm scheduling & cancellation
        val eventId = "evt_jumuah_1"
        val reqCode = 6000 + (eventId.hashCode() and 0x0FFF)
        NotificationHelper.scheduleEventReminderAlert(
            context = context,
            eventId = eventId,
            title = "Friday Khutbah",
            whenLabel = "Fri · 12:30 PM",
            location = "Main Hall",
            triggerAtMillis = System.currentTimeMillis() + 7_200_000L
        )
        val scheduled = PendingIntent.getBroadcast(
            context,
            reqCode,
            Intent(context, PrayerAlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNotNull("Event reminder PendingIntent should exist", scheduled)

        NotificationHelper.cancelEventReminderAlert(context, eventId)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        assertNotNull(alarmManager)

        // Location presets & Qibla sanity
        assertTrue(LocationHelper.popularCities.size >= 8)
        assertEquals("Paris", LocationHelper.findPreset("paris", "France")?.city)
        assertEquals("Douala", LocationHelper.findPreset("douala")?.city)
        assertNull(LocationHelper.findPreset("UnknownCityNowhere"))
        LocationHelper.popularCities.forEach { preset ->
            assertTrue(preset.latitude in -90.0..90.0)
            assertTrue(preset.longitude in -180.0..180.0)
            val bearing = QiblaCalculator.calculateQiblaBearing(preset.latitude, preset.longitude)
            assertTrue(bearing in 0.0..360.0)
        }

        val prayerService = PrayerTimesService(context)
        prayerService.clearAllLocalPrefs()
        assertFalse(prayerService.isUsingGpsLocation())
        assertNull(prayerService.getSavedCoordinates())

        // Offline coordinate persistence across restarts/fallbacks
        prayerService.fetchPrayerTimesByCoordinates(
            latitude = 48.8566,
            longitude = 2.3522,
            resolvedCity = "Paris",
            resolvedCountry = "France",
            fromGps = true
        )
        assertTrue(prayerService.isUsingGpsLocation())
        val cachedAfterGps = prayerService.getCachedOrFallbackPrayerData()
        assertEquals("Paris", cachedAfterGps.city)
        assertEquals(48.8566, cachedAfterGps.latitude, 0.25)
        assertEquals(2.3522, cachedAfterGps.longitude, 0.25)
        prayerService.clearAllLocalPrefs()

        // Friday Jumu'ah weekly reminder alarm scheduling
        NotificationHelper.scheduleJumuahReminder(context, "1:00 PM", "12:30")
        val jumuahPi = PendingIntent.getBroadcast(
            context,
            4005,
            Intent(context, PrayerAlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNotNull("Jumu'ah weekly reminder PendingIntent should exist", jumuahPi)

        // Islamic calendar grid generation & event start time parsing
        val monthDays = IslamicCalendarHelper.buildMonthDays(2026, 2)
        assertTrue(monthDays.size == 35 || monthDays.size == 42)
        assertTrue(monthDays.all { it.hijriDay in 1..30 && it.hijriYear > 1400 })
        val eventMillis = IslamicCalendarHelper.parseEventStartMillis("Dec 25, 2026", "1:30 PM")
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = eventMillis }
        assertEquals(13, cal.get(java.util.Calendar.HOUR_OF_DAY))
        assertEquals(30, cal.get(java.util.Calendar.MINUTE))
    }

    @Test
    fun cloudinaryMediaCdn_optimizesUrlsAndParsesSecureUrlSafely() {
        assertEquals("nc7iqf5b", CloudinaryService.CLOUD_NAME)
        assertEquals("feed_uploads", CloudinaryService.UPLOAD_PRESET)
        assertEquals(
            "https://api.cloudinary.com/v1_1/nc7iqf5b/auto/upload",
            CloudinaryService.UPLOAD_ENDPOINT
        )

        val imageJson = """
            {
              "secure_url": "https://res.cloudinary.com/nc7iqf5b/image/upload/v1734640000/masjidul_umar/feed/photo.jpg",
              "resource_type": "image",
              "bytes": 245120
            }
        """.trimIndent()
        val parsedImage = CloudinaryService.parseUploadResponse(imageJson).getOrThrow()
        assertEquals(
            "https://res.cloudinary.com/nc7iqf5b/image/upload/f_auto,q_auto/v1734640000/masjidul_umar/feed/photo.jpg",
            parsedImage.optimizedUrl
        )
        // Idempotent optimization
        assertEquals(parsedImage.optimizedUrl, MediaUtils.optimizeCloudinaryUrl(parsedImage.optimizedUrl))

        val videoJson = """
            {
              "secure_url": "https://res.cloudinary.com/nc7iqf5b/video/upload/v1734640000/masjidul_umar/feed/khutbah.mov",
              "resource_type": "video",
              "bytes": 4120000
            }
        """.trimIndent()
        val parsedVideo = CloudinaryService.parseUploadResponse(videoJson).getOrThrow()
        assertEquals(
            "https://res.cloudinary.com/nc7iqf5b/video/upload/f_auto,q_auto,w_720,c_limit/v1734640000/masjidul_umar/feed/khutbah.mov",
            parsedVideo.optimizedUrl
        )
        assertEquals(parsedVideo.optimizedUrl, MediaUtils.optimizeCloudinaryVideoUrl(parsedVideo.optimizedUrl))
        assertEquals(
            "https://res.cloudinary.com/nc7iqf5b/video/upload/so_0,f_auto,q_auto,w_720,c_limit/v1734640000/masjidul_umar/feed/khutbah.jpg",
            MediaUtils.cloudinaryVideoPosterUrl(parsedVideo.optimizedUrl)
        )

        // Audio upload response keeps raw secure_url (even when Cloudinary reports resource_type="video")
        val audioJson = """
            {
              "secure_url": "https://res.cloudinary.com/nc7iqf5b/video/upload/v1734640000/masjidul_umar/feed/friday_sermon.mp3",
              "resource_type": "video",
              "format": "mp3",
              "is_audio": true,
              "bytes": 6250000
            }
        """.trimIndent()
        val parsedAudio = CloudinaryService.parseUploadResponse(audioJson).getOrThrow()
        assertEquals("audio", parsedAudio.resourceType)
        assertEquals(
            "https://res.cloudinary.com/nc7iqf5b/video/upload/v1734640000/masjidul_umar/feed/friday_sermon.mp3",
            parsedAudio.optimizedUrl
        )
        assertFalse(parsedAudio.optimizedUrl.contains("w_720"))

        // Error payload handling
        val errorJson = """{"error":{"message":"Upload preset not found"}}"""
        assertTrue(CloudinaryService.parseUploadResponse(errorJson).isFailure)

        // Non-Cloudinary URLs remain untouched
        val externalUrl = "https://example.com/photo.jpg"
        assertEquals(externalUrl, MediaUtils.optimizeCloudinaryUrl(externalUrl))
    }

    @Test
    fun notificationDeepLinkingAndPersonalAlertFilters_workAccurately() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Personal alert filtering keeps Imam replies, social likes/replies, and donations unmuted
        assertTrue(com.example.data.MasjidMessagingService.isPersonalDirectAlertType("IMAM_REPLY"))
        assertTrue(com.example.data.MasjidMessagingService.isPersonalDirectAlertType("IMAM_REQUEST"))
        assertTrue(com.example.data.MasjidMessagingService.isPersonalDirectAlertType("POST_LIKE"))
        assertTrue(com.example.data.MasjidMessagingService.isPersonalDirectAlertType("COMMENT_REPLY"))
        assertTrue(com.example.data.MasjidMessagingService.isPersonalDirectAlertType("DONATION_STATUS"))
        assertFalse(com.example.data.MasjidMessagingService.isPersonalDirectAlertType("FEED_POST"))
        assertFalse(com.example.data.MasjidMessagingService.isPersonalDirectAlertType("ANNOUNCEMENT"))

        // Explicit PendingIntent deep-link parsing & clearing
        val explicitIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(NotificationHelper.EXTRA_NAV_TARGET, NotificationHelper.NAV_TARGET_IMAM_INBOX)
            putExtra(NotificationHelper.EXTRA_NAV_REF_ID, "req_42")
        }
        val parsedExplicit = NotificationHelper.parseDeepLink(explicitIntent)
        assertNotNull(parsedExplicit)
        assertEquals(NotificationHelper.NAV_TARGET_IMAM_INBOX, parsedExplicit?.target)
        assertEquals("req_42", parsedExplicit?.refId)
        NotificationHelper.clearDeepLinkExtras(explicitIntent)
        assertNull(NotificationHelper.parseDeepLink(explicitIntent))

        // Raw FCM killed-app launcher intent extras fallback (type + refId)
        val fcmIntent = Intent(context, MainActivity::class.java).apply {
            putExtra("type", "DONATION_STATUS")
            putExtra("refId", "don_99")
        }
        val parsedFcm = NotificationHelper.parseDeepLink(fcmIntent)
        assertEquals(NotificationHelper.NAV_TARGET_BAITUL_MAL, parsedFcm?.target)
        assertEquals("don_99", parsedFcm?.refId)

        assertEquals(NotificationHelper.NAV_TARGET_IMAM_INBOX, NotificationHelper.navTargetForType("IMAM_REQUEST"))
        assertEquals(NotificationHelper.NAV_TARGET_FEED, NotificationHelper.navTargetForType("FEED_POST"))
        assertEquals(NotificationHelper.NAV_TARGET_CALENDAR, NotificationHelper.navTargetForType("EVENT_REMINDER"))
        assertEquals(NotificationHelper.NAV_TARGET_NOTIFICATIONS, NotificationHelper.navTargetForType("POST_LIKE"))
    }
}
