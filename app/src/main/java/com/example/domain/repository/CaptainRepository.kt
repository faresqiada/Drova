package com.example.domain.repository

import com.example.domain.model.*
import java.io.File
import kotlinx.coroutines.flow.StateFlow

interface CaptainRepository {
    val isOnline: StateFlow<Boolean>
    val captainMode: StateFlow<CaptainMode>
    val earnings: StateFlow<CaptainEarnings>
    val shiftData: StateFlow<CaptainShiftData>
    val availableTasks: StateFlow<List<DeliveryTask>>
    /** Orders the captain picked up on his way, waiting for the active trip to finish. */
    val queuedTasks: StateFlow<List<DeliveryTask>>
    val activeTask: StateFlow<DeliveryTask?>
    val completedTasks: StateFlow<List<DeliveryTask>>

    /**
     * The trip he closed with the last field, kept after it leaves his active trips so the
     * «سلمت الطلب» tap has something to land on instead of an empty page.
     */
    val justDelivered: StateFlow<DeliveryTask?>
    val transactions: StateFlow<List<CaptainTransaction>>
    val notifications: StateFlow<List<CaptainNotification>>
    val alternatePayoutPhone: StateFlow<String?>

    suspend fun toggleOnlineStatus(online: Boolean)
    suspend fun setCaptainMode(mode: CaptainMode): Boolean
    suspend fun acceptTask(orderId: String): Boolean
    suspend fun acceptOnTheWayTask(orderId: String): Boolean
    suspend fun updateTaskStatus(orderId: String, newStatus: OrderStatus): Boolean

    /**
     * The captain's live distance to the restaurant of the active trip, in metres, or null while
     * there is no position yet. The card's field turns into «وصلت المطعم» at
     * [com.example.domain.model.CaptainArrival.AT_RESTAURANT_METERS] and not before.
     */
    val arrivalDistanceMeters: StateFlow<Double?>

    /** True once the captain pressed «وصلت المطعم» on the active trip. */
    val arrivalConfirmed: StateFlow<Boolean>

    /** The captain's cancellation request on the active trip, or null when there is none. */
    val cancellationRequest: StateFlow<CaptainCancellationRequest?>

    /** Records that the captain is at the restaurant and turns the field into «استلمت الطلب». */
    suspend fun confirmArrival(orderId: String): Boolean

    /**
     * The captain asks to be taken off the order. When he has not picked it up yet the order goes
     * back to the pool so another captain can take it; management can still assign it themselves.
     */
    suspend fun requestCancellation(orderId: String, reason: String): Boolean
    suspend fun confirmPickup(orderId: String, imageFile: File): PickupProofConfirmation

    /**
     * Closes the trip: the photo of the building is stored on the order, then the order is marked
     * delivered. The photo is required; a trip is never closed without it.
     */
    suspend fun confirmDelivery(orderId: String, imageFile: File): DeliveryConfirmation
    suspend fun rejectTask(orderId: String)
    suspend fun requestPayout(
        amountEgp: Double,
        method: PayoutMethod? = null,
        phone: String = ""
    ): Boolean
    suspend fun saveAlternatePayoutPhone(phone: String): Boolean
    suspend fun markNotificationAsRead(id: String)
    suspend fun clearAllNotifications()
}
