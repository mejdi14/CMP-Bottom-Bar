package smoke

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.mejdi14.core.bottombar.visibility.rememberSaveableBottomBarVisibilityState
import org.mejdi14.tinyGlide.animation.getEnterTransition
import org.mejdi14.tinyGlide.animation.getExitTransition
import org.mejdi14.tinyGlide.bottombar.TinyGlideBottomBar
import org.mejdi14.tinyGlide.data.TinyGlideAnimationConfig
import org.mejdi14.tinyGlide.data.TinyGlideChildrenLayout
import org.mejdi14.tinyGlide.data.TinyGlideDockConfig
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.data.rememberTinyGlideDockState
import org.mejdi14.tinyGlide.data.rememberTinyGlideState
import org.mejdi14.tinyGlide.listeners.TinyGlideActionListener

@Composable
fun TinyGlideConsumer(
    tools: TinyGlideItem,
    commands: List<TinyGlideItem>,
    listener: TinyGlideActionListener,
): Pair<EnterTransition, ExitTransition> {
    val animation = TinyGlideAnimationConfig()
    val enter: EnterTransition = getEnterTransition(animation)
    val exit: ExitTransition = getExitTransition(animation)
    TinyGlideBottomBar(
        bottomBarItems = listOf(tools.copy(key = "tools", subTinyGlideItems = commands)),
        parentModifier = Modifier,
        tinyGlideActionListener = listener,
        state = rememberTinyGlideState(initialSelectedKey = "tools"),
        childrenLayout = TinyGlideChildrenLayout(itemsPerLine = 3),
        dock = TinyGlideDockConfig(),
        dockState = rememberTinyGlideDockState(),
        visibilityState = rememberSaveableBottomBarVisibilityState(),
    )
    return enter to exit
}
