package smoke

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mejdi14.aztopia.bottombar.AztopiaBottomBar
import org.mejdi14.aztopia.data.AztopiaAnimatedComposable
import org.mejdi14.aztopia.data.AztopiaItem
import org.mejdi14.aztopia.listeners.AztopiaActionListener
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig

@Composable
fun AztopiaConsumer(items: List<AztopiaItem>, animation: AztopiaAnimatedComposable, listener: AztopiaActionListener) {
    AztopiaBottomBar(
        bottomBarItems = items,
        aztopiaAnimatedComposable = animation.copy(size = 72.dp),
        baseModifier = Modifier,
        aztopiaActionListener = listener,
        visibilityConfig = BottomBarVisibilityConfig(),
    )
}
