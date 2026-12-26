package com.example.medimapirelandjpc.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.medimapirelandjpc.navigation.bottomNavItems

// Bottom navigation bar for MediMap Ireland
@Composable
fun BottomAppBarProvider(
    navController: NavHostController
) {
    // Observe the current navigation destination
    val navBackStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        bottomNavItems.forEach { screen ->

            NavigationBarItem(
                selected = currentRoute == screen.route,

                onClick = {
                    navController.navigate(screen.route) {

                        // Save the state of previous screens
                        popUpTo(
                            navController.graph.findStartDestination().id
                        ) {
                            saveState = true
                        }

                        // Prevent duplicate destinations
                        launchSingleTop = true

                        // Restore previous screen state
                        restoreState = true
                    }
                },

                icon = {
                    Icon(
                        imageVector = screen.icon,
                        contentDescription = screen.title
                    )
                },

                label = {
                    Text(text = screen.title)
                }
            )
        }
    }
}