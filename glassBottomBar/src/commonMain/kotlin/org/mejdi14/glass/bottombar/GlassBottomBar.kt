package org.mejdi14.glass.bottombar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key as compositionKey
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityDirection
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState

@Composable
fun <T> GlassBottomBar(
    items: List<T>,
    modifier: Modifier = Modifier,
    state: GlassBarState = rememberGlassBarState(),
    config: GlassBarConfig = GlassBarConfig(),
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
    key: ((T) -> Any)? = null,
    label: (T) -> String,
    colors: (T, Int) -> GlassBarItemColors = { _, _ -> GlassBarItemColors.Default },
    onItemSelected: (T, Int) -> Unit = { _, _ -> },
    onItemHover: (T, Int) -> Unit = { _, _ -> },
    onItemExit: (T, Int) -> Unit = { _, _ -> },
    itemContent: @Composable BoxScope.(T, GlassBarItemVisualState) -> Unit,
) {
    if (items.isEmpty()) return

    val selectedIndex = normalizedGlassBarIndex(state.selectedIndex, items.size)

    AnimatedBottomBarVisibility(
        state = visibilityState,
        modifier = modifier,
        config = visibilityConfig,
        direction = BottomBarVisibilityDirection.DOWN,
    ) {
        BoxWithConstraints {
            val availableWidth = maxWidth
            val barWidth = minOf(availableWidth, config.maxWidth)
            val compact = availableWidth < config.maxWidth
            Row(
                modifier = Modifier
                    .width(barWidth)
                    .height(config.barHeight)
                    .shadow(config.elevation, config.shape)
                    .clip(config.shape)
                    .background(config.containerColor)
                    .border(1.dp, config.borderColor, config.shape)
                    .padding(config.barPadding),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    compositionKey(key?.invoke(item) ?: index) {
                        GlassBottomBarItem(
                            item = item,
                            index = index,
                            visible = visibilityState.isVisible,
                            description = label(item),
                            selected = selectedIndex == index,
                            compact = compact,
                            itemColors = colors(item, index),
                            state = state,
                            config = config,
                            onSelect = {
                                state.select(index)
                                onItemSelected(item, index)
                            },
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
private fun <T> RowScope.GlassBottomBarItem(
    item: T,
    index: Int,
    visible: Boolean,
    description: String,
    selected: Boolean,
    compact: Boolean,
    itemColors: GlassBarItemColors,
    state: GlassBarState,
    config: GlassBarConfig,
    onSelect: () -> Unit,
    onItemHover: (T, Int) -> Unit,
    onItemExit: (T, Int) -> Unit,
    itemContent: @Composable BoxScope.(T, GlassBarItemVisualState) -> Unit,
) {
    val interactionSource = remember(item) { MutableInteractionSource() }
    val hovered by compositionKey(interactionSource) { interactionSource.collectIsHoveredAsState() }
    val focused by compositionKey(interactionSource) { interactionSource.collectIsFocusedAsState() }
    val active = selected || hovered || focused
    val backgroundColor by animateColorAsState(
        targetValue = when {
            selected -> config.selectedContainerColor
            hovered -> itemColors.hoverContainerColor
            else -> androidx.compose.ui.graphics.Color.Transparent
        },
        animationSpec = tween(config.animationMillis),
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) config.selectedContentColor else config.contentColor,
        animationSpec = tween(config.animationMillis),
    )
    val indicatorColor by animateColorAsState(
        targetValue = if (selected) config.selectedContentColor else itemColors.accentColor,
        animationSpec = tween(config.animationMillis),
    )
    val indicatorAlpha by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = tween(config.animationMillis),
    )
    val indicatorOffset by animateDpAsState(
        targetValue = if (active) 0.dp else config.indicatorStartOffset,
        animationSpec = tween(config.animationMillis),
    )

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

    val itemModifier = if (compact) Modifier.weight(1f) else Modifier
    Box(
        modifier = itemModifier
            .fillMaxHeight()
            .clip(config.itemShape)
            .background(backgroundColor)
            .then(if (focused) Modifier.border(2.dp, config.contentColor, config.itemShape) else Modifier)
            .semantics { contentDescription = description }
            .hoverable(interactionSource)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onSelect,
            )
            .padding(
                horizontal = if (compact) {
                    config.compactItemHorizontalPadding
                } else {
                    config.itemHorizontalPadding
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        val visualState = GlassBarItemVisualState(
            selected = selected,
            hovered = hovered,
            active = active,
            contentColor = contentColor,
            accentColor = itemColors.accentColor,
        )
        itemContent(item, visualState)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(x = indicatorOffset, y = -config.indicatorBottomPadding)
                .width(config.indicatorWidth)
                .height(config.indicatorHeight)
                .graphicsLayer { alpha = indicatorAlpha }
                .background(indicatorColor),
        )
    }
}
