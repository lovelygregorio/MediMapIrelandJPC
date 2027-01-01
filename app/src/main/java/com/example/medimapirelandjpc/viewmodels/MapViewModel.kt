package com.example.medimapirelandjpc.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.medimapirelandjpc.location.LocationTracker
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

// Manages Google Maps and current location
class MapViewModel(
    application: Application
) : AndroidViewModel(application) {

    // Initialise the location tracker
    private val locationTracker = LocationTracker(
        LocationServices.getFusedLocationProviderClient(
            application
        )
    )

    // Store current GPS coordinates
    private val _currentLatLng =
        MutableStateFlow<LatLng?>(null)

    val currentLatLng = _currentLatLng.asStateFlow()

    // Monitor location loading status
    private val _isLoading = MutableStateFlow(false)

    val isLoading = _isLoading.asStateFlow()

    // Store location error messages
    private val _error = MutableStateFlow<String?>(null)

    val error = _error.asStateFlow()

    // Retrieve the user's current location
    fun getCurrentLocation() {

        if (_isLoading.value) return

        viewModelScope.launch {

            _isLoading.value = true
            _error.value = null
            _currentLatLng.value = null

            try {

                val location = withTimeoutOrNull(15000L) {
                    locationTracker.getLocationFlow()
                        .filterNotNull()
                        .first()
                }

                if (location != null) {

                    _currentLatLng.value = LatLng(
                        location.latitude,
                        location.longitude
                    )

                } else {
                    _error.value =
                        "Unable to retrieve location. Check your GPS."
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _error.value =
                    "Unable to access your current location."

            } finally {

                _isLoading.value = false
            }
        }
    }

    // Clear location error messages
    fun clearError() {
        _error.value = null
    }
}