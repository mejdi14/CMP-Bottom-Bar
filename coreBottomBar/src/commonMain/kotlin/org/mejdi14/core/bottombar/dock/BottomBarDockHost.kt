package org.mejdi14.core.bottombar.dock

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Lets a bar be long-pressed and dragged to another edge, for any bar style.
 *
 * Motion:
 * 1. Hold: the bar fades out and a puck holding [puck] lifts out under the finger,
 *    springing to [BottomBarDockStyle.liftScale].
 * 2. A ghost slot, drawn by [ghost], fades in at every one of [positions].
 * 3. Drag: the puck follows the finger; the slot it would dock into darkens and [ghost]
 *    is handed an outline for it.
 * 4. Drop: the puck settles into that slot and fades while the slot cross-fades into the
 *    real bar, now at the new position. Dropping away from every slot goes back home.
 *
 * The host fills the bounds [modifier] gives it. [bar] draws the bar for a position and
 * must put the `dockHandle` modifier it is given on the part people press to lift it.
 * The host lays [bar] and each ghost out at [alignment] of their position. On drop the puck
 * settles inside the slot, at least [puckSettleInset] from its edges.
 */
@Composable
fun <P : Any> BottomBarDockHost(
    position: P,
    positions: List<P>,
    onDock: (P) -> Unit,
    alignment: (P) -> Alignment,
    puckSize: Dp,
    puckShape: Shape,
    puckColor: Color,
    modifier: Modifier = Modifier,
    style: BottomBarDockStyle = BottomBarDockStyle(),
    puckSettleInset: Dp = puckSize / 2,
    accessibilityLabel: (P) -> String = { "Dock bar to $it" },
    onDraggingChange: (Boolean) -> Unit = {},
    ghost: @Composable (position: P, activeBorder: BorderStroke?) -> Unit,
    puck: @Composable BoxScope.() -> Unit,
    bar: @Composable (position: P, dockHandle: Modifier) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val geometry = remember { DockGeometry<P>() }
    val slotPositions = remember(positions, position) {
        if (position in positions) positions else positions + position
    }

    val lift = remember { Animatable(0f) }
    val puckOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val puckScale = remember { Animatable(1f) }
    val puckAlpha = remember { Animatable(0f) }
    var dragging by remember { mutableStateOf(false) }
    var target by remember { mutableStateOf<P?>(null) }
    val showSlots by remember { derivedStateOf { dragging || lift.value > 0f } }

    val snapPx = with(density) { style.snapDistance.toPx() }
    val puckHalfPx = with(density) { (puckSize / 2).toPx() }
    val settleInsetPx = with(density) { puckSettleInset.toPx() }
    val currentPosition by rememberUpdatedState(position)
    val currentOnDock by rememberUpdatedState(onDock)
    val currentOnDraggingChange by rememberUpdatedState(onDraggingChange)

    fun setDragging(value: Boolean) {
        if (dragging == value) return
        dragging = value
        currentOnDraggingChange(value)
    }

    fun settle(destination: P?) {
        setDragging(false)
        val home = if (destination != null && destination != currentPosition) {
            currentOnDock(destination)
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            destination
        } else {
            currentPosition
        }
        val slot = geometry.slots[home]
        scope.launch {
            coroutineScope {
                if (slot != null) launch {
                    puckOffset.animateTo(
                        slot.settlePoint(puckOffset.value, settleInsetPx),
                        spring(dampingRatio = 0.8f, stiffness = 500f),
                    )
                }
                launch { puckScale.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 500f)) }
                launch {
                    delay(90)
                    puckAlpha.animateTo(0f, tween(200))
                }
                launch { lift.animateTo(0f, tween(320, easing = FastOutSlowInEasing)) }
            }
            if (!dragging) target = null
        }
    }

    fun rootPoint(local: Offset): Offset? {
        val root = geometry.root ?: return null
        val handle = geometry.handle ?: return null
        if (!root.isAttached || !handle.isAttached) return null
        return root.localPositionOf(handle, local)
    }

    val gesture = Modifier.dockDragGesture(
        onStart = { local ->
            val point = rootPoint(local)
            if (point != null) {
                setDragging(true)
                target = currentPosition
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                scope.launch { puckOffset.snapTo(point) }
                scope.launch {
                    puckAlpha.snapTo(1f)
                    puckScale.snapTo(0.8f)
                    puckScale.animateTo(style.liftScale, spring(dampingRatio = 0.55f, stiffness = 400f))
                }
                scope.launch { lift.animateTo(1f, tween(220, easing = FastOutSlowInEasing)) }
            }
        },
        onDrag = { local ->
            val point = if (dragging) rootPoint(local) else null
            if (point != null) {
                val next = bottomBarDockTarget(point, geometry.slots, snapPx)
                if (next != target) {
                    target = next
                    if (next != null) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                scope.launch { puckOffset.snapTo(point) }
            }
        },
        onEnd = { if (dragging) settle(target) },
        onCancel = { if (dragging) settle(null) },
    )
    val dockHandle = Modifier
        .onGloballyPositioned { geometry.handle = it }
        .then(gesture)
        .semantics {
            customActions = slotPositions
                .filter { it != position }
                .map { destination ->
                    CustomAccessibilityAction(accessibilityLabel(destination)) {
                        currentOnDock(destination)
                        true
                    }
                }
        }

    Box(modifier.fillMaxSize().onGloballyPositioned { geometry.root = it }) {
        if (showSlots) {
            slotPositions.forEach { slotPosition ->
                key(slotPosition) {
                    val active = target == slotPosition
                    val slotAlpha by animateFloatAsState(
                        targetValue = if (active) style.activeSlotAlpha else style.idleSlotAlpha,
                        animationSpec = tween(160),
                        label = "Dock slot alpha",
                    )
                    Box(
                        Modifier
                            .align(alignment(slotPosition))
                            .onGloballyPositioned { coordinates ->
                                val root = geometry.root
                                if (root != null && root.isAttached) {
                                    geometry.slots[slotPosition] = root.localBoundingBoxOf(coordinates)
                                }
                            }
                            .graphicsLayer { alpha = lift.value * slotAlpha }
                            .clearAndSetSemantics {},
                    ) {
                        ghost(
                            slotPosition,
                            if (active && style.activeSlotBorderWidth > 0.dp) {
                                BorderStroke(style.activeSlotBorderWidth, style.activeSlotBorderColor)
                            } else {
                                null
                            },
                        )
                    }
                }
            }
        }

        Box(
            Modifier
                .align(alignment(position))
                .graphicsLayer {
                    alpha = 1f - lift.value
                    val scale = 1f - 0.06f * lift.value
                    scaleX = scale
                    scaleY = scale
                },
        ) {
            bar(position, dockHandle)
        }

        if (showSlots) {
            Box(
                Modifier
                    .absoluteOffset {
                        val offset = puckOffset.value
                        IntOffset(
                            (offset.x - puckHalfPx).roundToInt(),
                            (offset.y - puckHalfPx).roundToInt(),
                        )
                    }
                    .size(puckSize)
                    .graphicsLayer {
                        scaleX = puckScale.value
                        scaleY = puckScale.value
                        alpha = puckAlpha.value
                        shadowElevation = 18.dp.toPx()
                        shape = puckShape
                        clip = true
                    }
                    .background(puckColor)
                    .border(1.dp, Color.White.copy(alpha = 0.14f), puckShape)
                    .clearAndSetSemantics {},
                contentAlignment = Alignment.Center,
                content = puck,
            )
        }
    }
}

/**
 * Picks the slot the puck would dock into: the nearest one whose bounds, grown by
 * [snapDistancePx], contain [point]. Ties go to the slot whose centre is closest.
 */
internal fun <P> bottomBarDockTarget(
    point: Offset,
    slots: Map<P, Rect>,
    snapDistancePx: Float,
): P? {
    var best: P? = null
    var bestEdge = Float.MAX_VALUE
    var bestCentre = Float.MAX_VALUE
    for ((position, rect) in slots) {
        val dx = maxOf(rect.left - point.x, 0f, point.x - rect.right)
        val dy = maxOf(rect.top - point.y, 0f, point.y - rect.bottom)
        val edge = sqrt(dx * dx + dy * dy)
        if (edge > snapDistancePx) continue
        val centre = (rect.center - point).getDistanceSquared()
        if (edge < bestEdge || (edge == bestEdge && centre < bestCentre)) {
            best = position
            bestEdge = edge
            bestCentre = centre
        }
    }
    return best
}

/** The point inside this slot, kept [inset] from its edges, nearest to [point]. */
internal fun Rect.settlePoint(point: Offset, inset: Float): Offset {
    fun clampAxis(value: Float, start: Float, end: Float): Float =
        if (end - start <= inset * 2) (start + end) / 2 else value.coerceIn(start + inset, end - inset)
    return Offset(clampAxis(point.x, left, right), clampAxis(point.y, top, bottom))
}

private class DockGeometry<P> {
    var root: LayoutCoordinates? = null
    var handle: LayoutCoordinates? = null
    val slots = HashMap<P, Rect>()
}

/**
 * Long press, then drag. Runs on the initial pass so that, once the press has turned into
 * a drag, the items' click handlers and any scroll underneath see consumed events and
 * stand down; a press that moves before the timeout is left to them.
 */
@Composable
private fun Modifier.dockDragGesture(
    onStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onEnd: () -> Unit,
    onCancel: () -> Unit,
): Modifier {
    val currentOnStart by rememberUpdatedState(onStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnEnd by rememberUpdatedState(onEnd)
    val currentOnCancel by rememberUpdatedState(onCancel)
    return pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val endedEarly = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                while (true) {
                    val change = awaitPointerEvent(PointerEventPass.Initial)
                        .changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) break
                }
                true
            }
            if (endedEarly != null) return@awaitEachGesture

            currentOnStart(down.position)
            var released = false
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    event.changes.forEach { it.consume() }
                    if (!change.pressed) {
                        released = true
                        break
                    }
                    currentOnDrag(change.position)
                }
            } finally {
                if (released) currentOnEnd() else currentOnCancel()
            }
        }
    }
}
