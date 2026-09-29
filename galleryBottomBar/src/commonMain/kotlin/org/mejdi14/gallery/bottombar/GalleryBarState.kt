package org.mejdi14.gallery.bottombar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class GalleryBarState(initialSelectedIndex: Int? = 0) {
    var selectedIndex by mutableStateOf(initialSelectedIndex)
        private set

    init {
        require(initialSelectedIndex == null || initialSelectedIndex >= 0) {
            "initialSelectedIndex must be null or non-negative."
        }
    }

    fun select(index: Int) {
        require(index >= 0) { "index must not be negative." }
        selectedIndex = index
    }

    fun clearSelection() {
        selectedIndex = null
    }
}

@Composable
fun rememberGalleryBarState(initialSelectedIndex: Int? = 0): GalleryBarState =
    remember { GalleryBarState(initialSelectedIndex) }

internal fun normalizedGalleryBarIndex(index: Int?, itemCount: Int): Int? =
    index?.takeIf { it in 0 until itemCount }
