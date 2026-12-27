package com.example.medimapirelandjpc.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info

// Define the navigation destinations for MediMap Ireland
sealed class AppDestinations(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : AppDestinations(
        route = "home",
        title = "Home",
        icon = Icons.Default.Home
    )

    object Facilities : AppDestinations(
        route = "facilities",
        title = "Facilities",
        icon = Icons.Default.LocalHospital
    )

    object AddFacility : AppDestinations(
        route = "addfacility",
        title = "Add",
        icon = Icons.Default.AddCircle
    )

    object Map : AppDestinations(
        route = "map",
        title = "Map",
        icon = Icons.Default.Map
    )

    object Profile : AppDestinations(
        route = "profile",
        title = "Profile",
        icon = Icons.Default.Person
    )

    // Individual healthcare facility details
    object Details : AppDestinations(
        route = "details/{facilityId}",
        title = "Facility Details",
        icon = Icons.Default.Info
    ) {
        fun createRoute(facilityId: String): String {
            return "details/$facilityId"
        }
    }

    // Edit an existing healthcare facility
    object EditFacility : AppDestinations(
        route = "editfacility/{facilityId}",
        title = "Edit Facility",
        icon = Icons.Default.Edit
    ) {
        fun createRoute(facilityId: String): String {
            return "editfacility/$facilityId"
        }
    }
}


// List of destinations displayed in the bottom navigation bar
val bottomNavItems = listOf(
    AppDestinations.Home,
    AppDestinations.Facilities,
    AppDestinations.AddFacility,
    AppDestinations.Map,
    AppDestinations.Profile
)

