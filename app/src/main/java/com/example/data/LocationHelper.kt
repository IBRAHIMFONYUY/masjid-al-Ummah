package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class TravelingCityPreset(
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

data class ResolvedGpsLocation(
    val latitude: Double,
    val longitude: Double,
    val city: String,
    val country: String
)

object LocationHelper {

    val popularCities: List<TravelingCityPreset> = listOf(
        TravelingCityPreset("Yaounde", "Cameroon", 3.8480, 11.5021),
        TravelingCityPreset("Douala", "Cameroon", 4.0511, 9.7679),
        TravelingCityPreset("Garoua", "Cameroon", 9.3014, 13.3977),
        TravelingCityPreset("Makkah", "Saudi Arabia", 21.4225, 39.8262),
        TravelingCityPreset("Madinah", "Saudi Arabia", 24.4672, 39.6111),
        TravelingCityPreset("Paris", "France", 48.8566, 2.3522),
        TravelingCityPreset("London", "United Kingdom", 51.5072, -0.1276),
        TravelingCityPreset("Istanbul", "Turkey", 41.0082, 28.9784),
        TravelingCityPreset("Cairo", "Egypt", 30.0444, 31.2357),
        TravelingCityPreset("Dakar", "Senegal", 14.7167, -17.4677),
        TravelingCityPreset("New York", "United States", 40.7128, -74.0060),
        TravelingCityPreset("Kuala Lumpur", "Malaysia", 3.1390, 101.6869)
    )

    fun findPreset(city: String, country: String = ""): TravelingCityPreset? {
        val cleanCity = city.trim()
        if (cleanCity.isBlank()) return null
        val cleanCountry = country.trim()
        return popularCities.firstOrNull { preset ->
            preset.city.equals(cleanCity, ignoreCase = true) &&
                (cleanCountry.isBlank() || preset.country.equals(cleanCountry, ignoreCase = true))
        } ?: popularCities.firstOrNull { it.city.equals(cleanCity, ignoreCase = true) }
    }

    fun hasCoarseLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocationAndCity(context: Context): Result<ResolvedGpsLocation> = withContext(Dispatchers.IO) {
        if (!hasCoarseLocationPermission(context)) {
            return@withContext Result.failure(SecurityException("Location permission not granted."))
        }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return@withContext Result.failure(IllegalStateException("Location service unavailable."))

        val lastBest = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        ).mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }

        val fresh = if (lastBest != null && System.currentTimeMillis() - lastBest.time < 5 * 60 * 1000L) {
            lastBest
        } else {
            val activeProvider = when {
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                else -> null
            }
            if (activeProvider != null) {
                withTimeoutOrNull(8000L) {
                    suspendCancellableCoroutine<Location?> { cont ->
                        runCatching {
                            val cancelSignal = androidx.core.os.CancellationSignal()
                            cont.invokeOnCancellation { cancelSignal.cancel() }
                            LocationManagerCompat.getCurrentLocation(
                                lm,
                                activeProvider,
                                cancelSignal,
                                ContextCompat.getMainExecutor(context)
                            ) { loc ->
                                if (cont.isActive) cont.resume(loc)
                            }
                        }.onFailure {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                } ?: lastBest
            } else {
                lastBest
            }
        }

        val resolvedLoc = fresh
            ?: return@withContext Result.failure(
                IllegalStateException("Unable to detect GPS coordinates yet. Enable device Location or pick a city.")
            )

        val (city, country) = reverseGeocode(context, resolvedLoc.latitude, resolvedLoc.longitude)
        Result.success(
            ResolvedGpsLocation(
                latitude = resolvedLoc.latitude,
                longitude = resolvedLoc.longitude,
                city = city,
                country = country
            )
        )
    }

    @Suppress("DEPRECATION")
    private fun reverseGeocode(context: Context, lat: Double, lon: Double): Pair<String, String> {
        runCatching {
            val geocoder = Geocoder(context, Locale.ENGLISH)
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            val first = addresses?.firstOrNull()
            val city = first?.locality ?: first?.subAdminArea ?: first?.adminArea
            val country = first?.countryName
            if (!city.isNullOrBlank() && !country.isNullOrBlank()) {
                return city to country
            }
        }
        return String.format(Locale.US, "GPS %.2f, %.2f", lat, lon) to "Current Location"
    }
}
