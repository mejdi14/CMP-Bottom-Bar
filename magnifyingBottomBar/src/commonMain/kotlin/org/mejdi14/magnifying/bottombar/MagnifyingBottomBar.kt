package org.mejdi14.magnifying.bottombar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key as compositionKey
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.PI
import kotlin.math.cos
import kotlinx.coroutines.launch
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityDirection
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState

@Composable
fun <T> MagnifyingBottomBar(
    items: List<T>,
    modifier: Modifier = Modifier,
    state: MagnifyingBarState = rememberMagnifyingBarState(),
    config: MagnifyingBarConfig = MagnifyingBarConfig(),
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
    key: ((T) -> Any)? = null,
    label: (T) -> String,
    isOpen: (T, Int) -> Boolean = { _, _ -> false },
    onItemClick: (T, Int) -> Unit = { _, _ -> },
    onItemHover: (T, Int) -> Unit = { _, _ -> },
    onItemExit: (T, Int) -> Unit = { _, _ -> },
    itemContent: @Composable BoxScope.(T, MagnifyingBarItemVisualState) -> Unit,
) {
    if (items.isEmpty()) return

    val itemSnapshot = items.toList()
    var pointerX by remember(state, visibilityState.isVisible, itemSnapshot) {
        mutableStateOf<Float?>(null)
    }
    DisposableEffect(state, visibilityState.isVisible, itemSnapshot) {
        onDispose { state.magnifiedIndex = null }
    }
    val scrollState = rememberScrollState()
    LaunchedEffect(scrollState.isScrollInProgress) {
        if (scrollState.isScrollInProgress) pointerX = null
    }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val baseSizePx = with(density) { config.baseItemSize.toPx() }
    val spacingPx = with(density) { config.itemSpacing.toPx() }
    val paddingPx = with(density) { config.containerPadding.toPx() }
    val effectWidthPx = with(density) { config.effectWidth.toPx() }
    val targetScales = items.indices.map { index ->
        magnifyingTargetScale(
            index = index,
            pointerX = pointerX?.minus(paddingPx),
            baseItemSize = baseSizePx,
            itemSpacing = spacingPx,
            effectWidth = effectWidthPx,
            maxScale = config.maxScale,
        )
    }
    val scales = targetScales.map { targetScale ->
        val scale by animateFloatAsState(
            targetValue = targetScale,
            animationSpec = spring(
                dampingRatio = config.animationDampingRatio,
                stiffness = config.animationStiffness,
            ),
        )
        scale
    }
    val magnifiedIndex = pointerX?.let {
        targetScales.indices
            .maxByOrNull { index -> targetScales[index] }
            ?.takeIf { index -> targetScales[index] > 1.001f }
    }
    LaunchedEffect(state, magnifiedIndex) {
        state.magnifiedIndex = magnifiedIndex
    }

    val scaledSizes = scales.map { config.baseItemSize * it }
    val itemOffsets = magnifyingItemOffsets(
        scaledSizes = scaledSizes,
        itemSpacing = config.itemSpacing,
        padding = config.containerPadding,
    )
    val contentWidth = scaledSizes.fold(0.dp) { total, size -> total + size } +
        config.itemSpacing * (items.size - 1) +
        config.containerPadding * 2
    val backgroundHeight = config.baseItemSize + config.containerPadding * 2
    // Scrolling clips its viewport. Keep the full magnified bounce inside that viewport.
    val layoutHeight = config.baseItemSize * (config.maxScale + config.bounceHeightFraction) +
        config.containerPadding * 2

    AnimatedBottomBarVisibility(
        state = visibilityState,
        modifier = modifier,
        config = visibilityConfig,
        direction = BottomBarVisibilityDirection.DOWN,
    ) {
        Box(Modifier.horizontalScroll(scrollState)) {
            Box(
                modifier = Modifier
                    .width(contentWidth)
                    .height(layoutHeight)
                    .magnifyingPointerInput(
                        // Pointer input belongs to the scroll content, so x already includes
                        // the scroll displacement. Offsets and scale centers run from start.
                        onMove = { x ->
                            if (visibilityState.isVisible && !scrollState.isScrollInProgress) {
                                pointerX = if (layoutDirection == LayoutDirection.Rtl) {
                                    with(density) { contentWidth.toPx() } - x
                                } else x
                            }
                        },
                        onExit = {
                            pointerX = null
                            state.magnifiedIndex = null
                        },
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .width(contentWidth)
                        .height(backgroundHeight)
                        .shadow(config.elevation, config.containerShape)
                        .clip(config.containerShape)
                        .background(config.containerColor)
                        .border(1.dp, config.borderColor, config.containerShape),
                )
                items.forEachIndexed { index, item ->
                    compositionKey(key?.invoke(item) ?: index) {
                        MagnifyingBottomBarItem(
                            item = item,
                            index = index,
                            visible = visibilityState.isVisible,
                            description = label(item),
                            scale = scales[index],
                            itemSize = scaledSizes[index],
                            itemOffset = itemOffsets[index],
                            open = isOpen(item, index),
                            magnified = magnifiedIndex == index,
                            state = state,
                            config = config,
                            onClick = { onItemClick(item, index) },
                            onItemHover = onItemHover,
                            onItemExit = onItemExit,
                            itemContent = itemContent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> BoxScope.MagnifyingBottomBarItem(
    item: T,
    index: Int,
    visible: Boolean,
    description: String,
    scale: Float,
    itemSize: Dp,
    itemOffset: Dp,
    open: Boolean,
    magnified: Boolean,
    state: MagnifyingBarState,
    config: MagnifyingBarConfig,
    onClick: () -> Unit,
    onItemHover: (T, Int) -> Unit,
    onItemExit: (T, Int) -> Unit,
    itemContent: @Composable BoxScope.(T, MagnifyingBarItemVisualState) -> Unit,
) {
    val interactionSource = remember(item) { MutableInteractionSource() }
    val hovered by compositionKey(interactionSource) { interactionSource.collectIsHoveredAsState() }
    val focused by compositionKey(interactionSource) { interactionSource.collectIsFocusedAsState() }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val bounceOffset = remember(item) { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(focused, itemSize, itemOffset) {
        if (focused) bringIntoViewRequester.bringIntoView()
    }

    val currentOnHover by rememberUpdatedState(onItemHover)
    val currentOnExit by rememberUpdatedState(onItemExit)
    DisposableEffect(hovered && visible, item, index, state) {
        val entered = hovered && visible
        if (entered) {
            state.hoveredIndex = index
            currentOnHover(item, index)
        }
        onDispose {
            if (entered) {
                if (state.hoveredIndex == index) state.hoveredIndex = null
                currentOnExit(item, index)
            }
        }
    }

    Box(
        modifier = Modifier
            .align(Alignment.BottomStart)
            .offset(
                x = itemOffset,
                y = -config.containerPadding + bounceOffset.value.dp,
            )
            .size(itemSize)
            .zIndex(scale * 10f)
            .then(if (focused) Modifier.border(2.dp, config.openIndicatorColor, CircleShape) else Modifier)
            .bringIntoViewRequester(bringIntoViewRequester)
            .semantics { contentDescription = description }
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    coroutineScope.launch {
                        bounceOffset.animateTo(
                            targetValue = -config.baseItemSize.value * config.bounceHeightFraction,
                            animationSpec = tween(config.bounceUpMillis),
                        )
                        bounceOffset.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(config.bounceDownMillis),
                        )
                    }
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        itemContent(
            item,
            MagnifyingBarItemVisualState(
                scale = scale,
                hovered = hovered,
                magnified = magnified,
                open = open,
            ),
        )
        if (open) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = config.openIndicatorOffset)
                    .size(config.openIndicatorSize)
                    .background(config.openIndicatorColor, CircleShape),
            )
        }
    }
}

internal fun magnifyingTargetScale(
    index: Int,
    pointerX: Float?,
    baseItemSize: Float,
    itemSpacing: Float,
    effectWidth: Float,
    maxScale: Float,
): Float {
    if (pointerX == null) return 1f
    val center = index * (baseItemSize + itemSpacing) + baseItemSize / 2f
    val minX = pointerX - effectWidth / 2f
    val maxX = pointerX + effectWidth / 2f
    if (center < minX || center > maxX) return 1f
    val theta = ((center - minX) / effectWidth) * 2f * PI.toFloat()
    val influence = (1f - cos(theta)) / 2f
    return 1f + influence * (maxScale - 1f)
}

internal fun magnifyingItemOffsets(
    scaledSizes: List<Dp>,
    itemSpacing: Dp,
    padding: Dp,
): List<Dp> {
    var current = padding
    return scaledSizes.map { size ->
        val offset = current
        current += size + itemSpacing
        offset
    }
}
