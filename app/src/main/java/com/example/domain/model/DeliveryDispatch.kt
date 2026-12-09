package com.example.domain.model

/**
 * Who a ready order is offered to.
 *
 * A restaurant's own delivery request is offered to the captains working a shift first, for one
 * minute, and only then to the captains working free mode. Ordinary customer orders stay open to
 * every captain, exactly as before.
 */
object DeliveryDispatch {
    /** How long a restaurant delivery request stays exclusive to shift captains. */
    const val SHIFT_WINDOW_MILLIS = 60_000L

    /** True while a restaurant delivery request is still inside its shift-only window. */
    fun shiftWindowOpen(order: Order, nowMillis: Long = System.currentTimeMillis()): Boolean =
        order.isRestaurantDeliveryRequest &&
            order.dispatchStage == DispatchStage.SHIFT &&
            nowMillis < order.dispatchUntilMillis

    /** The stage the order is effectively in right now: the shift window lapses on its own. */
    fun stageFor(order: Order, nowMillis: Long = System.currentTimeMillis()): String = when {
        !order.isRestaurantDeliveryRequest -> DispatchStage.FREE
        order.dispatchStage == DispatchStage.ASSIGNED -> DispatchStage.ASSIGNED
        order.dispatchStage == DispatchStage.SHIFT && nowMillis >= order.dispatchUntilMillis -> DispatchStage.FREE
        order.dispatchStage.isBlank() -> DispatchStage.FREE
        else -> order.dispatchStage
    }

    /** True when this order should appear in the available list of a captain in [captainMode]. */
    fun isOfferedTo(
        order: Order,
        captainMode: CaptainMode,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (order.status != OrderStatus.READY_FOR_PICKUP || order.captainId != null) return false
        if (!order.isRestaurantDeliveryRequest) return true
        return when (stageFor(order, nowMillis)) {
            DispatchStage.SHIFT -> captainMode == CaptainMode.SHIFT_MODE
            DispatchStage.FREE -> true
            else -> false
        }
    }

    /** Label shown to the restaurant while its request is waiting for a captain. */
    fun stageLabelAr(order: Order, nowMillis: Long = System.currentTimeMillis()): String =
        when (stageFor(order, nowMillis)) {
            DispatchStage.SHIFT -> "معروض على كباتن الوردية"
            DispatchStage.FREE -> "معروض على كل الكباتن (حر)"
            DispatchStage.ASSIGNED -> "تم تعيين كابتن"
            else -> "قيد الانتظار"
        }
}
