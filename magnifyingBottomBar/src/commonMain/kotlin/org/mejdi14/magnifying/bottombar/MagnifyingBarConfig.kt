package org.mejdi14.magnifying.bottombar

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class MagnifyingBarConfig(
    val baseItemSize: Dp = 52.dp,
    val maxScale: Float = 1.7f,
    val effectWidth: Dp = 240.dp,
    val itemSpacing: Dp = 5.dp,
    val containerPadding: Dp = 8.dp,
    val containerShape: Shape = RoundedCornerShape(22.dp),
    val containerColor: Color = Color(0xBF2D2D2D),
    val borderColor: Color = Color(0x26FFFFFF),
    val openIndicatorColor: Color = Color(0xD9FFFFFF),
    val openIndicatorSize: Dp = 4.dp,
    val openIndicatorOffset: Dp = 2.dp,
    val elevation: Dp = 20.dp,
    val animationDampingRatio: Float = 1f,
    val animationStiffness: Float = 420f,
    val bounceHeightFraction: Float = 0.16f,
    val bounceUpMillis: Int = 140,
    val bounceDownMillis: Int = 220,
) {
    init {
        require(baseItemSize > 0.dp) { "baseItemSize must be greater than zero." }
        require(maxScale >= 1f) { "maxScale must be at least one." }
        require(effectWidth > 0.dp) { "effectWidth must be greater than zero." }
        require(itemSpacing >= 0.dp) { "itemSpacing must not be negative." }
        require(containerPadding >= 0.dp) { "containerPadding must not be negative." }
        require(openIndicatorSize >= 0.dp) { "openIndicatorSize must not be negative." }
        require(openIndicatorOffset >= 0.dp) { "openIndicatorOffset must not be negative." }
        require(elevation >= 0.dp) { "elevation must not be negative." }
        require(animationDampingRatio > 0f) { "animationDampingRatio must be greater than zero." }
        require(animationStiffness > 0f) { "animationStiffness must be greater than zero." }
        require(bounceHeightFraction >= 0f) { "bounceHeightFraction must not be negative." }
        require(bounceUpMillis >= 0) { "bounceUpMillis must not be negative." }
        require(bounceDownMillis >= 0) { "bounceDownMillis must not be negative." }
    }
}
