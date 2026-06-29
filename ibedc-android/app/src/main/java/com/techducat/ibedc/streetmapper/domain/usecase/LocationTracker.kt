package com.techducat.ibedc.streetmapper.domain.usecase

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "LocationTracker"

/** Speed cap matching legacy terminate() logic: 15 km/h = 15000/3600 m/s */
private const val MAX_SPEED_MS = 15_000f / 3_600f

data class GpsPoint(val latitude: Double, val longitude: Double)

sealed class LocationEvent {
    data class Point(val point: GpsPoint) : LocationEvent()
    object SpeedExceeded : LocationEvent()          // replaces terminate() call
    object ProviderDisabled : LocationEvent()
    object ProviderEnabled : LocationEvent()
}

/**
 * Coroutine-based GPS collector.
 *
 * Replaces:
 *  - Legacy LocationManager + LocationListener inner class
 *  - isRecording boolean flag
 *  - savedPoints StringBuilder accumulation
 *  - count / MAX_COUNT guard
 *  - distanceTraveled accumulation
 *  - AsyncTask network calls chained from onPostExecute
 */
@Singleton
class LocationTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedClient: FusedLocationProviderClient
) {
    companion object {
        const val MAX_POINTS = 100_000          // matches legacy MAX_COUNT
        private const val INTERVAL_MS = 1_000L
        private const val MIN_DISTANCE_M = 0.5f
    }

    /**
     * Emits [LocationEvent]s while recording is active.
     * Caller should call Flow.collect() inside a coroutine scope tied to the
     * recording session lifecycle (e.g. a viewModelScope).
     */
    fun recordingFlow(): Flow<LocationEvent> = callbackFlow {
        if (!hasPermission()) {
            close(SecurityException("Location permission not granted"))
            return@callbackFlow
        }

        var count = 0
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, INTERVAL_MS)
            .setMinUpdateDistanceMeters(MIN_DISTANCE_M)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location: Location = result.lastLocation ?: return

                if (location.hasSpeed() && location.speed > MAX_SPEED_MS) {
                    trySend(LocationEvent.SpeedExceeded)
                    return
                }

                if (count >= MAX_POINTS) return

                count++
                trySend(LocationEvent.Point(GpsPoint(location.latitude, location.longitude)))
                Log.d(TAG, "Point $count: ${location.latitude},${location.longitude}")
            }

            override fun onLocationAvailability(availability: LocationAvailability) {
                if (!availability.isLocationAvailable) {
                    trySend(LocationEvent.ProviderDisabled)
                } else {
                    trySend(LocationEvent.ProviderEnabled)
                }
            }
        }

        fusedClient.requestLocationUpdates(request, callback, context.mainLooper)
        Log.i(TAG, "GPS recording started")

        awaitClose {
            fusedClient.removeLocationUpdates(callback)
            Log.i(TAG, "GPS recording stopped")
        }
    }

    private fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
}
