package basic.mejdi14.component.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import basic.mejdi14.component.data.BasicBarBadge

internal fun Modifier.badgeStatus(badge: BasicBarBadge?): Modifier =
    if (badge == null) this else semantics { stateDescription = badge.contentDescription }

@Composable
internal fun BoxScope.BasicItemBadge(badge: BasicBarBadge?) {
    if (badge == null) return
    val text = badge.text
    val size = if (text == null) Modifier.size(9.dp) else Modifier.defaultMinSize(18.dp, 18.dp)
    Box(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .clearAndSetSemantics {}
            .then(size)
            .background(badge.backgroundColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (text != null) {
            BasicText(
                text = text,
                modifier = Modifier.padding(horizontal = 4.dp),
                style = TextStyle(color = badge.contentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
