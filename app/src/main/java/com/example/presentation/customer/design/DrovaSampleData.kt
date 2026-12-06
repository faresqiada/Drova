package com.example.presentation.customer.design

import com.example.R

/** Sample content used by the customer screens until the live data is wired in. */

data class DrovaCategory(val name: String, val photo: Int, val count: String)

data class DrovaRestaurant(
    val name: String,
    val cuisine: String,
    val rating: String,
    val delivery: String,
    val minOrder: String,
    val photo: Int,
    val tags: List<String> = emptyList()
)

data class DrovaProduct(
    val name: String,
    val description: String,
    val price: String,
    val photo: Int
)

data class DrovaCartLine(val name: String, val note: String, val price: String, val qty: Int, val photo: Int)

object DrovaSample {
    val categories = listOf(
        DrovaCategory("خضار وفاكهة", R.drawable.photo_veg, "١٢٠ صنف"),
        DrovaCategory("لحوم ودواجن", R.drawable.photo_meat, "٦٤ صنف"),
        DrovaCategory("ألبان وأجبان", R.drawable.photo_dairy, "٤٨ صنف"),
        DrovaCategory("مخبوزات", R.drawable.photo_bakery, "٣٦ صنف"),
        DrovaCategory("مشروبات", R.drawable.photo_drink, "٢٨ صنف"),
        DrovaCategory("فاكهة طازة", R.drawable.photo_apples, "٢٢ صنف")
    )

    val restaurants = listOf(
        DrovaRestaurant("مطعم الشرقاوي", "مشاوي مصرية", "4.8", "٢٥-٣٥ د", "٥٠ ج.م", R.drawable.photo_dish1, listOf("مشاوي", "أرز")),
        DrovaRestaurant("كشري التحرير", "كشري", "4.6", "٢٠-٣٠ د", "٣٥ ج.م", R.drawable.photo_dish2, listOf("كشري", "سريع")),
        DrovaRestaurant("كافيه الرصيف", "قهوة وحلويات", "4.9", "١٥-٢٥ د", "٣٠ ج.م", R.drawable.photo_interior, listOf("قهوة", "حلويات")),
        DrovaRestaurant("مشويات النيل", "مشاوي", "4.5", "٣٥-٤٥ د", "٦٠ ج.م", R.drawable.photo_meat, listOf("لحوم", "مشاوي")),
        DrovaRestaurant("فطاطري سموحة", "فطائر", "4.7", "٣٠-٤٠ د", "٤٠ ج.م", R.drawable.photo_bakery, listOf("فطير", "جبنة"))
    )

    val products = listOf(
        DrovaProduct("شاورما فراخ سوري", "شاورما فراخ مع بطاطس وصوص تومية", "٩٥ ج.م", R.drawable.photo_dish1),
        DrovaProduct("كشري وسط", "أرز ومكرونة وعدس مع صوص الشطة", "٤٥ ج.م", R.drawable.photo_dish2),
        DrovaProduct("أفوكادو طازة", "أفوكادو مستورد، الحبة", "١٢ ج.م", R.drawable.photo_avocado),
        DrovaProduct("عصير مانجو طازة", "مانجو طبيعي بدون سكر", "٣٥ ج.م", R.drawable.photo_drink)
    )

    val cart = listOf(
        DrovaCartLine("شاورما فراخ سوري", "بدون مخلل، صوص زيادة", "٩٥ ج.م", 2, R.drawable.photo_dish1),
        DrovaCartLine("عصير مانجو طازة", "ساقع", "٣٥ ج.م", 1, R.drawable.photo_drink),
        DrovaCartLine("أفوكادو طازة", "الحبة", "١٢ ج.م", 1, R.drawable.photo_avocado)
    )

    const val subtotal = "٢٧٠ ج.م"
    const val delivery = "٢٠ ج.م"
    const val total = "٢٩٠ ج.م"
    const val address = "١٢ شارع الجمهورية، سموحة، الإسكندرية"
}
