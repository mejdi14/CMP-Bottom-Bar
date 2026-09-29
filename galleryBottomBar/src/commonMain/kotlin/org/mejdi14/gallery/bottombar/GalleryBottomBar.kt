package org.mejdi14.gallery.bottombar

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key as compositionKey
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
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

    val selectedIndex = normalizedGalleryBarIndex(state.selectedIndex, items.size)
    var carouselPosition by remember(items.size) {
        mutableFloatStateOf((selectedIndex ?: 0).toFloat())
    }
    var isDragging by remember { mutableStateOf(false) }

    LaunchedEffect(selectedIndex, isDragging, items.size) {
        if (!isDragging && selectedIndex != null) {
            animate(
                initialValue = carouselPosition,
                targetValue = selectedIndex.toFloat(),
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
    LaunchedEffect(nearestIndex, isDragging) {
        if (isDragging && state.selectedIndex != nearestIndex) {
            state.select(nearestIndex)
            onItemSelected(items[nearestIndex], nearestIndex)
        }
    }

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
            val visibilitySlideDistancePx = with(density) {
                (config.selectedItemSize + config.selectedBottomOffset).roundToPx()
            }
            val visibilityDurationMillis = if (
                visibilityConfig.animation == BottomBarVisibilityAnimation.NONE
            ) {
                0
            } else {
                visibilityConfig.durationMillis
            }
            val visibilityStaggerMillis = if (
                visibilityConfig.animation == BottomBarVisibilityAnimation.NONE
            ) {
                0
            } else {
                config.visibilityStaggerMillis
            }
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
            val draggableState = rememberDraggableState { delta ->
                if (dragStepPx > 0f) {
                    carouselPosition = (
                        carouselPosition - delta / dragStepPx
                        ).coerceIn(0f, items.lastIndex.toFloat())
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(config.selectedItemSize + config.selectedBottomOffset)
                    .draggable(
                        state = draggableState,
                        orientation = Orientation.Horizontal,
                        onDragStarted = { isDragging = true },
                        onDragStopped = { velocity ->
                            val projectedPosition = if (dragStepPx > 0f) {
                                carouselPosition - velocity / (dragStepPx * 10f)
                            } else {
                                carouselPosition
                            }
                            val targetIndex = projectedPosition
                                .roundToInt()
                                .coerceIn(items.indices)
                            if (state.selectedIndex != targetIndex) {
                                state.select(targetIndex)
                                onItemSelected(items[targetIndex], targetIndex)
                            }
                            isDragging = false
                        },
                    ),
            ) {
                items.forEachIndexed { index, item ->
                    compositionKey(key?.invoke(item) ?: index) {
                        val distanceSteps = abs(index - carouselPosition)
                        val selectionProgress = (1f - distanceSteps).coerceIn(0f, 1f)
                        val scale = itemScales[index]
                        val visibilityDelayMillis = abs(index - nearestIndex) *
                            visibilityStaggerMillis
                        val itemX = galleryItemOffsetPx(
                            itemCenterPx = itemCentersPx[index],
                            focusCenterPx = focusCenterPx,
                            viewportWidthPx = viewportWidthPx,
                            itemSizePx = itemSizePx,
                        )

                        GalleryBottomBarItem(
                            item = item,
                            index = index,
                            selected = index == selectedIndex,
                            selectionProgress = selectionProgress,
                            scale = scale,
                            config = config,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset {
                                    IntOffset(
                                        x = itemX.roundToInt(),
                                        y = (-selectedBottomOffsetPx *
                                            (1f - selectionProgress)).roundToInt(),
                                    )
                                }
                                .animateEnterExit(
                                    enter = slideInVertically(
                                        animationSpec = tween(
                                            durationMillis = visibilityDurationMillis,
                                            delayMillis = visibilityDelayMillis,
                                            easing = GalleryVisibilityEnterEasing,
                                        ),
                                        initialOffsetY = { visibilitySlideDistancePx },
                                    ),
                                    exit = slideOutVertically(
                                        animationSpec = tween(
                                            durationMillis = visibilityDurationMillis,
                                            delayMillis = visibilityDelayMillis,
                                        ),
                                        targetOffsetY = { visibilitySlideDistancePx },
                                    ),
                                ),
                            contentDescription = contentDescription(item),
                            onSelect = {
                                state.select(index)
                                onItemSelected(item, index)
                            },
                            onItemHover = onItemHover,
                            itemContent = itemContent,
                        )
                    }
                }
            }
        }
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
    selected: Boolean,
    selectionProgress: Float,
    scale: Float,
    config: GalleryBarConfig,
    modifier: Modifier,
    contentDescription: String?,
    onSelect: () -> Unit,
    onItemHover: (T, Int, Boolean) -> Unit,
    itemContent: @Composable BoxScope.(T, GalleryBarItemVisualState) -> Unit,
) {
    val interactionSource = remember(item) { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    var wasHovered by remember(item) { mutableStateOf(false) }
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

    LaunchedEffect(hovered) {
        if (hovered != wasHovered) {
            wasHovered = hovered
            onItemHover(item, index, hovered)
            if (hovered && config.selectOnHover && !selected) onSelect()
        }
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
