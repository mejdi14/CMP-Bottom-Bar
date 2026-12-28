package smoke

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.unit.dp
import basic.mejdi14.component.bottombar.BasicBottomBar
import basic.mejdi14.component.data.BasicBarBadge
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicItem
import basic.mejdi14.component.data.rememberBasicBarState
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.visibility.rememberSaveableBottomBarVisibilityState

@Composable
fun BasicConsumer(home: BottomBarIcon, inbox: BottomBarIcon, route: String, navigate: (String) -> Unit) {
    val state = rememberBasicBarState(initialSelectedKey = route)
    LaunchedEffect(route) { state.selectKey(route) }
    BasicBottomBar(
        items = listOf(
            BasicItem(icon = home.copy(contentDescription = "Home"), key = "home"),
            BasicItem(
                icon = inbox.copy(contentDescription = "Inbox"),
                key = "inbox",
                badge = BasicBarBadge(contentDescription = "3 unread messages", text = "3"),
            ),
        ),
        config = BasicBarConfig(itemSpacing = 8.dp),
        state = state,
        visibilityState = rememberSaveableBottomBarVisibilityState(),
        onItemClick = { item, _ -> item.key?.let(navigate) },
    )
}
