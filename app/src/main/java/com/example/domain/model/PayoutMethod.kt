package com.example.domain.model

enum class PayoutMethod(val id: String, val labelAr: String, val labelEn: String) {
    VODAFONE_CASH("vodafone_cash", "فودافون كاش", "Vodafone Cash"),
    ETISALAT_CASH("etisalat_cash", "اتصالات كاش", "Etisalat Cash"),
    INSTAPAY("instapay", "إنستاباي", "InstaPay");

    companion object {
        fun fromId(id: String?): PayoutMethod? = entries.firstOrNull { it.id == id }
    }
}
