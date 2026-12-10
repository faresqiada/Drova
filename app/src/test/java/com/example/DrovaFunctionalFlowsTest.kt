package com.example

import com.example.core.result.DrovaResult
import com.example.data.seed.CnmnFactorySeed
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.PaymentMethod
import com.example.domain.model.SavedAddress
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.OrderRepository
import com.example.presentation.customer.CustomerDestination
import com.example.presentation.customer.CustomerViewModel
import com.example.presentation.restaurant.DeliveryRequestState
import com.example.presentation.restaurant.RestaurantViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The flows Fares must never lose, driven through the real view models rather than read off a
 * screenshot: an order that goes all the way out, a restaurant order with nothing filled in, the
 * two cancellations, and the cart arithmetic.
 *
 * A regression here fails the build, so nobody has to notice it in a picture.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DrovaFunctionalFlowsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    /** An order repository that actually keeps what it is given, so the flows can be followed. */
    private class RecordingOrderRepository : OrderRepository by ScreenshotOrderRepository() {
        val orders = MutableStateFlow<List<Order>>(ScreenshotOrders.all)
        val created = mutableListOf<Order>()
        private var nextId = 0

        override val allOrders: StateFlow<List<Order>> = orders

        override suspend fun createNewOrder(order: Order): String {
            created += order
            nextId += 1
            val id = "created-$nextId"
            orders.value = orders.value + order.copy(id = id)
            return id
        }

        override suspend fun createOrder(order: Order, orderPhotoBytes: ByteArray?): DrovaResult<String> =
            DrovaResult.Success(createNewOrder(order))

        override suspend fun cancelOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean> =
            setStatus(orderId, OrderStatus.CANCELLED, reason = reason)

        override suspend fun cancelRestaurantOrder(orderId: String, reason: String): DrovaResult<Boolean> =
            setStatus(orderId, OrderStatus.CANCELLED, reason = reason)

        override suspend fun rejectOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean> =
            setStatus(orderId, OrderStatus.REJECTED, reason = reason)

        override suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus): DrovaResult<Boolean> =
            setStatus(orderId, newStatus)

        override suspend fun advanceOrderStatus(orderId: String, newStatus: OrderStatus): Boolean =
            setStatus(orderId, newStatus) is DrovaResult.Success

        private fun setStatus(orderId: String, status: OrderStatus, reason: String = ""): DrovaResult<Boolean> {
            val current = orders.value
            val target = current.firstOrNull { it.id == orderId }
                ?: return DrovaResult.Error(
                    error = com.example.core.result.DrovaError.Domain.ValidationFailed("missing", "no such order"),
                    messageAr = "الطلب غير موجود",
                    messageEn = "No such order"
                )
            orders.value = current.map {
                if (it.id == orderId) {
                    it.copy(status = status, cancellationReason = reason.ifBlank { it.cancellationReason })
                } else {
                    it
                }
            }
            return DrovaResult.Success(true)
        }

        fun statusOf(orderId: String): OrderStatus? = orders.value.firstOrNull { it.id == orderId }?.status
    }

    private fun customerViewModel(repo: OrderRepository) = CustomerViewModel(
        authRepository = ScreenshotAuthRepository(
            user = User(
                id = "customer-1",
                fullName = "فارس فارس",
                phone = "+201002429787",
                email = "",
                role = UserRole.CUSTOMER
            )
        ),
        restaurantRepository = ScreenshotRestaurantRepository(),
        orderRepository = repo
    )

    private fun restaurantViewModel(repo: OrderRepository) = RestaurantViewModel(
        authRepository = ScreenshotAuthRepository(),
        restaurantRepository = ScreenshotRestaurantRepository(),
        orderRepository = repo
    )

    /** The screens keep their totals in flows that only tick while someone is watching. */
    private fun kotlinx.coroutines.test.TestScope.watch(vararg flows: StateFlow<*>) {
        flows.forEach { flow ->
            backgroundScope.launch { flow.collect { } }
        }
    }

    @Test
    fun cartTotalIsSubtotalPlusDeliveryPlusTheServiceFee() = runTest {
        val repo = RecordingOrderRepository()
        val viewModel = customerViewModel(repo)
        val restaurant = CnmnFactorySeed.restaurant
        viewModel.addToCart(restaurant, restaurant.menu.first(), 2)
        viewModel.addToCart(restaurant, restaurant.menu[1], 1)
        watch(viewModel.cartSubtotalEgp, viewModel.cartDeliveryFeeEgp, viewModel.cartTotalEgp)
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        val subtotal = viewModel.cartSubtotalEgp.value
        val delivery = viewModel.cartDeliveryFeeEgp.value
        val expected = subtotal + delivery + viewModel.platformFeeEgp

        assertEquals("the service fee is 5 EGP", 5.0, viewModel.platformFeeEgp, 0.001)
        assertEquals(expected, viewModel.cartTotalEgp.value, 0.001)
        assertTrue("the cart total must not hide the fee", viewModel.cartTotalEgp.value > subtotal + delivery)
    }

    @Test
    fun customerOrderReachesItsConfirmation() = runTest {
        val repo = RecordingOrderRepository()
        val viewModel = customerViewModel(repo)
        val restaurant = CnmnFactorySeed.restaurant
        viewModel.addToCart(restaurant, restaurant.menu.first(), 1)
        viewModel.selectAddress(
            SavedAddress(
                id = "addr-1",
                labelAr = "البيت",
                labelEn = "Home",
                districtAr = "الحصري",
                detailedAddressAr = "عمارة ١٢",
                isDefault = true
            )
        )
        viewModel.placeOrder()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        assertEquals("one order was written", 1, repo.created.size)
        val placed = repo.created.single()
        assertEquals(OrderStatus.CREATED, placed.status)
        assertEquals("the fee travels with the order", 5.0, placed.platformFeeEgp, 0.001)
        assertTrue("the cart is emptied once the order exists", viewModel.cartItems.value.isEmpty())
        val destination = viewModel.currentDestination.value
        assertTrue(
            "the customer lands on tracking, not back on checkout",
            destination is CustomerDestination.OrderTracking
        )
    }

    @Test
    fun aFailedOrderWriteKeepsTheCartAndOffersTheRetry() = runTest {
        val repo = object : OrderRepository by ScreenshotOrderRepository() {
            override suspend fun createNewOrder(order: Order): String = ""
        }
        val viewModel = customerViewModel(repo)
        val restaurant = CnmnFactorySeed.restaurant
        viewModel.addToCart(restaurant, restaurant.menu.first(), 1)
        viewModel.selectAddress(
            SavedAddress("addr-1", "البيت", "Home", "الحصري", "عمارة ١٢", true)
        )
        viewModel.placeOrder()
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        assertTrue("the retry screen is shown", viewModel.orderSubmitFailed.value)
        assertTrue("the cart is kept so the retry sends the same order", viewModel.cartItems.value.isNotEmpty())
    }

    @Test
    fun customerCanCancelTheirOwnOrder() = runTest {
        val repo = RecordingOrderRepository()
        val viewModel = customerViewModel(repo)
        val order = ScreenshotOrders.all.first { it.status == OrderStatus.CREATED }

        viewModel.cancelOrder(order.id)
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        assertEquals(OrderStatus.CANCELLED, repo.statusOf(order.id))
        assertEquals("تم إلغاء الطلب", viewModel.cancelMessage.value)
    }

    @Test
    fun aRestaurantOrderGoesOutWithEveryFieldEmpty() = runTest {
        val repo = RecordingOrderRepository()
        val viewModel = restaurantViewModel(repo)
        watch(viewModel.restaurantData)
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        viewModel.submitDeliveryRequest(
            zone = "الحصري، ٦ أكتوبر",
            customerName = "",
            customerPhone = "",
            addressDetails = "",
            orderDetails = "",
            paymentMethod = PaymentMethod.CASH_ON_DELIVERY,
            orderPhotoBytes = null
        )
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.deliveryRequestState.value
        assertTrue("an order with nothing but a zone must still be accepted", state is DeliveryRequestState.Success)
        assertTrue("the request reached the order store", repo.created.isNotEmpty())
        assertNotNull(repo.created.last().orderNumber)
    }

    @Test
    fun restaurantCanCancelAConfirmedOrder() = runTest {
        val repo = RecordingOrderRepository()
        val viewModel = restaurantViewModel(repo)
        val confirmed = ScreenshotOrders.all.first { it.status == OrderStatus.RESTAURANT_CONFIRMED }
        watch(viewModel.restaurantData)
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        viewModel.cancelOrder(confirmed.id)
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        assertEquals(OrderStatus.CANCELLED, repo.statusOf(confirmed.id))
    }

    @Test
    fun restaurantConfirmsThenStartsPreparing() = runTest {
        val repo = RecordingOrderRepository()
        val viewModel = restaurantViewModel(repo)
        val fresh = ScreenshotOrders.all.first { it.status == OrderStatus.CREATED }
        watch(viewModel.restaurantData)
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        viewModel.confirmOrder(fresh.id)
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        assertEquals(OrderStatus.RESTAURANT_CONFIRMED, repo.statusOf(fresh.id))

        viewModel.startPreparing(fresh.id)
        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        assertEquals(OrderStatus.PREPARING, repo.statusOf(fresh.id))
    }
}
