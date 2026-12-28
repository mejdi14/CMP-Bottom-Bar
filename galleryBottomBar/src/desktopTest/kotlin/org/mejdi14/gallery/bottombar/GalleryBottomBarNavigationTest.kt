package org.mejdi14.gallery.bottombar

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
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GalleryBottomBarNavigationTest {
    @get:Rule val rule = createComposeRule()
    private var items by mutableStateOf((0..7).map { "item-$it" })
    private var present by mutableStateOf(true)
    private var interceptDrag by mutableStateOf(false)
    private val state = GalleryBarState()
    private val visibility = BottomBarVisibilityState()
    private val selections = mutableListOf<Pair<String, Int>>()

    private fun show(rtl: Boolean = false, frameWidth: Dp = 1.dp) {
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                Box(Modifier.width(144.dp).pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (interceptDrag) event.changes.forEach { it.consume() }
                        }
                    }
                }) {
                    if (present) GalleryBottomBar(
                        items, modifier = Modifier.testTag("bar"), state = state,
                        config = GalleryBarConfig(itemSize = 40.dp, selectedItemSize = 64.dp, itemSpacing = 8.dp, frameWidth = frameWidth),
                        visibilityState = visibility,
                        visibilityConfig = BottomBarVisibilityConfig(animation = BottomBarVisibilityAnimation.NONE),
                        key = { it }, contentDescription = { it },
                        onItemSelected = { item, index -> selections += item to index },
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
    private fun assertCentered(id: String) {
        val item = node(id).assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val bar = rule.onNodeWithTag("bar").fetchSemanticsNode().boundsInRoot
        assertEquals(bar.center.x, item.center.x, 1f)
    }
    private fun navigation(rtl: Boolean) {
        show(rtl)
        node("item-7").assertIsNotDisplayed()
        focus("item-0")
        repeat(7) { index ->
            node("item-$index").performKeyInput { pressKey(Key.Tab) }
            rule.waitForIdle()
            node("item-${index + 1}").assertIsFocused().assertIsNotSelected()
            assertCentered("item-${index + 1}")
        }
        assertTrue(selections.isEmpty())
        assertEquals(0, state.selectedIndex)
        node("item-7").performKeyInput { pressKey(Key.Enter) }
        node("item-7").assertIsSelected()
        node("item-7").performKeyInput { pressKey(Key.MoveHome) }
        rule.waitForIdle()
        node("item-0").assertIsFocused()
        assertCentered("item-0")
        node("item-0").performKeyInput { pressKey(if (rtl) Key.DirectionLeft else Key.DirectionRight) }
        rule.waitForIdle()
        node("item-1").assertIsFocused().assertIsNotSelected()
        node("item-1").performKeyInput { pressKey(Key.Spacebar) }
        node("item-1").assertIsSelected()
        node("item-1").performKeyInput { pressKey(Key.MoveEnd) }
        rule.waitForIdle()
        assertCentered("item-7")
        node("item-7").performKeyInput { pressKey(if (rtl) Key.DirectionRight else Key.DirectionLeft) }
        rule.waitForIdle()
        node("item-6").assertIsFocused()
        node("item-6").performKeyInput { pressKey(Key.Tab) }
        node("item-7").performKeyInput { keyDown(Key.ShiftLeft); pressKey(Key.Tab); keyUp(Key.ShiftLeft) }
        node("item-6").assertIsFocused()
        assertEquals(listOf("item-7" to 7, "item-1" to 1), selections)
    }
    @Test fun keyboardTraversalRevealsAndActivatesWithoutSelectingOnFocus() = navigation(false)
    @Test fun rtlKeyboardTraversalRevealsAndActivatesWithoutSelectingOnFocus() = navigation(true)

    @Test fun offscreenFocusHasVisibleOutlineAndDoesNotSelect() {
        show(frameWidth = 0.dp)
        focus("item-7")
        node("item-7").assertIsFocused().assertIsNotSelected()
        assertCentered("item-7")
        val pixels = node("item-7").captureToImage().toPixelMap()
        val frame = GalleryBarConfig().frameColor
        assertTrue((0 until pixels.width).any { pixels[it, pixels.height / 2] == frame })
        assertTrue(selections.isEmpty())
    }

    private fun startDrag(rtl: Boolean = false) {
        rule.onNodeWithTag("bar").performTouchInput {
            down(Offset(if (rtl) width * 0.25f else width * 0.75f, height / 2f))
            moveBy(Offset(if (rtl) width * 0.5f else -width * 0.5f, 0f), 200)
        }
        rule.waitForIdle()
    }
    private fun drag(rtl: Boolean) {
        show(rtl)
        startDrag(rtl)
        assertTrue(selections.isNotEmpty())
        assertTrue(state.selectedIndex!! > 0)
        rule.onNodeWithTag("bar").performTouchInput { up() }
        rule.waitForIdle()
        selections.forEach { (item, index) -> assertEquals(items[index], item) }
        assertCentered("item-${state.selectedIndex}")
        rule.runOnIdle { state.select(7) }
        assertCentered("item-7")
        node("item-7").performTouchInput { click() }
        assertEquals("item-7" to 7, selections.last())
    }
    @Test fun touchDragSelectsAndSettles() = drag(false)
    @Test fun rtlTouchDragSelectsAndSettles() = drag(true)

    private fun fling(rtl: Boolean) {
        show(rtl)
        rule.onNodeWithTag("bar").performTouchInput {
            down(Offset(if (rtl) width * 0.25f else width * 0.75f, height / 2f))
            repeat(2) { moveBy(Offset(if (rtl) 40f else -40f, 0f), 16) }
            up()
        }
        rule.waitForIdle()
        assertTrue(state.selectedIndex!! > 1)
        assertCentered("item-${state.selectedIndex}")
        selections.forEach { (item, index) -> assertEquals(items[index], item) }
    }
    @Test fun flingProjectsBeyondTheDraggedDestination() = fling(false)
    @Test fun rtlFlingProjectsBeyondTheDraggedDestination() = fling(true)

    @Test fun cancelledDragAllowsSubsequentSelectionAnimation() {
        show()
        startDrag()
        val count = selections.size
        // Desktop's TouchInjectionScope.cancel() does not dispatch a platform event.
        // A parent taking over the gesture exercises the public cancellation path.
        rule.runOnIdle { interceptDrag = true }
        rule.onNodeWithTag("bar").performTouchInput { moveBy(Offset(-8f, 0f)); up() }
        rule.runOnIdle { interceptDrag = false; state.select(7) }
        assertCentered("item-7")
        assertEquals(count, selections.size)
    }

    @Test fun replacementDuringDragCannotDispatchAnOldItemOrIndex() {
        show()
        startDrag()
        val count = selections.size
        rule.runOnIdle { items = listOf("replacement", "other") }
        rule.onRoot().performTouchInput { up() }
        rule.waitForIdle()
        assertEquals(count, selections.size)
        focus("other")
        assertCentered("other")
        node("other").performKeyInput { pressKey(Key.Enter) }
        assertEquals("other" to 1, selections.last())
        rule.runOnIdle { items = items.reversed() }
        focus("other")
        node("other").performKeyInput { pressKey(Key.Enter) }
        assertEquals("other" to 0, selections.last())
        rule.runOnIdle { items = emptyList() }
        rule.onNodeWithTag("bar").assertDoesNotExist()
        rule.runOnIdle { items = listOf("new") }
        focus("new")
        assertCentered("new")
    }

    @Test fun sameSizeReorderDuringDragCancelsWithoutDispatchingStaleIndices() {
        show()
        startDrag()
        val count = selections.size
        val selectedIndex = state.selectedIndex!!
        rule.runOnIdle { items = items.reversed() }
        rule.onRoot().performTouchInput { up() }
        rule.waitForIdle()
        assertEquals(count, selections.size)
        assertEquals(selectedIndex, state.selectedIndex)
        // The pressed item retained focus; its new location takes reveal priority.
        node("item-0").assertIsFocused()
        assertCentered("item-0")
        focus("item-7")
        node("item-7").performKeyInput { pressKey(Key.Enter) }
        assertEquals("item-7" to 0, selections.last())
    }

    @Test fun emptyingDuringDragPreservesIndexAndAllowsRepopulation() {
        show()
        startDrag()
        val count = selections.size
        val selectedIndex = state.selectedIndex
        rule.runOnIdle { items = emptyList() }
        rule.onRoot().performTouchInput { up() }
        rule.runOnIdle { items = listOf("new") }
        assertEquals(count, selections.size)
        assertEquals(selectedIndex, state.selectedIndex)
        focus("new")
        node("new").assertIsNotSelected()
        assertCentered("new")
        node("new").performKeyInput { pressKey(Key.Enter) }
        assertEquals("new" to 0, selections.last())
    }

    @Test fun hideAndRemovalDuringDragDoNotLeaveNavigationStuck() {
        show()
        startDrag()
        var count = selections.size
        rule.runOnIdle { visibility.hide() }
        rule.onRoot().performTouchInput { up() }
        rule.runOnIdle { visibility.show(); state.select(7) }
        assertCentered("item-7")
        assertEquals(count, selections.size)
        rule.runOnIdle { state.select(0) }
        startDrag()
        count = selections.size
        rule.runOnIdle { present = false }
        rule.onRoot().performTouchInput { up() }
        rule.runOnIdle { present = true; state.select(6) }
        assertCentered("item-6")
        assertEquals(count, selections.size)
    }

    @Test fun selectionCanRevealThenKeyboardCanRevealTheStillFocusedDestination() {
        show()
        focus("item-7")
        rule.runOnIdle { state.select(1) }
        assertCentered("item-1")
        node("item-7").assertIsFocused().assertIsNotDisplayed()
        node("item-7").performKeyInput { pressKey(Key.MoveEnd) }
        assertCentered("item-7")
        assertEquals(1, state.selectedIndex)
        assertTrue(selections.isEmpty())
    }

    @Test fun keyedReorderRevealsRetainedFocusAndActivatesItsNewIndex() {
        show()
        focus("item-7")
        rule.runOnIdle { items = listOf("item-0", "item-7", "item-2", "item-3") }
        node("item-7").assertIsFocused()
        assertCentered("item-7")
        assertEquals(0, state.selectedIndex)
        assertTrue(selections.isEmpty())
        node("item-7").performKeyInput { pressKey(Key.Enter) }
        assertEquals(listOf("item-7" to 1), selections)
    }

    @Test fun rapidExternalSelectionSettlesAtLatestIndexWithoutCallbacks() {
        show()
        rule.mainClock.autoAdvance = false
        rule.runOnIdle { state.select(7) }
        rule.mainClock.advanceTimeBy(32)
        rule.runOnIdle { state.select(2) }
        rule.mainClock.advanceTimeBy(32)
        rule.runOnIdle { state.select(6) }
        rule.mainClock.autoAdvance = true
        assertCentered("item-6")
        assertTrue(selections.isEmpty())
    }
}
