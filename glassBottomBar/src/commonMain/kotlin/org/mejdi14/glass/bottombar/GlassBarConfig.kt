package org.mejdi14.glass.bottombar

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class GlassBarConfig(
    val maxWidth: Dp = 365.dp,
    val barHeight: Dp = 42.dp,
    val barPadding: Dp = 4.dp,
    val itemHorizontalPadding: Dp = 12.dp,
    val compactItemHorizontalPadding: Dp = 6.dp,
    val shape: Shape = RoundedCornerShape(99.dp),
    val itemShape: Shape = RoundedCornerShape(99.dp),
    val containerColor: Color = Color(0x80121212),
    val borderColor: Color = Color(0x18FFFFFF),
    val contentColor: Color = Color(0xFFFAFAFA),
    val selectedContainerColor: Color = Color(0xFFFAFAFA),
    val selectedContentColor: Color = Color(0xFF121212),
    val indicatorWidth: Dp = 4.dp,
    val indicatorHeight: Dp = 2.dp,
    val indicatorBottomPadding: Dp = 4.dp,
    val indicatorStartOffset: Dp = (-3).dp,
    val labelStyle: TextStyle = TextStyle(
        fontSize = 14.sp,
        lineHeight = 18.2.sp,
    ),
    val animationMillis: Int = 180,
    val elevation: Dp = 18.dp,
) {
    init {
        require(maxWidth > 0.dp) { "maxWidth must be greater than zero." }
        require(barHeight > 0.dp) { "barHeight must be greater than zero." }
        require(barPadding >= 0.dp) { "barPadding must not be negative." }
        require(itemHorizontalPadding >= 0.dp) { "itemHorizontalPadding must not be negative." }
        require(compactItemHorizontalPadding >= 0.dp) { "compactItemHorizontalPadding must not be negative." }
        require(indicatorWidth >= 0.dp) { "indicatorWidth must not be negative." }
        require(indicatorHeight >= 0.dp) { "indicatorHeight must not be negative." }
        require(indicatorBottomPadding >= 0.dp) { "indicatorBottomPadding must not be negative." }
        require(animationMillis >= 0) { "animationMillis must not be negative." }
        require(elevation >= 0.dp) { "elevation must not be negative." }
    }
}
