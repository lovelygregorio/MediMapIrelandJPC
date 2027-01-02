package com.example.medimapirelandjpc.navigation

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.medimapirelandjpc.screens.addfacility.AddFacilityScreen
import com.example.medimapirelandjpc.screens.details.FacilityDetailsScreen
import com.example.medimapirelandjpc.screens.editfacility.EditFacilityScreen
import com.example.medimapirelandjpc.screens.facilities.FacilitiesScreen
import com.example.medimapirelandjpc.screens.home.HomeScreen
import com.example.medimapirelandjpc.screens.map.MapScreen
import com.example.medimapirelandjpc.screens.profile.ProfileScreen
import com.example.medimapirelandjpc.viewmodels.AuthViewModel
import com.example.medimapirelandjpc.viewmodels.FacilityViewModel

private const val FACILITY_ID = "facilityId"

// Navigation graph for MediMap Ireland
@Composable
fun AppNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    userId: String,
    modifier: Modifier = Modifier
) {
    // Observe the current Firebase user
    val facilityViewModel: FacilityViewModel = viewModel(key = "facilities_$userId")

    // Observe changes to healthcare facilities
    val facilities by facilityViewModel.facilities.collectAsStateWithLifecycle()

    val error by facilityViewModel.error.collectAsStateWithLifecycle()

    // Keep database errors visible even if the user has changed screens.
    error?.let { message ->
        AlertDialog(
            onDismissRequest = { facilityViewModel.dismissError() },
            title = { Text("Facility data error") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { facilityViewModel.dismissError() }) {
                    Text("OK")
                }
            })
    }

    NavHost(
        navController = navController,
        startDestination = AppDestinations.Home.route,
        modifier = modifier
    ) {

        // Home dashboard
        composable(AppDestinations.Home.route) {

            HomeScreen(
                facilities = facilities,

                onAddFacility = {
                    navController.navigate(
                        AppDestinations.AddFacility.route
                    )
                },

                onViewFacilities = {
                    navController.navigate(
                        AppDestinations.Facilities.route
                    )
                },

                onViewMap = {
                    navController.navigate(
                        AppDestinations.Map.route
                    )
                },

                onViewDetails = { id ->
                    navController.navigateToFacilityDetails(id)
                })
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
                    navController.navigateToFacilityDetails(id)
                })
        }

        // Add a new healthcare facility
        composable(AppDestinations.AddFacility.route) {

            AddFacilityScreen(
                onSave = { facility, imageUri ->

                    facilityViewModel.addFacility(facility, imageUri)

                    // Navigate to facilities after saving
                    navController.navigate(
                        AppDestinations.Facilities.route
                    ) {
                        popUpTo(AppDestinations.AddFacility.route) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                })
        }

        // View individual healthcare facility details
        composable(
            route = AppDestinations.Details.route,
            arguments = listOf(navArgument(FACILITY_ID) { type = NavType.StringType })
        ) { navBackStackEntry ->

            val id = navBackStackEntry.arguments?.getString(FACILITY_ID)

            val facility = facilities.find {
                it.id == id
            }


            if (facility != null) {

                FacilityDetailsScreen(
                    facility = facility,

                    onEdit = {
                        navController.navigate(
                            AppDestinations.EditFacility.createRoute(facility.id)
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
                    })

            } else {
                Text("Facility unavailable or still loading.")
            }
        }

        // Edit an existing healthcare facility
        composable(
            route = AppDestinations.EditFacility.route,
            arguments = listOf(navArgument(FACILITY_ID) { type = NavType.StringType })
        ) { navBackStackEntry ->

            val id = navBackStackEntry.arguments?.getString(FACILITY_ID)

            val facility = facilities.find {
                it.id == id
            }

            if (facility != null) {

                EditFacilityScreen(
                    facility = facility,

                    onUpdate = { updatedFacility, imageUri ->

                        facilityViewModel.updateFacility(
                            updatedFacility, imageUri
                        )

                        // Return to updated facility details
                        navController.popBackStack()
                    })

            } else {
                Text("Facility unavailable or still loading.")
            }
        }
// Display saved healthcare facilities on Google Maps
        composable(route = AppDestinations.Map.route) {

            MapScreen(
                facilities = facilities,

                onViewDetails = { id ->
                    navController.navigateToFacilityDetails(id)
                })
        }

        // User profile
        composable(route = AppDestinations.Profile.route) {
            ProfileScreen(
                authViewModel = authViewModel
            )
        }
    }
}

//// Navigate to individual healthcare facility details
private fun NavHostController.navigateToFacilityDetails(facilityId: String) {
    navigate(AppDestinations.Details.createRoute(facilityId))
}

private fun NavHostController.navigateToEditFacility(facilityId: String) {
    navigate(AppDestinations.EditFacility.createRoute(facilityId))
}
