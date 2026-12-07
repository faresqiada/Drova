package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.presentation.chat.OrderChatContent
import com.example.presentation.chat.OrderChatLine
import com.example.presentation.chat.OrderChatUiState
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

/** The restaurant/captain chat, both sides, on the approved Flow design. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class OrderChatScreenshotTest {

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

    private val thread = listOf(
        "الأوردر جاهز، ممكن تيجي تستلم؟" to "١٤:١٢",
        "وصلت المطعم ومستني عند البوابة" to "١٤:١٤",
        "تمام، بنجهز الكيس دلوقتي" to "١٤:١٥",
        "استلمت الأوردر وفي الطريق للعميل" to "١٤:٢٢"
    )

    private fun lines(mineStartsAt: Int): List<OrderChatLine> =
        thread.mapIndexed { index, (text, time) ->
            OrderChatLine(
                id = "m$index",
                text = text,
                mine = index % 2 == mineStartsAt,
                timeLabel = time
            )
        }

    @Test
    fun restaurantSide() = capture("order-chat-1-restaurant") {
        OrderChatContent(
            state = OrderChatUiState(
                orderCode = "DRV-9012",
                counterpartName = "محمد عبد الله",
                counterpartNote = "كابتن التوصيل",
                lines = lines(mineStartsAt = 0) + listOf(
                    OrderChatLine("v1", "", true, "١٤:٢٤", isVoice = true, durationLabel = "٠:٠٧"),
                    OrderChatLine("v2", "", false, "١٤:٢٦", isVoice = true, durationLabel = "٠:١٤")
                ),
                draft = "شكراً، خلي بالك من عنوان العميل"
            ),
            onDraftChange = {},
            onSend = {},
            onClose = {}
        )
    }

    @Test
    fun captainSide() = capture("order-chat-2-captain") {
        OrderChatContent(
            state = OrderChatUiState(
                orderCode = "DRV-9012",
                counterpartName = "Cnmn factory",
                counterpartNote = "المطعم",
                lines = lines(mineStartsAt = 1) + listOf(
                    OrderChatLine("v1", "", false, "١٤:٢٤", isVoice = true, durationLabel = "٠:٠٧"),
                    OrderChatLine("v2", "", true, "١٤:٢٦", isVoice = true, durationLabel = "٠:١٤")
                )
            ),
            onDraftChange = {},
            onSend = {},
            onClose = {}
        )
    }

    @Test
    fun emptyThread() = capture("order-chat-3-empty") {
        OrderChatContent(
            state = OrderChatUiState(
                orderCode = "DRV-9012",
                counterpartName = "محمد عبد الله",
                counterpartNote = "كابتن التوصيل",
                loading = false
            ),
            onDraftChange = {},
            onSend = {},
            onClose = {}
        )
    }
}
