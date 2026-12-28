package org.mejdi14.tinyGlide.bottombar

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.data.TinyGlideItemPosition
import org.mejdi14.tinyGlide.data.TinyGlideItemVisualState
import org.mejdi14.tinyGlide.data.TinyGlideChildrenLayout
import org.mejdi14.tinyGlide.data.TinyGlideDockConfig
import org.mejdi14.tinyGlide.data.TinyGlideDockEdge
import org.mejdi14.tinyGlide.data.TinyGlideDockState
import org.mejdi14.tinyGlide.data.rememberTinyGlideDockState
import org.mejdi14.tinyGlide.data.TinyGlideState
import org.mejdi14.tinyGlide.data.rememberTinyGlideState
import org.mejdi14.tinyGlide.enum.TinyGlideChildrenPlacement
import org.mejdi14.tinyGlide.enum.TinyGlideOrientation
import org.mejdi14.tinyGlide.enum.TinyGlideVerticalSide
import org.mejdi14.tinyGlide.helper.handleHoverAction
import org.mejdi14.tinyGlide.helper.scheduleHoverExit
import org.mejdi14.tinyGlide.listeners.TinyGlideActionListener
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityDirection
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState

/**
 * A row (or column) of items that glide larger on hover and fan out their children.
 *
 * Supply stable, nonblank keys unique among siblings. Keyboard navigation follows the
 * current layout direction and skips disabled items. Children act as repeatable commands
 * when [closeOnItemSelect] is false.
 *
 * Set [dock] to let people long-press the strip and drag it to another edge; [dockState]
 * then holds where it sits, overriding [orientation] and [verticalSide], and [onDock]
 * reports each move. With docking on, the bar places itself inside [parentModifier]'s
 * bounds, so give it the whole area it may move around in.
 */
@Composable
fun TinyGlideBottomBar(
    bottomBarItems: List<TinyGlideItem>,
    parentModifier: Modifier,
    tinyGlideActionListener: TinyGlideActionListener,
    state: TinyGlideState = rememberTinyGlideState(),
    orientation: TinyGlideOrientation = TinyGlideOrientation.HORIZONTAL,
    verticalSide: TinyGlideVerticalSide = TinyGlideVerticalSide.END,
    childrenPlacement: TinyGlideChildrenPlacement = TinyGlideChildrenPlacement.AUTO,
    edgePadding: Dp = 5.dp,
    closeOnItemSelect: Boolean = true,
    childrenLayout: TinyGlideChildrenLayout = TinyGlideChildrenLayout(),
    customChildrenContent: TinyGlideCustomChildrenContent? = null,
    showCustomChildrenContent: (TinyGlideItem) -> Boolean = { true },
    parentContent: TinyGlideItemContent = { item, _, visualState ->
        TinyGlideDefaultParentContent(item, visualState)
    },
    childContent: TinyGlideItemContent = { item, _, visualState ->
        TinyGlideDefaultChildContent(item, visualState)
    },
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
    dock: TinyGlideDockConfig? = null,
    dockState: TinyGlideDockState = rememberTinyGlideDockState(
        TinyGlideDockEdge.of(orientation, verticalSide),
    ),
    onDock: (edge: TinyGlideDockEdge) -> Unit = {},
) {
    if (dock == null) {
        TinyGlideBar(
            bottomBarItems = bottomBarItems,
            parentModifier = parentModifier,
            tinyGlideActionListener = tinyGlideActionListener,
            state = state,
            orientation = orientation,
            verticalSide = verticalSide,
            childrenPlacement = childrenPlacement,
            edgePadding = edgePadding,
            closeOnItemSelect = closeOnItemSelect,
            childrenLayout = childrenLayout,
            customChildrenContent = customChildrenContent,
            showCustomChildrenContent = showCustomChildrenContent,
            parentContent = parentContent,
            childContent = childContent,
            visibilityState = visibilityState,
            visibilityConfig = visibilityConfig,
            stripModifier = Modifier,
        )
        return
    }
    DockableTinyGlideBar(
        bottomBarItems = bottomBarItems,
        modifier = parentModifier,
        dock = dock,
        dockState = dockState,
        visibilityState = visibilityState,
        onDock = onDock,
        selectedItem = state.selectedItem,
        edgePadding = edgePadding,
        parentContent = parentContent,
    ) { edge, dockHandle ->
        TinyGlideBar(
            bottomBarItems = bottomBarItems,
            parentModifier = Modifier,
            tinyGlideActionListener = tinyGlideActionListener,
            state = state,
            orientation = edge.orientation,
            verticalSide = edge.verticalSide,
            childrenPlacement = childrenPlacement,
            edgePadding = edgePadding,
            closeOnItemSelect = closeOnItemSelect,
            childrenLayout = childrenLayout,
            customChildrenContent = customChildrenContent,
            showCustomChildrenContent = showCustomChildrenContent,
            parentContent = parentContent,
            childContent = childContent,
            visibilityState = visibilityState,
            visibilityConfig = visibilityConfig,
            stripModifier = dockHandle,
        )
    }
}

/** The signature before docking, kept so code built against earlier releases still links. */
@Deprecated("Kept for binary compatibility", level = DeprecationLevel.HIDDEN)
@Composable
fun TinyGlideBottomBar(
    bottomBarItems: List<TinyGlideItem>,
    parentModifier: Modifier,
    tinyGlideActionListener: TinyGlideActionListener,
    state: TinyGlideState = rememberTinyGlideState(),
    orientation: TinyGlideOrientation = TinyGlideOrientation.HORIZONTAL,
    verticalSide: TinyGlideVerticalSide = TinyGlideVerticalSide.END,
    childrenPlacement: TinyGlideChildrenPlacement = TinyGlideChildrenPlacement.AUTO,
    edgePadding: Dp = 5.dp,
    closeOnItemSelect: Boolean = true,
    childrenLayout: TinyGlideChildrenLayout = TinyGlideChildrenLayout(),
    customChildrenContent: TinyGlideCustomChildrenContent? = null,
    showCustomChildrenContent: (TinyGlideItem) -> Boolean = { true },
    parentContent: TinyGlideItemContent = { item, _, visualState ->
        TinyGlideDefaultParentContent(item, visualState)
    },
    childContent: TinyGlideItemContent = { item, _, visualState ->
        TinyGlideDefaultChildContent(item, visualState)
    },
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
) {
    TinyGlideBar(
        bottomBarItems = bottomBarItems,
        parentModifier = parentModifier,
        tinyGlideActionListener = tinyGlideActionListener,
        state = state,
        orientation = orientation,
        verticalSide = verticalSide,
        childrenPlacement = childrenPlacement,
        edgePadding = edgePadding,
        closeOnItemSelect = closeOnItemSelect,
        childrenLayout = childrenLayout,
        customChildrenContent = customChildrenContent,
        showCustomChildrenContent = showCustomChildrenContent,
        parentContent = parentContent,
        childContent = childContent,
        visibilityState = visibilityState,
        visibilityConfig = visibilityConfig,
        stripModifier = Modifier,
    )
}

@Composable
private fun TinyGlideBar(
    bottomBarItems: List<TinyGlideItem>,
    parentModifier: Modifier,
    tinyGlideActionListener: TinyGlideActionListener,
    state: TinyGlideState,
    orientation: TinyGlideOrientation,
    verticalSide: TinyGlideVerticalSide,
    childrenPlacement: TinyGlideChildrenPlacement,
    edgePadding: Dp,
    closeOnItemSelect: Boolean,
    childrenLayout: TinyGlideChildrenLayout,
    customChildrenContent: TinyGlideCustomChildrenContent?,
    showCustomChildrenContent: (TinyGlideItem) -> Boolean,
    parentContent: TinyGlideItemContent,
    childContent: TinyGlideItemContent,
    visibilityState: BottomBarVisibilityState,
    visibilityConfig: BottomBarVisibilityConfig,
    stripModifier: Modifier,
) {
    val visibilityDirection = when (orientation) {
        TinyGlideOrientation.HORIZONTAL -> BottomBarVisibilityDirection.DOWN
        TinyGlideOrientation.VERTICAL -> when (verticalSide) {
            TinyGlideVerticalSide.START -> BottomBarVisibilityDirection.START
            TinyGlideVerticalSide.END -> BottomBarVisibilityDirection.END
        }
    }

    AnimatedBottomBarVisibility(
        state = visibilityState,
        modifier = parentModifier,
        config = visibilityConfig,
        direction = visibilityDirection,
    ) {
        // Keep lazy indices paired with the list used to compose this frame.
        val parents = bottomBarItems.map { parent ->
            val children = parent.subTinyGlideItems
            if (children is SnapshotStateList) parent.copy(subTinyGlideItems = children.toList()) else parent
        }
        val visible = visibilityState.isVisible
        val lazyListState = rememberLazyListState()
        val input = remember(state, visibilityState) { TinyGlideInput(state, visibilityState) }
        val itemBounds = remember(state, orientation) { mutableStateMapOf<String, Rect>() }
        val containerPosition = remember { mutableStateOf(Offset.Zero) }
        val containerSize = remember { mutableStateOf(IntSize.Zero) }
        val scope = rememberCoroutineScope()
        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val orientationModifier = Modifier.fillMaxSize()

        SideEffect {
            input.items = bottomBarItems
            state.attach(parents, input, tinyGlideActionListener) { index ->
                lazyListState.animateScrollToItem(index)
            }
            if (!visible) state.clearInput()
        }
        DisposableEffect(input, orientation, isRtl, visible, parents.map { it.key to it.interaction.enabled }) {
            onDispose { input.cancelFocusMove() }
        }
        DisposableEffect(input) {
            onDispose {
                state.detach(input)
                itemBounds.clear()
            }
        }
        Box(
            Modifier
                .then(orientationModifier)
                .padding(edgePadding)
                .onGloballyPositioned { coordinates ->
                    containerPosition.value = coordinates.positionInRoot()
                    containerSize.value = coordinates.size
                },
        ) {
            val parentItem: @Composable (Int, TinyGlideItem) -> Unit = { index, item ->
            val enabled = visible && item.interaction.enabled
            val focusRequester = remember(item.key) { FocusRequester() }
            DisposableEffect(input, item.key, enabled, focusRequester) {
                val request: () -> Unit = {
                    if (lazyListState.layoutInfo.visibleItemsInfo.any { it.key == item.key }) {
                        focusRequester.requestFocus()
                    }
                }
                if (enabled) input.focusTargets[item.key] = request
                onDispose {
                    if (input.focusTargets[item.key] === request) input.focusTargets.remove(item.key)
                }
            }
            DisposableEffect(item.key, itemBounds) {
                onDispose { itemBounds.remove(item.key) }
            }
            val position = TinyGlideItemPosition(parentIndex = index)
            val isSelected = state.selectedKey == item.key
            val isExpanded = state.expandedKey == item.key
            val isHovered = state.hoveredItem?.key == item.key &&
                state.hoveredPosition == position
            val isFocused = state.focusedItem?.key == item.key &&
                state.focusedPosition == position
            val usesHoverAnimation = isHovered || isFocused || (isExpanded && !isSelected)
            val targetScale = when {
                usesHoverAnimation -> item.animation.parentHoverScale
                isSelected -> item.animation.parentSelectedScale
                else -> 1f
            }
            val animatedParentSize by animateDpAsState(
                targetValue = item.size * targetScale,
                animationSpec = tween(
                    durationMillis = if (usesHoverAnimation) {
                        item.animation.parentHoverDurationMillis
                    } else {
                        item.animation.parentSelectionDurationMillis
                    },
                    easing = if (usesHoverAnimation) {
                        item.animation.parentHoverEasing
                    } else {
                        item.animation.parentSelectionEasing
                    },
                ),
            )
            val spacingModifier = when (orientation) {
                TinyGlideOrientation.HORIZONTAL -> Modifier.width(item.itemSeparationSpace)
                TinyGlideOrientation.VERTICAL -> Modifier.height(item.itemSeparationSpace)
            }
            val interactionSource = remember(item.key) { MutableInteractionSource() }
            val activate = { input.activate(item.key, index) }
            val moveFocus = { offset: Int ->
                // Escape clears transient state while the platform may retain keyboard focus.
                if (state.focusedItem == null) state.updateFocusedItem(item, position)
                input.moveFocus(scope, item.key, index, offset)
            }
            Spacer(spacingModifier)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(animatedParentSize)
                    .onGloballyPositioned { layoutCoordinates ->
                        val rootPosition = layoutCoordinates.positionInRoot()
                        val bounds = Rect(
                            left = rootPosition.x,
                            top = rootPosition.y,
                            right = rootPosition.x + layoutCoordinates.size.width,
                            bottom = rootPosition.y + layoutCoordinates.size.height,
                        )
                        if (itemBounds[item.key] != bounds) {
                            itemBounds[item.key] = bounds
                        }
                    }
                    .background(
                        color = if (isExpanded) {
                            item.selectedBackgroundColor
                        } else {
                            item.backgroundColor
                        },
                        shape = item.shape,
                    )
                    .hoverEffect { onHover ->
                        input.parent(item.key, index)?.let { current ->
                            handleHoverAction(
                                isCurrent = { input.parent(item.key, index) != null },
                                onHover = onHover,
                                item = current,
                                itemIndex = index,
                                state = state,
                                scope = scope,
                                selectedItemAfterHover = {
                                    state.selectedItem?.let { selected ->
                                        state.selectedIndex?.let { selected to it }
                                    }
                                },
                            )
                        }
                    }
                    .focusRequester(focusRequester)
                    .onFocusChanged { focusState ->
                        val current = input.parent(item.key, index) ?: return@onFocusChanged
                        if (focusState.isFocused) {
                            state.hoverExitJob = null
                            state.updateFocusedItem(current, position)
                            state.updateExpandedItem(current, index)
                        } else if (
                            state.focusedItem?.key == item.key && state.focusedPosition == position
                        ) {
                            input.cancelFocusMove()
                            state.updateFocusedItem(null, null)
                            state.scheduleHoverExit(
                                scope = scope,
                                item = current,
                                isCurrent = { input.parent(item.key, index) != null && state.expandedKey == item.key },
                            )
                        }
                    }
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown || input.parent(item.key, index) == null) {
                            false
                        } else {
                            when (event.key) {
                                Key.Enter, Key.NumPadEnter, Key.Spacebar -> {
                                    activate()
                                    true
                                }

                                Key.Escape -> {
                                    input.cancelFocusMove()
                                    state.dismiss()
                                    true
                                }

                                Key.DirectionLeft -> orientation == TinyGlideOrientation.HORIZONTAL &&
                                    moveFocus(if (isRtl) 1 else -1)

                                Key.DirectionRight -> orientation == TinyGlideOrientation.HORIZONTAL &&
                                    moveFocus(if (isRtl) -1 else 1)

                                Key.DirectionUp -> orientation == TinyGlideOrientation.VERTICAL &&
                                    moveFocus(-1)

                                Key.DirectionDown -> orientation == TinyGlideOrientation.VERTICAL &&
                                    moveFocus(1)

                                else -> false
                            }
                        }
                    }
                    .semantics(mergeDescendants = true) {
                        item.icon.contentDescription?.let { contentDescription = it }
                        role = Role.Button
                        selected = isSelected
                        stateDescription = when {
                            isSelected && isExpanded -> "Selected and expanded"

                            isSelected -> "Selected"
                            isExpanded -> "Expanded"
                            else -> "Collapsed"
                        }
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
                parentContent(
                    item,
                    position,
                    TinyGlideItemVisualState(
                        isSelected = isSelected,
                        isExpanded = isExpanded,
                        isHovered = isHovered,
                        isFocused = isFocused,
                        displaySize = animatedParentSize,
                    ),
                )
            }
            Spacer(spacingModifier)
        }

            when (orientation) {
            TinyGlideOrientation.HORIZONTAL -> LazyRow(
                state = lazyListState,
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .then(stripModifier),
                userScrollEnabled = true,
            ) {
                itemsIndexed(parents, key = { _, item -> item.key }) { index, item ->
                    parentItem(index, item)
                }
            }

            TinyGlideOrientation.VERTICAL -> LazyColumn(
                state = lazyListState,
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = when (verticalSide) {
                    TinyGlideVerticalSide.START -> Alignment.Start
                    TinyGlideVerticalSide.END -> Alignment.End
                },
                modifier = Modifier
                    .fillMaxHeight()
                    .align(
                        when (verticalSide) {
                            TinyGlideVerticalSide.START -> Alignment.CenterStart
                            TinyGlideVerticalSide.END -> Alignment.CenterEnd
                        },
                    )
                    .then(stripModifier),
                userScrollEnabled = true,
            ) {
                itemsIndexed(parents, key = { _, item -> item.key }) { index, item ->
                    parentItem(index, item)
                }
            }
        }

            val selectedParentBounds = state.expandedKey
                ?.let(itemBounds::get)
                ?.let { rootBounds ->
                    Rect(
                        left = rootBounds.left - containerPosition.value.x,
                        top = rootBounds.top - containerPosition.value.y,
                        right = rootBounds.right - containerPosition.value.x,
                        bottom = rootBounds.bottom - containerPosition.value.y,
                    )
                }
            SubItemsComposable(
                state = state,
                selectedParentBounds = selectedParentBounds,
                input = input,
                parents = parents,
                scope = scope,
                orientation = orientation,
                verticalSide = verticalSide,
                childrenPlacement = childrenPlacement,
                edgePadding = edgePadding,
                containerSize = containerSize.value,
                closeOnItemSelect = closeOnItemSelect,
                childrenLayout = childrenLayout,
                customChildrenContent = customChildrenContent,
                showCustomChildrenContent = showCustomChildrenContent,
                childContent = childContent,
            )
        }
    }
}
