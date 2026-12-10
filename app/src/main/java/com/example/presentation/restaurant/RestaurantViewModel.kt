package com.example.presentation.restaurant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.core.result.DrovaResult
import com.example.core.di.ServiceLocator
import com.example.domain.model.*
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.OrderRepository
import com.example.domain.repository.RestaurantRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class RestaurantMainTab(
    val titleAr: String,
    val titleEn: String
) {
    DASHBOARD("الرئيسية", "Home"),
    ORDERS("الطلبات", "Orders"),
    MENU("القائمة", "Menu"),
    FINANCE("المالية", "Finance"),
    PROFILE("الحساب", "Account")
}

enum class OrderQueueFilter(
    val titleAr: String,
    val titleEn: String
) {
    ALL("الكل", "All"),
    NEW("جديد", "New"),
    PREPARING("قيد التحضير", "Preparing"),
    READY("جاهز للاستلام", "Ready"),
    DELIVERY("طلبات دليفري", "Delivery requests"),
    COMPLETED("مكتمل / سابق", "Completed")
}

data class RestaurantAlert(
    val id: String = UUID.randomUUID().toString(),
    val titleAr: String,
    val titleEn: String = "",
    val messageAr: String,
    val messageEn: String = "",
    val type: AlertType = AlertType.INFO,
    val orderId: String? = null,
    val timestamp: String = "الآن"
)

enum class AlertType {
    INFO,
    SUCCESS,
    WARNING,
    NEW_ORDER
}

sealed interface DeliveryRequestState {
    data object Idle : DeliveryRequestState
    data object Loading : DeliveryRequestState
    data class Success(val orderId: String) : DeliveryRequestState
    data class Error(val message: String) : DeliveryRequestState
}

sealed interface ComplaintState {
    data object Idle : ComplaintState
    data object Sending : ComplaintState
    data object Sent : ComplaintState
    data class Error(val message: String) : ComplaintState
}

/** A delivery area the restaurant can pick when it asks DROVA for a captain. */
data class DeliveryAreaGroup(
    val cityAr: String,
    val cityEn: String,
    val areas: List<String>
)

/**
 * Areas DROVA covers around 6th of October: every district of 6th of October city, Hadayek October
 * and Sheikh Zayed. Districts are the official residential ones; coverage grows as captains join.
 */
val DrovaDeliveryAreaGroups: List<DeliveryAreaGroup> = listOf(
    DeliveryAreaGroup(
        cityAr = "6 أكتوبر",
        cityEn = "6th of October",
        areas = listOf(
            "الحي الأول", "الحي الثاني", "الحي الثالث", "الحي الرابع", "الحي الخامس",
            "الحي السادس", "الحي السابع", "الحي الثامن", "الحي التاسع", "الحي العاشر",
            "الحي الحادي عشر", "الحي الثاني عشر",
            "الحي المتميز", "حي الورود", "حي البشاير", "حي الأشجار", "الحصري",
            "غرب سوميد", "جنوب الأحياء السكنية", "المنطقة السياحية الشمالية",
            "المنطقة الصناعية", "مدينة الإنتاج الإعلامي", "دريم لاند"
        )
    ),
    DeliveryAreaGroup(
        cityAr = "حدائق أكتوبر",
        cityEn = "Hadayek October",
        areas = listOf(
            "الحي الأول", "الحي الثاني", "الحي الثالث", "الحي الرابع", "الحي الخامس",
            "الحي الإيطالي", "الحي الإسباني", "حي المنتزه", "حي اللوتس", "المدينة المنورة",
            "ابني بيتك 1", "ابني بيتك 2", "ابني بيتك 3", "ابني بيتك 4", "ابني بيتك 5",
            "واحة أكتوبر", "القرية الكونية"
        )
    ),
    DeliveryAreaGroup(
        cityAr = "الشيخ زايد",
        cityEn = "Sheikh Zayed",
        areas = listOf(
            "الحي الأول", "الحي الثاني", "الحي الثالث", "الحي الرابع", "الحي الخامس",
            "الحي السادس", "الحي السابع", "الحي الثامن", "الحي التاسع", "الحي العاشر",
            "الحي الحادي عشر", "الحي الثاني عشر", "الحي الثالث عشر", "الحي الرابع عشر",
            "الحي الخامس عشر", "الحي السادس عشر", "الحي السابع عشر", "الحي الثامن عشر",
            "الحي التاسع عشر", "الحي العشرون", "حدائق المهندسين"
        )
    )
)

/** "6 أكتوبر — الحي الأول" style labels, so the same district name in two cities stays distinct. */
fun deliveryZoneLabel(cityAr: String, area: String): String = "$cityAr — $area"

val DrovaDeliveryZones: List<String> = DrovaDeliveryAreaGroups.flatMap { group ->
    group.areas.map { area -> deliveryZoneLabel(group.cityAr, area) }
}

data class SettlementRecord(
    val id: String,
    val referenceNumber: String,
    val periodAr: String,
    val dateFormatted: String,
    val ordersCount: Int,
    val grossSalesEgp: Double,
    val commissionEgp: Double,
    val netPayoutEgp: Double,
    val statusAr: String = "تم التحويل بنجاح",
    val payoutMethodAr: String = "حساب بنكي (البنك الأهلي المصري)"
)

class RestaurantViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository,
    private val restaurantRepository: RestaurantRepository = ServiceLocator.restaurantRepository,
    private val orderRepository: OrderRepository = ServiceLocator.orderRepository
) : ViewModel() {

    // ==========================================
    // Auth & Restaurant Profile State
    // ==========================================
    val currentUser: StateFlow<User?> = authRepository.currentUser

    val restaurantData: StateFlow<Restaurant?> = restaurantRepository.restaurants.combine(currentUser) { list, user ->
        val uid = user?.id
        list.find { uid != null && (it.id == uid || it.ownerUid == uid) } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ==========================================
    // Navigation & Tabs
    // ==========================================
    private val _selectedTab = MutableStateFlow(RestaurantMainTab.DASHBOARD)
    val selectedTab: StateFlow<RestaurantMainTab> = _selectedTab.asStateFlow()

    private val _deliveryRequestState = MutableStateFlow<DeliveryRequestState>(DeliveryRequestState.Idle)
    val deliveryRequestState: StateFlow<DeliveryRequestState> = _deliveryRequestState.asStateFlow()

    // Delivery-only switch: local value first so the switch never flips back on navigation,
    // then written to the restaurant document so it survives a restart.
    private val _deliveryOnlyOverride = MutableStateFlow<Boolean?>(null)
    val deliveryOnly: StateFlow<Boolean> = combine(restaurantData, _deliveryOnlyOverride) { restaurant, override ->
        override ?: restaurant?.deliveryOnly ?: false
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setDeliveryOnly(enabled: Boolean) {
        _deliveryOnlyOverride.value = enabled
        val restaurantId = restaurantData.value?.id ?: currentUser.value?.id ?: return
        viewModelScope.launch {
            runCatching { restaurantRepository.setDeliveryOnly(restaurantId, enabled) }
        }
    }

    private val _complaintState = MutableStateFlow<ComplaintState>(ComplaintState.Idle)
    val complaintState: StateFlow<ComplaintState> = _complaintState.asStateFlow()

    fun resetComplaintState() {
        _complaintState.value = ComplaintState.Idle
    }

    fun submitComplaint(subject: String, body: String, orderId: String? = null) {
        if (subject.isBlank() || body.isBlank()) {
            _complaintState.value = ComplaintState.Error("اكتب موضوع الشكوى وتفاصيلها الأول.")
            return
        }
        _complaintState.value = ComplaintState.Sending
        viewModelScope.launch {
            val saved = runCatching {
                restaurantRepository.submitComplaint(
                    authorRole = UserRole.RESTAURANT.name,
                    subject = subject.trim(),
                    body = body.trim(),
                    orderId = orderId?.trim().orEmpty()
                )
            }.getOrDefault(false)
            _complaintState.value = if (saved) {
                triggerAlert(
                    RestaurantAlert(
                        titleAr = "تم تسجيل الشكوى",
                        titleEn = "Complaint registered",
                        messageAr = "وصلت الشكوى للإدارة، وهيظهرلك ردها هنا.",
                        messageEn = "The complaint reached the admin team.",
                        type = AlertType.SUCCESS
                    )
                )
                ComplaintState.Sent
            } else {
                ComplaintState.Error("الشكوى متسجلتش. جرّب تاني بعد لحظة.")
            }
        }
    }

    fun selectTab(tab: RestaurantMainTab) {
        _selectedTab.value = tab
    }

    fun resetDeliveryRequestState() {
        _deliveryRequestState.value = DeliveryRequestState.Idle
    }

    private fun currentFormattedTime(): String {
        return try {
            val formatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
            "اليوم، " + formatter.format(Date())
        } catch (_: Exception) {
            "الآن"
        }
    }

    fun submitDeliveryRequest(
        zone: String,
        customerName: String,
        customerPhone: String,
        addressDetails: String,
        orderDetails: String,
        paymentMethod: PaymentMethod,
        orderPhotoBytes: ByteArray? = null
    ) {
        val restaurant = restaurantData.value
        if (restaurant == null || zone.isBlank()) {
            _deliveryRequestState.value = DeliveryRequestState.Error("بيانات المطعم أو منطقة التوصيل غير متاحة.")
            return
        }
        // Everything except the zone is optional: a restaurant that only knows "send a captain to
        // this area" orders in one tap, and the captain gets whatever was written.
        val name = customerName.trim()
        val phone = customerPhone.trim()
        val address = addressDetails.trim()
        val details = orderDetails.trim()
        _deliveryRequestState.value = DeliveryRequestState.Loading
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val order = Order(
                id = "restaurant_delivery_${now}_${UUID.randomUUID().toString().take(8)}",
                orderNumber = "RD-${now.toString().takeLast(8)}",
                customerId = "",
                customerName = name,
                customerPhone = phone,
                deliveryAddressAr = if (address.isEmpty()) zone else "$zone — $address",
                deliveryAddressEn = if (address.isEmpty()) zone else "$zone — $address",
                deliveryCoordinates = null,
                restaurantId = restaurant.id,
                restaurantNameAr = restaurant.nameAr,
                restaurantNameEn = restaurant.nameEn,
                restaurantAddressAr = restaurant.addressAr,
                restaurantPhone = restaurant.phone,
                restaurantCoordinates = null,
                items = emptyList(),
                subtotalEgp = 0.0,
                deliveryFeeEgp = 0.0,
                platformFeeEgp = 0.0,
                totalEgp = 0.0,
                status = OrderStatus.READY_FOR_PICKUP,
                // Shift captains get one minute on their own before free-mode captains see it.
                dispatchStage = DispatchStage.SHIFT,
                dispatchUntilMillis = now + DeliveryDispatch.SHIFT_WINDOW_MILLIS,
                createdAtFormatted = currentFormattedTime(),
                estimatedArrivalMin = 0,
                specialInstructions = "RESTAURANT_DELIVERY|zone=$zone",
                orderDetails = details,
                paymentMethod = paymentMethod,
                paymentStatus = if (paymentMethod == PaymentMethod.CASH_ON_DELIVERY) PaymentStatus.PENDING else PaymentStatus.PAID,
                requestType = "RESTAURANT_DELIVERY",
                deliveryZone = zone,
                timeline = listOf(
                    OrderTimelineEvent(
                        status = OrderStatus.READY_FOR_PICKUP,
                        timestampMillis = now,
                        formattedTime = currentFormattedTime(),
                        titleAr = "تم إنشاء طلب كابتن من المطعم",
                        titleEn = "Restaurant delivery request created",
                        noteAr = "الطلب جاهز للظهور في قائمة الطلبات المتاحة للكباتن",
                        noteEn = "The request is ready for eligible captains.",
                        actorRole = UserRole.RESTAURANT
                    )
                )
            )
            when (val result = orderRepository.createOrder(order, orderPhotoBytes)) {
                is DrovaResult.Success -> {
                    _deliveryRequestState.value = DeliveryRequestState.Success(result.data)
                    triggerAlert(
                        RestaurantAlert(
                            titleAr = "تم إرسال طلب الكابتن",
                            titleEn = "Captain request sent",
                            messageAr = "طلب دليفري حقيقي اتفتح لمنطقة $zone (${paymentMethod.titleAr}) — رايح الأول لكباتن الوردية، وبعد دقيقة لكل الكباتن لو محدش قبل",
                            messageEn = "A real delivery request was created for $zone",
                            type = AlertType.SUCCESS
                        )
                    )
                }
                is DrovaResult.Error -> {
                    _deliveryRequestState.value = DeliveryRequestState.Error(result.messageAr)
                }
                DrovaResult.Loading -> {
                    _deliveryRequestState.value = DeliveryRequestState.Loading
                }
            }
        }
    }

    /**
     * The restaurant cancels the order it raised, or the delivery trip it asked DROVA for, until the
     * captain picks the food up. After that the food is on its way and the trip runs to the end.
     */
    fun cancelOrder(orderId: String, reason: String = "ألغى المطعم الطلب") {
        viewModelScope.launch {
            when (val result = orderRepository.cancelRestaurantOrder(orderId, reason)) {
                is DrovaResult.Success -> triggerAlert(
                    RestaurantAlert(
                        titleAr = "تم إلغاء الطلب",
                        titleEn = "Order cancelled",
                        messageAr = "الطلب اتلغى ومش هيروح لكابتن.",
                        messageEn = "The order was cancelled.",
                        type = AlertType.SUCCESS,
                        orderId = orderId
                    )
                )
                is DrovaResult.Error -> triggerAlert(
                    RestaurantAlert(
                        titleAr = "تعذر إلغاء الطلب",
                        titleEn = "Could not cancel the order",
                        messageAr = result.messageAr,
                        messageEn = result.messageEn,
                        type = AlertType.WARNING,
                        orderId = orderId
                    )
                )
                DrovaResult.Loading -> Unit
            }
        }
    }

    // ==========================================
    // Orders & Live Kitchen Queue
    // ==========================================
    val allOrders: StateFlow<List<Order>> = orderRepository.allOrders

    val restaurantOrders: StateFlow<List<Order>> = combine(
        allOrders,
        restaurantData
    ) { orders, rest ->
        val restId = rest?.id ?: "rest_1"
        orders.filter { it.restaurantId == restId || it.restaurantId.isEmpty() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /** The delivery-only requests this restaurant asked DROVA for, newest first. */
    val restaurantDeliveryRequests: StateFlow<List<Order>> = restaurantOrders.map { orders ->
        orders.filter { it.isRestaurantDeliveryRequest }.sortedByDescending { it.createdAtMillis }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedQueueFilter = MutableStateFlow(OrderQueueFilter.ALL)
    val selectedQueueFilter: StateFlow<OrderQueueFilter> = _selectedQueueFilter.asStateFlow()

    private val _orderSearchQuery = MutableStateFlow("")
    val orderSearchQuery: StateFlow<String> = _orderSearchQuery.asStateFlow()

    val filteredOrders: StateFlow<List<Order>> = combine(
        restaurantOrders,
        _selectedQueueFilter,
        _orderSearchQuery
    ) { orders, filter, query ->
        orders.filter { order ->
            val matchFilter = when (filter) {
                OrderQueueFilter.ALL -> true
                OrderQueueFilter.NEW -> order.status == OrderStatus.CREATED || order.status == OrderStatus.RESTAURANT_CONFIRMED
                OrderQueueFilter.PREPARING -> order.status == OrderStatus.PREPARING
                OrderQueueFilter.READY -> order.status == OrderStatus.READY_FOR_PICKUP || order.status == OrderStatus.CAPTAIN_ASSIGNED
                OrderQueueFilter.DELIVERY -> order.isRestaurantDeliveryRequest
                OrderQueueFilter.COMPLETED -> order.status.isTerminal || order.status == OrderStatus.DELIVERED || order.status == OrderStatus.ON_THE_WAY || order.status == OrderStatus.PICKED_UP
            }
            val matchQuery = query.isBlank() ||
                order.orderNumber.contains(query, ignoreCase = true) ||
                order.customerName.contains(query, ignoreCase = true) ||
                order.items.any { it.nameAr.contains(query, ignoreCase = true) }
            matchFilter && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected order for detailed modal
    private val _selectedOrderDetail = MutableStateFlow<Order?>(null)
    val selectedOrderDetail: StateFlow<Order?> = _selectedOrderDetail.asStateFlow()

    fun openOrderDetail(order: Order) {
        _selectedOrderDetail.value = order
    }

    fun closeOrderDetail() {
        _selectedOrderDetail.value = null
    }

    fun selectQueueFilter(filter: OrderQueueFilter) {
        _selectedQueueFilter.value = filter
    }

    fun updateOrderSearchQuery(query: String) {
        _orderSearchQuery.value = query
    }

    // ==========================================
    // KPIs & Operations Summary
    // ==========================================
    val todayOrdersCount: StateFlow<Int> = restaurantOrders.map { orders ->
        orders.count { DrovaPayout.isSettled(it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val activeOrdersCount: StateFlow<Int> = restaurantOrders.map { orders ->
        orders.count { !it.status.isTerminal }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val preparingOrdersCount: StateFlow<Int> = restaurantOrders.map { orders ->
        orders.count { it.status == OrderStatus.PREPARING }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val readyOrdersCount: StateFlow<Int> = restaurantOrders.map { orders ->
        orders.count { it.status == OrderStatus.READY_FOR_PICKUP || it.status == OrderStatus.CAPTAIN_ASSIGNED }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // The stage between "ready" and delivery, so the dashboard's four stage counters
    // add up to the active orders the badge shows.
    val captainOrdersCount: StateFlow<Int> = restaurantOrders.map { orders ->
        orders.count { it.status == OrderStatus.ON_THE_WAY || it.status == OrderStatus.PICKED_UP }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedOrdersCount: StateFlow<Int> = restaurantOrders.map { orders ->
        orders.count { it.status == OrderStatus.COMPLETED || it.status == OrderStatus.DELIVERED }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingActionsCount: StateFlow<Int> = restaurantOrders.map { orders ->
        orders.count { it.status == OrderStatus.CREATED || it.status == OrderStatus.RESTAURANT_CONFIRMED }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todaySalesEgp: StateFlow<Double> = restaurantOrders.map { orders ->
        orders.filter { DrovaPayout.isSettled(it) }.sumOf { it.subtotalEgp }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // ==========================================
    // Order Lifecycle Actions (Restaurant Context)
    // ==========================================
    fun confirmOrder(orderId: String) {
        viewModelScope.launch {
            orderRepository.advanceOrderStatus(orderId, OrderStatus.RESTAURANT_CONFIRMED)
            triggerAlert(
                RestaurantAlert(
                    titleAr = "تم تأكيد الطلب",
                    titleEn = "Order Confirmed",
                    messageAr = "تم إشعار العميل بقبول الطلب وجاهزية المطبخ لبدء التحضير",
                    messageEn = "Customer notified of order confirmation",
                    type = AlertType.SUCCESS,
                    orderId = orderId
                )
            )
            refreshSelectedOrderDetail(orderId)
        }
    }

    fun startPreparing(orderId: String) {
        viewModelScope.launch {
            orderRepository.advanceOrderStatus(orderId, OrderStatus.PREPARING)
            triggerAlert(
                RestaurantAlert(
                    titleAr = "بدء التحضير بالمطبخ",
                    titleEn = "Preparation Started",
                    messageAr = "الطلب قيد الإعداد الآن في مطبخ المطعم",
                    messageEn = "Order is now in kitchen preparation",
                    type = AlertType.INFO,
                    orderId = orderId
                )
            )
            refreshSelectedOrderDetail(orderId)
        }
    }

    fun markReadyForPickup(orderId: String) {
        viewModelScope.launch {
            orderRepository.advanceOrderStatus(orderId, OrderStatus.READY_FOR_PICKUP)
            triggerAlert(
                RestaurantAlert(
                    titleAr = "الطلب جاهز للاستلام",
                    titleEn = "Ready for Pickup",
                    messageAr = "تم إشعار الكابتن بأن الطلب معبأ وجاهز للاستلام من المطعم",
                    messageEn = "Captain has been notified that order is ready for pickup",
                    type = AlertType.SUCCESS,
                    orderId = orderId
                )
            )
            refreshSelectedOrderDetail(orderId)
        }
    }

    fun rejectOrder(orderId: String, reason: String = "المطعم غير قادر على تلبية الطلب حالياً") {
        viewModelScope.launch {
            orderRepository.rejectOrder(orderId, reason)
            triggerAlert(
                RestaurantAlert(
                    titleAr = "تم رفض الطلب",
                    titleEn = "Order Rejected",
                    messageAr = "تم رفض الطلب وتسجيل السبب: $reason",
                    messageEn = "Order rejected: $reason",
                    type = AlertType.WARNING,
                    orderId = orderId
                )
            )
            refreshSelectedOrderDetail(orderId)
        }
    }

    fun simulateCaptainPickup(orderId: String) {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            orderRepository.advanceOrderStatus(orderId, OrderStatus.PICKED_UP)
            refreshSelectedOrderDetail(orderId)
        }
    }

    fun simulateOrderDelivery(orderId: String) {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            orderRepository.advanceOrderStatus(orderId, OrderStatus.DELIVERED)
            refreshSelectedOrderDetail(orderId)
        }
    }

    private fun refreshSelectedOrderDetail(orderId: String) {
        val updated = orderRepository.getOrderById(orderId)
        if (updated != null && _selectedOrderDetail.value?.id == orderId) {
            _selectedOrderDetail.value = updated
        }
    }

    // ==========================================
    // Store Availability Toggle & Profile
    // ==========================================
    fun toggleRestaurantStatus(isOpen: Boolean) {
        val restId = restaurantData.value?.id ?: "rest_1"
        viewModelScope.launch {
            restaurantRepository.toggleRestaurantOpenStatus(restId, isOpen)
            triggerAlert(
                RestaurantAlert(
                    titleAr = if (isOpen) "المطعم متاح للطلب الآن" else "تم إيقاف استقبال الطلبات مؤقتاً",
                    titleEn = if (isOpen) "Store is Online" else "Store is Paused",
                    messageAr = if (isOpen) "يستطيع العملاء الآن مشاهدة المنيو وتقديم الطلبات" else "لن يظهر المطعم كمفتوح في تطبيق العملاء",
                    type = if (isOpen) AlertType.SUCCESS else AlertType.WARNING
                )
            )
        }
    }

    fun updateStoreProfile(
        nameAr: String,
        descriptionAr: String,
        addressAr: String,
        phone: String,
        openingHours: String
    ) {
        val restId = restaurantData.value?.id ?: "rest_1"
        viewModelScope.launch {
            restaurantRepository.updateRestaurantProfile(
                restaurantId = restId,
                nameAr = nameAr,
                descriptionAr = descriptionAr,
                addressAr = addressAr,
                phone = phone,
                openingHours = openingHours
            )
            triggerAlert(
                RestaurantAlert(
                    titleAr = "تم حفظ بيانات المطعم",
                    titleEn = "Profile Saved",
                    messageAr = "تم تحديث البيانات بنجاح",
                    type = AlertType.SUCCESS
                )
            )
        }
    }

    // ==========================================
    // In-App Alerts System
    // ==========================================
    // No seeded alert: a debug build must not announce an order that does not exist.
    private val _activeAlert = MutableStateFlow<RestaurantAlert?>(null)

    val activeAlert: StateFlow<RestaurantAlert?> = _activeAlert.asStateFlow()

    fun triggerAlert(alert: RestaurantAlert) {
        _activeAlert.value = alert
    }

    fun dismissAlert() {
        _activeAlert.value = null
    }

    // ==========================================
    // Menu Management State & Actions
    // ==========================================
    private val _selectedMenuCategory = MutableStateFlow("الكل")
    val selectedMenuCategory: StateFlow<String> = _selectedMenuCategory.asStateFlow()

    private val _menuSearchQuery = MutableStateFlow("")
    val menuSearchQuery: StateFlow<String> = _menuSearchQuery.asStateFlow()

    val menuCategories: StateFlow<List<String>> = restaurantData.map { rest ->
        val cats = rest?.menu?.map { it.category }?.distinct().orEmpty()
        listOf("الكل") + cats
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("الكل"))

    /** Every item on the menu, unfiltered: the offers strip and the section headers read it. */
    val allMenuItems: StateFlow<List<MenuItem>> = restaurantData.map { it?.menu.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredMenuItems: StateFlow<List<MenuItem>> = combine(
        restaurantData,
        _selectedMenuCategory,
        _menuSearchQuery
    ) { rest, cat, query ->
        val items = rest?.menu.orEmpty()
        items.filter { item ->
            val matchCat = cat == "الكل" || item.category == cat
            val matchQuery = query.isBlank() ||
                item.nameAr.contains(query, ignoreCase = true) ||
                item.nameEn.contains(query, ignoreCase = true) ||
                item.descriptionAr.contains(query, ignoreCase = true)
            matchCat && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Add / Edit Product Dialog State
    private val _isAddEditProductOpen = MutableStateFlow(false)
    val isAddEditProductOpen: StateFlow<Boolean> = _isAddEditProductOpen.asStateFlow()

    private val _editingProduct = MutableStateFlow<MenuItem?>(null)
    val editingProduct: StateFlow<MenuItem?> = _editingProduct.asStateFlow()

    fun openAddProductDialog() {
        _editingProduct.value = null
        _isAddEditProductOpen.value = true
    }

    fun openEditProductDialog(item: MenuItem) {
        _editingProduct.value = item
        _isAddEditProductOpen.value = true
    }

    fun closeAddEditProductDialog() {
        _isAddEditProductOpen.value = false
        _editingProduct.value = null
    }

    fun selectMenuCategory(category: String) {
        _selectedMenuCategory.value = category
    }

    fun updateMenuSearchQuery(query: String) {
        _menuSearchQuery.value = query
    }

    fun toggleMenuItemAvailability(itemId: String, isAvailable: Boolean) {
        val restId = restaurantData.value?.id ?: "rest_1"
        viewModelScope.launch {
            restaurantRepository.toggleMenuItemAvailability(restId, itemId, isAvailable)
        }
    }

    fun saveProduct(
        nameAr: String,
        nameEn: String,
        category: String,
        price: Double,
        descriptionAr: String,
        prepTimeMin: Int,
        imageUri: String? = null
    ) {
        val restId = restaurantData.value?.id ?: "rest_1"
        val existing = _editingProduct.value
        viewModelScope.launch {
            if (existing != null) {
                val updated = existing.copy(
                    nameAr = nameAr,
                    nameEn = nameEn,
                    category = category,
                    price = price,
                    descriptionAr = descriptionAr,
                    preparationTimeMin = prepTimeMin,
                    imageUri = imageUri
                )
                restaurantRepository.updateMenuItem(restId, updated)
                triggerAlert(
                    RestaurantAlert(
                        titleAr = "تم تعديل الصنف",
                        titleEn = "Item Updated",
                        messageAr = "تم حفظ تعديلات صنف '${nameAr}' بنجاح",
                        messageEn = "Item updated successfully",
                        type = AlertType.SUCCESS
                    )
                )
            } else {
                val newItem = MenuItem(
                    id = "m_${System.currentTimeMillis() % 100000}",
                    nameAr = nameAr,
                    nameEn = if (nameEn.isBlank()) nameAr else nameEn,
                    category = category,
                    price = price,
                    descriptionAr = descriptionAr,
                    preparationTimeMin = prepTimeMin,
                    isAvailable = true,
                    imageUri = imageUri
                )
                restaurantRepository.addMenuItem(restId, newItem)
                triggerAlert(
                    RestaurantAlert(
                        titleAr = "تم إضافة الصنف بنجاح",
                        titleEn = "Item Added",
                        messageAr = "أصبح الصنف '${nameAr}' متاحاً الآن في المنيو",
                        messageEn = "New item added to menu",
                        type = AlertType.SUCCESS
                    )
                )
            }
            closeAddEditProductDialog()
        }
    }

    /** Adds a whole parsed menu at once, keeping the single-item add untouched. */
    fun importMenuItems(items: List<com.example.presentation.restaurant.menu.ParsedMenuItem>) {
        if (items.isEmpty()) return
        val restId = restaurantData.value?.id ?: return
        viewModelScope.launch {
            items.forEachIndexed { index, parsed ->
                restaurantRepository.addMenuItem(
                    restId,
                    MenuItem(
                        id = "imp_${System.currentTimeMillis()}_$index",
                        nameAr = parsed.name,
                        nameEn = parsed.name,
                        category = parsed.category,
                        price = parsed.price,
                        descriptionAr = "",
                        preparationTimeMin = 15,
                        isAvailable = true
                    )
                )
            }
            triggerAlert(
                RestaurantAlert(
                    titleAr = "تم استيراد المنيو",
                    titleEn = "Menu imported",
                    messageAr = "اتضاف ${items.size} صنف للمنيو",
                    messageEn = "${items.size} items added to the menu",
                    type = AlertType.SUCCESS
                )
            )
        }
    }

    fun deleteMenuItem(itemId: String) {
        val restId = restaurantData.value?.id ?: "rest_1"
        viewModelScope.launch {
            restaurantRepository.deleteMenuItem(restId, itemId)
            triggerAlert(
                RestaurantAlert(
                    titleAr = "تم حذف الصنف",
                    titleEn = "Item Deleted",
                    messageAr = "تم حذف الصنف من المنيو بنجاح",
                    type = AlertType.INFO
                )
            )
        }
    }

    // ==========================================
    // Financials & Settlements State
    // ==========================================
    /** The platform rate lives in [DrovaPayout]; nothing else in the app hardcodes it. */
    val commissionRatePercent: Double = DrovaPayout.COMMISSION_RATE_PERCENT

    /** Orders that count as money earned, so every figure below covers the same set. */
    val settledOrders: StateFlow<List<Order>> = restaurantOrders.map { orders ->
        orders.filter { DrovaPayout.isSettled(it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settledOrdersCount: StateFlow<Int> = settledOrders.map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val grossSalesSumEgp: StateFlow<Double> = settledOrders.map { orders ->
        orders.sumOf { it.subtotalEgp }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val commissionDeductedEgp: StateFlow<Double> = settledOrders.map { orders ->
        orders.sumOf { DrovaPayout.commissionEgp(it.subtotalEgp) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val netSettlementBalanceEgp: StateFlow<Double> = settledOrders.map { orders ->
        orders.sumOf { it.netRestaurantPayoutEgp }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    /**
     * Completed settlements the platform has actually paid out. There is no settlement backend yet,
     * so the list is empty and the screen says so instead of showing invented transfers.
     */
    val settlementHistory: List<SettlementRecord> = emptyList()
}
