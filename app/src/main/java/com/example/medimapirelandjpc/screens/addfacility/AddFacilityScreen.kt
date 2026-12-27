package com.example.medimapirelandjpc.screens.addfacility

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.medimapirelandjpc.components.FacilityDropdown
import com.example.medimapirelandjpc.models.FacilityOptions
import com.example.medimapirelandjpc.models.HealthcareFacilityModel

// Form for adding a new healthcare facility
@Composable
fun AddFacilityScreen(
    onSave: (HealthcareFacilityModel) -> Unit
) {
    // Store form input values
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var county by rememberSaveable { mutableStateOf("") }
    var facilityType by rememberSaveable { mutableStateOf("") }
    var ownership by rememberSaveable { mutableStateOf("") }
    var services by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var website by rememberSaveable { mutableStateOf("") }

    var showError by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Add Healthcare Facility",
            style = MaterialTheme.typography.headlineSmall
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

        // County selection
        FacilityDropdown(
            label = "County *",
            options = FacilityOptions.counties,
            selectedOption = county,
            onOptionSelected = { county = it }
        )

        // Facility type selection
        FacilityDropdown(
            label = "Facility Type *",
            options = FacilityOptions.facilityTypes,
            selectedOption = facilityType,
            onOptionSelected = { facilityType = it }
        )

        // Ownership selection
        FacilityDropdown(
            label = "Ownership *",
            options = FacilityOptions.ownershipTypes,
            selectedOption = ownership,
            onOptionSelected = { ownership = it }
        )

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
        if (showError && (
                    name.isBlank() ||
                            county.isBlank() ||
                            facilityType.isBlank() ||
                            ownership.isBlank()
                    )) {
            Text(
                text = "Please complete all required fields (*).",
                color = MaterialTheme.colorScheme.error
            )
        }

        // Save healthcare facility
        Button(
            onClick = {
                if (
                    name.isBlank() ||
                    county.isBlank() ||
                    facilityType.isBlank() ||
                    ownership.isBlank()
                ) {
                    showError = true
                } else {
                    val facility = HealthcareFacilityModel(
                        name = name.trim(),
                        description = description.trim(),
                        county = county,
                        facilityType = facilityType,
                        ownership = ownership,
                        services = services.trim(),
                        address = address.trim(),
                        phone = phone.trim(),
                        website = website.trim()
                    )

                    onSave(facility)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("Save Facility")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}