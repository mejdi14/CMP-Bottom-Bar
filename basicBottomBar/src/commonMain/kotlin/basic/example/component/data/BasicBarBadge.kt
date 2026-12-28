package basic.mejdi14.component.data

import androidx.compose.ui.graphics.Color

/**
 * Status shown at the top end of a [BasicItem]. Omit [text] for a dot, or provide a short
 * label such as "9+". Long labels are ellipsized within the existing item bounds.
 *
 * Supply a localized [contentDescription] for the status alone, such as "12 unread messages".
 * The bar exposes it on the owning control alongside the icon label, without a second
 * focus target. Set [BasicItem.badge] to null to remove both the graphic and its status.
 */
data class BasicBarBadge(
    val contentDescription: String,
    val text: String? = null,
    val backgroundColor: Color = Color(0xFFB3261E),
    val contentColor: Color = Color.White,
) {
    init {
        require(contentDescription.isNotBlank()) { "Badge contentDescription cannot be blank" }
        require(text == null || text.isNotBlank()) { "Use null text for a dot badge" }
    }
}
