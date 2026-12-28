package org.mejdi14.tinyGlide.bottombar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import org.mejdi14.tinyGlide.animation.getEnterTransition
import org.mejdi14.tinyGlide.animation.getExitTransition
import org.mejdi14.tinyGlide.data.TinyGlideChildrenLayout
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.data.TinyGlideItemPosition
import org.mejdi14.tinyGlide.data.TinyGlideItemVisualState
import org.mejdi14.tinyGlide.data.TinyGlideState
import org.mejdi14.tinyGlide.enum.TinyGlideChildrenPlacement
import org.mejdi14.tinyGlide.enum.TinyGlideOrientation
import org.mejdi14.tinyGlide.enum.TinyGlideVerticalSide
import org.mejdi14.tinyGlide.helper.scheduleHoverExit

private data class TinyGlideRenderedGroup(
    val item: TinyGlideItem,
    val parentIndex: Int,
    val parentBounds: Rect,
)

@Composable
internal fun BoxScope.SubItemsComposable(
    state: TinyGlideState,
    selectedParentBounds: Rect?,
    parents: List<TinyGlideItem>,
    input: TinyGlideInput,
    scope: CoroutineScope,
    orientation: TinyGlideOrientation,
    verticalSide: TinyGlideVerticalSide,
    childrenPlacement: TinyGlideChildrenPlacement,
    edgePadding: Dp,
    containerSize: IntSize,
    closeOnItemSelect: Boolean,
    childrenLayout: TinyGlideChildrenLayout,
    customChildrenContent: TinyGlideCustomChildrenContent?,
    showCustomChildrenContent: (TinyGlideItem) -> Boolean,
    childContent: TinyGlideItemContent,
) {
    val currentParentIndex = parents.indexOfFirst { it.key == state.expandedKey }
    val currentItem = parents.getOrNull(currentParentIndex)
    val requestedGroup = if (
        currentItem != null && selectedParentBounds != null
    ) {
        TinyGlideRenderedGroup(currentItem, currentParentIndex, selectedParentBounds)
    } else {
        null
    }
    var displayedGroup by remember { mutableStateOf(requestedGroup) }
    var outgoingGroup by remember { mutableStateOf<TinyGlideRenderedGroup?>(null) }
    var displayedVisible by remember { mutableStateOf(requestedGroup != null) }
    LaunchedEffect(requestedGroup?.item?.key) {
        if (requestedGroup == null) {
            displayedVisible = false
            outgoingGroup = null
        } else if (displayedGroup?.item?.key == requestedGroup.item.key) {
            displayedGroup = requestedGroup
            displayedVisible = true
        } else {
            val groupFinishingExit = outgoingGroup ?: displayedGroup
            if (displayedVisible) {
                outgoingGroup = displayedGroup
            }
            displayedGroup = requestedGroup
            displayedVisible = false
            val exitDuration = groupFinishingExit
                ?.item
                ?.animation
                ?.childDisappearanceDurationMillis
                ?.toLong()
                ?: 0L
            val overlapDelay = exitDuration / 2
            delay(overlapDelay)
            displayedVisible = true
            delay(exitDuration - overlapDelay)
            if (outgoingGroup?.item?.key == groupFinishingExit?.item?.key) {
                outgoingGroup = null
            }
        }
    }
    SideEffect {
        if (requestedGroup != null && displayedGroup?.item?.key == requestedGroup.item.key) {
            displayedGroup = requestedGroup
        }
    }

    outgoingGroup?.let { group ->
        key("outgoing", group.item.key) {
            TinyGlideChildrenGroup(
                group = group,
                contentVisible = false,
                initiallyVisible = true,
                state = state,
                input = input,
                scope = scope,
                orientation = orientation,
                verticalSide = verticalSide,
                childrenPlacement = childrenPlacement,
                edgePadding = edgePadding,
                containerSize = containerSize,
                closeOnItemSelect = closeOnItemSelect,
                childrenLayout = childrenLayout,
                customChildrenContent = customChildrenContent,
                showCustomChildrenContent = showCustomChildrenContent,
                childContent = childContent,
            )
        }
    }
    displayedGroup?.let { group ->
        key("displayed", group.item.key) {
            TinyGlideChildrenGroup(
                group = requestedGroup?.takeIf { it.item.key == group.item.key } ?: group,
                contentVisible = displayedVisible && requestedGroup?.item?.key == group.item.key,
                initiallyVisible = displayedVisible,
                state = state,
                input = input,
                scope = scope,
                orientation = orientation,
                verticalSide = verticalSide,
                childrenPlacement = childrenPlacement,
                edgePadding = edgePadding,
                containerSize = containerSize,
                closeOnItemSelect = closeOnItemSelect,
                childrenLayout = childrenLayout,
                customChildrenContent = customChildrenContent,
                showCustomChildrenContent = showCustomChildrenContent,
                childContent = childContent,
            )
        }
    }
}

@Composable
private fun BoxScope.TinyGlideChildrenGroup(
    group: TinyGlideRenderedGroup,
    contentVisible: Boolean,
    initiallyVisible: Boolean,
    state: TinyGlideState,
    input: TinyGlideInput,
    scope: CoroutineScope,
    orientation: TinyGlideOrientation,
    verticalSide: TinyGlideVerticalSide,
    childrenPlacement: TinyGlideChildrenPlacement,
    edgePadding: Dp,
    containerSize: IntSize,
    closeOnItemSelect: Boolean,
    childrenLayout: TinyGlideChildrenLayout,
    customChildrenContent: TinyGlideCustomChildrenContent?,
    showCustomChildrenContent: (TinyGlideItem) -> Boolean,
    childContent: TinyGlideItemContent,
) {
    val renderedItem = group.item
    val displayedParentIndex = group.parentIndex
    val displayedParentBounds = group.parentBounds
    val subItems = renderedItem.subTinyGlideItems.toList()
    val interactive = contentVisible && input.isVisible && renderedItem.interaction.enabled
    val menu = remember(input, renderedItem.key, interactive) {
        if (interactive) input.Menu(renderedItem.key) else null
    }
    DisposableEffect(menu) {
        onDispose { menu?.dispose() }
    }
    val layoutDirection = LocalLayoutDirection.current
    val resolvedPlacement = resolveTinyGlideChildrenPlacement(
        placement = childrenPlacement,
        orientation = orientation,
        verticalSide = verticalSide,
    )
    val childrenAreHorizontal = resolvedPlacement == TinyGlideChildrenPlacement.ABOVE ||
        resolvedPlacement == TinyGlideChildrenPlacement.BELOW
    val childrenAreOnLeft = when (resolvedPlacement) {
        TinyGlideChildrenPlacement.START -> layoutDirection == LayoutDirection.Ltr
        TinyGlideChildrenPlacement.END -> layoutDirection == LayoutDirection.Rtl
        else -> false
    }
    val horizontalRowAlignment = when (resolvedPlacement) {
        TinyGlideChildrenPlacement.ABOVE -> Alignment.Bottom
        TinyGlideChildrenPlacement.BELOW -> Alignment.Top
        else -> Alignment.CenterVertically
    }
    val verticalColumnAlignment = if (resolvedPlacement == TinyGlideChildrenPlacement.START) {
        Alignment.End
    } else {
        Alignment.Start
    }
    val groupTransformOrigin = when (resolvedPlacement) {
        TinyGlideChildrenPlacement.ABOVE -> TransformOrigin(0.5f, 1f)
        TinyGlideChildrenPlacement.BELOW -> TransformOrigin(0.5f, 0f)
        TinyGlideChildrenPlacement.START,
        TinyGlideChildrenPlacement.END,
        -> if (childrenAreOnLeft) {
            TransformOrigin(1f, 0.5f)
        } else {
            TransformOrigin(0f, 0.5f)
        }

        TinyGlideChildrenPlacement.AUTO -> TransformOrigin.Center
    }
    val density = LocalDensity.current
    val gridSize = tinyGlideGridSize(
        items = subItems,
        itemsPerLine = childrenLayout.itemsPerLine,
        childrenAreHorizontal = childrenAreHorizontal,
        lineSpacing = childrenLayout.lineSpacing,
    )
    val hasGrid = subItems.isNotEmpty()
    val hasCustomContent = customChildrenContent != null &&
        showCustomChildrenContent(renderedItem)
    val contentSpacing = if (hasGrid && hasCustomContent) {
        childrenLayout.customContentSpacing
    } else {
        0.dp
    }
    val baseGroupWidth = if (childrenAreHorizontal) {
        if (hasCustomContent) {
            maxOf(gridSize.width, childrenLayout.customContentSize.width)
        } else {
            gridSize.width
        }
    } else {
        gridSize.width +
            (if (hasCustomContent) childrenLayout.customContentSize.width else 0.dp) +
            contentSpacing
    }
    val baseGroupHeight = if (childrenAreHorizontal) {
        gridSize.height +
            (if (hasCustomContent) childrenLayout.customContentSize.height else 0.dp) +
            contentSpacing
    } else {
        if (hasCustomContent) {
            maxOf(gridSize.height, childrenLayout.customContentSize.height)
        } else {
            gridSize.height
        }
    }
    val parentLeft = with(density) { displayedParentBounds.left.toDp() }
    val parentTop = with(density) { displayedParentBounds.top.toDp() }
    val parentRight = with(density) { displayedParentBounds.right.toDp() }
    val parentBottom = with(density) { displayedParentBounds.bottom.toDp() }
    val parentCenterX = with(density) { displayedParentBounds.center.x.toDp() }
    val parentCenterY = with(density) { displayedParentBounds.center.y.toDp() }
    val containerWidth = with(density) { containerSize.width.toDp() }
    val containerHeight = with(density) { containerSize.height.toDp() }
    var measuredGroupSize by remember(renderedItem.key, resolvedPlacement, childrenLayout) {
        mutableStateOf(IntSize.Zero)
    }
    val groupWidth = if (measuredGroupSize.width > 0) {
        with(density) { measuredGroupSize.width.toDp() }
    } else {
        baseGroupWidth
    }
    val groupHeight = if (measuredGroupSize.height > 0) {
        with(density) { measuredGroupSize.height.toDp() }
    } else {
        baseGroupHeight
    }
    val parentGap = renderedItem.parentAndSubVerticalSeparationSpace
    val groupOffset = tinyGlideGroupOffset(
        placement = resolvedPlacement,
        childrenAreOnLeft = childrenAreOnLeft,
        parentLeft = parentLeft,
        parentTop = parentTop,
        parentRight = parentRight,
        parentBottom = parentBottom,
        parentCenterX = parentCenterX,
        parentCenterY = parentCenterY,
        parentGap = parentGap,
        groupWidth = groupWidth,
        groupHeight = groupHeight,
        containerWidth = containerWidth,
        containerHeight = containerHeight,
        edgePadding = edgePadding,
    )
    val childFocusRequesters = remember(renderedItem.key, subItems.map(TinyGlideItem::key)) {
        subItems.associate { it.key to FocusRequester() }
    }
    // Parent bounds are physical root coordinates. Do not mirror the offset again in RTL.
    val positionedModifier = Modifier
        .align(AbsoluteAlignment.TopLeft)
        .absoluteOffset(x = groupOffset.x, y = groupOffset.y)
    val visibilityState = remember(renderedItem.key) {
        MutableTransitionState(initiallyVisible)
    }
    SideEffect {
        visibilityState.targetState = contentVisible
    }

    Box(
        modifier = if (menu != null) {
            positionedModifier.hoverEffect { onHover ->
                val current = menu.currentParent(displayedParentIndex) ?: return@hoverEffect
                state.updateGroupHover(current, onHover)
                if (!onHover) {
                    state.scheduleHoverExit(
                        scope = scope,
                        item = current,
                        isCurrent = { menu.currentParent(displayedParentIndex) != null },
                    )
                }
            }
        } else {
            positionedModifier
        },
    ) {
        AnimatedVisibility(
            visibleState = visibilityState,
            enter = getEnterTransition(renderedItem.animation),
            exit = getExitTransition(
                renderedItem.animation,
                groupTransformOrigin,
            ),
        ) {
            val childItem: @Composable (Int, TinyGlideItem) -> Unit = { childIndex, item ->
                val enabled = menu != null && item.interaction.enabled
                val currentChild = { menu?.child(displayedParentIndex, item.key, childIndex) }
                val position = TinyGlideItemPosition(
                    parentIndex = displayedParentIndex,
                    childIndex = childIndex,
                )
                val isHovered = state.hoveredItem?.key == item.key && state.hoveredPosition == position
                val isFocused = state.focusedItem?.key == item.key && state.focusedPosition == position
                val childScale = if (isHovered || isFocused) {
                    item.animation.childHoverScale
                } else {
                    1f
                }
                val childSize = item.subItemSize ?: DpSize(item.size, item.size)
                val animatedChildWidth by animateDpAsState(
                    targetValue = childSize.width * childScale,
                    animationSpec = tween(
                        durationMillis = item.animation.childHoverDurationMillis,
                        easing = item.animation.childHoverEasing,
                    ),
                )
                val animatedChildHeight by animateDpAsState(
                    targetValue = childSize.height * childScale,
                    animationSpec = tween(
                        durationMillis = item.animation.childHoverDurationMillis,
                        easing = item.animation.childHoverEasing,
                    ),
                )
                val interactionSource = remember(item.key) { MutableInteractionSource() }
                val spacingModifier = if (childrenAreHorizontal) {
                    Modifier.width(item.itemSeparationSpace)
                } else {
                    Modifier.height(item.itemSeparationSpace)
                }
                val activate: () -> Unit = {
                    menu?.activate(displayedParentIndex, item.key, childIndex, closeOnItemSelect)
                }
                val itemsPerLine = childrenLayout.itemsPerLine.coerceAtMost(subItems.size)
                val moveFocus = { nextIndex: Int? ->
                    val step = nextIndex?.minus(childIndex)
                    val target = if (nextIndex != null && step != null && step != 0) {
                        generateSequence(nextIndex) { it + step }
                            .takeWhile {
                                it in subItems.indices &&
                                    (nextIndex / itemsPerLine != childIndex / itemsPerLine ||
                                        it / itemsPerLine == childIndex / itemsPerLine)
                            }
                            .firstOrNull { subItems[it].interaction.enabled }
                    } else null
                    val targetKey = target?.let { subItems[it].key }
                    if (target != null && targetKey != null &&
                        menu?.child(displayedParentIndex, targetKey, target) != null
                    ) {
                        childFocusRequesters[targetKey]?.requestFocus() == true
                    } else {
                        false
                    }
                }
                val positionInLine = childIndex % itemsPerLine
                val previousInLine = if (positionInLine > 0) childIndex - 1 else null
                val nextInLine = if (
                    positionInLine < itemsPerLine - 1 && childIndex < subItems.lastIndex
                ) {
                    childIndex + 1
                } else {
                    null
                }
                val previousLine = (childIndex - itemsPerLine).takeIf { it >= 0 }
                val nextLine = (childIndex + itemsPerLine).takeIf { it <= subItems.lastIndex }
                Spacer(spacingModifier)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(animatedChildWidth, animatedChildHeight)
                        .background(item.backgroundColor, item.shape)
                        .hoverEffect { onHover ->
                            val current = currentChild() ?: return@hoverEffect
                            state.dispatchItemHover(current, onHover, parentKey = renderedItem.key)
                            if (onHover) {
                                state.hoverExitJob = null
                                state.updateHoveredItem(current, position)
                            } else if (
                                state.hoveredItem?.key == current.key && state.hoveredPosition == position
                            ) {
                                state.updateHoveredItem(null, null)
                            }
                        }
                        .focusRequester(childFocusRequesters.getValue(item.key))
                        .onFocusChanged { focusState ->
                            val current = currentChild() ?: return@onFocusChanged
                            if (focusState.isFocused) {
                                state.hoverExitJob = null
                                state.updateFocusedItem(current, position)
                            } else if (
                                state.focusedItem?.key == current.key && state.focusedPosition == position
                            ) {
                                state.updateFocusedItem(null, null)
                                state.scheduleHoverExit(scope, current, isCurrent = { currentChild() != null })
                            }
                        }
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown || currentChild() == null) {
                                false
                            } else {
                                when (event.key) {
                                    Key.Enter, Key.NumPadEnter, Key.Spacebar -> {
                                        activate()
                                        true
                                    }

                                    Key.Escape -> {
                                        state.dismiss()
                                        true
                                    }

                                    Key.DirectionLeft -> {
                                        val movesForward = layoutDirection == LayoutDirection.Rtl
                                        moveFocus(
                                            if (childrenAreHorizontal) {
                                                if (movesForward) nextInLine else previousInLine
                                            } else {
                                                if (movesForward) nextLine else previousLine
                                            },
                                        )
                                    }

                                    Key.DirectionRight -> {
                                        val movesForward = layoutDirection == LayoutDirection.Ltr
                                        moveFocus(
                                            if (childrenAreHorizontal) {
                                                if (movesForward) nextInLine else previousInLine
                                            } else {
                                                if (movesForward) nextLine else previousLine
                                            },
                                        )
                                    }

                                    Key.DirectionUp -> moveFocus(
                                        if (childrenAreHorizontal) previousLine else previousInLine,
                                    )

                                    Key.DirectionDown -> moveFocus(
                                        if (childrenAreHorizontal) nextLine else nextInLine,
                                    )
                                    else -> false
                                }
                            }
                        }
                        .semantics(mergeDescendants = true) {
                            item.icon.contentDescription?.let { contentDescription = it }
                            role = Role.Button
                        }
                        .clickable(
                            enabled = enabled,
                            interactionSource = interactionSource,
                            indication = null,
                            role = Role.Button,
                            onClick = activate,
                        )
                        .focusable(enabled = enabled, interactionSource = interactionSource),
                ) {
                    childContent(
                        item,
                        position,
                        TinyGlideItemVisualState(
                            isSelected = false,
                            isExpanded = false,
                            isHovered = isHovered,
                            isFocused = isFocused,
                            displaySize = minOf(animatedChildWidth, animatedChildHeight),
                        ),
                    )
                }
                Spacer(spacingModifier)
            }
            val indexedLines = subItems.withIndex().toList().chunked(
                childrenLayout.itemsPerLine.coerceAtLeast(1),
            )
            val grid: @Composable () -> Unit = {
                if (childrenAreHorizontal) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(childrenLayout.lineSpacing),
                    ) {
                        indexedLines.forEach { line ->
                            Row(verticalAlignment = horizontalRowAlignment) {
                                line.forEach { indexedItem ->
                                    key(indexedItem.value.key) {
                                        childItem(indexedItem.index, indexedItem.value)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(childrenLayout.lineSpacing),
                    ) {
                        indexedLines.forEach { line ->
                            Column(horizontalAlignment = verticalColumnAlignment) {
                                line.forEach { indexedItem ->
                                    key(indexedItem.value.key) {
                                        childItem(indexedItem.index, indexedItem.value)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            var customContentHovered by remember(renderedItem.key) { mutableStateOf(false) }
            val customContentScale = if (customContentHovered) {
                renderedItem.animation.childHoverScale
            } else {
                1f
            }
            val animatedCustomContentWidth by animateDpAsState(
                targetValue = childrenLayout.customContentSize.width * customContentScale,
                animationSpec = tween(
                    durationMillis = renderedItem.animation.childHoverDurationMillis,
                    easing = renderedItem.animation.childHoverEasing,
                ),
            )
            val animatedCustomContentHeight by animateDpAsState(
                targetValue = childrenLayout.customContentSize.height * customContentScale,
                animationSpec = tween(
                    durationMillis = renderedItem.animation.childHoverDurationMillis,
                    easing = renderedItem.animation.childHoverEasing,
                ),
            )
            val customContent: @Composable () -> Unit = {
                if (customChildrenContent != null && hasCustomContent) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(animatedCustomContentWidth, animatedCustomContentHeight)
                            .hoverEffect {
                                if (menu?.currentParent(displayedParentIndex) != null) customContentHovered = it
                            },
                    ) {
                        // Custom content may contain its own clickable controls.
                        if (menu != null) {
                            customChildrenContent(
                                renderedItem,
                                TinyGlideItemPosition(parentIndex = displayedParentIndex),
                            )
                        }
                    }
                }
            }
            // Measure the viewport outside both scroll modifiers so oversized rows, columns
            // and custom content keep their intrinsic size and remain reachable.
            val viewport = Modifier
                .sizeIn(maxWidth = groupOffset.maxWidth, maxHeight = groupOffset.maxHeight)
                .onSizeChanged { measuredGroupSize = it }
                .horizontalScroll(rememberScrollState(), enabled = interactive)
            // Separate nodes expose an independent scroll action on each axis.
            Box(viewport) {
                val vertical = Modifier.verticalScroll(rememberScrollState(), enabled = interactive)
                if (childrenAreHorizontal) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = vertical,
                    ) {
                        if (resolvedPlacement == TinyGlideChildrenPlacement.ABOVE) {
                            customContent()
                            if (hasGrid && hasCustomContent) {
                                Spacer(Modifier.height(childrenLayout.customContentSpacing))
                            }
                            grid()
                        } else {
                            grid()
                            if (hasGrid && hasCustomContent) {
                                Spacer(Modifier.height(childrenLayout.customContentSpacing))
                            }
                            customContent()
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = vertical,
                    ) {
                        if (resolvedPlacement == TinyGlideChildrenPlacement.START) {
                            customContent()
                            if (hasGrid && hasCustomContent) {
                                Spacer(Modifier.width(childrenLayout.customContentSpacing))
                            }
                            grid()
                        } else {
                            grid()
                            if (hasGrid && hasCustomContent) {
                                Spacer(Modifier.width(childrenLayout.customContentSpacing))
                            }
                            customContent()
                        }
                    }
                }
            }
        }
    }
}
