package org.mejdi14.tinyGlide.bottombar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.junit.Rule
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.listener.BottomBarClickListener
import org.mejdi14.tinyGlide.data.TinyGlideDockConfig
import org.mejdi14.tinyGlide.data.TinyGlideDockEdge
import org.mejdi14.tinyGlide.data.TinyGlideDockState
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.data.TinyGlideState
import org.mejdi14.tinyGlide.enum.TinyGlideOrientation
import org.mejdi14.tinyGlide.enum.TinyGlideVerticalSide
import org.mejdi14.tinyGlide.listeners.TinyGlideActionListener
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(InternalResourceApi::class, ExperimentalTestApi::class)
class TinyGlideDockTest {
    @get:Rule val rule = createComposeRule()
    private val state = TinyGlideState()
    private val dockState = TinyGlideDockState()
    private val clicks = mutableListOf<String>()
    private val docks = mutableListOf<TinyGlideDockEdge>()

    private fun item(key: String) = TinyGlideItem(
        key = key,
        icon = BottomBarIcon(resource = DrawableResource(key, emptySet()), contentDescription = key),
        onClick = BottomBarClickListener { _, _ -> clicks += key },
    )

    private fun show() {
        rule.setContent {
            Box(Modifier.size(600.dp, 500.dp).testTag("area")) {
                TinyGlideBottomBar(
                    bottomBarItems = listOf(item("one"), item("two"), item("three")),
                    parentModifier = Modifier.fillMaxSize(),
                    tinyGlideActionListener = object : TinyGlideActionListener {
                        override fun onClick(item: TinyGlideItem, index: Int?) = Unit
                        override fun onSubItemClickListener(item: TinyGlideItem, index: Pair<Int, Int>) = Unit
                    },
                    state = state,
                    dock = TinyGlideDockConfig(),
                    dockState = dockState,
                    onDock = { docks += it },
                    // Icons need packaged resources; the dock only needs item slots.
                    parentContent = { _, _, _ -> },
                    childContent = { _, _, _ -> },
                )
            }
        }
        rule.waitForIdle()
    }

    private fun centreOf(label: String): Offset {
        val area = rule.onNodeWithTag("area").fetchSemanticsNode().boundsInRoot
        return rule.onNodeWithContentDescription(label).fetchSemanticsNode().boundsInRoot.center - area.topLeft
    }

    private fun longPressDrag(label: String, path: (width: Float, height: Float) -> List<Offset>) {
        val start = centreOf(label)
        val area = rule.onNodeWithTag("area").fetchSemanticsNode().boundsInRoot
        rule.onNodeWithTag("area").performTouchInput { down(start) }
        rule.mainClock.advanceTimeBy(800)
        rule.waitForIdle()
        path(area.width, area.height).forEach { point ->
            rule.onNodeWithTag("area").performTouchInput { moveTo(point) }
            rule.waitForIdle()
        }
        rule.onNodeWithTag("area").performTouchInput { up() }
        rule.waitForIdle()
    }

    @Test fun edgesMapToOrientationAndSide() {
        assertEquals(TinyGlideDockEdge.BOTTOM, TinyGlideDockEdge.of(TinyGlideOrientation.HORIZONTAL, TinyGlideVerticalSide.START))
        assertEquals(TinyGlideDockEdge.START, TinyGlideDockEdge.of(TinyGlideOrientation.VERTICAL, TinyGlideVerticalSide.START))
        assertEquals(TinyGlideDockEdge.END, TinyGlideDockEdge.of(TinyGlideOrientation.VERTICAL, TinyGlideVerticalSide.END))
        TinyGlideDockEdge.entries.forEach { assertEquals(it, TinyGlideDockEdge.of(it.orientation, it.verticalSide)) }
    }

    @Test fun longPressDragOntoTheStartEdgeDocksVerticallyWithoutClicking() {
        show()
        longPressDrag("two") { width, height ->
            listOf(Offset(width * 0.4f, height * 0.6f), Offset(24f, height / 2f), Offset(28f, height / 2f))
        }
        assertEquals(TinyGlideDockEdge.START, dockState.edge)
        assertEquals(listOf(TinyGlideDockEdge.START), docks)
        assertFalse(dockState.isDragging)
        assertTrue(clicks.isEmpty(), "A drag must not click the pressed item: $clicks")
        assertTrue(centreOf("two").y > centreOf("one").y, "Docked at a side, items stack vertically")
        assertTrue(centreOf("one").x < 150f, "Docked at the start edge")
        rule.onNodeWithContentDescription("three").performClick()
        assertEquals(listOf("three"), clicks)
    }

    @Test fun droppingAwayFromEveryGhostGoesBackHome() {
        show()
        longPressDrag("one") { width, height ->
            listOf(Offset(width * 0.5f, height * 0.4f), Offset(width * 0.5f + 4f, height * 0.4f))
        }
        assertEquals(TinyGlideDockEdge.BOTTOM, dockState.edge)
        assertTrue(docks.isEmpty())
        assertTrue(clicks.isEmpty())
    }

    @Test fun accessibilityActionsDockWithoutDragging() {
        show()
        val handle = rule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
        val actions = handle.fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(listOf("Dock bar to start", "Dock bar to end"), actions.map { it.label })
        rule.runOnIdle { actions.first { it.label == "Dock bar to end" }.action() }
        rule.waitForIdle()
        assertEquals(TinyGlideDockEdge.END, dockState.edge)
        assertTrue(centreOf("one").x > 450f, "Docked at the end edge")
    }
}
