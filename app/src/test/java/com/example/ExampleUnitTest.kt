package com.example

import com.example.data.AcademySeedData
import com.example.data.AcademyTopic
import com.example.data.AdhkarDawahData
import com.example.data.AdhkarPeriod
import com.example.data.MediaUtils
import com.example.data.MemberRole
import com.example.data.QiblaCalculator
import com.example.data.QuranVerseWidgetData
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
        assertTrue(html.contains("origin=https://www.youtube.com"))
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
}

