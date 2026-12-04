package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.screens.Screen1Home
import com.example.ui.screens.Screen2Hub
import com.example.ui.screens.Screen4Settings
import com.example.ui.screens.Screen5Shizuku
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object DashboardHubRoute

@Serializable
data object SettingsRoute

@Serializable
data object ShizukuRoute

@Composable
fun FFPanelNavHost(
    viewModel: MainViewModel
) {
    val navController = rememberNavController()

    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val isPreferencesLoaded by viewModel.isPreferencesLoaded.collectAsStateWithLifecycle()
    val shizukuStatus by viewModel.shizukuStatus.collectAsStateWithLifecycle()
    val screen2Phase by viewModel.screen2Phase.collectAsStateWithLifecycle()
    val passwordInput by viewModel.passwordInput.collectAsStateWithLifecycle()
    val rememberMeChecked by viewModel.rememberMeChecked.collectAsStateWithLifecycle()
    val isPasswordVisible by viewModel.isPasswordVisible.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val displayNameInput by viewModel.displayNameInput.collectAsStateWithLifecycle()
    val displayNameError by viewModel.displayNameError.collectAsStateWithLifecycle()
    val hasOverlayPermission by viewModel.hasOverlayPermission.collectAsStateWithLifecycle()
    val hasUsageAccess by viewModel.hasUsageAccess.collectAsStateWithLifecycle()
    val permissionFeedback by viewModel.permissionFeedback.collectAsStateWithLifecycle()
    val initStepIndex by viewModel.initStepIndex.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = DashboardHubRoute
    ) {
        composable<HomeRoute> {
            Screen1Home(
                settingsState = settingsState,
                shizukuStatus = shizukuStatus,
                onStartPanelClick = {
                    navController.popBackStack()
                },
                onShizukuStatusClick = {
                    navController.navigate(ShizukuRoute)
                }
            )
        }

        composable<DashboardHubRoute> {
            Screen2Hub(
                viewModel = viewModel,
                phase = screen2Phase,
                isPreferencesLoaded = isPreferencesLoaded,
                passwordInput = passwordInput,
                rememberMeChecked = rememberMeChecked,
                isPasswordVisible = isPasswordVisible,
                authError = authError,
                displayNameInput = displayNameInput,
                displayNameError = displayNameError,
                hasOverlayPermission = hasOverlayPermission,
                hasUsageAccess = hasUsageAccess,
                permissionFeedback = permissionFeedback,
                initStepIndex = initStepIndex,
                settingsState = settingsState,
                shizukuStatus = shizukuStatus,
                onNavigateToOverview = {
                    navController.navigate(HomeRoute)
                },
                onNavigateToSettings = {
                    navController.navigate(SettingsRoute)
                },
                onNavigateToShizuku = {
                    navController.navigate(ShizukuRoute)
                }
            )
        }

        composable<SettingsRoute> {
            Screen4Settings(
                viewModel = viewModel,
                settingsState = settingsState,
                shizukuStatus = shizukuStatus,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToShizuku = {
                    navController.navigate(ShizukuRoute)
                }
            )
        }

        composable<ShizukuRoute> {
            Screen5Shizuku(
                viewModel = viewModel,
                settingsState = settingsState,
                shizukuStatus = shizukuStatus,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
