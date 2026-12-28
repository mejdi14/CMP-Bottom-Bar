package org.mejdi14.aztopia.bottombar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import org.mejdi14.aztopia.data.AztopiaActionLabels
import org.mejdi14.aztopia.data.AztopiaAnimatedComposable
import org.mejdi14.aztopia.data.AztopiaBarStyle
import org.mejdi14.aztopia.data.AztopiaItem
import org.mejdi14.aztopia.data.AztopiaState
import org.mejdi14.aztopia.data.rememberAztopiaState
import org.mejdi14.aztopia.listeners.AztopiaActionListener
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityDirection
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState

/**
 * Bottom navigation with even indices on the start side and odd indices on the end side.
 * Each side scrolls independently. Align [baseModifier] to the bottom and allow height
 * for the expanded actions. On narrow screens the toggle occupies its own row.
 *
 * Hoist [state] to read or change selection and expansion. Navigation updates selection,
 * then calls the item's listener followed by [aztopiaActionListener] with a zero-based
 * index. Quick actions use indices 1 through 3 and leave the menu open.
 * [reducedMotion] skips both menu and visibility animations.
 */
@Composable
fun AztopiaBottomBar(
    bottomBarItems: List<AztopiaItem>,
    aztopiaAnimatedComposable: AztopiaAnimatedComposable,
    baseModifier: Modifier,
    aztopiaActionListener: AztopiaActionListener,
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
    state: AztopiaState = rememberAztopiaState(),
    style: AztopiaBarStyle = AztopiaBarStyle(),
    reducedMotion: Boolean = false,
    actionLabels: AztopiaActionLabels = AztopiaActionLabels(),
) {
    val items = bottomBarItems.toList()
    val keys = mutableSetOf<String>()
    items.forEach { item ->
        item.key?.let { require(it.isNotBlank() && keys.add(it)) { "Aztopia keys must be nonblank and unique" } }
    }
    val requestedIndex = state.selectedIndex
    val requestedKey = state.selectedKey
    val selectedIndex = state.resolve(items)
    val visible = visibilityState.isVisible
    val enabled = visible && aztopiaAnimatedComposable.enabled
    val expanded = state.isExpanded && enabled
    SideEffect {
        state.reconcile(items, requestedIndex, requestedKey)
        if (!enabled) state.collapse()
    }

    // Retained semantics actions must still refer to the current item and listener.
    val navigate by rememberUpdatedState<(AztopiaItem, Int) -> Unit> { item, index ->
        if (visibilityState.isVisible && bottomBarItems.getOrNull(index) == item) {
            val current = state.resolve(items)
            if (item.interaction.shouldDispatchClick(current, index)) {
                val next = item.interaction.nextSelectedIndex(current, index)
                state.updateSelection(next, next?.let { items[it].key })
                item.onClick.onClick(item, index)
                aztopiaActionListener.onClick(item, index)
            }
        }
    }
    val activate by rememberUpdatedState<(AztopiaAnimatedComposable, Int?) -> Unit> { menu, index ->
        if (visibilityState.isVisible && menu == aztopiaAnimatedComposable && menu.enabled) {
            if (index == null) state.toggle()
            else if (expanded && state.isExpanded) aztopiaActionListener.onAnimatedCircularItemClickListener(index)
        }
    }

    AnimatedBottomBarVisibility(
        state = visibilityState,
        modifier = baseModifier,
        config = if (reducedMotion) visibilityConfig.copy(animation = BottomBarVisibilityAnimation.NONE)
        else visibilityConfig,
        direction = BottomBarVisibilityDirection.DOWN,
    ) {
        AztopiaLayout(
            modifier = if (visible) Modifier else Modifier.clearAndSetSemantics {},
            style = style,
            menu = aztopiaAnimatedComposable,
            items = items,
            navigation = { side ->
                NavigationLane(items, side, selectedIndex, visible) { index ->
                    navigate(items[index], index)
                }
            },
            toggle = {
                AztopiaToggle(aztopiaAnimatedComposable, enabled, expanded, reducedMotion, actionLabels) {
                    activate(aztopiaAnimatedComposable, null)
                }
            },
            actions = {
                if (expanded) {
                    AztopiaAnimatedCircles(aztopiaAnimatedComposable, actionLabels, reducedMotion) { index ->
                        activate(aztopiaAnimatedComposable, index)
                    }
                }
            },
        )
    }
}

@Composable
private fun NavigationLane(
    items: List<AztopiaItem>,
    side: Int,
    selectedIndex: Int?,
    visible: Boolean,
    onClick: (Int) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
        userScrollEnabled = visible,
    ) {
        items(
            count = (items.size + 1 - side) / 2,
            key = { slot ->
                val index = slot * 2 + side
                items[index].key ?: index
            },
        ) { slot ->
            val index = slot * 2 + side
            AztopiaIcon(items[index], selectedIndex == index, visible) { onClick(index) }
        }
    }
}
