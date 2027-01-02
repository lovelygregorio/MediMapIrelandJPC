package com.example.medimapirelandjpc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.medimapirelandjpc.components.BottomAppBarProvider
import com.example.medimapirelandjpc.navigation.AppNavGraph
import com.example.medimapirelandjpc.screens.login.LoginScreen
import com.example.medimapirelandjpc.screens.register.RegisterScreen
import com.example.medimapirelandjpc.ui.theme.MediMapIrelandJPCTheme
import com.example.medimapirelandjpc.viewmodels.AuthViewModel
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

// Main entry point of MediMap Ireland
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // Initialise the MediMap Ireland splash screen
        installSplashScreen()

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MediMapIrelandJPCTheme {
                MediMapApp()
            }
        }
    }
}

// Manage authentication and application navigation
@Composable
fun MediMapApp() {

    val authViewModel: AuthViewModel = viewModel()

    // Observe the current Firebase user
    val currentUser by authViewModel.currentUser
        .collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {

        val user = currentUser

        if (user == null) {

            var showRegister by rememberSaveable {
                mutableStateOf(false)
            }

            // Return to login using the Android back button
            BackHandler(enabled = showRegister) {
                authViewModel.clearMessage()
                showRegister = false
            }

            // Display registration or login screen
            if (showRegister) {

                RegisterScreen(
                    authViewModel = authViewModel,
                    onLoginClick = {
                        showRegister = false
                    }
                )

            } else {

                LoginScreen(
                    authViewModel = authViewModel,
                    onRegisterClick = {
                        showRegister = true
                    }
                )
            }

        } else {

            // Separate navigation state for each signed-in user
            key(user.uid) {

                val navController = rememberNavController()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),

                    bottomBar = {
                        BottomAppBarProvider(
                            navController = navController
                        )
                    }

                ) { innerPadding ->

                    AppNavGraph(
                        navController = navController,
                        authViewModel = authViewModel,
                        userId = user.uid,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}