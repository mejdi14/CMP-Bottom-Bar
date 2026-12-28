package basic.mejdi14.component.bottombar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import basic.mejdi14.component.bottombar.additional.BasicAdditionalItem
import basic.mejdi14.component.bottombar.hover.BasicBarHoverLabel
import basic.mejdi14.component.bottombar.indicator.BasicBarIndicator
import basic.mejdi14.component.bottombar.indicator.basicBarIndicatorLayout
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicItem

@Composable
internal fun VerticalBasicBar(
    items: List<BasicItem>,
    selectedIndex: Int?,
    hoveredIndex: Int?,
    indicatorOffset: Dp,
    config: BasicBarConfig,
    modifier: Modifier,
    visible: Boolean,
    onHover: (Int, Boolean) -> Unit,
    onItemClick: ((BasicItem, Int?) -> Unit)?,
    surfaceBorder: BorderStroke? = null,
) {
    val additionalItems = config.additionalItems
    val hasAdditionalItems = additionalItems?.startItem != null || additionalItems?.endItem != null

    Column(
        // Scroll the whole strip, including auxiliary actions, as one coordinate space.
        // The scroll modifier measures content unconstrained on its main axis,
        // preserving fixed item slots and the indicator's relative offsets.
        modifier = modifier.padding(config.outerPadding).basicBarViewport(config, selectedIndex, onItemClick == null, visible),
        verticalArrangement = Arrangement.spacedBy(config.itemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (hasAdditionalItems && (items.isNotEmpty() || additionalItems.startItem != null)) {
            BasicAdditionalItem(
                item = additionalItems.startItem,
                config = config,
                visible = visible,
                onClick = onItemClick,
            )
        }

        if (items.isNotEmpty()) Box {
            VerticalBarSurface(
                items = items,
                selectedIndex = selectedIndex,
                hoveredIndex = hoveredIndex,
                indicatorOffset = indicatorOffset,
                config = config,
                visible = visible,
                onHover = onHover,
                onItemClick = onItemClick,
                border = surfaceBorder,
            )
            BasicBarHoverLabel(
                item = hoveredIndex?.let(items::getOrNull),
                index = hoveredIndex,
                config = config,
            )
        }

        if (hasAdditionalItems && (items.isNotEmpty() || additionalItems.endItem != null)) {
            BasicAdditionalItem(
                item = additionalItems.endItem,
                config = config,
                visible = visible,
                onClick = onItemClick,
            )
        }
    }
}

@Composable
private fun VerticalBarSurface(
    items: List<BasicItem>,
    selectedIndex: Int?,
    hoveredIndex: Int?,
    indicatorOffset: Dp,
    config: BasicBarConfig,
    visible: Boolean,
    onHover: (Int, Boolean) -> Unit,
    onItemClick: ((BasicItem, Int?) -> Unit)?,
    border: BorderStroke?,
) {
    val stripHeight = basicBarStripSize(items.size, config.itemSize, config.itemSpacing)
    val indicatorLayout = basicBarIndicatorLayout(config.indicator, config.itemSize)
    Box(
        modifier = Modifier
            .background(color = config.containerColor, shape = config.shape)
            .then(if (border != null) Modifier.border(border, config.shape) else Modifier)
            .padding(config.contentPadding),
    ) {
        Box(Modifier.width(indicatorLayout.slotSize).height(stripHeight)) {
            if (onItemClick != null) Column(
                modifier = Modifier.offset(x = indicatorLayout.itemCrossAxisOffset),
                verticalArrangement = Arrangement.spacedBy(config.itemSpacing),
            ) {
                items.forEachIndexed { index, item ->
                    BasicBarItemBackground(
                        item = item,
                        isSelected = selectedIndex == index,
                        isHovered = hoveredIndex == index && selectedIndex != index,
                        config = config,
                        itemSize = indicatorLayout.itemSize,
                    )
                }
            }
            if (selectedIndex != null) {
                BasicBarIndicator(
                    config = config.indicator,
                    offset = indicatorOffset,
                    barPosition = config.position,
                    itemSize = config.itemSize,
                )
            }
            Column(
                modifier = Modifier.offset(x = indicatorLayout.itemCrossAxisOffset),
                verticalArrangement = Arrangement.spacedBy(config.itemSpacing),
            ) {
                items.forEachIndexed { index, item ->
                    key(item.key ?: index) {
                        BasicBarItemForeground(
                            item = item,
                            index = index,
                            isSelected = selectedIndex == index,
                            config = config,
                            itemSize = indicatorLayout.itemSize,
                            onHover = onHover,
                            visible = visible,
                            onClick = onItemClick,
                        )
                    }
                }
            }
        }
    }
}
