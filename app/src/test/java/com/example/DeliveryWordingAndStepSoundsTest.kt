package com.example

import com.example.core.designsystem.drovaDeliveryRange
import com.example.core.designsystem.drovaDeliveryWindow
import com.example.core.designsystem.drovaDeliveryWindowEn
import com.example.core.notifications.DrovaEvent
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The delivery wording فارس asked for: every delivery time reads "من X إلى Y دقيقة" so Arabic
 * RTL can never flip the two numbers around a dash again.
 */
class DeliveryWordingAndStepSoundsTest {

    @Test
    fun `a delivery promise reads from X to Y and never backwards`() {
        assertEquals("من ٢٥ إلى ٣٥ دقيقة", drovaDeliveryWindow(30))
        assertEquals("من ١٥ إلى ٢٥ دقيقة", drovaDeliveryWindow(20))
        assertEquals("من ٣٠ إلى ٤٠ دقيقة", drovaDeliveryWindow(35))
        assertEquals("من ٢٠ إلى ٣٠ دقيقة", drovaDeliveryWindow(25))
    }

    @Test
    fun `an unknown or empty promise falls back to the standard window`() {
        assertEquals("من ٢٥ إلى ٣٥ دقيقة", drovaDeliveryWindow(0))
        assertEquals("من ٢٥ إلى ٣٥ دقيقة", drovaDeliveryWindow(-5))
        assertEquals("من ٢٥ إلى ٣٥ دقيقة", drovaDeliveryWindow(5000))
    }

    @Test
    fun `the window never dips below five minutes`() {
        assertEquals("من ١ إلى ١٠ دقيقة", drovaDeliveryRange(1, 10))
        assertEquals("من ٥ إلى ١٥ دقيقة", drovaDeliveryWindow(10))
        assertEquals("من ٥ إلى ٨ دقيقة", drovaDeliveryWindow(3))
    }

    @Test
    fun `english keeps the same window in latin digits`() {
        assertEquals("25 to 35 min", drovaDeliveryWindowEn(30))
        assertEquals("15 to 25 min", drovaDeliveryWindowEn(20))
    }

    @Test
    fun `every step owns a channel and a sound of its own`() {
        val steps = DrovaEvent.values()
        assertEquals(steps.size, steps.map { it.channelId }.distinct().size)
        assertEquals(steps.size, steps.map { it.soundRes }.distinct().size)
        assertEquals(steps.size, steps.map { it.channelTitleAr }.distinct().size)
    }
}
