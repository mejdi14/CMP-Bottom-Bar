package org.mejdi14.gallery.bottombar

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class GalleryBarConfig(
    val itemSize: Dp = 42.dp,
    val selectedItemSize: Dp = 76.dp,
    val neighborItemScale: Float = 1.14f,
    val itemSpacing: Dp = 10.dp,
    val cornerRadius: Dp = 10.dp,
    val selectedCornerRadius: Dp = 18.dp,
    val frameColor: Color = Color(0xFF2B2925),
    val frameWidth: Dp = 1.dp,
    val haloColor: Color = Color(0xFFF8F4EC),
    val haloWidth: Dp = 2.1.dp,
    val selectedBottomOffset: Dp = 3.dp,
    val visibilityStaggerMillis: Int = 50,
    val selectOnHover: Boolean = false,
) {
    init {
        require(itemSize > 0.dp) { "itemSize must be greater than zero." }
        require(selectedItemSize >= itemSize) {
            "selectedItemSize must be greater than or equal to itemSize."
        }
        require(neighborItemScale >= 1f) { "neighborItemScale must be at least one." }
        require(itemSpacing >= 0.dp) { "itemSpacing must not be negative." }
        require(cornerRadius >= 0.dp) { "cornerRadius must not be negative." }
        require(selectedCornerRadius >= 0.dp) { "selectedCornerRadius must not be negative." }
        require(frameWidth >= 0.dp) { "frameWidth must not be negative." }
        require(haloWidth >= 0.dp) { "haloWidth must not be negative." }
        require(selectedBottomOffset >= 0.dp) { "selectedBottomOffset must not be negative." }
        require(visibilityStaggerMillis >= 0) {
            "visibilityStaggerMillis must not be negative."
        }
    }
}
