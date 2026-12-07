package com.example

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.domain.model.CaptainMode
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.AuthResult
import com.example.presentation.auth.AuthViewModel
import com.example.presentation.auth.LoginScreen
import com.example.presentation.auth.RegisterScreen
import com.example.presentation.customer.CustomerHomeScreen
import com.example.presentation.customer.cart.CartScreen
import com.example.presentation.customer.checkout.CheckoutScreen
import com.example.presentation.customer.orders.OrderTrackingScreen
import com.example.presentation.customer.CustomerViewModel
import com.example.presentation.roleselection.RoleSelectionScreen
import com.example.presentation.splash.SplashScreen
import com.example.presentation.welcome.WelcomeScreen
import com.example.data.mock.DrovaMockData
import com.example.ui.theme.DrovaTheme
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
        val restaurant = DrovaMockData.sampleRestaurants.first()
        restaurant.menu.take(3).forEachIndexed { index, item ->
            viewModel.addToCart(restaurant, item, index + 1)
        }
        return viewModel
    }

    private fun capture(name: String, content: @Composable () -> Unit) {
        composeTestRule.setContent {
            DrovaTheme {
                content()
            }
        }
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
            onNavigateToRegister = {},
            onChangeRoleClick = {},
            onBackClick = {}
        )
    }

    @Test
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
    fun checkout() {
        val viewModel = customerViewModel()
        capture("app-08-checkout") { CheckoutScreen(viewModel = viewModel) }
    }

    @Test
    fun orderTracking() {
        val viewModel = customerViewModel()
        capture("app-09-order-tracking") {
            OrderTrackingScreen(order = DrovaMockData.sampleOrders.first(), viewModel = viewModel)
        }
    }

    @Test
    fun register() = capture("app-05-register") {
        RegisterScreen(
            authViewModel = AuthViewModel(ScreenshotAuthRepository()),
            onRegisterSuccess = {},
            onNavigateToLogin = {},
            onChangeRoleClick = {},
            onBackClick = {}
        )
    }
}
