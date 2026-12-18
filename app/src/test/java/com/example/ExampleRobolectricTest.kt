package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.MemberRole
import com.example.data.MosqueInfoData
import com.example.data.PrayerTimesService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `mosque strings and release app check config are non-blank`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Masjid Umar", context.getString(R.string.app_name))
        assertTrue(context.getString(R.string.masjid_phone).contains("+237"))
        assertEquals("info@almidrar.com", context.getString(R.string.masjid_email))
        assertEquals("XG7Q+5J3", context.getString(R.string.masjid_plus_code))
        assertTrue(context.getString(R.string.recaptcha_site_key).isNotBlank())
    }

    @Test
    fun `next prayer countdown computes valid output for default schedule`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val service = PrayerTimesService(context)
        val next = service.computeNextPrayer(MosqueInfoData.prayerSchedule)
        assertNotNull(next)
        assertTrue(next!!.countdownText.matches(Regex("\\d{2}:\\d{2}:\\d{2}")))
        assertTrue(next.shortCountdownText.startsWith("in "))
    }

    @Test
    fun `offline adhkar dawah and role prefs persist locally`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val service = PrayerTimesService(context)
        service.setAdhkarAlertsEnabled(false)
        service.setDawahAlertsEnabled(true)
        service.saveUserRole(MemberRole.TREASURER)
        assertTrue(!service.getAdhkarAlertsEnabled())
        assertTrue(service.getDawahAlertsEnabled())
        assertEquals(MemberRole.TREASURER, service.getSavedRole())
    }
}
