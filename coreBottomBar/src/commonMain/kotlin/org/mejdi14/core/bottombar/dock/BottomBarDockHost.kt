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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isFinite
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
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
 * settles inside the slot, at least [puckSettleInset] from its edges where space permits.
 *
 * [positions] lists allowed destinations. The current [position] always has a return
 * slot. Changing the allowed edges, layout direction or current position during a
 * drag cancels it. Only a release over a currently measured destination or a valid
 * accessibility action calls [onDock]. Each drag sends true and then false to the
 * same [onDraggingChange] listener, including on cancellation and disposal.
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
    require(puckSize.value.isFinite() && puckSize > 0.dp) { "puckSize must be finite and positive" }
    require(puckSettleInset.value.isFinite() && puckSettleInset >= 0.dp) {
        "puckSettleInset must be finite and non-negative"
    }
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    // Take a snapshot even when callers edit a snapshot state list in place.
    val edges = positions.distinct()
    val slotPositions = if (position in edges) edges else edges + position
    val geometry = remember(edges, LocalLayoutDirection.current) { DockGeometry<P>() }
    DisposableEffect(geometry) {
        onDispose { geometry.dispose() }
    }
    val drag = geometry.drag
    val dragging = drag?.dragging == true
    SideEffect {
        // Accept the parent's normal position update during settling.
        if (drag != null && position != drag.origin && position != drag.settlingAt) {
            drag.finish(null)
            geometry.drag = null
        }
    }

    val snapPx = with(density) { style.snapDistance.toPx() }
    val puckHalfPx = with(density) { (puckSize / 2).toPx() }
    val settleInsetPx = with(density) { puckSettleInset.toPx() }
    val target by remember(drag, snapPx) { derivedStateOf { drag?.target(snapPx) } }
    val dispatch by rememberUpdatedState<(P) -> Boolean> { destination ->
        geometry.dispatch(destination, position, positions, onDock)
    }

    // A replacement drag cancels all four animations, including the delayed fade.
    val lift = remember(drag) { Animatable(0f) }
    val puckScale = remember(drag) { Animatable(0.8f) }
    val puckAlpha = remember(drag) { Animatable(1f) }
    val puckOffset = remember(drag, dragging) { Animatable(drag?.point ?: Offset.Zero, Offset.VectorConverter) }
    LaunchedEffect(drag, dragging) {
        if (drag == null) return@LaunchedEffect
        if (dragging) {
            launch { puckScale.animateTo(style.liftScale, spring(dampingRatio = 0.55f, stiffness = 400f)) }
            lift.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
        } else {
            val slot = drag.slots[drag.settlingAt]
            coroutineScope {
                if (slot != null) launch {
                    puckOffset.animateTo(
                        slot.settlePoint(drag.point, settleInsetPx),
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
            if (geometry.drag === drag) geometry.drag = null
        }
    }

    val gesture = Modifier.dockDragGesture(
        geometry = geometry,
        position = position,
        onStart = { local ->
            geometry.rootPoint(local)?.let { point ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                DockDrag(position, point, onDraggingChange).also { geometry.drag = it }
            }
        },
        onDrag = { active, local ->
            val point = geometry.rootPoint(local)
            if (point == null) {
                active.finish(null)
            } else {
                val previous = active.target(snapPx)
                active.point = point
                val next = active.target(snapPx)
                if (next != null && next != previous) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
        },
        onEnd = { active, local ->
            val point = geometry.rootPoint(local)
            val destination = if (point != null && active.origin == position && geometry.drag === active) {
                active.point = point
                active.target(snapPx)
            } else {
                null
            }
            val drop = active.finish(destination)
            if (drop != null && dispatch(drop)) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        },
    )
    val dockHandle = Modifier
        .onGloballyPositioned { geometry.handle = it }
        .then(gesture)
        .semantics {
            customActions = slotPositions
                .filter { it != position }
                .map { destination ->
                    CustomAccessibilityAction(accessibilityLabel(destination)) {
                        dispatch(destination)
                    }
                }
        }

    Box(modifier.fillMaxSize().onGloballyPositioned { geometry.root = it }) {
        if (drag != null) {
            slotPositions.forEach { slotPosition ->
                key(drag, slotPosition) {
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
                                if (root != null && root.isAttached && coordinates.isAttached) {
                                    drag.slots[slotPosition] = root.localBoundingBoxOf(coordinates)
                                } else {
                                    drag.slots.remove(slotPosition)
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

        if (drag != null) {
            Box(
                Modifier
                    .absoluteOffset {
                        val offset = if (dragging) drag.point else puckOffset.value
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
        if (rect.isEmpty || !rect.isFinite) continue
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

/** Slot bounds and the dragging notification belong to a single long press. */
internal class DockDrag<P : Any>(
    val origin: P,
    start: Offset,
    private val onDraggingChange: (Boolean) -> Unit,
) {
    val slots = mutableStateMapOf<P, Rect>()
    var point by mutableStateOf(start)
    var dragging by mutableStateOf(true)
        private set
    var settlingAt by mutableStateOf(origin)
        private set

    init {
        onDraggingChange(true)
    }

    fun target(snapDistancePx: Float): P? =
        if (dragging) bottomBarDockTarget(point, slots, snapDistancePx) else settlingAt

    /** Returns a changed destination only once. Cancellation always settles at home. */
    fun finish(destination: P?): P? {
        if (!dragging) return null
        settlingAt = destination ?: origin
        dragging = false
        onDraggingChange(false)
        return destination?.takeUnless { it == origin }
    }
}

internal class DockGeometry<P : Any> {
    var root: LayoutCoordinates? = null
    var handle: LayoutCoordinates? = null
    var drag by mutableStateOf<DockDrag<P>?>(null)
    private var disposed = false

    /** Check the live list again after the drag listener or a delayed accessibility action. */
    fun dispatch(destination: P, position: P, positions: List<P>, onDock: (P) -> Unit): Boolean {
        if (disposed || destination == position || destination !in positions) return false
        onDock(destination)
        return true
    }

    fun rootPoint(local: Offset): Offset? {
        val root = root ?: return null
        val handle = handle ?: return null
        if (disposed || !root.isAttached || !handle.isAttached) return null
        return root.localPositionOf(handle, local).takeIf { it.isFinite }
    }

    fun dispose() {
        disposed = true
        drag?.finish(null)
        drag = null
        root = null
        handle = null
    }
}

/**
 * Long press, then drag. Runs on the initial pass so that, once the press has turned into
 * a drag, the items' click handlers and any scroll underneath see consumed events and
 * stand down; a press that moves before the timeout is left to them.
 */
@Composable
private fun <P : Any> Modifier.dockDragGesture(
    geometry: DockGeometry<P>,
    position: P,
    onStart: (Offset) -> DockDrag<P>?,
    onDrag: (DockDrag<P>, Offset) -> Unit,
    onEnd: (DockDrag<P>, Offset) -> Unit,
): Modifier {
    val currentOnStart by rememberUpdatedState(onStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnEnd by rememberUpdatedState(onEnd)
    return pointerInput(geometry, position) {
        awaitEachGesture {
            // An exiting visibility host can consume the press before it reaches the handle.
            val down = awaitFirstDown(pass = PointerEventPass.Initial)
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

            val active = currentOnStart(down.position) ?: return@awaitEachGesture
            try {
                while (active.dragging) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    // A synthetic cancellation can arrive as an already consumed up.
                    val released = change.changedToUp()
                    event.changes.forEach { it.consume() }
                    if (!change.pressed) {
                        if (released) currentOnEnd(active, change.position)
                        break
                    }
                    currentOnDrag(active, change.position)
                }
            } finally {
                active.finish(null)
            }
        }
    }
}
