package com.example.domain.repository

import com.example.core.result.DrovaResult
import com.example.domain.model.PickupProof
import com.example.domain.model.PickupProofConfirmation
import java.io.File
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderTimelineEvent
import kotlinx.coroutines.flow.StateFlow

/**
 * Single source of truth interface for Order management across Customer, Restaurant, and Captain modules.
 */
interface OrderRepository {
    val allOrders: StateFlow<List<Order>>

    // Synchronous / Memory Queries
    fun getCustomerOrders(customerId: String): List<Order>
    fun getRestaurantOrders(restaurantId: String): List<Order>
    fun getCaptainOrders(captainId: String): List<Order>
    fun getAvailableOrdersForCaptains(): List<Order>
    fun getOrderById(orderId: String): Order?

    // Standard Direct Mutators (Preserved for compatibility)
    suspend fun advanceOrderStatus(orderId: String, newStatus: OrderStatus): Boolean
    suspend fun assignCaptainToOrder(
        orderId: String,
        captainId: String,
        captainName: String,
        captainPhone: String
    ): Boolean
    suspend fun cancelOrder(orderId: String, reason: String): Boolean
    suspend fun rejectOrder(orderId: String, reason: String): Boolean
    suspend fun createNewOrder(order: Order): String

    // Backend-Ready DrovaResult Operations
    /**
     * Creates the order. [orderPhotoBytes] is an optional JPEG of the order sheet: the photo's path
     * is written on the order as it is created, and the file is uploaded right after.
     */
    suspend fun createOrder(order: Order, orderPhotoBytes: ByteArray? = null): DrovaResult<String>
    suspend fun getOrder(orderId: String): DrovaResult<Order?>
    suspend fun fetchCustomerOrders(customerId: String): DrovaResult<List<Order>>
    suspend fun fetchRestaurantOrders(restaurantId: String): DrovaResult<List<Order>>
    suspend fun fetchCaptainOrders(captainId: String): DrovaResult<List<Order>>
    suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus): DrovaResult<Boolean>
    suspend fun confirmPickupWithProof(orderId: String, captainId: String, imageFile: File): PickupProofConfirmation
    suspend fun applyValidatedPickupProof(orderId: String, captainId: String, proof: PickupProof): DrovaResult<Boolean>
    suspend fun assignCaptain(
        orderId: String,
        captainId: String,
        captainName: String,
        captainPhone: String
    ): DrovaResult<Boolean>
    suspend fun cancelOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean>

    /** The restaurant cancels its own order or delivery trip before the food is picked up. */
    suspend fun cancelRestaurantOrder(orderId: String, reason: String): DrovaResult<Boolean>

    /**
     * The captain asks to be taken off the order and gives his reason. The order stays with him
     * until management decides; the request is written on the order so they can see it.
     */
    suspend fun requestCaptainCancellation(
        orderId: String,
        captainId: String,
        reason: String
    ): DrovaResult<Boolean>

    /**
     * The captain is taken off an order he has not picked up yet: it goes back to the pool so any
     * other captain can take it, and management can still assign it themselves.
     */
    suspend fun releaseOrderToPool(orderId: String, captainId: String): DrovaResult<Boolean>

    /**
     * The captain stores the photo of the building on the order and points the order at it. The
     * order can only move to DELIVERED once that photo is there.
     */
    suspend fun attachDeliveryProof(
        orderId: String,
        captainId: String,
        photoBytes: ByteArray
    ): DrovaResult<String>
    suspend fun rejectOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean>
    suspend fun addTimelineEvent(orderId: String, event: OrderTimelineEvent): DrovaResult<Boolean>

    /** Publishes the captain's live position onto the order the customer is tracking. */
    suspend fun updateCaptainCoordinates(orderId: String, latitude: Double, longitude: Double): Boolean

    /** Saves the customer's stars for the restaurant and the captain, plus their note. */
    suspend fun submitOrderRating(
        orderId: String,
        restaurantStars: Int,
        captainStars: Int,
        note: String
    ): Boolean
}
