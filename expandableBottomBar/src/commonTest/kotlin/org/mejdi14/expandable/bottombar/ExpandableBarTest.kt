package org.mejdi14.expandable.bottombar

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ExpandableBarTest {
    @Test
    fun selectingAnItemExpandsItsPanel() {
        val state = ExpandableBarState()

        state.select(2)

        assertEquals(2, state.selectedIndex)
        assertTrue(state.isExpanded)
    }

    @Test
    fun togglingTheSelectedItemCollapsesThePanel() {
        val state = ExpandableBarState(initialSelectedIndex = 1, initiallyExpanded = true)

        state.toggle(1)

        assertEquals(1, state.selectedIndex)
        assertFalse(state.isExpanded)
    }

    @Test
    fun togglingAnotherItemSwitchesWithoutCollapsing() {
        val state = ExpandableBarState(initialSelectedIndex = 1, initiallyExpanded = true)

        state.toggle(3)

        assertEquals(3, state.selectedIndex)
        assertTrue(state.isExpanded)
    }

    @Test
    fun invalidSelectionIsNotRendered() {
        assertNull(normalizedExpandableBarIndex(index = 5, itemCount = 5))
    }

    @Test
    fun invalidDimensionsAreRejected() {
        assertFailsWith<IllegalArgumentException> {
            ExpandableBarConfig(itemHeight = 20.dp, iconSize = 24.dp)
        }
        assertFailsWith<IllegalArgumentException> {
            ExpandableBarConfig(panelWidth = 0.dp)
        }
    }
}
