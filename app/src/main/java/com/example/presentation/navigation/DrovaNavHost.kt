package com.example.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.BuildConfig
import com.example.core.di.ServiceLocator
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.UserRole
import com.example.presentation.auth.AuthViewModel
import com.example.presentation.admin.AdminDashboardScreen
import com.example.presentation.admin.AdminViewModel
import com.example.presentation.auth.LoginScreen
import com.example.presentation.auth.RegisterScreen
import com.example.presentation.captain.CaptainDashboardScreen
import com.example.presentation.captain.CaptainViewModel
import com.example.presentation.customer.CustomerHomeScreen
import com.example.presentation.customer.CustomerViewModel
import com.example.presentation.customer.feedback.CustomerFeedbackScreen
import com.example.presentation.restaurant.RestaurantDashboardScreen
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.presentation.support.ContactUsScreen
import com.example.presentation.auth.CaptainApplicationScreen
import com.example.presentation.auth.CaptainPendingScreen
import com.example.presentation.auth.CaptainRejectedScreen
import com.example.presentation.auth.CustomerDetailsScreen
import com.example.presentation.auth.RestaurantOnboardingScreen
import com.example.presentation.roleselection.RoleSelectionScreen
import com.example.presentation.splash.SplashScreen
import com.example.presentation.welcome.WelcomeScreen

@Composable
fun DrovaNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    customerViewModel: CustomerViewModel = viewModel(),
    restaurantViewModel: RestaurantViewModel = viewModel(),
    captainViewModel: CaptainViewModel = viewModel()
) {
    val selectedRole by authViewModel.selectedRole.collectAsState()
    // The refusal reason travels from sign-in to the screen that shows it.
    var rejectionReason by remember { mutableStateOf("") }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onSplashFinished = {
                    authViewModel.restoreSession { role ->
                        val destination = if (role != null) {
                            RoleDestination.routeFor(role)
                        } else {
                            Screen.Welcome.route
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onGetStartedClick = {
                    navController.navigate(Screen.RoleSelection.route)
                },
                onLoginClick = {
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(
                currentSelectedRole = selectedRole,
                onRoleSelected = { role ->
                    authViewModel.selectRole(role)
                },
                onContinueClick = {
                    navController.navigate(Screen.Login.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = { role ->
                    val destination = RoleDestination.routeFor(role)
                    navController.navigate(destination) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNeedsProfile = { role ->
                    val destination = when (role) {
                        UserRole.CUSTOMER -> Screen.CustomerProfile.route
                        UserRole.RESTAURANT -> Screen.RestaurantOnboarding.route
                        UserRole.CAPTAIN -> Screen.CaptainApplication.route
                        UserRole.ADMIN -> Screen.Login.route
                    }
                    if (destination != Screen.Login.route) navController.navigate(destination)
                },
                onPendingApproval = {
                    navController.navigate(Screen.CaptainPending.route)
                },
                onApplicationRejected = { reason ->
                    rejectionReason = reason
                    navController.navigate(Screen.CaptainRejected.route)
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onChangeRoleClick = {
                    navController.navigate(Screen.RoleSelection.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.ContactUs.route) {
            ContactUsScreen(onBackClick = { navController.popBackStack() })
        }

        composable(Screen.RestaurantContactUs.route) {
            ContactUsScreen(
                titleAr = "تواصل مع الإدارة",
                titleEn = "Contact Administration",
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.CaptainContactAdmin.route) {
            ContactUsScreen(
                titleAr = "تواصل مع الإدارة",
                titleEn = "Contact Administration",
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.CustomerFeedback.route) {
            CustomerFeedbackScreen(
                onBackClick = { navController.popBackStack() },
                onSubmitComplaint = { subject, body ->
                    ServiceLocator.restaurantRepository.submitComplaint(
                        authorRole = UserRole.CUSTOMER.name,
                        subject = subject,
                        body = body,
                        orderId = null
                    )
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onCaptainApplication = {
                    navController.navigate(Screen.CaptainApplication.route)
                },
                onRegisterSuccess = { role ->
                    val destination = RoleDestination.routeFor(role)
                    navController.navigate(destination) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onChangeRoleClick = {
                    navController.navigate(Screen.RoleSelection.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.CustomerProfile.route) {
            CustomerDetailsScreen(
                authViewModel = authViewModel,
                onProfileSaved = { role ->
                    navController.navigate(RoleDestination.routeFor(role)) {
                        // Clear the whole stack: the linking screens are finished, and a back press
                        // from the dashboard must not land back on them.
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.RestaurantOnboarding.route) {
            RestaurantOnboardingScreen(
                authViewModel = authViewModel,
                onProfileSaved = { role ->
                    navController.navigate(RoleDestination.routeFor(role)) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.CaptainApplication.route) {
            CaptainApplicationScreen(
                authViewModel = authViewModel,
                onSubmitted = {
                    authViewModel.resetState()
                    navController.navigate(Screen.CaptainPending.route)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.CaptainRejected.route) {
            CaptainRejectedScreen(
                reason = rejectionReason,
                onBackToLogin = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CaptainPending.route) {
            CaptainPendingScreen(
                authViewModel = authViewModel,
                onApproved = { role ->
                    navController.navigate(RoleDestination.routeFor(role)) {
                        popUpTo(Screen.Welcome.route) { inclusive = true }
                    }
                },
                onRejected = { reason ->
                    rejectionReason = reason
                    navController.navigate(Screen.CaptainRejected.route)
                },
                onBackToLogin = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CustomerHome.route) {
            CustomerHomeScreen(
                customerViewModel = customerViewModel,
                onRoleSwitch = { /* Role changes require a verified re-authenticated session. */ },
                onContactUs = { navController.navigate(Screen.ContactUs.route) },
                onFeedback = { navController.navigate(Screen.CustomerFeedback.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.RestaurantDashboard.route) {
            RestaurantDashboardScreen(
                restaurantViewModel = restaurantViewModel,
                onRoleSwitch = { /* Role changes require a verified re-authenticated session. */ },
                onContactUs = { navController.navigate(Screen.RestaurantContactUs.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CaptainDashboard.route) {
            CaptainDashboardScreen(
                captainViewModel = captainViewModel,
                onRoleSwitch = { /* Role changes require a verified re-authenticated session. */ },
                onContactAdmin = { navController.navigate(Screen.CaptainContactAdmin.route) },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AdminDashboard.route) {
            val adminViewModel: AdminViewModel = viewModel()
            AdminDashboardScreen(
                viewModel = adminViewModel,
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
