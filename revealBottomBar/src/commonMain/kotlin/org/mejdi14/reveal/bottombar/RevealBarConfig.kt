package org.mejdi14.reveal.bottombar

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class RevealBarConfig(
    val itemSize: Dp = 48.dp,
    val expandedItemWidth: Dp = 112.dp,
    val itemSpacing: Dp = 3.dp,
    val itemShape: Shape = RoundedCornerShape(3.dp),
    val itemColor: Color = Color(0xFF292929),
    val activeItemColor: Color = Color(0xFF3166E8),
    val contentColor: Color = Color(0xFFF4F4F4),
    val badgeColor: Color = Color(0xFF2F6FEA),
    val badgeBorderColor: Color = Color(0xFF111111),
    val badgeSize: Dp = 11.dp,
    val badgeBorderWidth: Dp = 2.dp,
    val labelStyle: TextStyle = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.25.sp,
    ),
    val widthAnimationDampingRatio: Float = 0.9f,
    val widthAnimationStiffness: Float = 380f,
    val colorAnimationMillis: Int = 180,
    val contentAnimationMillis: Int = 190,
) {
    init {
        require(itemSize > 0.dp) { "itemSize must be greater than zero." }
        require(expandedItemWidth >= itemSize) { "expandedItemWidth must not be smaller than itemSize." }
        require(itemSpacing >= 0.dp) { "itemSpacing must not be negative." }
        require(badgeSize >= 0.dp) { "badgeSize must not be negative." }
        require(badgeBorderWidth >= 0.dp) { "badgeBorderWidth must not be negative." }
        require(widthAnimationDampingRatio > 0f) { "widthAnimationDampingRatio must be greater than zero." }
        require(widthAnimationStiffness > 0f) { "widthAnimationStiffness must be greater than zero." }
        require(colorAnimationMillis >= 0) { "colorAnimationMillis must not be negative." }
        require(contentAnimationMillis >= 0) { "contentAnimationMillis must not be negative." }
    }
}
