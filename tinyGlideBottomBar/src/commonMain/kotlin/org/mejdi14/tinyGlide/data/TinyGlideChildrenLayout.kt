package org.mejdi14.tinyGlide.data

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/**
 * Groups up to [itemsPerLine] commands in each row or column. The grid and optional
 * custom content scroll together when they exceed the available width or height.
 * Placement can flip inward if the requested side has too little room for a command.
 */
@Immutable
data class TinyGlideChildrenLayout(
    val itemsPerLine: Int = Int.MAX_VALUE,
    val lineSpacing: Dp = 8.dp,
    val customContentSize: DpSize = DpSize(180.dp, 48.dp),
    val customContentSpacing: Dp = 8.dp,
) {
    init {
        require(itemsPerLine > 0)
        require(lineSpacing >= 0.dp)
        require(customContentSize.width >= 0.dp)
        require(customContentSize.height >= 0.dp)
        require(customContentSpacing >= 0.dp)
    }
}
