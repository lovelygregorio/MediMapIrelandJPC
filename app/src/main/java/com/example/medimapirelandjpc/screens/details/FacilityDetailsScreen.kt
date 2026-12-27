package com.example.medimapirelandjpc.screens.details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.medimapirelandjpc.models.HealthcareFacilityModel

// Display individual healthcare facility information
@Composable
fun FacilityDetailsScreen(
    facility: HealthcareFacilityModel,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleFavourite: () -> Unit,
    onBack: () -> Unit
) {
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Back to Facilities")
        }

        Text(
            text = facility.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        // Display facility information
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                FacilityDetailItem("Description", facility.description)
                FacilityDetailItem("County", facility.county)
                FacilityDetailItem("Facility Type", facility.facilityType)
                FacilityDetailItem("Ownership", facility.ownership)
                FacilityDetailItem("Services", facility.services)
                FacilityDetailItem("Address", facility.address)
                FacilityDetailItem("Phone", facility.phone)
                FacilityDetailItem("Website", facility.website)
            }
        }

        // Toggle favourite status
        OutlinedButton(
            onClick = onToggleFavourite,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = if (facility.isFavourite)
                    Icons.Default.Favorite
                else
                    Icons.Default.FavoriteBorder,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                if (facility.isFavourite)
                    "Remove from Favourites"
                else
                    "Add to Favourites"
            )
        }

        // Edit facility
        Button(
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Edit Facility")
        }

        // Delete facility
        OutlinedButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Delete Facility",
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    // Confirm deletion
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },
            title = {
                Text("Delete Facility")
            },
            text = {
                Text("Are you sure you want to delete ${facility.name}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Reusable component for displaying individual information
@Composable
fun FacilityDetailItem(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = value.ifBlank { "Not provided" },
            style = MaterialTheme.typography.bodyLarge
        )
    }
}