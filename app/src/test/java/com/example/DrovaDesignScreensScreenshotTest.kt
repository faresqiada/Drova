package com.example

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.core.designsystem.DrovaRtlProvider
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.presentation.customer.CustomerViewModel
import com.example.presentation.customer.checkout.ReconnectScreen
import com.example.presentation.customer.orders.OrderTrackingScreen
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.presentation.restaurant.callcenter.CallCenterOrderScreen
import com.example.presentation.restaurant.orders.RestaurantOrderDetailDialog
import com.example.ui.theme.DrovaTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The screens that had no capture of their own: tracking, the restaurant order sheet, the
 * call-centre screen and the reconnect screen. Same harness as the app screens, so what these
 * write is the app drawing itself.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class DrovaDesignScreensScreenshotTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun capture(name: String, content: @Composable () -> Unit) {
        composeTestRule.setContent {
            DrovaTheme {
                DrovaRtlProvider {
                    content()
                }
            }
        }
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/app-screenshots/$name.png")
    }

    private fun customerViewModel(): CustomerViewModel = CustomerViewModel(
        authRepository = ScreenshotAuthRepository(
            user = User(
                id = "customer-1",
                fullName = "فارس فارس",
                phone = "+201002429787",
                email = "",
                role = UserRole.CUSTOMER
            )
        ),
        restaurantRepository = ScreenshotRestaurantRepository(),
        orderRepository = ScreenshotOrderRepository()
    )

    private fun restaurantViewModel(): RestaurantViewModel = RestaurantViewModel(
        authRepository = ScreenshotAuthRepository(),
        restaurantRepository = ScreenshotRestaurantRepository(),
        orderRepository = ScreenshotOrderRepository()
    )

    @Test
    fun orderTracking() {
        val order = ScreenshotOrders.all.first { it.status == com.example.domain.model.OrderStatus.ON_THE_WAY }
        capture("design-11-order-tracking") {
            OrderTrackingScreen(
                order = order,
                viewModel = customerViewModel(),
                mapEnabled = false,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    @Test
    fun restaurantOrderSheet() {
        val order = ScreenshotOrders.all.first { it.status == com.example.domain.model.OrderStatus.CREATED }
        capture("design-04-restaurant-order") {
            RestaurantOrderDetailDialog(
                order = order,
                restaurantViewModel = restaurantViewModel(),
                onDismiss = {}
            )
        }
    }

    @Test
    fun callCenterOrder() = capture("design-07-call-center") {
        CallCenterOrderScreen(
            customerName = "أحمد سمير",
            customerPhone = "01000000000",
            address = "الحصري، ٦ أكتوبر — عمارة ١٢",
            details = "٢ برجر + بطاطس + كولا",
            paymentMethod = com.example.domain.model.PaymentMethod.CASH_ON_DELIVERY,
            zoneLabel = "الحصري، ٦ أكتوبر",
            photoBytes = null,
            isReadingPhoto = false,
            photoReadMessage = null,
            submitting = false,
            onBack = {},
            onPickPhoto = {},
            onCustomerNameChange = {},
            onCustomerPhoneChange = {},
            onAddressChange = {},
            onDetailsChange = {},
            onPaymentChange = {},
            onZoneClick = {},
            onSubmit = {}
        )
    }

    @Test
    fun reconnect() = capture("design-06-reconnect") {
        ReconnectScreen(
            lastSyncLabel = "٩:٣٨",
            onRetry = {},
            onSignInAgain = {},
            onBack = {}
        )
    }
}
