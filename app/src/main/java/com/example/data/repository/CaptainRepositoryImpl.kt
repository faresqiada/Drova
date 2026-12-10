package com.example.data.repository

import com.example.BuildConfig
import com.example.core.notifications.DrovaEvent
import com.example.core.notifications.DrovaNotifier
import com.example.core.result.DrovaResult
import com.example.data.remote.dto.*
import com.example.domain.model.*
import com.example.domain.repository.CaptainRepository
import com.example.data.location.CaptainLocationPublisher
import com.example.domain.repository.OrderRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File

/**
 * Straight-line distance in km between two points, or null when either side has no coordinates.
 * The captain screens show "المسافة غير متاحة" instead of a made-up number.
 */
fun straightLineKm(fromLat: Double?, fromLon: Double?, toLat: Double?, toLon: Double?): Double? {
    if (fromLat == null || fromLon == null || toLat == null || toLon == null) return null
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(toLat - fromLat)
    val dLon = Math.toRadians(toLon - fromLon)
    val lat1 = Math.toRadians(fromLat)
    val lat2 = Math.toRadians(toLat)
    val h = Math.pow(Math.sin(dLat / 2), 2.0) +
        Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dLon / 2), 2.0)
    return 2 * earthRadiusKm * Math.asin(Math.min(1.0, Math.sqrt(h)))
}

fun Order.toDeliveryTask(
    pickupDistanceKm: Double? = null,
    dropoffDistanceKm: Double? = null
): DeliveryTask {
    val base = DrovaPayout.captainBaseEarningsEgp(deliveryFeeEgp)
    val bonus = DrovaPayout.CAPTAIN_TRIP_BONUS_EGP
    val itemsSummary = if (items.isNotEmpty()) {
        items.joinToString(" + ") { "${it.quantity} ${it.nameAr}" }
    } else "طلب طعام جاهز"

    return DeliveryTask(
        orderId = id,
        orderNumber = orderNumber,
        restaurantId = restaurantId,
        restaurantNameAr = restaurantNameAr,
        restaurantNameEn = restaurantNameEn,
        restaurantAddressAr = restaurantAddressAr,
        restaurantPhone = restaurantPhone,
        pickupDistanceKm = pickupDistanceKm,
        customerName = customerName,
        customerPhone = customerPhone,
        customerAddressAr = deliveryAddressAr,
        dropoffDistanceKm = dropoffDistanceKm ?: straightLineKm(
            restaurantCoordinates?.latitude,
            restaurantCoordinates?.longitude,
            deliveryCoordinates?.latitude,
            deliveryCoordinates?.longitude
        ),
        estimatedTimeMin = estimatedArrivalMin,
        baseEarningsEgp = base,
        bonusEgp = bonus,
        estimatedEarningsEgp = base + bonus,
        paymentMethod = paymentMethod,
        orderTotalEgp = totalEgp,
        status = status,
        itemsSummary = itemsSummary,
        itemsList = items,
        specialInstructions = specialInstructions,
        createdAtFormatted = createdAtFormatted,
        restaurantLatitude = restaurantCoordinates?.latitude,
        restaurantLongitude = restaurantCoordinates?.longitude,
        dropoffLatitude = deliveryCoordinates?.latitude,
        dropoffLongitude = deliveryCoordinates?.longitude,
        orderDetails = orderDetails,
        orderPhotoId = orderPhotoId
    )
}

class CaptainRepositoryImpl(
    private val orderRepository: OrderRepository,
    private val captainIdProvider: () -> String = { "cap_1" },
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    appContext: android.content.Context? = null
) : CaptainRepository {

    /**
     * Publishes the captain's position onto the order he is delivering, with no action from him,
     * so the customer's map (and the restaurant's) moves with the trip.
     */
    private val locationPublisher: CaptainLocationPublisher? = appContext?.let { context ->
        CaptainLocationPublisher(
            context = context,
            onFix = { orderId, latitude, longitude ->
                orderRepository.updateCaptainCoordinates(orderId, latitude, longitude)
            },
            onLocalFix = { latitude, longitude -> updateArrivalDistance(latitude, longitude) }
        )
    }

    /**
     * The captain's own position decides when the card's field turns into «وصلت المطعم»: the rule is
     * measured against the restaurant of the trip he is on, with the same distance function the rest
     * of the app uses.
     */
    private fun updateArrivalDistance(latitude: Double, longitude: Double) {
        val task = _activeTask.value ?: return
        _arrivalDistanceMeters.value = CaptainArrival.distanceMeters(
            latitude,
            longitude,
            task.restaurantLatitude,
            task.restaurantLongitude
        )
    }

    private fun startPublishingLocation(orderId: String) {
        locationPublisher?.start(orderId)
    }

    private fun stopPublishingLocation() {
        locationPublisher?.stop()
    }

    // A captain decides when to go online: starting connected would send offers to someone who
    // has not agreed to take work yet. DEBUG used to start online, which made that look normal.
    private val _isOnline = MutableStateFlow(false)
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _captainMode = MutableStateFlow(CaptainMode.SHIFT_MODE)
    override val captainMode: StateFlow<CaptainMode> = _captainMode.asStateFlow()

    private val _earnings = MutableStateFlow(
        CaptainEarnings(
            todayDeliveriesCount = 0,
            todayNetEarningsEgp = 0.0,
            weekEarningsEgp = 0.0,
            walletBalanceEgp = 0.0,
            pendingPayoutEgp = 0.0,
            baseEarningsEgp = 0.0,
            bonusesEgp = 0.0,
            deductionsEgp = 0.0,
            acceptanceRatePercent = 0,
            onTimeDeliveryRatePercent = 0
        )
    )
    override val earnings: StateFlow<CaptainEarnings> = _earnings.asStateFlow()

    private val _shiftData = MutableStateFlow(
        CaptainShiftData(
            isShiftActive = false,
            shiftStartFormatted = "",
            hoursWorked = 0.0,
            scheduledHours = 0.0,
            hourlyGuaranteedRateEgp = 0.0,
            shiftBaseEarningsEgp = 0.0,
            shiftDeliveriesBonusEgp = 0.0,
            totalShiftEarningsEgp = 0.0
        )
    )
    override val shiftData: StateFlow<CaptainShiftData> = _shiftData.asStateFlow()

    private val _rejectedOrderIds = MutableStateFlow<Set<String>>(emptySet())

    private val _activeTask = MutableStateFlow<DeliveryTask?>(null)
    override val activeTask: StateFlow<DeliveryTask?> = _activeTask.asStateFlow()

    private val _justDelivered = MutableStateFlow<DeliveryTask?>(null)
    override val justDelivered: StateFlow<DeliveryTask?> = _justDelivered.asStateFlow()

    private val _completedTasks = MutableStateFlow<List<DeliveryTask>>(emptyList())
    override val completedTasks: StateFlow<List<DeliveryTask>> = _completedTasks.asStateFlow()

    private val _transactions = MutableStateFlow<List<CaptainTransaction>>(emptyList())
    override val transactions: StateFlow<List<CaptainTransaction>> = _transactions.asStateFlow()

    private val _notifications = MutableStateFlow<List<CaptainNotification>>(emptyList())
    override val notifications: StateFlow<List<CaptainNotification>> = _notifications.asStateFlow()

    /** Statuses that mean this captain is still carrying the order. */
    private val CAPTAIN_ACTIVE_STATUSES = setOf(
        OrderStatus.CAPTAIN_ASSIGNED,
        OrderStatus.PICKED_UP,
        OrderStatus.ON_THE_WAY
    )

    private val _availableTasks = MutableStateFlow<List<DeliveryTask>>(emptyList())
    override val availableTasks: StateFlow<List<DeliveryTask>> = _availableTasks.asStateFlow()

    /**
     * Keeps the trip in step with the orders actually assigned to this captain.
     *
     * A captain can hold one active trip and more than one order "on the way", and every one of
     * them is CAPTAIN_ASSIGNED in Firestore, so picking the first match used to hand the trip the
     * wrong order and drop the rest. The earliest accepted order is the active trip and the others
     * queue behind it, in the order they were accepted.
     */
    private fun syncTasksFromOrders(orders: List<Order>) {
        val uid = auth.currentUser?.uid ?: return
        val mine = orders
            .filter { it.captainId == uid && it.status in CAPTAIN_ACTIVE_STATUSES }
            .sortedBy { it.createdAtMillis }
        if (mine.isEmpty()) return
        val active = _activeTask.value
        if (active == null) {
            val restored = mine.first().toDeliveryTask()
            _activeTask.value = restored
            resetArrivalState()
            _cancellationRequest.value = mine.first().cancellationRequest
            startPublishingLocation(restored.orderId)
            _queuedTasks.value = mine.drop(1).map { it.toDeliveryTask() }
            refreshAvailableTasks()
        } else {
            val queued = mine.filter { it.id != active.orderId }.map { it.toDeliveryTask() }
            if (queued.map { it.orderId } != _queuedTasks.value.map { it.orderId }) {
                _queuedTasks.value = queued
            }
        }
    }

    private val _queuedTasks = MutableStateFlow<List<DeliveryTask>>(emptyList())
    override val queuedTasks: StateFlow<List<DeliveryTask>> = _queuedTasks.asStateFlow()

    init {
        refreshAvailableTasks()
        loadAlternatePayoutPhone()
        // A trip already assigned to this captain is restored from the live order list: an accept
        // made before the app was closed, or an assignment made by dispatch, used to leave
        // "My Trip" empty because the active task only ever lived in memory.
        CoroutineScope(Dispatchers.Unconfined).launch {
            orderRepository.allOrders.collect { orders -> syncTasksFromOrders(orders) }
        }
        CoroutineScope(Dispatchers.Unconfined).launch {
            // The shift-only window on a restaurant delivery request lapses by itself, so the list
            // is re-evaluated on a light ticker as well as whenever the data or the mode changes.
            val ticker = flow {
                while (true) {
                    emit(System.currentTimeMillis())
                    delay(5_000L)
                }
            }
            combine(
                orderRepository.allOrders,
                _isOnline,
                _rejectedOrderIds,
                _captainMode,
                ticker
            ) { orders, isOnline, rejectedIds, mode, now ->
                if (!isOnline) {
                    emptyList()
                } else {
                    orders.filter { order ->
                        !rejectedIds.contains(order.id) &&
                            !rejectedIds.contains(order.orderNumber) &&
                            DeliveryDispatch.isOfferedTo(order, mode, now)
                    }.map { it.toDeliveryTask() }
                }
            }.collect { list ->
                _availableTasks.value = list
            }
        }
    }

    private fun refreshAvailableTasks() {
        if (!_isOnline.value) {
            _availableTasks.value = emptyList()
        } else {
            val rejectedIds = _rejectedOrderIds.value
            val mode = _captainMode.value
            val now = System.currentTimeMillis()
            val takenIds = _queuedTasks.value.map { it.orderId }.toSet() +
                listOfNotNull(_activeTask.value?.orderId)
            _availableTasks.value = orderRepository.allOrders.value.filter { order ->
                !rejectedIds.contains(order.id) &&
                    !rejectedIds.contains(order.orderNumber) &&
                    !takenIds.contains(order.id) &&
                    DeliveryDispatch.isOfferedTo(order, mode, now)
            }.map { it.toDeliveryTask() }
        }
    }

    private val _arrivalDistanceMeters = MutableStateFlow<Double?>(null)
    override val arrivalDistanceMeters: StateFlow<Double?> = _arrivalDistanceMeters.asStateFlow()

    private val _arrivalConfirmed = MutableStateFlow(false)
    override val arrivalConfirmed: StateFlow<Boolean> = _arrivalConfirmed.asStateFlow()

    private val _cancellationRequest = MutableStateFlow<CaptainCancellationRequest?>(null)
    override val cancellationRequest: StateFlow<CaptainCancellationRequest?> =
        _cancellationRequest.asStateFlow()

    private fun resetArrivalState() {
        _arrivalDistanceMeters.value = null
        _arrivalConfirmed.value = false
    }

    /**
     * He pressed «وصلت المطعم». Only the trip he is on, only before the order is in his hand, and
     * only when his own position is inside the twenty metres the owner set.
     */
    override suspend fun confirmArrival(orderId: String): Boolean {
        val task = _activeTask.value ?: return false
        if (task.orderId != orderId && task.orderNumber != orderId) return false
        if (task.status != OrderStatus.CAPTAIN_ASSIGNED) return false
        if (!CaptainArrival.isAtRestaurant(_arrivalDistanceMeters.value)) return false
        _arrivalConfirmed.value = true
        return true
    }

    override suspend fun requestCancellation(orderId: String, reason: String): Boolean {
        val task = _activeTask.value ?: return false
        if (task.orderId != orderId && task.orderNumber != orderId) return false
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: captainIdProvider()
        val raised = orderRepository.requestCaptainCancellation(task.orderId, uid, reason)
        if (raised !is DrovaResult.Success) return false

        // Nothing picked up yet: the order goes back to the pool, so another captain can take it
        // and management can still assign it themselves. With the food in his hand it stays with
        // him and waits for management's decision.
        val released = if (task.status == OrderStatus.CAPTAIN_ASSIGNED) {
            (orderRepository.releaseOrderToPool(task.orderId, uid) as? DrovaResult.Success)?.data == true
        } else {
            false
        }

        _cancellationRequest.value = CaptainCancellationRequest(
            captainId = uid,
            reason = reason,
            requestedAtMillis = System.currentTimeMillis(),
            status = if (released) CancellationRequestStatus.RELEASED else CancellationRequestStatus.PENDING
        )

        if (released) {
            // He asked to be off this order, so it is not offered straight back to him.
            _rejectedOrderIds.update { it + task.orderId }
            _activeTask.value = null
            resetArrivalState()
            stopPublishingLocation()
            refreshAvailableTasks()
        }

        val notification = CaptainNotification(
            id = "notif_${System.currentTimeMillis()}",
            titleAr = if (released) "تم رفع طلب الإلغاء" else "طلب الإلغاء مع الإدارة",
            titleEn = if (released) "Cancellation request sent" else "Cancellation request is with management",
            messageAr = if (released) {
                "الطلب ${task.orderNumber} رجع للمتاح، وأي كابتن تاني يقدر يستلمه."
            } else {
                "الطلب ${task.orderNumber} معاك لسه، والإدارة بتراجع طلب الإلغاء."
            },
            messageEn = if (released) {
                "Order ${task.orderNumber} is available again for another captain."
            } else {
                "Order ${task.orderNumber} stays with you while management reviews the request."
            },
            timestampFormatted = "الآن",
            type = CaptainNotificationType.REQUEST_ACCEPTED,
            isRead = false
        )
        _notifications.update { listOf(notification) + it }
        return true
    }

    override suspend fun toggleOnlineStatus(online: Boolean) {
        _isOnline.value = online
        if (online) {
            _rejectedOrderIds.value = emptySet()
        }
        refreshAvailableTasks()
        syncReceivingFlag(online)
    }

    /**
     * Mirrors the online toggle into captains/{uid}.enabledForReceivingOrders, which is what the
     * admin approval flow and the security rules read. Creates the profile on first use.
     */
    private suspend fun syncReceivingFlag(online: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        val reference = firestore.collection("captains").document(uid)
        try {
            reference.update(
                mapOf(
                    "enabledForReceivingOrders" to online,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
            try {
                reference.set(
                    mapOf(
                        "approvalStatus" to "PENDING",
                        "suspended" to false,
                        "enabledForReceivingOrders" to online,
                        "fullName" to (auth.currentUser?.displayName ?: ""),
                        "phone" to (auth.currentUser?.phoneNumber ?: ""),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } catch (_: Exception) {
                // The rules reject the write when the account has no CAPTAIN role yet; the
                // local toggle still works and the profile is created after approval.
            }
        }
    }

    override suspend fun setCaptainMode(mode: CaptainMode): Boolean {
        if (_activeTask.value != null) {
            return false // Cannot switch modes while on an active delivery
        }
        _captainMode.value = mode
        return true
    }

    override suspend fun acceptTask(orderId: String): Boolean {
        if (!_isOnline.value) return false
        if (_activeTask.value != null) return false

        val order = orderRepository.getOrderById(orderId) ?: return false
        if (order.status != OrderStatus.READY_FOR_PICKUP) return false

        // The captain who accepts is the signed-in account: the rules only let a captain claim
        // an order for their own uid, so the old fixed id was always rejected.
        val uid = auth.currentUser?.uid ?: return false
        val profile = runCatching {
            firestore.collection("users").document(uid).get().await()
        }.getOrNull()
        val captainName = profile?.getString("full_name")?.takeIf { it.isNotBlank() }
            ?: auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: "كابتن DROVA"
        val captainPhone = profile?.getString("phone")?.takeIf { it.isNotBlank() }
            ?: auth.currentUser?.phoneNumber.orEmpty()

        val assignSuccess = orderRepository.assignCaptainToOrder(
            orderId = orderId,
            captainId = uid,
            captainName = captainName,
            captainPhone = captainPhone
        )

        if (!assignSuccess) return false

        val updatedOrder = orderRepository.getOrderById(orderId) ?: order
        val assignedTask = updatedOrder.toDeliveryTask().copy(status = OrderStatus.CAPTAIN_ASSIGNED)
        _activeTask.value = assignedTask
        resetArrivalState()
        _cancellationRequest.value = null
        startPublishingLocation(assignedTask.orderId)
        refreshAvailableTasks()

        val notif = CaptainNotification(
            id = "notif_${System.currentTimeMillis()}",
            titleAr = "تم قبول الطلب بنجاح ${assignedTask.orderNumber}",
            titleEn = "Order ${assignedTask.orderNumber} Accepted",
            messageAr = "توجه الآن إلى مطعم ${assignedTask.restaurantNameAr} لاستلام الطلب",
            messageEn = "Head to ${assignedTask.restaurantNameAr} for pickup",
            timestampFormatted = "الآن",
            type = CaptainNotificationType.REQUEST_ACCEPTED,
            isRead = false
        )
        _notifications.update { listOf(notif) + it }
        announce(notif, DrovaEvent.ORDER_ACCEPTED)

        return true
    }

    /**
     * Takes a second order whose restaurant is on the current route. The active trip is not
     * touched: the new order waits in [queuedTasks] and starts when the active one is delivered.
     */
    override suspend fun acceptOnTheWayTask(orderId: String): Boolean {
        if (!_isOnline.value) return false
        if (_activeTask.value == null) return acceptTask(orderId)
        if (_queuedTasks.value.any { it.orderId == orderId }) return false

        val order = orderRepository.getOrderById(orderId) ?: return false
        if (order.status != OrderStatus.READY_FOR_PICKUP) return false

        val uid = auth.currentUser?.uid ?: return false
        val profile = runCatching {
            firestore.collection("users").document(uid).get().await()
        }.getOrNull()
        val captainName = profile?.getString("full_name")?.takeIf { it.isNotBlank() }
            ?: auth.currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: "كابتن DROVA"
        val captainPhone = profile?.getString("phone")?.takeIf { it.isNotBlank() }
            ?: auth.currentUser?.phoneNumber.orEmpty()

        val assignSuccess = orderRepository.assignCaptainToOrder(
            orderId = orderId,
            captainId = uid,
            captainName = captainName,
            captainPhone = captainPhone
        )
        if (!assignSuccess) return false

        val queued = (orderRepository.getOrderById(orderId) ?: order)
            .toDeliveryTask()
            .copy(status = OrderStatus.CAPTAIN_ASSIGNED)
        _queuedTasks.update { it + queued }
        refreshAvailableTasks()

        val notif = CaptainNotification(
            id = "notif_${System.currentTimeMillis()}",
            titleAr = "تم إضافة طلب في سكتك ${queued.orderNumber}",
            titleEn = "Order ${queued.orderNumber} added on your way",
            messageAr = "هتستلمه من ${queued.restaurantNameAr} بعد ما تخلّص الطلب الحالي",
            messageEn = "Collect it from ${queued.restaurantNameAr} after the current trip",
            timestampFormatted = "الآن",
            type = CaptainNotificationType.REQUEST_ACCEPTED,
            isRead = false
        )
        _notifications.update { listOf(notif) + it }
        announce(notif, DrovaEvent.ON_THE_WAY_OFFER)

        return true
    }

    override suspend fun updateTaskStatus(orderId: String, newStatus: OrderStatus): Boolean {
        if (newStatus == OrderStatus.PICKED_UP) return false
        val current = _activeTask.value ?: return false
        if (current.orderId != orderId && current.orderNumber != orderId) return false

        // Validate canonical captain lifecycle transitions:
        // CAPTAIN_ASSIGNED -> PICKED_UP
        // PICKED_UP -> ON_THE_WAY
        // ON_THE_WAY -> DELIVERED
        val isValidCaptainTransition = when (current.status) {
            OrderStatus.CAPTAIN_ASSIGNED -> newStatus == OrderStatus.PICKED_UP
            OrderStatus.PICKED_UP -> newStatus == OrderStatus.ON_THE_WAY
            OrderStatus.ON_THE_WAY -> newStatus == OrderStatus.DELIVERED
            else -> false
        }

        if (!isValidCaptainTransition) {
            return false
        }

        val advanceSuccess = orderRepository.advanceOrderStatus(orderId, newStatus)
        if (!advanceSuccess) {
            return false
        }

        when (newStatus) {
            OrderStatus.PICKED_UP -> {
                _activeTask.value = current.copy(status = OrderStatus.PICKED_UP)
                val notif = CaptainNotification(
                    id = "notif_${System.currentTimeMillis()}",
                    titleAr = "تم تأكيد استلام الطلب من المطعم",
                    titleEn = "Order Picked Up from Restaurant",
                    messageAr = "تم استلام ${current.orderNumber} من ${current.restaurantNameAr} بنجاح",
                    messageEn = "Order ${current.orderNumber} collected",
                    timestampFormatted = "الآن",
                    type = CaptainNotificationType.RESTAURANT_READY,
                    isRead = false
                )
                _notifications.update { listOf(notif) + it }
                announce(notif, DrovaEvent.PICKED_UP)
            }
            OrderStatus.ON_THE_WAY -> {
                _activeTask.value = current.copy(status = OrderStatus.ON_THE_WAY)
                val notif = CaptainNotification(
                    id = "notif_${System.currentTimeMillis()}",
                    titleAr = "في الطريق للعميل",
                    titleEn = "On the Way to Customer",
                    messageAr = "جاري التوجه إلى ${current.customerAddressAr} (${current.customerName})",
                    messageEn = "Heading to ${current.customerAddressAr}",
                    timestampFormatted = "الآن",
                    type = CaptainNotificationType.CUSTOMER_DESTINATION,
                    isRead = false
                )
                _notifications.update { listOf(notif) + it }
                announce(notif, DrovaEvent.ON_THE_WAY)
            }
            OrderStatus.DELIVERED -> {
                val earned = current.estimatedEarningsEgp
                val base = current.baseEarningsEgp
                val bonus = current.bonusEgp

                _earnings.update {
                    it.copy(
                        todayDeliveriesCount = it.todayDeliveriesCount + 1,
                        todayNetEarningsEgp = it.todayNetEarningsEgp + earned,
                        weekEarningsEgp = it.weekEarningsEgp + earned,
                        walletBalanceEgp = it.walletBalanceEgp + earned,
                        pendingPayoutEgp = it.pendingPayoutEgp + earned,
                        baseEarningsEgp = it.baseEarningsEgp + base,
                        bonusesEgp = it.bonusesEgp + bonus
                    )
                }

                _shiftData.update {
                    it.copy(
                        totalShiftEarningsEgp = it.totalShiftEarningsEgp + earned,
                        shiftDeliveriesBonusEgp = it.shiftDeliveriesBonusEgp + bonus
                    )
                }

                val newTx = CaptainTransaction(
                    id = "tx_${System.currentTimeMillis() % 100000}",
                    titleAr = "عائد توصيل طلب",
                    titleEn = "Delivery Earning",
                    referenceOrderNumber = current.orderNumber,
                    dateFormatted = "الآن",
                    amountEgp = earned,
                    isCredit = true,
                    type = CaptainTransactionType.TRIP_EARNING
                )
                _transactions.update { listOf(newTx) + it }

                val completedTask = current.copy(status = OrderStatus.DELIVERED)
                _completedTasks.update { listOf(completedTask) + it }
                _justDelivered.value = completedTask

                val notifDelivered = CaptainNotification(
                    id = "notif_${System.currentTimeMillis()}",
                    titleAr = "تم تسليم الطلب ${current.orderNumber} بنجاح!",
                    titleEn = "Order ${current.orderNumber} Delivered!",
                    messageAr = "تم إيداع ${earned} ج.م في محفظة DROVA الخاصة بك",
                    messageEn = "${earned} EGP credited to your DROVA Wallet",
                    timestampFormatted = "الآن",
                    type = CaptainNotificationType.DELIVERY_COMPLETED,
                    isRead = false
                )
                _notifications.update { listOf(notifDelivered) + it }
                announce(notifDelivered, DrovaEvent.DELIVERED)

                _activeTask.value = null
                stopPublishingLocation()
                val nextOnTheWay = _queuedTasks.value.firstOrNull()
                if (nextOnTheWay != null) {
                    _queuedTasks.update { list -> list.filterNot { it.orderId == nextOnTheWay.orderId } }
                    _activeTask.value = nextOnTheWay
                    startPublishingLocation(nextOnTheWay.orderId)
                    val nextNotif = CaptainNotification(
                        id = "notif_${System.currentTimeMillis()}",
                        titleAr = "الطلب اللي في سكتك جاهز للاستلام",
                        titleEn = "Your on-the-way order is ready",
                        messageAr = "توجه إلى ${nextOnTheWay.restaurantNameAr} لاستلام ${nextOnTheWay.orderNumber}",
                        messageEn = "Head to ${nextOnTheWay.restaurantNameAr} for ${nextOnTheWay.orderNumber}",
                        timestampFormatted = "الآن",
                        type = CaptainNotificationType.RESTAURANT_READY,
                        isRead = false
                    )
                    _notifications.update { listOf(nextNotif) + it }
                    announce(nextNotif, DrovaEvent.ON_THE_WAY_OFFER)
                }
            }
            else -> {}
        }
        return true
    }

    /**
     * Closes the trip with a photo of the building at the customer's door. The order only moves to
     * DELIVERED once the photo is on it, so nothing is closed on a promise alone.
     */
    override suspend fun confirmDelivery(orderId: String, imageFile: File): DeliveryConfirmation {
        val current = (_activeTask.value?.takeIf { it.orderId == orderId || it.orderNumber == orderId })
            ?: _queuedTasks.value.firstOrNull { it.orderId == orderId || it.orderNumber == orderId }
            ?: return DeliveryConfirmation.Failure("الرحلة مش موجودة عندك.")
        if (current.status != OrderStatus.PICKED_UP && current.status != OrderStatus.ON_THE_WAY) {
            return DeliveryConfirmation.Failure("لسه ما استلمتش الطلب من المطعم.")
        }
        val bytes = try {
            com.example.data.ocr.OrderPhoto.prepareForUpload(imageFile.readBytes())
        } catch (_: Exception) {
            null
        }
        imageFile.delete()
        if (bytes == null) {
            return DeliveryConfirmation.Failure("الصورة مش واضحة أو كبيرة. جرّب تصورها تاني.")
        }
        // The order can only carry the photo once he is on his way to the customer.
        if (current.status == OrderStatus.PICKED_UP && !updateTaskStatus(orderId, OrderStatus.ON_THE_WAY)) {
            return DeliveryConfirmation.Failure("تعذر بدء التحرك للعميل. جرّب تاني.")
        }
        val proof = orderRepository.attachDeliveryProof(orderId, captainIdProvider(), bytes)
        if (proof !is DrovaResult.Success) {
            val message = (proof as? DrovaResult.Error)?.messageAr ?: "تعذر رفع صورة التسليم."
            return DeliveryConfirmation.Failure(message)
        }
        return if (updateTaskStatus(orderId, OrderStatus.DELIVERED)) {
            DeliveryConfirmation.Success
        } else {
            DeliveryConfirmation.Failure("تم رفع الصورة لكن تعذر تأكيد التسليم. جرّب تاني.")
        }
    }

    override suspend fun confirmPickup(orderId: String, imageFile: File): PickupProofConfirmation {
        val current = _activeTask.value ?: return PickupProofConfirmation.Failure(
            PickupProofFailure.CAPTAIN_NOT_ASSIGNED,
            "لا توجد رحلة نشطة لهذا الطلب.",
            "There is no active trip for this order."
        )
        if (current.orderId != orderId && current.orderNumber != orderId) {
            return PickupProofConfirmation.Failure(
                PickupProofFailure.CAPTAIN_NOT_ASSIGNED,
                "الطلب غير موجود في رحلة الكابتن الحالية.",
                "The order is not part of the captain's active trip."
            )
        }
        if (current.status != OrderStatus.CAPTAIN_ASSIGNED) {
            return PickupProofConfirmation.Failure(
                PickupProofFailure.ORDER_NOT_IN_ASSIGNED_STATE,
                "لا يمكن تأكيد الاستلام من هذه الحالة.",
                "Pickup cannot be confirmed from this state."
            )
        }

        val order = orderRepository.getOrderById(current.orderId)
            ?: return PickupProofConfirmation.Failure(
                PickupProofFailure.UNKNOWN,
                "الطلب غير موجود.",
                "Order not found."
            )
        val captainId = order.captainId ?: captainIdProvider()
        val confirmation = try {
            orderRepository.confirmPickupWithProof(order.id, captainId, imageFile)
        } catch (_: Exception) {
            imageFile.delete()
            return PickupProofConfirmation.Failure(
                PickupProofFailure.UNKNOWN,
                "تعذر معالجة صورة الإثبات.",
                "The proof image could not be processed."
            )
        }
        if (confirmation !is PickupProofConfirmation.Success) {
            imageFile.delete()
            return confirmation
        }

        val localApply = orderRepository.applyValidatedPickupProof(order.id, captainId, confirmation.proof)
        if (localApply !is com.example.core.result.DrovaResult.Success || !localApply.data) {
            imageFile.delete()
            return PickupProofConfirmation.Failure(
                PickupProofFailure.NETWORK_ERROR,
                "تم رفع الإثبات لكن تعذر تحديث حالة الطلب محلياً.",
                "The proof was uploaded but the local order state could not be updated."
            )
        }

        imageFile.delete()
        _activeTask.value = current.copy(status = OrderStatus.PICKED_UP)
        val notif = CaptainNotification(
            id = "notif_${System.currentTimeMillis()}",
            titleAr = "تم التحقق من إثبات الاستلام",
            titleEn = "Pickup Proof Verified",
            messageAr = "تم تأكيد استلام ${current.orderNumber} من ${current.restaurantNameAr}",
            messageEn = "${current.orderNumber} was confirmed at ${current.restaurantNameAr}",
            timestampFormatted = "الآن",
            type = CaptainNotificationType.RESTAURANT_READY,
            isRead = false
        )
        _notifications.update { listOf(notif) + it }
        announce(notif, DrovaEvent.PICKED_UP)
        return confirmation
    }

    override suspend fun rejectTask(orderId: String) {
        _rejectedOrderIds.update { it + orderId }
        refreshAvailableTasks()
    }

    private val _alternatePayoutPhone = MutableStateFlow<String?>(null)
    override val alternatePayoutPhone: StateFlow<String?> = _alternatePayoutPhone.asStateFlow()

    /** Loads the alternate payout number saved on the captain profile, if any. */
    fun loadAlternatePayoutPhone() {
        val uid = auth.currentUser?.uid ?: return
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val doc = firestore.collection("users").document(uid).get().await()
                val saved = doc.getString("alternatePayoutPhone")
                if (!saved.isNullOrBlank()) _alternatePayoutPhone.value = saved
            }
        }
    }

    override suspend fun saveAlternatePayoutPhone(phone: String): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        val trimmed = phone.trim()
        if (trimmed.isBlank()) return false
        return runCatching {
            firestore.collection("users").document(uid)
                .set(mapOf("alternatePayoutPhone" to trimmed), SetOptions.merge())
                .await()
            _alternatePayoutPhone.value = trimmed
            true
        }.getOrDefault(false)
    }

    override suspend fun requestPayout(
        amountEgp: Double,
        method: PayoutMethod?,
        phone: String
    ): Boolean {
        val currentBalance = _earnings.value.walletBalanceEgp
        // A payout needs money in the wallet and a real destination.
        if (currentBalance <= 0.0) return false
        if (amountEgp <= 0 || amountEgp > currentBalance) {
            return false
        }
        if (method == null || phone.isBlank()) return false

        _earnings.update {
            it.copy(
                walletBalanceEgp = (it.walletBalanceEgp - amountEgp).coerceAtLeast(0.0),
                pendingPayoutEgp = (it.pendingPayoutEgp - amountEgp).coerceAtLeast(0.0)
            )
        }

        val payoutTx = CaptainTransaction(
            id = "tx_${System.currentTimeMillis() % 100000}",
            titleAr = "سحب أرباح — ${method.labelAr}",
            titleEn = "Payout - ${method.labelEn}",
            dateFormatted = "الآن",
            amountEgp = amountEgp,
            isCredit = false,
            type = CaptainTransactionType.PAYOUT_WITHDRAWAL,
            statusAr = "بانتظار تحويل الإدارة",
            statusEn = "Waiting for the admin transfer"
        )
        _transactions.update { listOf(payoutTx) + it }

        val notif = CaptainNotification(
            id = "notif_${System.currentTimeMillis()}",
            titleAr = "تم استلام طلب سحب الأرباح",
            titleEn = "Payout Request Received",
            messageAr = "طلبك وصل للإدارة: $amountEgp ج.م عبر ${method.labelAr} على الرقم $phone — الإدارة بتحوّل يدويًا",
            messageEn = "Admin received it: $amountEgp EGP via ${method.labelEn} to $phone. The transfer is made by hand.",
            timestampFormatted = "الآن",
            type = CaptainNotificationType.EARNINGS_CREDITED,
            isRead = false
        )
        _notifications.update { listOf(notif) + it }
        announce(notif, DrovaEvent.EARNINGS)

        return true
    }

    /** Every step the captain sees in the app also rings with the sound that belongs to it. */
    private fun announce(notification: CaptainNotification, event: DrovaEvent) {
        DrovaNotifier.notifyEvent(
            event = event,
            titleAr = notification.titleAr,
            bodyAr = notification.messageAr,
            titleEn = notification.titleEn,
            bodyEn = notification.messageEn,
            dedupeKey = event.channelId
        )
    }

    override suspend fun markNotificationAsRead(id: String) {
        _notifications.update { list ->
            list.map { if (it.id == id) it.copy(isRead = true) else it }
        }
    }

    override suspend fun clearAllNotifications() {
        _notifications.update { list ->
            list.map { it.copy(isRead = true) }
        }
    }
}
