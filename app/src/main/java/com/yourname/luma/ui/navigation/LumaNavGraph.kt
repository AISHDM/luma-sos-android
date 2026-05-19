package com.yourname.luma.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.yourname.luma.ui.screens.ActiveSosScreen
import com.yourname.luma.ui.screens.ContactSetupScreen
import com.yourname.luma.ui.screens.OnboardingScreen
import com.yourname.luma.ui.screens.PermissionsScreen
import com.yourname.luma.ui.screens.PrivacyPolicyScreen
import com.yourname.luma.ui.screens.SettingsScreen
import com.yourname.luma.ui.screens.SosHomeScreen

/**
 * Root navigation graph for Luma.
 *
 * @param navController  the NavHostController driving navigation
 * @param startDestination the initial route to display.
 */
@Composable
fun LumaNavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }

        composable(Screen.Permissions.route) {
            PermissionsScreen(navController = navController)
        }

        composable(Screen.ContactSetup.route) {
            ContactSetupScreen(navController = navController)
        }

        composable(Screen.SosHome.route) {
            SosHomeScreen(navController = navController)
        }

        composable(Screen.ActiveSos.route) {
            ActiveSosScreen(navController = navController)
        }

        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }

        composable(Screen.PrivacyPolicy.route) {
            PrivacyPolicyScreen(navController = navController)
        }
    }
}
