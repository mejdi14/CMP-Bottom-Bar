package org.mejdi14.core.bottombar.visibility

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** The requested visibility, which changes immediately even during an animation. */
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

/** Keeps the initial choice and subsequent changes for this composition only. */
@Composable
fun rememberBottomBarVisibilityState(
    initiallyVisible: Boolean = true,
): BottomBarVisibilityState = remember { BottomBarVisibilityState(initiallyVisible) }

internal val bottomBarVisibilitySaver = Saver<BottomBarVisibilityState, Boolean>(
    save = { it.isVisible },
    restore = { BottomBarVisibilityState(it) },
)

/**
 * Restores the last requested visibility when the host restores saveable state.
 * [initiallyVisible] applies only when creating a fresh state. A restored bar starts
 * at its saved visibility without replaying an interrupted transition.
 */
@Composable
fun rememberSaveableBottomBarVisibilityState(
    initiallyVisible: Boolean = true,
): BottomBarVisibilityState = rememberSaveable(saver = bottomBarVisibilitySaver) {
    BottomBarVisibilityState(initiallyVisible)
}
