package com.example

import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.core.designsystem.DrovaRtlProvider
import com.example.data.seed.CnmnFactorySeed
import com.example.domain.model.Restaurant
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.presentation.restaurant.dashboard.RestaurantDashboardTab
import com.example.ui.theme.DrovaTheme
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureScreenRoboImage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The restaurant's captain request form, with the owner's own 62 zones of 6th of October in it:
 * the zone picker opens from the call-centre screen, each zone carries the price this shop charges
 * for it, and a shop that has not priced its zones yet sees them with no price.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
@OptIn(ExperimentalRoborazziApi::class)
class DeliveryZonesScreenshotTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun openForm(restaurant: Restaurant) {
        val viewModel = RestaurantViewModel(
            authRepository = ScreenshotAuthRepository(),
            restaurantRepository = ScreenshotRestaurantRepository(items = listOf(restaurant)),
            orderRepository = ScreenshotOrderRepository(createOrderSucceeds = true)
        )
        // The dashboard keeps a pulsing dot alive, so the clock is driven by hand.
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
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("اطلب دليفري"))
        composeTestRule.mainClock.advanceTimeBy(1_000)
        composeTestRule.onNodeWithText("اطلب دليفري").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.mainClock.advanceTimeBy(1_000)
        // The call-centre screen carries the chosen zone as one row; the list itself opens from
        // «تعديل». The picker is what these captures are about.
        composeTestRule.onNodeWithTag("call_center_zone_edit").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.mainClock.advanceTimeBy(1_000)
    }

    @Test
    fun thePickerOpensAtTheTopOfTheFormWithThePriceOfEachZone() {
        openForm(CnmnFactorySeed.restaurant.copy(imageUrl = null))
        // The picker is the first thing in the form, above the optional fields.
        assertTrue(
            "the zone list must carry the sheet's 62 zones",
            com.example.domain.model.OctoberDeliveryZones.all.size == 62
        )
        captureScreenRoboImage("src/test/app-screenshots/zones-01-picker-with-prices.png")
    }

    @Test
    fun anotherShopSeesItsOwnPricesForTheSameZones() {
        // The zone list is the city's; the price is the shop's own.
        openForm(
            CnmnFactorySeed.restaurant.copy(
                id = "own-prices-shop",
                nameAr = "مطعم بأسعاره",
                imageUrl = null,
                zoneFees = mapOf(
                    "الحي الثالث" to 90.0,
                    "الحي الخامس عقد تاني" to 75.0,
                    "الحي الخامس عقد اول" to 75.0,
                    "الحي الرابع" to 65.0,
                    "الحي الثاني" to 65.0,
                    "الحي الاول" to 60.0
                )
            )
        )
        captureScreenRoboImage("src/test/app-screenshots/zones-02-own-prices.png")
    }

    @Test
    fun aShopThatHasNotPricedItsZonesSeesThemWithoutAPrice() {
        openForm(
            CnmnFactorySeed.restaurant.copy(
                id = "unpriced-shop",
                nameAr = "مطعم لسه محددش أسعار",
                imageUrl = null,
                zoneFees = emptyMap()
            )
        )
        captureScreenRoboImage("src/test/app-screenshots/zones-03-no-prices.png")
    }
}
