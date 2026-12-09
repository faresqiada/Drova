package com.example.presentation.captain

import com.example.domain.model.DeliveryTask
import com.example.domain.model.OrderStatus
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * An order that can be collected without leaving the captain's current route.
 * Every estimate here is derived from the two orders' coordinates, not invented.
 */
data class InYourWayOffer(
    val task: DeliveryTask,
    val detourDistanceKm: Double,
    val extraTimeMin: Int,
    val pickupMinutes: Int,
    val pickupDistanceKm: Double
)

object CaptainOrderOfferPolicy {
    /** How far off the current route a restaurant may be and still count as "on the way". */
    private const val MAX_DETOUR_KM = 2.0

    /** Average city speed used to turn distance into minutes. */
    private const val CITY_SPEED_KM_PER_HOUR = 22.0

    /** Hand-over time at the second restaurant. */
    private const val PICKUP_MINUTES = 5

    private const val EARTH_RADIUS_KM = 6371.0

    /**
     * Returns the closest order whose restaurant sits on the captain's current trip, or null.
     *
     * The trip is the leg from the active order's restaurant to its customer. Before the food is
     * collected the captain is still heading to the first restaurant, so in that phase a second
     * restaurant only counts when it is close to the first one.
     *
     * No navigation, cancellation, or active-task mutation happens here.
     */
    fun findOrderInYourWay(
        activeTask: DeliveryTask?,
        availableTasks: List<DeliveryTask>
    ): InYourWayOffer? {
        if (activeTask == null) return null
        val start = activeTask.restaurantPoint() ?: return null
        val end = activeTask.dropoffPoint()

        val candidates = availableTasks.filter { it.orderId != activeTask.orderId }
        if (candidates.isEmpty()) return null

        return candidates.mapNotNull { candidate ->
            val point = candidate.restaurantPoint() ?: return@mapNotNull null
            val offRouteKm = if (end != null) {
                distanceToSegmentKm(point, start, end)
            } else {
                if (activeTask.status != OrderStatus.CAPTAIN_ASSIGNED) return@mapNotNull null
                distanceKm(start, point)
            }
            if (offRouteKm > MAX_DETOUR_KM) return@mapNotNull null

            val extraMin = ((offRouteKm * 2.0 / CITY_SPEED_KM_PER_HOUR) * 60.0).roundToInt() + PICKUP_MINUTES
            InYourWayOffer(
                task = candidate,
                detourDistanceKm = offRouteKm,
                extraTimeMin = extraMin,
                pickupMinutes = PICKUP_MINUTES,
                pickupDistanceKm = distanceKm(start, point)
            )
        }.minByOrNull { it.extraTimeMin }
    }

    private fun DeliveryTask.restaurantPoint(): GeoPoint? {
        val lat = restaurantLatitude ?: return null
        val lng = restaurantLongitude ?: return null
        return GeoPoint(lat, lng)
    }

    private fun DeliveryTask.dropoffPoint(): GeoPoint? {
        val lat = dropoffLatitude ?: return null
        val lng = dropoffLongitude ?: return null
        return GeoPoint(lat, lng)
    }

    private data class GeoPoint(val lat: Double, val lng: Double)

    private fun distanceKm(a: GeoPoint, b: GeoPoint): Double {
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLng = Math.toRadians(b.lng - a.lng)
        val lat1 = Math.toRadians(a.lat)
        val lat2 = Math.toRadians(b.lat)
        val h = sin(dLat / 2) * sin(dLat / 2) + cos(lat1) * cos(lat2) * sin(dLng / 2) * sin(dLng / 2)
        return 2 * EARTH_RADIUS_KM * atan2(sqrt(h), sqrt(1 - h))
    }

    /** Shortest distance from [point] to the segment a-b, in kilometres. */
    private fun distanceToSegmentKm(point: GeoPoint, a: GeoPoint, b: GeoPoint): Double {
        // Project on a local flat plane; a delivery leg is short enough for that to hold.
        val scaleX = cos(Math.toRadians((a.lat + b.lat) / 2.0)) * 111.32
        val scaleY = 110.57
        val px = (point.lng - a.lng) * scaleX
        val py = (point.lat - a.lat) * scaleY
        val bx = (b.lng - a.lng) * scaleX
        val by = (b.lat - a.lat) * scaleY
        val lengthSquared = bx * bx + by * by
        if (lengthSquared == 0.0) return sqrt(px * px + py * py)
        val t = ((px * bx + py * by) / lengthSquared).coerceIn(0.0, 1.0)
        val dx = px - t * bx
        val dy = py - t * by
        return sqrt(dx * dx + dy * dy)
    }
}
