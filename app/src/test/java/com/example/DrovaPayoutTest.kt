package com.example

import com.example.domain.model.DrovaPayout
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The restaurant is paid the whole subtotal while the platform takes no commission, and the same
 * arithmetic deducts a cut when a rate is set. The order model follows the one rate, not its own
 * hardcoded factor.
 */
class DrovaPayoutTest {

    private fun order(subtotal: Double, status: OrderStatus) = Order(
        id = "o-1",
        orderNumber = "1001",
        customerId = "c-1",
        customerName = "Customer",
        customerPhone = "01000000000",
        deliveryAddressAr = "6 أكتوبر — الحي الأول",
        restaurantId = "r-1",
        restaurantNameAr = "Cnmn factory",
        restaurantAddressAr = "West Point Mall",
        items = emptyList(),
        subtotalEgp = subtotal,
        deliveryFeeEgp = 15.0,
        status = status,
        createdAtFormatted = "9:00 PM"
    )

    @Test
    fun `no commission means the restaurant keeps the whole subtotal`() {
        assertFalse("the platform must not take a cut right now", DrovaPayout.takesCommission)
        assertEquals(0.0, DrovaPayout.COMMISSION_RATE_PERCENT, 1e-9)
        assertEquals(100.0, DrovaPayout.restaurantPayoutEgp(100.0), 1e-9)
        assertEquals(0.0, DrovaPayout.commissionEgp(100.0), 1e-9)
    }

    @Test
    fun `the order model follows the rate instead of a hardcoded factor`() {
        assertEquals(250.0, order(250.0, OrderStatus.COMPLETED).netRestaurantPayoutEgp, 1e-9)
    }

    @Test
    fun `turning the rate back on deducts the same percentage everywhere`() {
        assertEquals(88.0, DrovaPayout.payoutEgpAt(12.0, 100.0), 1e-9)
        assertEquals(12.0, 100.0 - DrovaPayout.payoutEgpAt(12.0, 100.0), 1e-9)
    }

    @Test
    fun `only delivered and completed orders count as money earned`() {
        assertTrue(DrovaPayout.isSettled(order(100.0, OrderStatus.COMPLETED)))
        assertTrue(DrovaPayout.isSettled(order(100.0, OrderStatus.DELIVERED)))
        assertFalse(DrovaPayout.isSettled(order(100.0, OrderStatus.CREATED)))
        assertFalse(DrovaPayout.isSettled(order(100.0, OrderStatus.CANCELLED)))
    }
}
