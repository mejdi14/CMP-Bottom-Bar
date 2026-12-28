package org.mejdi14.reveal.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Rule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RevealBottomBarNavigationTest {
    @get:Rule val rule = createComposeRule()
    private var items by mutableStateOf((0..7).map { "item-$it" })
    private val selections = mutableListOf<Triple<String, Int, Boolean>>()
    private val state = RevealBarState()

    private fun show(rtl: Boolean = false, wide: Boolean = false) {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                Box(Modifier.width(if (wide) 600.dp else 144.dp)) {
                    RevealBottomBar(
                        items, modifier = Modifier.testTag("bar"), state = state,
                        config = RevealBarConfig(itemSize = 40.dp, expandedItemWidth = 80.dp, itemSpacing = 8.dp),
                        key = { it }, label = { it },
                        onItemSelected = { item, index, selected -> selections += Triple(item, index, selected) },
                    ) { _, _ -> Box(Modifier.fillMaxSize().background(Color.Red)) }
                }
            }
        }
        rule.waitForIdle()
    }
    private fun node(id: String) = rule.onNodeWithContentDescription(id)
    private fun focus(id: String) {
        node(id).performSemanticsAction(SemanticsActions.RequestFocus) { it() }
        rule.waitForIdle()
    }
    private fun scrollToEnd(rtl: Boolean) {
        repeat(6) { rule.onNode(hasScrollAction()).performTouchInput { if (rtl) swipeRight() else swipeLeft() } }
    }
    private fun narrowNavigation(rtl: Boolean) {
        show(rtl)
        node("item-7").assertIsNotDisplayed()
        scrollToEnd(rtl)
        node("item-7").assertIsDisplayed().performTouchInput { click() }
        rule.waitForIdle()
        assertEquals(listOf(Triple("item-7", 7, true)), selections)
        focus("item-0")
        node("item-0").assertIsFocused().assertIsDisplayed()
        repeat(7) { index ->
            node("item-$index").performKeyInput { pressKey(Key.Tab) }
            rule.waitForIdle()
            node("item-${index + 1}").assertIsFocused().assertIsDisplayed().assertWidthIsEqualTo(80.dp)
            assertEquals(with(rule.density) { 80.dp.toPx() }, node("item-${index + 1}").fetchSemanticsNode().boundsInRoot.width, 1f)
        }
        rule.onNodeWithText("ITEM-7").assertIsDisplayed()
        node("item-7").performKeyInput { pressKey(Key.Enter) }.assertIsNotSelected()
        node("item-7").performKeyInput { pressKey(Key.Spacebar) }.assertIsSelected()
        assertEquals(listOf(true, false, true), selections.map { it.third })
    }
    @Test fun narrowTouchAndTabRevealEveryDestination() = narrowNavigation(false)
    @Test fun rtlTouchAndTabRevealEveryDestination() = narrowNavigation(true)

    @Test fun wideLayoutKeepsNaturalWidthAndCustomIcons() {
        items = items.take(3)
        show(wide = true)
        rule.onNodeWithTag("bar").assertWidthIsEqualTo(136.dp)
        node("item-2").assertIsDisplayed()
        val pixels = node("item-2").captureToImage().toPixelMap()
        assertEquals(Color.Red, pixels[pixels.width / 2, pixels.height / 2])
    }
    @Test fun focusHasVisibleOutlineAndLabelWithoutSelecting() {
        items = items.take(3)
        show(wide = true)
        focus("item-1")
        node("item-1").assertIsNotSelected().assertWidthIsEqualTo(80.dp)
        rule.onNodeWithText("ITEM-1").assertIsDisplayed()
        val pixels = node("item-1").captureToImage().toPixelMap()
        assertTrue((0 until pixels.width).any { pixels[it, pixels.height / 2] == RevealBarConfig().contentColor })
        assertTrue(selections.isEmpty())
    }
    @Test fun replacingAndClearingWhileScrolledOrFocusedIsSafe() {
        show()
        scrollToEnd(false)
        focus("item-7")
        rule.runOnIdle { items = listOf("replacement", "other") }
        node("replacement").assertIsDisplayed()
        focus("other")
        node("other").performKeyInput { pressKey(Key.Enter) }
        assertEquals(listOf(Triple("other", 1, true)), selections)
        rule.runOnIdle { items = emptyList() }
        rule.onNodeWithTag("bar").assertDoesNotExist()
        rule.runOnIdle { items = listOf("new") }
        focus("new")
        node("new").assertIsDisplayed().assertIsFocused()
    }
}
