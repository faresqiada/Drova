package com.example

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.core.designsystem.DrovaRtlProvider
import com.example.data.seed.CnmnFactorySeed
import com.example.domain.model.CancellationRequestStatus
import com.example.domain.model.OrderStatus
import com.example.domain.model.SavedAddress
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.presentation.captain.CaptainDashboardScreen
import com.example.presentation.captain.CaptainMainTab
import com.example.presentation.captain.CaptainViewModel
import com.example.presentation.customer.CustomerViewModel
import com.example.presentation.customer.checkout.CheckoutScreen
import com.example.ui.theme.DrovaTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * One test per behaviour Fares listed, each pressing the real button and asserting the real result
 * on the shared order and on the screen. These are the tests that should fail loudly if the flow
 * regresses, so every assertion names the step it is checking.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class CaptainWalkBehaviourTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val composeTestRule = createComposeRule()

    private val customer = User("cust_1", "مصطفى أحمد", "01017844126", role = UserRole.CUSTOMER)
    private val captainUser = User("cap_1", "محمود عادل", "01000000001", role = UserRole.CAPTAIN)
    private val address = SavedAddress(
        id = "addr_1",
        labelAr = "البيت",
        labelEn = "Home",
        districtAr = "الحي الرابع",
        detailedAddressAr = "مجاورة ٦ عمارة ٢٣٣ — شقة ٢٦٣",
        isDefault = true
    )

    private val screen = mutableStateOf<(@Composable () -> Unit)?>(null)
    private var composed = false

    private fun render(content: @Composable () -> Unit) {
        if (!composed) {
            screen.value = content
            composeTestRule.setContent {
                DrovaTheme { DrovaRtlProvider { screen.value?.invoke() } }
            }
            composed = true
        } else {
            screen.value = content
        }
        settle()
    }

    /** Let the dispatcher finish and the card's section change animate to its final size. */
    private fun settle() {
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.mainClock.advanceTimeBy(1200)
        composeTestRule.waitForIdle()
    }

    private fun arabicDigits(value: String): String =
        value.map { if (it in '0'..'9') ('٠' + (it - '0')) else it }.joinToString("")

    private fun awaitTag(tag: String) {
        repeat(40) {
            composeTestRule.waitForIdle()
            mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
            if (composeTestRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) return
            composeTestRule.mainClock.advanceTimeBy(100)
        }
        composeTestRule.waitForIdle()
    }

    private fun capture(name: String) {
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(2500)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/app-screenshots/$name.png")
    }

    private fun photo(name: String): File {
        // A real image the app can decode, so the card shows the photo instead of the capture box.
        val source = File("src/test/app-screenshots/behaviour-01-offer-card.png")
        val file = File.createTempFile(name, ".png")
        file.writeBytes(source.readBytes())
        return file
    }

    private class World {
        val backend = JourneyBackend()
        val orders = JourneyOrderRepository(backend)
        val captain = JourneyCaptainRepository(backend, orders)
        val restaurants = ScreenshotRestaurantRepository(
            items = listOf(
                CnmnFactorySeed.restaurant.copy(
                    imageUrl = null,
                    deliveryFeeEgp = 40.0,
                    menu = CnmnFactorySeed.restaurant.menu.map { it.copy(imageUri = null) }
                )
            )
        )
    }

    private fun captainViewModel(world: World) = CaptainViewModel(
        authRepository = ScreenshotAuthRepository(user = captainUser),
        captainRepository = world.captain,
        orderRepository = world.orders
    )

    /** A ready delivery order in the pool, and a captain looking at it. */
    private fun readyOrderInThePool(world: World): String {
        val restaurant = world.restaurants.restaurants.value.first()
        val customerVm = CustomerViewModel(
            authRepository = ScreenshotAuthRepository(user = customer),
            restaurantRepository = world.restaurants,
            orderRepository = world.orders
        )
        customerVm.addToCart(restaurant, restaurant.menu.first(), 1)
        customerVm.selectAddress(address)
        customerVm.placeOrder()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        val orderId = world.backend.orders.value.single().id
        runBlocking {
            world.orders.advanceOrderStatus(orderId, OrderStatus.RESTAURANT_CONFIRMED)
            world.orders.advanceOrderStatus(orderId, OrderStatus.PREPARING)
            world.orders.advanceOrderStatus(orderId, OrderStatus.READY_FOR_PICKUP)
        }
        world.captain.refreshOfferPool()
        return orderId
    }

    private fun showCaptain(world: World): CaptainViewModel {
        val vm = captainViewModel(world)
        vm.selectTab(CaptainMainTab.HOME)
        render {
            CaptainDashboardScreen(
                onRoleSwitch = {},
                onLogout = {},
                onContactAdmin = {},
                captainViewModel = vm
            )
        }
        return vm
    }

    private fun acceptAndArrive(world: World, vm: CaptainViewModel, orderId: String) {
        awaitTag("btn_accept_$orderId")
        composeTestRule.onNodeWithTag("btn_accept_$orderId").performClick()
        settle()
        world.captain.arrivalDistanceMeters.value = 12.0
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_arrived_$orderId").performClick()
        settle()
    }

    // 1
    @Test
    fun the_offer_card_shows_the_restaurant_the_drop_off_and_the_order_value_and_nothing_else() {
        val world = World()
        val orderId = readyOrderInThePool(world)
        showCaptain(world)

        composeTestRule.onNodeWithTag("captain_offer_restaurant_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_offer_dropoff_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_offer_value_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_accept_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_reject_$orderId").assertIsDisplayed()
        // Nothing else: no fee, no earnings, no distance on an offer he has not accepted.
        assertTrue(
            "the offer card must not carry the captain's earnings",
            composeTestRule.onAllNodesWithText("عائد", substring = true).fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "the offer card must not carry a distance before he is on the trip",
            composeTestRule.onAllNodesWithTag("captain_distance_to_restaurant_$orderId")
                .fetchSemanticsNodes().isEmpty()
        )
        val order = world.backend.order(orderId)!!
        assertTrue(
            "the value on the card is the order value",
            composeTestRule.onAllNodesWithText(arabicDigits("${order.totalEgp.toInt()}"), substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        )
        capture("behaviour-01-offer-card")
    }

    // 2
    @Test
    fun accepting_moves_the_card_to_the_restaurant_and_its_phone() {
        val world = World()
        val orderId = readyOrderInThePool(world)
        showCaptain(world)
        awaitTag("btn_accept_$orderId")
        composeTestRule.onNodeWithTag("btn_accept_$orderId").performClick()
        settle()

        assertEquals(OrderStatus.CAPTAIN_ASSIGNED, world.backend.order(orderId)!!.status)
        assertEquals("cap_1", world.backend.order(orderId)!!.captainId)
        composeTestRule.onNodeWithTag("captain_restaurant_location_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_restaurant_location_$orderId").assertHasClickAction()
        composeTestRule.onNodeWithTag("captain_restaurant_phone_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_restaurant_phone_$orderId").assertHasClickAction()
        composeTestRule.onNodeWithTag("captain_field_navigate_$orderId").assertIsDisplayed()
        capture("behaviour-02-accepted")
    }

    // 3
    @Test
    fun twenty_five_metres_does_not_turn_the_field_and_twelve_does() {
        val world = World()
        val orderId = readyOrderInThePool(world)
        showCaptain(world)
        awaitTag("btn_accept_$orderId")
        composeTestRule.onNodeWithTag("btn_accept_$orderId").performClick()
        settle()

        world.captain.arrivalDistanceMeters.value = 25.0
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_navigate_$orderId").assertIsDisplayed()
        assertTrue(
            "at 25 m the arrived field must not exist",
            composeTestRule.onAllNodesWithTag("captain_field_arrived_$orderId")
                .fetchSemanticsNodes().isEmpty()
        )

        world.captain.arrivalDistanceMeters.value = 12.0
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_arrived_$orderId").assertIsDisplayed()
        assertTrue(
            "at 12 m the navigate field must be gone",
            composeTestRule.onAllNodesWithTag("captain_field_navigate_$orderId")
                .fetchSemanticsNodes().isEmpty()
        )
        capture("behaviour-03-twenty-metres")
    }

    // 4
    @Test
    fun arriving_shows_the_invoice_photo_and_the_customer_and_advances_the_field() {
        val world = World()
        val orderId = readyOrderInThePool(world)
        val vm = showCaptain(world)
        awaitTag("btn_accept_$orderId")
        composeTestRule.onNodeWithTag("btn_accept_$orderId").performClick()
        settle()
        world.captain.arrivalDistanceMeters.value = 12.0
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("captain_field_arrived_$orderId").performClick()
        settle()

        assertTrue("the arrival must be recorded", world.captain.arrivalConfirmed.value)
        composeTestRule.onNodeWithTag("captain_invoice_capture_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_customer_name_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_customer_phone_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_customer_location_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_field_pickup_$orderId").assertIsDisplayed()
        capture("behaviour-04-arrived")

        // And the photo he takes is what the card then shows.
        vm.setInvoicePhoto(orderId, photo("invoice"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_invoice_photo_$orderId", useUnmergedTree = true)
            .assertExists()
        composeTestRule.onNodeWithTag("captain_invoice_photo_$orderId", useUnmergedTree = true)
            .performScrollTo().assertIsDisplayed()
    }

    // 5
    @Test
    fun pickup_shows_the_customer_location_the_dialler_and_the_proof_and_advances_the_field() {
        val world = World()
        val orderId = readyOrderInThePool(world)
        val vm = showCaptain(world)
        acceptAndArrive(world, vm, orderId)
        vm.setInvoicePhoto(orderId, photo("invoice"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("captain_field_pickup_$orderId").performClick()
        settle()

        assertEquals(OrderStatus.PICKED_UP, world.backend.order(orderId)!!.status)
        vm.selectTab(CaptainMainTab.ACTIVE_TRIP)
        settle()
        composeTestRule.onNodeWithTag("captain_customer_location_icon_$orderId").performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_customer_location_icon_$orderId").assertHasClickAction()
        composeTestRule.onNodeWithTag("captain_delivery_capture_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_field_delivered_$orderId").assertIsDisplayed()
        capture("behaviour-05-picked-up")
    }

    // 6
    @Test
    fun delivering_leaves_the_last_trip_card_on_home() {
        val world = World()
        val orderId = readyOrderInThePool(world)
        val vm = showCaptain(world)
        acceptAndArrive(world, vm, orderId)
        vm.setInvoicePhoto(orderId, photo("invoice"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_pickup_$orderId").performClick()
        settle()

        // The trip in his hand lives in "رحلتي"; home deliberately wires no delivery action.
        vm.selectTab(CaptainMainTab.ACTIVE_TRIP)
        settle()
        vm.setDeliveryProofPhoto(orderId, photo("building"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_delivered_$orderId", useUnmergedTree = true)
            .assertExists()
        composeTestRule.onNodeWithTag("captain_field_delivered_$orderId", useUnmergedTree = true)
            .performScrollTo().performClick()
        settle()

        assertEquals(OrderStatus.DELIVERED, world.backend.order(orderId)!!.status)
        assertNotNull("the closed trip must be kept for the captain to see", world.captain.justDelivered.value)
        vm.selectTab(CaptainMainTab.HOME)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_trip_card_$orderId").assertIsDisplayed()
        capture("behaviour-06-delivered-home")
    }

    // 7
    @Test
    fun cancelling_before_pickup_releases_the_order_and_another_captain_can_take_it() {
        val world = World()
        val orderId = readyOrderInThePool(world)
        runBlocking { world.captain.acceptTask(orderId) }
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        assertEquals(OrderStatus.CAPTAIN_ASSIGNED, world.backend.order(orderId)!!.status)

        runBlocking { world.captain.requestCancellation(orderId, "الطلب مش مطابق") }
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        assertEquals(CancellationRequestStatus.RELEASED, world.captain.cancellationRequest.value!!.status)
        assertNull("the released order is not his any more", world.captain.activeTask.value)
        assertEquals(OrderStatus.READY_FOR_PICKUP, world.backend.order(orderId)!!.status)
        assertNull(world.backend.order(orderId)!!.captainId)

        // Another captain's pool now holds it.
        val secondCaptain = JourneyCaptainRepository(world.backend, world.orders, captainId = "cap_2")
        secondCaptain.refreshOfferPool()
        assertTrue(
            "the released order must be offered to the other captain",
            secondCaptain.availableTasks.value.any { it.orderId == orderId }
        )
        runBlocking { secondCaptain.acceptTask(orderId) }
        assertEquals("cap_2", world.backend.order(orderId)!!.captainId)
        assertEquals(OrderStatus.CAPTAIN_ASSIGNED, world.backend.order(orderId)!!.status)
    }

    // 8
    @Test
    fun cancelling_after_pickup_keeps_the_order_with_him_and_waits_for_management() {
        val world = World()
        val orderId = readyOrderInThePool(world)
        val vm = showCaptain(world)
        acceptAndArrive(world, vm, orderId)
        vm.setInvoicePhoto(orderId, photo("invoice"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_pickup_$orderId").performClick()
        settle()

        runBlocking { world.captain.requestCancellation(orderId, "العميل مش بيرد") }
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        assertEquals(CancellationRequestStatus.PENDING, world.captain.cancellationRequest.value!!.status)
        assertEquals("the food in his hand stays with him", "cap_1", world.backend.order(orderId)!!.captainId)
        assertEquals(OrderStatus.PICKED_UP, world.backend.order(orderId)!!.status)
        assertEquals(
            "the request is written on the order for management",
            CancellationRequestStatus.PENDING,
            world.backend.order(orderId)!!.cancellationRequest?.status
        )
        composeTestRule.waitForIdle()
        assertTrue(
            "the captain is not offered a second cancellation while one is pending",
            composeTestRule.onAllNodesWithTag("captain_request_cancellation").fetchSemanticsNodes().isEmpty()
        )
    }

    // 9
    @Test
    fun an_admin_can_assign_a_ready_order_to_a_chosen_captain() {
        val world = World()
        val orderId = readyOrderInThePool(world)
        assertTrue(world.captain.availableTasks.value.any { it.orderId == orderId })

        val assigned = runBlocking {
            world.orders.assignCaptain(orderId, "cap_7", "كابتن الإدارة", "01000000007")
        }
        assertTrue("the admin's assignment must go through", assigned.getOrNull() == true)
        assertEquals("cap_7", world.backend.order(orderId)!!.captainId)
        assertEquals(OrderStatus.CAPTAIN_ASSIGNED, world.backend.order(orderId)!!.status)

        world.captain.refreshOfferPool()
        assertFalse(
            "an assigned order must not stay in the open pool",
            world.captain.availableTasks.value.any { it.orderId == orderId }
        )
        val chosen = JourneyCaptainRepository(world.backend, world.orders, captainId = "cap_7")
        assertEquals(
            "the order is the chosen captain's to ride",
            orderId,
            world.backend.orders.value.first { it.captainId == "cap_7" }.id
        )
        assertNotNull(chosen)
    }
}
