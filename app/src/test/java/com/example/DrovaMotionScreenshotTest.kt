package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.DrovaRtlProvider
import com.example.presentation.customer.home.DrovaBrowseHeader
import com.example.presentation.customer.home.DrovaGoldPromo
import com.example.data.seed.CnmnFactorySeed
import com.example.presentation.customer.home.DrovaStoreCard
import com.example.ui.theme.DrovaTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * The customer browse surface has to arrive, then stand completely still.
 *
 * Frames are captured on a stopped clock: the first frame must differ from the settled one (there is
 * motion), and two frames taken after the entrance and the light sweep have finished must be
 * identical (nothing loops, so the layout never keeps moving under the owner's finger).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = RobolectricDeviceQualifiers.Pixel5)
class DrovaMotionScreenshotTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun frame(name: String): ByteArray {
        composeTestRule.onRoot().captureRoboImage("src/test/app-screenshots/$name.png")
        return File("src/test/app-screenshots/$name.png").readBytes()
    }

    @Test
    fun `the browse surface arrives once and then holds still`() {
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            DrovaTheme {
                DrovaRtlProvider {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF7F4E8))
                            .padding(16.dp)
                    ) {
                        Column {
                            DrovaBrowseHeader(
                                addressLabel = "6 أكتوبر — الحي الأول",
                                deliveryPromise = "من ٢٥ إلى ٣٥ دقيقة",
                                isArabic = true,
                                onSearchClick = {}
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            DrovaGoldPromo(
                                title = "اكتشف عالم دروفا",
                                subtitle = "خصم ٢٠٪ على أول طلب — كود DROVA20"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            DrovaStoreCard(
                                restaurant = CnmnFactorySeed.restaurant,
                                onClick = {},
                                modifier = Modifier.width(170.dp)
                            )
                        }
                    }
                }
            }
        }

        composeTestRule.mainClock.advanceTimeByFrame()
        val start = frame("motion-00-start")
        composeTestRule.mainClock.advanceTimeBy(130)
        val moving = frame("motion-01-moving")
        composeTestRule.mainClock.advanceTimeBy(2_000)
        val settled = frame("motion-02-settled")
        composeTestRule.mainClock.advanceTimeBy(800)
        val later = frame("motion-03-later")

        assertFalse("the surface must animate on arrival", start.contentEquals(moving))
        assertFalse("the entrance must change the first frame", start.contentEquals(settled))
        assertTrue("nothing may keep moving after the entrance", settled.contentEquals(later))
    }
}
