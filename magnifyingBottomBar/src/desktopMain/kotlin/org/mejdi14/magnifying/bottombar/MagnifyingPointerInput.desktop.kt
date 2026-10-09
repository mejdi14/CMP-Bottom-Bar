package org.mejdi14.magnifying.bottombar

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent

@OptIn(ExperimentalComposeUiApi::class)
internal actual fun Modifier.magnifyingPointerInput(
    onMove: (Float) -> Unit,
    onExit: () -> Unit,
): Modifier = onPointerEvent(PointerEventType.Move) { event ->
    event.changes.firstOrNull()?.position?.x?.let(onMove)
}.onPointerEvent(PointerEventType.Exit) {
    onExit()
}
