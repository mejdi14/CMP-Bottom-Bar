package org.mejdi14.aztopia.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.mejdi14.aztopia.data.AztopiaAnimatedComposable
import org.mejdi14.aztopia.data.AztopiaItem
import org.mejdi14.aztopia.listeners.AztopiaActionListener
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityDirection
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState


@Composable
fun AztopiaBottomBar(
    bottomBarItems: List<AztopiaItem>,
    aztopiaAnimatedComposable: AztopiaAnimatedComposable,
    baseModifier: Modifier,
    aztopiaActionListener: AztopiaActionListener,
    visibilityState: BottomBarVisibilityState = rememberBottomBarVisibilityState(),
    visibilityConfig: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
) {
    val spreadOut = remember { mutableStateOf(false) }
    val selectedIndex = remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(bottomBarItems.size) {
        if (selectedIndex.value != null && selectedIndex.value !in bottomBarItems.indices) {
            selectedIndex.value = null
        }
    }
    AnimatedBottomBarVisibility(
        state = visibilityState,
        modifier = baseModifier,
        config = visibilityConfig,
        direction = BottomBarVisibilityDirection.DOWN,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().height(100.dp)
                .background(Color.White, shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)),
        ) {
            val parentMaxWidth = maxWidth
            val parentMaxHeight = maxHeight
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().height(parentMaxHeight - 30.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    bottomBarItems.withIndex().filter { it.index % 2 == 0 }
                        .forEach { (index, item) ->
                            AztopiaIcon(item, index, selectedIndex, aztopiaActionListener)
                        }
                }

                Spacer(Modifier.width(60.dp))
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    bottomBarItems.withIndex().filter { it.index % 2 != 0 }
                        .forEach { (index, item) ->
                            AztopiaIcon(item, index, selectedIndex, aztopiaActionListener)
                        }
                }
            }
            AztopiaAnimatedCircles(
                aztopiaAnimatedComposable,
                parentMaxWidth,
                parentMaxHeight,
                spreadOut,
                aztopiaActionListener,
            )
        }
    }
}
