package com.example

import com.example.core.result.DrovaError
import com.example.core.result.DrovaResult
import com.example.data.repository.toDeliveryTask
import com.example.domain.model.CancellationRequestStatus
import com.example.domain.model.CaptainArrival
import com.example.domain.model.CaptainCancellationRequest
import com.example.domain.model.DeliveryConfirmation
import com.example.domain.model.DeliveryTask
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderTimelineEvent
import com.example.domain.model.PickupProof
import com.example.domain.model.PickupProofConfirmation
import com.example.domain.model.PickupProofFailure
import com.example.domain.model.PickupProofValidationStatus
import com.example.domain.repository.CaptainRepository
import com.example.domain.repository.OrderRepository
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * One small in-memory world that the three sides of the app share, so a journey can be walked the
 * way a real one is: the customer's order is the row the restaurant reads, and the row the captain's
 * trip is built from. The screens are the real ones; this is the database they talk to.
 */
class JourneyBackend {
    val orders = MutableStateFlow<List<Order>>(emptyList())

    /** Every hop, in order, with what was expected and what was actually there. */
    val log = mutableListOf<String>()

    fun order(id: String): Order? = orders.value.firstOrNull { it.id == id }

    fun update(id: String, transform: (Order) -> Order) {
        orders.update { list -> list.map { if (it.id == id) transform(it) else it } }
    }

    fun record(hop: String, expected: Any?, actual: Any?) {
        log += "$hop | expected: $expected | actual: $actual | ${if (expected == actual) "PASS" else "FAIL"}"
    }
}

/**
 * The order store all three roles use. Everything the journey does not exercise is delegated to the
 * screenshot stub, so this file only holds the behaviour the journey needs to be real.
 */
class JourneyOrderRepository(private val backend: JourneyBackend) :
    OrderRepository by ScreenshotOrderRepository() {

    override val allOrders: StateFlow<List<Order>> = backend.orders

    override fun getCustomerOrders(customerId: String): List<Order> =
        backend.orders.value.filter { it.customerId == customerId }

    override fun getRestaurantOrders(restaurantId: String): List<Order> =
        backend.orders.value.filter { it.restaurantId == restaurantId }

    override fun getCaptainOrders(captainId: String): List<Order> =
        backend.orders.value.filter { it.captainId == captainId }

    override fun getAvailableOrdersForCaptains(): List<Order> = backend.orders.value.filter {
        it.status == OrderStatus.READY_FOR_PICKUP && it.captainId == null
    }

    override fun getOrderById(orderId: String): Order? = backend.order(orderId)

    override suspend fun createNewOrder(order: Order): String {
        backend.orders.update { it + order }
        return order.id
    }

    override suspend fun createOrder(order: Order, orderPhotoBytes: ByteArray?): DrovaResult<String> =
        DrovaResult.Success(createNewOrder(order))

    override suspend fun getOrder(orderId: String): DrovaResult<Order?> =
        DrovaResult.Success(backend.order(orderId))

    override suspend fun fetchCustomerOrders(customerId: String): DrovaResult<List<Order>> =
        DrovaResult.Success(getCustomerOrders(customerId))

    override suspend fun fetchRestaurantOrders(restaurantId: String): DrovaResult<List<Order>> =
        DrovaResult.Success(getRestaurantOrders(restaurantId))

    override suspend fun fetchCaptainOrders(captainId: String): DrovaResult<List<Order>> =
        DrovaResult.Success(getCaptainOrders(captainId))

    override suspend fun advanceOrderStatus(orderId: String, newStatus: OrderStatus): Boolean {
        if (backend.order(orderId) == null) return false
        backend.update(orderId) { it.copy(status = newStatus) }
        return true
    }

    override suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus): DrovaResult<Boolean> =
        DrovaResult.Success(advanceOrderStatus(orderId, newStatus))

    override suspend fun assignCaptainToOrder(
        orderId: String,
        captainId: String,
        captainName: String,
        captainPhone: String
    ): Boolean = assignCaptain(orderId, captainId, captainName, captainPhone).getOrNull() == true

    override suspend fun assignCaptain(
        orderId: String,
        captainId: String,
        captainName: String,
        captainPhone: String
    ): DrovaResult<Boolean> {
        val order = backend.order(orderId) ?: return DrovaResult.Error(DrovaError.Network.NotFound(), "لا يوجد طلب", "No such order")
        backend.update(orderId) {
            it.copy(
                captainId = captainId,
                captainName = captainName,
                captainPhone = captainPhone,
                status = if (order.status == OrderStatus.READY_FOR_PICKUP) {
                    OrderStatus.CAPTAIN_ASSIGNED
                } else {
                    order.status
                }
            )
        }
        return DrovaResult.Success(true)
    }

    override suspend fun cancelOrder(orderId: String, reason: String): Boolean =
        cancelOrderWithResult(orderId, reason).getOrNull() == true

    override suspend fun cancelOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean> {
        if (backend.order(orderId) == null) return DrovaResult.Error(DrovaError.Network.NotFound(), "لا يوجد طلب", "No such order")
        // A cancelled order cannot stay in a captain's hands.
        backend.update(orderId) {
            it.copy(
                status = OrderStatus.CANCELLED,
                cancellationReason = reason,
                captainId = null,
                captainName = null,
                captainPhone = null
            )
        }
        return DrovaResult.Success(true)
    }

    override suspend fun cancelRestaurantOrder(orderId: String, reason: String): DrovaResult<Boolean> =
        cancelOrderWithResult(orderId, reason)

    override suspend fun rejectOrder(orderId: String, reason: String): Boolean =
        rejectOrderWithResult(orderId, reason).getOrNull() == true

    override suspend fun rejectOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean> =
        cancelOrderWithResult(orderId, reason)

    override suspend fun requestCaptainCancellation(
        orderId: String,
        captainId: String,
        reason: String
    ): DrovaResult<Boolean> {
        if (backend.order(orderId) == null) return DrovaResult.Error(DrovaError.Network.NotFound(), "لا يوجد طلب", "No such order")
        backend.update(orderId) {
            it.copy(
                cancellationRequestedBy = captainId,
                cancellationRequestReason = reason,
                cancellationRequestedAtMillis = 1L,
                cancellationRequestStatus = CancellationRequestStatus.PENDING
            )
        }
        return DrovaResult.Success(true)
    }

    override suspend fun releaseOrderToPool(orderId: String, captainId: String): DrovaResult<Boolean> {
        if (backend.order(orderId) == null) return DrovaResult.Error(DrovaError.Network.NotFound(), "لا يوجد طلب", "No such order")
        backend.update(orderId) {
            it.copy(
                captainId = null,
                captainName = null,
                captainPhone = null,
                status = OrderStatus.READY_FOR_PICKUP
            )
        }
        return DrovaResult.Success(true)
    }

    override suspend fun attachDeliveryProof(
        orderId: String,
        captainId: String,
        photoBytes: ByteArray
    ): DrovaResult<String> {
        if (backend.order(orderId) == null) return DrovaResult.Error(DrovaError.Network.NotFound(), "لا يوجد طلب", "No such order")
        return DrovaResult.Success("proof/$orderId.jpg")
    }

    override suspend fun updateCaptainCoordinates(
        orderId: String,
        latitude: Double,
        longitude: Double
    ): Boolean = backend.order(orderId) != null

    override suspend fun submitOrderRating(
        orderId: String,
        restaurantStars: Int,
        captainStars: Int,
        note: String
    ): Boolean = backend.order(orderId) != null

    override suspend fun addTimelineEvent(
        orderId: String,
        event: OrderTimelineEvent
    ): DrovaResult<Boolean> = DrovaResult.Success(true)

    override suspend fun confirmPickupWithProof(
        orderId: String,
        captainId: String,
        imageFile: File
    ): PickupProofConfirmation = PickupProofConfirmation.Success(
        PickupProof(
            proofId = "proof_$orderId",
            orderId = orderId,
            captainId = captainId,
            storagePath = "proof/$orderId.jpg",
            capturedAt = 1L,
            imageWidth = 640,
            imageHeight = 900,
            fileSizeBytes = 1024L,
            hasReceiptText = true,
            orderIdentifierMatched = true,
            validationStatus = PickupProofValidationStatus.VALIDATED
        )
    )

    override suspend fun applyValidatedPickupProof(
        orderId: String,
        captainId: String,
        proof: PickupProof
    ): DrovaResult<Boolean> = DrovaResult.Success(true)
}

/**
 * The captain's side of the same world: his trips are built from the orders the backend holds, so
 * when the restaurant marks an order ready it is offered here, and when he accepts it the customer's
 * order really moves.
 */
class JourneyCaptainRepository(
    private val backend: JourneyBackend,
    private val orders: JourneyOrderRepository,
    private val captainId: String = "cap_1",
    private val captainName: String = "محمود عادل",
    private val captainPhone: String = "01000000001"
) : CaptainRepository by ScreenshotCaptainRepository() {

    override val availableTasks: MutableStateFlow<List<DeliveryTask>> = MutableStateFlow(emptyList())
    override val activeTask: MutableStateFlow<DeliveryTask?> = MutableStateFlow(null)
    override val queuedTasks: MutableStateFlow<List<DeliveryTask>> = MutableStateFlow(emptyList())
    override val completedTasks: MutableStateFlow<List<DeliveryTask>> = MutableStateFlow(emptyList())
    override val justDelivered: MutableStateFlow<DeliveryTask?> = MutableStateFlow(null)
    override val arrivalDistanceMeters: MutableStateFlow<Double?> = MutableStateFlow(null)
    override val arrivalConfirmed: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val cancellationRequest: MutableStateFlow<CaptainCancellationRequest?> =
        MutableStateFlow(null)
    // A clean day, so the credit after a delivery is visible on the screen as a change.
    override val earnings: MutableStateFlow<com.example.domain.model.CaptainEarnings> =
        MutableStateFlow(
            com.example.domain.model.CaptainEarnings(
                todayDeliveriesCount = 0,
                todayNetEarningsEgp = 0.0,
                weekEarningsEgp = 0.0,
                walletBalanceEgp = 0.0,
                pendingPayoutEgp = 0.0,
                baseEarningsEgp = 0.0,
                bonusesEgp = 0.0
            )
        )

    /** Reads the pool out of the backend: only delivery orders with no captain are offered. */
    fun refreshOfferPool() {
        availableTasks.value = backend.orders.value
            .filter { it.status == OrderStatus.READY_FOR_PICKUP && it.captainId == null }
            .map { it.toDeliveryTask() }
    }

    /** Drops a trip the backend no longer has in this captain's hands (cancelled by the customer). */
    fun syncWithBackend() {
        val trip = activeTask.value ?: return
        val row = backend.order(trip.orderId)
        if (row == null || row.status == OrderStatus.CANCELLED || row.captainId != captainId) {
            activeTask.value = null
            arrivalConfirmed.value = false
            arrivalDistanceMeters.value = null
        }
        refreshOfferPool()
    }

    override suspend fun acceptTask(orderId: String): Boolean {
        val order = backend.order(orderId) ?: return false
        if (order.status != OrderStatus.READY_FOR_PICKUP || order.captainId != null) return false
        if (orders.assignCaptain(orderId, captainId, captainName, captainPhone).getOrNull() != true) return false
        justDelivered.value = null
        arrivalConfirmed.value = false
        arrivalDistanceMeters.value = null
        cancellationRequest.value = null
        activeTask.value = backend.order(orderId)?.toDeliveryTask()
        refreshOfferPool()
        return true
    }

    override suspend fun rejectTask(orderId: String) {
        availableTasks.update { list -> list.filterNot { it.orderId == orderId } }
    }

    override suspend fun confirmArrival(orderId: String): Boolean {
        val task = activeTask.value ?: return false
        if (task.orderId != orderId) return false
        if (task.status != OrderStatus.CAPTAIN_ASSIGNED) return false
        val distance = arrivalDistanceMeters.value ?: return false
        if (distance > CaptainArrival.AT_RESTAURANT_METERS) return false
        arrivalConfirmed.value = true
        return true
    }

    override suspend fun confirmPickup(orderId: String, imageFile: File): PickupProofConfirmation {
        val task = activeTask.value ?: return failure("no trip")
        if (task.orderId != orderId) return failure("wrong trip")
        if (!arrivalConfirmed.value) return failure("not at the restaurant yet")
        orders.advanceOrderStatus(orderId, OrderStatus.PICKED_UP)
        activeTask.value = backend.order(orderId)?.toDeliveryTask()
        return orders.confirmPickupWithProof(orderId, captainId, imageFile)
    }

    override suspend fun updateTaskStatus(orderId: String, newStatus: OrderStatus): Boolean {
        val task = activeTask.value ?: return false
        if (task.orderId != orderId) return false
        val allowed = when (task.status) {
            OrderStatus.PICKED_UP -> newStatus == OrderStatus.ON_THE_WAY
            OrderStatus.ON_THE_WAY -> newStatus == OrderStatus.DELIVERED
            else -> false
        }
        if (!allowed) return false
        if (newStatus == OrderStatus.DELIVERED) {
            closeTrip(orderId)
            return true
        }
        orders.advanceOrderStatus(orderId, newStatus)
        activeTask.value = backend.order(orderId)?.toDeliveryTask()
        return true
    }

    override suspend fun confirmDelivery(orderId: String, imageFile: File): DeliveryConfirmation {
        val task = activeTask.value ?: return DeliveryConfirmation.Failure("لا توجد رحلة")
        if (task.orderId != orderId) return DeliveryConfirmation.Failure("رحلة مختلفة")
        // The card's last field is «سلمت الطلب» from the moment the food is in his hand, so a
        // delivery closes the trip from PICKED_UP as well as from ON_THE_WAY.
        if (task.status != OrderStatus.ON_THE_WAY && task.status != OrderStatus.PICKED_UP) {
            return DeliveryConfirmation.Failure("الطلب ليس مع الكابتن")
        }
        orders.attachDeliveryProof(orderId, captainId, ByteArray(8))
        closeTrip(orderId)
        return DeliveryConfirmation.Success
    }

    private suspend fun closeTrip(orderId: String) {
        orders.advanceOrderStatus(orderId, OrderStatus.DELIVERED)
        val delivered = backend.order(orderId)?.toDeliveryTask() ?: return
        // Same credit the real repository makes: the day's count, the wallet and the week.
        earnings.update {
            it.copy(
                todayDeliveriesCount = it.todayDeliveriesCount + 1,
                todayNetEarningsEgp = it.todayNetEarningsEgp + delivered.estimatedEarningsEgp,
                weekEarningsEgp = it.weekEarningsEgp + delivered.estimatedEarningsEgp,
                walletBalanceEgp = it.walletBalanceEgp + delivered.estimatedEarningsEgp,
                pendingPayoutEgp = it.pendingPayoutEgp + delivered.estimatedEarningsEgp,
                baseEarningsEgp = it.baseEarningsEgp + delivered.baseEarningsEgp,
                bonusesEgp = it.bonusesEgp + delivered.bonusEgp
            )
        }
        completedTasks.update { listOf(delivered) + it }
        justDelivered.value = delivered
        activeTask.value = null
        arrivalConfirmed.value = false
        arrivalDistanceMeters.value = null
        cancellationRequest.value = null
    }

    override suspend fun requestCancellation(orderId: String, reason: String): Boolean {
        val task = activeTask.value ?: return false
        if (task.orderId != orderId) return false
        orders.requestCaptainCancellation(orderId, captainId, reason)
        val beforePickup = task.status == OrderStatus.CAPTAIN_ASSIGNED
        if (beforePickup) {
            orders.releaseOrderToPool(orderId, captainId)
            activeTask.value = null
            arrivalConfirmed.value = false
            arrivalDistanceMeters.value = null
            refreshOfferPool()
        }
        cancellationRequest.value = CaptainCancellationRequest(
            captainId = captainId,
            reason = reason,
            requestedAtMillis = 1L,
            status = if (beforePickup) {
                CancellationRequestStatus.RELEASED
            } else {
                CancellationRequestStatus.PENDING
            }
        )
        return true
    }

    private fun failure(why: String) = PickupProofConfirmation.Failure(
        reason = PickupProofFailure.ORDER_NOT_IN_ASSIGNED_STATE,
        messageAr = why
    )
}
