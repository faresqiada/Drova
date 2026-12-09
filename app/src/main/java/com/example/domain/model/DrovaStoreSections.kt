package com.example.domain.model

/**
 * The main sections a customer browses DROVA by: supermarkets, restaurants, cafés,
 * pharmacies and everything else. The label is what the app shows; [keywords] are how a
 * restaurant's own category text is matched against the section.
 */
data class StoreSection(
    val id: String,
    val labelAr: String,
    val labelEn: String,
    val keywords: List<String>
)

object DrovaStoreSections {
    const val ALL_LABEL = "الكل"

    val sections: List<StoreSection> = listOf(
        StoreSection(
            id = "restaurants",
            labelAr = "مطاعم",
            labelEn = "Restaurants",
            keywords = listOf("مطعم", "مطاعم", "restaurant", "food", "بيتزا", "برجر", "مشويات", "فرايد", "سوري", "كشري")
        ),
        StoreSection(
            id = "supermarket",
            labelAr = "سوبر ماركت",
            labelEn = "Supermarket",
            keywords = listOf("سوبر", "ماركت", "بقالة", "supermarket", "grocery", "هايبر")
        ),
        StoreSection(
            id = "cafe",
            labelAr = "كافيهات",
            labelEn = "Cafés",
            keywords = listOf("كافيه", "كوفي", "قهوة", "cafe", "coffee", "قعدة")
        ),
        StoreSection(
            id = "pharmacy",
            labelAr = "صيدليات",
            labelEn = "Pharmacies",
            keywords = listOf("صيدلية", "صيدليات", "pharmacy", "أدوية", "ادوية")
        ),
        StoreSection(
            id = "other",
            labelAr = "غيرها",
            labelEn = "More",
            keywords = emptyList()
        )
    )

    /** The chip labels, in order, starting with the "everything" chip. */
    fun labels(isArabic: Boolean): List<String> =
        listOf(ALL_LABEL) + sections.map { if (isArabic) it.labelAr else it.labelEn }

    /**
     * True when [categoryText] belongs to the section called [label].
     * "غيرها" catches whatever the four named sections do not.
     */
    fun matches(label: String, categoryText: String): Boolean {
        if (label == ALL_LABEL) return true
        val section = sections.firstOrNull { it.labelAr == label || it.labelEn == label }
            // A category that only exists in the data is matched by its own text.
            ?: return categoryText.contains(label, ignoreCase = true)
        val text = categoryText.lowercase()
        if (section.id == "other") {
            val named = sections.filter { it.id != "other" }
            return named.none { candidate -> candidate.keywords.any { text.contains(it.lowercase()) } }
        }
        return section.keywords.any { text.contains(it.lowercase()) }
    }
}
