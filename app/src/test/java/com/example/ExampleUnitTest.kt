package com.example

import com.example.data.QiblaCalculator
import org.junit.Assert.assertEquals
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
}
