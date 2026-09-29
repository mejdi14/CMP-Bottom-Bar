package org.mejdi14.core.bottombar.visibility

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class BottomBarVisibilityState(initiallyVisible: Boolean = true) {
    var isVisible by mutableStateOf(initiallyVisible)
        private set

    fun show() {
        isVisible = true
    }

    fun hide() {
        isVisible = false
    }

    fun toggle() {
        isVisible = !isVisible
    }
}

@Composable
fun rememberBottomBarVisibilityState(
    initiallyVisible: Boolean = true,
): BottomBarVisibilityState = remember { BottomBarVisibilityState(initiallyVisible) }
