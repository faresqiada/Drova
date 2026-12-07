package com.example

import android.app.Activity
import com.example.core.result.DrovaError
import com.example.core.result.DrovaResult
import com.example.data.mock.DrovaMockData
import com.example.domain.model.CaptainMode
import com.example.domain.model.MenuItem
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
 * One order, one story. The customer home banner, the cart and the tracking screen
 * all describe these same three lines, with one code and one total.
 */
val screenshotStoryRestaurant: Restaurant = DrovaMockData.sampleRestaurants.first()

val screenshotStoryLines: List<OrderItem> = screenshotStoryRestaurant.menu.take(3)
    .mapIndexed { index, item ->
        OrderItem(
            id = "i${index + 1}",
            nameAr = item.nameAr,
            nameEn = item.nameEn,
            quantity = index + 1,
            unitPriceEgp = item.price
        )
    }

val screenshotStorySubtotal: Double = screenshotStoryLines.sumOf { it.totalEgp }

/** The address the checkout screen shows, so the receipt names the same door. */
val screenshotStoryAddress: SavedAddress = DrovaMockData.sampleAddresses.first()

val screenshotStoryOrder: Order = DrovaMockData.sampleOrders.first().copy(
    deliveryAddressAr = "${screenshotStoryAddress.detailedAddressAr} — ${screenshotStoryAddress.districtAr}",
    items = screenshotStoryLines,
    subtotalEgp = screenshotStorySubtotal,
    deliveryFeeEgp = screenshotStoryRestaurant.deliveryFeeEgp,
    platformFeeEgp = 0.0,
    discountEgp = 0.0,
    totalEgp = screenshotStorySubtotal + screenshotStoryRestaurant.deliveryFeeEgp + 5.0,
    restaurantId = screenshotStoryRestaurant.id,
    restaurantNameAr = screenshotStoryRestaurant.nameAr,
    restaurantAddressAr = screenshotStoryRestaurant.addressAr,
    restaurantPhone = screenshotStoryRestaurant.phone
)

class ScreenshotRestaurantRepository(
    private val items: List<Restaurant> = DrovaMockData.sampleRestaurants.map { restaurant ->
        // The sample data points at remote photos. The harness runs with no network,
        // so it asks for the local placeholder instead of letting Coil throw off-screen.
        restaurant.copy(
            imageUrl = null,
            menu = restaurant.menu.map { it.copy(imageUri = null) }
        )
    }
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
}

class ScreenshotOrderRepository : OrderRepository {

    // The restaurant dashboard reads allOrders; without a few sample rows its
    // KPI cards render every counter as an Arabic zero.
    override val allOrders: StateFlow<List<Order>> = MutableStateFlow(
        listOf(screenshotStoryOrder) + DrovaMockData.sampleOrders.drop(1)
    )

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

    override suspend fun createOrder(order: Order): DrovaResult<String> = notAvailable()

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

    override suspend fun rejectOrderWithResult(orderId: String, reason: String): DrovaResult<Boolean> = notAvailable()

    override suspend fun addTimelineEvent(orderId: String, event: OrderTimelineEvent): DrovaResult<Boolean> = notAvailable()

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
    override val earnings: MutableStateFlow<CaptainEarnings> = MutableStateFlow(DrovaMockData.defaultEarnings)
    override val shiftData: MutableStateFlow<CaptainShiftData> = MutableStateFlow(DrovaMockData.defaultShiftData)
    override val availableTasks: MutableStateFlow<List<DeliveryTask>> =
        MutableStateFlow(DrovaMockData.sampleDeliveryTasks)
    override val activeTask: MutableStateFlow<DeliveryTask?> = MutableStateFlow(null)
    override val completedTasks: MutableStateFlow<List<DeliveryTask>> =
        MutableStateFlow(DrovaMockData.sampleCompletedTasks)
    override val transactions: MutableStateFlow<List<CaptainTransaction>> =
        MutableStateFlow(DrovaMockData.sampleTransactions)
    override val notifications: MutableStateFlow<List<CaptainNotification>> =
        MutableStateFlow(DrovaMockData.sampleCaptainNotifications)

    override suspend fun toggleOnlineStatus(online: Boolean) {
        isOnline.value = online
    }

    override suspend fun setCaptainMode(mode: CaptainMode): Boolean {
        captainMode.value = mode
        return true
    }

    override suspend fun acceptTask(orderId: String): Boolean = true

    override suspend fun updateTaskStatus(orderId: String, newStatus: OrderStatus): Boolean = true

    override suspend fun confirmPickup(orderId: String, imageFile: File): PickupProofConfirmation =
        TODO("not used by the screenshot harness")

    override suspend fun rejectTask(orderId: String) = Unit

    override suspend fun requestPayout(amountEgp: Double): Boolean = true

    override suspend fun markNotificationAsRead(id: String) = Unit

    override suspend fun clearAllNotifications() = Unit
}

/**
 * Sample admin data so the dashboard renders without Firebase.
 * The rows are fixture samples, not production records.
 */
class ScreenshotAdminRepository : AdminRepository {
    override val orders = MutableStateFlow(
        listOf("DELIVERED", "DELIVERED", "COMPLETED", "PREPARING", "ON_THE_WAY", "CANCELLED")
            .mapIndexed { index, status ->
                AdminRecord("order-$index", mapOf("status" to status, "code" to "DRV-90${10 + index}"))
            }
    )
    override val restaurants = MutableStateFlow(
        listOf("أبو رامي", "بيتزا مريوطية", "كافيه سموحة", "مشويات سيدي بشر")
            .mapIndexed { index, name -> AdminRecord("restaurant-$index", mapOf("name" to name)) }
    )
    override val captains = MutableStateFlow(
        listOf("محمد ع.", "أحمد س.", "كريم ف.")
            .mapIndexed { index, name -> AdminRecord("captain-$index", mapOf("name" to name)) }
    )
    override val users = MutableStateFlow(
        (1..12).map { AdminRecord("user-$it", mapOf("name" to "مستخدم $it")) }
    )
    override val assignmentRequests = MutableStateFlow(
        listOf(
            AdminRecord("assignment-1", mapOf("status" to "PENDING")),
            AdminRecord("assignment-2", mapOf("status" to "APPROVED"))
        )
    )
    override val roleRequests = MutableStateFlow(
        listOf(
            AdminRecord("role-1", mapOf("status" to "PENDING")),
            AdminRecord("role-2", mapOf("status" to "PENDING")),
            AdminRecord("role-3", mapOf("status" to "APPROVED"))
        )
    )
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

    private fun notAvailable(): DrovaResult<Nothing> = DrovaResult.Error(
        error = DrovaError.Domain.ValidationFailed("screenshot", "not available in the preview"),
        messageAr = "غير متاح في العرض",
        messageEn = "Not available in the preview"
    )
}
