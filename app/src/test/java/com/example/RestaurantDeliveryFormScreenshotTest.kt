package com.example

import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.core.designsystem.DrovaRtlProvider
import com.example.domain.model.PaymentMethod
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.presentation.restaurant.dashboard.RestaurantDashboardTab
import com.example.ui.theme.DrovaTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The restaurant's "اطلب دليفري" form: the page it opens, and the page right after a request sent
 * with nothing but the area chosen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
@OptIn(ExperimentalRoborazziApi::class)
class RestaurantDeliveryFormScreenshotTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun viewModel(createOrderSucceeds: Boolean) = RestaurantViewModel(
        authRepository = ScreenshotAuthRepository(),
        restaurantRepository = ScreenshotRestaurantRepository(),
        orderRepository = ScreenshotOrderRepository(createOrderSucceeds = createOrderSucceeds)
    )

    private fun openForm(createOrderSucceeds: Boolean) {
        val viewModel = viewModel(createOrderSucceeds)
        // The dashboard keeps a pulsing dot alive, so the clock is driven by hand instead of waiting
        // for an idle screen that never comes.
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            DrovaTheme {
                DrovaRtlProvider {
                    RestaurantDashboardTab(restaurantViewModel = viewModel)
                }
            }
        }
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.mainClock.advanceTimeBy(1_000)
        composeTestRule.onNode(hasScrollToNodeAction())
            .performScrollToNode(hasText("اطلب دليفري"))
        composeTestRule.mainClock.advanceTimeBy(1_000)
        composeTestRule.onNodeWithText("اطلب دليفري").performClick()
        composeTestRule.mainClock.advanceTimeBy(1_000)
    }

    @Test
    fun formOpensWithEveryFieldOptional() {
        openForm(createOrderSucceeds = false)
        captureScreenRoboImage("src/test/app-screenshots/delivery-01-form-empty.png")
    }

    @Test
    fun requestSentWithNothingButTheArea() {
        // The send is driven straight through the view model: the button sits inside a dialog whose
        // ripple never lets the screen go idle. Nothing but the area is filled in.
        val viewModel = viewModel(createOrderSucceeds = true)
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            DrovaTheme {
                DrovaRtlProvider {
                    RestaurantDashboardTab(restaurantViewModel = viewModel)
                }
            }
        }
        composeTestRule.mainClock.advanceTimeBy(1_000)
        // Let the restaurant profile flow emit before the request is built from it.
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.mainClock.advanceTimeBy(500)
        viewModel.submitDeliveryRequest(
            zone = "الإسكندرية — سموحة",
            customerName = "",
            customerPhone = "",
            addressDetails = "",
            orderDetails = "",
            paymentMethod = PaymentMethod.CASH_ON_DELIVERY,
            orderPhotoBytes = null
        )
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.mainClock.advanceTimeBy(1_500)
        captureScreenRoboImage("src/test/app-screenshots/delivery-02-sent.png")
    }
}
