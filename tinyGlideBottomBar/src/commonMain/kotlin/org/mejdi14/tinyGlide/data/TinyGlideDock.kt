package org.mejdi14.tinyGlide.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import org.mejdi14.core.bottombar.dock.BottomBarDockStyle
import org.mejdi14.tinyGlide.enum.TinyGlideOrientation
import org.mejdi14.tinyGlide.enum.TinyGlideVerticalSide

/** An edge a TinyGlide bar can be docked to. */
enum class TinyGlideDockEdge {
    BOTTOM,
    START,
    END;

    val orientation: TinyGlideOrientation
        get() = if (this == BOTTOM) TinyGlideOrientation.HORIZONTAL else TinyGlideOrientation.VERTICAL

    val verticalSide: TinyGlideVerticalSide
        get() = if (this == START) TinyGlideVerticalSide.START else TinyGlideVerticalSide.END

    companion object {
        fun of(orientation: TinyGlideOrientation, verticalSide: TinyGlideVerticalSide): TinyGlideDockEdge =
            when {
                orientation == TinyGlideOrientation.HORIZONTAL -> BOTTOM
                verticalSide == TinyGlideVerticalSide.START -> START
                else -> END
            }
    }
}

/**
 * Turns on drag-to-dock for a [org.mejdi14.tinyGlide.bottombar.TinyGlideBottomBar].
 *
 * Long-press the item strip to lift the selected item out as a puck. Ghost strips fade in
 * at every edge in [edges]; dropping onto one docks the bar there, horizontal along the
 * bottom or vertical along a side. Dropping away from every ghost puts it back.
 *
 * While docking is on, the bar's `orientation` and `verticalSide` come from the dock state.
 */
data class TinyGlideDockConfig(
    val edges: Set<TinyGlideDockEdge> = TinyGlideDockEdge.entries.toSet(),
    /** Ghost strips, their highlight, snapping and lift; shared with the other dockable bars. */
    val style: BottomBarDockStyle = BottomBarDockStyle(),
    /** Puck background; the lifted item's own background when null. */
    val puckColor: Color? = null,
) {
    init {
        require(edges.isNotEmpty()) { "dock edges cannot be empty" }
    }
}

/** Where a dockable TinyGlide bar sits, and whether it is being dragged. */
@Stable
class TinyGlideDockState(initialEdge: TinyGlideDockEdge = TinyGlideDockEdge.BOTTOM) {
    var edge: TinyGlideDockEdge by mutableStateOf(initialEdge)
        private set

    var isDragging: Boolean by mutableStateOf(false)
        internal set

    fun dockTo(edge: TinyGlideDockEdge) {
        this.edge = edge
    }
}

internal val tinyGlideDockSaver = Saver<TinyGlideDockState, String>(
    save = { it.edge.name },
    restore = { name ->
        TinyGlideDockEdge.entries.firstOrNull { it.name == name }?.let(::TinyGlideDockState)
    },
)

/** Restores the dock edge from saved state. An interrupted drag is never resumed. */
@Composable
fun rememberTinyGlideDockState(
    initialEdge: TinyGlideDockEdge = TinyGlideDockEdge.BOTTOM,
): TinyGlideDockState = rememberSaveable(saver = tinyGlideDockSaver) { TinyGlideDockState(initialEdge) }
