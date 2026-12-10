package com.example.data.repository

import com.example.core.notifications.DrovaEvent
import com.example.core.notifications.DrovaNotifier
import com.example.core.result.DrovaError
import com.example.core.result.DrovaResult
import com.example.data.order.OrderQueryPlan
import com.example.data.pickupproof.PickupProofService
import com.example.domain.model.Order
import com.example.domain.model.CancellationRequestStatus
import com.example.domain.model.OrderCoordinates
import com.example.domain.model.OrderItem
import com.example.domain.model.OrderRequestType
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderTimelineEvent
import com.example.domain.model.PaymentMethod
import com.example.domain.model.PaymentStatus
import com.example.domain.model.PickupProof
import com.example.domain.model.PickupProofConfirmation
import com.example.domain.model.UserRole
import com.example.domain.repository.OrderRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Firestore-backed order pipeline: customer creates -> restaurant confirms/prepares/ready ->
 * captain accepts -> proof-gated pickup -> delivery -> completion.
 *
 * Every transition below matches the published security rules, which enforce the same state
 * machine per actor, so an illegal transition fails in the rules even if it slips through here.
 */
class OrderRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val pickupProofService: PickupProofService? = null,
    private val roleProvider: () -> UserRole = { UserRole.CUSTOMER }
) : OrderRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    override val allOrders: StateFlow<List<Order>>
        get() {
            ensureObserving()
            return _orders.asStateFlow()
        }

    // The published rules deny an unfiltered orders query to everyone but an admin, so every
    // listener carries the filter the rules expect for the signed-in role (see OrderQueryPlan).
    private val registrations = mutableListOf<ListenerRegistration>()
    private val sources = mutableMapOf<Int, List<Order>>()
    private var observingKey: String? = null
    private var lastSeenStatus: Map<String, OrderStatus> = emptyMap()
    private var lastSeenIds: Set<String> = emptySet()
    private var snapshotSeen = false

    @Synchronized
    private fun ensureObserving() {
        val uid = auth.currentUser?.uid ?: return
        val role = roleProvider()
        val key = "${role.name}:$uid"
        if (key == observingKey) return
        registrations.forEach { it.remove() }
        registrations.clear()
        sources.clear()
        _orders.value = emptyList()
        lastSeenStatus = emptyMap()
        lastSeenIds = emptySet()
        snapshotSeen = false
        observingKey = key
        if (role == UserRole.RESTAURANT) {
            // A restaurant's orders carry the restaurant document id, so it is resolved once first.
            scope.launch { attachListeners(role, uid, ownedRestaurantId(uid)) }
        } else {
            attachListeners(role, uid, null)
        }
    }

    private fun attachListeners(role: UserRole, uid: String, restaurantId: String?) {
        OrderQueryPlan.forRole(role, uid, restaurantId).forEachIndexed { index, filters ->
            var query: Query = firestore.collection(COLLECTION)
            filters.forEach { filter -> query = query.whereEqualTo(filter.field, filter.value) }
            val registration = query.addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                sources[index] = snapshot?.documents.orEmpty().mapNotNull { it.toOrder() }
                publishOrders()
            }
            synchronized(this) { registrations += registration }
        }
    }

    /** The restaurant record this account owns: by ownerUid first, then by document id == uid. */
    private suspend fun ownedRestaurantId(uid: String): String? = try {
        firestore.collection("restaurants").whereEqualTo("ownerUid", uid).limit(1).get().await()
            .documents.firstOrNull()?.id
            ?: firestore.collection("restaurants").document(uid).get().await()
                .takeIf { it.exists() }?.id
    } catch (t: Exception) {
        null
    }

    @Synchronized
    private fun publishOrders() {
        val next = sources.toSortedMap().values.flatten().distinctBy { it.id }
        val previousStatus = lastSeenStatus
        val knownIds = lastSeenIds
        _orders.value = next
        lastSeenStatus = next.associate { it.id to it.status }
        lastSeenIds = next.map { it.id }.toSet()
        announceChanges(previousStatus, knownIds, next)
    }

    /**
     * Every step a person cares about rings with the sound that belongs to it: the customer hears
     * the restaurant confirm, the captain accept, the pickup, the ride over and the delivery; the
     * restaurant hears a new order arrive. The first snapshot stays silent, so opening the app
     * never replays yesterday's steps.
     */
    private fun announceChanges(
        previousStatus: Map<String, OrderStatus>,
        knownIds: Set<String>,
        orders: List<Order>
    ) {
        if (!snapshotSeen) {
            snapshotSeen = true
            return
        }
        val uid = auth.currentUser?.uid ?: return
        val role = roleProvider()
        orders.forEach { order ->
            val previous = previousStatus[order.id]
            val changed = previous != null && previous != order.status
            when (role) {
                UserRole.CUSTOMER -> if (order.customerId == uid && changed) {
                    val event = when (order.status) {
                        OrderStatus.RESTAURANT_CONFIRMED,
                        OrderStatus.CAPTAIN_ASSIGNED -> DrovaEvent.ORDER_ACCEPTED
                        OrderStatus.PICKED_UP -> DrovaEvent.PICKED_UP
                        OrderStatus.ON_THE_WAY -> DrovaEvent.ON_THE_WAY
                        OrderStatus.DELIVERED -> DrovaEvent.DELIVERED
                        else -> null
                    }
                    if (event != null) {
                        DrovaNotifier.notifyEvent(
                            event = event,
                            titleAr = order.status.titleAr,
                            bodyAr = "طلب ${order.orderNumber}: ${order.status.descriptionAr}",
                            titleEn = order.status.titleEn,
                            bodyEn = "Order ${order.orderNumber}: ${order.status.descriptionEn}",
                            dedupeKey = order.id + event.channelId
                        )
                    }
                }
                UserRole.RESTAURANT -> if (order.restaurantId == uid && order.id !in knownIds) {
                    DrovaNotifier.notifyEvent(
                        event = DrovaEvent.NEW_ORDER,
                        titleAr = "طلب جديد ${order.orderNumber}",
                        bodyAr = "وصل طلب جديد بقيمة ${order.totalEgp} ج.م — راجعه وابدأ التحضير",
                        titleEn = "New order ${order.orderNumber}",
                        bodyEn = "A new order worth ${order.totalEgp} EGP is waiting for you",
                        dedupeKey = order.id + DrovaEvent.NEW_ORDER.channelId
                    )
                }
                else -> Unit
            }
        }
    }

    // ---- queries ----

    override fun getCustomerOrders(customerId: String): List<Order> {
        ensureObserving()
        return _orders.value.filter { customerId.isEmpty() || it.customerId == customerId }
    }

    override fun getRestaurantOrders(restaurantId: String): List<Order> {
        ensureObserving()
        return _orders.value.filter { restaurantId.isEmpty() || it.restaurantId == restaurantId }
    }

    override fun getCaptainOrders(captainId: String): List<Order> {
        ensureObserving()
        return _orders.value.filter { it.captainId == captainId }
    }

    override fun getAvailableOrdersForCaptains(): List<Order> {
        ensureObserving()
        return _orders.value.filter { it.status == OrderStatus.READY_FOR_PICKUP && it.captainId == null }
    }

    override fun getOrderById(orderId: String): Order? {
        ensureObserving()
        return _orders.value.firstOrNull { it.id == orderId }
    }

    // ---- creation ----

    override suspend fun createNewOrder(order: Order): String =
        (createOrder(order) as? DrovaResult.Success)?.data.orEmpty()

    override suspend fun createOrder(order: Order, orderPhotoBytes: ByteArray?): DrovaResult<String> {
        val uid = auth.currentUser?.uid
            ?: return error(DrovaError.Network.Unauthorized(), "لازم تسجل دخول الأول.", "You must be signed in first.")
        // A restaurant delivery request carries no basket, so only a customer order needs items.
        val isRestaurantDelivery = order.requestType == OrderRequestType.RESTAURANT_DELIVERY
        if (order.restaurantId.isBlank() || (order.items.isEmpty() && !isRestaurantDelivery)) {
            return error(
                DrovaError.Domain.ValidationFailed("order", "missing restaurant or items"),
                "الطلب ناقص بيانات.",
                "The order is missing required data."
            )
        }
        val document = firestore.collection(COLLECTION).document()
        // The photo's id is part of the order from the moment it is created: the rules let the
        // restaurant write only a create, so it can never be added afterwards.
        val orderPhotoId = if (orderPhotoBytes != null) UUID.randomUUID().toString() else ""
        val payload = order.copy(
            id = document.id,
            customerId = uid,
            orderPhotoId = orderPhotoId,
            // A restaurant delivery request is raised ready for a captain; a customer order starts
            // as CREATED and waits for the restaurant to confirm it.
            status = if (isRestaurantDelivery) OrderStatus.READY_FOR_PICKUP else OrderStatus.CREATED
        ).toMap() + mapOf(
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return try {
            document.set(payload).await()
            if (orderPhotoBytes != null && orderPhotoId.isNotBlank()) {
                // The order exists now, which is what the rules check. A failed photo write must not
                // hide a created order: the captain simply sees no photo.
                runCatching {
                    document.collection(PHOTOS_COLLECTION).document(orderPhotoId).set(
                        mapOf(
                            "contentType" to "image/jpeg",
                            "bytes" to android.util.Base64.encodeToString(orderPhotoBytes, android.util.Base64.NO_WRAP),
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            DrovaResult.Success(document.id)
        } catch (t: Exception) {
            error(DrovaError.Network.Unknown(t.message), "تعذر إنشاء الطلب.", "The order could not be created.", t)
        }
    }

    // ---- reads ----

    override suspend fun getOrder(orderId: String): DrovaResult<Order?> {
        val cached = getOrderById(orderId)
        if (cached != null) return DrovaResult.Success(cached)
        return try {
            val snapshot = firestore.collection(COLLECTION).document(orderId).get().await()
            DrovaResult.Success(snapshot.takeIf { it.exists() }?.toOrder())
        } catch (t: Exception) {
            error(DrovaError.Network.Unknown(t.message), "تعذر تحميل الطلب.", "The order could not be loaded.", t)
        }
    }

    override suspend fun fetchCustomerOrders(customerId: String): DrovaResult<List<Order>> =
        DrovaResult.Success(getCustomerOrders(customerId))

    override suspend fun fetchRestaurantOrders(restaurantId: String): DrovaResult<List<Order>> =
        DrovaResult.Success(getRestaurantOrders(restaurantId))

    override suspend fun fetchCaptainOrders(captainId: String): DrovaResult<List<Order>> =
        DrovaResult.Success(getCaptainOrders(captainId))

    // ---- transitions ----

    override suspend fun advanceOrderStatus(orderId: String, newStatus: OrderStatus): Boolean =
        (updateOrderStatus(orderId, newStatus) as? DrovaResult.Success)?.data == true

    override suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus): DrovaResult<Boolean> {
        val current = getOrderById(orderId)
            ?: return error(
                DrovaError.Domain.OrderNotFound(orderId),
                "الطلب رقم $orderId غير موجود",
                "Order $orderId not found"
            )
        if (!isValidTransition(current.status, newStatus)) {
            return error(
                DrovaError.Domain.InvalidStateTransition(current.status.name, newStatus.name),
                "مش مسموح تنقل الطلب من ${current.status.name} إلى ${newStatus.name}.",
                "Transition from ${current.status.name} to ${newStatus.name} is not allowed."
            )
        }
        val extra = when (newStatus) {
            OrderStatus.REJECTED -> mapOf("rejectionReason" to (current.rejectionReason ?: ""))
            OrderStatus.CANCELLED -> mapOf("cancellationReason" to (current.cancellationReason ?: ""))
            else -> emptyMap()
        }
        return applyTransition(orderId, setOf(current.status), newStatus, extra, actorFor(newStatus))
    }

    override suspend fun assignCaptainToOrder(
        orderId: String,
        captainId: String,
        captainName: String,
        captainPhone: String
    ): Boolean = (assignCaptain(orderId, captainId, captainName, captainPhone) as? DrovaResult.Success)?.data == true

    override suspend fun assignCaptain(
        orderId: String,
        captainId: String,
        captainName: String,
        captainPhone: String
    ): DrovaResult<Boolean> {
        val current = getOrderById(orderId)
            ?: return error(DrovaError.Domain.OrderNotFound(orderId), "الطلب رقم $orderId غير موجود", "Order $orderId not found")
        if (current.status != OrderStatus.READY_FOR_PICKUP) {
            return error(
                DrovaError.Domain.InvalidStateTransition(current.status.name, OrderStatus.CAPTAIN_ASSIGNED.name),
                "لا يمكن تعيين كابتن إلا عندما يكون الطلب جاهزاً للاستلام",
                "Captain can only be assigned when order is READY_FOR_PICKUP"
            )
        }
        val uid = auth.currentUser?.uid.orEmpty()
        if (uid.isNotEmpty() && captainId != uid) {
            return error(
                DrovaError.Domain.UnauthorizedRole("CAPTAIN", "OTHER"),
                "الكابتن يقدر يستلم الطلب بنفسه بس.",
                "A captain can only accept the order for themselves."
            )
        }
        return applyTransition(
            orderId,
            setOf(OrderStatus.READY_FOR_PICKUP),
            OrderStatus.CAPTAIN_ASSIGNED,
            mapOf(
                "captainId" to captainId,
                "captainName" to captainName,
                "captainPhone" to captainPhone
            ),
            UserRole.CAPTAIN
        )
    }

    override suspend fun cancelOrder(orderId: String, reason: String): Boolean =
        (cancelOrderWithResult(orderId, reason) as? DrovaResult.Success)?.data == true

    override suspend fun cancelOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean> =
        applyTransition(
            orderId,
            // The customer can cancel until the food leaves the restaurant with the captain.
            CANCELLABLE_STATUSES,
            OrderStatus.CANCELLED,
            mapOf("cancellationReason" to reason),
            UserRole.CUSTOMER
        )

    override suspend fun cancelRestaurantOrder(orderId: String, reason: String): DrovaResult<Boolean> =
        applyTransition(
            orderId,
            CANCELLABLE_STATUSES,
            OrderStatus.CANCELLED,
            mapOf("cancellationReason" to reason),
            UserRole.RESTAURANT
        )

    override suspend fun requestCaptainCancellation(
        orderId: String,
        captainId: String,
        reason: String
    ): DrovaResult<Boolean> = try {
        val current = getOrderById(orderId)
            ?: return error(
                DrovaError.Domain.OrderNotFound(orderId),
                "الطلب رقم $orderId غير موجود",
                "Order $orderId not found"
            )
        if (current.captainId != captainId) {
            return error(
                DrovaError.Domain.UnauthorizedRole("CAPTAIN", "OTHER"),
                "الطلب مش معاك عشان تطلب إلغاءه.",
                "This order is not assigned to you."
            )
        }
        applyTransition(
            orderId,
            setOf(current.status),
            current.status,
            mapOf(
                "cancellationRequestedBy" to captainId,
                "cancellationRequestReason" to reason,
                "cancellationRequestedAtMillis" to System.currentTimeMillis(),
                "cancellationRequestStatus" to CancellationRequestStatus.PENDING
            ),
            UserRole.CAPTAIN,
            requireAssignedCaptain = captainId
        )
    } catch (t: Exception) {
        error(
            DrovaError.Domain.ValidationFailed("cancellationRequest", t.message ?: "unknown"),
            "تعذر رفع طلب الإلغاء. جرّب تاني.",
            "The cancellation request could not be sent. Please try again."
        )
    }

    override suspend fun releaseOrderToPool(orderId: String, captainId: String): DrovaResult<Boolean> =
        applyTransition(
            orderId,
            setOf(OrderStatus.CAPTAIN_ASSIGNED),
            OrderStatus.READY_FOR_PICKUP,
            mapOf(
                "captainId" to null,
                "captainName" to null,
                "captainPhone" to null,
                "cancellationRequestedBy" to captainId,
                "cancellationRequestStatus" to CancellationRequestStatus.RELEASED
            ),
            UserRole.CAPTAIN,
            requireAssignedCaptain = captainId
        )

    override suspend fun attachDeliveryProof(
        orderId: String,
        captainId: String,
        photoBytes: ByteArray
    ): DrovaResult<String> {
        if (photoBytes.isEmpty() || photoBytes.size > MAX_PHOTO_BYTES) {
            return error(
                DrovaError.Domain.ValidationFailed("deliveryPhoto", "size"),
                "صورة العمارة مش مناسبة. جرّب تصورها تاني.",
                "The building photo cannot be used. Please take it again."
            )
        }
        val photoId = UUID.randomUUID().toString()
        val order = firestore.collection(COLLECTION).document(orderId)
        return try {
            order.collection(DELIVERY_PHOTOS_COLLECTION).document(photoId)
                .set(
                    mapOf(
                        "contentType" to "image/jpeg",
                        "bytes" to android.util.Base64.encodeToString(photoBytes, android.util.Base64.NO_WRAP),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            // The order points at the photo, and only then can it be marked delivered.
            order.update(
                mapOf(
                    "deliveryPhotoId" to photoId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            DrovaResult.Success(photoId)
        } catch (t: Exception) {
            error(
                DrovaError.Network.Unknown(t.message),
                "تعذر رفع صورة التسليم. جرّب تاني.",
                "The delivery photo could not be uploaded. Please try again.",
                t
            )
        }
    }

    override suspend fun rejectOrder(orderId: String, reason: String): Boolean =
        (rejectOrderWithResult(orderId, reason) as? DrovaResult.Success)?.data == true

    override suspend fun rejectOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean> =
        applyTransition(
            orderId,
            setOf(OrderStatus.CREATED),
            OrderStatus.REJECTED,
            mapOf("rejectionReason" to reason),
            UserRole.RESTAURANT
        )

    override suspend fun addTimelineEvent(orderId: String, event: OrderTimelineEvent): DrovaResult<Boolean> = try {
        firestore.runTransaction { transaction ->
            val reference = firestore.collection(COLLECTION).document(orderId)
            val snapshot = transaction.get(reference)
            if (!snapshot.exists()) throw OrderNotFoundException(orderId)
            val existing: MutableList<Any?> =
                (snapshot.get("timeline") as? List<*>)?.toMutableList() ?: mutableListOf()
            existing.add(event.toMap())
            transaction.update(
                reference,
                mapOf(
                    "timeline" to existing,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            null
        }.await()
        DrovaResult.Success(true)
    } catch (t: OrderNotFoundException) {
        error(DrovaError.Domain.OrderNotFound(orderId), "الطلب رقم $orderId غير موجود", "Order $orderId not found", t)
    } catch (t: Exception) {
        error(DrovaError.Network.Unknown(t.message), "تعذر تحديث سجل الطلب.", "The order timeline could not be updated.", t)
    }

    // ---- pickup proof ----

    override suspend fun confirmPickupWithProof(
        orderId: String,
        captainId: String,
        imageFile: File
    ): PickupProofConfirmation {
        val service = pickupProofService
            ?: return PickupProofConfirmation.Failure(
                com.example.domain.model.PickupProofFailure.UNKNOWN,
                "خدمة إثبات الاستلام غير متاحة.",
                "Pickup proof service is not available."
            )
        val order = getOrderById(orderId)
            ?: return PickupProofConfirmation.Failure(
                com.example.domain.model.PickupProofFailure.ORDER_NOT_IN_ASSIGNED_STATE,
                "الطلب غير موجود.",
                "The order does not exist."
            )
        return service.confirmPickup(order, captainId, imageFile)
    }

    override suspend fun applyValidatedPickupProof(
        orderId: String,
        captainId: String,
        proof: PickupProof
    ): DrovaResult<Boolean> = applyTransition(
        orderId,
        setOf(OrderStatus.CAPTAIN_ASSIGNED),
        OrderStatus.PICKED_UP,
        mapOf(
            "pickupProofId" to proof.proofId,
            "pickupProof" to proof.toMap()
        ),
        UserRole.CAPTAIN,
        requireAssignedCaptain = captainId
    )

    // ---- helpers ----

    private suspend fun applyTransition(
        orderId: String,
        expectedFrom: Set<OrderStatus>,
        next: OrderStatus,
        extra: Map<String, Any?>,
        actorRole: UserRole,
        requireAssignedCaptain: String? = null
    ): DrovaResult<Boolean> = try {
        firestore.runTransaction { transaction ->
            val reference = firestore.collection(COLLECTION).document(orderId)
            val snapshot = transaction.get(reference)
            if (!snapshot.exists()) throw OrderNotFoundException(orderId)
            val currentStatus = snapshot.getString("status")?.let { runCatching { OrderStatus.valueOf(it) }.getOrNull() }
                ?: throw InvalidTransitionException("UNKNOWN", next.name)
            if (currentStatus !in expectedFrom) {
                throw InvalidTransitionException(currentStatus.name, next.name)
            }
            if (requireAssignedCaptain != null && snapshot.getString("captainId") != requireAssignedCaptain) {
                throw NotAssignedException()
            }
            val existing: MutableList<Any?> =
                (snapshot.get("timeline") as? List<*>)?.toMutableList() ?: mutableListOf()
            existing.add(
                OrderTimelineEvent(status = next, actorRole = actorRole).toMap()
            )
            transaction.update(
                reference,
                extra + mapOf(
                    "status" to next.name,
                    "timeline" to existing,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            null
        }.await()
        DrovaResult.Success(true)
    } catch (t: OrderNotFoundException) {
        error(DrovaError.Domain.OrderNotFound(orderId), "الطلب رقم $orderId غير موجود", "Order $orderId not found", t)
    } catch (t: InvalidTransitionException) {
        error(
            DrovaError.Domain.InvalidStateTransition(t.from, t.to),
            "مش مسموح تنقل الطلب من ${t.from} إلى ${t.to}.",
            "Transition from ${t.from} to ${t.to} is not allowed.",
            t
        )
    } catch (t: NotAssignedException) {
        error(
            DrovaError.Domain.UnauthorizedRole("CAPTAIN", "OTHER"),
            "هذا الطلب غير مسند للكابتن الحالي.",
            "This order is not assigned to the current captain.",
            t
        )
    } catch (t: Exception) {
        error(DrovaError.Network.Unknown(t.message), "تعذر تحديث حالة الطلب.", "The order status could not be updated.", t)
    }

    private fun isValidTransition(current: OrderStatus, next: OrderStatus): Boolean {
        // A cancellation is allowed until the food leaves the restaurant with the captain.
        if (next == OrderStatus.CANCELLED) return current in CANCELLABLE_STATUSES
        return when (current) {
        OrderStatus.CREATED -> next == OrderStatus.RESTAURANT_CONFIRMED || next == OrderStatus.CANCELLED || next == OrderStatus.REJECTED
        OrderStatus.RESTAURANT_CONFIRMED -> next == OrderStatus.PREPARING
        OrderStatus.PREPARING -> next == OrderStatus.READY_FOR_PICKUP
        OrderStatus.READY_FOR_PICKUP -> next == OrderStatus.CAPTAIN_ASSIGNED
        OrderStatus.CAPTAIN_ASSIGNED -> next == OrderStatus.PICKED_UP
        OrderStatus.PICKED_UP -> next == OrderStatus.ON_THE_WAY
        OrderStatus.ON_THE_WAY -> next == OrderStatus.DELIVERED
        OrderStatus.DELIVERED -> next == OrderStatus.COMPLETED
        OrderStatus.COMPLETED, OrderStatus.CANCELLED, OrderStatus.REJECTED -> false
        }
    }

    private fun actorFor(status: OrderStatus): UserRole = when (status) {
        OrderStatus.RESTAURANT_CONFIRMED, OrderStatus.PREPARING, OrderStatus.READY_FOR_PICKUP, OrderStatus.REJECTED -> UserRole.RESTAURANT
        OrderStatus.CAPTAIN_ASSIGNED, OrderStatus.PICKED_UP, OrderStatus.ON_THE_WAY, OrderStatus.DELIVERED -> UserRole.CAPTAIN
        else -> UserRole.CUSTOMER
    }

    private fun error(
        error: DrovaError,
        messageAr: String,
        messageEn: String,
        cause: Throwable? = null
    ): DrovaResult.Error = DrovaResult.Error(error, messageAr, messageEn, cause)

    private class OrderNotFoundException(orderId: String) : Exception("Order $orderId not found")
    private class InvalidTransitionException(val from: String, val to: String) : Exception("$from -> $to")
    private class NotAssignedException : Exception("Captain mismatch")

    override suspend fun updateCaptainCoordinates(
        orderId: String,
        latitude: Double,
        longitude: Double
    ): Boolean {
        if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return false
        return try {
            firestore.collection(COLLECTION).document(orderId).update(
                mapOf(
                    "captainCoordinates" to mapOf(
                        "latitude" to latitude,
                        "longitude" to longitude,
                        "addressLabel" to ""
                    ),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun submitOrderRating(
        orderId: String,
        restaurantStars: Int,
        captainStars: Int,
        note: String
    ): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        if (restaurantStars !in 1..5 || captainStars !in 1..5) return false
        val order = getOrderById(orderId) ?: return false
        if (order.customerId.isNotEmpty() && order.customerId != uid) return false
        return try {
            firestore.collection(COLLECTION).document(orderId).update(
                mapOf(
                    "restaurantStars" to restaurantStars,
                    "captainStars" to captainStars,
                    "ratingNote" to note.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    // ---- mapping ----

    private fun DocumentSnapshot.toOrder(): Order? {
        val orderNumber = getString("orderNumber") ?: return null
        return Order(
            id = id,
            orderNumber = orderNumber,
            customerId = getString("customerId").orEmpty(),
            customerName = getString("customerName").orEmpty(),
            customerPhone = getString("customerPhone").orEmpty(),
            deliveryAddressAr = getString("deliveryAddressAr").orEmpty(),
            deliveryAddressEn = getString("deliveryAddressEn").orEmpty(),
            deliveryCoordinates = coordinates("deliveryCoordinates"),
            restaurantId = getString("restaurantId").orEmpty(),
            restaurantNameAr = getString("restaurantNameAr").orEmpty(),
            restaurantNameEn = getString("restaurantNameEn").orEmpty(),
            restaurantAddressAr = getString("restaurantAddressAr").orEmpty(),
            restaurantPhone = getString("restaurantPhone").orEmpty(),
            restaurantCoordinates = coordinates("restaurantCoordinates"),
            captainId = getString("captainId"),
            captainName = getString("captainName"),
            captainPhone = getString("captainPhone"),
            captainVehicleType = getString("captainVehicleType") ?: "دراجة نارية",
            captainRating = getDouble("captainRating") ?: 4.9,
            captainCoordinates = coordinates("captainCoordinates"),
            items = items(),
            subtotalEgp = getDouble("subtotalEgp") ?: 0.0,
            deliveryFeeEgp = getDouble("deliveryFeeEgp") ?: 0.0,
            platformFeeEgp = getDouble("platformFeeEgp") ?: 5.0,
            discountEgp = getDouble("discountEgp") ?: 0.0,
            totalEgp = getDouble("totalEgp") ?: 0.0,
            status = getString("status")?.let { runCatching { OrderStatus.valueOf(it) }.getOrNull() } ?: OrderStatus.CREATED,
            paymentMethod = getString("paymentMethod")?.let { runCatching { PaymentMethod.valueOf(it) }.getOrNull() } ?: PaymentMethod.CASH_ON_DELIVERY,
            paymentStatus = getString("paymentStatus")?.let { runCatching { PaymentStatus.valueOf(it) }.getOrNull() } ?: PaymentStatus.PENDING,
            createdAtFormatted = getString("createdAtFormatted").orEmpty(),
            createdAtMillis = getLong("createdAtMillis") ?: 0L,
            estimatedArrivalMin = (getLong("estimatedArrivalMin") ?: 30L).toInt(),
            estimatedDeliveryTimeFormatted = getString("estimatedDeliveryTimeFormatted").orEmpty(),
            specialInstructions = getString("specialInstructions").orEmpty(),
            orderDetails = getString("orderDetails").orEmpty(),
            orderPhotoId = getString("orderPhotoId").orEmpty(),
            deliveryPhotoId = getString("deliveryPhotoId").orEmpty(),
            requestType = getString("requestType").orEmpty(),
            deliveryZone = getString("deliveryZone"),
            dispatchStage = getString("dispatchStage").orEmpty(),
            dispatchUntilMillis = getLong("dispatchUntilMillis") ?: 0L,
            timeline = timeline(),
            restaurantStars = (getLong("restaurantStars") ?: 0L).toInt().takeIf { it > 0 },
            captainStars = (getLong("captainStars") ?: 0L).toInt().takeIf { it > 0 },
            ratingNote = getString("ratingNote"),
            cancellationReason = getString("cancellationReason"),
            rejectionReason = getString("rejectionReason"),
            cancellationRequestedBy = getString("cancellationRequestedBy").orEmpty(),
            cancellationRequestReason = getString("cancellationRequestReason").orEmpty(),
            cancellationRequestedAtMillis = getLong("cancellationRequestedAtMillis") ?: 0L,
            cancellationRequestStatus = getString("cancellationRequestStatus").orEmpty()
        )
    }

    private fun Order.toMap(): Map<String, Any?> = mapOf(
        "orderNumber" to orderNumber,
        "customerId" to customerId,
        "customerName" to customerName,
        "customerPhone" to customerPhone,
        "deliveryAddressAr" to deliveryAddressAr,
        "deliveryAddressEn" to deliveryAddressEn,
        "deliveryCoordinates" to deliveryCoordinates?.toMap(),
        "restaurantId" to restaurantId,
        "restaurantNameAr" to restaurantNameAr,
        "restaurantNameEn" to restaurantNameEn,
        "restaurantAddressAr" to restaurantAddressAr,
        "restaurantPhone" to restaurantPhone,
        "restaurantCoordinates" to restaurantCoordinates?.toMap(),
        "captainId" to captainId,
        "captainName" to captainName,
        "captainPhone" to captainPhone,
        "captainVehicleType" to captainVehicleType,
        "captainRating" to captainRating,
        "captainCoordinates" to captainCoordinates?.toMap(),
        "items" to items.map { it.toMap() },
        "subtotalEgp" to subtotalEgp,
        "deliveryFeeEgp" to deliveryFeeEgp,
        "platformFeeEgp" to platformFeeEgp,
        "discountEgp" to discountEgp,
        "totalEgp" to totalEgp,
        "status" to status.name,
        "paymentMethod" to paymentMethod.name,
        "paymentStatus" to paymentStatus.name,
        "createdAtFormatted" to createdAtFormatted,
        "createdAtMillis" to createdAtMillis,
        "estimatedArrivalMin" to estimatedArrivalMin,
        "estimatedDeliveryTimeFormatted" to estimatedDeliveryTimeFormatted,
        "specialInstructions" to specialInstructions,
        "orderDetails" to orderDetails,
        "orderPhotoId" to orderPhotoId,
        "deliveryPhotoId" to deliveryPhotoId,
        "requestType" to requestType,
        "deliveryZone" to deliveryZone,
        "dispatchStage" to dispatchStage,
        "dispatchUntilMillis" to dispatchUntilMillis,
        "timeline" to timeline.map { it.toMap() },
        "restaurantStars" to restaurantStars,
        "captainStars" to captainStars,
        "ratingNote" to ratingNote,
        "cancellationReason" to cancellationReason,
        "rejectionReason" to rejectionReason,
        "cancellationRequestedBy" to cancellationRequestedBy,
        "cancellationRequestReason" to cancellationRequestReason,
        "cancellationRequestedAtMillis" to cancellationRequestedAtMillis,
        "cancellationRequestStatus" to cancellationRequestStatus
    )

    private fun DocumentSnapshot.coordinates(field: String): OrderCoordinates? {
        val map = get(field) as? Map<*, *> ?: return null
        val latitude = (map["latitude"] as? Number)?.toDouble() ?: return null
        val longitude = (map["longitude"] as? Number)?.toDouble() ?: return null
        return OrderCoordinates(latitude, longitude, map["addressLabel"] as? String ?: "")
    }

    private fun OrderCoordinates.toMap(): Map<String, Any> = mapOf(
        "latitude" to latitude,
        "longitude" to longitude,
        "addressLabel" to addressLabel
    )

    private fun DocumentSnapshot.items(): List<OrderItem> =
        (get("items") as? List<*>)?.mapNotNull { entry ->
            val map = entry as? Map<*, *> ?: return@mapNotNull null
            OrderItem(
                id = map["id"] as? String ?: return@mapNotNull null,
                nameAr = map["nameAr"] as? String ?: "",
                nameEn = map["nameEn"] as? String ?: "",
                quantity = (map["quantity"] as? Number)?.toInt() ?: 1,
                unitPriceEgp = (map["unitPriceEgp"] as? Number)?.toDouble() ?: 0.0,
                notes = map["notes"] as? String ?: "",
                category = map["category"] as? String ?: "",
                options = (map["options"] as? List<*>)?.mapNotNull { it as? String }.orEmpty()
            )
        }.orEmpty()

    private fun OrderItem.toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "nameAr" to nameAr,
        "nameEn" to nameEn,
        "quantity" to quantity,
        "unitPriceEgp" to unitPriceEgp,
        "notes" to notes,
        "category" to category,
        "options" to options
    )

    private fun DocumentSnapshot.timeline(): List<OrderTimelineEvent> =
        (get("timeline") as? List<*>)?.mapNotNull { entry ->
            val map = entry as? Map<*, *> ?: return@mapNotNull null
            val status = (map["status"] as? String)?.let { runCatching { OrderStatus.valueOf(it) }.getOrNull() }
                ?: return@mapNotNull null
            OrderTimelineEvent(
                status = status,
                timestampMillis = (map["timestampMillis"] as? Number)?.toLong() ?: 0L,
                formattedTime = map["formattedTime"] as? String ?: "",
                titleAr = map["titleAr"] as? String ?: status.name,
                titleEn = map["titleEn"] as? String ?: status.name,
                noteAr = map["noteAr"] as? String ?: "",
                noteEn = map["noteEn"] as? String ?: "",
                actorRole = (map["actorRole"] as? String)?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
            )
        }.orEmpty()

    private fun OrderTimelineEvent.toMap(): Map<String, Any?> = mapOf(
        "status" to status.name,
        "timestampMillis" to timestampMillis,
        "formattedTime" to formattedTime,
        "titleAr" to titleAr,
        "titleEn" to titleEn,
        "noteAr" to noteAr,
        "noteEn" to noteEn,
        "actorRole" to actorRole?.name
    )

    private fun PickupProof.toMap(): Map<String, Any?> = mapOf(
        "proofId" to proofId,
        "orderId" to orderId,
        "captainId" to captainId,
        "storagePath" to storagePath,
        "capturedAt" to capturedAt,
        "imageWidth" to imageWidth,
        "imageHeight" to imageHeight,
        "fileSizeBytes" to fileSizeBytes,
        "contentType" to contentType,
        "hasReceiptText" to hasReceiptText,
        "orderIdentifierMatched" to orderIdentifierMatched,
        "validationStatus" to validationStatus.name,
        "validationMessage" to validationMessage
    )

    private companion object {
        const val COLLECTION = "orders"
        const val PHOTOS_COLLECTION = "photos"
        const val DELIVERY_PHOTOS_COLLECTION = "deliveryPhotos"
        /** 300 KB of JPEG, the same cap the stored base64 photo is allowed by the rules. */
        const val MAX_PHOTO_BYTES = 300 * 1024
        /** An order can be cancelled until the food leaves the restaurant with the captain. */
        val CANCELLABLE_STATUSES = setOf(
            OrderStatus.CREATED,
            OrderStatus.RESTAURANT_CONFIRMED,
            OrderStatus.PREPARING,
            OrderStatus.READY_FOR_PICKUP,
            OrderStatus.CAPTAIN_ASSIGNED
        )
    }
}
