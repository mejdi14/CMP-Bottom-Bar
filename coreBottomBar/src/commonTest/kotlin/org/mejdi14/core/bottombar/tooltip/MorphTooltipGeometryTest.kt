package org.mejdi14.core.bottombar.tooltip

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals

class MorphTooltipGeometryTest {
    @Test
    fun widthLimitUsesTheAvailableSpaceOnEachSide() {
        assertEquals(320, tooltipWidthLimit(320, 90, TooltipSide.Above, 10))
        assertEquals(320, tooltipWidthLimit(320, 90, TooltipSide.Below, 10))
        assertEquals(80, tooltipWidthLimit(320, 90, TooltipSide.Left, 10))
        assertEquals(220, tooltipWidthLimit(320, 90, TooltipSide.Right, 10))
    }

    @Test
    fun widthLimitClampsAtAndBeyondHostEdges() {
        assertEquals(0, tooltipWidthLimit(320, 0, TooltipSide.Left, 10))
        assertEquals(0, tooltipWidthLimit(320, 320, TooltipSide.Right, 10))
        assertEquals(0, tooltipWidthLimit(320, -80, TooltipSide.Left, 10))
        assertEquals(0, tooltipWidthLimit(320, 400, TooltipSide.Right, 10))
        assertEquals(320, tooltipWidthLimit(320, -80, TooltipSide.Right, 10))
        assertEquals(320, tooltipWidthLimit(320, 400, TooltipSide.Left, 10))
    }

    @Test
    fun offsetCentersTheBubbleOnTheAnchorAndKeepsTheGap() {
        val host = IntSize(320, 240)
        val bubble = IntSize(80, 30)
        val anchor = IntOffset(140, 110)

        assertEquals(IntOffset(100, 70), tooltipOffset(host, bubble, anchor, TooltipSide.Above, 10))
        assertEquals(IntOffset(100, 120), tooltipOffset(host, bubble, anchor, TooltipSide.Below, 10))
        assertEquals(IntOffset(50, 95), tooltipOffset(host, bubble, anchor, TooltipSide.Left, 10))
        assertEquals(IntOffset(150, 95), tooltipOffset(host, bubble, anchor, TooltipSide.Right, 10))
    }

    @Test
    fun offsetClampsOutsideAnchorsToTheHostEdges() {
        val host = IntSize(320, 240)
        val bubble = IntSize(200, 30)

        assertEquals(IntOffset.Zero, tooltipOffset(host, bubble, IntOffset(-12, -30), TooltipSide.Left, 8))
        assertEquals(IntOffset(120, 210), tooltipOffset(host, bubble, IntOffset(340, 260), TooltipSide.Right, 8))
    }

    @Test
    fun offsetKeepsWideLabelsWithinTheAvailableHorizontalSpace() {
        val host = IntSize(320, 240)
        val rightEdge = IntOffset(318, 100)

        assertEquals(IntOffset(10, 112), tooltipOffset(host, IntSize(310, 24), rightEdge, TooltipSide.Below, 12))
        assertEquals(IntOffset(0, 112), tooltipOffset(host, IntSize(340, 24), rightEdge, TooltipSide.Below, 12))
    }
}
