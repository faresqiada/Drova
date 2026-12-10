package com.example.data.repository

import com.example.domain.model.MenuItem
import com.example.domain.model.DrovaStoreSections
import com.example.domain.model.DrovaPayout
import com.example.domain.model.Restaurant
import com.example.domain.repository.RestaurantRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Firestore-backed restaurants.
 *
 * Document id == owner uid (one restaurant account owns one restaurant), and the field names
 * match the published security rules: ownerUid, nameAr, deliveryFeeEgp, menu[].
 * Reads are open to any signed-in user; writes go through the owner or an admin.
 */
class RestaurantRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : RestaurantRepository {

    private val _restaurants = MutableStateFlow<List<Restaurant>>(emptyList())
    override val restaurants: StateFlow<List<Restaurant>> = _restaurants.asStateFlow()

    private val registration: ListenerRegistration = firestore.collection(COLLECTION)
        .addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            _restaurants.value = snapshot?.documents.orEmpty().mapNotNull { it.toRestaurant() }
        }

    override fun getRestaurantById(id: String): Restaurant? =
        _restaurants.value.firstOrNull { it.id == id }

    /** The categories that actually exist: taken from the restaurants we have. */
    override fun getCategories(): List<String> {
        // The five main sections are always shown, even before a store of that kind exists,
        // then any other category a restaurant carries comes after them.
        val main = DrovaStoreSections.labels(isArabic = true)
        val extra = _restaurants.value
            .map { it.categoryAr.ifBlank { it.categoryEn } }
            .filter { it.isNotBlank() }
            .distinct()
            .filter { category -> !DrovaStoreSections.matches("غيرها", category) }
            .filter { category -> main.none { it == category } }
        return main + extra
    }

    override suspend fun toggleRestaurantOpenStatus(restaurantId: String, isOpen: Boolean) {
        updateDocument(restaurantId, mapOf("isOpen" to isOpen))
    }

    override suspend fun toggleMenuItemAvailability(restaurantId: String, itemId: String, isAvailable: Boolean) {
        updateMenu(restaurantId) { menu ->
            menu.map { if (it.id == itemId) it.copy(isAvailable = isAvailable) else it }
        }
    }

    override suspend fun addMenuItem(restaurantId: String, item: MenuItem) {
        updateMenu(restaurantId) { menu -> menu.filterNot { it.id == item.id } + item }
    }

    override suspend fun updateMenuItem(restaurantId: String, item: MenuItem) {
        updateMenu(restaurantId) { menu ->
            menu.map { if (it.id == item.id) item else it }
        }
    }

    override suspend fun deleteMenuItem(restaurantId: String, itemId: String) {
        updateMenu(restaurantId) { menu -> menu.filterNot { it.id == itemId } }
    }

    override suspend fun updateRestaurantProfile(
        restaurantId: String,
        nameAr: String,
        descriptionAr: String,
        addressAr: String,
        phone: String,
        openingHours: String
    ) {
        updateDocument(
            restaurantId,
            mapOf(
                "nameAr" to nameAr,
                "descriptionAr" to descriptionAr,
                "addressAr" to addressAr,
                "phone" to phone,
                "openingHours" to openingHours
            )
        )
    }

    override suspend fun setDeliveryOnly(restaurantId: String, enabled: Boolean) {
        updateDocument(restaurantId, mapOf("deliveryOnly" to enabled))
    }

    override suspend fun submitComplaint(
        authorRole: String,
        subject: String,
        body: String,
        orderId: String?
    ): Boolean = try {
        val uid = auth.currentUser?.uid ?: return false
        firestore.collection(COMPLAINTS).document().set(
            mapOf(
                "authorUid" to uid,
                "authorRole" to authorRole,
                "subject" to subject,
                "body" to body,
                "orderId" to orderId.orEmpty(),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        true
    } catch (_: Exception) {
        false
    }

    private suspend fun updateDocument(restaurantId: String, fields: Map<String, Any>) {
        firestore.collection(COLLECTION).document(restaurantId)
            .update(fields + mapOf("updatedAt" to FieldValue.serverTimestamp()))
            .await()
    }

    private suspend fun updateMenu(restaurantId: String, transform: (List<MenuItem>) -> List<MenuItem>) {
        val current = getRestaurantById(restaurantId)?.menu.orEmpty()
        val updated = transform(current)
        updateDocument(restaurantId, mapOf("menu" to updated.map { it.toMap() }))
    }

    private fun DocumentSnapshot.toRestaurant(): Restaurant? {
        val nameAr = getString("nameAr") ?: return null
        return Restaurant(
            id = id,
            nameAr = nameAr,
            nameEn = getString("nameEn").orEmpty(),
            categoryAr = getString("categoryAr").orEmpty(),
            categoryEn = getString("categoryEn").orEmpty(),
            rating = getDouble("rating") ?: 0.0,
            reviewCount = (getLong("reviewCount") ?: 0L).toInt(),
            deliveryTimeMin = (getLong("deliveryTimeMin") ?: 30L).toInt(),
            minOrderEgp = getDouble("minOrderEgp") ?: 0.0,
            deliveryFeeEgp = getDouble("deliveryFeeEgp") ?: 0.0,
            zoneFees = zoneFees(),
            isOpen = getBoolean("isOpen") ?: true,
            addressAr = getString("addressAr").orEmpty(),
            imageUrl = getString("imageUrl"),
            phone = getString("phone").orEmpty(),
            descriptionAr = getString("descriptionAr").orEmpty(),
            openingHours = getString("openingHours").orEmpty(),
            commissionRatePercent = getDouble("commissionRatePercent") ?: DrovaPayout.COMMISSION_RATE_PERCENT,
            activeSubscriptionTier = getString("activeSubscriptionTier").orEmpty(),
            monthlySubscriptionEgp = getDouble("monthlySubscriptionEgp") ?: 0.0,
            subscriptionRenewalDate = getString("subscriptionRenewalDate").orEmpty(),
            menu = menuItems(),
            deliveryOnly = getBoolean("deliveryOnly") ?: false,
            latitude = getDouble("latitude"),
            longitude = getDouble("longitude")
        )
    }

    /** The per-zone prices the shop saved, by zone name. An unpriced zone is simply absent. */
    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.zoneFees(): Map<String, Double> =
        (get("zoneFees") as? Map<*, *>)?.mapNotNull { (k, v) ->
            val zone = k as? String ?: return@mapNotNull null
            val fee = (v as? Number)?.toDouble() ?: return@mapNotNull null
            zone to fee
        }?.toMap().orEmpty()

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.menuItems(): List<MenuItem> =
        (get("menu") as? List<*>)?.mapNotNull { entry ->
            val map = entry as? Map<*, *> ?: return@mapNotNull null
            val itemId = map["id"] as? String ?: return@mapNotNull null
            MenuItem(
                id = itemId,
                nameAr = map["nameAr"] as? String ?: "",
                nameEn = map["nameEn"] as? String ?: "",
                descriptionAr = map["descriptionAr"] as? String ?: "",
                price = (map["price"] as? Number)?.toDouble() ?: 0.0,
                category = map["category"] as? String ?: "",
                isAvailable = map["isAvailable"] as? Boolean ?: true,
                preparationTimeMin = (map["preparationTimeMin"] as? Number)?.toInt() ?: 15,
                imageUri = map["imageUri"] as? String
            )
        }.orEmpty()

    private fun MenuItem.toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "nameAr" to nameAr,
        "nameEn" to nameEn,
        "descriptionAr" to descriptionAr,
        "price" to price,
        "category" to category,
        "isAvailable" to isAvailable,
        "preparationTimeMin" to preparationTimeMin,
        "imageUri" to imageUri
    )

    private companion object {
        const val COLLECTION = "restaurants"
        const val COMPLAINTS = "complaints"
    }
}
