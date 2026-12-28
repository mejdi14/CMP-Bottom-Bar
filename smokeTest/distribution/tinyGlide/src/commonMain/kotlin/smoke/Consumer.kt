package smoke

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.mejdi14.tinyGlide.animation.getEnterTransition
import org.mejdi14.tinyGlide.animation.getExitTransition
import org.mejdi14.tinyGlide.bottombar.TinyGlideBottomBar
import org.mejdi14.tinyGlide.data.TinyGlideAnimationConfig
import org.mejdi14.tinyGlide.data.TinyGlideChildrenLayout
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.listeners.TinyGlideActionListener
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig

@Composable
fun TinyGlideConsumer(items: List<TinyGlideItem>, listener: TinyGlideActionListener): Pair<EnterTransition, ExitTransition> {
    val animation = TinyGlideAnimationConfig()
    val enter: EnterTransition = getEnterTransition(animation)
    val exit: ExitTransition = getExitTransition(animation)
    TinyGlideBottomBar(
        bottomBarItems = items,
        parentModifier = Modifier,
        tinyGlideActionListener = listener,
        childrenLayout = TinyGlideChildrenLayout(),
        visibilityConfig = BottomBarVisibilityConfig(),
    )
    return enter to exit
}
