package org.mejdi14.expandable.bottombar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class ExpandableBarState(
    initialSelectedIndex: Int? = null,
    initiallyExpanded: Boolean = false,
) {
    init {
        require(initialSelectedIndex == null || initialSelectedIndex >= 0) {
            "initialSelectedIndex must not be negative."
        }
    }

    var selectedIndex by mutableStateOf(initialSelectedIndex)
        private set

    var isExpanded by mutableStateOf(initiallyExpanded && initialSelectedIndex != null)
        private set

    var hoveredIndex by mutableStateOf<Int?>(null)
        internal set

    fun select(index: Int) {
        require(index >= 0) { "index must not be negative." }
        selectedIndex = index
        isExpanded = true
    }

    fun toggle(index: Int) {
        require(index >= 0) { "index must not be negative." }
        if (isExpanded && selectedIndex == index) {
            isExpanded = false
        } else {
            selectedIndex = index
            isExpanded = true
        }
    }

    fun collapse() {
        isExpanded = false
    }
}

@Composable
fun rememberExpandableBarState(
    initialSelectedIndex: Int? = null,
    initiallyExpanded: Boolean = false,
): ExpandableBarState = remember(initialSelectedIndex, initiallyExpanded) {
    ExpandableBarState(initialSelectedIndex, initiallyExpanded)
}

internal fun normalizedExpandableBarIndex(index: Int?, itemCount: Int): Int? =
    index?.takeIf { it in 0 until itemCount }
