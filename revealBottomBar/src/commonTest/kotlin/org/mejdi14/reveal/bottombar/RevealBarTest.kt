package org.mejdi14.reveal.bottombar

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class RevealBarTest {
    @Test
    fun selectionCanBeToggled() {
        val state = RevealBarState()

        state.toggle(2)
        assertEquals(2, state.selectedIndex)

        state.toggle(2)
        assertNull(state.selectedIndex)
    }

    @Test
    fun invalidSelectionIsNotRendered() {
        assertNull(normalizedRevealBarIndex(index = 4, itemCount = 4))
    }

    @Test
    fun invalidDimensionsAreRejected() {
        assertFailsWith<IllegalArgumentException> {
            RevealBarConfig(itemSize = 48.dp, expandedItemWidth = 40.dp)
        }
        assertFailsWith<IllegalArgumentException> {
            RevealBarConfig(itemSpacing = (-1).dp)
        }
    }
}
