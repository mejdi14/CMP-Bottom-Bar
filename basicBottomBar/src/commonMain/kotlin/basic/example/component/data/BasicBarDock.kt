package basic.mejdi14.component.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import org.mejdi14.core.bottombar.dock.BottomBarDockStyle

/**
 * Turns on drag-to-dock for a [basic.mejdi14.component.bottombar.BasicBottomBar].
 *
 * Long-press the bar to lift the selected item out as a floating puck. Ghost slots fade in
 * at every edge in [positions]; dropping the puck on a slot docks the bar there, laid out
 * horizontally or vertically to match. Dropping away from every slot puts it back.
 *
 * While docking is on, the bar fills the bounds its modifier gives it and places itself at
 * the docked edge, so give it the whole area it may move around in.
 */
data class BasicBarDockConfig(
    val positions: Set<BasicBarPosition> = setOf(
        BasicBarPosition.HorizontalBottom,
        BasicBarPosition.VerticalLeft,
        BasicBarPosition.VerticalRight,
    ),
    /** Ghost slots, their highlight, snapping and lift; shared with the other dockable bars. */
    val style: BottomBarDockStyle = BottomBarDockStyle(),
    /** Puck background; the bar's container colour when null. */
    val puckColor: Color? = null,
) {
    init {
        require(positions.isNotEmpty()) { "dock positions cannot be empty" }
    }
}

/** Where a dockable bar sits, and whether it is being dragged. */
@Stable
class BasicBarDockState(initialPosition: BasicBarPosition = BasicBarPosition.HorizontalBottom) {
    var position: BasicBarPosition by mutableStateOf(initialPosition)
        private set

    var isDragging: Boolean by mutableStateOf(false)
        internal set

    /** Move to an edge without dispatching a drag callback. */
    fun dockTo(position: BasicBarPosition) {
        this.position = position
    }

    companion object {
        internal val PositionSaver = Saver<BasicBarDockState, String>(
            save = { it.position.name },
            restore = { BasicBarDockState(BasicBarPosition.valueOf(it)) },
        )
    }
}

/** Restore the dock edge across recreation. A drag in progress is never restored. */
@Composable
fun rememberBasicBarDockState(
    initialPosition: BasicBarPosition = BasicBarPosition.HorizontalBottom,
): BasicBarDockState = rememberSaveable(saver = BasicBarDockState.PositionSaver) {
    BasicBarDockState(initialPosition)
}
