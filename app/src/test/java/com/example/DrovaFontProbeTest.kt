package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.drova.CairoFamily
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
 * Renders the same mixed Arabic/Latin bullet several ways, so the isolated Arabic
 * connector (و) can be compared across font settings instead of guessed at.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class DrovaFontProbeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun probe() {
        composeTestRule.setContent {
            DrovaTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFFFFFFF))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row("1 theme (Cairo)") {
                        Text(
                            "نظامي Shift Mode و Free Mode",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp)
                        )
                    }
                    row("2 isolates") {
                        Text(
                            "نظامي Shift Mode \u2067و\u2069 Free Mode",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp)
                        )
                    }
                    row("3 system font") {
                        Text(
                            "نظامي Shift Mode و Free Mode",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Default
                            )
                        )
                    }
                    row("4 explicit Cairo") {
                        Text(
                            "نظامي Shift Mode و Free Mode",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 14.sp,
                                fontFamily = CairoFamily
                            )
                        )
                    }
                    row("5 or") {
                        Text(
                            "نظامي أو Free Mode",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp)
                        )
                    }
                    row("6 arabic tail") {
                        Text(
                            "نظامي و Free Mode",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp)
                        )
                    }
                    row("7 latin first") {
                        Text(
                            "Shift Mode و Free Mode",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp)
                        )
                    }
                }
            }
        }
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/app-screenshots/font-probe.png")
    }

    @Composable
    private fun row(label: String, content: @Composable () -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF7F7F7))
                .padding(10.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
            content()
        }
    }
}
