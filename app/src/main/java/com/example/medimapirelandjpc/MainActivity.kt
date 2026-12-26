package com.example.medimapirelandjpc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.medimapirelandjpc.components.BottomAppBarProvider
import com.example.medimapirelandjpc.navigation.AppNavGraph
import com.example.medimapirelandjpc.ui.theme.MediMapIrelandJPCTheme

// Main entry point of MediMap Ireland
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            MediMapIrelandJPCTheme {
                MediMapApp()
            }
        }
    }
}

// Main application layout
@Composable
fun MediMapApp() {

    // Manage navigation between screens
    val navController = rememberNavController()

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        // Display the bottom navigation bar
        bottomBar = {
            BottomAppBarProvider(
                navController = navController
            )
        }
    ) { innerPadding ->

        // Display the selected screen
        AppNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}