package org.mejdi14.tinyGlide.bottombar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.mejdi14.core.bottombar.dock.BottomBarDockHost
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.tinyGlide.data.TinyGlideDockConfig
import org.mejdi14.tinyGlide.data.TinyGlideDockEdge
import org.mejdi14.tinyGlide.data.TinyGlideDockState
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.data.TinyGlideItemPosition
import org.mejdi14.tinyGlide.data.TinyGlideItemVisualState

private val GhostShape = RoundedCornerShape(22.dp)
private val GhostPadding = 8.dp

/**
 * A TinyGlide bar on the shared dock host. Each ghost is a grey pill holding the bar's
 * items laid out for that edge; the puck carries the selected item, or the first one.
 */
@Composable
internal fun DockableTinyGlideBar(
    bottomBarItems: List<TinyGlideItem>,
    modifier: Modifier,
    dock: TinyGlideDockConfig,
    dockState: TinyGlideDockState,
    visibilityState: BottomBarVisibilityState,
    onDock: (TinyGlideDockEdge) -> Unit,
    selectedItem: TinyGlideItem?,
    edgePadding: Dp,
    parentContent: TinyGlideItemContent,
    bar: @Composable (edge: TinyGlideDockEdge, dockHandle: Modifier) -> Unit,
) {
    val puckItem = selectedItem?.takeIf { it in bottomBarItems } ?: bottomBarItems.firstOrNull()
    if (puckItem == null) {
        bar(dockState.edge, Modifier)
        return
    }
    val puckIndex = bottomBarItems.indexOf(puckItem)

    val visible = visibilityState.isVisible
    BottomBarDockHost(
        position = dockState.edge,
        positions = if (visible) TinyGlideDockEdge.entries.filter { it in dock.edges } else emptyList(),
        onDock = { destination ->
            if (visibilityState.isVisible && destination != dockState.edge) {
                dockState.dockTo(destination)
                onDock(destination)
            }
        },
        alignment = TinyGlideDockEdge::dockAlignment,
        puckSize = puckItem.size,
        puckShape = puckItem.shape,
        puckColor = dock.puckColor ?: puckItem.backgroundColor,
        modifier = modifier,
        style = dock.style,
        puckSettleInset = edgePadding + GhostPadding + puckItem.size / 2,
        accessibilityLabel = { "Dock bar ${it.dockLabel}" },
        onDraggingChange = { dockState.isDragging = it },
        ghost = { edge, border ->
            TinyGlideDockGhost(
                items = bottomBarItems,
                edge = edge,
                color = dock.style.slotColor,
                border = border,
                edgePadding = edgePadding,
                parentContent = parentContent,
            )
        },
        puck = {
            parentContent(
                puckItem,
                TinyGlideItemPosition(parentIndex = puckIndex),
                TinyGlideItemVisualState(
                    isSelected = true,
                    isExpanded = false,
                    isHovered = false,
                    isFocused = false,
                    displaySize = puckItem.size,
                ),
            )
        },
        bar = { edge, handle -> bar(edge, if (visible) handle else Modifier) },
    )
}

@Composable
private fun TinyGlideDockGhost(
    items: List<TinyGlideItem>,
    edge: TinyGlideDockEdge,
    color: androidx.compose.ui.graphics.Color,
    border: BorderStroke?,
    edgePadding: Dp,
    parentContent: TinyGlideItemContent,
) {
    val surface = Modifier
        .padding(edgePadding)
        .background(color, GhostShape)
        .then(if (border != null) Modifier.border(border, GhostShape) else Modifier)
        .padding(GhostPadding)
    val ghostItem: @Composable (Int, TinyGlideItem) -> Unit = { index, item ->
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(item.size)
                .background(item.backgroundColor, item.shape),
        ) {
            parentContent(
                item,
                TinyGlideItemPosition(parentIndex = index),
                TinyGlideItemVisualState(
                    isSelected = false,
                    isExpanded = false,
                    isHovered = false,
                    isFocused = false,
                    displaySize = item.size,
                ),
            )
        }
    }
    // The real strip puts a separation spacer on both sides of every item.
    val gap = (items.firstOrNull()?.itemSeparationSpace ?: 0.dp) * 2
    // Ghosts only preview: they never scroll, and anything past the edge is clipped.
    if (edge == TinyGlideDockEdge.BOTTOM) {
        Row(
            modifier = surface.horizontalScroll(rememberScrollState(), enabled = false),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item -> ghostItem(index, item) }
        }
    } else {
        Column(
            modifier = surface.verticalScroll(rememberScrollState(), enabled = false),
            verticalArrangement = Arrangement.spacedBy(gap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items.forEachIndexed { index, item -> ghostItem(index, item) }
        }
    }
}

private fun TinyGlideDockEdge.dockAlignment(): Alignment = when (this) {
    TinyGlideDockEdge.BOTTOM -> Alignment.BottomCenter
    TinyGlideDockEdge.START -> Alignment.CenterStart
    TinyGlideDockEdge.END -> Alignment.CenterEnd
}

private val TinyGlideDockEdge.dockLabel: String
    get() = when (this) {
        TinyGlideDockEdge.BOTTOM -> "to bottom"
        TinyGlideDockEdge.START -> "to start"
        TinyGlideDockEdge.END -> "to end"
    }
