package com.example.medimapirelandjpc.screens.map

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.medimapirelandjpc.models.HealthcareFacilityModel
import com.example.medimapirelandjpc.viewmodels.MapViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState

// Display healthcare facilities on Google Maps
@Composable
fun MapScreen(
    facilities: List<HealthcareFacilityModel>,
    onViewDetails: (String) -> Unit,
    mapViewModel: MapViewModel = viewModel()
) {

    val context = LocalContext.current

    // Observe current GPS location
    val currentLocation by mapViewModel.currentLatLng
        .collectAsStateWithLifecycle()

    val isLoading by mapViewModel.isLoading
        .collectAsStateWithLifecycle()

    val error by mapViewModel.error
        .collectAsStateWithLifecycle()

    // Check location permissions
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    var permissionGranted by remember {
        mutableStateOf(hasLocationPermission())
    }

    var permissionDenied by remember {
        mutableStateOf(false)
    }

    var mapLoaded by remember {
        mutableStateOf(false)
    }

    // Request location permissions
    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            permissionGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (permissionGranted) {
                mapViewModel.getCurrentLocation()
            } else {
                permissionDenied = true
            }
        }

    // Default map position centred on Ireland
    val ireland = LatLng(53.4129, -8.2439)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            ireland,
            6.5f
        )
    }

    // Move camera to the user's current location
    LaunchedEffect(currentLocation, mapLoaded) {

        if (mapLoaded) {
            currentLocation?.let { location ->

                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(
                        location,
                        15f
                    )
                )
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // Configure Google Maps
        GoogleMap(
            modifier = Modifier.fillMaxSize(),

            cameraPositionState = cameraPositionState,

            properties = MapProperties(
                isMyLocationEnabled = permissionGranted
            ),

            uiSettings = MapUiSettings(
                zoomControlsEnabled = true,
                compassEnabled = true,
                myLocationButtonEnabled = false
            ),

            onMapLoaded = {
                mapLoaded = true
            }

        ) {

            // Display saved healthcare facility markers
            facilities.forEach { facility ->

                val latitude = facility.lat
                val longitude = facility.lng

                if (
                    latitude != null &&
                    longitude != null &&
                    latitude in -90.0..90.0 &&
                    longitude in -180.0..180.0
                ) {

                    val position = LatLng(
                        latitude,
                        longitude
                    )

                    key(facility.id) {

                        Marker(
                            state = rememberUpdatedMarkerState(
                                position = position
                            ),

                            title = facility.name,

                            snippet =
                                "${facility.facilityType} - ${facility.county}",

                            // Open facility details
                            onInfoWindowClick = {
                                onViewDetails(facility.id)
                            }
                        )
                    }
                }
            }
        }

        // Display map heading
        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp),

            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {

            Text(
                text = "Healthcare Facilities Map",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(12.dp)
            )
        }

        // Current location button
        FloatingActionButton(
            onClick = {

                permissionGranted = hasLocationPermission()

                if (permissionGranted) {

                    mapViewModel.getCurrentLocation()

                } else {

                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },

            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {

            if (isLoading) {

                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp)
                )

            } else {

                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Find my location"
                )
            }
        }
    }

    // Display location permission message
    if (permissionDenied) {

        AlertDialog(
            onDismissRequest = {
                permissionDenied = false
            },

            title = {
                Text("Location Permission")
            },

            text = {
                Text(
                    "Allow location access to find your current position. " +
                            "You can still view saved healthcare facilities."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        permissionDenied = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }

    // Display GPS location errors
    error?.let { message ->

        AlertDialog(
            onDismissRequest = {
                mapViewModel.clearError()
            },

            title = {
                Text("Location Error")
            },

            text = {
                Text(message)
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        mapViewModel.clearError()
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}