package com.example

import com.example.domain.model.CallCenterOrderText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** A photo of an order sheet has to come back as the four things a captain actually needs. */
class CallCenterOrderTextTest {

    @Test
    fun readsNamePhoneAddressAndDetails() {
        val text = """
            الاسم: أحمد سيد
            رقم الموبايل 01012345678
            العنوان: 6 أكتوبر - الحصري - عمارة 12 الدور 3
            الطلب: 2 برجر + بطاطس
        """.trimIndent()

        val parsed = CallCenterOrderText.parse(text)

        assertEquals("أحمد سيد", parsed.customerName)
        assertEquals("01012345678", parsed.customerPhone)
        assertTrue(parsed.address.contains("الحصري"))
        assertTrue(parsed.details.contains("برجر"))
    }

    @Test
    fun keepsUnlabelledLinesAsOrderDetails() {
        val parsed = CallCenterOrderText.parse("كشري كبير\n2 عصير\nاتصل قبل الوصول")

        assertEquals("", parsed.customerName)
        assertTrue(parsed.details.contains("كشري"))
        assertTrue(parsed.details.contains("اتصل قبل الوصول"))
    }

    @Test
    fun emptyTextReadsAsEmpty() {
        assertTrue(CallCenterOrderText.parse("   ").isEmpty)
    }
}
