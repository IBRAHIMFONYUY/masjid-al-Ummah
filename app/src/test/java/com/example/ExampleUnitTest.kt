package com.example

import com.example.data.AcademySeedData
import com.example.data.AcademyTopic
import com.example.data.AdhanReciter
import com.example.data.AdhkarDawahData
import com.example.data.AdhkarPeriod
import com.example.data.AppLanguage
import com.example.data.FeedCategory
import com.example.data.FeedPost
import com.example.data.LivePrayerData
import com.example.data.MediaUtils
import com.example.data.MemberRole
import com.example.data.MosqueInfoData
import com.example.data.NoorulBayanData
import com.example.data.NoorulChallenge
import com.example.data.NoorulChallengeType
import com.example.data.QiblaCalculator
import com.example.data.QuranOfflineSurahStatus
import com.example.data.QuranVerseWidgetData
import com.example.data.formatBytesLabel
import com.example.data.toCachedEntities
import com.example.data.toCachedEntity
import com.example.data.toFeedPost
import com.example.data.toLivePrayerData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun qiblaBearing_yaoundeCameroon_isEastNortheast() {
        val bearing = QiblaCalculator.calculateQiblaBearing(3.8480, 11.5021)
        val distanceKm = QiblaCalculator.calculateDistanceKm(3.8480, 11.5021)
        assertTrue("Expected Yaounde Qibla bearing near 54-56 deg, got $bearing", bearing in 52.0..58.0)
        assertEquals("NE", QiblaCalculator.cardinalDirection(bearing))
        assertTrue("Expected Yaounde-Makkah distance ~3640 km, got $distanceKm", distanceKm in 3550..3750)
    }

    @Test
    fun qiblaBearing_londonAndNewYork_areAccurate() {
        val london = QiblaCalculator.calculateQiblaBearing(51.5072, -0.1276)
        val newYork = QiblaCalculator.calculateQiblaBearing(40.7128, -74.0060)
        assertTrue("Expected London Qibla ~119 deg (SE), got $london", london in 116.0..122.0)
        assertEquals("SE", QiblaCalculator.cardinalDirection(london))
        assertTrue("Expected NYC Qibla ~58 deg (NE), got $newYork", newYork in 56.0..61.0)
        assertEquals("NE", QiblaCalculator.cardinalDirection(newYork))
    }

    @Test
    fun qiblaShortestAngularDiff_wrapsAroundZeroSmoothly() {
        assertEquals(20.0, QiblaCalculator.shortestAngularDiff(350.0, 10.0), 1e-6)
        assertEquals(-20.0, QiblaCalculator.shortestAngularDiff(10.0, 350.0), 1e-6)
        assertEquals(0.0, QiblaCalculator.shortestAngularDiff(55.0, 55.0), 1e-6)
    }

    @Test
    fun circularLowPassFilter_doesNotJumpAcrossNorth() {
        val smoothed = QiblaCalculator.lowPassCircularAngle(355f, 5f, alpha = 0.2f)
        assertTrue("Expected smoothed angle near North (355..360 or 0..5), got $smoothed", smoothed >= 354f || smoothed <= 6f)
    }

    @Test
    fun extractYouTubeVideoId_handlesWatchShortShortsLiveAndEmbedUrls() {
        assertEquals("dQw4w9WgXcQ", MediaUtils.extractYouTubeVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", MediaUtils.extractYouTubeVideoId("https://youtu.be/dQw4w9WgXcQ?si=abc"))
        assertEquals("dQw4w9WgXcQ", MediaUtils.extractYouTubeVideoId("https://www.youtube.com/shorts/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", MediaUtils.extractYouTubeVideoId("https://www.youtube.com/live/dQw4w9WgXcQ?feature=share"))
        assertEquals("dQw4w9WgXcQ", MediaUtils.extractYouTubeVideoId("https://m.youtube.com/watch?v=dQw4w9WgXcQ&t=42"))
        assertEquals("dQw4w9WgXcQ", MediaUtils.extractYouTubeVideoId("https://www.youtube.com/embed/dQw4w9WgXcQ"))
        assertNull(MediaUtils.extractYouTubeVideoId("https://example.com/video.mp4"))
        assertNull(MediaUtils.extractYouTubeVideoId(""))
    }

    @Test
    fun youTubeEmbedHtml_includesIframeAndOrigin() {
        val html = MediaUtils.youTubeEmbedHtml("dQw4w9WgXcQ")
        assertTrue(html.contains("<iframe"))
        assertTrue(html.contains("https://www.youtube.com/embed/dQw4w9WgXcQ"))
        assertTrue(html.contains("origin: 'https://com.aistudio.masjidumar.kqzmwx'"))
    }

    @Test
    fun memberRoleCapabilities_matchGovernanceMatrix() {
        assertFalse(MemberRole.MEMBER.isStaff)
        assertFalse(MemberRole.MEMBER.canAccessVolunteerNotices)
        assertFalse(MemberRole.MEMBER.canManagePrograms)
        assertFalse(MemberRole.MEMBER.canReviewFinance)

        assertTrue(MemberRole.VOLUNTEER.isStaff)
        assertTrue(MemberRole.VOLUNTEER.canAccessVolunteerNotices)
        assertFalse(MemberRole.VOLUNTEER.canAccessLeadershipNotices)
        assertFalse(MemberRole.VOLUNTEER.canManagePrograms)
        assertFalse(MemberRole.VOLUNTEER.canReviewFinance)

        assertTrue(MemberRole.EDUCATOR.canAccessVolunteerNotices)
        assertTrue(MemberRole.EDUCATOR.canAccessLeadershipNotices)
        assertTrue(MemberRole.EDUCATOR.canManagePrograms)
        assertFalse(MemberRole.EDUCATOR.canReviewFinance)

        assertTrue(MemberRole.TREASURER.canAccessVolunteerNotices)
        assertTrue(MemberRole.TREASURER.canAccessLeadershipNotices)
        assertFalse(MemberRole.TREASURER.canManagePrograms)
        assertTrue(MemberRole.TREASURER.canReviewFinance)

        assertTrue(MemberRole.ADMIN.canAccessVolunteerNotices)
        assertTrue(MemberRole.ADMIN.canAccessLeadershipNotices)
        assertTrue(MemberRole.ADMIN.canManagePrograms)
        assertTrue(MemberRole.ADMIN.canReviewFinance)
    }

    @Test
    fun adhkarAndQuranWidgetData_areCompleteAndWrapSafely() {
        for (period in AdhkarPeriod.entries) {
            assertTrue("Missing dhikr for $period", AdhkarDawahData.adhkarItems.any { it.period == period })
        }
        assertTrue(AdhkarDawahData.dailyDawahReminders.size >= 5)
        assertTrue(AdhkarDawahData.dawahReminderForToday().title.isNotBlank())

        assertTrue(QuranVerseWidgetData.verses.size >= 10)
        assertTrue(QuranVerseWidgetData.verses.all { it.arabic.isNotBlank() && it.translation.isNotBlank() && it.reference.isNotBlank() })
        val lastIdx = QuranVerseWidgetData.verses.lastIndex
        val next = QuranVerseWidgetData.nextIndex(lastIdx)
        assertTrue(next in QuranVerseWidgetData.verses.indices)
        assertTrue(next != lastIdx)
    }

    @Test
    fun academySeedData_coversAllTopicsWithValidMcqsAndScenarios() {
        val questions = AcademySeedData.starterQuestions
        assertTrue("Expected at least 20 starter questions, got ${questions.size}", questions.size >= 20)
        for (topic in AcademyTopic.entries) {
            val count = questions.count { it.topic == topic.name }
            assertTrue("Expected at least 4 questions for ${topic.name}, got $count", count >= 4)
        }
        questions.forEach { q ->
            assertTrue("Question ${q.id} prompt blank", q.prompt.isNotBlank())
            assertTrue("Question ${q.id} needs >= 3 options", q.options.size >= 3)
            assertTrue(
                "Question ${q.id} correctIndex ${q.correctIndex} out of bounds",
                q.correctIndex in 0 until q.options.size
            )
            assertTrue("Question ${q.id} explanation blank", q.explanation.isNotBlank())
        }
    }

    @Test
    fun appLanguage_resolvesLocalesAndRtlCorrectly() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.FRENCH, AppLanguage.fromCode("FR"))
        assertEquals(AppLanguage.ARABIC, AppLanguage.fromCode("ar"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromCode("unknown"))

        assertFalse(AppLanguage.ENGLISH.isRtl)
        assertFalse(AppLanguage.FRENCH.isRtl)
        assertTrue(AppLanguage.ARABIC.isRtl)
        assertEquals("ar", AppLanguage.ARABIC.resolveLocale().language)
        assertEquals("fr", AppLanguage.FRENCH.resolveLocale().language)
    }

    @Test
    fun roomCacheMappers_preserveFeedPostAndPrayerScheduleFields() {
        val originalPost = FeedPost(
            id = "post_123",
            authorId = "uid_42",
            authorName = "Ustadh Bilal",
            authorRole = MemberRole.EDUCATOR.name,
            category = FeedCategory.HADITH.name,
            title = "Daily Reminder",
            content = "Seek knowledge from the cradle to the grave.",
            likeCount = 12L,
            commentCount = 3L,
            shareCount = 4L,
            dateLabel = "Dec 19, 2026"
        )
        val restoredPost = originalPost.toCachedEntity().toFeedPost()
        assertEquals(originalPost.id, restoredPost.id)
        assertEquals(originalPost.authorId, restoredPost.authorId)
        assertEquals(originalPost.title, restoredPost.title)
        assertEquals(originalPost.content, restoredPost.content)
        assertEquals(originalPost.category, restoredPost.category)
        assertEquals(originalPost.likeCount, restoredPost.likeCount)

        val livePrayer = LivePrayerData(
            city = "Yaounde",
            country = "Cameroon",
            hijriDate = "9 Jumada II 1448 AH",
            gregorianDate = "19 Dec 2026",
            prayers = MosqueInfoData.prayerSchedule,
            isLiveFromApi = true,
            updatedLabel = "Live",
            latitude = 3.848,
            longitude = 11.502
        )
        val restoredPrayer = livePrayer.toCachedEntities().toLivePrayerData()
        assertTrue(restoredPrayer != null)
        assertEquals("Yaounde", restoredPrayer!!.city)
        assertEquals("9 Jumada II 1448 AH", restoredPrayer.hijriDate)
        assertEquals(livePrayer.prayers.size, restoredPrayer.prayers.size)
        assertEquals(livePrayer.prayers.first().name, restoredPrayer.prayers.first().name)
        assertEquals(livePrayer.prayers.first().arabicName, restoredPrayer.prayers.first().arabicName)
        assertEquals(livePrayer.prayers.first().iqamahTime, restoredPrayer.prayers.first().iqamahTime)
        assertFalse(restoredPrayer.isLiveFromApi)
    }

    @Test
    fun noorulBayanData_containsAll28LettersAndFiveUnits() {
        assertEquals(28, NoorulBayanData.alphabet.size)
        assertTrue(NoorulBayanData.alphabet.all { it.exampleWord.isNotBlank() && it.exampleMeaning.isNotBlank() })
        assertTrue(NoorulBayanData.alphabet.count { it.isHeavy } >= 7)
        assertEquals(6, NoorulBayanData.alphabet.count { !it.connectsLeft })

        assertEquals(5, NoorulBayanData.units.size)
        val allLessons = NoorulBayanData.units.flatMap { it.lessons }
        assertTrue("Expected >= 15 lessons, got ${allLessons.size}", allLessons.size >= 15)
        allLessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} has no challenges", lesson.challenges.isNotEmpty())
            lesson.challenges.forEach { c ->
                assertTrue("Challenge ${c.id} arabic blank", c.displayArabic.isNotBlank())
                assertTrue("Challenge ${c.id} tip blank", c.tip.isNotBlank())
                if (c.type == NoorulChallengeType.BUILD_WORD) {
                    assertTrue("Builder ${c.id} missing tiles", c.builderLetters.isNotEmpty())
                } else {
                    assertTrue("Challenge ${c.id} missing options", c.options.size >= 2)
                }
            }
        }

        // Verify complete Al-Fatihah (7 ayat) and Al-Ikhlas (4 ayat) with word-by-word breakdowns
        val fatihah = allLessons.first { it.id == "u5_lesson_0" }
        val ikhlas = allLessons.first { it.id == "u5_lesson_1" }
        assertEquals(7, fatihah.challenges.size)
        assertEquals(4, ikhlas.challenges.size)
        assertTrue(fatihah.challenges.all { it.wordParts.isNotEmpty() && it.quranGlobalAyah != null })
        assertTrue(ikhlas.challenges.all { it.wordParts.isNotEmpty() && it.quranGlobalAyah != null })

        // Verify rapid mixed voice drill generator
        val drill = NoorulBayanData.buildQuickVoiceDrill()
        assertEquals(6, drill.challenges.size)
    }

    @Test
    fun noorulBayanSpeechMatcher_normalizesArabicDiacriticsAndAliases() {
        assertEquals("بسم الله الرحمن الرحيم", NoorulBayanData.normalizeArabicForSpeech("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"))
        assertEquals("احد", NoorulBayanData.normalizeArabicForSpeech("أَحَدٌ"))

        val basmalah = NoorulChallenge(
            id = "test_b",
            type = NoorulChallengeType.SPEAK_REPEAT,
            promptTitle = "Recite",
            displayArabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            spokenText = "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
            transliteration = "Bismillah",
            tip = "Smooth",
            acceptedAnswers = listOf("بسم الله", "bismillah")
        )
        assertTrue(NoorulBayanData.matchSpokenArabic(listOf("بسم الله الرحمن الرحيم"), basmalah))
        assertTrue(NoorulBayanData.matchSpokenArabic(listOf("Bismillah"), basmalah))
        assertFalse(NoorulBayanData.matchSpokenArabic(listOf("سلام عليكم"), basmalah))
    }

    @Test
    fun adhanAndOfflineQuranHelpers_validateCleanly() {
        assertTrue(AdhanReciter.entries.size >= 4)
        AdhanReciter.entries.forEach { reciter ->
            assertTrue(reciter.primaryUrl.startsWith("https://"))
            assertTrue(reciter.localFileName.endsWith(".mp3"))
        }
        val incomplete = QuranOfflineSurahStatus(surahNumber = 1, hasText = true, downloadedAyahs = 3, totalAyahs = 7, sizeBytes = 2048L)
        val complete = QuranOfflineSurahStatus(surahNumber = 1, hasText = true, hasTafsir = true, downloadedAyahs = 7, totalAyahs = 7, sizeBytes = 2_500_000L)
        assertFalse(incomplete.isFullyOffline)
        assertTrue(complete.isFullyOffline)
        assertEquals("2 KB", formatBytesLabel(2048L))
        assertTrue(formatBytesLabel(2_500_000L).contains("MB"))
    }
}

