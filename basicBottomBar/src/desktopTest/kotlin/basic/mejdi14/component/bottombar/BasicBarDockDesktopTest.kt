package basic.mejdi14.component.bottombar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicBarDockConfig
import basic.mejdi14.component.data.BasicBarDockState
import basic.mejdi14.component.data.BasicBarPosition
import basic.mejdi14.component.data.BasicBarState
import basic.mejdi14.component.data.BasicItem
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceItem
import org.junit.Rule
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.listener.BottomBarClickListener
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(InternalResourceApi::class, ExperimentalTestApi::class)
class BasicBarDockDesktopTest {
    @get:Rule val rule = createComposeRule()
    private val resource = DrawableResource("basic-test-icon", setOf(ResourceItem(emptySet(), "basic-test-icon.xml", -1, -1)))
    private val clicks = mutableListOf<String>()
    private val docks = mutableListOf<BasicBarPosition>()
    private val state = BasicBarState(0)
    private val dockState = BasicBarDockState(BasicBarPosition.HorizontalBottom)

    private fun item(label: String) = BasicItem(
        icon = BottomBarIcon(resource, contentDescription = label),
        onClick = BottomBarClickListener { _, index -> clicks += "$label:$index" },
    )

    private fun show() {
        rule.setContent {
            Box(Modifier.size(600.dp).testTag("area")) {
                BasicBottomBar(
                    items = listOf(item("one"), item("two"), item("three")),
                    state = state,
                    config = BasicBarConfig(dock = BasicBarDockConfig()),
                    dockState = dockState,
                    onDock = { docks += it },
                )
            }
        }
        rule.waitForIdle()
    }

    private fun centreOf(label: String): Offset {
        val area = rule.onNodeWithTag("area").fetchSemanticsNode().boundsInRoot
        val item = rule.onNodeWithContentDescription(label).fetchSemanticsNode().boundsInRoot
        return item.center - area.topLeft
    }

    /** Hold on [label] past the long-press timeout, drag through [path], then lift. */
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

    @Test fun longPressDragOntoTheLeftSlotDocksThereWithoutClicking() {
        show()
        longPressDrag("two") { width, height ->
            listOf(Offset(width * 0.4f, height * 0.6f), Offset(20f, height / 2f), Offset(24f, height / 2f))
        }
        assertEquals(BasicBarPosition.VerticalLeft, dockState.position)
        assertEquals(listOf(BasicBarPosition.VerticalLeft), docks)
        assertFalse(dockState.isDragging)
        assertTrue(clicks.isEmpty(), "A drag must not click the pressed item: $clicks")
        // The docked bar is vertical now: items stack top to bottom.
        assertTrue(centreOf("two").y > centreOf("one").y)
        rule.onNodeWithContentDescription("three").performClick().assertIsSelected()
        assertEquals(listOf("three:2"), clicks)
    }

    @Test fun droppingAwayFromEverySlotGoesBackHome() {
        show()
        longPressDrag("one") { width, height ->
            listOf(Offset(width * 0.5f, height * 0.5f), Offset(width * 0.5f + 4f, height * 0.5f))
        }
        assertEquals(BasicBarPosition.HorizontalBottom, dockState.position)
        assertTrue(docks.isEmpty())
        assertTrue(clicks.isEmpty())
    }

    @Test fun shortTapsStillSelectItems() {
        show()
        rule.onNodeWithContentDescription("three").performClick().assertIsSelected()
        assertEquals(listOf("three:2"), clicks)
        assertEquals(BasicBarPosition.HorizontalBottom, dockState.position)
    }

    @Test fun accessibilityActionsDockWithoutDragging() {
        show()
        val bar = rule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
        val actions = bar.fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(listOf("Dock bar to left", "Dock bar to right"), actions.map { it.label })
        rule.runOnIdle { actions.first { it.label == "Dock bar to right" }.action() }
        rule.waitForIdle()
        assertEquals(BasicBarPosition.VerticalRight, dockState.position)
        assertEquals(listOf(BasicBarPosition.VerticalRight), docks)
    }
}
