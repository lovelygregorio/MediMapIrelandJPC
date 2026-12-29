package com.example.medimapirelandjpc.navigation

import androidx.compose.material3.Text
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
import com.example.medimapirelandjpc.screens.details.FacilityDetailsScreen
import com.example.medimapirelandjpc.screens.editfacility.EditFacilityScreen
import com.example.medimapirelandjpc.screens.map.MapScreen
import com.example.medimapirelandjpc.screens.profile.ProfileScreen
import com.example.medimapirelandjpc.viewmodels.FacilityViewModel
import com.example.medimapirelandjpc.viewmodels.AuthViewModel

// Navigation graph for MediMap Ireland
@Composable
fun AppNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    userId: String,
    modifier: Modifier = Modifier
) {
    // Observe the current Firebase user
    val facilityViewModel: FacilityViewModel =
        viewModel(key = "facilities_$userId")

    // Observe changes to healthcare facilities
    val facilities by facilityViewModel.facilities
        .collectAsStateWithLifecycle()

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

            FacilitiesScreen(
                facilities = facilities,

                onDelete = { id ->
                    facilityViewModel.deleteFacility(id)
                },

                onToggleFavourite = { id ->
                    facilityViewModel.toggleFavourite(id)
                },

                onViewDetails = { id ->
                    navController.navigate(
                        AppDestinations.Details.createRoute(id)
                    )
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

        // View individual healthcare facility details
        composable(AppDestinations.Details.route) { backStackEntry ->

            val facilityId =
                backStackEntry.arguments?.getString("facilityId")

            val facility = facilities.find {
                it.id == facilityId
            }

            if (facility != null) {

                FacilityDetailsScreen(
                    facility = facility,

                    onEdit = {
                        navController.navigate(
                            AppDestinations.EditFacility
                                .createRoute(facility.id)
                        )
                    },

                    onDelete = {
                        facilityViewModel.deleteFacility(facility.id)
                        navController.popBackStack()
                    },

                    onToggleFavourite = {
                        facilityViewModel.toggleFavourite(facility.id)
                    },

                    onBack = {
                        navController.popBackStack()
                    }
                )

            } else {
                Text("Healthcare facility not found.")
            }
        }

        // Edit an existing healthcare facility
        composable(AppDestinations.EditFacility.route) { backStackEntry ->

            val facilityId =
                backStackEntry.arguments?.getString("facilityId")

            val facility = facilities.find {
                it.id == facilityId
            }

            if (facility != null) {

                EditFacilityScreen(
                    facility = facility,

                    onUpdate = { updatedFacility ->

                        facilityViewModel.updateFacility(
                            updatedFacility
                        )

                        // Return to updated facility details
                        navController.popBackStack()
                    }
                )

            } else {
                Text("Healthcare facility not found.")
            }
        }

        // Healthcare facilities map
        composable(AppDestinations.Map.route) {
            MapScreen()
        }

        // User profile
        composable(AppDestinations.Profile.route) {
            ProfileScreen(
                authViewModel = authViewModel
            )
        }
    }
}
