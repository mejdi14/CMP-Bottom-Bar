package org.mejdi14.glass.bottombar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class GlassBarState(initialSelectedIndex: Int? = 0) {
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

    fun clearSelection() {
        selectedIndex = null
    }
}

@Composable
fun rememberGlassBarState(initialSelectedIndex: Int? = 0): GlassBarState =
    remember(initialSelectedIndex) { GlassBarState(initialSelectedIndex) }

internal fun normalizedGlassBarIndex(index: Int?, itemCount: Int): Int? =
    index?.takeIf { it in 0 until itemCount }
