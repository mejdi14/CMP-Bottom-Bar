package smoke

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.mejdi14.core.bottombar.visibility.AnimatedBottomBarVisibility
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.core.bottombar.visibility.rememberSaveableBottomBarVisibilityState

@Composable
fun CoreConsumer(state: BottomBarVisibilityState = rememberSaveableBottomBarVisibilityState()) {
    AnimatedBottomBarVisibility(state, config = BottomBarVisibilityConfig()) {
        val publicScope: AnimatedVisibilityScope = this
        with(publicScope) {
            Box(Modifier.animateEnterExit(enter = fadeIn()))
        }
    }
}
