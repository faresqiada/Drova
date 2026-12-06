package com.example.presentation.customer.design

/** Sample content used by the customer screens until the live data is wired in. */

data class DrovaCategory(val name: String, val emoji: String, val count: String)

data class DrovaRestaurant(
    val name: String,
    val cuisine: String,
    val rating: String,
    val delivery: String,
    val minOrder: String,
    val emoji: String,
    val tags: List<String> = emptyList()
)

data class DrovaProduct(
    val name: String,
    val description: String,
    val price: String,
    val emoji: String
)

data class DrovaCartLine(val name: String, val note: String, val price: String, val qty: Int, val emoji: String)

object DrovaSample {
    val categories = listOf(
        DrovaCategory("خضار وفاكهة", "\uD83E\uDD66", "١٢٠ صنف"),
        DrovaCategory("لحوم ودواجن", "\uD83E\uDD69", "٦٤ صنف"),
        DrovaCategory("ألبان وأجبان", "\uD83E\uDDC0", "٤٨ صنف"),
        DrovaCategory("مخبوزات", "\uD83E\uDD50", "٣٦ صنف"),
        DrovaCategory("مشروبات", "\uD83E\uDDC3", "٢٨ صنف"),
        DrovaCategory("حلويات", "\uD83C\uDF70", "٢٢ صنف")
    )

    val restaurants = listOf(
        DrovaRestaurant("مطعم الشرقاوي", "مشاوي مصرية", "4.8", "٢٥-٣٥ د", "٥٠ ج.م", "\uD83C\uDF56", listOf("مشاوي", "أرز")),
        DrovaRestaurant("كشري التحرير", "كشري", "4.6", "٢٠-٣٠ د", "٣٥ ج.م", "\uD83C\uDF5B", listOf("كشري", "سريع")),
        DrovaRestaurant("فطاطري سموحة", "فطائر", "4.7", "٣٠-٤٠ د", "٤٠ ج.م", "\uD83E\uDD67", listOf("فطير", "جبنة")),
        DrovaRestaurant("بيتزا الإسكندرية", "بيتزا", "4.5", "٣٥-٤٥ د", "٦٠ ج.م", "\uD83C\uDF55", listOf("بيتزا", "إيطالي")),
        DrovaRestaurant("كافيه الرصيف", "قهوة وحلويات", "4.9", "١٥-٢٥ د", "٣٠ ج.م", "\u2615", listOf("قهوة", "حلويات"))
    )

    val products = listOf(
        DrovaProduct("شاورما فراخ سوري", "شاورما فراخ مع بطاطس وصوص تومية", "٩٥ ج.م", "\uD83E\uDD59"),
        DrovaProduct("كشري وسط", "أرز ومكرونة وعدس مع صوص الشطة", "٤٥ ج.م", "\uD83C\uDF5B"),
        DrovaProduct("بيتزا مارجريتا", "عجينة إيطالية وجبنة موزاريلا", "١٢٠ ج.م", "\uD83C\uDF55"),
        DrovaProduct("عصير مانجو طازة", "مانجو طبيعي بدون سكر", "٣٥ ج.م", "\uD83E\uDDC3")
    )

    val cart = listOf(
        DrovaCartLine("شاورما فراخ سوري", "بدون مخلل، صوص زيادة", "٩٥ ج.م", 2, "\uD83E\uDD59"),
        DrovaCartLine("عصير مانجو طازة", "ساقع", "٣٥ ج.م", 1, "\uD83E\uDDC3"),
        DrovaCartLine("بطاطس بالجبنة", "حجم وسط", "٤٥ ج.م", 1, "\uD83C\uDF5F")
    )

    const val subtotal = "٢٧٠ ج.م"
    const val delivery = "٢٠ ج.م"
    const val total = "٢٩٠ ج.م"
    const val address = "١٢ شارع فوزي معاذ، سموحة، الإسكندرية"
}
