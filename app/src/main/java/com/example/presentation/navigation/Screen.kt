package com.example.presentation.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object RoleSelection : Screen("role_selection")
    object Login : Screen("login")
    object ContactUs : Screen("contact_us")
    object RestaurantContactUs : Screen("restaurant_contact_us")
    object CaptainContactAdmin : Screen("captain_contact_admin")
    object CustomerFeedback : Screen("customer_feedback")
    object Register : Screen("register")
    object CustomerProfile : Screen("customer_profile")
    object RestaurantOnboarding : Screen("restaurant_onboarding")
    object CaptainApplication : Screen("captain_application")
    object CaptainPending : Screen("captain_pending")
    object CaptainRejected : Screen("captain_rejected")

    // Role-specific main entry screens
    object CustomerHome : Screen("customer_home")
    object RestaurantDashboard : Screen("restaurant_dashboard")
    object CaptainDashboard : Screen("captain_dashboard")
    object AdminDashboard : Screen("admin_dashboard")
}
