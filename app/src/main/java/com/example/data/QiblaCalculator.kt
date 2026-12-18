package com.example.data

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object QiblaCalculator {
    const val KAABA_LATITUDE = 21.422487
    const val KAABA_LONGITUDE = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Returns great-circle bearing clockwise from True North in [0.0, 360.0).
     */
    fun calculateQiblaBearing(latitudeDeg: Double, longitudeDeg: Double): Double {
        val phi1 = Math.toRadians(latitudeDeg)
        val phi2 = Math.toRadians(KAABA_LATITUDE)
        val deltaLambda = Math.toRadians(KAABA_LONGITUDE - longitudeDeg)

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        if (x == 0.0 && y == 0.0) return 0.0

        val bearingDeg = Math.toDegrees(atan2(y, x))
        return normalizeDegrees(bearingDeg)
    }

    /**
     * Returns great-circle Haversine distance to Makkah in kilometers.
     */
    fun calculateDistanceKm(latitudeDeg: Double, longitudeDeg: Double): Int {
        val phi1 = Math.toRadians(latitudeDeg)
        val phi2 = Math.toRadians(KAABA_LATITUDE)
        val dPhi = Math.toRadians(KAABA_LATITUDE - latitudeDeg)
        val dLambda = Math.toRadians(KAABA_LONGITUDE - longitudeDeg)

        val a = sin(dPhi / 2.0) * sin(dPhi / 2.0) +
            cos(phi1) * cos(phi2) * sin(dLambda / 2.0) * sin(dLambda / 2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return (EARTH_RADIUS_KM * c).roundToInt()
    }

    fun normalizeDegrees(deg: Double): Double {
        val mod = deg % 360.0
        return if (mod < 0.0) mod + 360.0 else mod
    }

    fun normalizeDegrees(deg: Float): Float {
        val mod = deg % 360f
        return if (mod < 0f) mod + 360f else mod
    }

    /**
     * Shortest signed angular delta from [fromDeg] to [toDeg] in [-180.0, 180.0].
     * Positive means turn clockwise (right); negative means turn counter-clockwise (left).
     */
    fun shortestAngularDiff(fromDeg: Double, toDeg: Double): Double {
        val diff = ((toDeg - fromDeg + 540.0) % 360.0) - 180.0
        return diff
    }

    /**
     * Exponential moving average safe for 0/360 degree wraparound.
     */
    fun lowPassCircularAngle(previousDeg: Float, targetDeg: Float, alpha: Float = 0.18f): Float {
        val prevRad = previousDeg * (PI.toFloat() / 180f)
        val targetRad = targetDeg * (PI.toFloat() / 180f)
        val x = (1f - alpha) * cos(prevRad) + alpha * cos(targetRad)
        val y = (1f - alpha) * sin(prevRad) + alpha * sin(targetRad)
        val smoothed = Math.toDegrees(atan2(y.toDouble(), x.toDouble())).toFloat()
        return normalizeDegrees(smoothed)
    }

    fun cardinalDirection(degrees: Double): String {
        val dirs = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val idx = ((normalizeDegrees(degrees) + 22.5) / 45.0).toInt() % 8
        return dirs[idx]
    }
}
