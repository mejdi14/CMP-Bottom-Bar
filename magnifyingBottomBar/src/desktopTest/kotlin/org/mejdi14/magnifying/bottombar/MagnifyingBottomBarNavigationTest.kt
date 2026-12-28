package org.mejdi14.magnifying.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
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
class MagnifyingBottomBarNavigationTest {
    @get:Rule val rule = createComposeRule()
    private var items by mutableStateOf((0..7).map { "item-$it" })
    private val clicks = mutableListOf<Pair<String, Int>>()
    private val state = MagnifyingBarState()

    private fun show(
        rtl: Boolean = false,
        wide: Boolean = false,
        config: MagnifyingBarConfig = MagnifyingBarConfig(baseItemSize = 40.dp, itemSpacing = 8.dp),
    ) {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                Box(Modifier.width(if (wide) 600.dp else 144.dp)) {
                    MagnifyingBottomBar(
                        items, modifier = Modifier.testTag("bar"), state = state,
                        config = config,
                        key = { it }, label = { it },
                        onItemClick = { item, index -> clicks += item to index },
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
        assertEquals(listOf("item-7" to 7), clicks)
        focus("item-0")
        node("item-0").assertIsFocused().assertIsDisplayed()
        repeat(7) { index ->
            node("item-$index").performKeyInput { pressKey(Key.Tab) }
            rule.waitForIdle()
            node("item-${index + 1}").assertIsFocused().assertIsDisplayed().assertWidthIsEqualTo(40.dp)
            assertEquals(with(rule.density) { 40.dp.toPx() }, node("item-${index + 1}").fetchSemanticsNode().boundsInRoot.width, 1f)
        }
        node("item-7").performKeyInput { pressKey(Key.Enter) }
        node("item-7").performKeyInput { pressKey(Key.Spacebar) }
        assertEquals(List(3) { "item-7" to 7 }, clicks)
    }
    @Test fun narrowTouchAndTabRevealEveryDestination() = narrowNavigation(false)
    @Test fun rtlTouchAndTabRevealEveryDestination() = narrowNavigation(true)

    @Test fun wideLayoutKeepsNaturalWidthAndCustomContent() {
        items = items.take(3)
        show(wide = true)
        rule.onNodeWithTag("bar").assertWidthIsEqualTo(152.dp)
        node("item-2").assertIsDisplayed()
        val pixels = node("item-2").captureToImage().toPixelMap()
        assertEquals(Color.Red, pixels[pixels.width / 2, pixels.height / 2])
    }
    @Test fun focusHasVisibleOutlineWithoutPointerOrActivation() {
        show(wide = true)
        focus("item-1")
        val pixels = node("item-1").assertIsFocused().captureToImage().toPixelMap()
        // The translucent focus ring is composited over the caller's red content.
        assertTrue((0 until pixels.width).any {
            val pixel = pixels[it, pixels.height / 2]
            pixel.alpha > 0f && pixel != Color.Red
        })
        assertEquals(null, state.magnifiedIndex)
        assertTrue(clicks.isEmpty())
    }
    private fun pointerAfterScroll(rtl: Boolean) {
        show(rtl)
        scrollToEnd(rtl)
        node("item-7").performMouseInput { moveTo(center + Offset(1f, 0f)); moveTo(center) }
        rule.waitForIdle()
        assertEquals(7, state.magnifiedIndex)
        node("item-7").performMouseInput { exit() }
        rule.waitForIdle()
        assertEquals(null, state.magnifiedIndex)
    }
    @Test fun pointerCoordinatesFollowScrolledContent() = pointerAfterScroll(false)
    @Test fun rtlPointerCoordinatesFollowScrolledContent() = pointerAfterScroll(true)

    @Test fun scrollViewportReservesMagnificationAndLargeBounceHeight() {
        items = items.take(3)
        val config = MagnifyingBarConfig(baseItemSize = 40.dp, itemSpacing = 8.dp, bounceHeightFraction = 1.5f)
        show(wide = true, config = config)
        rule.onNodeWithTag("bar").assertHeightIsEqualTo(144.dp)
        node("item-1").performMouseInput { moveTo(center + Offset(1f, 0f)); moveTo(center) }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
        node("item-1").performClick()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeBy(config.bounceUpMillis.toLong())
        rule.waitForIdle()
        val itemBounds = node("item-1").fetchSemanticsNode().boundsInRoot
        val viewportBounds = rule.onNodeWithTag("bar").fetchSemanticsNode().boundsInRoot
        assertTrue(itemBounds.top >= viewportBounds.top)
        // Clipped bounds must still contain the whole enlarged item at the bounce peak.
        assertTrue(itemBounds.height > with(rule.density) { 60.dp.toPx() })
        assertEquals(listOf("item-1" to 1), clicks)
    }

    @Test fun replacingAndClearingWhileScrolledOrFocusedIsSafe() {
        show()
        scrollToEnd(false)
        focus("item-7")
        rule.runOnIdle { items = listOf("replacement", "other") }
        node("replacement").assertIsDisplayed()
        focus("other")
        node("other").performKeyInput { pressKey(Key.Enter) }
        assertEquals(listOf("other" to 1), clicks)
        rule.runOnIdle { items = emptyList() }
        rule.onNodeWithTag("bar").assertDoesNotExist()
        rule.runOnIdle { items = listOf("new") }
        focus("new")
        node("new").assertIsDisplayed().assertIsFocused()
    }
}
