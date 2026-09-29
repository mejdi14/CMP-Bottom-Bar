package org.mejdi14.reveal.bottombar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class RevealBarState(initialSelectedIndex: Int? = null) {
    init {
        require(initialSelectedIndex == null || initialSelectedIndex >= 0) {
            "initialSelectedIndex must be null or non-negative."
        }
    }

    var selectedIndex by mutableStateOf(initialSelectedIndex)
        private set

    var hoveredIndex by mutableStateOf<Int?>(null)
        internal set

    fun select(index: Int) {
        require(index >= 0) { "index must not be negative." }
        selectedIndex = index
    }

    fun toggle(index: Int) {
        require(index >= 0) { "index must not be negative." }
        selectedIndex = if (selectedIndex == index) null else index
    }

    fun clearSelection() {
        selectedIndex = null
    }
}

@Composable
fun rememberRevealBarState(initialSelectedIndex: Int? = null): RevealBarState =
    remember(initialSelectedIndex) { RevealBarState(initialSelectedIndex) }

internal fun normalizedRevealBarIndex(index: Int?, itemCount: Int): Int? =
    index?.takeIf { it in 0 until itemCount }
