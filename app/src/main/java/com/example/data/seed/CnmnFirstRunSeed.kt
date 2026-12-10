package com.example.data.seed

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Writes the Cnmn factory menu into Firestore the first time the restaurant owner signs in.
 *
 * Why it exists: the menu has to reach Firestore without a service-account key sitting on a
 * machine. The owner's own session is the only credential that may write their document
 * (rules: `isRestaurant() && restaurantId == request.auth.uid`), so the app performs the one
 * write under that session.
 *
 * Runs once. If the document already exists nothing is touched, so the owner's later edits are
 * never overwritten. Any failure is swallowed: seeding must never block sign-in.
 */
object CnmnFirstRunSeed {

    private const val COLLECTION = "restaurants"

    /** Returns true when the document was created by this call. */
    suspend fun seedIfMissing(ownerUid: String): Boolean {
        if (ownerUid.isBlank()) return false
        return try {
            val reference = FirebaseFirestore.getInstance()
                .collection(COLLECTION)
                .document(ownerUid)
            if (reference.get().await().exists()) return false
            reference.set(document(ownerUid)).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun document(ownerUid: String): Map<String, Any> {
        val restaurant = CnmnFactorySeed.restaurant
        return mapOf(
            "ownerUid" to ownerUid,
            "nameAr" to restaurant.nameAr,
            "nameEn" to restaurant.nameEn,
            "categoryAr" to restaurant.categoryAr,
            "categoryEn" to restaurant.categoryEn,
            "rating" to restaurant.rating,
            "reviewCount" to restaurant.reviewCount,
            "deliveryTimeMin" to restaurant.deliveryTimeMin,
            "minOrderEgp" to restaurant.minOrderEgp,
            "deliveryFeeEgp" to restaurant.deliveryFeeEgp,
            "zoneFees" to restaurant.zoneFees,
            "isOpen" to restaurant.isOpen,
            "addressAr" to restaurant.addressAr,
            "phone" to restaurant.phone,
            "descriptionAr" to restaurant.descriptionAr,
            "openingHours" to restaurant.openingHours,
            "menu" to restaurant.menu.map { item ->
                mapOf(
                    "id" to item.id,
                    "nameAr" to item.nameAr,
                    "nameEn" to item.nameEn,
                    "descriptionAr" to item.descriptionAr,
                    "price" to item.price,
                    "category" to item.category,
                    "isAvailable" to item.isAvailable,
                    "preparationTimeMin" to item.preparationTimeMin
                )
            }
        )
    }
}
