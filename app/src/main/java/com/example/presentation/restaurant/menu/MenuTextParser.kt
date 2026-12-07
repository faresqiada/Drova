package com.example.presentation.restaurant.menu

/** One menu line the owner typed or pasted, ready to become a menu item. */
data class ParsedMenuItem(
    val name: String,
    val price: Double,
    val category: String
)

/**
 * Reads a whole menu from plain text so the owner does not type 106 items one by one.
 *
 * Accepted shapes, one item per line:
 *   كلاسيك رول ٤ قطع | 420 | CNMN BOX TO GO 4 PCS
 *   كلاسيك رول ٤ قطع, 420
 *   كلاسيك رول ٤ قطع 420
 * The category is optional; the caller supplies a default for lines that leave it out.
 */
object MenuTextParser {

    fun parse(text: String, defaultCategory: String): List<ParsedMenuItem> =
        text.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapNotNull { parseLine(it, defaultCategory) }
            .toList()

    private fun parseLine(line: String, defaultCategory: String): ParsedMenuItem? {
        val cells = line.split('|', ',', '\t', ';')
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (cells.size >= 2) {
            val price = priceOf(cells[1]) ?: priceOf(cells.last())
            val name = cells.first()
            if (price != null && name.isNotBlank()) {
                val category = cells.getOrNull(2)?.takeIf { it.isNotBlank() } ?: defaultCategory
                return ParsedMenuItem(name, price, category)
            }
        }

        // Fallback: the price is the last number in the line.
        val match = Regex("""^(.*?)[\s:=-]+(\d+(?:[.,]\d{1,2})?)\s*$""").find(line) ?: return null
        val name = match.groupValues[1].trim()
        val price = priceOf(match.groupValues[2]) ?: return null
        if (name.isBlank()) return null
        return ParsedMenuItem(name, price, defaultCategory)
    }

    private fun priceOf(raw: String): Double? {
        val cleaned = raw
            .replace("ج.م", "")
            .replace("جنيه", "")
            .replace("EGP", "", ignoreCase = true)
            .replace(" ", "")
            .replace(",", ".")
            .trim()
        return cleaned.toDoubleOrNull()?.takeIf { it > 0 }
    }
}
