package com.example.core.config

/**
 * Approved DROVA support details supplied by the project owner.
 * No placeholder or inferred contact data is used here.
 */
object DrovaSupportConfig {
    const val organizationName = "DROVA"
    const val managerName = "M/fares"
    const val descriptionAr = "مؤسس DROVA — منصة توصيل وخدمات رقمية متكاملة"
    const val descriptionEn = "DROVA founder — integrated delivery and digital services platform"

    /** The one approved DROVA support line; every support channel is built from it. */
    const val supportPhone = "+201002429787"
    val whatsappUrl = "https://wa.me/" + supportPhone.filter { it.isDigit() }
    const val facebookUrl = "https://www.facebook.com/share/1cfeKsaK3M/"
    const val instagramUrl = "https://www.instagram.com/x.fares2026?igsi=enBnMGsxaG9xbnJo"
    const val tiktokUsername = "faressigmaa"
    const val tiktokUrl = "https://www.tiktok.com/@faressigmaa"
}
