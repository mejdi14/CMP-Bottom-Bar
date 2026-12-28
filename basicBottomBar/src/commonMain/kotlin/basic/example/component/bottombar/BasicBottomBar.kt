package basic.mejdi14.component.bottombar

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicBarDockState
import basic.mejdi14.component.data.BasicBarPosition
import basic.mejdi14.component.data.BasicBarState
import basic.mejdi14.component.data.BasicItem
import basic.mejdi14.component.data.rememberBasicBarDockState
import basic.mejdi14.component.data.rememberBasicBarState
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityDirection
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState

/**
 * A compact icon bar laid out along [BasicBarConfig.position].
 *
 * Main items may supply a unique [BasicItem.key] to follow the same destination across
 * list updates. [state] reconciles silently. [onItemClick] follows the item listener
 * for accepted activations only, with the current main index or null for auxiliary actions.
 *
 * Set [BasicBarConfig.dock] to let people long-press the bar and drag it to another edge;
 * [dockState] then holds where it sits and [onDock] reports each move.
 */
@Composable
fun BasicBottomBar(
    items: List<BasicItem>,
    modifier: Modifier = Modifier,
    config: BasicBarConfig = BasicBarConfig(),
    state: BasicBarState = rememberBasicBarState(),
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
    dockState: BasicBarDockState = rememberBasicBarDockState(config.position),
    onDock: (position: BasicBarPosition) -> Unit = {},
    onItemClick: (item: BasicItem, index: Int?) -> Unit = { _, _ -> },
) {
    val keys = items.map { it.key }
    val suppliedKeys = keys.filterNotNull()
    require(suppliedKeys.distinct().size == suppliedKeys.size) { "BasicItem keys must be unique" }
    fun selectable(index: Int): Boolean {
        val interaction = items[index].interaction
        return interaction.enabled && interaction.selectionMode != BottomBarSelectionMode.NONE
    }
    val requested = state.selection
    val resolved = requested.resolve(keys, ::selectable)
    SideEffect { state.reconcile(requested, resolved, keys.isEmpty()) }

    // Keep retained actions tied to the latest list, even when the bar becomes empty.
    val dispatch by rememberUpdatedState<(BasicItem, Int?) -> Unit> { item, index ->
        if (!visibilityState.isVisible) return@rememberUpdatedState
        val additional = config.additionalItems
        if (index == null) {
            if (item != additional?.startItem && item != additional?.endItem) return@rememberUpdatedState
            if (!item.interaction.enabled) return@rememberUpdatedState
        } else {
            if (items.getOrNull(index) != item) return@rememberUpdatedState
            val current = state.selection.resolve(items.map { it.key }, ::selectable).index
            if (!item.interaction.shouldDispatchClick(current, index)) return@rememberUpdatedState
            if (item.interaction.selectionMode != BottomBarSelectionMode.NONE) {
                val next = item.interaction.nextSelectedIndex(current, index)
                state.selectItem(next, if (next != null) item.key else null)
            }
        }
        item.onClick.onClick(item, index)
        onItemClick(item, index)
    }
    val handleClick: (BasicItem, Int?) -> Unit = { item, index -> dispatch(item, index) }

    if (items.isEmpty() && config.additionalItems?.startItem == null &&
        config.additionalItems?.endItem == null
    ) return

    val selectedIndex = resolved.index
    var hoveredIndex by remember { mutableStateOf<Int?>(null) }
    val indicatorOffset by animateDpAsState(
        targetValue = selectedIndex?.let {
            basicBarItemOffset(it, config.itemSize, config.itemSpacing)
        } ?: basicBarItemOffset(0, config.itemSize, config.itemSpacing),
        label = "Basic bottom bar indicator",
    )

    val handleHover: (Int, Boolean) -> Unit = { index, isHovered ->
        if (isHovered) {
            hoveredIndex = index
        } else if (hoveredIndex == index) {
            hoveredIndex = null
        }
    }
    val dock = config.dock
    if (dock != null) {
        DockableBasicBar(
            items = items,
            selectedIndex = selectedIndex,
            hoveredIndex = hoveredIndex,
            indicatorOffset = indicatorOffset,
            config = config,
            dock = dock,
            dockState = dockState,
            visibilityState = visibilityState,
            visibilityConfig = visibilityConfig,
            modifier = modifier,
            onHover = handleHover,
            onItemClick = handleClick,
            onDock = onDock,
        )
        return
    }

    AnimatedBottomBarVisibility(
        state = visibilityState,
        modifier = modifier,
        config = visibilityConfig,
        direction = config.position.visibilityDirection(),
    ) {
        BasicBarStrip(
            visible = visibilityState.isVisible,
            items = items,
            selectedIndex = selectedIndex,
            hoveredIndex = hoveredIndex,
            indicatorOffset = indicatorOffset,
            config = config,
            modifier = Modifier,
            onHover = handleHover,
            onItemClick = handleClick,
        )
    }
}

/** A null click handler renders a passive dock preview without input or scroll targets. */
@Composable
internal fun BasicBarStrip(
    items: List<BasicItem>,
    selectedIndex: Int?,
    hoveredIndex: Int?,
    indicatorOffset: Dp,
    config: BasicBarConfig,
    modifier: Modifier,
    onHover: (Int, Boolean) -> Unit,
    onItemClick: ((BasicItem, Int?) -> Unit)?,
    surfaceBorder: BorderStroke? = null,
    visible: Boolean = true,
) {
    if (config.position.isHorizontal) {
        HorizontalBasicBar(
            items = items,
            selectedIndex = selectedIndex,
            hoveredIndex = hoveredIndex,
            indicatorOffset = indicatorOffset,
            config = config,
            modifier = modifier,
            onHover = onHover,
            onItemClick = onItemClick,
            surfaceBorder = surfaceBorder,
            visible = visible,
        )
    } else {
        VerticalBasicBar(
            items = items,
            selectedIndex = selectedIndex,
            hoveredIndex = hoveredIndex,
            indicatorOffset = indicatorOffset,
            config = config,
            modifier = modifier,
            onHover = onHover,
            onItemClick = onItemClick,
            surfaceBorder = surfaceBorder,
            visible = visible,
        )
    }
}

internal fun BasicBarPosition.visibilityDirection(): BottomBarVisibilityDirection = when (this) {
    BasicBarPosition.HorizontalBottom -> BottomBarVisibilityDirection.DOWN
    BasicBarPosition.HorizontalTop -> BottomBarVisibilityDirection.UP
    BasicBarPosition.VerticalLeft -> BottomBarVisibilityDirection.START
    BasicBarPosition.VerticalRight -> BottomBarVisibilityDirection.END
}
