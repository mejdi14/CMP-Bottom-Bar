package basic.mejdi14.component.bottombar

import basic.mejdi14.component.data.BasicBarDockConfig
import basic.mejdi14.component.data.BasicBarDockState
import basic.mejdi14.component.data.BasicBarPosition
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class BasicBarDockTest {
    @Test
    fun dockStateMovesOnlyWhenAsked() {
        val state = BasicBarDockState(BasicBarPosition.VerticalRight)
        assertEquals(BasicBarPosition.VerticalRight, state.position)
        assertFalse(state.isDragging)
        state.dockTo(BasicBarPosition.HorizontalTop)
        assertEquals(BasicBarPosition.HorizontalTop, state.position)
    }

    @Test
    fun dockConfigNeedsAtLeastOnePosition() {
        assertFailsWith<IllegalArgumentException> { BasicBarDockConfig(positions = emptySet()) }
    }
}
