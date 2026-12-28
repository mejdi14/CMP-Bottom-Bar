package org.mejdi14.figma.bottombar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key as compositionKey
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.mejdi14.core.bottombar.data.BottomBarItemGroup
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityDirection
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState

@Composable
fun FigmaBottomBar(
    groups: List<BottomBarItemGroup<FigmaBarItem>>,
    modifier: Modifier = Modifier,
    config: FigmaBarConfig = FigmaBarConfig(),
    state: FigmaBarState = rememberFigmaBarState(),
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
    onItemClick: (FigmaBarItem, FigmaBarItemPosition) -> Unit = { _, _ -> },
    onItemHover: (FigmaBarItem, FigmaBarItemPosition, Boolean) -> Unit = { _, _, _ -> },
    onMenuClick: (FigmaBarItem, FigmaBarItemPosition) -> Unit = { _, _ -> },
    onMenuHover: (FigmaBarItem, FigmaBarItemPosition, Boolean) -> Unit = { _, _, _ -> },
    menuContent: (@Composable FigmaBarMenuScope.(FigmaBarItem, FigmaBarItemPosition) -> Unit)? = null,
) {
    if (groups.isEmpty()) return

    val scrollState = rememberScrollState()
    DisposableEffect(state, visibilityState.isVisible) {
        if (!visibilityState.isVisible) state.dismissMenu()
        onDispose { state.dismissMenu() }
    }

    AnimatedBottomBarVisibility(
        state = visibilityState,
        modifier = modifier,
        config = visibilityConfig,
        direction = BottomBarVisibilityDirection.DOWN,
    ) {
        Box(modifier = Modifier.horizontalScroll(scrollState)) {
            Row(
                modifier = Modifier
                    .shadow(config.elevation, config.shape)
                    .background(config.containerColor, config.shape)
                    .padding(config.contentPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                var flatIndex = 0
                groups.forEachIndexed { groupIndex, group ->
                    if (groupIndex > 0) {
                        Spacer(Modifier.width(config.groupSpacing))
                        Box(
                            Modifier
                                .width(config.dividerThickness)
                                .height(config.dividerHeight)
                                .background(config.dividerColor),
                        )
                        Spacer(Modifier.width(config.groupSpacing))
                    }

                    Row(
                        modifier = Modifier.selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(config.itemSpacing),
                    ) {
                        group.items.forEachIndexed { itemIndex, item ->
                            val position = FigmaBarItemPosition(
                                groupIndex = groupIndex,
                                itemIndex = itemIndex,
                                flatIndex = flatIndex,
                            )
                            FigmaBottomBarItem(
                                item = item,
                                position = position,
                                visible = visibilityState.isVisible,
                                selected = normalizedFigmaBarIndex(
                                    state.selectedIndex(groupIndex),
                                    group.items.size,
                                ) == itemIndex,
                                config = config,
                                state = state,
                                onItemClick = onItemClick,
                                onItemHover = onItemHover,
                                onMenuClick = onMenuClick,
                                onMenuHover = onMenuHover,
                                menuContent = menuContent,
                            )
                            flatIndex += 1
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FigmaBottomBarItem(
    item: FigmaBarItem,
    position: FigmaBarItemPosition,
    visible: Boolean,
    selected: Boolean,
    config: FigmaBarConfig,
    state: FigmaBarState,
    onItemClick: (FigmaBarItem, FigmaBarItemPosition) -> Unit,
    onItemHover: (FigmaBarItem, FigmaBarItemPosition, Boolean) -> Unit,
    onMenuClick: (FigmaBarItem, FigmaBarItemPosition) -> Unit,
    onMenuHover: (FigmaBarItem, FigmaBarItemPosition, Boolean) -> Unit,
    menuContent: (@Composable FigmaBarMenuScope.(FigmaBarItem, FigmaBarItemPosition) -> Unit)?,
) {
    val interactionSource = remember(item) { MutableInteractionSource() }
    val isHovered by compositionKey(interactionSource) { interactionSource.collectIsHoveredAsState() }
    val isFocused by compositionKey(interactionSource) { interactionSource.collectIsFocusedAsState() }
    val backgroundColor = when {
        selected -> config.selectedColor
        isHovered && item.interaction.enabled -> config.hoverColor
        else -> Color.Transparent
    }
    val fallbackTint = when {
        !item.interaction.enabled -> config.disabledContentColor
        selected -> config.selectedContentColor
        else -> config.contentColor
    }
    val configuredTint = if (selected) item.icon.selectedTint else item.icon.tint
    val iconTint = if (configuredTint == Color.Unspecified) fallbackTint else configuredTint

    val currentOnHover by rememberUpdatedState(onItemHover)
    DisposableEffect(isHovered && visible && item.interaction.enabled, item, position, state) {
        val entered = isHovered && visible && item.interaction.enabled
        if (entered) {
            state.hoveredIndex = position.flatIndex
            item.onHover.onHover(item, true)
            currentOnHover(item, position, true)
        }
        onDispose {
            if (entered) {
                if (state.hoveredIndex == position.flatIndex) state.hoveredIndex = null
                item.onHover.onHover(item, false)
                currentOnHover(item, position, false)
            }
        }
    }
    // A popup belongs to this exact item/position and state owner. Never let an
    // index transfer it to replacement data, or retain it after menu invalidation.
    DisposableEffect(item, position, state, visible, menuContent != null) {
        if (!visible || !item.interaction.enabled || !item.hasMenu || menuContent == null) {
            if (state.expandedMenuIndex == position.flatIndex) state.dismissMenu()
        }
        onDispose {
            if (state.expandedMenuIndex == position.flatIndex) state.dismissMenu()
        }
    }

    Box {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(config.itemSize)
                    .background(backgroundColor, config.itemShape)
                    .then(if (isFocused) Modifier.border(2.dp, config.contentColor, config.itemShape) else Modifier)
                    .semantics {
                        if (item.interaction.selectionMode != BottomBarSelectionMode.NONE) {
                            this.selected = selected
                        }
                    }
                    .hoverable(interactionSource, enabled = item.interaction.enabled)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = item.interaction.enabled,
                        role = if (item.interaction.selectionMode == BottomBarSelectionMode.NONE) Role.Button else Role.Tab,
                    ) {
                        if (!item.interaction.enabled) return@clickable
                        state.dismissMenu()
                        val currentIndex = state.selectedIndex(position.groupIndex)
                        if (item.interaction.shouldDispatchClick(currentIndex, position.itemIndex)) {
                            state.select(
                                groupIndex = position.groupIndex,
                                itemIndex = item.interaction.nextSelectedIndex(
                                    currentIndex,
                                    position.itemIndex,
                                ),
                            )
                            item.onClick.onClick(item, position.flatIndex)
                            onItemClick(item, position)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.material3.Icon(
                    painter = painterResource(
                        if (selected) item.icon.selectedResource else item.icon.resource,
                    ),
                    contentDescription = item.icon.contentDescription,
                    modifier = item.icon.modifier.size(config.iconSize),
                    tint = iconTint,
                )
            }
            if (item.hasMenu) {
                FigmaMenuButton(
                    item = item,
                    position = position,
                    visible = visible,
                    config = config,
                    state = state,
                    color = if (item.interaction.enabled) config.contentColor else config.disabledContentColor,
                    onMenuClick = onMenuClick,
                    onMenuHover = onMenuHover,
                    canExpand = menuContent != null,
                )
            }
        }

        if (item.hasMenu && menuContent != null) {
            DropdownMenu(
                expanded = visible && item.interaction.enabled && state.expandedMenuIndex == position.flatIndex,
                onDismissRequest = state::dismissMenu,
                shape = config.menuShape,
                containerColor = config.menuContainerColor,
                tonalElevation = 0.dp,
                shadowElevation = config.menuElevation,
            ) {
                DefaultFigmaBarMenuScope(
                    columnScope = this,
                    contentColor = config.menuContentColor,
                    onDismiss = state::dismissMenu,
                ).menuContent(item, position)
            }
        }
    }
}

@Composable
private fun FigmaMenuButton(
    item: FigmaBarItem,
    position: FigmaBarItemPosition,
    visible: Boolean,
    config: FigmaBarConfig,
    state: FigmaBarState,
    color: Color,
    onMenuClick: (FigmaBarItem, FigmaBarItemPosition) -> Unit,
    onMenuHover: (FigmaBarItem, FigmaBarItemPosition, Boolean) -> Unit,
    canExpand: Boolean,
) {
    val interactionSource = remember(item) { MutableInteractionSource() }
    val isHovered by compositionKey(interactionSource) { interactionSource.collectIsHoveredAsState() }
    val isFocused by compositionKey(interactionSource) { interactionSource.collectIsFocusedAsState() }
    val expanded = canExpand && visible && item.interaction.enabled &&
        state.expandedMenuIndex == position.flatIndex

    val currentOnHover by rememberUpdatedState(onMenuHover)
    DisposableEffect(isHovered && visible && item.interaction.enabled, item, position, state) {
        val entered = isHovered && visible && item.interaction.enabled
        if (entered) {
            state.hoveredMenuIndex = position.flatIndex
            currentOnHover(item, position, true)
        }
        onDispose {
            if (entered) {
                if (state.hoveredMenuIndex == position.flatIndex) state.hoveredMenuIndex = null
                currentOnHover(item, position, false)
            }
        }
    }

    Box(
        modifier = Modifier
            .width(config.menuButtonWidth)
            .height(config.itemSize)
            .background(
                color = if (isHovered || expanded) config.hoverColor else Color.Transparent,
                shape = config.itemShape,
            )
            .then(if (isFocused) Modifier.border(2.dp, config.contentColor, config.itemShape) else Modifier)
            .semantics {
                contentDescription = item.icon.contentDescription?.takeIf { it.isNotBlank() }?.let { "$it menu" } ?: "Menu"
                stateDescription = if (expanded) "Expanded" else "Collapsed"
            }
            .hoverable(interactionSource, enabled = item.interaction.enabled)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = item.interaction.enabled,
                role = Role.Button,
            ) {
                if (!item.interaction.enabled) return@clickable
                if (canExpand) {
                    state.toggleMenu(position.flatIndex)
                } else {
                    state.dismissMenu()
                }
                onMenuClick(item, position)
            },
        contentAlignment = Alignment.Center,
    ) {
        FigmaMenuIndicator(
            color = color,
            modifier = Modifier.size(config.menuIndicatorSize),
        )
    }
}

@Composable
private fun FigmaMenuIndicator(
    color: Color,
    modifier: Modifier,
) {
    Canvas(modifier) {
        val strokeWidth = 1.dp.toPx()
        drawLine(
            color = color,
            start = Offset(size.width * 0.25f, size.height * 0.4f),
            end = Offset(size.width * 0.5f, size.height * 0.65f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.5f, size.height * 0.65f),
            end = Offset(size.width * 0.75f, size.height * 0.4f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
    }
}

internal fun normalizedFigmaBarIndex(index: Int?, itemCount: Int): Int? =
    index?.takeIf { it in 0 until itemCount }
