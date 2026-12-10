package com.example

import com.example.domain.model.CaptainArrival
import com.example.domain.model.CaptainTripFlow
import com.example.domain.model.CaptainTripStage
import com.example.domain.model.OrderStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The owner's rule, pinned: the card's field turns into «وصلت المطعم» at about twenty metres from
 * the restaurant, and the distance is measured from the captain's own position.
 */
class CaptainWalkRulesTest {

    // The restaurant sits at the point the screenshot fixtures use for it.
    private val restaurantLat = 30.0130
    private val restaurantLng = 30.9720

    @Test
    fun `no position never counts as arrival`() {
        assertNull(CaptainArrival.distanceMeters(null, null, restaurantLat, restaurantLng))
        assertNull(CaptainArrival.distanceMeters(30.0130, 30.9720, null, null))
        assertEquals(
            CaptainTripStage.HEADING_TO_RESTAURANT,
            CaptainTripFlow.stageFor(OrderStatus.CAPTAIN_ASSIGNED, null, false)
        )
    }

    @Test
    fun `twenty metres is the line`() {
        // 0.00017 degrees of latitude is about 19 metres, inside the twenty.
        val atLine = CaptainArrival.distanceMeters(
            restaurantLat + 0.00017,
            restaurantLng,
            restaurantLat,
            restaurantLng
        )!!
        assertTrue("expected under twenty metres, was $atLine", atLine in 15.0..CaptainArrival.AT_RESTAURANT_METERS)
        assertEquals(CaptainTripStage.AT_RESTAURANT, CaptainTripFlow.stageFor(OrderStatus.CAPTAIN_ASSIGNED, atLine, false))

        val justOutside = CaptainArrival.distanceMeters(
            restaurantLat + 0.00025,
            restaurantLng,
            restaurantLat,
            restaurantLng
        )!!
        assertTrue("expected more than 20 m, was $justOutside", justOutside > CaptainArrival.AT_RESTAURANT_METERS)
        assertEquals(
            CaptainTripStage.HEADING_TO_RESTAURANT,
            CaptainTripFlow.stageFor(OrderStatus.CAPTAIN_ASSIGNED, justOutside, false)
        )
    }

    @Test
    fun `walking closer flips the stage at the twenty metre mark`() {
        // Coming down the street: 60 m, 25 m, 12 m from the restaurant door.
        val fixes = listOf(0.00054, 0.000225, 0.000108).map { delta ->
            CaptainArrival.distanceMeters(restaurantLat + delta, restaurantLng, restaurantLat, restaurantLng)!!
        }
        val stages = fixes.map { CaptainTripFlow.stageFor(OrderStatus.CAPTAIN_ASSIGNED, it, false) }
        assertEquals(
            listOf(
                CaptainTripStage.HEADING_TO_RESTAURANT,
                CaptainTripStage.HEADING_TO_RESTAURANT,
                CaptainTripStage.AT_RESTAURANT
            ),
            stages
        )
    }

    @Test
    fun `the rest of the walk follows the order state`() {
        val atRestaurant = CaptainTripFlow.stageFor(OrderStatus.CAPTAIN_ASSIGNED, 12.0, false)
        assertEquals(CaptainTripStage.AT_RESTAURANT, atRestaurant)
        assertEquals(
            CaptainTripStage.ARRIVAL_CONFIRMED,
            CaptainTripFlow.stageFor(OrderStatus.CAPTAIN_ASSIGNED, 12.0, true)
        )
        assertEquals(
            CaptainTripStage.ORDER_IN_HAND,
            CaptainTripFlow.stageFor(OrderStatus.PICKED_UP, 12.0, true)
        )
        assertEquals(
            CaptainTripStage.ORDER_IN_HAND,
            CaptainTripFlow.stageFor(OrderStatus.ON_THE_WAY, null, true)
        )
        assertEquals(
            CaptainTripStage.DELIVERED,
            CaptainTripFlow.stageFor(OrderStatus.DELIVERED, null, true)
        )
        assertEquals(
            CaptainTripStage.OFFER,
            CaptainTripFlow.stageFor(OrderStatus.READY_FOR_PICKUP, null, false)
        )
    }
}
