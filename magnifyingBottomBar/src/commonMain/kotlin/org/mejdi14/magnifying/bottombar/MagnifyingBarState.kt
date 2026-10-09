package org.mejdi14.magnifying.bottombar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Stable
class MagnifyingBarState {
    var hoveredIndex by mutableStateOf<Int?>(null)
        internal set

    var magnifiedIndex by mutableStateOf<Int?>(null)
        internal set
}

@Composable
fun rememberMagnifyingBarState(): MagnifyingBarState = remember { MagnifyingBarState() }
