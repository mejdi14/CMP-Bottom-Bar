package org.mejdi14.glass.bottombar

import androidx.compose.ui.graphics.Color

data class GlassBarItemVisualState(
    val selected: Boolean,
    val hovered: Boolean,
    val active: Boolean,
    val contentColor: Color,
    val accentColor: Color,
)
