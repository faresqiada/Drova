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
    val transactions: StateFlow<List<CaptainTransaction>>
    val notifications: StateFlow<List<CaptainNotification>>
    val alternatePayoutPhone: StateFlow<String?>

    suspend fun toggleOnlineStatus(online: Boolean)
    suspend fun setCaptainMode(mode: CaptainMode): Boolean
    suspend fun acceptTask(orderId: String): Boolean
    suspend fun acceptOnTheWayTask(orderId: String): Boolean
    suspend fun updateTaskStatus(orderId: String, newStatus: OrderStatus): Boolean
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
