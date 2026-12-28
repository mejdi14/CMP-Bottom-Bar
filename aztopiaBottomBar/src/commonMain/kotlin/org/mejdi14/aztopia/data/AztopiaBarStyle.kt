package org.mejdi14.aztopia.data

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Appearance of the navigation surface. [height] is the preferred closed height.
 * The surface grows to fit larger controls when space permits. [actionGap] is the
 * minimum preferred gap between adjacent quick actions and above the surface.
 */
data class AztopiaBarStyle(
    val backgroundColor: Color = Color.White,
    val shape: Shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
    val height: Dp = 100.dp,
    val actionGap: Dp = 8.dp,
) {
    init {
        require(height.value.isFinite() && height > 0.dp) { "height must be finite and positive" }
        require(actionGap.value.isFinite() && actionGap >= 0.dp) { "actionGap must be finite and nonnegative" }
    }
}

/**
 * Localizable toggle state and click labels. Nonblank icon descriptions take precedence
 * over the [toggle], [first], [second] and [third] fallback descriptions.
 */
data class AztopiaActionLabels(
    val toggle: String = "Quick actions",
    val expanded: String = "Expanded",
    val collapsed: String = "Collapsed",
    val expand: String = "Show quick actions",
    val collapse: String = "Hide quick actions",
    val first: String = "Quick action 1",
    val second: String = "Quick action 2",
    val third: String = "Quick action 3",
)
