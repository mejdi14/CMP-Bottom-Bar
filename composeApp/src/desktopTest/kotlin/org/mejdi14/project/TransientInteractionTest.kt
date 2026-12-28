package org.mejdi14.project

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import kmp_bottom_bar.composeapp.generated.resources.Res
import kmp_bottom_bar.composeapp.generated.resources.home_line
import org.junit.Rule
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.data.BottomBarItemGroup
import org.mejdi14.core.bottombar.listener.BottomBarHoverListener
import org.mejdi14.core.bottombar.interaction.BottomBarInteraction
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.expandable.bottombar.*
import org.mejdi14.figma.bottombar.*
import org.mejdi14.gallery.bottombar.*
import org.mejdi14.glass.bottombar.*
import org.mejdi14.magnifying.bottombar.*
import org.mejdi14.reveal.bottombar.*
import kotlin.test.*

@OptIn(ExperimentalTestApi::class)
@RunWith(Parameterized::class)
class TransientInteractionTest(private val style: String) {
    companion object {
        @JvmStatic @Parameterized.Parameters(name = "{0}")
        fun styles() = listOf("Expandable", "Figma", "Gallery", "Reveal", "Glass", "Magnifying")
    }

    @get:Rule val rule = createComposeRule()
    private class States {
        val expandable = ExpandableBarState(1)
        val figma = FigmaBarState(mapOf(0 to 1))
        val gallery = GalleryBarState(1)
        val reveal = RevealBarState(1)
        val glass = GlassBarState(1)
        val magnifying = MagnifyingBarState()
        fun hovered(style: String): Int? = when (style) {
            "Expandable" -> expandable.hoveredIndex
            "Figma" -> figma.hoveredIndex
            "Reveal" -> reveal.hoveredIndex
            "Glass" -> glass.hoveredIndex
            "Magnifying" -> magnifying.hoveredIndex
            else -> null
        }
        fun assertSelection() {
            assertEquals(1, expandable.selectedIndex)
            assertFalse(expandable.isExpanded)
            assertEquals(mapOf(0 to 1), figma.selectedIndices)
            assertEquals(1, gallery.selectedIndex)
            assertEquals(1, reveal.selectedIndex)
            assertEquals(1, glass.selectedIndex)
        }
    }
    private var states by mutableStateOf(States())
    private var items by mutableStateOf(listOf("a", "b"))
    private var present by mutableStateOf(true)
    private var callbackVersion by mutableStateOf(0)
    private var menuAvailable by mutableStateOf(true)
    private var menuEnabled by mutableStateOf(true)
    private var hasMenu by mutableStateOf(true)
    private val visibility = BottomBarVisibilityState()
    private data class Event(val item: String, val index: Int, val entered: Boolean, val version: Int)
    private val events = mutableListOf<Event>()
    private val menuEvents = mutableListOf<Event>()
    private val listenerEvents = mutableListOf<Pair<String, Boolean>>()
    private val figmaItems = listOf("a", "b", "x").associateWith { id ->
        FigmaBarItem(BottomBarIcon(Res.drawable.home_line, contentDescription = id), hasMenu = true,
            onHover = BottomBarHoverListener { item, entered -> listenerEvents += item.icon.contentDescription!! to entered })
    }

    private fun show() {
        rule.setContent {
            val version = callbackVersion
            val hover: (String, Int, Boolean) -> Unit = { item, index, entered ->
                events += Event(item, index, entered, version)
            }
            Box(Modifier.size(600.dp, 250.dp).background(Color.Black).testTag("scene")) {
                if (present) when (style) {
                    "Expandable" -> ExpandableBottomBar(items, state = states.expandable,
                        visibilityState = visibility, key = { it }, label = { it },
                        onItemHover = hover, iconContent = { _, _ -> }, panelContent = { _, _ -> })
                    "Figma" -> FigmaBottomBar(
                        groups = if (items.isEmpty()) emptyList() else listOf(BottomBarItemGroup(items.map {
                            figmaItems.getValue(it).copy(hasMenu = hasMenu, interaction = BottomBarInteraction(enabled = menuEnabled))
                        })), state = states.figma, visibilityState = visibility,
                        onItemHover = { item, position, entered -> hover(item.icon.contentDescription!!, position.flatIndex, entered) },
                        onMenuHover = { item, position, entered ->
                            menuEvents += Event(item.icon.contentDescription!!, position.flatIndex, entered, version)
                        }, menuContent = if (menuAvailable) ({ _, _ -> Text("popup", Modifier.testTag("popup")) }) else null,
                    )
                    "Gallery" -> GalleryBottomBar(items, state = states.gallery,
                        visibilityState = visibility, key = { it }, contentDescription = { it },
                        config = GalleryBarConfig(itemSize = 40.dp, selectedItemSize = 40.dp, neighborItemScale = 1f),
                        onItemHover = hover) { _, _ -> }
                    "Reveal" -> RevealBottomBar(items, state = states.reveal,
                        visibilityState = visibility, key = { it }, label = { it },
                        onItemHover = { item, index -> hover(item, index, true) },
                        onItemExit = { item, index -> hover(item, index, false) }) { _, _ -> }
                    "Glass" -> GlassBottomBar(items, state = states.glass,
                        visibilityState = visibility, key = { it }, label = { it },
                        onItemHover = { item, index -> hover(item, index, true) },
                        onItemExit = { item, index -> hover(item, index, false) }) { _, _ -> }
                    "Magnifying" -> MagnifyingBottomBar(items, state = states.magnifying,
                        visibilityState = visibility, key = { it }, label = { it },
                        onItemHover = { item, index -> hover(item, index, true) },
                        onItemExit = { item, index -> hover(item, index, false) }) { _, _ -> }
                }
            }
        }
        rule.waitForIdle()
    }
    private fun hoverA() {
        rule.onNodeWithContentDescription("a").performMouseInput { enter(center) }
        if (style == "Magnifying") rule.onNodeWithContentDescription("a").performMouseInput {
            moveTo(center + Offset(1f, 0f)); moveTo(center)
        }
        rule.waitForIdle()
        assertTrue(events.any { it.item == "a" && it.entered }, "$style should enter a: $events")
        if (style != "Gallery") assertEquals(0, states.hovered(style))
        if (style == "Magnifying") assertNotNull(states.magnifying.magnifiedIndex)
    }
    private fun assertBalanced() {
        events.groupBy { it.item to it.index }.forEach { (owner, calls) ->
            assertEquals(calls.count { it.entered }, calls.count { !it.entered }, "$style $owner: $calls")
        }
        assertNull(states.hovered(style))
        states.assertSelection()
        if (style == "Figma") listenerEvents.groupBy { it.first }.forEach { (_, calls) ->
            assertEquals(calls.count { it.second }, calls.count { !it.second })
        }
    }

    @Test fun hideBalancesBeforeExitAnimationAndKeepsSelection() {
        show(); hoverA()
        rule.mainClock.autoAdvance = false
        rule.runOnIdle { visibility.hide() }
        rule.mainClock.advanceTimeByFrame()
        rule.waitForIdle()
        assertBalanced()
        if (style == "Magnifying") assertNull(states.magnifying.magnifiedIndex)
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        // Move away while hidden: showing must not restore a stale pointer coordinate.
        rule.onNodeWithTag("scene").performMouseInput { moveTo(bottomRight - Offset(2f, 2f)) }
        rule.runOnIdle { visibility.show() }
        rule.waitForIdle()
        if (style == "Magnifying") assertNull(states.magnifying.magnifiedIndex)
    }

    @Test fun removalAndEmptyListBalanceHover() {
        show(); hoverA()
        rule.runOnIdle { items = emptyList() }
        rule.waitForIdle()
        assertBalanced()
        rule.runOnIdle { items = listOf("x") }
        rule.waitForIdle()
        states.assertSelection()
    }

    @Test fun replacingHoveredItemBalancesItsCallbacks() {
        show(); hoverA()
        rule.runOnIdle { items = listOf("x", "b") }
        rule.waitForIdle()
        assertTrue(events.any { it.item == "a" && !it.entered })
        rule.runOnIdle { present = false }
        rule.waitForIdle()
        assertBalanced()
    }

    @Test fun removingOnlyHoveredItemBalancesItsCallbacks() {
        show(); hoverA()
        rule.runOnIdle { items = listOf("b") }
        rule.waitForIdle()
        assertTrue(events.any { it.item == "a" && !it.entered })
        rule.runOnIdle { present = false }
        rule.waitForIdle()
        assertBalanced()
    }

    @Test fun disposalUsesLatestCallback() {
        show(); hoverA()
        rule.runOnIdle { callbackVersion = 1 }
        rule.waitForIdle()
        rule.runOnIdle { present = false }
        rule.waitForIdle()
        assertBalanced()
        assertEquals(1, events.last { !it.entered }.version)
        if (style == "Magnifying") assertNull(states.magnifying.magnifiedIndex)
    }

    @Test fun replacingStateBalancesOldOwnerAndRefreshesNewOwner() {
        show(); hoverA()
        val old = states
        rule.runOnIdle { states = States() }
        rule.waitForIdle()
        assertNull(old.hovered(style))
        old.assertSelection()
        assertTrue(events.any { !it.entered })
        if (style != "Gallery") assertEquals(0, states.hovered(style))
        rule.runOnIdle { present = false }
        rule.waitForIdle()
        assertBalanced()
        assertNull(old.magnifying.magnifiedIndex)
    }

    @Test fun keyedReorderBalancesOldIndexAndReportsCurrentIndex() {
        show(); hoverA()
        rule.runOnIdle { items = listOf("b", "a") }
        rule.waitForIdle()
        assertTrue(events.any { it.item == "a" && it.index == 0 && !it.entered }, "$events")
        if (style != "Figma") assertTrue(events.any { it.item == "a" && it.index == 1 && it.entered }, "$events")
        // Physical pointer hit testing may produce another item enter after layout.
        rule.runOnIdle { present = false }
        rule.waitForIdle()
        assertBalanced()
    }

    @Test fun figmaMenuInvalidationPreservesSelection() {
        if (style != "Figma") return
        show()
        fun open() {
            rule.runOnIdle { states.figma.toggleMenu(0) }
            rule.waitForIdle()
            rule.onNodeWithTag("popup").assertExists()
        }
        fun invalidated(change: () -> Unit) {
            open()
            rule.runOnIdle(change)
            rule.waitForIdle()
            assertNull(states.figma.expandedMenuIndex)
            rule.onNodeWithTag("popup").assertDoesNotExist()
            states.assertSelection()
        }
        invalidated { items = listOf("x", "b") }
        invalidated { menuEnabled = false }
        rule.runOnIdle { menuEnabled = true }
        invalidated { hasMenu = false }
        rule.runOnIdle { hasMenu = true }
        invalidated { menuAvailable = false }
        rule.runOnIdle { menuAvailable = true }
        invalidated { visibility.hide() }
        rule.runOnIdle { visibility.show() }
        val old = states
        invalidated { states = States() }
        assertNull(old.figma.expandedMenuIndex)
        invalidated { items = emptyList() }
    }

    @Test fun figmaMenuHoverBalancesOnRemoval() {
        if (style != "Figma") return
        show()
        // The public menu arrow is immediately after the icon button.
        val icon = rule.onNodeWithContentDescription("a").fetchSemanticsNode().boundsInRoot
        rule.onNodeWithTag("scene").performMouseInput { enter(Offset(icon.right + 12f, icon.center.y)) }
        rule.waitForIdle()
        assertEquals(0, states.figma.hoveredMenuIndex)
        rule.runOnIdle { items = emptyList() }
        rule.waitForIdle()
        assertNull(states.figma.hoveredMenuIndex)
        assertEquals(listOf(true, false), menuEvents.map { it.entered })
    }

    @Test fun figmaMenuHoverBalancesOnHideAndStateReplacement() {
        if (style != "Figma") return
        show()
        val icon = rule.onNodeWithContentDescription("a").fetchSemanticsNode().boundsInRoot
        rule.onNodeWithTag("scene").performMouseInput { enter(Offset(icon.right + 12f, icon.center.y)) }
        rule.waitForIdle()
        assertEquals(0, states.figma.hoveredMenuIndex)
        val old = states
        rule.runOnIdle { states = States(); callbackVersion = 1 }
        rule.waitForIdle()
        assertNull(old.figma.hoveredMenuIndex)
        assertEquals(0, states.figma.hoveredMenuIndex)
        rule.runOnIdle { visibility.hide() }
        rule.waitForIdle()
        assertNull(states.figma.hoveredMenuIndex)
        assertEquals(listOf(true, false, true, false), menuEvents.map { it.entered })
        assertEquals(1, menuEvents.last().version)
        old.assertSelection()
        states.assertSelection()
    }

    @Test fun focusChangesVisiblePixelsWithoutChangingSelection() {
        if (style !in listOf("Glass", "Expandable")) return
        show()
        val before = rule.onNodeWithTag("scene").captureToImage().toPixelMap()
        rule.onNodeWithContentDescription("a").performSemanticsAction(SemanticsActions.RequestFocus) { it() }
        rule.waitForIdle()
        rule.onNodeWithContentDescription("a").assertIsFocused()
        val after = rule.onNodeWithTag("scene").captureToImage().toPixelMap()
        assertTrue((0 until before.width).any { x -> (0 until before.height).any { y -> before[x, y] != after[x, y] } })
        states.assertSelection()
        assertTrue(events.isEmpty())
    }
}
