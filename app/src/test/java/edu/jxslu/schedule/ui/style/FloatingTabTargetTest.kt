package edu.jxslu.schedule.ui.style

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FloatingTabTargetTest {
    @Test
    fun pressUsesLogicalTabBoundaries() {
        assertEquals(0, floatingTabIndex(99f, 300, 3, false))
        assertEquals(1, floatingTabIndex(100f, 300, 3, false))
        assertEquals(2, floatingTabIndex(200f, 300, 3, false))
        assertEquals(0, floatingTabIndex(201f, 300, 3, true))
        assertEquals(1, floatingTabIndex(200f, 300, 3, true))
        assertEquals(2, floatingTabIndex(100f, 300, 3, true))
    }

    @Test
    fun pressesInOuterPaddingSelectTheNearestTab() {
        assertEquals(0, floatingTabIndex(-4f, 300, 3, false))
        assertEquals(2, floatingTabIndex(304f, 300, 3, false))
        assertEquals(2, floatingTabIndex(-4f, 300, 3, true))
        assertEquals(0, floatingTabIndex(304f, 300, 3, true))
    }

    @Test
    fun dragAccumulatesFromThePressedTabEvenNearItsEdge() {
        val start = floatingTabIndex(99f, 300, 3, false)!!.toFloat()
        val moved = dragFloatingTab(start, 25f, 300, 3, false)!!
        assertEquals(0.25f, moved, 0f)
        assertEquals(0.75f, dragFloatingTab(moved, 50f, 300, 3, false))
        assertEquals(0.75f, dragFloatingTab(1f, 25f, 300, 3, true))
        assertEquals(1.5f, dragFloatingTab(1f, -50f, 300, 3, true))
    }

    @Test
    fun draggingPastAnEndClampsImmediatelyAndReversesWithoutOverscroll() {
        val end = dragFloatingTab(1f, 500f, 300, 3, false)!!
        assertEquals(2f, end, 0f)
        assertEquals(1.75f, dragFloatingTab(end, -25f, 300, 3, false))
        assertEquals(0f, dragFloatingTab(1f, -500f, 300, 3, false))
        assertEquals(0, floatingTabIndex(304f, 300, 1, false))
        assertEquals(0f, dragFloatingTab(0f, 50f, 300, 1, false))
    }

    @Test
    fun nonFiniteInputsAreRejected() {
        for (invalid in listOf(Float.NaN, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)) {
            assertNull(floatingTabIndex(invalid, 300, 3, false))
            assertNull(dragFloatingTab(invalid, 0f, 300, 3, false))
            assertNull(dragFloatingTab(1f, invalid, 300, 3, false))
        }
    }

    @Test
    fun missingGeometryOrRouteNeverNavigate() {
        assertNull(floatingTabIndex(42f, 0, 3, false))
        assertNull(floatingTabIndex(42f, 300, 0, false))
        assertNull(dragFloatingTab(1f, 42f, 0, 3, false))
        assertNull(dragFloatingTab(1f, 42f, 300, 0, false))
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
}
