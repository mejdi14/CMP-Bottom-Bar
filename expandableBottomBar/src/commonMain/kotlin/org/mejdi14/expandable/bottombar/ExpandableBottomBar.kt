package org.mejdi14.expandable.bottombar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityDirection
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState

@Composable
fun <T> ExpandableBottomBar(
    items: List<T>,
    modifier: Modifier = Modifier,
    state: ExpandableBarState = rememberExpandableBarState(),
    config: ExpandableBarConfig = ExpandableBarConfig(),
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
    key: ((T) -> Any)? = null,
    label: (T) -> String,
    panelWidth: (T, Int) -> androidx.compose.ui.unit.Dp = { _, _ -> config.panelWidth },
    onItemSelected: (T, Int) -> Unit = { _, _ -> },
    onItemHover: (T, Int, Boolean) -> Unit = { _, _, _ -> },
    onExpandedChange: (Boolean) -> Unit = {},
    iconContent: @Composable BoxScope.(T, ExpandableBarItemVisualState) -> Unit,
    panelContent: @Composable ColumnScope.(T, Int) -> Unit,
) {
    if (items.isEmpty()) return

    val selectedIndex = normalizedExpandableBarIndex(state.selectedIndex, items.size)
    val selectedPanel = selectedIndex?.let { index ->
        val item = items[index]
        ExpandablePanelTarget(item, index, key?.invoke(item) ?: index)
    }
    val expanded = state.isExpanded && selectedIndex != null
    val expandedWidth = selectedPanel?.let { panelWidth(it.item, it.index) }
    val animatedExpandedWidth by animateDpAsState(
        targetValue = expandedWidth ?: config.panelWidth,
        animationSpec = spring(
            dampingRatio = config.sizeAnimationDampingRatio,
            stiffness = config.sizeAnimationStiffness,
        ),
    )

    AnimatedBottomBarVisibility(
        state = visibilityState,
        modifier = modifier,
        config = visibilityConfig,
        direction = BottomBarVisibilityDirection.DOWN,
    ) {
        Column(
            modifier = Modifier
                .shadow(config.elevation, config.shape)
                .clip(config.shape)
                .background(config.containerColor)
                .animateContentSize(
                    spring(
                        dampingRatio = config.sizeAnimationDampingRatio,
                        stiffness = config.sizeAnimationStiffness,
                    ),
                    alignment = Alignment.BottomCenter,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(
                    expandFrom = Alignment.Bottom,
                    animationSpec = tween(config.contentAnimationMillis),
                ) + fadeIn(tween(config.contentAnimationMillis)),
                exit = shrinkVertically(
                    shrinkTowards = Alignment.Bottom,
                    animationSpec = tween(config.contentAnimationMillis),
                ) + fadeOut(tween(config.contentAnimationMillis / 2)),
            ) {
                AnimatedContent(
                    targetState = selectedPanel,
                    transitionSpec = {
                        (
                            fadeIn(tween(config.contentAnimationMillis, config.contentAnimationMillis / 5)) +
                                slideInVertically(tween(config.contentAnimationMillis)) { it / 10 }
                            ) togetherWith (
                            fadeOut(tween(config.contentAnimationMillis / 2)) +
                                slideOutVertically(tween(config.contentAnimationMillis / 2)) { -it / 10 }
                            ) using SizeTransform(clip = false)
                    },
                    contentKey = { panel -> panel?.identity },
                ) { panel ->
                    if (panel != null) {
                        Column(
                            modifier = Modifier
                                .width(panelWidth(panel.item, panel.index))
                                .padding(config.panelPadding),
                        ) {
                            panelContent(panel.item, panel.index)
                        }
                    }
                }
            }

            val navigationModifier = if (expanded && expandedWidth != null) {
                Modifier.width(animatedExpandedWidth)
            } else {
                Modifier
            }
            Row(
                modifier = navigationModifier.padding(config.navigationPadding),
                horizontalArrangement = Arrangement.spacedBy(config.itemSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, item ->
                    compositionKey(key?.invoke(item) ?: index) {
                        val itemSelected = expanded && selectedIndex == index
                        Box(
                            modifier = if (expanded) Modifier.weight(1f) else Modifier,
                            contentAlignment = Alignment.Center,
                        ) {
                            ExpandableBottomBarItem(
                                item = item,
                                index = index,
                                visible = visibilityState.isVisible,
                                label = label(item),
                                selected = itemSelected,
                                expanded = expanded,
                                state = state,
                                config = config,
                                onClick = {
                                    val wasExpanded = state.isExpanded
                                    val wasSelected = state.selectedIndex == index
                                    state.toggle(index)
                                    if (!wasExpanded || !wasSelected) onItemSelected(item, index)
                                    onExpandedChange(state.isExpanded)
                                },
                                onItemHover = onItemHover,
                                iconContent = iconContent,
                            )
                        }
                    }
                }
            }
        }
    }
}

// AnimatedContent keeps outgoing targets alive after items changes. Capture everything
// needed to key and render each panel, rather than indexing the current list on exit.
private data class ExpandablePanelTarget<T>(
    val item: T,
    val index: Int,
    val identity: Any,
)

@Composable
private fun <T> ExpandableBottomBarItem(
    item: T,
    index: Int,
    visible: Boolean,
    label: String,
    selected: Boolean,
    expanded: Boolean,
    state: ExpandableBarState,
    config: ExpandableBarConfig,
    onClick: () -> Unit,
    onItemHover: (T, Int, Boolean) -> Unit,
    iconContent: @Composable BoxScope.(T, ExpandableBarItemVisualState) -> Unit,
) {
    val interactionSource = remember(item) { MutableInteractionSource() }
    val hovered by compositionKey(interactionSource) { interactionSource.collectIsHoveredAsState() }
    val focused by compositionKey(interactionSource) { interactionSource.collectIsFocusedAsState() }
    val backgroundColor = when {
        selected -> config.selectedContainerColor
        hovered -> config.hoverContainerColor
        else -> Color.Transparent
    }
    val animatedBackgroundColor by animateColorAsState(
        targetValue = backgroundColor,
        animationSpec = tween(config.contentAnimationMillis / 2),
    )

    val currentOnHover by rememberUpdatedState(onItemHover)
    DisposableEffect(hovered && visible, item, index, state) {
        val entered = hovered && visible
        if (entered) {
            state.hoveredIndex = index
            currentOnHover(item, index, true)
        }
        onDispose {
            if (entered) {
                if (state.hoveredIndex == index) state.hoveredIndex = null
                currentOnHover(item, index, false)
            }
        }
    }

    Row(
        modifier = Modifier
            .height(config.itemHeight)
            .zIndex(if (selected) 1f else 0f)
            .clip(config.itemShape)
            .background(animatedBackgroundColor)
            .then(if (focused) Modifier.border(2.dp, config.contentColor, config.itemShape) else Modifier)
            .animateContentSize(
                spring(
                    dampingRatio = config.sizeAnimationDampingRatio,
                    stiffness = config.sizeAnimationStiffness,
                ),
                alignment = Alignment.CenterStart,
            )
            .semantics { contentDescription = label }
            .hoverable(interactionSource)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = config.itemHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val visualState = ExpandableBarItemVisualState(
            selected = selected,
            hovered = hovered,
            expanded = expanded,
            contentColor = config.contentColor,
        )
        Box(
            modifier = Modifier.size(config.iconSize),
            contentAlignment = Alignment.Center,
        ) {
            iconContent(item, visualState)
        }
        AnimatedVisibility(
            visible = selected,
            enter = expandHorizontally(
                expandFrom = Alignment.Start,
                animationSpec = tween(config.contentAnimationMillis),
            ) + fadeIn(tween(config.contentAnimationMillis)),
            exit = shrinkHorizontally(
                shrinkTowards = Alignment.Start,
                animationSpec = tween(config.contentAnimationMillis),
            ) + fadeOut(tween(config.contentAnimationMillis / 2)),
        ) {
            Text(
                text = label,
                modifier = Modifier.padding(start = 7.dp),
                style = config.labelStyle,
                color = config.contentColor,
                maxLines = 1,
            )
        }
    }
}
