package basic.mejdi14.component.bottombar

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import basic.mejdi14.component.data.BasicBarConfig

/** Scroll only when the selection or its layout changes. Manual scrolling stays independent. */
@Composable
internal fun Modifier.basicBarViewport(
    config: BasicBarConfig,
    selectedIndex: Int?,
    preview: Boolean,
    visible: Boolean,
): Modifier {
    val horizontal = config.position.isHorizontal
    if (preview) {
        return if (horizontal) clipToBounds().wrapContentWidth(Alignment.Start, unbounded = true)
        else clipToBounds().wrapContentHeight(Alignment.Top, unbounded = true)
    }

    val scroll = rememberScrollState()
    val viewport = scroll.viewportSize
    val auxiliary = config.additionalItems
    // A main strip reserves both auxiliary slots even when only one action is supplied.
    val leadingSlot = if (auxiliary?.startItem != null || auxiliary?.endItem != null) 1 else 0
    val density = LocalDensity.current
    val slot = with(density) { config.itemSize.roundToPx() }
    val stride = slot + with(density) { config.itemSpacing.roundToPx() }
    val padding = with(density) { config.contentPadding.roundToPx() }
    val start = selectedIndex?.let { padding + (it + leadingSlot) * stride }
    LaunchedEffect(start, slot, viewport, scroll.maxValue) {
        if (start == null || viewport <= 0) return@LaunchedEffect
        val target = when {
            start < scroll.value || slot > viewport -> start
            start + slot > scroll.value + viewport -> start + slot - viewport
            else -> return@LaunchedEffect
        }
        scroll.scrollTo(target)
    }
    return if (horizontal) horizontalScroll(scroll, enabled = visible) else verticalScroll(scroll, enabled = visible)
}
