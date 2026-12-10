package com.example.core.config

import com.example.BuildConfig

/**
 * The owner's support channels. The values come from BuildConfig, fed by the untracked .env file
 * locally and by repository secrets in CI, so no personal contact data lives in the source tree.
 * When a value is missing the app shows "قنوات التواصل غير متاحة" instead of a dead or wrong channel.
 */
object DrovaSupportConfig {
    const val organizationName = "DROVA"
    const val managerName = "M/fares"
    const val descriptionAr = "مؤسس DROVA — منصة توصيل وخدمات رقمية متكاملة"
    const val descriptionEn = "DROVA founder — integrated delivery and digital services platform"

    private fun configured(raw: String): String? = raw.trim().takeIf { it.isNotBlank() }

    /** The one approved DROVA support line; every phone channel is built from it. */
    val supportPhone: String? = configured(BuildConfig.DROVA_SUPPORT_PHONE)
    val whatsappUrl: String? = supportPhone?.let { "https://wa.me/" + it.filter { character -> character.isDigit() } }
    val facebookUrl: String? = configured(BuildConfig.DROVA_FACEBOOK_URL)
    val instagramUrl: String? = configured(BuildConfig.DROVA_INSTAGRAM_URL)
    val tiktokUsername: String? = configured(BuildConfig.DROVA_TIKTOK_USERNAME)
    val tiktokUrl: String? = tiktokUsername?.let { "https://www.tiktok.com/@$it" }

    /** True when at least one channel can actually be opened. */
    val hasChannels: Boolean
        get() = supportPhone != null || facebookUrl != null || instagramUrl != null || tiktokUsername != null
}
