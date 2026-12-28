package org.mejdi14.aztopia.data

import androidx.compose.ui.graphics.Color
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.aztopia.helper.random

/** One quick action. Disabled actions remain visible when open but cannot dispatch. */
data class AztopiaAnimatedCircle(
    val backgroundColor: Color = Color.random(),
    val icon: BottomBarIcon,
    val enabled: Boolean = true,
)
