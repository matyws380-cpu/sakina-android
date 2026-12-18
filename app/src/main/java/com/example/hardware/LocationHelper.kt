package com.example.hardware

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import com.example.model.PresetCities
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

data class DetectedCoordinates(
  val latitude: Double,
  val longitude: Double,
  val label: String,
)

@SuppressLint("MissingPermission")
suspend fun fetchLastKnownCoordinates(context: Context): DetectedCoordinates? =
  withContext(Dispatchers.IO) {
    val locationManager =
      context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null

    val providers =
      listOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER,
      )

    var bestLocation: Location? = null
    for (provider in providers) {
      val candidate =
        try {
          if (locationManager.isProviderEnabled(provider)) {
            locationManager.getLastKnownLocation(provider)
          } else null
        } catch (_: SecurityException) {
          null
        } catch (_: Throwable) {
          null
        }
      if (candidate != null && (bestLocation == null || candidate.time > bestLocation.time)) {
        bestLocation = candidate
      }
    }

    val freshCutoffMs = System.currentTimeMillis() - 15L * 60_000L
    val finalLoc =
      if (bestLocation != null && bestLocation.time >= freshCutoffMs) {
        bestLocation
      } else {
        requestActiveLocationFix(context, locationManager) ?: bestLocation
      } ?: return@withContext null

    val label =
      resolveArabicCityLabel(context, finalLoc.latitude, finalLoc.longitude)

    DetectedCoordinates(
      latitude = finalLoc.latitude,
      longitude = finalLoc.longitude,
      label = label,
    )
  }

@SuppressLint("MissingPermission")
private suspend fun requestActiveLocationFix(
  context: Context,
  locationManager: LocationManager,
): Location? {
  val activeProviders = buildList {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      add(LocationManager.FUSED_PROVIDER)
    }
    add(LocationManager.NETWORK_PROVIDER)
    add(LocationManager.GPS_PROVIDER)
  }.filter { provider ->
    runCatching { locationManager.isProviderEnabled(provider) }.getOrDefault(false)
  }

  for (provider in activeProviders) {
    val fix =
      withTimeoutOrNull(4_500L) {
        suspendCancellableCoroutine { cont ->
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            runCatching {
              locationManager.getCurrentLocation(
                provider,
                signal,
                context.mainExecutor,
              ) { loc ->
                if (cont.isActive) cont.resume(loc)
              }
            }.onFailure {
              if (cont.isActive) cont.resume(null)
            }
          } else {
            val listener =
              object : LocationListener {
                override fun onLocationChanged(location: Location) {
                  runCatching { locationManager.removeUpdates(this) }
                  if (cont.isActive) cont.resume(location)
                }
              }
            cont.invokeOnCancellation { runCatching { locationManager.removeUpdates(listener) } }
            runCatching {
              @Suppress("DEPRECATION")
              locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
              if (cont.isActive) cont.resume(null)
            }
          }
        }
      }
    if (fix != null) return fix
  }
  return null
}

private fun resolveArabicCityLabel(context: Context, latitude: Double, longitude: Double): String {
  val geocoded =
    try {
      @Suppress("DEPRECATION")
      val addresses = Geocoder(context, Locale("ar")).getFromLocation(latitude, longitude, 1)
      val addr = addresses?.firstOrNull()
      val cityPart = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
      val countryPart = addr?.countryName
      when {
        !cityPart.isNullOrBlank() && !countryPart.isNullOrBlank() -> "$cityPart"
        !cityPart.isNullOrBlank() -> cityPart
        !countryPart.isNullOrBlank() -> countryPart
        else -> null
      }
    } catch (_: Throwable) {
      null
    }

  if (!geocoded.isNullOrBlank()) return geocoded

  val nearest = PresetCities.findNearestCity(latitude, longitude)
  val distSq =
    (nearest.latitude - latitude) * (nearest.latitude - latitude) +
      (nearest.longitude - longitude) * (nearest.longitude - longitude)
  return if (distSq < 1.2) {
    nearest.arabicName
  } else {
    "بالقرب من ${nearest.arabicName}"
  }
}
