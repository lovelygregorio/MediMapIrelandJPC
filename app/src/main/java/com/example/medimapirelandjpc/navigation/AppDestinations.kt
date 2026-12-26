package com.example.medimapirelandjpc.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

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
}

// List of destinations displayed in the bottom navigation bar
val bottomNavItems = listOf(
    AppDestinations.Home,
    AppDestinations.Facilities,
    AppDestinations.AddFacility,
    AppDestinations.Map,
    AppDestinations.Profile
)