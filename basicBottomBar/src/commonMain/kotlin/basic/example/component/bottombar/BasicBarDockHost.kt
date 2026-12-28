package basic.mejdi14.component.bottombar

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import basic.mejdi14.component.bottombar.icon.BasicBarIconComposable
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicBarDockConfig
import basic.mejdi14.component.data.BasicBarDockState
import basic.mejdi14.component.data.BasicBarPosition
import basic.mejdi14.component.data.BasicItem
import org.mejdi14.core.bottombar.dock.BottomBarDockHost
import org.mejdi14.core.bottombar.listener.BottomBarClickListener
import org.mejdi14.core.bottombar.listener.BottomBarHoverListener
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState

/**
 * A Basic bar on the shared dock host. Ghost slots preview the bar itself, laid out for
 * each edge in a grey silhouette; the puck carries the selected item's icon.
 */
@Composable
internal fun DockableBasicBar(
    items: List<BasicItem>,
    selectedIndex: Int?,
    hoveredIndex: Int?,
    indicatorOffset: Dp,
    config: BasicBarConfig,
    dock: BasicBarDockConfig,
    dockState: BasicBarDockState,
    visibilityState: BottomBarVisibilityState,
    visibilityConfig: BottomBarVisibilityConfig,
    modifier: Modifier,
    onHover: (Int, Boolean) -> Unit,
    onItemClick: (Int) -> Unit,
    onAdditionalItemClick: (BasicItem) -> Unit,
    onDock: (BasicBarPosition) -> Unit,
) {
    val positions = remember(dock.positions) {
        BasicBarPosition.entries.filter { it in dock.positions }
    }
    val ghostItems = remember(items) { items.map(BasicItem::asDockGhost) }
    val puckItem = items.getOrNull(selectedIndex ?: 0)

    BottomBarDockHost(
        position = dockState.position,
        positions = positions,
        onDock = { destination ->
            if (destination != dockState.position) {
                dockState.dockTo(destination)
                onDock(destination)
            }
        },
        alignment = BasicBarPosition::dockAlignment,
        puckSize = config.itemSize,
        puckShape = config.shape,
        puckColor = dock.puckColor ?: config.containerColor,
        modifier = modifier,
        style = dock.style,
        puckSettleInset = config.outerPadding + config.contentPadding + config.itemSize / 2,
        accessibilityLabel = { "Dock bar ${it.dockLabel}" },
        onDraggingChange = { dockState.isDragging = it },
        ghost = { slotPosition, border ->
            val slotConfig = remember(config, slotPosition, dock.style.slotColor) {
                config.copy(position = slotPosition, containerColor = dock.style.slotColor)
            }
            BasicBarStrip(
                items = ghostItems,
                selectedIndex = null,
                hoveredIndex = null,
                indicatorOffset = 0.dp,
                config = slotConfig,
                modifier = Modifier,
                onHover = { _, _ -> },
                onItemClick = {},
                onAdditionalItemClick = {},
                surfaceBorder = border,
            )
        },
        puck = {
            if (puckItem != null) {
                BasicBarIconComposable(
                    iconStyle = config.iconStyle,
                    item = puckItem,
                    modifier = Modifier.align(Alignment.Center).size(puckItem.size),
                    isSelectedIndex = true,
                )
            }
        },
    ) { position, dockHandle ->
        val barConfig = remember(config, position) { config.copy(position = position) }
        AnimatedBottomBarVisibility(
            state = visibilityState,
            config = visibilityConfig,
            direction = position.visibilityDirection(),
        ) {
            BasicBarStrip(
                items = items,
                selectedIndex = selectedIndex,
                hoveredIndex = hoveredIndex,
                indicatorOffset = indicatorOffset,
                config = barConfig,
                modifier = dockHandle,
                onHover = onHover,
                onItemClick = onItemClick,
                onAdditionalItemClick = onAdditionalItemClick,
            )
        }
    }
}

internal fun BasicBarPosition.dockAlignment(): Alignment = when (this) {
    BasicBarPosition.HorizontalBottom -> Alignment.BottomCenter
    BasicBarPosition.HorizontalTop -> Alignment.TopCenter
    BasicBarPosition.VerticalLeft -> Alignment.CenterStart
    BasicBarPosition.VerticalRight -> Alignment.CenterEnd
}

private val BasicBarPosition.dockLabel: String
    get() = when (this) {
        BasicBarPosition.HorizontalBottom -> "to bottom"
        BasicBarPosition.HorizontalTop -> "to top"
        BasicBarPosition.VerticalLeft -> "to left"
        BasicBarPosition.VerticalRight -> "to right"
    }

private fun BasicItem.asDockGhost(): BasicItem = copy(
    backgroundColor = Color.Transparent,
    selectedBackgroundColor = Color.Transparent,
    onClick = BottomBarClickListener { _, _ -> },
    onHover = BottomBarHoverListener { _, _ -> },
)
