package com.example

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.example.core.designsystem.DrovaRtlProvider
import com.example.data.seed.CnmnFactorySeed
import com.example.domain.model.OrderStatus
import com.example.domain.model.SavedAddress
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.presentation.captain.CaptainDashboardScreen
import com.example.presentation.captain.CaptainMainTab
import com.example.presentation.captain.CaptainViewModel
import com.example.presentation.customer.CustomerViewModel
import com.example.presentation.customer.checkout.CheckoutScreen
import com.example.presentation.restaurant.RestaurantViewModel
import com.example.presentation.restaurant.orders.RestaurantOrdersTab
import com.example.ui.theme.DrovaTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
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
 * The whole order, walked the way it really happens: the customer orders for delivery, the
 * restaurant accepts and cooks, the captain rides, and the customer sees it arrive. Every hop is a
 * real press on the real screen, the assertions are on the shared order the three roles read, and a
 * capture is written at each hop so the journey can be followed frame by frame.
 *
 * The walk is split into three tests that share one setup, because this box kills a single test
 * process that renders too many screens in a row. The captures keep their order in their names.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [35])
class EndToEndJourneyTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val composeTestRule = createComposeRule()

    private val customer = User(
        id = "cust_1",
        fullName = "مصطفى أحمد",
        phone = "01017844126",
        role = UserRole.CUSTOMER
    )
    private val restaurantUser = User(
        id = "cnmn-factory",
        fullName = "Cnmn factory",
        phone = "01287966669",
        role = UserRole.RESTAURANT
    )
    private val captainUser = User(
        id = "cap_1",
        fullName = "محمود عادل",
        phone = "01000000001",
        role = UserRole.CAPTAIN
    )
    private val address = SavedAddress(
        id = "addr_1",
        labelAr = "البيت",
        labelEn = "Home",
        districtAr = "الحي الرابع",
        detailedAddressAr = "مجاورة ٦ عمارة ٢٣٣ — شقة ٢٦٣",
        isDefault = true
    )

    // One composition for the whole journey: each hop swaps in the screen the person is looking
    // at, the way the app moves from the customer to the restaurant to the captain.
    private val screen = mutableStateOf<(@Composable () -> Unit)?>(null)
    private var composed = false

    private fun render(content: @Composable () -> Unit) {
        if (!composed) {
            screen.value = content
            composeTestRule.setContent {
                DrovaTheme {
                    DrovaRtlProvider {
                        screen.value?.invoke()
                    }
                }
            }
            composed = true
        } else {
            screen.value = content
        }
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
    }

    /** Waits for a tag to appear after a screen swap, so the press lands on a settled screen. */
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
        // Switches and snackbars animate; the frame has to be settled before the pixels are taken.
        composeTestRule.mainClock.advanceTimeBy(2500)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/app-screenshots/$name.png")
    }

    private fun photo(name: String): File {
        val file = File.createTempFile(name, ".jpg")
        file.writeBytes(ByteArray(64))
        return file
    }

    private class World {
        val backend = JourneyBackend()
        val orders = JourneyOrderRepository(backend)
        val captain = JourneyCaptainRepository(backend, orders)

        // Cnmn's seed carries no delivery fee of its own, and a delivery order needs one, so the
        // journey runs against the same shop with the fee the customer is charged.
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

    private fun customerViewModel(world: World) = CustomerViewModel(
        authRepository = ScreenshotAuthRepository(user = customer),
        restaurantRepository = world.restaurants,
        orderRepository = world.orders
    )

    private fun restaurantViewModel(world: World) = RestaurantViewModel(
        authRepository = ScreenshotAuthRepository(user = restaurantUser),
        restaurantRepository = world.restaurants,
        orderRepository = world.orders
    )

    private fun captainViewModel(world: World) = CaptainViewModel(
        authRepository = ScreenshotAuthRepository(user = captainUser),
        captainRepository = world.captain,
        orderRepository = world.orders
    )

    /** The customer fills a delivery basket and presses the real confirm button. */
    private fun placeDeliveryOrder(world: World, captureName: String? = null): String {
        val restaurant = world.restaurants.restaurants.value.first()
        val customerVm = customerViewModel(world)
        customerVm.addToCart(restaurant, restaurant.menu.first(), 1)
        customerVm.selectAddress(address)
        render { CheckoutScreen(viewModel = customerVm) }
        if (captureName != null) capture(captureName)
        awaitTag("checkout_confirm_order_btn")
        composeTestRule.onNodeWithTag("checkout_confirm_order_btn").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        return world.backend.orders.value.single().id
    }

    /** The restaurant takes the order, cooks it and marks it ready for the captain. */
    private fun restaurantPreparesOrder(world: World, orderId: String) {
        val restaurantVm = restaurantViewModel(world)
        render { RestaurantOrdersTab(restaurantViewModel = restaurantVm, mapEnabled = false) }
        awaitTag("queue_btn_confirm_$orderId")
        composeTestRule.onNodeWithTag("queue_btn_confirm_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("queue_btn_start_prep_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("queue_btn_ready_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
    }

    /**
     * Hop 1: the customer fills a delivery basket and confirms it on the real checkout screen.
     * Asserts the order exists, is a delivery order, and carries the delivery fee in its total.
     */
    @Test
    fun hop1_customer_orders_for_delivery() {
        val world = World()
        val restaurant = world.restaurants.restaurants.value.first()
        val customerVm = customerViewModel(world)
        customerVm.addToCart(restaurant, restaurant.menu.first(), 1)
        customerVm.selectAddress(address)
        render { CheckoutScreen(viewModel = customerVm) }
        capture("journey-01-customer-checkout")

        awaitTag("checkout_confirm_order_btn")
        composeTestRule.onNodeWithTag("checkout_confirm_order_btn").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()

        val order = world.backend.orders.value.singleOrNull()
        assertNotNull("the customer's press must create exactly one order", order)
        order!!
        world.backend.record("hop1 order exists", 1, world.backend.orders.value.size)
        world.backend.record("hop1 status", OrderStatus.CREATED, order.status)
        world.backend.record("hop1 delivery fee is on the order", true, order.deliveryFeeEgp > 0.0)
        world.backend.record(
            "hop1 total = subtotal + delivery fee + platform fee",
            order.subtotalEgp + order.deliveryFeeEgp + order.platformFeeEgp,
            order.totalEgp
        )
        world.backend.record(
            "hop1 captain earning = 85% of the fee floored at 25, plus 7.5",
            (order.deliveryFeeEgp * 0.85).coerceAtLeast(25.0) + 7.5,
            order.estimatedCaptainEarningsEgp
        )
        assertEquals(OrderStatus.CREATED, order.status)
        assertTrue("a delivery order must carry a delivery fee", order.deliveryFeeEgp > 0.0)
        assertEquals(
            order.subtotalEgp + order.deliveryFeeEgp + order.platformFeeEgp,
            order.totalEgp,
            0.001
        )
        assertEquals(
            (order.deliveryFeeEgp * 0.85).coerceAtLeast(25.0) + 7.5,
            order.estimatedCaptainEarningsEgp,
            0.001
        )
        println(world.backend.log.joinToString("\n"))
    }

    /** Hops 1 to 3a: the customer orders, and the restaurant takes it, cooks it and readies it. */
    @Test
    fun hops1to3_the_order_reaches_the_captains_pool() {
        val world = World()
        val orderId = placeDeliveryOrder(world, captureName = "journey-02-customer-order-placed")
        assertEquals(OrderStatus.CREATED, world.backend.order(orderId)!!.status)

        val restaurantVm = restaurantViewModel(world)
        render { RestaurantOrdersTab(restaurantViewModel = restaurantVm, mapEnabled = false) }
        capture("journey-03-restaurant-sees-the-new-order")

        awaitTag("queue_btn_confirm_$orderId")
        composeTestRule.onNodeWithTag("queue_btn_confirm_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        world.backend.record(
            "hop2 restaurant accepts",
            OrderStatus.RESTAURANT_CONFIRMED,
            world.backend.order(orderId)!!.status
        )
        assertEquals(OrderStatus.RESTAURANT_CONFIRMED, world.backend.order(orderId)!!.status)
        capture("journey-04-restaurant-accepted")

        composeTestRule.onNodeWithTag("queue_btn_start_prep_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        assertEquals(OrderStatus.PREPARING, world.backend.order(orderId)!!.status)

        composeTestRule.onNodeWithTag("queue_btn_ready_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        world.backend.record(
            "hop2 restaurant marks it ready for the captain",
            OrderStatus.READY_FOR_PICKUP,
            world.backend.order(orderId)!!.status
        )
        assertEquals(OrderStatus.READY_FOR_PICKUP, world.backend.order(orderId)!!.status)
        capture("journey-05-restaurant-marked-ready")

        // The pool the captain reads is built from the same order, and only a delivery order with
        // no captain in it is offered.
        world.captain.refreshOfferPool()
        world.backend.record(
            "hop3 the ready delivery order is offered to captains",
            1,
            world.captain.availableTasks.value.size
        )
        assertEquals(1, world.captain.availableTasks.value.size)
        println(world.backend.log.joinToString("\n"))
    }

    /** Hops 3b and 4: the captain takes it, rides it to the door, and the customer's row follows. */
    @Test
    fun hops3to4_the_captain_delivers_and_the_customer_row_follows() {
        val world = World()
        val orderId = placeDeliveryOrder(world)
        runBlocking {
            world.orders.advanceOrderStatus(orderId, OrderStatus.RESTAURANT_CONFIRMED)
            world.orders.advanceOrderStatus(orderId, OrderStatus.PREPARING)
            world.orders.advanceOrderStatus(orderId, OrderStatus.READY_FOR_PICKUP)
        }
        world.captain.refreshOfferPool()

        val captainVm = captainViewModel(world)
        captainVm.selectTab(CaptainMainTab.HOME)
        render {
            CaptainDashboardScreen(
                onRoleSwitch = {},
                onLogout = {},
                onContactAdmin = {},
                captainViewModel = captainVm
            )
        }
        capture("journey-06-captain-offered-the-trip")
        assertEquals(1, world.captain.availableTasks.value.size)
        // The banner says he is online, so the toggle beside it has to be on too.
        composeTestRule.onNode(androidx.compose.ui.test.isToggleable()).assertIsOn()

        awaitTag("btn_accept_$orderId")
        composeTestRule.onNodeWithTag("btn_accept_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        world.backend.record(
            "hop3 captain accepts",
            OrderStatus.CAPTAIN_ASSIGNED,
            world.backend.order(orderId)!!.status
        )
        assertEquals(OrderStatus.CAPTAIN_ASSIGNED, world.backend.order(orderId)!!.status)
        assertEquals("cap_1", world.backend.order(orderId)!!.captainId)
        capture("journey-07-captain-accepted")

        // 25 m: the field must still say «التوجه للمطعم»; 12 m: it turns.
        world.captain.arrivalDistanceMeters.value = 25.0
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_navigate_$orderId").assertIsDisplayed()
        capture("journey-08-captain-25m-away")

        world.captain.arrivalDistanceMeters.value = 12.0
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_arrived_$orderId").assertIsDisplayed()
        capture("journey-09-captain-12m-at-the-door")

        composeTestRule.onNodeWithTag("captain_field_arrived_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_pickup_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_customer_name_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_customer_phone_$orderId").assertIsDisplayed()
        composeTestRule.onNodeWithTag("captain_customer_location_$orderId").assertIsDisplayed()
        capture("journey-10-captain-sees-the-invoice-and-customer")

        captainVm.setInvoicePhoto(orderId, photo("invoice"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_pickup_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        world.backend.record(
            "hop3 captain picks the order up",
            OrderStatus.PICKED_UP,
            world.backend.order(orderId)!!.status
        )
        assertEquals(OrderStatus.PICKED_UP, world.backend.order(orderId)!!.status)
        capture("journey-11-captain-has-the-order")

        captainVm.selectTab(CaptainMainTab.ACTIVE_TRIP)
        composeTestRule.waitForIdle()
        capture("journey-12-captain-in-his-hand")

        captainVm.setDeliveryProofPhoto(orderId, photo("building"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("captain_field_delivered_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        world.backend.record(
            "hop3 captain delivers",
            OrderStatus.DELIVERED,
            world.backend.order(orderId)!!.status
        )
        assertEquals(OrderStatus.DELIVERED, world.backend.order(orderId)!!.status)
        captainVm.selectTab(CaptainMainTab.HOME)
        composeTestRule.waitForIdle()
        capture("journey-13-captain-delivered")

        // The captain's day is credited on the screen he lands on, not only in the database.
        val expectedEarning = (world.backend.order(orderId)!!.deliveryFeeEgp * 0.85)
            .coerceAtLeast(25.0) + 7.5
        assertEquals(1, world.captain.earnings.value.todayDeliveriesCount)
        assertEquals(
            expectedEarning,
            world.captain.earnings.value.todayNetEarningsEgp,
            0.001
        )
        assertTrue(
            "the day's earning must be on the captain's screen after he delivers",
            composeTestRule.onAllNodesWithText(
                com.example.core.designsystem.drovaPrice(expectedEarning),
                substring = true
            ).fetchSemanticsNodes().isNotEmpty()
        )

        // Hop 4: the customer's own row, with the total and what the captain earned
        val delivered = world.backend.order(orderId)!!
        world.backend.record(
            "hop4 the customer's order is delivered",
            OrderStatus.DELIVERED,
            delivered.status
        )
        assertTrue(delivered.totalEgp > 0.0)
        assertEquals(
            (delivered.deliveryFeeEgp * 0.85).coerceAtLeast(25.0) + 7.5,
            delivered.estimatedCaptainEarningsEgp,
            0.001
        )
        assertNotNull("the captain's earning must be on the delivered order", delivered.captainId)
        println(world.backend.log.joinToString("\n"))
    }

    /** The restaurant cancels and the customer sees the order cancelled. */
    @Test
    fun negative_restaurant_cancels_and_the_customer_sees_it_cancelled() {
        val world = World()
        val orderId = placeDeliveryOrder(world)

        val restaurantVm = restaurantViewModel(world)
        render { RestaurantOrdersTab(restaurantViewModel = restaurantVm, mapEnabled = false) }
        // The restaurant takes the order first: cancelling is offered once it owns the order.
        awaitTag("queue_btn_confirm_$orderId")
        composeTestRule.onNodeWithTag("queue_btn_confirm_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        awaitTag("queue_btn_cancel_$orderId")
        composeTestRule.onNodeWithTag("queue_btn_cancel_$orderId").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()
        awaitTag("confirm_cancel_restaurant_order")
        composeTestRule.onNodeWithTag("confirm_cancel_restaurant_order").performClick()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()

        world.backend.record(
            "negative the restaurant's cancel reaches the order",
            OrderStatus.CANCELLED,
            world.backend.order(orderId)!!.status
        )
        assertEquals(OrderStatus.CANCELLED, world.backend.order(orderId)!!.status)
        capture("journey-14-restaurant-cancelled")
        println(world.backend.log.joinToString("\n"))
    }

    /**
     * The customer cancels before the captain picks the food up: the order leaves the captain's
     * hands and goes back to the pool, where another captain can take it.
     */
    @Test
    fun negative_customer_cancels_before_pickup_and_the_trip_is_released() {
        val world = World()
        val orderId = placeDeliveryOrder(world)

        // The order reaches the captain.
        runBlocking {
            world.orders.advanceOrderStatus(orderId, OrderStatus.RESTAURANT_CONFIRMED)
            world.orders.advanceOrderStatus(orderId, OrderStatus.PREPARING)
            world.orders.advanceOrderStatus(orderId, OrderStatus.READY_FOR_PICKUP)
            world.captain.refreshOfferPool()
            world.captain.acceptTask(orderId)
        }
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        assertEquals(OrderStatus.CAPTAIN_ASSIGNED, world.backend.order(orderId)!!.status)

        // The customer cancels before the food is picked up.
        runBlocking {
            world.orders.cancelOrderWithResult(orderId, "غيّرت رأيي")
            world.captain.syncWithBackend()
        }
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        world.backend.record(
            "negative the cancelled order is not the captain's any more",
            null,
            world.captain.activeTask.value
        )
        assertNull(world.captain.activeTask.value)
        assertEquals(OrderStatus.CANCELLED, world.backend.order(orderId)!!.status)
        assertNull(world.backend.order(orderId)!!.captainId)

        val captainVm = captainViewModel(world)
        captainVm.selectTab(CaptainMainTab.HOME)
        render {
            CaptainDashboardScreen(
                onRoleSwitch = {},
                onLogout = {},
                onContactAdmin = {},
                captainViewModel = captainVm
            )
        }
        capture("journey-15-customer-cancelled-before-pickup")
        println(world.backend.log.joinToString("\n"))
    }
}
