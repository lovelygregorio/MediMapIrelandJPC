package com.example.medimapirelandjpc.screens.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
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
        // Display healthcare facility image
        if (facility.imageUrl.isNotBlank()) {

            Card(
                modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                AsyncImage(
                    model = facility.imageUrl,
                    contentDescription = facility.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            }
        }

        // Display facility information
        Card(
            modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(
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
            onClick = onToggleFavourite, modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = if (facility.isFavourite) Icons.Default.Favorite
                else Icons.Default.FavoriteBorder, contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                if (facility.isFavourite) "Remove from Favourites"
                else "Add to Favourites"
            )
        }

        // Edit facility
        Button(
            onClick = onEdit, modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Edit, contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Edit Facility")
        }

        // Delete facility
        OutlinedButton(
            onClick = { showDeleteDialog = true }, modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Delete Facility", color = MaterialTheme.colorScheme.error
            )
        }
    }

    // Confirm deletion
    if (showDeleteDialog) {
        AlertDialog(onDismissRequest = {
            showDeleteDialog = false
        }, title = {
            Text("Delete Facility")
        }, text = {
            Text("Are you sure you want to delete ${facility.name}?")
        }, confirmButton = {
            TextButton(
                onClick = {
                    showDeleteDialog = false
                    onDelete()
                }) {
                Text("Delete")
            }
        }, dismissButton = {
            TextButton(
                onClick = {
                    showDeleteDialog = false
                }) {
                Text("Cancel")
            }
        })
    }
}

// Reusable component for displaying individual information
@Composable
fun FacilityDetailItem(
    label: String, value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = value.ifBlank { "Not provided" }, style = MaterialTheme.typography.bodyLarge
        )
    }
}