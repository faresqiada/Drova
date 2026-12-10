package com.example.domain.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The steps the captain's card walks through, in the order the owner set on 10 Dec 2026:
 * the offer, then heading to the restaurant, then standing at it, then the arrival confirmed,
 * then the order in his hand, then delivered.
 */
enum class CaptainTripStage {
    OFFER,
    HEADING_TO_RESTAURANT,
    AT_RESTAURANT,
    ARRIVAL_CONFIRMED,
    ORDER_IN_HAND,
    DELIVERED
}

/** Where a captain's cancellation request stands. */
object CancellationRequestStatus {
    const val NONE = ""
    /** The captain asked to be taken off the order and management has not decided yet. */
    const val PENDING = "PENDING"
    /** The order went back to the pool, so another captain can take it. */
    const val RELEASED = "RELEASED"
    /** Management cancelled the order. */
    const val CANCELLED = "CANCELLED"
    /** Management refused the request and the captain keeps the order. */
    const val REJECTED = "REJECTED"
}

/** A captain's own request to be taken off an order, with the reason he gave. */
data class CaptainCancellationRequest(
    val captainId: String,
    val reason: String,
    val requestedAtMillis: Long,
    val status: String
) {
    val isPending: Boolean get() = status == CancellationRequestStatus.PENDING
}

object CaptainArrival {
    /**
     * The owner's rule: within about twenty metres of the restaurant counts as arrived, and the
     * card's field turns into «وصلت المطعم».
     */
    const val AT_RESTAURANT_METERS = 20.0

    fun isAtRestaurant(distanceMeters: Double?): Boolean =
        distanceMeters != null && distanceMeters <= AT_RESTAURANT_METERS

    /**
     * Straight-line metres between two points, or null when either end has no coordinates.
     * The card's arrival rule is measured with this, so a missing position never counts as arrival.
     */
    fun distanceMeters(fromLat: Double?, fromLng: Double?, toLat: Double?, toLng: Double?): Double? {
        if (fromLat == null || fromLng == null || toLat == null || toLng == null) return null
        val earthRadiusMeters = 6_371_000.0
        val deltaLat = Math.toRadians(toLat - fromLat)
        val deltaLng = Math.toRadians(toLng - fromLng)
        val a = sin(deltaLat / 2) * sin(deltaLat / 2) +
            cos(Math.toRadians(fromLat)) * cos(Math.toRadians(toLat)) *
            sin(deltaLng / 2) * sin(deltaLng / 2)
        return 2 * earthRadiusMeters * atan2(sqrt(a), sqrt(1 - a))
    }
}

object CaptainTripFlow {
    /**
     * Which step of the card the captain is on. [distanceToRestaurantMeters] is his live distance
     * to the restaurant, and [arrivalConfirmed] is whether he already pressed «وصلت المطعم».
     */
    fun stageFor(
        status: OrderStatus,
        distanceToRestaurantMeters: Double?,
        arrivalConfirmed: Boolean
    ): CaptainTripStage = when (status) {
        OrderStatus.DELIVERED, OrderStatus.COMPLETED -> CaptainTripStage.DELIVERED
        OrderStatus.PICKED_UP, OrderStatus.ON_THE_WAY -> CaptainTripStage.ORDER_IN_HAND
        OrderStatus.CAPTAIN_ASSIGNED -> when {
            arrivalConfirmed -> CaptainTripStage.ARRIVAL_CONFIRMED
            CaptainArrival.isAtRestaurant(distanceToRestaurantMeters) -> CaptainTripStage.AT_RESTAURANT
            else -> CaptainTripStage.HEADING_TO_RESTAURANT
        }
        else -> CaptainTripStage.OFFER
    }
}
