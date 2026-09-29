package org.mejdi14.morphing.bottombar

import androidx.compose.ui.graphics.Color

data class MorphingBarItemVisualState(
    val selected: Boolean,
    val hovered: Boolean,
    val expanded: Boolean,
    val contentColor: Color,
)
