package org.mejdi14.glass.bottombar

import androidx.compose.ui.graphics.Color

data class GlassBarItemColors(
    val accentColor: Color,
    val hoverContainerColor: Color,
) {
    companion object {
        val Default = GlassBarItemColors(
            accentColor = Color(0xFF8B84F2),
            hoverContainerColor = Color(0xFF302D68),
        )
    }
}
