package basic.mejdi14.component.bottombar

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityDirection
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState

/**
 * A compact icon bar laid out along [BasicBarConfig.position].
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
    if (items.isEmpty() && config.additionalItems?.startItem == null &&
        config.additionalItems?.endItem == null
    ) return

    val selectedIndex = normalizedBasicBarIndex(state.selectedIndex, items.size)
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
    val handleClick: (Int) -> Unit = { index ->
        val item = items[index]
        val currentIndex = normalizedBasicBarIndex(state.selectedIndex, items.size)
        if (item.interaction.shouldDispatchClick(currentIndex, index)) {
            state.select(item.interaction.nextSelectedIndex(currentIndex, index))
            item.onClick.onClick(item, index)
            onItemClick(item, index)
        }
    }
    val handleAdditionalClick: (BasicItem) -> Unit = { item ->
        if (item.interaction.enabled) {
            item.onClick.onClick(item, null)
            onItemClick(item, null)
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
            onAdditionalItemClick = handleAdditionalClick,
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
            items = items,
            selectedIndex = selectedIndex,
            hoveredIndex = hoveredIndex,
            indicatorOffset = indicatorOffset,
            config = config,
            modifier = Modifier,
            onHover = handleHover,
            onItemClick = handleClick,
            onAdditionalItemClick = handleAdditionalClick,
        )
    }
}

@Composable
internal fun BasicBarStrip(
    items: List<BasicItem>,
    selectedIndex: Int?,
    hoveredIndex: Int?,
    indicatorOffset: Dp,
    config: BasicBarConfig,
    modifier: Modifier,
    onHover: (Int, Boolean) -> Unit,
    onItemClick: (Int) -> Unit,
    onAdditionalItemClick: (BasicItem) -> Unit,
    surfaceBorder: BorderStroke? = null,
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
            onAdditionalItemClick = onAdditionalItemClick,
            surfaceBorder = surfaceBorder,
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
            onAdditionalItemClick = onAdditionalItemClick,
            surfaceBorder = surfaceBorder,
        )
    }
}

internal fun BasicBarPosition.visibilityDirection(): BottomBarVisibilityDirection = when (this) {
    BasicBarPosition.HorizontalBottom -> BottomBarVisibilityDirection.DOWN
    BasicBarPosition.HorizontalTop -> BottomBarVisibilityDirection.UP
    BasicBarPosition.VerticalLeft -> BottomBarVisibilityDirection.START
    BasicBarPosition.VerticalRight -> BottomBarVisibilityDirection.END
}
