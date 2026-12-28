package basic.mejdi14.component.bottombar.icon

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import basic.mejdi14.component.data.BasicBarIconStyle
import basic.mejdi14.component.data.BasicItem
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun BasicBarIconComposable(
    iconStyle: BasicBarIconStyle?,
    item: BasicItem,
    modifier: Modifier,
    isSelectedIndex: Boolean,
    preview: Boolean = false,
) {
    // A caller-supplied modifier can itself contain focus, pointer or semantics nodes.
    val iconModifier = if (preview) Modifier else item.icon.modifier
    Icon(
        modifier = iconModifier.then(modifier.padding(item.icon.sizeReduction)),
        painter = painterResource(
            if (isSelectedIndex) item.icon.selectedResource else item.icon.resource
        ),
        contentDescription = if (preview) null else item.icon.contentDescription,
        tint = if (isSelectedIndex) {
            iconStyle?.selectedTint ?: item.icon.selectedTint
        } else {
            iconStyle?.tint ?: item.icon.tint
        },
    )
}
