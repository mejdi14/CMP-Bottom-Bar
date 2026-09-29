package org.mejdi14.expandable.bottombar

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ExpandableBarConfig(
    val containerColor: Color = Color(0xFF1A1A1D),
    val contentColor: Color = Color(0xFFE8E8EC),
    val secondaryContentColor: Color = Color(0xFF8D8D98),
    val selectedContainerColor: Color = Color(0xFF2B2B30),
    val hoverContainerColor: Color = Color(0xFF242429),
    val dividerColor: Color = Color(0xFF29292E),
    val shape: Shape = RoundedCornerShape(18.dp),
    val itemShape: Shape = RoundedCornerShape(15.dp),
    val itemHeight: Dp = 34.dp,
    val iconSize: Dp = 17.dp,
    val itemHorizontalPadding: Dp = 9.dp,
    val itemSpacing: Dp = 1.dp,
    val navigationPadding: Dp = 7.dp,
    val panelWidth: Dp = 264.dp,
    val panelPadding: Dp = 10.dp,
    val elevation: Dp = 18.dp,
    val labelStyle: TextStyle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
    val contentAnimationMillis: Int = 220,
    val sizeAnimationDampingRatio: Float = 1f,
    val sizeAnimationStiffness: Float = 420f,
) {
    init {
        require(itemHeight > 0.dp) { "itemHeight must be greater than zero." }
        require(iconSize > 0.dp) { "iconSize must be greater than zero." }
        require(iconSize <= itemHeight) { "iconSize must not exceed itemHeight." }
        require(itemHorizontalPadding >= 0.dp) { "itemHorizontalPadding must not be negative." }
        require(itemSpacing >= 0.dp) { "itemSpacing must not be negative." }
        require(navigationPadding >= 0.dp) { "navigationPadding must not be negative." }
        require(panelWidth > 0.dp) { "panelWidth must be greater than zero." }
        require(panelPadding >= 0.dp) { "panelPadding must not be negative." }
        require(elevation >= 0.dp) { "elevation must not be negative." }
        require(contentAnimationMillis >= 0) { "contentAnimationMillis must not be negative." }
        require(sizeAnimationDampingRatio > 0f) { "sizeAnimationDampingRatio must be greater than zero." }
        require(sizeAnimationStiffness > 0f) { "sizeAnimationStiffness must be greater than zero." }
    }

    companion object {
        fun light() = ExpandableBarConfig(
            containerColor = Color(0xFFFFFFFF),
            contentColor = Color(0xFF30313A),
            secondaryContentColor = Color(0xFF777985),
            selectedContainerColor = Color(0xFFF0F1F4),
            hoverContainerColor = Color(0xFFF5F5F7),
            dividerColor = Color(0xFFE9E9ED),
            elevation = 14.dp,
        )
    }
}
