package basic.mejdi14.component.bottombar

import androidx.compose.foundation.border
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** A two-tone outline remains visible against both light and dark item colors. */
@Composable
internal fun Modifier.basicFocusRing(shape: Shape, index: Int? = null): Modifier {
    var focused by remember { mutableStateOf(false) }
    val requester = remember { BringIntoViewRequester() }
    // A keyed item can move without losing keyboard focus.
    LaunchedEffect(focused, index) {
        if (focused) requester.bringIntoView()
    }
    return bringIntoViewRequester(requester).onFocusChanged { focused = it.isFocused }.then(
        if (focused) Modifier.border(4.dp, Color.White, shape).border(2.dp, Color.Black, shape)
        else Modifier,
    )
}
