package org.mejdi14.aztopia.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.mejdi14.aztopia.helper.AztopiaTrio
import org.mejdi14.core.bottombar.data.BottomBarIcon

/**
 * Center toggle and its three quick actions, ordered start, top, end.
 * [circularMovementRadius] requests the horizontal distance to the outer actions.
 * Layout expands small radii to avoid overlap and constrains large ones to the viewport.
 * [sizeDifference] reduces the quick-action diameter relative to [size].
 * [itemsOffsetOverlayFriction] controls the decorative stack behind the closed toggle.
 * Setting [enabled] to false closes the menu and disables the center button.
 */
data class AztopiaAnimatedComposable(
    val icon: BottomBarIcon,
    val size: Dp = 80.dp,
    val backgroundColor: Color = Color.Blue,
    val animatedCircleItems: AztopiaTrio<AztopiaAnimatedCircle>,
    val circularMovementRadius: Dp = 22.dp,
    val itemsOffsetOverlayFriction: Int = 5,
    val sizeDifference: Dp = 10.dp,
    val enabled: Boolean = true,
)
