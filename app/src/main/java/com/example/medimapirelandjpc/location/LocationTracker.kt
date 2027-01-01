package com.example.medimapirelandjpc.location

import android.annotation.SuppressLint
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// Retrieves the device's current location
class LocationTracker(
    private val locationClient: FusedLocationProviderClient
) : LocationService {

    // Location permission must be checked before collecting
    @SuppressLint("MissingPermission")
    override fun getLocationFlow(): Flow<Location?> = callbackFlow {

        // Configure location accuracy and update intervals
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10000L
        )
            .setWaitForAccurateLocation(false)
            .setMinUpdateIntervalMillis(2000L)
            .build()

        // Receive location updates
        val locationCallback = object : LocationCallback() {

            override fun onLocationResult(
                result: LocationResult
            ) {
                trySend(result.lastLocation)
            }
        }

        // Request location updates
        try {
            locationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            ).addOnFailureListener {
                close(it)
            }
        } catch (e: SecurityException) {
            close(e)
        }

        // Stop location updates when no longer required
        awaitClose {
            locationClient.removeLocationUpdates(
                locationCallback
            )
        }
    }
}