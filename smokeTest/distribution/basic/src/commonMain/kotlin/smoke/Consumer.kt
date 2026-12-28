package smoke

import androidx.compose.runtime.Composable
import basic.mejdi14.component.bottombar.BasicBottomBar
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicItem
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig

@Composable
fun BasicConsumer(items: List<BasicItem>) {
    BasicBottomBar(items = items, config = BasicBarConfig(), visibilityConfig = BottomBarVisibilityConfig())
}
