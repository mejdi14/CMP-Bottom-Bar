package smoke

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mejdi14.aztopia.bottombar.AztopiaBottomBar
import org.mejdi14.aztopia.data.AztopiaActionLabels
import org.mejdi14.aztopia.data.AztopiaAnimatedComposable
import org.mejdi14.aztopia.data.AztopiaBarStyle
import org.mejdi14.aztopia.data.AztopiaItem
import org.mejdi14.aztopia.data.rememberAztopiaState
import org.mejdi14.aztopia.listeners.AztopiaActionListener
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.visibility.rememberSaveableBottomBarVisibilityState

@Composable
fun AztopiaConsumer(
    home: BottomBarIcon,
    library: BottomBarIcon,
    animation: AztopiaAnimatedComposable,
    navigate: (String) -> Unit,
    runAction: (Int) -> Unit,
) {
    val state = rememberAztopiaState(initialSelectedKey = "home")
    AztopiaBottomBar(
        bottomBarItems = listOf(
            AztopiaItem(icon = home.copy(contentDescription = "Home"), key = "home"),
            AztopiaItem(icon = library.copy(contentDescription = "Library"), key = "library"),
        ),
        aztopiaAnimatedComposable = animation.copy(size = 72.dp),
        baseModifier = Modifier,
        aztopiaActionListener = object : AztopiaActionListener {
            override fun onClick(item: AztopiaItem, index: Int?) {
                item.key?.let(navigate)
            }

            override fun onAnimatedCircularItemClickListener(index: Int) {
                state.collapse()
                runAction(index)
            }
        },
        state = state,
        style = AztopiaBarStyle(actionGap = 12.dp),
        actionLabels = AztopiaActionLabels(first = "Create", second = "Import", third = "Share"),
        reducedMotion = true,
        visibilityState = rememberSaveableBottomBarVisibilityState(),
    )
}
