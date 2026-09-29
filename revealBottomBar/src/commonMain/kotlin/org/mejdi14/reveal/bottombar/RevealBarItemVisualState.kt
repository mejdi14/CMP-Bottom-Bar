package org.mejdi14.reveal.bottombar

import androidx.compose.ui.graphics.Color

data class RevealBarItemVisualState(
    val active: Boolean,
    val selected: Boolean,
    val hovered: Boolean,
    val contentColor: Color,
)
