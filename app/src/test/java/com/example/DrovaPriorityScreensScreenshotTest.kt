package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import com.example.presentation.customer.design.DrovaCaptainDashboardScreen
import com.example.presentation.customer.design.DrovaHomeScreen
import com.example.presentation.customer.design.DrovaRestaurantDashboardScreen
import com.example.ui.drova.DrovaAppTheme
import com.example.ui.drova.DrovaColors
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The three screens the owner is waiting on: customer home, restaurant dashboard, captain dashboard. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class DrovaPriorityScreensScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun capture(name: String, content: @Composable () -> Unit) {
        composeTestRule.setContent {
            DrovaAppTheme {
                Box(Modifier.fillMaxSize().background(DrovaColors.Background)) { content() }
            }
        }
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/$name.png")
    }

    @Test fun customerHome() = capture("priority-1-customer-home") { DrovaHomeScreen() }

    /** Same screen scrolled to the end, to prove the last card clears the bottom bar. */
    @Test
    fun customerHomeBottom() {
        composeTestRule.setContent {
            DrovaAppTheme {
                Box(Modifier.fillMaxSize().background(DrovaColors.Background)) { DrovaHomeScreen() }
            }
        }
        composeTestRule.onNodeWithText("لحمة بلدي").performScrollTo()
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/priority-4-customer-home-bottom.png")
    }

    @Test fun restaurantDashboard() = capture("priority-2-restaurant-dashboard") { DrovaRestaurantDashboardScreen() }

    @Test fun captainDashboard() = capture("priority-3-captain-dashboard") { DrovaCaptainDashboardScreen() }
}
