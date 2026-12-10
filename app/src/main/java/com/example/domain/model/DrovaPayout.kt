package com.example.domain.model

/**
 * The one place that decides what a restaurant is paid.
 *
 * [COMMISSION_RATE_PERCENT] is the platform's cut of an order's subtotal. The owner has decided
 * there is no commission for now, so it is 0 and the restaurant's net equals the gross; raising
 * this single value turns the cut back on for the order model, the restaurant balance and the
 * finance breakdown at the same time.
 *
 * [SETTLED_STATUSES] is the one definition of an order that counts as money earned, so every
 * figure on a financial screen is computed over the same orders.
 */
object DrovaPayout {
    /** Platform commission on an order subtotal, in percent. */
    const val COMMISSION_RATE_PERCENT: Double = 0.0

    /** Orders whose money the restaurant has actually earned. */
    val SETTLED_STATUSES: Set<OrderStatus> = setOf(OrderStatus.DELIVERED, OrderStatus.COMPLETED)

    /** True when this order belongs in the sales figures. */
    fun isSettled(order: Order): Boolean = order.status in SETTLED_STATUSES

    /** What the restaurant keeps from an order subtotal at the current rate. */
    fun restaurantPayoutEgp(subtotalEgp: Double): Double =
        payoutEgpAt(COMMISSION_RATE_PERCENT, subtotalEgp)

    /** The same arithmetic at any rate, so the cut can be reasoned about and tested. */
    fun payoutEgpAt(ratePercent: Double, subtotalEgp: Double): Double =
        (subtotalEgp * (1.0 - ratePercent / 100.0)).coerceAtLeast(0.0)

    /** The platform's cut of an order subtotal at the current rate. */
    fun commissionEgp(subtotalEgp: Double): Double =
        (subtotalEgp - restaurantPayoutEgp(subtotalEgp)).coerceAtLeast(0.0)

    /** True while the platform takes a cut, so screens can word the deduction honestly. */
    val takesCommission: Boolean get() = COMMISSION_RATE_PERCENT > 0.0

    /** The captain's share of a delivery fee: eighty-five percent, never under twenty-five. */
    const val CAPTAIN_SHARE_OF_DELIVERY_FEE: Double = 0.85
    const val CAPTAIN_MINIMUM_EGP: Double = 25.0

    /** Every delivery carries this on top of the share, so a short trip is still worth taking. */
    const val CAPTAIN_TRIP_BONUS_EGP: Double = 7.5

    /**
     * What the captain is paid for one delivery: his share of the delivery fee, floored at the
     * minimum, plus the trip bonus. The order model and the trip the captain is offered both read
     * this, so the number he sees cannot disagree with the number he is paid.
     */
    fun captainEarningsEgp(deliveryFeeEgp: Double): Double =
        (deliveryFeeEgp * CAPTAIN_SHARE_OF_DELIVERY_FEE).coerceAtLeast(CAPTAIN_MINIMUM_EGP) +
            CAPTAIN_TRIP_BONUS_EGP

    /** The part of [captainEarningsEgp] that comes from the delivery fee itself. */
    fun captainBaseEarningsEgp(deliveryFeeEgp: Double): Double =
        (deliveryFeeEgp * CAPTAIN_SHARE_OF_DELIVERY_FEE).coerceAtLeast(CAPTAIN_MINIMUM_EGP)
}
