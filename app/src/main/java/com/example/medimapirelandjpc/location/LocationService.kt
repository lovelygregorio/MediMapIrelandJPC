package com.example.medimapirelandjpc.location

import android.location.Location
import kotlinx.coroutines.flow.Flow

// Defines the location service for MediMap Ireland
interface LocationService {

    // Retrieve location updates from the device
    fun getLocationFlow(): Flow<Location?>
}