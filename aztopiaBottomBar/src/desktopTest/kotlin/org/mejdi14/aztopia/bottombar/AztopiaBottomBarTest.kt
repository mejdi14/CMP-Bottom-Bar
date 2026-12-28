package org.mejdi14.aztopia.bottombar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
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
    private val visibility = BottomBarVisibilityState()
    private var menu by mutableStateOf(
        AztopiaAnimatedComposable(
            icon = icon("Quick actions"),
            animatedCircleItems = AztopiaTrio(
                AztopiaAnimatedCircle(icon = icon("First")),
                AztopiaAnimatedCircle(icon = icon("Second")),
                AztopiaAnimatedCircle(icon = icon("Third")),
            ),
        ),
    )

    private fun show(
        state: AztopiaState = AztopiaState(),
        width: Dp = 600.dp,
        direction: LayoutDirection = LayoutDirection.Ltr,
        defaultRadius: Boolean = false,
        reducedMotion: Boolean = false,
        labels: AztopiaActionLabels = AztopiaActionLabels(),
        initialItems: List<AztopiaItem> = listOf(
            item("select"),
            item("disabled", enabled = false),
            item("toggle", mode = BottomBarSelectionMode.TOGGLE),
        ),
    ) {
        items = initialItems
        if (!defaultRadius) menu = menu.copy(circularMovementRadius = 80.dp)
        rule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(density),
                LocalLayoutDirection provides direction,
            ) {
                Box(Modifier.size(width, 400.dp), contentAlignment = Alignment.BottomCenter) {
                    AztopiaBottomBar(
                        items, menu, Modifier.testTag("bar"),
                        object : AztopiaActionListener {
                            override fun onClick(item: AztopiaItem, index: Int?) { clicks += "bar:$index" }
                            override fun onAnimatedCircularItemClickListener(index: Int) { clicks += "radial:$index" }
                        },
                        visibilityState = visibility,
                        state = state,
                        reducedMotion = reducedMotion,
                        actionLabels = labels,
                    )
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

    @Test fun defaultTargetsFitInsideNarrowRtlBarWithoutOverlapping() {
        density = 1.25f
        show(width = 160.dp, direction = LayoutDirection.Rtl, defaultRadius = true, reducedMotion = true)
        node("Quick actions").performClick()
        val bar = rule.onNodeWithTag("bar").fetchSemanticsNode().boundsInRoot
        val labels = listOf("First", "Second", "Third", "Quick actions")
        val bounds = labels.map { node(it).fetchSemanticsNode().boundsInRoot }
        bounds.forEachIndexed { index, rect ->
            assertTrue(rect.width >= 48 * density && rect.height >= 48 * density)
            assertTrue(rect.left >= bar.left && rect.top >= bar.top && rect.right <= bar.right && rect.bottom <= bar.bottom)
            bounds.drop(index + 1).forEach { assertFalse(rect.overlaps(it)) }
        }
        assertTrue(bounds[0].left > bounds[1].left && bounds[1].left > bounds[2].left)
        labels.take(3).forEach { node(it).performTouchInput { click() } }
        assertEquals(listOf("radial:1", "radial:2", "radial:3"), clicks)
    }

    @Test fun savedKeySurvivesReorderAndNoneDoesNotChangeSelection() {
        val original = AztopiaState(initialSelectedIndex = 0, initiallyExpanded = true, initialSelectedKey = "a")
        val restored = with(AztopiaState.Saver) {
            val saved = checkNotNull(SaverScope { true }.save(original))
            checkNotNull(restore(saved))
        }
        val destination = item("destination").copy(key = "a")
        val action = item("action", mode = BottomBarSelectionMode.NONE).copy(key = "b")
        assertTrue(restored.isExpanded)
        show(restored, initialItems = listOf(action, destination))
        node("destination").assertIsSelected()
        assertEquals(1, restored.selectedIndex)
        rule.runOnIdle { items = listOf(destination, action) }
        node("destination").assertIsSelected()
        assertEquals(0, restored.selectedIndex)
        rule.runOnIdle { items = listOf(action, destination) }
        node("action").performClick()
        assertEquals(1, restored.selectedIndex)
        assertEquals("a", restored.selectedKey)
        assertEquals(listOf("item:0", "bar:0"), clicks)
        rule.runOnIdle { items = listOf(action) }
        rule.runOnIdle {
            assertNull(restored.selectedIndex)
            assertNull(restored.selectedKey)
        }
    }

    @Test fun restoredKeyWaitsForFirstLoadButRemovalInvalidatesSelectionAndActions() {
        val restored = with(AztopiaState.Saver) {
            val saved = checkNotNull(SaverScope { true }.save(AztopiaState(0, true, "library")))
            checkNotNull(restore(saved))
        }
        show(restored, initialItems = emptyList())
        val library = item("Library").copy(key = "library")
        rule.runOnIdle { items = listOf(item("Home"), library) }
        node("Library").assertIsSelected()
        assertEquals(1, restored.selectedIndex)
        val stale = node("Library").fetchSemanticsNode().config[SemanticsActions.OnClick].action!!
        val radial = node("First").fetchSemanticsNode().config[SemanticsActions.OnClick].action!!
        rule.runOnIdle {
            items = emptyList()
            menu = menu.copy(enabled = false)
        }
        rule.runOnIdle {
            stale()
            radial()
            assertNull(restored.selectedIndex)
            assertNull(restored.selectedKey)
            assertTrue(clicks.isEmpty())
            items = listOf(library)
        }
        node("Library").assertIsNotSelected()
    }

    @Test fun localizedActionsRespectDisablementAndCollapseOnHide() {
        val state = AztopiaState(initiallyExpanded = true)
        menu = menu.copy(
            icon = BottomBarIcon(resource),
            animatedCircleItems = menu.animatedCircleItems.copy(
                first = AztopiaAnimatedCircle(icon = BottomBarIcon(resource), enabled = false),
            ),
        )
        show(
            state = state,
            reducedMotion = true,
            labels = AztopiaActionLabels(toggle = "Actions rapides", expanded = "Ouvert", first = "Créer"),
        )
        node("Actions rapides").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Ouvert"))
        node("Créer").assertIsNotEnabled().performSemanticsAction(SemanticsActions.OnClick) { it() }
        node("Créer").performTouchInput { click() }
        rule.runOnIdle { visibility.hide() }
        node("Créer").assertDoesNotExist()
        rule.runOnIdle {
            assertFalse(state.isExpanded)
            visibility.show()
            menu = menu.copy(enabled = false)
        }
        node("Actions rapides").assertIsNotEnabled().performSemanticsAction(SemanticsActions.OnClick) { it() }
        node("Second").assertDoesNotExist()
        assertFalse(state.isExpanded)
        assertTrue(clicks.isEmpty())
    }

    @Test fun manyItemsRemainReachableInTheirOriginalIndexOrder() {
        show(width = 240.dp)
        rule.runOnIdle { items = List(48) { item("item-$it").copy(key = "id-$it") } }
        rule.onAllNodes(hasScrollToIndexAction())[0].performScrollToIndex(23)
        node("item-46").performTouchInput { click() }
        assertEquals(listOf("item:46", "bar:46"), clicks)
    }
}
