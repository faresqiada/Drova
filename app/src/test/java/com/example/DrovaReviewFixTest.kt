package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.core.designsystem.DROVA_PLATFORM_FEE_LABEL
import com.example.core.designsystem.DrovaRtlProvider
import com.example.core.designsystem.drovaDeliveryValue
import com.example.core.designsystem.drovaPrice
import com.example.core.designsystem.drovaOrderNumber
import com.example.core.designsystem.drovaLineTotal
import com.example.core.designsystem.drovaRatingLabel
import com.example.core.designsystem.drovaTotalLabel
import com.example.core.designsystem.hasRating
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.presentation.customer.checkout.ReconnectScreen
import com.example.presentation.customer.orders.stepperProgress
import com.example.presentation.customer.customerNavItems
import com.example.presentation.restaurant.callcenter.CallCenterOrderScreen
import com.example.ui.theme.DrovaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The behaviour behind the review fixes, asserted rather than photographed.
 *
 * Each test drives the real function or the real screen and checks the result, so a regression
 * fails the build instead of waiting for someone to spot it in a picture.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DrovaReviewFixTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val egp = " \u062c.\u0645"

    // ---- money: one formatter, whole pounds, no decimal anywhere ----

    @Test
    fun moneyFormatterPrintsWholePoundsFor3325() {
        assertEquals("\u0663\u0663\u0662\u0665" + egp, drovaPrice(3325.0))
    }

    @Test
    fun moneyFormatterPrintsWholePoundsFor5() {
        assertEquals("\u0665" + egp, drovaPrice(5.0))
    }

    @Test
    fun moneyFormatterPrintsWholePoundsForZero() {
        assertEquals("\u0660" + egp, drovaPrice(0.0))
    }

    @Test
    fun moneyFormatterNeverEmitsADecimalMark() {
        for (amount in listOf(0.0, 5.0, 275.0, 3325.0, 12345.0)) {
            // Only the number is checked: the currency label "ج.م" carries a full stop of its own.
            val printed = drovaPrice(amount).removeSuffix(egp)
            assertFalse("decimal separator in " + printed, printed.contains('\u066b'))
            assertFalse("latin point in " + printed, printed.contains('.'))
            assertFalse("comma in " + printed, printed.contains(','))
            assertFalse("latin digit in " + printed, printed.any { it in '0'..'9' })
        }
    }

    // ---- delivery: a sentence until an address exists, never a zero ----

    @Test
    fun deliveryWithoutAnAddressIsASentenceNotANumber() {
        val value = drovaDeliveryValue(hasAddress = false, fee = 0.0)
        assertEquals("\u064a\u062a\u062d\u062f\u062f \u0628\u0639\u062f \u0627\u062e\u062a\u064a\u0627\u0631 \u0627\u0644\u0639\u0646\u0648\u0627\u0646", value)
        assertFalse("a number leaked into the delivery row", value.any { it in '0'..'9' })
    }

    @Test
    fun deliveryWithAnAddressAndARealFeeIsTheFee() {
        assertEquals("\u0661\u0665" + egp, drovaDeliveryValue(hasAddress = true, fee = 15.0))
    }

    @Test
    fun deliveryWithAnAddressButNoFeeFromTheRestaurantIsAWord() {
        assertEquals("\u064a\u062a\u062d\u062f\u062f \u062d\u0633\u0628 \u0627\u0644\u0645\u0646\u0637\u0642\u0629", drovaDeliveryValue(hasAddress = true, fee = 0.0))
    }

    @Test
    fun theTotalIsNeverPresentedAsFinalWithoutAnAddress() {
        val withoutAddress = drovaTotalLabel(hasAddress = false)
        assertEquals("\u0627\u0644\u0625\u062c\u0645\u0627\u0644\u064a \u0628\u062f\u0648\u0646 \u0627\u0644\u062a\u0648\u0635\u064a\u0644", withoutAddress)
        assertFalse("the total calls itself final with no address", withoutAddress == "\u0627\u0644\u0625\u062c\u0645\u0627\u0644\u064a")
        assertEquals("\u0627\u0644\u0625\u062c\u0645\u0627\u0644\u064a", drovaTotalLabel(hasAddress = true))
    }

    @Test
    fun theHashSitsBeforeTheDigitsInAnIsolatedLeftToRightRun() {
        val printed = drovaOrderNumber("4702")
        assertEquals("\u2066#\u0664\u0667\u0660\u0662\u2069", printed)
        assertTrue(printed.indexOf('#') < printed.indexOf('\u0664'))
    }

    @Test
    fun aLineTotalIsTheMenuPriceTimesTheQuantity() {
        assertEquals(420.0, drovaLineTotal(420.0, 1), 0.0)
        assertEquals(1040.0, drovaLineTotal(520.0, 2), 0.0)
        assertEquals(1860.0, drovaLineTotal(620.0, 3), 0.0)
        assertEquals(3320.0, drovaLineTotal(420.0, 1) + drovaLineTotal(520.0, 2) + drovaLineTotal(620.0, 3), 0.0)
    }

    @Test
    fun theFirstMenuItemPriceMatchesItsAddToCartTotalAtQuantityOne() {
        val item = com.example.data.seed.CnmnFactorySeed.restaurant.menu.first()
        assertEquals(item.price, drovaLineTotal(item.price, 1), 0.0)
        assertEquals(drovaPrice(item.price), drovaPrice(drovaLineTotal(item.price, 1)))
    }

    @Test
    fun theRestaurantOrderSheetTotalTiesToItsComponents() {
        val order = ScreenshotOrders.all.first { it.status == OrderStatus.CREATED }
        val lines = order.items.sumOf { it.totalEgp }
        assertEquals(120.0 + 220.0, lines, 0.0)
        assertEquals(lines + order.deliveryFeeEgp + order.platformFeeEgp, order.totalEgp, 0.0)
        assertEquals(drovaPrice(360.0), drovaPrice(order.totalEgp))
    }

    @Test
    fun everyStatusLabelComesFromOneSourceAndTheKitchenIsSpelledRight() {
        assertEquals("\u0641\u064a \u0627\u0644\u0645\u0637\u0628\u062e", OrderStatus.PREPARING.badgeLabelAr)
        for (status in OrderStatus.values()) {
            assertFalse(status.badgeLabelAr.isBlank())
            assertFalse(status.badgeLabelAr.contains("\u0627\u0644\u0645\u0637\u064a\u0628\u062e"))
            assertFalse(status.badgeLabelAr.contains("\u0627\u0644\u0645\u0637\u0628\u0639"))
        }
    }

    @Test
    fun theReconnectHeadlineIsExactlyMataqlaqsh() {
        composeTestRule.setContent {
            DrovaTheme { DrovaRtlProvider { ReconnectScreen(lastSyncLabel = "x", onRetry = {}, onSignInAgain = {}, onBack = {}) } }
        }
        composeTestRule.onNodeWithText("\u0627\u0644\u062a\u0637\u0628\u064a\u0642 \u0627\u062a\u0642\u0641\u0644 \u0642\u0628\u0644 \u0645\u0627 \u0627\u0644\u0637\u0644\u0628 \u064a\u062a\u0633\u062c\u0644\u060c \u0645\u062a\u0642\u0644\u0642\u0634").assertIsDisplayed()
    }

    @Test
    fun theBottomBarBadgesAreActiveOrdersOnOrdersAndCartUnitsOnTheCart() {
        val items = customerNavItems(activeOrdersCount = 5, cartItemCount = 6)
        assertEquals(0, items.first { it.label == "\u0627\u0644\u0631\u0626\u064a\u0633\u064a\u0629" }.badge)
        assertEquals(5, items.first { it.label == "\u0637\u0644\u0628\u0627\u062a\u064a" }.badge)
        assertEquals(6, items.first { it.label == "\u0627\u0644\u0633\u0644\u0629" }.badge)
        assertEquals(0, items.first { it.label == "\u062d\u0633\u0627\u0628\u064a" }.badge)
        val empty = customerNavItems(0, 0)
        assertTrue(empty.all { it.badge == 0 })
    }

    @Test
    fun theCartAddressIsArabic() {
        val address = com.example.data.seed.CnmnFactorySeed.restaurant.addressAr
        assertTrue(address.any { it in '\u0600'..'\u06FF' })
        assertFalse(address.any { it in 'A'..'Z' || it in 'a'..'z' })
    }

    // ---- one name for the 5 EGP fee ----

    @Test
    fun thePlatformFeeHasOneName() {
        assertEquals("\u0631\u0633\u0648\u0645 \u0627\u0644\u0645\u0646\u0635\u0629", DROVA_PLATFORM_FEE_LABEL)
    }

    // ---- ratings: a word when nobody rated, the number when they did ----

    @Test
    fun anUnratedRestaurantIsNewNotZero() {
        assertEquals("\u062c\u062f\u064a\u062f", drovaRatingLabel(0.0))
        assertFalse(hasRating(0.0))
    }

    @Test
    fun aRatedRestaurantPrintsItsNumberInArabicDigits() {
        assertEquals("\u0664\u066b\u0666", drovaRatingLabel(4.6))
        assertTrue(hasRating(4.6))
    }

    // ---- tracking stepper: done, now and still to come, per status ----

    @Test
    fun theStepperFollowsEveryOrderStatus() {
        assertEquals(0 to 0, stepperProgress(OrderStatus.CREATED))
        assertEquals(1 to 1, stepperProgress(OrderStatus.RESTAURANT_CONFIRMED))
        assertEquals(1 to 1, stepperProgress(OrderStatus.PREPARING))
        assertEquals(1 to 1, stepperProgress(OrderStatus.READY_FOR_PICKUP))
        assertEquals(2 to 2, stepperProgress(OrderStatus.CAPTAIN_ASSIGNED))
        assertEquals(2 to 2, stepperProgress(OrderStatus.PICKED_UP))
        assertEquals(2 to 2, stepperProgress(OrderStatus.ON_THE_WAY))
        assertEquals(4 to 3, stepperProgress(OrderStatus.DELIVERED))
        assertEquals(4 to 3, stepperProgress(OrderStatus.COMPLETED))
        assertEquals(0 to -1, stepperProgress(OrderStatus.CANCELLED))
        assertEquals(0 to -1, stepperProgress(OrderStatus.REJECTED))
    }

    @Test
    fun anUndeliveredOrderNeverShowsTheLastStepAsDone() {
        for (status in OrderStatus.values()) {
            val (doneCount, _) = stepperProgress(status)
            val delivered = status == OrderStatus.DELIVERED || status == OrderStatus.COMPLETED
            if (delivered) {
                assertTrue("$status should show the last step done", doneCount > 3)
            } else {
                assertTrue("$status wrongly shows the last step done", doneCount <= 3)
            }
        }
    }

    @Test
    fun anOrderOnItsWayIsOnTheCaptainStep() {
        val (doneCount, currentIndex) = stepperProgress(OrderStatus.ON_THE_WAY)
        assertEquals(2, doneCount)
        assertEquals(2, currentIndex)
        assertFalse("the last step is drawn as done", 3 < doneCount)
    }

    // ---- the money chain on real order data ----

    @Test
    fun everyOrderTotalIsItsLinesPlusDeliveryPlusThePlatformFee() {
        for (order in ScreenshotOrders.all) {
            val lines = order.items.sumOf { it.totalEgp }
            assertEquals("subtotal for " + order.orderNumber, lines, order.subtotalEgp, 0.001)
            assertEquals(
                "total for " + order.orderNumber,
                order.subtotalEgp + order.deliveryFeeEgp + order.platformFeeEgp,
                order.totalEgp,
                0.001
            )
        }
    }

    // ---- screens: the words the reviewer asked for ----

    @Test
    fun theReconnectButtonSaysCompleteTheOrder() {
        composeTestRule.setContent {
            DrovaTheme {
                DrovaRtlProvider {
                    ReconnectScreen(lastSyncLabel = "\u0669:\u0663\u0668", onRetry = {}, onSignInAgain = {}, onBack = {})
                }
            }
        }
        composeTestRule.onNodeWithText("\u0631\u0641\u0639 \u0627\u0644\u0637\u0644\u0628 \u0648\u0643\u0645\u0651\u0644").assertIsDisplayed()
        composeTestRule.onNodeWithText("\u0631\u0641\u0639 \u0627\u0644\u0637\u0644\u0628 \u0648\u0648\u0643\u0651\u0644").assertDoesNotExist()
    }

    @Test
    fun theCallCentreHidesTheMobileRowWhenThereIsNoNumber() {
        composeTestRule.setContent {
            DrovaTheme {
                DrovaRtlProvider {
                    CallCenterOrderScreen(
                        customerName = "\u0623\u062d\u0645\u062f \u0633\u0645\u064a\u0631",
                        customerPhone = "",
                        address = "\u0627\u0644\u062d\u0635\u0631\u064a\u060c \u0666 \u0623\u0643\u062a\u0648\u0628\u0631",
                        details = "\u0662 \u0628\u0631\u062c\u0631",
                        paymentMethod = PaymentMethod.CASH_ON_DELIVERY,
                        zoneLabel = "\u0627\u0644\u062d\u0635\u0631\u064a",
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
            }
        }
        composeTestRule.onNodeWithText("\u0627\u0644\u0645\u0648\u0628\u0627\u064a\u0644").assertDoesNotExist()
    }

    @Test
    fun theCallCentreShowsTheMobileRowWhenThereIsOne() {
        composeTestRule.setContent {
            DrovaTheme {
                DrovaRtlProvider {
                    CallCenterOrderScreen(
                        customerName = "\u0623\u062d\u0645\u062f \u0633\u0645\u064a\u0631",
                        customerPhone = "+201002429787",
                        address = "\u0627\u0644\u062d\u0635\u0631\u064a\u060c \u0666 \u0623\u0643\u062a\u0648\u0628\u0631",
                        details = "\u0662 \u0628\u0631\u062c\u0631",
                        paymentMethod = PaymentMethod.CASH_ON_DELIVERY,
                        zoneLabel = "\u0627\u0644\u062d\u0635\u0631\u064a",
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
            }
        }
        composeTestRule.onNodeWithText("\u0627\u0644\u0645\u0648\u0628\u0627\u064a\u0644").assertIsDisplayed()
    }
}
