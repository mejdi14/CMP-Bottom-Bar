package basic.mejdi14.component.bottombar

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicBarDockConfig
import basic.mejdi14.component.data.BasicBarDockState
import basic.mejdi14.component.data.BasicBarPosition
import basic.mejdi14.component.data.BasicItem
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceItem
import org.junit.Rule
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.tooltip.MorphTooltipConfig
import org.mejdi14.core.bottombar.tooltip.MorphTooltipHost
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(InternalResourceApi::class, ExperimentalTestApi::class)
class MorphTooltipTest {
    @get:Rule val rule = createComposeRule()

    private val icon = DrawableResource("basic-test-icon", setOf(ResourceItem(emptySet(), "basic-test-icon.xml", -1, -1)))
    private val long = "An unusually long destination name that cannot fit on a small screen"
    private val items = listOf("First", "Calendar", null, long).mapIndexed { index, label ->
        BasicItem(icon = BottomBarIcon(icon, contentDescription = "Tab $index"), hoverText = label)
    }
    private val dock = BasicBarDockState()
    private var reduced by mutableStateOf(false)
    private fun tab(index: Int) = rule.onNodeWithContentDescription("Tab $index")
    private fun hover(index: Int) = tab(index).performMouseInput { moveTo(center) }
    private fun label(text: String) = rule.onNodeWithText(text)
    private fun advance(ms: Long = 360) = rule.mainClock.advanceTimeBy(ms)

    private fun show() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            MorphTooltipHost(
                modifier = Modifier.size(300.dp, 380.dp).testTag("area"),
                config = MorphTooltipConfig(reducedMotion = reduced),
                visible = !dock.isDragging,
            ) {
                BasicBottomBar(
                    items = items, dockState = dock,
                    config = BasicBarConfig(dock = BasicBarDockConfig(positions = BasicBarPosition.entries.toSet())),
                )
            }
        }
        advance()
    }

    @Test
    fun focusAndLongLabelsStayInsideEveryEdge() {
        reduced = true
        show()
        val host = rule.onNodeWithTag("area").fetchSemanticsNode().boundsInRoot
        for (edge in BasicBarPosition.entries) {
            rule.runOnIdle { dock.dockTo(edge) }
            advance()
            for (index in listOf(0, 3)) {
                tab(index).performSemanticsAction(SemanticsActions.RequestFocus) { it() }
                advance(64)
                val icon = tab(index).assertIsFocused().fetchSemanticsNode().boundsInRoot
                val text = label(items[index].hoverText!!).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
                assertTrue(text.left >= host.left && text.right <= host.right)
                assertTrue(text.top >= host.top && text.bottom <= host.bottom)
                assertTrue(when (edge) {
                    BasicBarPosition.HorizontalBottom -> text.bottom < icon.top
                    BasicBarPosition.HorizontalTop -> text.top > icon.bottom
                    BasicBarPosition.VerticalLeft -> text.left > icon.right
                    BasicBarPosition.VerticalRight -> text.right < icon.left
                }, "$edge: $text relative to $icon")
            }
            tab(3).performKeyInput { pressKey(Key.Enter) }
            advance()
            tab(3).assertIsSelected()
        }
    }

    @Test
    fun rapidHoverBridgesGapsThenClearsOnMissingLabelAndExit() {
        show()
        hover(0)
        advance()
        label("First").assertIsDisplayed()
        tab(0).performMouseInput { exit() }
        advance(48)
        label("First").assertIsDisplayed()
        for (index in listOf(1, 3, 0, 1)) {
            hover(index)
            advance(48)
        }
        advance()
        label("Calendar").assertIsDisplayed()
        label("First").assertDoesNotExist()
        label(long).assertDoesNotExist()
        tab(1).performTouchInput { click() }
        advance()
        tab(1).assertIsSelected()
        hover(2)
        advance()
        label("Calendar").assertDoesNotExist()
        hover(3)
        advance()
        label(long).assertIsDisplayed()
        tab(3).performMouseInput { exit() }
        advance()
        label(long).assertDoesNotExist()
    }

    @Test
    fun centerMovesThroughIntermediatePositionsAndReducedMotionSnaps() {
        show()
        hover(0)
        advance()
        val first = label("First").fetchSemanticsNode().boundsInRoot.center.x
        hover(1)
        advance(112)
        val middle = label("Calendar").fetchSemanticsNode().boundsInRoot.center.x
        advance()
        val last = label("Calendar").fetchSemanticsNode().boundsInRoot.center.x
        assertTrue(first < middle && middle < last)
        reduced = true
        advance()
        hover(0)
        advance(80)
        assertEquals(first, label("First").fetchSemanticsNode().boundsInRoot.center.x)
    }

    @Test
    fun draggingWithATooltipDoesNotActivateTheTab() {
        show()
        hover(1)
        advance()
        label("Calendar").assertIsDisplayed()
        val area = rule.onNodeWithTag("area")
        val start = tab(1).fetchSemanticsNode().boundsInRoot.center - area.fetchSemanticsNode().boundsInRoot.topLeft
        area.performTouchInput { down(start) }
        advance(800)
        label("Calendar").assertDoesNotExist()
        area.performTouchInput { moveTo(Offset(20f, height / 2f)) }
        advance()
        area.performTouchInput { up() }
        advance(800)
        assertEquals(BasicBarPosition.VerticalLeft, dock.position)
        tab(1).assertIsNotSelected()
    }
}
