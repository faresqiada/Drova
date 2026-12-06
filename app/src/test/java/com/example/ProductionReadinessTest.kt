package com.example

import com.example.core.location.LocationUtils
import com.example.data.local.source.SessionManager
import com.example.data.repository.toDeliveryTask
import com.example.domain.model.Order
import com.example.domain.model.OrderItem
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderTimelineEvent
import com.example.domain.model.PaymentMethod
import com.example.domain.model.User
import com.example.domain.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Domain-level readiness checks.
 *
 * The order pipeline itself (Firestore persistence plus the published security rules) is covered by
 * the live end-to-end run against the real database; these tests keep the pure logic honest on the
 * JVM without a Firebase app.
 */
class ProductionReadinessTest {

    private fun sampleOrder(
        status: OrderStatus = OrderStatus.CREATED,
        deliveryFeeEgp: Double = 100.0,
        items: List<OrderItem> = emptyList()
    ) = Order(
        id = "DROVA-1001",
        orderNumber = "DRV-1001",
        customerId = "cust_ahmed",
        customerName = "Ahmed Mostafa",
        customerPhone = "+201012345678",
        deliveryAddressAr = "شارع النصر، المعادي، القاهرة",
        restaurantId = "rest_1",
        restaurantNameAr = "شاورما الريم المعادي",
        restaurantAddressAr = "شارع 9، المعادي، القاهرة",
        items = items,
        subtotalEgp = 290.0,
        deliveryFeeEgp = deliveryFeeEgp,
        totalEgp = 315.0,
        status = status,
        paymentMethod = PaymentMethod.CASH_ON_DELIVERY,
        createdAtFormatted = "اليوم، 02:00 م"
    )

    @Test
    fun `only closed statuses are terminal`() {
        assertTrue(sampleOrder(OrderStatus.COMPLETED).isTerminal)
        assertTrue(sampleOrder(OrderStatus.CANCELLED).isTerminal)
        assertTrue(sampleOrder(OrderStatus.REJECTED).isTerminal)

        assertFalse(sampleOrder(OrderStatus.CREATED).isTerminal)
        assertFalse(sampleOrder(OrderStatus.RESTAURANT_CONFIRMED).isTerminal)
        assertFalse(sampleOrder(OrderStatus.PREPARING).isTerminal)
        assertFalse(sampleOrder(OrderStatus.READY_FOR_PICKUP).isTerminal)
        assertFalse(sampleOrder(OrderStatus.CAPTAIN_ASSIGNED).isTerminal)
        assertFalse(sampleOrder(OrderStatus.PICKED_UP).isTerminal)
        assertFalse(sampleOrder(OrderStatus.ON_THE_WAY).isTerminal)
        assertFalse(sampleOrder(OrderStatus.DELIVERED).isTerminal)
    }

    @Test
    fun `timeline keeps every stage in order and never mutates the previous copy`() {
        val created = sampleOrder()
        assertEquals(0, created.timeline.size)

        val stages = listOf(
            OrderStatus.RESTAURANT_CONFIRMED,
            OrderStatus.PREPARING,
            OrderStatus.READY_FOR_PICKUP,
            OrderStatus.CAPTAIN_ASSIGNED,
            OrderStatus.PICKED_UP,
            OrderStatus.ON_THE_WAY,
            OrderStatus.DELIVERED,
            OrderStatus.COMPLETED
        )

        var current = created.copy(
            timeline = listOf(OrderTimelineEvent(status = OrderStatus.CREATED, actorRole = UserRole.CUSTOMER))
        )
        stages.forEach { status ->
            current = current.copy(
                status = status,
                timeline = current.timeline + OrderTimelineEvent(status = status, actorRole = UserRole.CAPTAIN)
            )
        }

        assertEquals(OrderStatus.COMPLETED, current.status)
        assertEquals(9, current.timeline.size)
        assertEquals(OrderStatus.CREATED, current.timeline.first().status)
        assertEquals(OrderStatus.COMPLETED, current.timeline.last().status)
        assertEquals(0, created.timeline.size)
    }

    @Test
    fun `delivery task earnings keep the 85 percent floor and the fixed bonus`() {
        val task = sampleOrder(deliveryFeeEgp = 100.0).toDeliveryTask()
        assertEquals(85.0, task.baseEarningsEgp, 0.01)
        assertEquals(7.5, task.bonusEgp, 0.01)
        assertEquals(92.5, task.estimatedEarningsEgp, 0.01)

        val floored = sampleOrder(deliveryFeeEgp = 20.0).toDeliveryTask()
        assertEquals(25.0, floored.baseEarningsEgp, 0.01)
        assertEquals(32.5, floored.estimatedEarningsEgp, 0.01)
    }

    @Test
    fun `delivery task summarises the items and falls back for an empty order`() {
        val items = listOf(
            OrderItem(id = "i1", nameAr = "شاورما", nameEn = "Shawarma", quantity = 2, unitPriceEgp = 50.0),
            OrderItem(id = "i2", nameAr = "سلطة", nameEn = "Salad", quantity = 1, unitPriceEgp = 20.0)
        )
        assertEquals("2 شاورما + 1 سلطة", sampleOrder(items = items).toDeliveryTask().itemsSummary)
        assertEquals("طلب طعام جاهز", sampleOrder().toDeliveryTask().itemsSummary)
    }

    @Test
    fun `LocationUtils Haversine distance and ETA calculations`() {
        // Cairo Tower (30.0459, 31.2243) to Tahrir Square (30.0444, 31.2357) ~ 1.1 km
        val distanceKm = LocationUtils.calculateDistanceKm(30.0459, 31.2243, 30.0444, 31.2357)
        assertTrue(distanceKm in 0.8..1.5)

        val (arLabel, enLabel) = LocationUtils.formatDistance(distanceKm)
        assertTrue(arLabel.contains("كم"))
        assertTrue(enLabel.contains("km"))

        val travelMinutes = LocationUtils.estimateTravelTimeMinutes(distanceKm)
        assertTrue(travelMinutes >= 5)

        val totalMinutes = LocationUtils.estimateTotalDeliveryTimeMinutes(distanceKm)
        assertTrue(totalMinutes >= 15)
    }

    @Test
    fun `SessionManager user session lifecycle`() {
        val session = SessionManager()
        assertFalse(session.isAuthenticated)
        assertNull(session.currentUser.value)

        val testUser = User(
            id = "usr_001",
            fullName = "Tariq Ibrahim",
            phone = "+201001112222",
            role = UserRole.RESTAURANT
        )

        session.setCurrentUser(testUser)
        session.setAuthToken("auth_header_token_xyz")
        assertTrue(session.isAuthenticated)
        assertEquals(testUser, session.currentUser.value)
        assertEquals("auth_header_token_xyz", session.authToken.value)

        session.clearSession()
        assertFalse(session.isAuthenticated)
        assertNull(session.currentUser.value)
        assertNull(session.authToken.value)
    }
}
