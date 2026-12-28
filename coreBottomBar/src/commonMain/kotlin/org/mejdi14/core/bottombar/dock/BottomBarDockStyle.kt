package org.mejdi14.core.bottombar.dock

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Controls ghost slots, their highlight and the lifted puck. All dimensions and
 * scales must be finite. Zero snap distance requires a hit inside the slot.
 */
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
        require(activeSlotBorderWidth.value.isFinite() && activeSlotBorderWidth >= 0.dp) {
            "activeSlotBorderWidth must be finite and non-negative"
        }
        require(snapDistance.value.isFinite() && snapDistance >= 0.dp) {
            "snapDistance must be finite and non-negative"
        }
        require(liftScale.isFinite() && liftScale > 0f) { "liftScale must be finite and positive" }
    }
}
