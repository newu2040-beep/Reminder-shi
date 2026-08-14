package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.DarkModeConfig
import com.example.ui.navigation.Screen
import com.example.ui.screens.ActiveFocusScreen
import com.example.ui.screens.AddEditTaskScreen
import com.example.ui.screens.AppBlockerSetupScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PhotoCaptureScreen
import com.example.ui.screens.ProductivityStatsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TaskHistoryScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.theme.RemindershiTheme
import com.example.ui.viewmodel.RemindershiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: RemindershiViewModel = viewModel()
            val themePreset by viewModel.themePreset.collectAsState()
            val darkModeConfig by viewModel.darkModeConfig.collectAsState()
            val isOnboardingCompleted by viewModel.isOnboardingCompleted.collectAsState()

            val isDarkTheme = when (darkModeConfig) {
                DarkModeConfig.LIGHT -> false
                DarkModeConfig.DARK -> true
                DarkModeConfig.SYSTEM -> isSystemInDarkTheme()
            }

            RemindershiTheme(
                themePreset = themePreset,
                darkTheme = isDarkTheme
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RemindershiNavApp(
                        viewModel = viewModel,
                        startDestination = if (isOnboardingCompleted) Screen.Home.route else Screen.Onboarding.route
                    )
                }
            }
        }
    }
}

@Composable
fun RemindershiNavApp(
    viewModel: RemindershiViewModel,
    startDestination: String
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinishOnboarding = {
                    viewModel.completeOnboarding()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToAddEditTask = { taskId ->
                    navController.navigate(Screen.AddEditTask.createRoute(taskId))
                },
                onNavigateToActiveFocus = { taskId ->
                    navController.navigate(Screen.ActiveFocus.createRoute(taskId))
                },
                onNavigateToPhotoCapture = { taskId, taskTitle ->
                    navController.navigate(Screen.PhotoCapture.createRoute(taskId, taskTitle))
                },
                onNavigateToAppBlocker = {
                    navController.navigate(Screen.AppBlockerSetup.route)
                },
                onNavigateToHistory = {
                    navController.navigate(Screen.TaskHistory.route)
                },
                onNavigateToStats = {
                    navController.navigate(Screen.ProductivityStats.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(
            route = Screen.AddEditTask.route,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: -1L
            AddEditTaskScreen(
                taskId = taskId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ActiveFocus.route,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: -1L
            ActiveFocusScreen(
                taskId = taskId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPhotoCapture = { id, title ->
                    navController.navigate(Screen.PhotoCapture.createRoute(id, title))
                }
            )
        }

        composable(
            route = Screen.PhotoCapture.route,
            arguments = listOf(
                navArgument("taskId") { type = NavType.LongType },
                navArgument("taskTitle") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: -1L
            val rawTitle = backStackEntry.arguments?.getString("taskTitle") ?: ""
            val taskTitle = try {
                java.net.URLDecoder.decode(rawTitle, "UTF-8")
            } catch (e: Exception) {
                rawTitle
            }

            PhotoCaptureScreen(
                taskId = taskId,
                taskTitle = taskTitle,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onProofVerified = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = false }
                    }
                }
            )
        }

        composable(Screen.AppBlockerSetup.route) {
            AppBlockerSetupScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.TaskHistory.route) {
            TaskHistoryScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToStats = {
                    navController.navigate(Screen.ProductivityStats.route)
                }
            )
        }

        composable(Screen.ProductivityStats.route) {
            ProductivityStatsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHistory = {
                    navController.navigate(Screen.TaskHistory.route)
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAppBlocker = {
                    navController.navigate(Screen.AppBlockerSetup.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        composable(Screen.Profile.route) {
            UserProfileScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

