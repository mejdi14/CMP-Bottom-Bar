package org.mejdi14.core.bottombar.interaction

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BottomBarInteractionTest {
    @Test
    fun selectModeSelectsClickedItem() {
        val interaction = BottomBarInteraction()

        assertEquals(2, interaction.nextSelectedIndex(currentIndex = 0, clickedIndex = 2))
    }

    @Test
    fun toggleModeDeselectsSelectedItem() {
        val interaction = BottomBarInteraction(selectionMode = BottomBarSelectionMode.TOGGLE)

        assertTrue(interaction.shouldDispatchClick(currentIndex = 2, clickedIndex = 2))
        assertNull(interaction.nextSelectedIndex(currentIndex = 2, clickedIndex = 2))
        assertTrue(interaction.shouldDispatchClick(currentIndex = 2, clickedIndex = 3))
        assertEquals(3, interaction.nextSelectedIndex(currentIndex = 2, clickedIndex = 3))
    }

    @Test
    fun noneModePreservesSelection() {
        val interaction = BottomBarInteraction(selectionMode = BottomBarSelectionMode.NONE)

        assertTrue(interaction.shouldDispatchClick(currentIndex = 1, clickedIndex = 3))
        assertEquals(1, interaction.nextSelectedIndex(currentIndex = 1, clickedIndex = 3))
    }

    @Test
    fun noneModeDispatchesSelectedItemWithoutChangingSelection() {
        val interaction = BottomBarInteraction(selectionMode = BottomBarSelectionMode.NONE)

        assertTrue(interaction.shouldDispatchClick(currentIndex = 1, clickedIndex = 1))
        assertEquals(1, interaction.nextSelectedIndex(currentIndex = 1, clickedIndex = 1))
    }

    @Test
    fun disabledItemPreservesSelectionAndDoesNotDispatch() {
        val interaction = BottomBarInteraction(
            enabled = false,
            selectionMode = BottomBarSelectionMode.TOGGLE,
            dispatchClickWhenSelected = true,
        )

        assertEquals(1, interaction.nextSelectedIndex(currentIndex = 1, clickedIndex = 2))
        assertFalse(interaction.shouldDispatchClick(currentIndex = 1, clickedIndex = 2))
    }

    @Test
    fun selectedItemDispatchIsExplicit() {
        val defaultInteraction = BottomBarInteraction()
        val reselectableInteraction = BottomBarInteraction(dispatchClickWhenSelected = true)

        assertFalse(defaultInteraction.shouldDispatchClick(currentIndex = 1, clickedIndex = 1))
        assertTrue(reselectableInteraction.shouldDispatchClick(currentIndex = 1, clickedIndex = 1))
    }

    @Test
    fun dispatchThenTransitionMatchesSelectModeBehavior() {
        val interaction = BottomBarInteraction()
        var currentIndex: Int? = 0

        if (interaction.shouldDispatchClick(currentIndex, clickedIndex = 2)) {
            currentIndex = interaction.nextSelectedIndex(currentIndex, clickedIndex = 2)
        }
        assertEquals(2, currentIndex)

        var clickCount = 0
        if (interaction.shouldDispatchClick(currentIndex, clickedIndex = 2)) {
            clickCount++
            currentIndex = interaction.nextSelectedIndex(currentIndex, clickedIndex = 2)
        }
        assertEquals(0, clickCount)
        assertEquals(2, currentIndex)
    }

    @Test
    fun dispatchThenTransitionMatchesToggleModeBehavior() {
        val interaction = BottomBarInteraction(selectionMode = BottomBarSelectionMode.TOGGLE)
        var currentIndex: Int? = 2
        var clickCount = 0

        if (interaction.shouldDispatchClick(currentIndex, clickedIndex = 2)) {
            clickCount++
            currentIndex = interaction.nextSelectedIndex(currentIndex, clickedIndex = 2)
        }

        assertEquals(1, clickCount)
        assertNull(currentIndex)
    }

    @Test
    fun dispatchThenTransitionMatchesNoneModeBehavior() {
        val interaction = BottomBarInteraction(selectionMode = BottomBarSelectionMode.NONE)
        var currentIndex: Int? = 1
        var clickCount = 0

        if (interaction.shouldDispatchClick(currentIndex, clickedIndex = 1)) {
            clickCount++
            currentIndex = interaction.nextSelectedIndex(currentIndex, clickedIndex = 1)
        }

        assertEquals(1, clickCount)
        assertEquals(1, currentIndex)
    }
}
