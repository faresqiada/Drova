package com.example

import android.app.Activity
import com.example.core.result.DrovaError
import com.example.core.result.DrovaResult
import com.example.data.seed.CnmnFactorySeed
import com.example.domain.model.CaptainCancellationRequest
import com.example.domain.model.CancellationRequestStatus
import com.example.domain.model.CaptainMode
import com.example.domain.model.MenuItem
import com.example.domain.model.PayoutMethod
import com.example.domain.model.Order
import com.example.domain.model.OrderItem
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderTimelineEvent
import com.example.domain.model.PickupProof
import com.example.domain.model.PickupProofConfirmation
import com.example.domain.model.Restaurant
import com.example.domain.model.SavedAddress
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.model.CaptainEarnings
import com.example.domain.model.CaptainNotification
import com.example.domain.model.CaptainShiftData
import com.example.domain.model.CaptainTransaction
import com.example.domain.model.DeliveryConfirmation
import com.example.domain.model.DeliveryTask
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.AdminRepository
import com.example.domain.repository.AdminRecord
import com.example.domain.repository.CaptainRepository
import com.example.domain.repository.AuthResult
import com.example.domain.repository.OrderRepository
import com.example.domain.repository.RestaurantRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.io.File

/**
 * Read-only repositories that hand the screenshot harness the app's own sample data,
 * so the real screens can be rendered without Firebase.
 */
/**
 * The only restaurant that exists today: CNMN factory with its own menu, from the
 * seed the owner gave us. Nothing here is invented, so screens that would need an
 * order, a customer or a captain render their empty state instead.
 */
val screenshotStoryRestaurant: Restaurant = CnmnFactorySeed.restaurant

class ScreenshotRestaurantRepository(
    // CNMN has no photos of its own yet, so its menu renders without invented ones.
    private val items: List<Restaurant> = listOf(
        CnmnFactorySeed.restaurant.copy(
            imageUrl = null,
            menu = CnmnFactorySeed.restaurant.menu.map { it.copy(imageUri = null) }
        )
    )
) : RestaurantRepository {

    override val restaurants: StateFlow<List<Restaurant>> = MutableStateFlow(items)

    override fun getRestaurantById(id: String): Restaurant? = items.firstOrNull { it.id == id }

    override fun getCategories(): List<String> =
        listOf("الكل") + items.map { it.categoryAr }.distinct()

    override suspend fun toggleRestaurantOpenStatus(restaurantId: String, isOpen: Boolean) = Unit

    override suspend fun toggleMenuItemAvailability(
        restaurantId: String,
        itemId: String,
        isAvailable: Boolean
    ) = Unit

    override suspend fun addMenuItem(restaurantId: String, item: MenuItem) = Unit

    override suspend fun updateMenuItem(restaurantId: String, item: MenuItem) = Unit

    override suspend fun deleteMenuItem(restaurantId: String, itemId: String) = Unit

    override suspend fun updateRestaurantProfile(
        restaurantId: String,
        nameAr: String,
        descriptionAr: String,
        addressAr: String,
        phone: String,
        openingHours: String
    ) = Unit

    override suspend fun setDeliveryOnly(restaurantId: String, enabled: Boolean) = Unit

    override suspend fun submitComplaint(
        authorRole: String,
        subject: String,
        body: String,
        orderId: String?
    ): Boolean = true
}

class ScreenshotOrderRepository(
    /** Lets a screenshot show the page after the restaurant's request was accepted. */
    private val createOrderSucceeds: Boolean = false
) : OrderRepository {

    // The restaurant dashboard reads allOrders; without a few sample rows its
    // KPI cards render every counter as an Arabic zero.
    // No orders exist yet, so every order screen shows its empty state.
    override val allOrders: StateFlow<List<Order>> = MutableStateFlow(emptyList())

    override fun getCustomerOrders(customerId: String): List<Order> = emptyList()

    override fun getRestaurantOrders(restaurantId: String): List<Order> = emptyList()

    override fun getCaptainOrders(captainId: String): List<Order> = emptyList()

    override fun getAvailableOrdersForCaptains(): List<Order> = emptyList()

    override fun getOrderById(orderId: String): Order? = null

    override suspend fun advanceOrderStatus(orderId: String, newStatus: OrderStatus): Boolean = false

    override suspend fun assignCaptainToOrder(
        orderId: String,
        captainId: String,
        captainName: String,
        captainPhone: String
    ): Boolean = false

    override suspend fun cancelOrder(orderId: String, reason: String): Boolean = false

    override suspend fun rejectOrder(orderId: String, reason: String): Boolean = false

    override suspend fun createNewOrder(order: Order): String = ""

    override suspend fun createOrder(order: Order, orderPhotoBytes: ByteArray?): DrovaResult<String> =
        if (createOrderSucceeds) DrovaResult.Success("screenshot-order-1") else notAvailable()

    override suspend fun getOrder(orderId: String): DrovaResult<Order?> = notAvailable()

    override suspend fun fetchCustomerOrders(customerId: String): DrovaResult<List<Order>> = notAvailable()

    override suspend fun fetchRestaurantOrders(restaurantId: String): DrovaResult<List<Order>> = notAvailable()

    override suspend fun fetchCaptainOrders(captainId: String): DrovaResult<List<Order>> = notAvailable()

    override suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus): DrovaResult<Boolean> = notAvailable()

    override suspend fun confirmPickupWithProof(
        orderId: String,
        captainId: String,
        imageFile: File
    ): PickupProofConfirmation = TODO("not used by the screenshot harness")

    override suspend fun applyValidatedPickupProof(
        orderId: String,
        captainId: String,
        proof: PickupProof
    ): DrovaResult<Boolean> = notAvailable()

    override suspend fun assignCaptain(
        orderId: String,
        captainId: String,
        captainName: String,
        captainPhone: String
    ): DrovaResult<Boolean> = notAvailable()

    override suspend fun cancelOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean> = notAvailable()

    override suspend fun cancelRestaurantOrder(orderId: String, reason: String): DrovaResult<Boolean> = notAvailable()

    override suspend fun requestCaptainCancellation(
        orderId: String,
        captainId: String,
        reason: String
    ): DrovaResult<Boolean> = DrovaResult.Success(true)

    override suspend fun releaseOrderToPool(orderId: String, captainId: String): DrovaResult<Boolean> =
        DrovaResult.Success(true)

    override suspend fun attachDeliveryProof(
        orderId: String,
        captainId: String,
        photoBytes: ByteArray
    ): DrovaResult<String> = notAvailable()

    override suspend fun rejectOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean> = notAvailable()

    override suspend fun addTimelineEvent(orderId: String, event: OrderTimelineEvent): DrovaResult<Boolean> = notAvailable()

    override suspend fun updateCaptainCoordinates(
        orderId: String,
        latitude: Double,
        longitude: Double
    ): Boolean = true

    override suspend fun submitOrderRating(
        orderId: String,
        restaurantStars: Int,
        captainStars: Int,
        note: String
    ): Boolean = true

    private fun notAvailable(): DrovaResult<Nothing> = DrovaResult.Error(
        error = DrovaError.Domain.ValidationFailed("screenshot", "not available in the preview"),
        messageAr = "غير متاح في العرض",
        messageEn = "Not available in the preview"
    )
}

/** Quiet stand-in for the Firebase-backed auth repository. */
class ScreenshotAuthRepository(
    user: User? = null,
    private val isAdmin: Boolean = false
) : AuthRepository {
    private val role = MutableStateFlow(user?.role ?: UserRole.CUSTOMER)
    override val currentUser: StateFlow<User?> = MutableStateFlow(user)
    override val firebaseUid: StateFlow<String?> = MutableStateFlow(null)
    override val selectedRole: StateFlow<UserRole> = role

    override fun setSelectedRole(role: UserRole) {
        this.role.value = role
    }

    override suspend fun login(phoneOrEmail: String, pinOrPassword: String): AuthResult =
        AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun signInWithGoogle(activity: Activity): AuthResult =
        AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun hasAdminClaim(): Boolean = isAdmin

    override suspend fun registerCustomer(
        fullName: String,
        phone: String,
        city: String,
        district: String
    ): AuthResult = AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun registerRestaurant(
        businessName: String,
        managerName: String,
        phone: String,
        commercialRegister: String,
        address: String
    ): AuthResult = AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun registerCaptain(
        fullName: String,
        phone: String,
        nationalId: String,
        vehicleType: String,
        captainMode: CaptainMode
    ): AuthResult = AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun logout() = Unit

    override fun quickSwitchRole(role: UserRole) {
        this.role.value = role
    }
}

/** Gives viewModelScope a main dispatcher inside the JVM screenshot harness. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    // Standard, and the harness advances it explicitly before each capture: the screen's
    // own stateIn flows settle, and any failure belongs to the test that owns it instead
    // of leaking into the next render.
    val dispatcher: TestDispatcher = kotlinx.coroutines.test.StandardTestDispatcher()
) : TestWatcher() {
    private var previousHandler: Thread.UncaughtExceptionHandler? = null

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
        // A screen that was rendered in an earlier test can still have a coroutine in
        // flight when its dispatcher goes away. That failure belongs to the preview, not
        // to the next screen, so swallow it instead of failing an unrelated render.
        previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { _, _ -> }
    }

    override fun finished(description: Description) {
        Thread.setDefaultUncaughtExceptionHandler(previousHandler)
        Dispatchers.resetMain()
    }
}

/** Captain data for the dashboard renders, taken from the app's own sample set. */
class ScreenshotCaptainRepository : CaptainRepository {
    override val isOnline: MutableStateFlow<Boolean> = MutableStateFlow(true)
    override val captainMode = MutableStateFlow(CaptainMode.FREE_MODE)
    override val earnings: MutableStateFlow<CaptainEarnings> = MutableStateFlow(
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
    override val shiftData: MutableStateFlow<CaptainShiftData> = MutableStateFlow(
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
    override val justDelivered: MutableStateFlow<DeliveryTask?> = MutableStateFlow(null)
    override val availableTasks: MutableStateFlow<List<DeliveryTask>> = MutableStateFlow(emptyList())
    override val queuedTasks: MutableStateFlow<List<DeliveryTask>> = MutableStateFlow(emptyList())
    override val activeTask: MutableStateFlow<DeliveryTask?> = MutableStateFlow(null)
    override val completedTasks: MutableStateFlow<List<DeliveryTask>> = MutableStateFlow(emptyList())
    override val transactions: MutableStateFlow<List<CaptainTransaction>> = MutableStateFlow(emptyList())
    override val notifications: MutableStateFlow<List<CaptainNotification>> = MutableStateFlow(emptyList())

    override suspend fun toggleOnlineStatus(online: Boolean) {
        isOnline.value = online
    }

    override suspend fun setCaptainMode(mode: CaptainMode): Boolean {
        captainMode.value = mode
        return true
    }

    override suspend fun acceptTask(orderId: String): Boolean = true

    override val arrivalDistanceMeters: MutableStateFlow<Double?> = MutableStateFlow(null)
    override val arrivalConfirmed: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val cancellationRequest: MutableStateFlow<CaptainCancellationRequest?> =
        MutableStateFlow(null)

    override suspend fun confirmArrival(orderId: String): Boolean {
        arrivalConfirmed.value = true
        return true
    }

    override suspend fun requestCancellation(orderId: String, reason: String): Boolean {
        cancellationRequest.value = CaptainCancellationRequest(
            captainId = "cap_1",
            reason = reason,
            requestedAtMillis = 0L,
            status = CancellationRequestStatus.RELEASED
        )
        return true
    }

    override suspend fun updateTaskStatus(orderId: String, newStatus: OrderStatus): Boolean = true

    override suspend fun confirmPickup(orderId: String, imageFile: File): PickupProofConfirmation =
        TODO("not used by the screenshot harness")

    override suspend fun confirmDelivery(orderId: String, imageFile: File): DeliveryConfirmation =
        DeliveryConfirmation.Success

    override suspend fun rejectTask(orderId: String) = Unit

    override suspend fun acceptOnTheWayTask(orderId: String): Boolean = true
    override val alternatePayoutPhone: MutableStateFlow<String?> = MutableStateFlow(null)
    override suspend fun requestPayout(
        amountEgp: Double,
        method: PayoutMethod?,
        phone: String
    ): Boolean = true
    override suspend fun saveAlternatePayoutPhone(phone: String): Boolean = true

    override suspend fun markNotificationAsRead(id: String) = Unit

    override suspend fun clearAllNotifications() = Unit
}

/**
 * Sample admin data so the dashboard renders without Firebase.
 * The rows are fixture samples, not production records.
 */
class ScreenshotAdminRepository : AdminRepository {
    override val orders = MutableStateFlow<List<AdminRecord>>(emptyList())
    override val restaurants = MutableStateFlow<List<AdminRecord>>(emptyList())
    override val captains = MutableStateFlow<List<AdminRecord>>(emptyList())
    override val users = MutableStateFlow<List<AdminRecord>>(emptyList())
    override val assignmentRequests = MutableStateFlow<List<AdminRecord>>(emptyList())
    override val roleRequests = MutableStateFlow<List<AdminRecord>>(emptyList())
    override val lastError = MutableStateFlow<String?>(null)

    override fun startRealtime() = Unit

    override fun stopRealtime() = Unit

    override suspend fun pickupProofDownloadUrl(storagePath: String): DrovaResult<String> = notAvailable()

    override suspend fun approveAssignmentRequest(
        requestId: String,
        selectedCaptainIds: List<String>,
        adminUid: String
    ): DrovaResult<Unit> = notAvailable()

    override suspend fun rejectAssignmentRequest(
        requestId: String,
        reason: String,
        adminUid: String
    ): DrovaResult<Unit> = notAvailable()

    override suspend fun approveRoleRequest(requestId: String, adminUid: String): DrovaResult<Unit> = notAvailable()

    override suspend fun rejectRoleRequest(
        requestId: String,
        reason: String,
        adminUid: String
    ): DrovaResult<Unit> = notAvailable()

    override suspend fun completeDeliveredOrder(orderId: String): DrovaResult<Unit> = notAvailable()

    private fun notAvailable(): DrovaResult<Nothing> = DrovaResult.Error(
        error = DrovaError.Domain.ValidationFailed("screenshot", "not available in the preview"),
        messageAr = "غير متاح في العرض",
        messageEn = "Not available in the preview"
    )
}
