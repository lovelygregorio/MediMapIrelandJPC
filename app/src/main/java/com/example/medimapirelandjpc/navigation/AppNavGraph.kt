package com.example.medimapirelandjpc.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.medimapirelandjpc.screens.home.HomeScreen
import com.example.medimapirelandjpc.screens.facilities.FacilitiesScreen
import com.example.medimapirelandjpc.screens.addfacility.AddFacilityScreen
import com.example.medimapirelandjpc.screens.map.MapScreen
import com.example.medimapirelandjpc.screens.profile.ProfileScreen
import com.example.medimapirelandjpc.viewmodels.FacilityViewModel

// Navigation graph for MediMap Ireland
@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    // Shared ViewModel for all facility screens
    val facilityViewModel: FacilityViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = AppDestinations.Home.route,
        modifier = modifier
    ) {

        // Home dashboard
        composable(AppDestinations.Home.route) {
            HomeScreen()
        }

        // Display all saved facilities
        composable(AppDestinations.Facilities.route) {

            val facilities by facilityViewModel.facilities
                .collectAsStateWithLifecycle()

            FacilitiesScreen(
                facilities = facilities,
                onDelete = { id ->
                    facilityViewModel.deleteFacility(id)
                },
                onToggleFavourite = { id ->
                    facilityViewModel.toggleFavourite(id)
                }
            )
        }

        // Add a new healthcare facility
        composable(AppDestinations.AddFacility.route) {

            AddFacilityScreen(
                onSave = { facility ->

                    facilityViewModel.addFacility(facility)

                    // Navigate to facilities after saving
                    navController.navigate(
                        AppDestinations.Facilities.route
                    ) {
                        popUpTo(AppDestinations.AddFacility.route) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        // Map screen
        composable(AppDestinations.Map.route) {
            MapScreen()
        }

        // User profile
        composable(AppDestinations.Profile.route) {
            ProfileScreen()
        }
    }
}