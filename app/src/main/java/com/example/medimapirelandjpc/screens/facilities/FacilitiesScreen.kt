package com.example.medimapirelandjpc.screens.facilities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.medimapirelandjpc.components.FacilityDropdown
import com.example.medimapirelandjpc.models.FacilityOptions
import com.example.medimapirelandjpc.models.HealthcareFacilityModel


// Display healthcare facilities
@Composable
fun FacilitiesScreen(
    facilities: List<HealthcareFacilityModel>,
    onDelete: (String) -> Unit,
    onToggleFavourite: (String) -> Unit,
    onViewDetails: (String) -> Unit
) {

    // Store search and filter selections}
    var query by rememberSaveable { mutableStateOf("") }
    var county by rememberSaveable { mutableStateOf("All") }
    var type by rememberSaveable { mutableStateOf("All") }
    var ownership by rememberSaveable { mutableStateOf("All") }
    var favourites by rememberSaveable { mutableStateOf(false) }
    var alphabetical by rememberSaveable { mutableStateOf(false) }
    var showFilters by rememberSaveable { mutableStateOf(false) }


    // Store selected facility ID for deletion
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }

    val visible = remember(facilities, query, county, type, ownership, favourites, alphabetical) {
        val term = query.trim()
        val matches = facilities.filter { f ->
            (county == "All" || county == f.county) && (type == "All" || type == f.facilityType) && (ownership == "All" || ownership == f.ownership) && (!favourites || f.isFavourite) && listOf(
                f.name, f.description, f.services, f.address, f.county
            ).any { it.contains(term, ignoreCase = true) }
        }

        // Sort alphabetically or by newest facility
        if (alphabetical) matches.sortedBy { it.name.lowercase() }
        else matches.sortedByDescending { it.createdAt }
    }


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),

        contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Healthcare Facilities", style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search facilities or services") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showFilters = !showFilters }) {
                    Text(if (showFilters) "Hide filters" else "Filters")
                }
                TextButton(onClick = { alphabetical = !alphabetical }) {
                    Text(if (alphabetical) "Sort A–Z" else "Newest first")
                }
                TextButton(onClick = {
                    query = ""
                    county = "All"
                    type = "All"
                    ownership = "All"
                    favourites = false
                    alphabetical = false
                }) { Text("Reset") }
            }
            if (showFilters) {
                FacilityDropdown(
                    "County", listOf("All") + FacilityOptions.counties, county
                ) { county = it }
                FacilityDropdown(
                    "Type", listOf("All") + FacilityOptions.facilityTypes, type
                ) { type = it }
                FacilityDropdown(
                    "Ownership", listOf("All") + FacilityOptions.ownershipTypes, ownership
                ) { ownership = it }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Favourites only", modifier = Modifier.weight(1f))
                Switch(checked = favourites, onCheckedChange = { favourites = it })
            }
            Text(
                "Showing ${visible.size} of ${facilities.size}",
                style = MaterialTheme.typography.labelLarge
            )
        }
        if (visible.isEmpty()) item {
            Text(
                if (facilities.isEmpty()) "No facilities yet. Tap Add to create one."
                else "No matches. Try Reset."
            )
        }

        items(
            items = visible, key = { it.id }) { facility ->

            Card(
                onClick = {
                    onViewDetails(facility.id)
                }, modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    // Display healthcare facility image
                    if (facility.imageUrl.isNotBlank()) {

                        AsyncImage(
                            model = facility.imageUrl,
                            contentDescription = facility.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        )
                    }

                    Text(
                        text = facility.name, style = MaterialTheme.typography.titleLarge
                    )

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
                        modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End
                    ) {

                        // Toggle favourite status
                        IconButton(
                            onClick = {
                                onToggleFavourite(facility.id)
                            }) {

                            Icon(
                                imageVector = if (facility.isFavourite) Icons.Default.Favorite
                                else Icons.Default.FavoriteBorder,

                                contentDescription = if (facility.isFavourite) "Remove from favourites"
                                else "Add to favourites",

                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        // Select facility for deletion
                        IconButton(
                            onClick = { deleteId = facility.id }) {
                            Icon(
                                Icons.Default.Delete,
                                "Delete facility",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }


    // Display confirmation before deletion
    facilities.find {
        it.id == deleteId
    }?.let { facility ->

        AlertDialog(
            onDismissRequest = {
                deleteId = null
            }, title = {
                Text("Delete Facility")
            },


            text = {
                Text("Are you sure you want to delete ${facility.name}?")
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(facility.id)
                        deleteId = null
                    }) {
                    Text("Delete")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        deleteId = null
                    }) {
                    Text("Cancel")
                }
            })
    }
}