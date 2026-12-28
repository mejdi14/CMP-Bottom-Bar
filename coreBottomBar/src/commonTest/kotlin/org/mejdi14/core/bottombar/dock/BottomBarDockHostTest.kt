package org.mejdi14.core.bottombar.dock

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class BottomBarDockHostTest {
    private enum class Edge { Bottom, Left, Right }

    // A 600 x 600 area with a bottom strip and two side columns, as the dock lays them out.
    private val slots = mapOf(
        Edge.Bottom to Rect(150f, 520f, 450f, 600f),
        Edge.Left to Rect(0f, 150f, 80f, 450f),
        Edge.Right to Rect(520f, 150f, 600f, 450f),
    )

    @Test
    fun pointInsideASlotTargetsIt() {
        assertEquals(Edge.Left, bottomBarDockTarget(Offset(40f, 300f), slots, 64f))
        assertEquals(Edge.Bottom, bottomBarDockTarget(Offset(300f, 560f), slots, 64f))
    }

    @Test
    fun pointWithinSnapDistanceTargetsTheNearestSlot() {
        assertEquals(Edge.Right, bottomBarDockTarget(Offset(470f, 300f), slots, 64f))
        // Closer to the bottom strip's top edge than to the right column's bottom edge.
        assertEquals(Edge.Bottom, bottomBarDockTarget(Offset(440f, 500f), slots, 64f))
    }

    @Test
    fun pointFarFromEverySlotTargetsNothing() {
        assertNull(bottomBarDockTarget(Offset(300f, 300f), slots, 64f))
        assertNull(bottomBarDockTarget(Offset(40f, 300f), emptyMap<Edge, Rect>(), 64f))
    }

    @Test
    fun overlappingSlotsPreferTheCloserCentre() {
        val overlapping = mapOf(
            Edge.Bottom to Rect(0f, 0f, 100f, 100f),
            Edge.Left to Rect(50f, 0f, 150f, 100f),
        )
        assertEquals(Edge.Left, bottomBarDockTarget(Offset(95f, 50f), overlapping, 0f))
    }

    @Test
    fun settlePointStaysInsideTheSlotAwayFromItsEdges() {
        val slot = Rect(0f, 150f, 80f, 450f)
        assertEquals(Offset(40f, 190f), slot.settlePoint(Offset(300f, 10f), 40f))
        assertEquals(Offset(40f, 300f), slot.settlePoint(Offset(10f, 300f), 40f))
        // A slot thinner than twice the inset settles on its centre line.
        assertEquals(Offset(40f, 300f), slot.settlePoint(Offset(10f, 300f), 60f))
    }

    @Test
    fun dockStyleRejectsInvalidValues() {
        assertFailsWith<IllegalArgumentException> { BottomBarDockStyle(idleSlotAlpha = 1.5f) }
        assertFailsWith<IllegalArgumentException> { BottomBarDockStyle(activeSlotAlpha = -0.1f) }
        assertFailsWith<IllegalArgumentException> { BottomBarDockStyle(activeSlotBorderWidth = (-1).dp) }
        assertFailsWith<IllegalArgumentException> { BottomBarDockStyle(snapDistance = (-1).dp) }
        assertFailsWith<IllegalArgumentException> { BottomBarDockStyle(liftScale = 0f) }
    }
}
