package org.mejdi14.core.bottombar.interaction

/** Defines how clicking an item changes the selected index. */
enum class BottomBarSelectionMode {
    SELECT,
    TOGGLE,
    NONE,
}

/**
 * Describes item interaction without storing mutable UI state in the item model.
 */
data class BottomBarInteraction(
    val enabled: Boolean = true,
    val selectionMode: BottomBarSelectionMode = BottomBarSelectionMode.SELECT,
    val dispatchClickWhenSelected: Boolean = false,
) {
    /**
     * Whether a click reaches the item's click callback and selection transition.
     *
     * Disabled items never dispatch. [BottomBarSelectionMode.SELECT] suppresses
     * reselects by default, while [BottomBarSelectionMode.TOGGLE] and
     * [BottomBarSelectionMode.NONE] always dispatch (including when already
     * selected). NONE still preserves the current selection.
     */
    fun shouldDispatchClick(currentIndex: Int?, clickedIndex: Int): Boolean =
        enabled && when (selectionMode) {
            BottomBarSelectionMode.SELECT -> dispatchClickWhenSelected || currentIndex != clickedIndex
            BottomBarSelectionMode.TOGGLE,
            BottomBarSelectionMode.NONE -> true
        }

    fun nextSelectedIndex(currentIndex: Int?, clickedIndex: Int): Int? {
        if (!enabled) return currentIndex

        return when (selectionMode) {
            BottomBarSelectionMode.SELECT -> clickedIndex
            BottomBarSelectionMode.TOGGLE -> if (currentIndex == clickedIndex) null else clickedIndex
            BottomBarSelectionMode.NONE -> currentIndex
        }
    }
}
