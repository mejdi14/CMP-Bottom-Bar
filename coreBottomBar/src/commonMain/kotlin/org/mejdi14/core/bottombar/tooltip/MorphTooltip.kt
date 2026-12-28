package org.mejdi14.core.bottombar.tooltip

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

enum class TooltipSide { Above, Below, Left, Right }

data class MorphTooltipConfig(
    val reducedMotion: Boolean = false,
    val durationMillis: Int = 210,
    val maxWidth: Dp = 280.dp,
    val containerColor: Color = Color(0xFF202127),
    val textStyle: TextStyle = TextStyle(color = Color.White, fontSize = 14.sp),
) {
    init {
        require(durationMillis >= 0 && maxWidth > 0.dp)
    }
}

private class Anchor(val text: String?, val side: TooltipSide, val gap: Dp) {
    var bounds by mutableStateOf(Rect.Zero)
}

private val LocalAnchors = staticCompositionLocalOf<MutableList<Anchor>?> { null }

/** Use this to suppress a bar's static labels inside a moving tooltip host. */
val hasMorphTooltipHost: Boolean
    @Composable get() = LocalAnchors.current != null

/**
 * Reuse the icon's existing hover and focus interactions. This adds no pointer
 * handler or focus target. The most recent interaction wins until it ends.
 */
@Composable
fun Modifier.morphTooltipAnchor(
    label: String?,
    interactionSource: InteractionSource,
    side: TooltipSide = TooltipSide.Above,
    gap: Dp = 8.dp,
): Modifier {
    val anchors = LocalAnchors.current ?: return this
    val anchor = remember(label, side, gap) { Anchor(label, side, gap) }
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    DisposableEffect(anchors, anchor, hovered, focused) {
        if (hovered || focused) anchors.add(anchor)
        onDispose { anchors.remove(anchor) }
    }
    return onGloballyPositioned { anchor.bounds = it.boundsInRoot() }
}

/**
 * Give the host the safe area in which its one non-interactive bubble can move.
 * Keep accessible names on the anchors. The duplicate visual label is hidden
 * from accessibility services.
 */
@Composable
fun MorphTooltipHost(
    modifier: Modifier = Modifier,
    config: MorphTooltipConfig = MorphTooltipConfig(),
    enabled: Boolean = true,
    visible: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val anchors = remember { mutableStateListOf<Anchor>() }
    var origin by remember { mutableStateOf(Offset.Zero) }
    Box(modifier.onGloballyPositioned { origin = it.positionInRoot() }) {
        CompositionLocalProvider(LocalAnchors provides if (enabled) anchors else null) { content() }
        if (enabled && visible) {
            val current = anchors.lastOrNull()
            var previous by remember { mutableStateOf<Anchor?>(null) }
            // Cross the empty gap between adjacent items without disposing the bubble.
            LaunchedEffect(current) {
                if (current == null) delay(90)
                previous = current
            }
            val target = current ?: previous
            if (target != null && !target.text.isNullOrBlank() && !target.bounds.isEmpty) {
                TooltipBubble(target, origin, config, Modifier.matchParentSize())
            }
        }
    }
}

@Composable
private fun TooltipBubble(anchor: Anchor, origin: Offset, config: MorphTooltipConfig, modifier: Modifier) {
    val label = requireNotNull(anchor.text)
    val side = anchor.side
    val bounds = anchor.bounds.translate(-origin)
    val duration = if (config.reducedMotion) 0 else config.durationMillis
    val point = when (side) {
        TooltipSide.Above -> bounds.topCenter
        TooltipSide.Below -> bounds.bottomCenter
        TooltipSide.Left -> bounds.centerLeft
        TooltipSide.Right -> bounds.centerRight
    }.round()
    val position by animateIntOffsetAsState(point, tween(duration), label = "Tooltip anchor")
    val textAlpha = remember(label, duration) { Animatable(if (duration == 0) 1f else .25f) }
    LaunchedEffect(textAlpha) { textAlpha.animateTo(1f, tween(duration - duration / 3)) }
    Layout(
        modifier = modifier,
        content = {
            Box(
                Modifier.semantics { hideFromAccessibility() }
                    .clip(RoundedCornerShape(10.dp)).background(config.containerColor)
                    .animateContentSize(tween(duration), alignment = Alignment.Center)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            ) {
                BasicText(
                    text = label,
                    style = config.textStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer { alpha = textAlpha.value },
                )
            }
        },
    ) { children, constraints ->
        val host = IntSize(constraints.maxWidth, constraints.maxHeight)
        val gap = anchor.gap.roundToPx()
        val limit = minOf(config.maxWidth.roundToPx(), tooltipWidthLimit(host.width, point.x, side, gap))
        val bubble = children.single().measure(Constraints(maxWidth = limit, maxHeight = host.height))
        layout(host.width, host.height) {
            val size = IntSize(bubble.width, bubble.height)
            bubble.place(tooltipOffset(host, size, position, side, gap))
        }
    }
}

internal fun tooltipWidthLimit(width: Int, x: Int, side: TooltipSide, gap: Int): Int =
    when (side) {
        TooltipSide.Left -> x - gap
        TooltipSide.Right -> width - x - gap
        else -> width
    }.coerceIn(0, width)

internal fun tooltipOffset(host: IntSize, size: IntSize, point: IntOffset, side: TooltipSide, gap: Int): IntOffset {
    val x = when (side) {
        TooltipSide.Left -> point.x - gap - size.width
        TooltipSide.Right -> point.x + gap
        else -> point.x - size.width / 2
    }
    val y = when (side) {
        TooltipSide.Above -> point.y - gap - size.height
        TooltipSide.Below -> point.y + gap
        else -> point.y - size.height / 2
    }
    return IntOffset(
        x.coerceIn(0, (host.width - size.width).coerceAtLeast(0)),
        y.coerceIn(0, (host.height - size.height).coerceAtLeast(0)),
    )
}
