package org.mejdi14.glass.bottombar

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class GlassBarTest {
    @Test
    fun selectionCanChangeAndClear() {
        val state = GlassBarState(initialSelectedIndex = 1)

        state.select(3)
        assertEquals(3, state.selectedIndex)

        state.clearSelection()
        assertNull(state.selectedIndex)
    }

    @Test
    fun invalidSelectionIsNotRendered() {
        assertNull(normalizedGlassBarIndex(index = 5, itemCount = 5))
    }

    @Test
    fun invalidDimensionsAreRejected() {
        assertFailsWith<IllegalArgumentException> {
            GlassBarConfig(maxWidth = 0.dp)
        }
        assertFailsWith<IllegalArgumentException> {
            GlassBarConfig(animationMillis = -1)
        }
    }
}
