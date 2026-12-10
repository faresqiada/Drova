package com.example

import com.example.data.repository.straightLineKm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The captain screens used to show 1.5 km / 2.8 km for every order because the mapping invented
 * those numbers. These tests pin the replacement: a real distance when both ends have coordinates,
 * and "unknown" (null) when they do not.
 */
class CaptainDistanceTest {

    @Test
    fun `no coordinates means no distance`() {
        assertNull(straightLineKm(null, null, null, null))
        assertNull(straightLineKm(30.0444, 31.2357, null, null))
        assertNull(straightLineKm(null, null, 31.2001, 29.9187))
        assertNull(straightLineKm(30.0444, null, 31.2001, 29.9187))
    }

    @Test
    fun `coordinates give the real straight-line distance`() {
        // Cairo (30.0444, 31.2357) to Alexandria (31.2001, 29.9187) is about 180 km.
        val distance = straightLineKm(30.0444, 31.2357, 31.2001, 29.9187)
        assertEquals(180.0, distance!!, 5.0)
    }

    @Test
    fun `same point is zero km`() {
        assertEquals(0.0, straightLineKm(30.0444, 31.2357, 30.0444, 31.2357)!!, 0.001)
    }
}
