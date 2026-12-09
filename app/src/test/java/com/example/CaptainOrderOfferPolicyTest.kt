package com.example

import com.example.domain.model.DeliveryTask
import com.example.presentation.captain.CaptainOrderOfferPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CaptainOrderOfferPolicyTest {
    @Test
    fun `a restaurant on the active leg is offered without replacing the active task`() {
        val active = task("active", restLat = 29.9700, restLng = 30.9400, dropLat = 29.9800, dropLng = 30.9400)
        val nearby = task("nearby", restLat = 29.9750, restLng = 30.9404)

        val offer = CaptainOrderOfferPolicy.findOrderInYourWay(active, listOf(active, nearby))

        assertEquals("nearby", offer?.task?.orderId)
        assertEquals("active", active.orderId)
        assertTrue(offer!!.detourDistanceKm <= 2.0)
        assertTrue(offer.extraTimeMin >= offer.pickupMinutes)
    }

    @Test
    fun `a restaurant far off the route is not offered`() {
        val active = task("active", restLat = 29.9700, restLng = 30.9400, dropLat = 29.9800, dropLng = 30.9400)
        val far = task("far", restLat = 30.0500, restLng = 31.0000)

        assertNull(CaptainOrderOfferPolicy.findOrderInYourWay(active, listOf(far)))
    }

    @Test
    fun `no active task means no order in your way notification`() {
        assertNull(CaptainOrderOfferPolicy.findOrderInYourWay(null, listOf(task("nearby"))))
    }

    @Test
    fun `an order without coordinates cannot be placed on the route`() {
        val active = task("active", restLat = 29.9700, restLng = 30.9400, dropLat = 29.9800, dropLng = 30.9400)
        val unknownPlace = task("unknown")

        assertNull(CaptainOrderOfferPolicy.findOrderInYourWay(active, listOf(unknownPlace)))
    }

    private fun task(
        id: String,
        restLat: Double? = null,
        restLng: Double? = null,
        dropLat: Double? = null,
        dropLng: Double? = null
    ) = DeliveryTask(
        orderId = id,
        orderNumber = "DRV-$id",
        restaurantNameAr = "مطعم",
        restaurantAddressAr = "عنوان المطعم",
        customerName = "عميل",
        customerAddressAr = "عنوان العميل",
        pickupDistanceKm = 1.0,
        dropoffDistanceKm = 1.0,
        itemsSummary = "طلب",
        estimatedEarningsEgp = 25.0,
        estimatedTimeMin = 10,
        restaurantLatitude = restLat,
        restaurantLongitude = restLng,
        dropoffLatitude = dropLat,
        dropoffLongitude = dropLng
    )
}
