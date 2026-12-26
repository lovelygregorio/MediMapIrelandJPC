package com.example.medimapirelandjpc.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.medimapirelandjpc.screens.home.HomeScreen
import com.example.medimapirelandjpc.screens.facilities.FacilitiesScreen
import com.example.medimapirelandjpc.screens.addfacility.AddFacilityScreen
import com.example.medimapirelandjpc.screens.map.MapScreen
import com.example.medimapirelandjpc.screens.profile.ProfileScreen

// Define the navigation graph for MediMap Ireland
@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppDestinations.Home.route,
        modifier = modifier
    ) {

        // Home dashboard
        composable(AppDestinations.Home.route) {
            HomeScreen()
        }

        // View healthcare facilities
        composable(AppDestinations.Facilities.route) {
            FacilitiesScreen()
        }

        // Add a new healthcare facility
        composable(AppDestinations.AddFacility.route) {
            AddFacilityScreen()
        }

        // View healthcare facilities on the map
        composable(AppDestinations.Map.route) {
            MapScreen()
        }

        // User profile and settings
        composable(AppDestinations.Profile.route) {
            ProfileScreen()
        }
    }
}