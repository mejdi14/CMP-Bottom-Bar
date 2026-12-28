package basic.mejdi14.component.bottombar.additional

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import basic.mejdi14.component.bottombar.BasicItemBadge
import basic.mejdi14.component.bottombar.badgeStatus
import basic.mejdi14.component.bottombar.basicFocusRing
import basic.mejdi14.component.bottombar.icon.BasicBarIconComposable
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicItem

@Composable
internal fun BasicAdditionalItem(
    item: BasicItem?,
    config: BasicBarConfig,
    visible: Boolean,
    onClick: ((BasicItem, Int?) -> Unit)?,
) {
    if (item == null) {
        Box(Modifier.size(config.itemSize))
        return
    }

    val activation = if (onClick == null) Modifier else Modifier
        .basicFocusRing(item.shape)
        .badgeStatus(item.badge)
        .clickable(enabled = visible && item.interaction.enabled, role = Role.Button) { onClick(item, null) }
    Box(
        modifier = Modifier
            .size(config.itemSize)
            .background(color = item.backgroundColor, shape = item.shape)
            .then(activation),
    ) {
        BasicBarIconComposable(
            iconStyle = config.iconStyle,
            item = item,
            modifier = Modifier.align(Alignment.Center).size(item.size),
            isSelectedIndex = false,
            preview = onClick == null,
        )
        if (onClick != null) BasicItemBadge(item.badge)
    }
}
