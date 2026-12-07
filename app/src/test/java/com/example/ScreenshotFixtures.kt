package com.example

import android.app.Activity
import com.example.core.result.DrovaError
import com.example.core.result.DrovaResult
import com.example.data.mock.DrovaMockData
import com.example.domain.model.CaptainMode
import com.example.domain.model.MenuItem
import com.example.domain.model.Order
import com.example.domain.model.OrderStatus
import com.example.domain.model.OrderTimelineEvent
import com.example.domain.model.PickupProof
import com.example.domain.model.PickupProofConfirmation
import com.example.domain.model.Restaurant
import com.example.domain.model.User
import com.example.domain.model.UserRole
import com.example.domain.repository.AuthRepository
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
class ScreenshotAuthRepository : AuthRepository {
    private val role = MutableStateFlow(UserRole.CUSTOMER)
    override val currentUser: StateFlow<User?> = MutableStateFlow(null)
    override val firebaseUid: StateFlow<String?> = MutableStateFlow(null)
    override val selectedRole: StateFlow<UserRole> = role

    override fun setSelectedRole(role: UserRole) {
        this.role.value = role
    }

    override suspend fun login(phoneOrEmail: String, pinOrPassword: String): AuthResult =
        AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun signInWithGoogle(activity: Activity): AuthResult =
        AuthResult.Error("غير متاح في العرض", "Not available in the preview")

    override suspend fun hasAdminClaim(): Boolean = false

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
    // A standard dispatcher never runs queued work on its own, so a screen that leaves a
    // coroutine in flight cannot throw into the next screen's test.
    private val dispatcher: TestDispatcher = kotlinx.coroutines.test.StandardTestDispatcher()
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
