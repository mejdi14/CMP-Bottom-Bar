package org.mejdi14.aztopia.bottombar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceItem
import org.junit.Rule
import org.mejdi14.aztopia.data.*
import org.mejdi14.aztopia.helper.AztopiaTrio
import org.mejdi14.aztopia.listeners.AztopiaActionListener
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.interaction.BottomBarInteraction
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode
import org.mejdi14.core.bottombar.listener.BottomBarClickListener
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(InternalResourceApi::class, ExperimentalTestApi::class)
class AztopiaBottomBarTest {
    @get:Rule val rule = createComposeRule()
    private val resource = DrawableResource("aztopia-test-icon", setOf(ResourceItem(emptySet(), "aztopia-test-icon.xml", -1, -1)))
    private fun icon(label: String) = BottomBarIcon(resource, contentDescription = label)
    private val clicks = mutableListOf<String>()
    private var density by mutableStateOf(1f)
    private fun item(label: String, enabled: Boolean = true, mode: BottomBarSelectionMode = BottomBarSelectionMode.SELECT) = AztopiaItem(
        icon = icon(label), interaction = BottomBarInteraction(enabled = enabled, selectionMode = mode),
        onClick = BottomBarClickListener { _, index -> clicks += "item:$index" },
    )
    private var items by mutableStateOf(emptyList<AztopiaItem>())
    private fun show() {
        items = listOf(item("select"), item("disabled", enabled = false), item("toggle", mode = BottomBarSelectionMode.TOGGLE))
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density)) {
                Box(Modifier.size(600.dp, 400.dp), contentAlignment = Alignment.BottomCenter) {
                    AztopiaBottomBar(items, AztopiaAnimatedComposable(
                        icon = icon("Quick actions"), circularMovementRadius = 80.dp,
                        animatedCircleItems = AztopiaTrio(
                            AztopiaAnimatedCircle(icon = icon("First")), AztopiaAnimatedCircle(icon = icon("Second")),
                            AztopiaAnimatedCircle(icon = icon("Third")),
                        ),
                    ), Modifier, object : AztopiaActionListener {
                        override fun onClick(item: AztopiaItem, index: Int?) { clicks += "bar:$index" }
                        override fun onAnimatedCircularItemClickListener(index: Int) { clicks += "radial:$index" }
                    })
                }
            }
        }
        rule.waitForIdle()
    }
    private fun node(label: String) = rule.onNodeWithContentDescription(label)
    private fun focus(label: String) = node(label).performSemanticsAction(SemanticsActions.RequestFocus) { it() }
    private fun state(value: String) = node("Quick actions").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value))

    @Test fun disabledAndSelectionSemanticsPreserveCallbacksAndReselectSuppression() {
        show()
        node("disabled").assertIsNotEnabled().assert(SemanticsMatcher.keyNotDefined(SemanticsActions.RequestFocus))
        node("disabled").performSemanticsAction(SemanticsActions.OnClick) { it() }
        node("disabled").performTouchInput { click() }
        node("select").assertIsNotSelected().assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        node("select").performClick().performClick().assertIsSelected()
        assertEquals(listOf("item:0", "bar:0"), clicks)
        focus("toggle")
        node("toggle").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        node("toggle").assertIsSelected().performKeyInput { pressKey(Key.Spacebar) }
        node("toggle").assertIsNotSelected()
        assertEquals(listOf("item:0", "bar:0", "item:2", "bar:2", "item:2", "bar:2"), clicks)
    }

    @Test fun onlyExpandedRadialActionsExistAndKeepTheirOriginalIndices() {
        show()
        state("Collapsed")
        listOf("First", "Second", "Third").forEach { node(it).assertDoesNotExist() }
        rule.onAllNodes(hasClickAction()).assertCountEquals(4) // Three navigation items and central toggle.
        node("Quick actions").performClick()
        state("Expanded")
        listOf("First", "Second", "Third").forEachIndexed { index, label ->
            node(label).assertHasClickAction().performTouchInput { click() }
            assertEquals("radial:${index + 1}", clicks.last())
        }
        val formerActionCenter = node("First").fetchSemanticsNode().boundsInRoot.center
        node("Quick actions").performClick()
        listOf("First", "Second", "Third").forEach { node(it).assertDoesNotExist() }
        rule.onRoot().performTouchInput { click(formerActionCenter) }
        assertEquals(listOf("radial:1", "radial:2", "radial:3"), clicks)
    }

    @Test fun centralToggleUsesFullSizeTargetAndKeyboardFocus() {
        show()
        node("Quick actions").assertWidthIsEqualTo(80.dp).assertHeightIsEqualTo(80.dp)
        node("Quick actions").performTouchInput { click(androidx.compose.ui.geometry.Offset(4f, 4f)) }
        state("Expanded")
        focus("select")
        val beforeFocus = node("Quick actions").captureToImage().toPixelMap()
        focus("Quick actions")
        val afterFocus = node("Quick actions").captureToImage().toPixelMap()
        assertTrue((0 until beforeFocus.width).any { x ->
            (0 until beforeFocus.height).any { y -> beforeFocus[x, y] != afterFocus[x, y] }
        }, "Keyboard focus must produce visible feedback")
        node("Quick actions").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        state("Collapsed")
        assertTrue(clicks.isEmpty())
    }

    @Test fun interruptedExpansionSettlesAtLatestTargetAndRemovesHiddenFocus() {
        show()
        rule.mainClock.autoAdvance = false
        repeat(5) {
            node("Quick actions").performClick()
            rule.mainClock.advanceTimeBy(48)
        }
        rule.mainClock.advanceTimeBy(4_000)
        state("Expanded")
        val first = node("First").fetchSemanticsNode().boundsInRoot
        val third = node("Third").fetchSemanticsNode().boundsInRoot
        assertEquals(160f, third.left - first.left, 1f)
        focus("First")
        node("First").assertIsFocused()
        node("Quick actions").performSemanticsAction(SemanticsActions.OnClick) { it() }
        rule.mainClock.advanceTimeByFrame()
        node("First").assertDoesNotExist()
        rule.onRoot().performKeyInput { pressKey(Key.Enter) }
        rule.mainClock.advanceTimeBy(4_000)
        state("Collapsed")
        assertTrue(clicks.isEmpty())
        rule.mainClock.autoAdvance = true
    }

    @Test fun radialRadiusIsDensityIndependentInDp() {
        show()
        node("Quick actions").performClick()
        val first = node("First").fetchSemanticsNode().boundsInRoot
        val third = node("Third").fetchSemanticsNode().boundsInRoot
        assertEquals(160f, third.left - first.left, 1f)
        rule.runOnIdle { density = 2f }
        val denseFirst = node("First").fetchSemanticsNode().boundsInRoot
        val denseThird = node("Third").fetchSemanticsNode().boundsInRoot
        assertEquals(160f, (denseThird.left - denseFirst.left) / 2f, 1f)
    }

    @Test fun emptyAndChangingNavigationItemsRemainSafeAndUseCurrentIndices() {
        show()
        node("select").performClick()
        rule.runOnIdle { items = emptyList() }
        node("toggle").assertDoesNotExist()
        node("Quick actions").performClick()
        rule.runOnIdle { items = listOf(item("new")) }
        node("new").performClick().assertIsSelected()
        assertEquals(listOf("item:0", "bar:0", "item:0", "bar:0"), clicks)
    }
}
