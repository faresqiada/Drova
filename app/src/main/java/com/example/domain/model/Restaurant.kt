package com.example.domain.model

data class MenuItem(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val descriptionAr: String,
    val price: Double,
    val category: String,
    val isAvailable: Boolean = true,
    val preparationTimeMin: Int = 15,
    /** Local/content URI selected by the restaurant; remote upload is not assumed. */
    val imageUri: String? = null
)

data class Restaurant(
    val id: String,
    /** Firebase uid of the account that owns this restaurant; lets an account write its own record. */
    val ownerUid: String? = null,
    val nameAr: String,
    val nameEn: String,
    val categoryAr: String,
    val categoryEn: String,
    val rating: Double,
    val reviewCount: Int,
    val deliveryTimeMin: Int,
    val minOrderEgp: Double,
    val deliveryFeeEgp: Double,
    /** What this restaurant charges per zone of 6th of October; a zone it has not priced is null. */
    val zoneFees: Map<String, Double> = emptyMap(),
    val isOpen: Boolean = true,
    val addressAr: String,
    val imageUrl: String? = null,
    val phone: String = "+20 100 887 9922",
    val descriptionAr: String = "",
    val openingHours: String = "11:00 ص - 02:00 ص (يومياً)",
    val commissionRatePercent: Double = DrovaPayout.COMMISSION_RATE_PERCENT,
    val activeSubscriptionTier: String = "DROVA Pro Partner",
    val monthlySubscriptionEgp: Double = 450.0,
    val subscriptionRenewalDate: String = "15 سبتمبر 2026",
    val menu: List<MenuItem> = emptyList(),
    /** Restaurant asked DROVA for delivery only; saved so it survives tab changes and restarts. */
    val deliveryOnly: Boolean = false,
    /** Branch coordinates, filled once the owner supplies the location. Null means unknown. */
    val latitude: Double? = null,
    val longitude: Double? = null
)
