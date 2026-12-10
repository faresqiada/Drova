package com.example

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.core.designsystem.DrovaRtlProvider
import com.example.domain.model.Order
import com.example.domain.model.OrderItem
import com.example.domain.model.OrderStatus
import com.example.presentation.customer.CustomerViewModel
import com.example.presentation.customer.orders.CustomerOrdersScreen
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.presentation.restaurant.orders.RestaurantOrdersTab
import com.example.ui.theme.DrovaTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The two pages that let an order be called off: the customer's list while the food is still with
 * the restaurant, and the restaurant's queue while nobody has collected the trip yet.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class CancelScreensScreenshotTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun order(status: OrderStatus) = Order(
        id = "order-1",
        orderNumber = "RD-1042",
        customerId = "customer-1",
        customerName = "مصطفى أحمد",
        customerPhone = "01017844126",
        deliveryAddressAr = "الحي الرابع مجاورة ٦ عمارة ٢٣٣ — شقة ٢٣٦",
        restaurantId = "cnmn-factory",
        restaurantNameAr = "Cnmn Factory",
        restaurantAddressAr = "٦ أكتوبر — الحي الرابع",
        items = listOf(OrderItem(id = "i-1", nameAr = "كلاسيك قرفة رول", unitPriceEgp = 120.0)),
        subtotalEgp = 120.0,
        deliveryFeeEgp = 15.0,
        status = status,
        createdAtFormatted = "٢:٣٠ م"
    )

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

    @Test
    fun customerSeesCancelOnAnActiveOrder() {
        val orders = ScreenshotOrderRepository()
        (orders.allOrders as MutableStateFlow<List<Order>>).value = listOf(order(OrderStatus.CREATED))
        val viewModel = CustomerViewModel(
            authRepository = ScreenshotAuthRepository(),
            restaurantRepository = ScreenshotRestaurantRepository(),
            orderRepository = orders
        )
        capture("cancel-01-customer-orders") {
            CustomerOrdersScreen(viewModel = viewModel)
        }
    }

    @Test
    fun restaurantSeesCancelOnANewTrip() {
        val orders = ScreenshotOrderRepository()
        (orders.allOrders as MutableStateFlow<List<Order>>).value =
            listOf(order(OrderStatus.RESTAURANT_CONFIRMED))
        val viewModel = RestaurantViewModel(
            authRepository = ScreenshotAuthRepository(),
            restaurantRepository = ScreenshotRestaurantRepository(),
            orderRepository = orders
        )
        capture("cancel-02-restaurant-orders") {
            RestaurantOrdersTab(restaurantViewModel = viewModel, mapEnabled = false)
        }
    }
}
