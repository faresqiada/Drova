package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.presentation.customer.design.DrovaAuthScreen
import com.example.presentation.customer.design.DrovaCartScreen
import com.example.presentation.customer.design.DrovaCategoriesScreen
import com.example.presentation.customer.design.DrovaCheckoutScreen
import com.example.presentation.customer.design.DrovaHomeScreen
import com.example.presentation.customer.design.DrovaOnboardingScreen
import com.example.presentation.customer.design.DrovaOrderTrackingScreen
import com.example.presentation.customer.design.DrovaProductDetailsScreen
import com.example.presentation.customer.design.DrovaProfileScreen
import com.example.presentation.customer.design.DrovaRestaurantDetailScreen
import com.example.presentation.customer.design.DrovaRestaurantListScreen
import com.example.presentation.customer.design.DrovaSplashScreen
import com.example.presentation.support.ContactUsScreen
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

/**
 * Renders every customer screen from the design board and writes a PNG per screen
 * into app/src/test/screenshots/. CI uploads that folder as an artifact.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class DrovaScreensScreenshotTest {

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

    @Test fun splash() = capture("drova-01-splash") { DrovaSplashScreen() }

    @Test fun onboarding1() = capture("drova-02-onboarding-1") { DrovaOnboardingScreen(page = 0) }

    @Test fun onboarding2() = capture("drova-03-onboarding-2") { DrovaOnboardingScreen(page = 1) }

    @Test fun onboarding3() = capture("drova-04-onboarding-3") { DrovaOnboardingScreen(page = 2) }

    @Test fun auth() = capture("drova-05-auth") { DrovaAuthScreen() }

    @Test fun home() = capture("drova-06-home") { DrovaHomeScreen() }

    @Test fun categories() = capture("drova-07-categories") { DrovaCategoriesScreen() }

    @Test fun restaurantList() = capture("drova-08-restaurants") { DrovaRestaurantListScreen() }

    @Test fun restaurantDetail() = capture("drova-09-restaurant-detail") { DrovaRestaurantDetailScreen() }

    @Test fun productDetails() = capture("drova-10-product-details") { DrovaProductDetailsScreen() }

    @Test fun cart() = capture("drova-11-cart") { DrovaCartScreen() }

    @Test fun checkout() = capture("drova-12-checkout") { DrovaCheckoutScreen() }

    // MapLibre needs a GPU; the harness renders the layout with the map slot empty.
    @Test fun orderTracking() = capture("drova-13-order-tracking") { DrovaOrderTrackingScreen(mapEnabled = false) }

    @Test fun profile() = capture("drova-14-profile") { DrovaProfileScreen(name = "مستخدم تجريبي", phone = "+201000000000") }

    @Test fun contactUs() = capture("drova-15-contact-us") { ContactUsScreen(onBackClick = {}) }
}
