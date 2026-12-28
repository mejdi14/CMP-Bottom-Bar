package org.mejdi14.aztopia.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode

/**
 * Selection and quick-action state for one Aztopia bar. A key takes precedence over an index.
 * The bar resolves programmatic requests against its current items without dispatching clicks.
 * Initial and restored selections wait for the first nonempty list. Once loaded, missing,
 * disabled and action-only destinations clear selection. Hiding collapses quick actions.
 */
@Stable
class AztopiaState(
    initialSelectedIndex: Int? = null,
    initiallyExpanded: Boolean = false,
    initialSelectedKey: String? = null,
) {
    /** Zero-based navigation index, resolved on composition when selecting by key. */
    var selectedIndex by mutableStateOf(initialSelectedIndex)
        private set

    /** Stable identity of the selected destination, or null for positional selection. */
    var selectedKey by mutableStateOf(initialSelectedKey)
        private set

    /** Whether the three quick actions are open. */
    var isExpanded by mutableStateOf(initiallyExpanded)
        private set

    /** Select a destination by position, adopting its key on the next composition. */
    fun select(index: Int) = updateSelection(index, null)

    /** Follow a destination across insertions and reordering. */
    fun select(key: String) = updateSelection(null, key)

    /** Clear navigation selection without closing quick actions. */
    fun clearSelection() = updateSelection(null, null)

    /** Open quick actions when the bar and its center button are enabled. */
    fun expand() { isExpanded = true }

    /** Close quick actions without changing navigation selection. */
    fun collapse() { isExpanded = false }

    /** Reverse the current expansion request, including during an animation. */
    fun toggle() { isExpanded = !isExpanded }

    internal fun resolve(items: List<AztopiaItem>): Int? {
        val position = selectedIndex
        val index = selectedKey?.let { key -> items.indexOfFirst { it.key == key } }
            ?: position ?: return null
        val interaction = items.getOrNull(index)?.interaction ?: return null
        return index.takeIf { interaction.enabled && interaction.selectionMode != BottomBarSelectionMode.NONE }
    }

    // A restored state starts a new load even if the previous host had items.
    private var hasLoadedItems = false

    internal fun reconcile(items: List<AztopiaItem>, requestedIndex: Int?, requestedKey: String?) {
        if (items.isEmpty() && !hasLoadedItems) return
        hasLoadedItems = true
        // A newer selection request can arrive before this composition's side effects.
        if (selectedIndex != requestedIndex || selectedKey != requestedKey) return
        val index = resolve(items)
        updateSelection(index, index?.let { items[it].key })
    }

    internal fun updateSelection(index: Int?, key: String?) {
        selectedIndex = index
        selectedKey = key
    }

    companion object {
        /** Saves only the selection coordinates and expansion flag, never resources or callbacks. */
        val Saver = listSaver<AztopiaState, Any?>(
            save = { listOf(it.selectedIndex, it.isExpanded, it.selectedKey) },
            restore = { AztopiaState(it[0] as Int?, it[1] as Boolean, it[2] as String?) },
        )
    }
}

/** Remember one bar's state across recompositions and saveable-state restoration. */
@Composable
fun rememberAztopiaState(
    initialSelectedIndex: Int? = null,
    initiallyExpanded: Boolean = false,
    initialSelectedKey: String? = null,
): AztopiaState = rememberSaveable(
    initialSelectedIndex, initiallyExpanded, initialSelectedKey, saver = AztopiaState.Saver,
) {
    AztopiaState(initialSelectedIndex, initiallyExpanded, initialSelectedKey)
}
