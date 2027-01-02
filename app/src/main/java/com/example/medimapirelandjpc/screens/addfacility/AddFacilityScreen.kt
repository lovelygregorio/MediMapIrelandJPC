package com.example.medimapirelandjpc.screens.addfacility

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.medimapirelandjpc.components.FacilityDropdown
import com.example.medimapirelandjpc.components.ShowPhotoPicker
import com.example.medimapirelandjpc.models.FacilityOptions
import com.example.medimapirelandjpc.models.HealthcareFacilityModel
import com.example.medimapirelandjpc.viewmodels.MapViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState

// Form for adding a new healthcare facility
@Composable
fun AddFacilityScreen(
    existingFacility: HealthcareFacilityModel? = null,
    onSave: (HealthcareFacilityModel, Uri?) -> Unit
) {
    // Store form input values
    var name by rememberSaveable {
        mutableStateOf(existingFacility?.name ?: "")
    }
    var description by rememberSaveable {
        mutableStateOf(existingFacility?.description ?: "")
    }
    var county by rememberSaveable {
        mutableStateOf(existingFacility?.county ?: "")
    }
    var facilityType by rememberSaveable {
        mutableStateOf(existingFacility?.facilityType ?: "")
    }
    var ownership by rememberSaveable {
        mutableStateOf(existingFacility?.ownership ?: "")
    }
    var services by rememberSaveable {
        mutableStateOf(existingFacility?.services ?: "")
    }
    var address by rememberSaveable {
        mutableStateOf(existingFacility?.address ?: "")
    }
    var phone by rememberSaveable {
        mutableStateOf(existingFacility?.phone ?: "")
    }
    var website by rememberSaveable {
        mutableStateOf(existingFacility?.website ?: "")
    }
    var showError by rememberSaveable {
        mutableStateOf(false)
    }

// Store selected healthcare facility location
    var location by rememberSaveable {
        mutableStateOf(facilityPoint(existingFacility?.lat, existingFacility?.lng))
    }

// Control visibility of the location picker
    var picking by rememberSaveable {
        mutableStateOf(false)
    }

    // Store selected healthcare facility image
    var selectedImageUri by rememberSaveable {
        mutableStateOf<Uri?>(null)
    }

    // Retrieve existing facility image when editing
    val existingImageUrl = existingFacility?.imageUrl ?: ""



    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (existingFacility == null) "Add Healthcare Facility"
            else "Edit Healthcare Facility", style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Enter the healthcare facility details below.",
            style = MaterialTheme.typography.bodyMedium
        )

        // Facility name
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Facility Name *") },
            singleLine = true,
            isError = showError && name.isBlank(),
            modifier = Modifier.fillMaxWidth()
        )

        // Facility description
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        // Healthcare facility image
        Text(
            text = "Facility Image", style = MaterialTheme.typography.titleMedium
        )

        // Reusable photo picker component
        ShowPhotoPicker(
            selectedImageUri = selectedImageUri,
            existingImageUrl = existingImageUrl,
            onPhotoUriChanged = { uri ->
                selectedImageUri = uri
            })
        // County selection
        FacilityDropdown(
            label = "County *",
            options = FacilityOptions.counties,
            selectedOption = county,
            onOptionSelected = { county = it })

        // Facility type selection
        FacilityDropdown(
            label = "Facility Type *",
            options = FacilityOptions.facilityTypes,
            selectedOption = facilityType,
            onOptionSelected = { facilityType = it })

        // Ownership selection
        FacilityDropdown(
            label = "Ownership *",
            options = FacilityOptions.ownershipTypes,
            selectedOption = ownership,
            onOptionSelected = { ownership = it })

        // Healthcare services
        OutlinedTextField(
            value = services,
            onValueChange = { services = it },
            label = { Text("Services Offered") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        // Facility address
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Address") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        // Healthcare facility location
        Text(
            text = "Facility Location", style = MaterialTheme.typography.titleMedium
        )

        // Display selected GPS coordinates
        Text(text = location?.let {
            "Latitude: %.5f, Longitude: %.5f".format(
                it.latitude, it.longitude
            )
        } ?: "No location selected.", style = MaterialTheme.typography.bodyMedium)

        // Open Google Maps location picker
        OutlinedButton(
            onClick = {
                picking = true
            }, modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (location == null) "Choose Location"
                else "Change Location"
            )
        }

        // Contact number
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Website
        OutlinedTextField(
            value = website,
            onValueChange = { website = it },
            label = { Text("Website") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Display validation message
        if (showError && (name.isBlank() || county.isBlank() || facilityType.isBlank() || ownership.isBlank())) {
            Text(
                text = "Please complete all required fields (*).",
                color = MaterialTheme.colorScheme.error
            )
        }

        // Save healthcare facility
        Button(
            onClick = {
                if (name.isBlank() || county.isBlank() || facilityType.isBlank() || ownership.isBlank()) {
                    showError = true
                } else {
                    // Create a new facility or update an existing one
                    val facility = (existingFacility ?: HealthcareFacilityModel()).copy(
                        name = name.trim(),
                        description = description.trim(),
                        county = county,
                        facilityType = facilityType,
                        ownership = ownership,
                        services = services.trim(),
                        address = address.trim(),
                        phone = phone.trim(),
                        website = website.trim(),
                        lat = location?.latitude,
                        lng = location?.longitude
                    )

                    onSave(facility, selectedImageUri)
                }
            }, modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                if (existingFacility == null) "Save Facility"
                else "Update Facility"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display Google Maps location picker
        if (picking) {

            FacilityLocationPicker(
                initial = location,

                onCancel = {
                    picking = false
                },

                onConfirm = { point ->
                    location = point
                    picking = false
                })
        }
    }
}

// Validate healthcare facility coordinates
private fun facilityPoint(
    lat: Double?, lng: Double?
): LatLng? {

    if (lat == null || lng == null || lat !in -90.0..90.0 || lng !in -180.0..180.0) {
        return null
    }

    return LatLng(lat, lng)
}

// Interactive Google Maps location picker
@Composable
private fun FacilityLocationPicker(
    initial: LatLng?,
    onCancel: () -> Unit,
    onConfirm: (LatLng) -> Unit,
    mapViewModel: MapViewModel = viewModel()
) {

    // Store selected map marker position
    var pin by rememberSaveable {
        mutableStateOf(initial)
    }

    var waiting by rememberSaveable {
        mutableStateOf(false)
    }

    var message by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    // Observe current GPS location
    val currentLocation by mapViewModel.currentLatLng.collectAsStateWithLifecycle()

    val isLoading by mapViewModel.isLoading.collectAsStateWithLifecycle()

    val error by mapViewModel.error.collectAsStateWithLifecycle()

    // Centre map on Ireland or existing facility
    val cameraPositionState = rememberCameraPositionState {

        position = CameraPosition.fromLatLngZoom(
            initial ?: LatLng(53.4129, -8.2439), if (initial == null) 6.5f else 15f
        )
    }

    // Request location permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        if (permissions.values.any { it }) {

            message = null
            waiting = true
            mapViewModel.getCurrentLocation()

        } else {

            message = "Location permission denied. " + "Please select a location manually."
        }
    }

    // Update marker using current GPS coordinates
    LaunchedEffect(
        waiting, isLoading, currentLocation, error
    ) {

        if (waiting && !mapViewModel.isLoading.value) {

            val point = mapViewModel.currentLatLng.value
            val failure = mapViewModel.error.value

            if (failure != null) {

                message = failure

            } else if (point != null) {

                pin = point

                cameraPositionState.position = CameraPosition.fromLatLngZoom(
                    point, 15f
                )
            }

            waiting = false
        }
    }

    // Display full-screen Google Maps dialog
    Dialog(
        onDismissRequest = onCancel,

        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {

        Surface(
            modifier = Modifier.fillMaxSize()
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(16.dp),

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Select Facility Location",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "Tap the map to select a location or " + "use your current location.",
                    style = MaterialTheme.typography.bodyMedium
                )

                // Retrieve current GPS location
                OutlinedButton(
                    onClick = {

                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },

                    enabled = !isLoading && !waiting,

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (waiting) "Finding location..."
                        else "Use Current Location"
                    )
                }

                // Display location errors
                message?.let {

                    Text(
                        text = it, color = MaterialTheme.colorScheme.error
                    )
                }

                // Interactive Google Map
                GoogleMap(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),

                    cameraPositionState = cameraPositionState,

                    // Select a location by tapping the map
                    onMapClick = { selectedLocation ->

                        waiting = false
                        message = null
                        pin = selectedLocation
                    }) {

                    // Display selected facility marker
                    pin?.let { point ->

                        Marker(
                            state = rememberUpdatedMarkerState(
                                position = point
                            ),

                            title = "Healthcare Facility"
                        )
                    }
                }

                // Cancel or confirm selected location
                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    TextButton(
                        onClick = onCancel
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        enabled = pin != null && !waiting,

                        onClick = {
                            pin?.let { point ->
                                onConfirm(point)
                            }
                        }) {
                        Text("Confirm Location")
                    }
                }
            }
        }
    }
}