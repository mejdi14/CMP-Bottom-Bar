package org.mejdi14.gallery.bottombar

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key as compositionKey
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState

@Composable
fun <T> GalleryBottomBar(
    items: List<T>,
    modifier: Modifier = Modifier,
    state: GalleryBarState = rememberGalleryBarState(),
    config: GalleryBarConfig = GalleryBarConfig(),
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
    key: ((T) -> Any)? = null,
    contentDescription: (T) -> String? = { null },
    onItemSelected: (T, Int) -> Unit = { _, _ -> },
    onItemHover: (T, Int, Boolean) -> Unit = { _, _, _ -> },
    itemContent: @Composable BoxScope.(T, GalleryBarItemVisualState) -> Unit,
) {
    if (items.isEmpty()) return

    // Snapshot the data so replacement/reorder cancels the old gesture and its indices.
    val itemSnapshot = items.toList()
    val selectedIndex = normalizedGalleryBarIndex(state.selectedIndex, items.size)
    var carouselPosition by remember(itemSnapshot) {
        mutableFloatStateOf((selectedIndex ?: 0).toFloat())
    }
    var revealIndex by remember(itemSnapshot) { mutableStateOf(selectedIndex ?: 0) }
    var isDragging by remember(itemSnapshot, visibilityState.isVisible) { mutableStateOf(false) }
    val focusRequesters = remember(itemSnapshot) { items.map { FocusRequester() } }
    val layoutDirection = LocalLayoutDirection.current
    val dragDirection = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f
    val currentItems by rememberUpdatedState(itemSnapshot)
    val currentVisible by rememberUpdatedState(visibilityState.isVisible)
    val currentOnItemSelected by rememberUpdatedState(onItemSelected)

    // The most recent navigation action owns the viewport: programmatic selection
    // reveals its destination, and focus movement/activation can reveal another.
    LaunchedEffect(selectedIndex) {
        if (selectedIndex != null) revealIndex = selectedIndex
    }
    LaunchedEffect(revealIndex, isDragging, itemSnapshot) {
        if (!isDragging) {
            animate(
                initialValue = carouselPosition,
                targetValue = revealIndex.coerceIn(items.indices).toFloat(),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            ) { value, _ ->
                carouselPosition = value.coerceIn(0f, items.lastIndex.toFloat())
            }
        }
    }
    val nearestIndex = carouselPosition.roundToInt().coerceIn(items.indices)

    AnimatedVisibility(
        visible = visibilityState.isVisible,
        modifier = modifier,
        enter = EnterTransition.None,
        exit = ExitTransition.None,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(config.selectedItemSize + config.selectedBottomOffset)
                .clipToBounds(),
        ) {
            val density = LocalDensity.current
            val viewportWidthPx = with(density) { maxWidth.toPx() }
            val itemSizePx = with(density) { config.itemSize.toPx() }
            val itemSpacingPx = with(density) { config.itemSpacing.toPx() }
            val selectedBottomOffsetPx = with(density) { config.selectedBottomOffset.toPx() }
            val selectedScale = config.selectedItemSize.value / config.itemSize.value
            val itemScales = items.indices.map { index ->
                galleryItemScale(
                    distanceSteps = abs(index - carouselPosition),
                    selectedScale = selectedScale,
                    neighborScale = config.neighborItemScale,
                )
            }
            val itemCentersPx = galleryItemCentersPx(
                scales = itemScales,
                itemSizePx = itemSizePx,
                itemSpacingPx = itemSpacingPx,
            )
            val lowerIndex = floor(carouselPosition).toInt().coerceIn(items.indices)
            val upperIndex = (lowerIndex + 1).coerceIn(items.indices)
            val positionFraction = carouselPosition - lowerIndex
            val focusCenterPx = itemCentersPx[lowerIndex] +
                (itemCentersPx[upperIndex] - itemCentersPx[lowerIndex]) * positionFraction
            val dragStepPx = when {
                items.size < 2 -> itemSizePx
                upperIndex != lowerIndex -> itemCentersPx[upperIndex] - itemCentersPx[lowerIndex]
                else -> itemCentersPx[lowerIndex] - itemCentersPx[lowerIndex - 1]
            }
            val currentDragStepPx by rememberUpdatedState(dragStepPx)

            // Changing the data/direction/visibility disposes this gesture scope. Cancellation
            // never projects a fling or dispatches an index from the old list.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(config.selectedItemSize + config.selectedBottomOffset)
                    .selectableGroup()
                    .pointerInput(itemSnapshot, visibilityState.isVisible, layoutDirection, state) {
                        if (!visibilityState.isVisible) return@pointerInput
                        val velocityTracker = VelocityTracker()
                        fun selectFromDrag(index: Int) {
                            // A pending end/cancel must never use a replacement list's indices.
                            if (!currentVisible || currentItems != itemSnapshot) return
                            revealIndex = index
                            if (state.selectedIndex != index) {
                                state.select(index)
                                currentOnItemSelected(itemSnapshot[index], index)
                            }
                        }
                        try {
                            detectDragGestures(
                                orientationLock = Orientation.Horizontal,
                                onDragStart = { down, _, _ ->
                                    velocityTracker.resetTracking()
                                    velocityTracker.addPosition(down.uptimeMillis, down.position)
                                    isDragging = true
                                },
                                onDrag = { change, delta ->
                                    change.consume()
                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                    if (currentDragStepPx > 0f) {
                                        carouselPosition = (carouselPosition -
                                            dragDirection * delta.x / currentDragStepPx)
                                            .coerceIn(0f, items.lastIndex.toFloat())
                                        selectFromDrag(carouselPosition.roundToInt())
                                    }
                                },
                                onDragEnd = { change ->
                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                    val velocity = velocityTracker.calculateVelocity().x
                                    val projectedPosition = if (currentDragStepPx > 0f) {
                                        carouselPosition - dragDirection * velocity / (currentDragStepPx * 10f)
                                    } else carouselPosition
                                    selectFromDrag(projectedPosition.roundToInt().coerceIn(items.indices))
                                    isDragging = false
                                },
                                onDragCancel = {
                                    revealIndex = normalizedGalleryBarIndex(state.selectedIndex, items.size)
                                        ?: carouselPosition.roundToInt().coerceIn(items.indices)
                                    isDragging = false
                                },
                            )
                        } finally {
                            isDragging = false
                        }
                    },
            ) {
                items.forEachIndexed { index, item ->
                    compositionKey(key?.invoke(item) ?: index) {
                        val distanceSteps = abs(index - carouselPosition)
                        val selectionProgress = (1f - distanceSteps).coerceIn(0f, 1f)
                        val scale = itemScales[index]
                        val visibilityDelayMillis = abs(index - nearestIndex) *
                            config.visibilityStaggerMillis
                        val itemX = galleryItemOffsetPx(
                            itemCenterPx = itemCentersPx[index],
                            focusCenterPx = focusCenterPx,
                            viewportWidthPx = viewportWidthPx,
                            itemSizePx = itemSizePx,
                        )

                        GalleryBottomBarItem(
                            item = item,
                            index = index,
                            visible = visibilityState.isVisible,
                            state = state,
                            selected = index == selectedIndex,
                            selectionProgress = selectionProgress,
                            scale = scale,
                            config = config,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .focusRequester(focusRequesters[index])
                                .focusProperties {
                                    next = focusRequesters.getOrNull(index + 1) ?: FocusRequester.Default
                                    previous = focusRequesters.getOrNull(index - 1) ?: FocusRequester.Default
                                }
                                .onPreviewKeyEvent { event ->
                                    val step = if (layoutDirection == LayoutDirection.Rtl) -1 else 1
                                    val target = when (event.key) {
                                        Key.DirectionRight -> index + step
                                        Key.DirectionLeft -> index - step
                                        Key.MoveHome -> 0
                                        Key.MoveEnd -> items.lastIndex
                                        else -> return@onPreviewKeyEvent false
                                    }.coerceIn(items.indices)
                                    if (event.type == KeyEventType.KeyDown) {
                                        revealIndex = target
                                        focusRequesters[target].requestFocus()
                                    }
                                    true
                                }
                                .offset {
                                    IntOffset(
                                        x = itemX.roundToInt(),
                                        y = (-selectedBottomOffsetPx *
                                            (1f - selectionProgress)).roundToInt(),
                                    )
                                }
                                .animateEnterExit(
                                    enter = galleryVisibilityEnter(visibilityConfig, visibilityDelayMillis),
                                    exit = galleryVisibilityExit(visibilityConfig, visibilityDelayMillis),
                                ),
                            contentDescription = contentDescription(item),
                            onSelect = {
                                revealIndex = index
                                state.select(index)
                                onItemSelected(item, index)
                            },
                            onFocused = { revealIndex = index },
                            onItemHover = onItemHover,
                            itemContent = itemContent,
                        )
                    }
                }
            }
        }
    }
}

// Keep the Gallery stagger and slide entrance character while matching the shared
// DOWN contract: distance is a fraction of the animated item's own height.
private fun galleryVisibilityEnter(config: BottomBarVisibilityConfig, delayMillis: Int): EnterTransition {
    if (config.animation == BottomBarVisibilityAnimation.NONE || config.durationMillis == 0) {
        return EnterTransition.None
    }
    val spec = tween<Float>(config.durationMillis, delayMillis)
    val slide = slideInVertically(
        animationSpec = tween(config.durationMillis, delayMillis, GalleryVisibilityEnterEasing),
        initialOffsetY = { (it * config.slideDistanceFraction).roundToInt() },
    )
    return when (config.animation) {
        BottomBarVisibilityAnimation.NONE -> EnterTransition.None
        BottomBarVisibilityAnimation.FADE -> fadeIn(spec)
        BottomBarVisibilityAnimation.SLIDE -> slide
        BottomBarVisibilityAnimation.SCALE -> scaleIn(spec, initialScale = config.initialScale)
        BottomBarVisibilityAnimation.FADE_SLIDE -> fadeIn(spec) + slide
        BottomBarVisibilityAnimation.SCALE_SLIDE -> scaleIn(spec, initialScale = config.initialScale) + slide
    }
}

private fun galleryVisibilityExit(config: BottomBarVisibilityConfig, delayMillis: Int): ExitTransition {
    if (config.animation == BottomBarVisibilityAnimation.NONE || config.durationMillis == 0) {
        return ExitTransition.None
    }
    val spec = tween<Float>(config.durationMillis, delayMillis)
    val slide = slideOutVertically(
        animationSpec = tween(config.durationMillis, delayMillis),
        targetOffsetY = { (it * config.slideDistanceFraction).roundToInt() },
    )
    return when (config.animation) {
        BottomBarVisibilityAnimation.NONE -> ExitTransition.None
        BottomBarVisibilityAnimation.FADE -> fadeOut(spec)
        BottomBarVisibilityAnimation.SLIDE -> slide
        BottomBarVisibilityAnimation.SCALE -> scaleOut(spec, targetScale = config.initialScale)
        BottomBarVisibilityAnimation.FADE_SLIDE -> fadeOut(spec) + slide
        BottomBarVisibilityAnimation.SCALE_SLIDE -> scaleOut(spec, targetScale = config.initialScale) + slide
    }
}

private val GalleryVisibilityEnterEasing = Easing { fraction ->
    val shiftedFraction = fraction - 1f
    1f + 2.70158f * shiftedFraction * shiftedFraction * shiftedFraction +
        1.70158f * shiftedFraction * shiftedFraction
}

@Composable
private fun <T> GalleryBottomBarItem(
    item: T,
    index: Int,
    visible: Boolean,
    state: GalleryBarState,
    selected: Boolean,
    selectionProgress: Float,
    scale: Float,
    config: GalleryBarConfig,
    modifier: Modifier,
    contentDescription: String?,
    onSelect: () -> Unit,
    onFocused: () -> Unit,
    onItemHover: (T, Int, Boolean) -> Unit,
    itemContent: @Composable BoxScope.(T, GalleryBarItemVisualState) -> Unit,
) {
    val interactionSource = remember(item) { MutableInteractionSource() }
    val hovered by compositionKey(interactionSource) { interactionSource.collectIsHoveredAsState() }
    val focused by compositionKey(interactionSource) { interactionSource.collectIsFocusedAsState() }
    val selectedScale = config.selectedItemSize.value / config.itemSize.value
    val localSelectedRadius = config.selectedCornerRadius / selectedScale
    val cornerRadius = lerp(config.cornerRadius, localSelectedRadius, selectionProgress)
    val shape = RoundedCornerShape(cornerRadius)
    val frameWidth = config.frameWidth / scale
    val innerShape = RoundedCornerShape((cornerRadius - frameWidth).coerceAtLeast(0.dp))
    val descriptionModifier = if (contentDescription == null) {
        Modifier
    } else {
        Modifier.semantics { this.contentDescription = contentDescription }
    }

    // A keyed item can retain focus while its index changes after a reorder.
    LaunchedEffect(focused, index) {
        if (focused) onFocused()
    }

    val currentOnHover by rememberUpdatedState(onItemHover)
    DisposableEffect(hovered && visible, item, index, state) {
        val entered = hovered && visible
        if (entered) {
            currentOnHover(item, index, true)
        }
        onDispose {
            if (entered) {
                currentOnHover(item, index, false)
            }
        }
    }
    // Selection responds to pointer entry, not index/state-owner lifecycle refreshes.
    LaunchedEffect(hovered && visible) {
        if (hovered && visible && config.selectOnHover && !selected) onSelect()
    }

    Box(
        modifier = modifier
            .size(config.itemSize)
            .zIndex(scale)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0.5f, 1f)
            }
            .clip(shape)
            .then(if (focused) Modifier.border(2.dp / scale, config.frameColor, shape) else Modifier)
            .then(descriptionModifier)
            .hoverable(interactionSource)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onSelect,
            ),
    ) {
        itemContent(
            item,
            GalleryBarItemVisualState(
                selected = selected,
                hovered = hovered,
                selectionProgress = selectionProgress,
            ),
        )

        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer { alpha = selectionProgress }
                .border(frameWidth, config.frameColor, shape)
                .padding(frameWidth)
                .border(config.haloWidth / scale, config.haloColor, innerShape),
        )
    }
}

internal fun gallerySelectionProgress(
    itemCenterPx: Float,
    viewportCenterPx: Float,
    itemStepPx: Float,
): Float {
    if (itemStepPx <= 0f) return 0f
    return (1f - abs(itemCenterPx - viewportCenterPx) / itemStepPx).coerceIn(0f, 1f)
}

internal fun galleryItemOffsetPx(
    itemCenterPx: Float,
    focusCenterPx: Float,
    viewportWidthPx: Float,
    itemSizePx: Float,
): Float = viewportWidthPx / 2f - itemSizePx / 2f + itemCenterPx - focusCenterPx

internal fun galleryItemCentersPx(
    scales: List<Float>,
    itemSizePx: Float,
    itemSpacingPx: Float,
): List<Float> {
    if (scales.isEmpty()) return emptyList()
    val centers = MutableList(scales.size) { 0f }
    for (index in 1 until scales.size) {
        val previousHalfWidth = itemSizePx * scales[index - 1] / 2f
        val currentHalfWidth = itemSizePx * scales[index] / 2f
        centers[index] = centers[index - 1] +
            previousHalfWidth + itemSpacingPx + currentHalfWidth
    }
    return centers
}

internal fun galleryItemScale(
    distanceSteps: Float,
    selectedScale: Float,
    neighborScale: Float,
): Float {
    val resolvedSelectedScale = selectedScale.coerceAtLeast(1f)
    val resolvedNeighborScale = neighborScale.coerceIn(1f, resolvedSelectedScale)
    return when {
        distanceSteps <= 0f -> resolvedSelectedScale
        distanceSteps < 1f -> {
            resolvedSelectedScale +
                (resolvedNeighborScale - resolvedSelectedScale) * distanceSteps
        }
        distanceSteps < 2f -> {
            resolvedNeighborScale +
                (1f - resolvedNeighborScale) * (distanceSteps - 1f)
        }
        else -> 1f
    }
}
