package basic.mejdi14.component.bottombar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import org.mejdi14.core.bottombar.indicator.BottomBarIndicatorConfig
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import basic.mejdi14.component.data.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceItem
import org.junit.Rule
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.interaction.BottomBarInteraction
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode
import org.mejdi14.core.bottombar.listener.BottomBarClickListener
import org.mejdi14.core.bottombar.listener.BottomBarHoverListener
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(InternalResourceApi::class, ExperimentalTestApi::class)
class BasicBottomBarTest {
    @get:Rule val rule = createComposeRule()
    private val resource = DrawableResource("basic-test-icon", setOf(ResourceItem(emptySet(), "basic-test-icon.xml", -1, -1)))
    private val clicks = mutableListOf<String>()
    private val hovers = mutableListOf<String>()
    private val state = BasicBarState(null)
    private var items by mutableStateOf(emptyList<BasicItem>())
    private var visible by mutableStateOf(true)
    private fun item(label: String, enabled: Boolean = true, mode: BottomBarSelectionMode = BottomBarSelectionMode.SELECT) = BasicItem(
        icon = BottomBarIcon(resource, contentDescription = label),
        interaction = BottomBarInteraction(enabled = enabled, selectionMode = mode),
        onClick = BottomBarClickListener { _, index -> clicks += "$label:$index" },
        onHover = BottomBarHoverListener { _, hovering -> hovers += "$label:$hovering" },
    )
    private fun show(position: BasicBarPosition = BasicBarPosition.HorizontalBottom) {
        items = listOf(item("select"), item("disabled", enabled = false), item("toggle", mode = BottomBarSelectionMode.TOGGLE), item("command", mode = BottomBarSelectionMode.NONE))
        rule.setContent {
            Box(Modifier.size(600.dp)) {
                if (visible) BasicBottomBar(
                    items = items, state = state,
                    config = BasicBarConfig(position = position, additionalItems = BasicBarAdditionalItems(item("auxiliary"), item("aux-disabled", enabled = false))),
                    onItemClick = { _, index -> clicks += "bar:$index" },
                )
            }
        }
        rule.waitForIdle()
    }
    private fun node(label: String) = rule.onNodeWithContentDescription(label)
    private fun focus(label: String) = node(label).performSemanticsAction(SemanticsActions.RequestFocus) { it() }
    private fun role(label: String, role: Role) = node(label).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, role))
    private fun assertFocusFeedback(label: String) {
        focus("select")
        val before = node(label).captureToImage().toPixelMap()
        focus(label)
        val after = node(label).assertIsFocused().captureToImage().toPixelMap()
        assertTrue((0 until before.width).any { x -> (0 until before.height).any { y -> before[x, y] != after[x, y] } }, "Focus on $label must be visible")
    }

    @Test fun keyedUpdatesAndExternalSelectionAreSilentAndRejectRemovedActions() {
        val home = item("home").copy(key = "home")
        val inbox = item("inbox").copy(key = "inbox")
        items = listOf(home, inbox)
        rule.setContent {
            BasicBottomBar(items, state = state) { _, index -> clicks += "bar:$index" }
        }
        node("inbox").performClick()
        val stale = node("home").fetchSemanticsNode().config[SemanticsActions.OnClick].action!!
        rule.runOnIdle { items = listOf(inbox, home) }
        node("inbox").assertIsSelected()
        assertEquals(0, state.selectedIndex)
        rule.runOnIdle { state.select(1) }
        node("home").assertIsSelected()
        assertEquals("home", state.selectedKey)
        rule.runOnIdle { items = emptyList() }
        node("home").assertDoesNotExist()
        rule.runOnIdle {
            stale()
            items = listOf(inbox)
        }
        node("inbox").assertIsNotSelected()
        rule.runOnIdle { state.selectKey("inbox") }
        node("inbox").assertIsSelected()
        assertEquals(listOf("inbox:1", "bar:1"), clicks)
    }

    @Test fun hideCancelsPendingPressAndRejectsRetainedActions() {
        val visibility = BottomBarVisibilityState()
        val dock = BasicBarDockState()
        val main = item("home")
        val auxiliary = item("settings")
        rule.setContent {
            BasicBottomBar(
                items = listOf(main),
                state = state,
                visibilityState = visibility,
                dockState = dock,
                config = BasicBarConfig(
                    dock = BasicBarDockConfig(),
                    additionalItems = BasicBarAdditionalItems(startItem = auxiliary),
                ),
                onDock = { clicks += "dock" },
            )
        }
        val click = node("home").fetchSemanticsNode().config[SemanticsActions.OnClick].action!!
        val settings = node("settings").fetchSemanticsNode().config[SemanticsActions.OnClick].action!!
        val move = rule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNode().config[SemanticsActions.CustomActions].first()
        rule.mainClock.autoAdvance = false
        node("home").performTouchInput { down(center) }
        rule.runOnIdle {
            visibility.hide()
            click()
            settings()
            move.action()
        }
        rule.mainClock.advanceTimeBy(48)
        rule.runOnIdle { visibility.show() }
        rule.mainClock.advanceTimeBy(48)
        rule.onRoot().performTouchInput { up() }
        rule.mainClock.autoAdvance = true
        rule.runOnIdle {
            assertEquals(null, state.selectedIndex)
            assertEquals(BasicBarPosition.HorizontalBottom, dock.position)
            assertTrue(clicks.isEmpty())
        }
        node("home").performClick().assertIsSelected()
    }

    @Test fun disabledAndActionOnlyItemsCannotAcquireOrRetainSelection() {
        val disabled = item("disabled", enabled = false).copy(key = "a")
        val action = item("action", mode = BottomBarSelectionMode.NONE).copy(key = "b")
        val destination = item("enabled").copy(key = "a")
        val selection = BasicBarState()
        items = listOf(disabled, action)
        rule.setContent { BasicBottomBar(items, state = selection) }
        node("disabled").assertIsNotSelected()
        rule.runOnIdle {
            assertEquals(null, selection.selectedIndex)
            selection.selectKey("b")
        }
        rule.runOnIdle {
            assertEquals(null, selection.selectedKey)
            items = listOf(destination, action)
            selection.selectKey("a")
        }
        node("enabled").assertIsSelected()
        rule.runOnIdle { items = listOf(disabled, action) }
        node("disabled").assertIsNotSelected()
        rule.runOnIdle {
            assertEquals(null, selection.selectedKey)
            assertTrue(clicks.isEmpty())
        }
    }

    @Test fun badgesExposeOneStatusWithoutChangingLabelsRolesOrActions() {
        val inbox = item("Inbox").copy(key = "inbox", badge = BasicBarBadge("12 unread messages", "9+"))
        val action = item("Settings").copy(badge = BasicBarBadge("Update available"))
        items = listOf(inbox)
        rule.setContent {
            BasicBottomBar(
                items = items,
                state = state,
                config = BasicBarConfig(additionalItems = BasicBarAdditionalItems(startItem = action)),
            )
        }
        role("Inbox", Role.Tab)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "12 unread messages"))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
            .performClick()
        role("Settings", Role.Button)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Update available"))
            .performClick()
        rule.onAllNodes(hasClickAction()).assertCountEquals(2)
        rule.runOnIdle { items = listOf(inbox.copy(badge = null)) }
        node("Inbox").assertIsSelected().assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.StateDescription))
        assertEquals(listOf("Inbox:0", "Settings:null"), clicks)
    }

    @Test fun labelsRolesSelectionAndDisabledSemantics() {
        show()
        listOf("select", "disabled", "toggle", "command", "auxiliary", "aux-disabled").forEach {
            rule.onAllNodesWithContentDescription(it).assertCountEquals(1)
            // The label stays on the existing icon; the parent adds no duplicate label.
            rule.onAllNodesWithContentDescription(it, useUnmergedTree = true).assertCountEquals(1)
        }
        role("select", Role.Tab).assertIsNotSelected()
        role("toggle", Role.Tab).assertIsNotSelected()
        role("command", Role.Button).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
        role("auxiliary", Role.Button).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
        listOf("disabled", "aux-disabled").forEach {
            node(it).assertIsNotEnabled().assert(SemanticsMatcher.keyNotDefined(SemanticsActions.RequestFocus))
            node(it).performSemanticsAction(SemanticsActions.OnClick) { action -> action() }
            node(it).performTouchInput { click() }
        }
        assertTrue(clicks.isEmpty())
        node("select").performClick().performClick().assertIsSelected()
        assertEquals(listOf("select:0", "bar:0"), clicks)
    }

    @Test fun keyboardToggleAndCommandsDispatchExactlyOnceWithVisibleFocus() {
        show()
        assertFocusFeedback("toggle")
        node("toggle").performKeyInput { pressKey(Key.Enter) }.assertIsSelected()
        node("toggle").performKeyInput { pressKey(Key.Spacebar) }.assertIsNotSelected()
        assertFocusFeedback("command")
        node("command").performKeyInput { pressKey(Key.Enter) }
        node("command").performKeyInput { pressKey(Key.Spacebar) }
        assertEquals(null, state.selectedIndex)
        assertFocusFeedback("auxiliary")
        node("auxiliary").performKeyInput { pressKey(Key.Enter) }
        node("auxiliary").performKeyInput { pressKey(Key.Spacebar) }
        assertEquals(null, state.selectedIndex)
        assertEquals(listOf("toggle:2", "bar:2", "toggle:2", "bar:2", "command:3", "bar:3", "command:3", "bar:3", "auxiliary:null", "bar:null", "auxiliary:null", "bar:null"), clicks)
    }

    @Test fun selectedVerticalItemStillShowsKeyboardFocus() {
        show(BasicBarPosition.VerticalLeft)
        node("toggle").performClick().assertIsSelected()
        assertFocusFeedback("toggle")
        node("toggle").performKeyInput { pressKey(Key.Enter) }.assertIsNotSelected()
        assertEquals(listOf("toggle:2", "bar:2", "toggle:2", "bar:2"), clicks)
    }

    @Test fun disabledHoverDoesNotDispatchAndRemovalBalancesHover() {
        show()
        node("disabled").performMouseInput { moveTo(center); exit() }
        assertTrue(hovers.isEmpty())
        node("select").performMouseInput { moveTo(center) }
        rule.waitForIdle()
        assertEquals(listOf("select:true"), hovers)
        rule.runOnIdle { items = items.drop(1) }
        rule.waitForIdle()
        assertEquals(listOf("select:true", "select:false"), hovers.filter { it.startsWith("select:") })
        rule.runOnIdle { visible = false }
        rule.waitForIdle()
        assertEquals(hovers.count { it.endsWith(":true") }, hovers.count { it.endsWith(":false") })
    }

    @Test fun disablingHoveredItemAndDisposingBarBalanceCallbacks() {
        show()
        node("select").performMouseInput { moveTo(center) }
        rule.waitForIdle()
        assertEquals(listOf("select:true"), hovers)
        rule.runOnIdle { items = items.mapIndexed { index, item -> if (index == 0) item.copy(interaction = item.interaction.copy(enabled = false)) else item } }
        rule.waitForIdle()
        assertEquals(listOf("select:true", "select:false"), hovers)
        node("toggle").performMouseInput { moveTo(center) }
        rule.waitForIdle()
        rule.runOnIdle { visible = false }
        rule.waitForIdle()
        assertEquals(listOf("select:true", "select:false", "toggle:true", "toggle:false"), hovers)
    }

    private fun revealSelection(position: BasicBarPosition) {
        items = (0..7).map { item("tab-$it").copy(key = "key-$it") }
        state.selectKey("key-7")
        rule.setContent {
            Box(Modifier.size(120.dp)) {
                BasicBottomBar(
                    items = items,
                    state = state,
                    config = BasicBarConfig(
                        position = position,
                        additionalItems = BasicBarAdditionalItems(endItem = item("end")),
                    ),
                )
            }
        }
        node("tab-7").assertIsSelected().assertIsDisplayed()
        rule.runOnIdle { state.select(0) }
        node("tab-0").assertIsSelected().assertIsDisplayed()
        rule.runOnIdle { items = items.reversed() }
        node("tab-0").assertIsSelected().assertIsDisplayed()
        focus("tab-7")
        node("tab-7").assertIsFocused().assertIsDisplayed()
        assertTrue(clicks.isEmpty())
    }

    @Test fun horizontalSelectionTracksKeyBeyondViewport() = revealSelection(BasicBarPosition.HorizontalBottom)
    @Test fun verticalSelectionTracksKeyBeyondViewport() = revealSelection(BasicBarPosition.VerticalRight)

    @Test fun dockPreviewHasNoClickableFocusableOrScrollableNodes() {
        val preview = item("preview").copy(
            icon = BottomBarIcon(resource, contentDescription = "ignored", modifier = Modifier.clickable {}),
            hoverText = "tooltip",
            badge = BasicBarBadge("Unread"),
        )
        rule.setContent {
            Box(Modifier.width(100.dp)) {
                BasicBarStrip(
                    items = listOf(preview, item("second")),
                    selectedIndex = null,
                    hoveredIndex = null,
                    indicatorOffset = 0.dp,
                    config = BasicBarConfig(additionalItems = BasicBarAdditionalItems(preview, preview)),
                    modifier = Modifier,
                    onHover = { _, _ -> error("preview hover") },
                    onItemClick = null,
                )
            }
        }
        rule.onAllNodes(hasClickAction(), useUnmergedTree = true).assertCountEquals(0)
        rule.onAllNodes(hasScrollAction(), useUnmergedTree = true).assertCountEquals(0)
        rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.RequestFocus), useUnmergedTree = true)
            .assertCountEquals(0)
        node("ignored").assertDoesNotExist()
        rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.StateDescription), useUnmergedTree = true)
            .assertCountEquals(0)
    }

    private fun constrainedBar(position: BasicBarPosition, rtl: Boolean = false) {
        items = (0..7).map { item("item-$it") }
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                Box(if (position.isHorizontal) Modifier.width(144.dp).height(100.dp) else Modifier.height(144.dp).width(100.dp)) {
                    BasicBottomBar(
                        items = items, state = state,
                        config = BasicBarConfig(
                            position = position, itemSize = 40.dp, itemSpacing = 8.dp,
                            outerPadding = 0.dp, contentPadding = 0.dp,
                            indicator = BottomBarIndicatorConfig(color = Color.Red),
                            additionalItems = BasicBarAdditionalItems(item("start"), item("end")),
                        ),
                    )
                }
            }
        }
        rule.waitForIdle()
        node("item-7").assertIsNotDisplayed()
        if (position.isHorizontal) {
            val startX = node("start").fetchSemanticsNode().boundsInRoot.center.x
            val firstX = node("item-0").fetchSemanticsNode().boundsInRoot.center.x
            assertTrue(if (rtl) startX > firstX else startX < firstX)
        }
        // Touch scroll must move the entire strip, including both auxiliary actions.
        val scroll = rule.onNode(hasScrollAction())
        repeat(8) {
            scroll.performTouchInput {
                if (!position.isHorizontal) swipeUp()
                else if (rtl) swipeRight() else swipeLeft()
            }
        }
        node("item-7").assertIsDisplayed().performTouchInput { click() }
        rule.waitForIdle()
        // The selected item's indicator must travel with it, including in RTL.
        val selectedPixels = node("item-7").captureToImage().toPixelMap()
        assertTrue((0 until selectedPixels.width).any { x ->
            (0 until selectedPixels.height).any { y -> selectedPixels[x, y] == Color.Red }
        }, "The indicator must remain beneath the selected item")
        node("end").assertIsDisplayed().performTouchInput { click() }
        assertEquals(listOf("item-7:7", "end:null"), clicks)
        // Requesting keyboard focus on an offscreen item must reveal it automatically.
        focus("start")
        rule.waitForIdle()
        node("start").assertIsFocused().assertIsDisplayed()
        node("item-7").assertIsNotDisplayed()
        node("item-4").performScrollTo().assertIsDisplayed()
        focus("item-7")
        rule.waitForIdle()
        node("item-7").assertIsFocused().assertIsDisplayed()
        node("item-7").performKeyInput { pressKey(Key.Tab) }
        rule.waitForIdle()
        node("end").assertIsFocused().assertIsDisplayed()
        node("end").performKeyInput { pressKey(Key.Enter) }
        assertEquals(listOf("item-7:7", "end:null", "end:null"), clicks)
    }

    @Test fun narrowBottomBarScrollsAndRevealsFocus() = constrainedBar(BasicBarPosition.HorizontalBottom)
    @Test fun narrowTopBarScrollsAndRevealsFocus() = constrainedBar(BasicBarPosition.HorizontalTop)
    @Test fun shortLeftBarScrollsAndRevealsFocus() = constrainedBar(BasicBarPosition.VerticalLeft)
    @Test fun shortRightBarScrollsAndRevealsFocus() = constrainedBar(BasicBarPosition.VerticalRight)
    @Test fun narrowRtlBarScrollsAndRevealsFocus() = constrainedBar(BasicBarPosition.HorizontalBottom, rtl = true)

    @Test fun auxiliaryOnlyHasNoPhantomStripOrPlaceholderAndUpdatesDynamically() {
        var additional by mutableStateOf<BasicBarAdditionalItems?>(BasicBarAdditionalItems(endItem = item("end")))
        rule.setContent {
            BasicBottomBar(items = items, state = state, modifier = Modifier.testTag("bar"),
                config = BasicBarConfig(outerPadding = 0.dp, contentPadding = 0.dp,
                    itemSize = 40.dp, itemSpacing = 8.dp, additionalItems = additional))
        }
        rule.onNodeWithTag("bar").assertWidthIsEqualTo(40.dp)
        node("end").performTouchInput { click() }
        assertEquals(listOf("end:null"), clicks)
        rule.runOnIdle { additional = BasicBarAdditionalItems(startItem = item("start")) }
        rule.onNodeWithTag("bar").assertWidthIsEqualTo(40.dp)
        node("start").performTouchInput { click() }
        assertEquals(listOf("end:null", "start:null"), clicks)
        rule.runOnIdle { items = listOf(item("main")) }
        // A normal list still reserves the missing auxiliary slot.
        rule.onNodeWithTag("bar").assertWidthIsEqualTo(136.dp)
        rule.runOnIdle { items = emptyList() }
        rule.runOnIdle { additional = BasicBarAdditionalItems(item("start"), item("end")) }
        rule.onNodeWithTag("bar").assertWidthIsEqualTo(88.dp)
        rule.runOnIdle { items = listOf(item("main")) }
        rule.onNodeWithTag("bar").assertWidthIsEqualTo(136.dp)
        node("main").performClick().assertIsSelected()
        rule.runOnIdle { items = emptyList() }
        node("main").assertDoesNotExist()
        rule.onNodeWithTag("bar").assertWidthIsEqualTo(88.dp)
        rule.runOnIdle { additional = null }
        rule.onNodeWithTag("bar").assertDoesNotExist()
        rule.runOnIdle { items = listOf(item("replacement")) }
        node("replacement").assertIsDisplayed().assertIsSelected()
    }


    @Test fun verticalAuxiliaryOnlyUsesNaturalHeightAndEmptyBarDisappears() {
        var additional by mutableStateOf<BasicBarAdditionalItems?>(BasicBarAdditionalItems(startItem = item("start")))
        rule.setContent {
            BasicBottomBar(items = items, modifier = Modifier.testTag("bar"), config = BasicBarConfig(
                position = BasicBarPosition.VerticalRight, outerPadding = 0.dp, contentPadding = 0.dp,
                itemSize = 40.dp, itemSpacing = 8.dp, additionalItems = additional,
            ))
        }
        rule.onNodeWithTag("bar").assertHeightIsEqualTo(40.dp)
        node("start").performTouchInput { click() }
        rule.runOnIdle { additional = BasicBarAdditionalItems(endItem = item("end")) }
        rule.onNodeWithTag("bar").assertHeightIsEqualTo(40.dp)
        node("end").performTouchInput { click() }
        assertEquals(listOf("start:null", "end:null"), clicks)
        rule.runOnIdle { additional = BasicBarAdditionalItems(item("start"), item("end")) }
        rule.onNodeWithTag("bar").assertHeightIsEqualTo(88.dp)
        rule.runOnIdle { additional = BasicBarAdditionalItems() }
        rule.onNodeWithTag("bar").assertDoesNotExist()
    }

}
