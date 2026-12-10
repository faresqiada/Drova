package com.example

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.domain.model.CaptainMode
import com.example.domain.model.OrderItem
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.AuthResult
import com.example.presentation.auth.AuthViewModel
import com.example.presentation.auth.LoginScreen
import com.example.presentation.auth.RegisterScreen
import com.example.presentation.customer.CustomerHomeScreen
import com.example.presentation.admin.AdminDashboardScreen
import com.example.presentation.admin.AdminViewModel
import com.example.presentation.captain.CaptainDashboardScreen
import com.example.presentation.captain.CaptainMainTab
import com.example.presentation.captain.CaptainViewModel
import com.example.presentation.customer.cart.CartScreen
import com.example.presentation.restaurant.RestaurantDashboardScreen
import com.example.presentation.restaurant.RestaurantMainTab
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.presentation.customer.feedback.CustomerFeedbackScreen
import com.example.presentation.customer.orders.CustomerOrdersScreen
import com.example.presentation.customer.orders.OrderDetailScreen
import com.example.presentation.customer.product.ProductDetailModal
import com.example.presentation.customer.profile.CustomerProfileScreen
import com.example.presentation.customer.restaurant.RestaurantDetailScreen
import com.example.presentation.support.ContactUsScreen
import com.example.presentation.customer.checkout.CheckoutScreen
import com.example.presentation.customer.orders.OrderTrackingScreen
import com.example.presentation.customer.CustomerViewModel
import com.example.presentation.roleselection.RoleSelectionScreen
import com.example.presentation.splash.SplashScreen
import com.example.presentation.welcome.WelcomeScreen
import com.example.data.seed.CnmnFactorySeed
import com.example.ui.theme.DrovaTheme
import androidx.compose.foundation.layout.fillMaxSize
import com.example.core.designsystem.DrovaRtlProvider
import com.example.core.designsystem.drovaPageGradient
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the screens the app actually ships - the real composables, inside the real
 * DrovaTheme - and writes a PNG per screen into app/src/test/app-screenshots/.
 * This is deliberately separate from DrovaScreensScreenshotTest, which renders the
 * design-board mockups in presentation/customer/design/.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class DrovaAppScreensScreenshotTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun customerViewModel(): CustomerViewModel {
        val viewModel = CustomerViewModel(
            authRepository = ScreenshotAuthRepository(),
            restaurantRepository = ScreenshotRestaurantRepository(),
            orderRepository = ScreenshotOrderRepository()
        )
        val restaurant = CnmnFactorySeed.restaurant
        restaurant.menu.take(3).forEachIndexed { index, item ->
            viewModel.addToCart(restaurant, item, index + 1)
        }
        return viewModel
    }

    private fun capture(name: String, content: @Composable () -> Unit) {
        composeTestRule.setContent {
            DrovaTheme {
                // MainActivity wraps the app in DrovaRtlProvider; the harness must
                // match it, otherwise every render is mirrored against the real app.
                DrovaRtlProvider {
                    content()
                }
            }
        }
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/app-screenshots/$name.png")
    }

    @Test
    fun splash() = capture("app-01-splash") {
        SplashScreen(onSplashFinished = {})
    }

    @Test
    fun welcome() = capture("app-02-welcome") {
        WelcomeScreen(onGetStartedClick = {}, onLoginClick = {})
    }

    @Test
    fun roleSelection() = capture("app-03-role-selection") {
        RoleSelectionScreen(
            currentSelectedRole = UserRole.CUSTOMER,
            onRoleSelected = {},
            onContinueClick = {},
            onBackClick = {}
        )
    }

    @Test
    fun login() = capture("app-04-login") {
        LoginScreen(
            authViewModel = AuthViewModel(ScreenshotAuthRepository()),
            onLoginSuccess = {},
            onNeedsProfile = {},
            onPendingApproval = {},
            onApplicationRejected = {},
            onNavigateToRegister = {},
            onChangeRoleClick = {},
            onBackClick = {}
        )
    }

    // These three screens carry more content than a 914dp window shows. The capture is
    // taken on a taller window so the screen ends on a whole element above the bottom
    // bar instead of a card cut in half under it.
    @Test
    @Config(qualifiers = "w411dp-h970dp-420dpi")
    fun customerHome() = capture("app-06-customer-home") {
        CustomerHomeScreen(
            customerViewModel = CustomerViewModel(
                authRepository = ScreenshotAuthRepository(),
                restaurantRepository = ScreenshotRestaurantRepository(),
                orderRepository = ScreenshotOrderRepository()
            ),
            onRoleSwitch = {},
            onContactUs = {},
            onFeedback = {},
            onLogout = {}
        )
    }

    @Test
    fun cart() {
        val viewModel = customerViewModel()
        capture("app-07-cart") { CartScreen(viewModel = viewModel) }
    }

    @Test
    @Config(qualifiers = "w411dp-h1120dp-420dpi")
    fun checkout() {
        val viewModel = customerViewModel()
        capture("app-08-checkout") { CheckoutScreen(viewModel = viewModel) }
    }

    @Test
    fun register() = capture("app-05-register") {
        RegisterScreen(
            authViewModel = AuthViewModel(ScreenshotAuthRepository()),
            onRegisterSuccess = {},
            onCaptainApplication = {},
            onNavigateToLogin = {},
            onChangeRoleClick = {},
            onBackClick = {}
        )
    }

    @Test
    fun customerDetails() = capture("app-27-customer-details") {
        com.example.presentation.auth.CustomerDetailsScreen(
            authViewModel = AuthViewModel(ScreenshotAuthRepository()),
            onProfileSaved = {},
            onBackClick = {}
        )
    }

    @Test
    fun restaurantOnboarding() = capture("app-28-restaurant-onboarding") {
        com.example.presentation.auth.RestaurantOnboardingScreen(
            authViewModel = AuthViewModel(ScreenshotAuthRepository()),
            onProfileSaved = {},
            onBackClick = {}
        )
    }

    @Test
    fun captainPending() = capture("app-29-captain-pending") {
        com.example.presentation.auth.CaptainPendingScreen(
            authViewModel = AuthViewModel(ScreenshotAuthRepository()),
            onApproved = {},
            onRejected = {},
            onBackToLogin = {}
        )
    }


    @Test
    fun customerOrders() {
        val viewModel = customerViewModel()
        capture("app-10-customer-orders") { CustomerOrdersScreen(viewModel = viewModel) }
    }

    @Test
    fun customerProfile() {
        val viewModel = customerViewModel()
        capture("app-12-profile") {
            CustomerProfileScreen(
                user = User(
                    id = "customer-1",
                    fullName = "فارس فارس",
                    phone = "+201002429787",
                    email = "",
                    role = UserRole.CUSTOMER
                ),
                viewModel = viewModel,
                onSwitchRole = {},
                onContactUs = {},
                onFeedback = {},
                onLogout = {}
            )
        }
    }

    @Test
    fun restaurantDetail() {
        val viewModel = customerViewModel()
        val restaurant = ScreenshotRestaurantRepository().restaurants.value.first()
        capture("app-13-restaurant-detail") {
            RestaurantDetailScreen(restaurant = restaurant, viewModel = viewModel)
        }
    }

    @Test
    fun productDetails() {
        val restaurant = ScreenshotRestaurantRepository().restaurants.value.first()
        capture("app-14-product-details") {
            // The sheet opens over the restaurant page, so the capture shows the page
            // dimmed behind it instead of an empty window.
            val viewModel = customerViewModel()
            androidx.compose.foundation.layout.Box(
                modifier = androidx.compose.ui.Modifier.fillMaxSize()
            ) {
                RestaurantDetailScreen(restaurant = restaurant, viewModel = viewModel)
                ProductDetailModal(
                    item = restaurant.menu.first(),
                    restaurant = restaurant,
                    onDismiss = {},
                    onAddToCart = { _, _ -> }
                )
            }
        }
    }

    @Test
    fun contactUs() = capture("app-15-contact-us") {
        ContactUsScreen(onBackClick = {})
    }

    @Test
    fun feedback() = capture("app-16-feedback") {
        CustomerFeedbackScreen(onBackClick = {})
    }

    @Test
    @Config(qualifiers = "w411dp-h1110dp-420dpi")
    fun restaurantDashboard() {
        val viewModel = RestaurantViewModel(
            authRepository = ScreenshotAuthRepository(),
            restaurantRepository = ScreenshotRestaurantRepository(),
            orderRepository = ScreenshotOrderRepository()
        )
        capture("app-17-restaurant-dashboard") {
            RestaurantDashboardScreen(
                restaurantViewModel = viewModel,
                onRoleSwitch = {},
                onContactUs = {},
                onLogout = {},
                mapEnabled = false
            )
        }
    }

    @Test
    fun captainDashboard() {
        val viewModel = CaptainViewModel(
            authRepository = ScreenshotAuthRepository(),
            captainRepository = ScreenshotCaptainRepository(),
            orderRepository = ScreenshotOrderRepository()
        )
        capture("app-18-captain-dashboard") {
            CaptainDashboardScreen(
                onRoleSwitch = {},
                onLogout = {},
                onContactAdmin = {},
                captainViewModel = viewModel,
                mapEnabled = false
            )
        }
    }

    @Test
    fun adminDashboard() {
        val viewModel = AdminViewModel(
            authRepository = ScreenshotAuthRepository(isAdmin = true),
            adminRepository = ScreenshotAdminRepository()
        )
        viewModel.verifyAndStart()
        capture("app-19-admin-dashboard") {
            AdminDashboardScreen(viewModel = viewModel, onLogout = {})
        }
    }

    private fun restaurantViewModel(): RestaurantViewModel = RestaurantViewModel(
        authRepository = ScreenshotAuthRepository(),
        restaurantRepository = ScreenshotRestaurantRepository(),
        orderRepository = ScreenshotOrderRepository()
    )

    private fun captainViewModel(): CaptainViewModel = CaptainViewModel(
        authRepository = ScreenshotAuthRepository(),
        captainRepository = ScreenshotCaptainRepository(),
        orderRepository = ScreenshotOrderRepository()
    )

    private fun captureRestaurantTab(name: String, tab: RestaurantMainTab) {
        val viewModel = restaurantViewModel()
        viewModel.selectTab(tab)
        capture(name) {
            RestaurantDashboardScreen(
                restaurantViewModel = viewModel,
                onRoleSwitch = {},
                onContactUs = {},
                onLogout = {},
                mapEnabled = false
            )
        }
    }

    private fun captureCaptainTab(name: String, tab: CaptainMainTab) {
        val viewModel = captainViewModel()
        viewModel.selectTab(tab)
        capture(name) {
            CaptainDashboardScreen(
                onRoleSwitch = {},
                onLogout = {},
                onContactAdmin = {},
                captainViewModel = viewModel,
                mapEnabled = false
            )
        }
    }

    @Test
    fun restaurantOrdersTab() = captureRestaurantTab("app-20-restaurant-orders", RestaurantMainTab.ORDERS)

    @Test
    fun restaurantMenuTab() = captureRestaurantTab("app-21-restaurant-menu", RestaurantMainTab.MENU)

    @Test
    fun restaurantFinanceTab() = captureRestaurantTab("app-22-restaurant-finance", RestaurantMainTab.FINANCE)

    @Test
    fun captainRadioTab() = captureCaptainTab("app-23-captain-radio", CaptainMainTab.RADIO)

    @Test
    fun captainWalletTab() = captureCaptainTab("app-24-captain-wallet", CaptainMainTab.WALLET)

    @Test
    fun captainModesTab() = captureCaptainTab("app-25-captain-modes", CaptainMainTab.MODES)
}
