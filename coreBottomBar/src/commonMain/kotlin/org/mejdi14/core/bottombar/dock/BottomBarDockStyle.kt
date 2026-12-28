package org.mejdi14.core.bottombar.dock

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** How drag-to-dock looks and feels: ghost slots, their highlight, and the lifted puck. */
data class BottomBarDockStyle(
    /** Colour of the ghost slots that preview where the bar can be dropped. */
    val slotColor: Color = Color(0xFF71717A),
    /** Opacity of a ghost slot the puck is not over. */
    val idleSlotAlpha: Float = 0.3f,
    /** Opacity of the ghost slot the puck would dock into. */
    val activeSlotAlpha: Float = 0.75f,
    /** Outline drawn around the slot the puck would dock into; transparent to hide it. */
    val activeSlotBorderColor: Color = Color(0xFF60A5FA),
    val activeSlotBorderWidth: Dp = 1.5.dp,
    /** How far outside a slot the puck still snaps to it. */
    val snapDistance: Dp = 64.dp,
    /** Scale of the puck while it is held. */
    val liftScale: Float = 1.15f,
) {
    init {
        require(idleSlotAlpha in 0f..1f) { "idleSlotAlpha must be between 0 and 1" }
        require(activeSlotAlpha in 0f..1f) { "activeSlotAlpha must be between 0 and 1" }
        require(activeSlotBorderWidth >= 0.dp) { "activeSlotBorderWidth cannot be negative" }
        require(snapDistance >= 0.dp) { "snapDistance cannot be negative" }
        require(liftScale > 0f) { "liftScale must be greater than zero" }
    }
}
