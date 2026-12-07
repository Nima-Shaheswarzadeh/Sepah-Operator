package com.example.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class CapturedLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float?,
    val label: String?
)

sealed interface LocationFetchResult {
    data class Success(val location: CapturedLocation) : LocationFetchResult
    data class Error(val messageFa: String, val messageEn: String) : LocationFetchResult
}

class LocationHelper(private val context: Context) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context.applicationContext)
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    @SuppressLint("MissingPermission")
    suspend fun fetchLocation(): LocationFetchResult = withContext(Dispatchers.IO) {
        val gpsEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
        val networkEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)

        // 1. Try Play Services FusedLocationProvider with strict timeout so it never hangs
        var location: Location? = withTimeoutOrNull(4_500L) {
            runCatching { getFusedCurrentLocation() }.getOrNull()
        }

        if (location == null) {
            location = withTimeoutOrNull(2_000L) {
                runCatching { getFusedLastLocation() }.getOrNull()
            }
        }

        // 2. Native Android LocationManager fallback (essential for emulators & non-GMS phones)
        if (location == null) {
            location = getBestLastKnownFromManager()
        }

        if (location == null && (gpsEnabled || networkEnabled)) {
            location = withTimeoutOrNull(5_500L) {
                requestSingleFromManager(gpsEnabled = gpsEnabled, networkEnabled = networkEnabled)
            }
        }

        if (location == null) {
            return@withContext if (!gpsEnabled && !networkEnabled) {
                LocationFetchResult.Error(
                    messageFa = "مکان‌یاب (GPS) گوشی خاموش است؛ آن را روشن کنید یا مختصات را دستی بنویسید.",
                    messageEn = "Device GPS/Location is turned off; enable it or enter coordinates manually."
                )
            } else {
                LocationFetchResult.Error(
                    messageFa = "دریافت سیگنال GPS زمان‌بر شد؛ در فضای باز دوباره بزنید یا دستی وارد کنید.",
                    messageEn = "Could not lock GPS signal in time; retry outdoors or enter manually."
                )
            }
        }

        val label = withTimeoutOrNull(2_500L) {
            reverseGeocodeLabel(location.latitude, location.longitude)
        }
        LocationFetchResult.Success(
            CapturedLocation(
                latitude = location.latitude,
                longitude = location.longitude,
                accuracy = if (location.hasAccuracy()) location.accuracy else null,
                label = label
            )
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun getFusedCurrentLocation(): Location? = suspendCancellableCoroutine { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }
        fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
            .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getFusedLastLocation(): Location? = suspendCancellableCoroutine { cont ->
        fusedClient.lastLocation
            .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownFromManager(): Location? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        return providers.mapNotNull { provider ->
            runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private suspend fun requestSingleFromManager(
        gpsEnabled: Boolean,
        networkEnabled: Boolean
    ): Location? = suspendCancellableCoroutine { cont ->
        val provider = when {
            networkEnabled -> LocationManager.NETWORK_PROVIDER
            gpsEnabled -> LocationManager.GPS_PROVIDER
            else -> {
                cont.resume(null)
                return@suspendCancellableCoroutine
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val cancellationSignal = android.os.CancellationSignal()
            cont.invokeOnCancellation { cancellationSignal.cancel() }
            runCatching {
                locationManager.getCurrentLocation(
                    provider,
                    cancellationSignal,
                    context.mainExecutor
                ) { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { locationManager.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }
                override fun onProviderDisabled(provider: String) = Unit
                override fun onProviderEnabled(provider: String) = Unit
            }
            cont.invokeOnCancellation {
                runCatching { locationManager.removeUpdates(listener) }
            }
            runCatching {
                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeLabel(lat: Double, lng: Double): String? {
        if (!Geocoder.isPresent()) return null
        return runCatching {
            val geocoder = Geocoder(context, Locale("fa", "IR"))
            val addresses: List<android.location.Address>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lng, 1) { list ->
                        if (cont.isActive) cont.resume(list)
                    }
                }
            } else {
                geocoder.getFromLocation(lat, lng, 1)
            }
            val addr = addresses?.firstOrNull() ?: return@runCatching null
            listOfNotNull(
                addr.subLocality,
                addr.thoroughfare,
                addr.locality ?: addr.subAdminArea,
                addr.adminArea
            ).distinct().take(3).joinToString("، ").ifBlank { null }
        }.getOrNull()
    }
}
