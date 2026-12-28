package org.mejdi14.aztopia.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.mejdi14.aztopia.data.AztopiaItem
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode

@Composable
internal fun AztopiaIcon(
    item: AztopiaItem,
    isSelected: Boolean,
    visible: Boolean,
    onClick: () -> Unit,
) {
    val selectable = item.interaction.selectionMode != BottomBarSelectionMode.NONE
    val size = item.size.coerceAtLeast(0.dp)
    Box(
        modifier = Modifier
            .size(size.coerceAtLeast(48.dp))
            .aztopiaFocusRing(item.shape)
            .semantics { if (selectable) selected = isSelected }
            .clickable(
                enabled = visible && item.interaction.enabled,
                role = if (selectable) Role.Tab else Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier.size(size).background(
                color = if (isSelected) item.selectedBackgroundColor else item.backgroundColor,
                shape = item.shape,
            ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(if (isSelected) item.icon.selectedResource else item.icon.resource),
                contentDescription = item.icon.contentDescription,
                tint = if (isSelected) item.icon.selectedTint else item.icon.tint,
                modifier = item.icon.modifier,
            )
        }
    }
}
