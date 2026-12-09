package com.example.data.order

import com.example.domain.model.OrderStatus
import com.example.domain.model.UserRole

/** One equality filter on the orders collection. */
data class OrderFilter(val field: String, val value: Any?)

/**
 * The queries the app may run against the orders collection for each role.
 *
 * Firestore checks a list query against the same fields the rules use, so the app must never
 * listen to orders without one of these filters: an unfiltered query is denied for every role
 * except admin, and a wrong filter silently returns nothing.
 */
object OrderQueryPlan {

    /** One entry per listener; several entries are merged into a single order list. */
    fun forRole(
        role: UserRole,
        uid: String,
        /** The restaurant document id this account owns, when it is not the uid. */
        restaurantId: String? = null
    ): List<List<OrderFilter>> = when (role) {
        UserRole.CUSTOMER -> listOf(listOf(OrderFilter("customerId", uid)))
        // Orders carry the restaurant document id, which is not the account uid.
        UserRole.RESTAURANT -> listOf(listOf(OrderFilter("restaurantId", restaurantId ?: uid)))
        UserRole.CAPTAIN -> listOf(
            // The captain's own deliveries.
            listOf(OrderFilter("captainId", uid)),
            // Unclaimed orders waiting for a captain; the rules allow this one only with both filters.
            listOf(
                OrderFilter("status", OrderStatus.READY_FOR_PICKUP.name),
                OrderFilter("captainId", null)
            )
        )
        UserRole.ADMIN -> listOf(emptyList())
    }
}
