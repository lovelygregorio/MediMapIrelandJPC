package com.example.medimapirelandjpc.screens.facilities

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.medimapirelandjpc.models.HealthcareFacilityModel

// Display healthcare facilities
@Composable
fun FacilitiesScreen(
    facilities: List<HealthcareFacilityModel>,
    onDelete: (String) -> Unit,
    onToggleFavourite: (String) -> Unit,
    onViewDetails: (String) -> Unit
) {

    // Store selected facility for deletion
    var facilityToDelete by remember {
        mutableStateOf<HealthcareFacilityModel?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Healthcare Facilities",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Total facilities: ${facilities.size}",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Display empty list message
        if (facilities.isEmpty()) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No healthcare facilities added yet."
                )
            }

        } else {

            // Display facilities in a scrollable list
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = facilities,
                    key = { it.id }
                ) { facility ->

                    Card(
                        onClick = {
                            onViewDetails(facility.id)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = facility.name,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "County: ${facility.county}"
                            )

                            Text(
                                text = "Type: ${facility.facilityType}"
                            )

                            Text(
                                text = "Ownership: ${facility.ownership}"
                            )

                            if (facility.services.isNotBlank()) {
                                Text(
                                    text = "Services: ${facility.services}"
                                )
                            }

                            if (facility.description.isNotBlank()) {
                                Text(
                                    text = facility.description
                                )
                            }

                            // Favourite and delete actions
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {

                                IconButton(
                                    onClick = {
                                        onToggleFavourite(facility.id)
                                    }
                                ) {

                                    Icon(
                                        imageVector =
                                            if (facility.isFavourite)
                                                Icons.Default.Favorite
                                            else
                                                Icons.Default.FavoriteBorder,

                                        contentDescription =
                                            if (facility.isFavourite)
                                                "Remove from favourites"
                                            else
                                                "Add to favourites",

                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        facilityToDelete = facility
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete facility",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Display confirmation before deletion
    facilityToDelete?.let { facility ->

        AlertDialog(
            onDismissRequest = {
                facilityToDelete = null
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
                        onDelete(facility.id)
                        facilityToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        facilityToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}