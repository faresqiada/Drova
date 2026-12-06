package com.example

import com.example.data.order.OrderQueryPlan
import com.example.domain.model.OrderStatus
import com.example.domain.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The order listeners must always carry the filter the Firestore rules expect.
 * An unfiltered query is denied for every role except admin, which shows up as an empty app.
 */
class OrderQueryPlanTest {

    @Test
    fun customerListsOnlyOwnOrders() {
        val plan = OrderQueryPlan.forRole(UserRole.CUSTOMER, "cust_1")
        assertEquals(1, plan.size)
        assertEquals(1, plan[0].size)
        assertEquals("customerId", plan[0][0].field)
        assertEquals("cust_1", plan[0][0].value)
    }

    @Test
    fun restaurantListsOnlyItsOwnOrders() {
        val plan = OrderQueryPlan.forRole(UserRole.RESTAURANT, "rest_1")
        assertEquals(1, plan.size)
        assertEquals("restaurantId", plan[0][0].field)
        assertEquals("rest_1", plan[0][0].value)
    }

    @Test
    fun captainListsOwnDeliveriesAndUnclaimedReadyOrders() {
        val plan = OrderQueryPlan.forRole(UserRole.CAPTAIN, "cap_1")
        assertEquals(2, plan.size)

        assertEquals(listOf("captainId"), plan[0].map { it.field })
        assertEquals("cap_1", plan[0][0].value)

        assertEquals(listOf("status", "captainId"), plan[1].map { it.field })
        assertEquals(OrderStatus.READY_FOR_PICKUP.name, plan[1][0].value)
        assertEquals(null, plan[1][1].value)
    }

    @Test
    fun adminKeepsTheUnfilteredView() {
        val plan = OrderQueryPlan.forRole(UserRole.ADMIN, "admin_1")
        assertEquals(1, plan.size)
        assertTrue(plan[0].isEmpty())
    }

    @Test
    fun everyNonAdminPlanCarriesAtLeastOneFilter() {
        listOf(UserRole.CUSTOMER, UserRole.RESTAURANT, UserRole.CAPTAIN).forEach { role ->
            OrderQueryPlan.forRole(role, "uid_1").forEach { filters ->
                assertTrue("$role has an unfiltered listener", filters.isNotEmpty())
                filters.forEach { assertTrue("blank field for $role", it.field.isNotBlank()) }
            }
        }
    }
}
