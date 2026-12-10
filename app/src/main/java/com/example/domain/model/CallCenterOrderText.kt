package com.example.domain.model

/**
 * What a call-centre order sheet says, read off a photo of it.
 *
 * Everything here is a guess made from text, so the screen shows it in the form for the person to
 * correct before any order is created. Nothing is created from the parse alone.
 */
data class CallCenterOrderText(
    val customerName: String = "",
    val customerPhone: String = "",
    val address: String = "",
    val details: String = "",
    val rawText: String = ""
) {
    val isEmpty: Boolean
        get() = customerName.isBlank() && customerPhone.isBlank() && address.isBlank() && details.isBlank()

    companion object {
        private val PHONE = Regex("(?:\\+?20)?0?1[0-9]{9}")
        private val NAME_KEYS = listOf("الاسم", "اسم العميل", "اسم", "name", "customer")
        private val ADDRESS_KEYS = listOf("العنوان", "عنوان", "شارع", "عمارة", "address", "street")
        private val DETAILS_KEYS = listOf("الطلب", "الاوردر", "الأوردر", "المطلوب", "تفاصيل", "order", "items")

        /**
         * Pulls the four things a captain needs out of the recognised text. Lines that carry a
         * label are used for that label; anything left over becomes the order details, so nothing
         * the customer wrote is thrown away.
         */
        fun parse(text: String): CallCenterOrderText {
            val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
            var name = ""
            var phone = ""
            var address = ""
            val details = mutableListOf<String>()

            lines.forEach { line ->
                val lower = line.lowercase()
                val phoneMatch = PHONE.find(line.replace(" ", "").replace("-", ""))
                if (phone.isEmpty() && phoneMatch != null) {
                    phone = phoneMatch.value
                }
                when {
                    name.isEmpty() && NAME_KEYS.any { lower.contains(it) } ->
                        name = line.substringAfter(':').substringAfter('：').trim().ifBlank { line }
                    address.isEmpty() && ADDRESS_KEYS.any { lower.contains(it) } ->
                        address = line.substringAfter(':').substringAfter('：').trim().ifBlank { line }
                    DETAILS_KEYS.any { lower.contains(it) } ->
                        details += line.substringAfter(':').substringAfter('：').trim().ifBlank { line }
                    // A line that is only the phone number is not part of the order details.
                    phoneMatch != null && line.replace(" ", "").replace("-", "").length <= 14 -> Unit
                    else -> details += line
                }
            }
            return CallCenterOrderText(
                customerName = name,
                customerPhone = phone,
                address = address,
                details = details.joinToString(" · "),
                rawText = text.trim()
            )
        }
    }
}
