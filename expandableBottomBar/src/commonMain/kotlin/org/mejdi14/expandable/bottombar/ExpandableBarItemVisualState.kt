package org.mejdi14.expandable.bottombar

import androidx.compose.ui.graphics.Color

data class ExpandableBarItemVisualState(
    val selected: Boolean,
    val hovered: Boolean,
    val expanded: Boolean,
    val contentColor: Color,
)
