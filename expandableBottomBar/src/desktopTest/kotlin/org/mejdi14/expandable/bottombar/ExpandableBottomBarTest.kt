package org.mejdi14.expandable.bottombar

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule

class ExpandableBottomBarTest {
    @get:Rule
    val rule = createComposeRule()

    private data class Item(val id: String, val title: String = id)

    private var items by mutableStateOf(listOf(Item("a"), Item("b"), Item("c")))
    private val state = ExpandableBarState(initialSelectedIndex = 2, initiallyExpanded = true)
    private val selections = mutableListOf<Pair<String, Int>>()
    private val expansions = mutableListOf<Boolean>()
    private val rememberedItems = mutableListOf<String>()

    private fun showBar(keyed: Boolean = true) {
        rule.setContent {
            ExpandableBottomBar(
                items = items,
                state = state,
                config = ExpandableBarConfig(contentAnimationMillis = 400),
                key = if (keyed) ({ it.id }) else null,
                label = { it.id },
                panelWidth = { item, index ->
                    // Exercise both item/index arguments of the width callback too.
                    (200 + item.id.length + index).dp
                },
                onItemSelected = { item, index -> selections += item.id to index },
                onExpandedChange = { expansions += it },
                iconContent = { _, _ -> },
                panelContent = { item, index ->
                    val rememberedId = remember {
                        rememberedItems += item.id
                        item.id
                    }
                    Text(
                        "${item.title}:$index:$rememberedId",
                        modifier = Modifier.testTag("panel-${item.id}-$index"),
                    )
                },
            )
        }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
    }

    private fun frame() {
        rule.mainClock.advanceTimeByFrame()
        rule.waitForIdle()
    }

    private fun finishAnimation() {
        rule.mainClock.advanceTimeBy(2_000)
        rule.waitForIdle()
    }

    @Test
    fun shrinkingDuringPanelSwitchKeepsOutgoingSnapshot() {
        showBar()

        rule.runOnIdle { state.select(1) }
        frame()
        rule.mainClock.advanceTimeBy(32)
        rule.onNodeWithTag("panel-c-2").assertTextEquals("c:2:c")
        rule.onNodeWithTag("panel-b-1").assertTextEquals("b:1:b")
        rule.runOnIdle { items = listOf(Item("a")) }
        frame()

        // Interrupting the switch may dispose the first outgoing panel immediately.
        rule.onNodeWithTag("panel-b-1").assertTextEquals("b:1:b")
        finishAnimation()
        rule.onNodeWithTag("panel-c-2").assertDoesNotExist()
        rule.onNodeWithTag("panel-b-1").assertDoesNotExist()
    }

    @Test
    fun shrinkingDuringCollapseKeepsOutgoingSnapshotWithoutCustomKeys() {
        showBar(keyed = false)

        rule.runOnIdle { state.collapse() }
        frame()
        rule.mainClock.advanceTimeBy(32)
        rule.runOnIdle { items = listOf(Item("a")) }
        frame()

        rule.onNodeWithTag("panel-c-2").assertTextEquals("c:2:c")
        finishAnimation()
        rule.onNodeWithTag("panel-c-2").assertDoesNotExist()
    }

    @Test
    fun reorderingKeyedItemsDuringSwitchKeepsOutgoingItemAndIndex() {
        showBar()

        rule.runOnIdle { state.select(1) }
        frame()
        rule.mainClock.advanceTimeBy(32)
        rule.runOnIdle {
            items = listOf(Item("b"), Item("a"), Item("c"))
        }
        frame()

        // Selection remains index-based. The new target is a:1, while exiting b stays b:1.
        rule.onNodeWithTag("panel-b-1").assertTextEquals("b:1:b")
        rule.onNodeWithTag("panel-a-1").assertTextEquals("a:1:a")
        finishAnimation()
        rule.onNodeWithTag("panel-a-1").assertExists()
        rule.onNodeWithTag("panel-b-1").assertDoesNotExist()
    }

    @Test
    fun clearingDuringSwitchAndRepopulatingIsSafe() {
        showBar()

        rule.runOnIdle { state.select(1) }
        frame()
        rule.mainClock.advanceTimeBy(32)
        rule.runOnIdle { items = emptyList() }
        frame()
        rule.onNodeWithTag("panel-c-2").assertDoesNotExist()
        rule.onNodeWithTag("panel-b-1").assertDoesNotExist()

        rule.runOnIdle { items = listOf(Item("x"), Item("y")) }
        finishAnimation()
        rule.onNodeWithTag("panel-y-1").assertTextEquals("y:1:y")
    }

    @Test
    fun clearingDuringCollapseDisposesOutgoingPanels() {
        showBar()

        rule.runOnIdle { state.collapse() }
        frame()
        rule.mainClock.advanceTimeBy(32)
        rule.onNodeWithTag("panel-c-2").assertExists()
        rule.runOnIdle { items = emptyList() }
        finishAnimation()

        rule.onNodeWithTag("panel-c-2").assertDoesNotExist()
    }

    @Test
    fun replacingItemWithSameKeyUpdatesContentAndRetainsRememberedState() {
        showBar()

        rule.runOnIdle { items = listOf(Item("x"), Item("y"), Item("c", "updated")) }
        frame()

        rule.onNodeWithTag("panel-c-2").assertTextEquals("updated:2:c")
        assertEquals(listOf("c"), rememberedItems)
        assertEquals(emptyList(), selections)
        assertEquals(emptyList(), expansions)
    }

    @Test
    fun replacingSelectedItemWithNewKeyAnimatesDistinctPanels() {
        showBar()

        rule.runOnIdle { items = listOf(Item("a"), Item("b"), Item("x")) }
        frame()

        rule.onNodeWithTag("panel-c-2").assertTextEquals("c:2:c")
        rule.onNodeWithTag("panel-x-2").assertTextEquals("x:2:x")
        rule.mainClock.advanceTimeBy(32)
        rule.runOnIdle { items = listOf(Item("a"), Item("b"), Item("y")) }
        frame()

        rule.onNodeWithTag("panel-x-2").assertTextEquals("x:2:x")
        rule.onNodeWithTag("panel-y-2").assertTextEquals("y:2:y")
        finishAnimation()
        rule.onNodeWithTag("panel-c-2").assertDoesNotExist()
        rule.onNodeWithTag("panel-x-2").assertDoesNotExist()
        rule.onNodeWithTag("panel-y-2").assertExists()
    }

    @Test
    fun movingSelectedKeyRetainsItsPanelComposition() {
        showBar()

        rule.runOnIdle {
            items = listOf(Item("c"), Item("a"), Item("b"))
            state.select(0)
        }
        frame()

        rule.onNodeWithTag("panel-c-0").assertTextEquals("c:0:c")
        assertEquals(listOf("c"), rememberedItems)
    }

    @Test
    fun clicksStillReportCurrentItemAndIndexAndCollapseOnReselect() {
        showBar()

        rule.onNodeWithContentDescription("b").performClick()
        finishAnimation()
        rule.onNodeWithTag("panel-b-1").assertTextEquals("b:1:b")
        rule.onNodeWithContentDescription("b").performClick()
        finishAnimation()

        assertEquals(listOf("b" to 1), selections)
        assertEquals(listOf(true, false), expansions)
        rule.onNodeWithTag("panel-b-1").assertDoesNotExist()
    }
}
