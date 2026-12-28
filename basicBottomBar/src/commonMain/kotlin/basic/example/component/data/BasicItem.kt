package basic.mejdi14.component.data

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.data.BottomBarItem
import org.mejdi14.core.bottombar.interaction.BottomBarInteraction
import org.mejdi14.core.bottombar.listener.BottomBarClickListener
import org.mejdi14.core.bottombar.listener.BottomBarHoverListener

/**
 * A main destination or auxiliary action. Set [key] to a stable, nonblank string unique
 * among main items to keep selection and focus on the same destination after reordering.
 * Omit it for positional selection. Auxiliary actions never participate in selection.
 * An optional [badge] adds a status dot or a short label to either kind of item.
 */
data class BasicItem(
    override val icon: BottomBarIcon,
    override val size: Dp = 50.dp,
    override val backgroundColor: Color = Color.Transparent,
    override val selectedBackgroundColor: Color = backgroundColor,
    override val shape: Shape = RoundedCornerShape(10.dp),
    override val interaction: BottomBarInteraction = BottomBarInteraction(),
    val hoverText: String? = null,
    val onClick: BottomBarClickListener<BasicItem> = BottomBarClickListener { _, _ -> },
    val key: String? = null,
    val badge: BasicBarBadge? = null,
    val onHover: BottomBarHoverListener<BasicItem> = BottomBarHoverListener { _, _ -> },
) : BottomBarItem {
    init {
        require(key == null || key.isNotBlank()) { "BasicItem key cannot be blank" }
    }

    /** Retains the original fully positional constructor, including its hover listener. */
    constructor(
        icon: BottomBarIcon,
        size: Dp,
        backgroundColor: Color,
        selectedBackgroundColor: Color,
        shape: Shape,
        interaction: BottomBarInteraction,
        hoverText: String?,
        onClick: BottomBarClickListener<BasicItem>,
        onHover: BottomBarHoverListener<BasicItem>,
    ) : this(
        icon, size, backgroundColor, selectedBackgroundColor, shape, interaction, hoverText, onClick,
        key = null, badge = null, onHover = onHover,
    )
}
