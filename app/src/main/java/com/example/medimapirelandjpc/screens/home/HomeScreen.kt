package com.example.medimapirelandjpc.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.medimapirelandjpc.models.HealthcareFacilityModel

// Display healthcare facility dashboard
@Composable
fun HomeScreen(
    facilities: List<HealthcareFacilityModel>,
    onAddFacility: () -> Unit,
    onViewFacilities: () -> Unit,
    onViewMap: () -> Unit,
    onViewDetails: (String) -> Unit
) {
    // Calculate dashboard statistics
    val totalFacilities = facilities.size
    val totalFavourites = facilities.count { it.isFavourite }

    // Retrieve the three most recently added facilities
    val recentFacilities = facilities.sortedByDescending { it.createdAt }.take(3)

// Display scrollable dashboard
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    )

    {

        // Welcome section
        item {
            Text(
                text = "Welcome to MediMap Ireland",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Find, save and manage your healthcare facilities.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        // Quick access to healthcare facility features
        item {
            Text(
                text = "Quick Actions", style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Navigate to add facility screen
            Button(
                onClick = onAddFacility, modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Add, contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Add Healthcare Facility")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Navigate to Google Maps
            OutlinedButton(
                onClick = onViewMap, modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Map, contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("View Facilities on Map")
            }
        }
        // Display recently added healthcare facilities
        item {
            Text(
                text = "Recently Added",
                style = MaterialTheme.typography.titleLarge
            )
        }

        // Display message when no facilities are available
        if (recentFacilities.isEmpty()) {
            item {
                Text(
                    text = "No healthcare facilities added yet.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Display three most recently added facilities
        items(
            items = recentFacilities,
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
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = facility.name,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = facility.county
                    )

                    Text(
                        text = facility.facilityType
                    )
                }
            }
        }

        // Navigate to all saved facilities
        item {
            TextButton(
                onClick = onViewFacilities,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View All Facilities")
            }
        }

        // Dashboard statistics
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {



                // Total healthcare facilities
                Card(
                    onClick = onViewFacilities, modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        Icon(
                            imageVector = Icons.Default.LocalHospital,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = totalFacilities.toString(),
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Text("Facilities")
                    }
                }

                // Total favourite facilities
                Card(
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = totalFavourites.toString(),
                            style = MaterialTheme.typography.headlineLarge
                        )

                        Text("Favourites")
                    }
                }
            }
        }
    }
}