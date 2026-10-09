package org.mejdi14.magnifying.bottombar

import androidx.compose.ui.Modifier

internal actual fun Modifier.magnifyingPointerInput(
    onMove: (Float) -> Unit,
    onExit: () -> Unit,
): Modifier = this
