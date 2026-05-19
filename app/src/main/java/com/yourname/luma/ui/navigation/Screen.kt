package com.yourname.luma.ui.navigation

/**
 * Sealed class representing all navigation routes in Luma.
 */
sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Permissions : Screen("permissions")
    data object ContactSetup : Screen("contact_setup")
    data object SosHome : Screen("sos_home")
    data object ActiveSos : Screen("active_sos")
    data object Settings : Screen("settings")
    data object PrivacyPolicy : Screen("privacy_policy")
}
