package com.example

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.foundation.layout.fillMaxSize
import com.example.core.designsystem.DrovaRtlProvider
import com.example.domain.model.DeliveryTask
import com.example.domain.model.OrderStatus
import com.example.presentation.captain.CaptainDashboardScreen
import com.example.presentation.captain.CaptainMainTab
import com.example.presentation.captain.CaptainViewModel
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
 * The captain's two pages, rendered in the states that matter: a request waiting for his answer, a
 * trip he is riding to the restaurant for, and a trip already in his hand.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class CaptainTripScreensScreenshotTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun task(status: OrderStatus, id: String = "order-1") = DeliveryTask(
        orderId = id,
        orderNumber = "RD-1042",
        restaurantNameAr = "Cnmn Factory",
        restaurantAddressAr = "٦ أكتوبر — الحي الرابع",
        restaurantPhone = "01287966669",
        customerName = "مصطفى أحمد",
        customerPhone = "01017844126",
        customerAddressAr = "الحي الرابع مجاورة ٦ عمارة ٢٣٣ — شقة ٢٣٦",
        baseEarningsEgp = 25.0,
        bonusEgp = 7.5,
        orderTotalEgp = 140.0,
        status = status,
        itemsSummary = "١ × كلاسيك قرفة رول",
        dropoffLatitude = 30.0130,
        dropoffLongitude = 30.9720
    )

    private fun viewModel(captain: ScreenshotCaptainRepository): CaptainViewModel = CaptainViewModel(
        authRepository = ScreenshotAuthRepository(),
        captainRepository = captain,
        orderRepository = ScreenshotOrderRepository()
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

    private fun captureTab(name: String, tab: CaptainMainTab, captain: ScreenshotCaptainRepository) {
        val viewModel = viewModel(captain)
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
    fun homeWithARequestThatNeedsAnAnswer() {
        val captain = ScreenshotCaptainRepository()
        captain.availableTasks.value = listOf(task(OrderStatus.READY_FOR_PICKUP))
        captureTab("captain-01-home-requests", CaptainMainTab.HOME, captain)
    }

    @Test
    fun homeWithATripOnTheWayToTheRestaurant() {
        val captain = ScreenshotCaptainRepository()
        captain.activeTask.value = task(OrderStatus.CAPTAIN_ASSIGNED)
        captureTab("captain-02-home-trip", CaptainMainTab.HOME, captain)
    }

    @Test
    fun myTripWithTheOrderInHand() {
        val captain = ScreenshotCaptainRepository()
        captain.activeTask.value = task(OrderStatus.ON_THE_WAY)
        captureTab("captain-03-my-trip", CaptainMainTab.ACTIVE_TRIP, captain)
    }
}
