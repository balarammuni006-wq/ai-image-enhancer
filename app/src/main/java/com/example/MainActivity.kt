package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ads.AdManager
import com.example.ui.navigation.NavRoutes
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.CompareScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.AIImageEnhancerTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize AdMob SDK
        AdManager.initialize(this)

        setContent {
            val themeMode by viewModel.themeMode.collectAsState()

            AIImageEnhancerTheme(themeMode = themeMode) {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.SPLASH
                ) {
                    composable(NavRoutes.SPLASH) {
                        SplashScreen(
                            onSplashFinished = {
                                navController.navigate(NavRoutes.HOME) {
                                    popUpTo(NavRoutes.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(NavRoutes.HOME) {
                        HomeScreen(
                            viewModel = viewModel,
                            onNavigateToEditor = { navController.navigate(NavRoutes.EDITOR) },
                            onNavigateToCamera = { navController.navigate(NavRoutes.CAMERA) },
                            onNavigateToHistory = { navController.navigate(NavRoutes.HISTORY) },
                            onNavigateToSettings = { navController.navigate(NavRoutes.SETTINGS) },
                            onNavigateToAbout = { navController.navigate(NavRoutes.ABOUT) }
                        )
                    }

                    composable(NavRoutes.CAMERA) {
                        CameraScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onPhotoCaptured = {
                                navController.navigate(NavRoutes.EDITOR) {
                                    popUpTo(NavRoutes.CAMERA) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(NavRoutes.EDITOR) {
                        EditorScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onNavigateToCompare = { navController.navigate(NavRoutes.COMPARE) }
                        )
                    }

                    composable(NavRoutes.COMPARE) {
                        CompareScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.HISTORY) {
                        HistoryScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.SETTINGS) {
                        SettingsScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.ABOUT) {
                        AboutScreen(
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
