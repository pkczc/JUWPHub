package edu.jxslu.schedule.ui.style

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.math.roundToInt

class FloatingTabTargetTest {
    @Test
    fun releaseUsesThePointerNotTheLaggingSpring() {
        assertEquals(0, target(99f))
        assertEquals(1, target(100f))
        assertEquals(2, target(200f))
        assertEquals(2, target(50f, rtl = true))
        assertEquals(0, target(260f, rtl = true))
    }

    @Test
    fun overscrollStaysWithinTheEndTabs() {
        assertEquals(0, target(-500f))
        assertEquals(2, target(900f))
        assertEquals(0, target(900f, rtl = true))
        assertEquals(0, target(300f, count = 1))
    }

    @Test
    fun missingGeometryOrRouteNeverNavigate() {
        assertNull(floatingTabPosition(42f, 0, 3, false))
        assertNull(target(42f, count = 0))
        assertNull(floatingTabTarget(1, selectedIndex = -1, count = 3, dragged = true))
        assertNull(floatingTabTarget(1, selectedIndex = -1, count = 3, dragged = false))
        assertNull(floatingTabTarget(3, selectedIndex = 1, count = 3, dragged = true))
    }

    @Test
    fun tappingTheCurrentTabStillActivatesItButDraggingBackDoesNot() {
        assertEquals(1, floatingTabTarget(1, selectedIndex = 1, count = 3, dragged = false))
        assertNull(floatingTabTarget(1, selectedIndex = 1, count = 3, dragged = true))
        assertEquals(2, floatingTabTarget(2, selectedIndex = 1, count = 3, dragged = true))
    }

    private fun target(x: Float, rtl: Boolean = false, count: Int = 3) =
        floatingTabPosition(x, 300, count, rtl)?.roundToInt()
}
