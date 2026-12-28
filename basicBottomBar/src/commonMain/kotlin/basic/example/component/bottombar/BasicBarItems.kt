package basic.mejdi14.component.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import basic.mejdi14.component.bottombar.icon.BasicBarIconComposable
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicBarPosition
import basic.mejdi14.component.data.BasicItem
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode
import org.mejdi14.core.bottombar.tooltip.TooltipSide
import org.mejdi14.core.bottombar.tooltip.morphTooltipAnchor

@Composable
internal fun BasicBarItemBackground(
    item: BasicItem,
    isSelected: Boolean,
    isHovered: Boolean,
    config: BasicBarConfig,
    itemSize: Dp,
) {
    val color = when {
        isSelected -> item.selectedBackgroundColor
        isHovered -> config.hoverColor
        else -> item.backgroundColor
    }
    Box(basicBarItemSlotModifier(config, itemSize)) {
        Box(
            Modifier
                .align(Alignment.Center)
                .size(itemSize)
                .background(color = color, shape = item.shape)
        )
    }
}

@Composable
internal fun BasicBarItemForeground(
    item: BasicItem,
    index: Int,
    isSelected: Boolean,
    config: BasicBarConfig,
    itemSize: Dp,
    visible: Boolean,
    onHover: (Int, Boolean) -> Unit,
    onClick: ((BasicItem, Int?) -> Unit)?,
) {
    if (onClick == null) {
        Box(basicBarItemSlotModifier(config, itemSize)) {
            BasicBarIconComposable(
                iconStyle = config.iconStyle,
                item = item,
                modifier = Modifier.align(Alignment.Center).sizeIn(maxWidth = itemSize, maxHeight = itemSize).size(item.size),
                isSelectedIndex = false,
                preview = true,
            )
        }
        return
    }

    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val enabled = visible && item.interaction.enabled
    // Pair every enter with an exit, including replacement, disabling and disposal.
    DisposableEffect(item, index, enabled, hovered) {
        val dispatchHover = enabled && hovered
        if (dispatchHover) {
            onHover(index, true)
            item.onHover.onHover(item, true)
        }
        onDispose {
            if (dispatchHover) {
                onHover(index, false)
                item.onHover.onHover(item, false)
            }
        }
    }
    val activation = if (item.interaction.selectionMode == BottomBarSelectionMode.NONE) {
        Modifier.clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
        ) { onClick(item, index) }
    } else {
        Modifier.selectable(
            selected = isSelected,
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null,
            role = Role.Tab,
        ) { onClick(item, index) }
    }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val side = when (config.position) {
        BasicBarPosition.HorizontalBottom -> TooltipSide.Above
        BasicBarPosition.HorizontalTop -> TooltipSide.Below
        BasicBarPosition.VerticalLeft -> if (rtl) TooltipSide.Left else TooltipSide.Right
        BasicBarPosition.VerticalRight -> if (rtl) TooltipSide.Right else TooltipSide.Left
    }
    Box(basicBarItemSlotModifier(config, itemSize)) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(itemSize)
                .morphTooltipAnchor(
                    label = item.hoverText.takeIf { enabled },
                    interactionSource = interactionSource,
                    side = side,
                    gap = config.contentPadding + config.hoverTextStyle.gap + (config.itemSize - itemSize),
                )
                .hoverable(interactionSource, enabled = enabled)
                .basicFocusRing(item.shape, index)
                .badgeStatus(item.badge)
                .then(activation),
        ) {
            BasicBarIconComposable(
                iconStyle = config.iconStyle,
                item = item,
                modifier = Modifier.align(Alignment.Center).size(item.size),
                isSelectedIndex = isSelected,
            )
            BasicItemBadge(item.badge)
        }
    }
}

private fun basicBarItemSlotModifier(
    config: BasicBarConfig,
    itemSize: Dp,
): Modifier = if (config.position.isHorizontal) {
    Modifier.width(config.itemSize).height(itemSize)
} else {
    Modifier.width(itemSize).height(config.itemSize)
}
