package org.mejdi14.reveal.bottombar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key as compositionKey
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun <T> RevealBottomBar(
    items: List<T>,
    modifier: Modifier = Modifier,
    state: RevealBarState = rememberRevealBarState(),
    config: RevealBarConfig = RevealBarConfig(),
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
    key: ((T) -> Any)? = null,
    label: (T) -> String,
    contentDescription: (T) -> String = label,
    hasBadge: (T, Int) -> Boolean = { _, _ -> false },
    onItemSelected: (T, Int, Boolean) -> Unit = { _, _, _ -> },
    onItemHover: (T, Int) -> Unit = { _, _ -> },
    onItemExit: (T, Int) -> Unit = { _, _ -> },
    iconContent: @Composable BoxScope.(T, RevealBarItemVisualState) -> Unit,
) {
    if (items.isEmpty()) return

    val selectedIndex = normalizedRevealBarIndex(state.selectedIndex, items.size)
    val hoveredIndex = normalizedRevealBarIndex(state.hoveredIndex, items.size)
    val activeIndex = hoveredIndex ?: selectedIndex

    AnimatedBottomBarVisibility(
        state = visibilityState,
        modifier = modifier,
        config = visibilityConfig,
        direction = BottomBarVisibilityDirection.DOWN,
    ) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(config.itemSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                compositionKey(key?.invoke(item) ?: index) {
                    RevealBottomBarItem(
                        item = item,
                        index = index,
                        visible = visibilityState.isVisible,
                        label = label(item),
                        description = contentDescription(item),
                        active = activeIndex == index,
                        selected = selectedIndex == index,
                        badged = hasBadge(item, index),
                        state = state,
                        config = config,
                        onSelect = {
                            state.toggle(index)
                            onItemSelected(item, index, state.selectedIndex == index)
                        },
                        onItemHover = onItemHover,
                        onItemExit = onItemExit,
                        iconContent = iconContent,
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> RevealBottomBarItem(
    item: T,
    index: Int,
    visible: Boolean,
    label: String,
    description: String,
    active: Boolean,
    selected: Boolean,
    badged: Boolean,
    state: RevealBarState,
    config: RevealBarConfig,
    onSelect: () -> Unit,
    onItemHover: (T, Int) -> Unit,
    onItemExit: (T, Int) -> Unit,
    iconContent: @Composable BoxScope.(T, RevealBarItemVisualState) -> Unit,
) {
    val interactionSource = remember(item) { MutableInteractionSource() }
    val hovered by compositionKey(interactionSource) { interactionSource.collectIsHoveredAsState() }
    val focused by compositionKey(interactionSource) { interactionSource.collectIsFocusedAsState() }
    val showLabel = active || focused
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val animatedWidth by animateDpAsState(
        targetValue = if (showLabel) config.expandedItemWidth else config.itemSize,
        animationSpec = spring(
            dampingRatio = config.widthAnimationDampingRatio,
            stiffness = config.widthAnimationStiffness,
        ),
    )
    val animatedColor by animateColorAsState(
        targetValue = if (showLabel) config.activeItemColor else config.itemColor,
        animationSpec = tween(config.colorAnimationMillis),
    )

    // Expansion changes the focused bounds; reveal the final label as well as the icon.
    LaunchedEffect(focused, animatedWidth) {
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
            .width(animatedWidth)
            .height(config.itemSize),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(config.itemShape)
                .background(animatedColor)
                .then(if (focused) Modifier.border(2.dp, config.contentColor, config.itemShape) else Modifier)
                .bringIntoViewRequester(bringIntoViewRequester)
                .semantics { contentDescription = description }
                .hoverable(interactionSource)
                .selectable(
                    selected = selected,
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Tab,
                    onClick = onSelect,
                ),
            contentAlignment = Alignment.Center,
        ) {
            val visualState = RevealBarItemVisualState(
                active = showLabel,
                selected = selected,
                hovered = hovered,
                contentColor = config.contentColor,
            )
            AnimatedContent(
                targetState = showLabel,
                transitionSpec = {
                    if (targetState) {
                        (fadeIn(tween(config.contentAnimationMillis)) +
                            slideInVertically(tween(config.contentAnimationMillis)) { it / 2 }) togetherWith
                            (fadeOut(tween(config.contentAnimationMillis)) +
                                slideOutVertically(tween(config.contentAnimationMillis)) { -it / 2 })
                    } else {
                        (fadeIn(tween(config.contentAnimationMillis)) +
                            slideInVertically(tween(config.contentAnimationMillis)) { -it / 2 }) togetherWith
                            (fadeOut(tween(config.contentAnimationMillis)) +
                                slideOutVertically(tween(config.contentAnimationMillis)) { it / 2 })
                    }
                },
                contentAlignment = Alignment.Center,
            ) { showLabel ->
                if (showLabel) {
                    Text(
                        text = label.uppercase(),
                        style = config.labelStyle,
                        color = config.contentColor,
                        maxLines = 1,
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        iconContent(item, visualState)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = badged && !showLabel,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = config.badgeSize / 3, y = -config.badgeSize / 3),
            enter = fadeIn(tween(config.colorAnimationMillis)) + scaleIn(tween(config.colorAnimationMillis)),
            exit = fadeOut(tween(config.colorAnimationMillis / 2)) + scaleOut(tween(config.colorAnimationMillis / 2)),
        ) {
            Box(
                Modifier
                    .width(config.badgeSize)
                    .height(config.badgeSize)
                    .background(config.badgeColor, CircleShape)
                    .border(config.badgeBorderWidth, config.badgeBorderColor, CircleShape),
            )
        }
    }
}
