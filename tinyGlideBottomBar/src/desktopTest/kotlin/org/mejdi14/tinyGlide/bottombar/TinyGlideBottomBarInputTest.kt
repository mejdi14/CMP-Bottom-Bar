package org.mejdi14.tinyGlide.bottombar

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.junit.Rule
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.interaction.BottomBarInteraction
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode
import org.mejdi14.core.bottombar.listener.BottomBarClickListener
import org.mejdi14.core.bottombar.listener.BottomBarHoverListener
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.tinyGlide.data.TinyGlideChildrenLayout
import org.mejdi14.tinyGlide.data.TinyGlideDockConfig
import org.mejdi14.tinyGlide.data.TinyGlideDockState
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.data.TinyGlideState
import org.mejdi14.tinyGlide.listeners.TinyGlideActionListener
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(InternalResourceApi::class, ExperimentalTestApi::class)
class TinyGlideBottomBarInputTest {
    @get:Rule val rule = createComposeRule()
    private val state = TinyGlideState()
    private val clicks = mutableListOf<String>()
    private val hovers = mutableListOf<String>()
    private var items by mutableStateOf(emptyList<TinyGlideItem>())

    private fun item(
        key: String,
        enabled: Boolean = true,
        mode: BottomBarSelectionMode = BottomBarSelectionMode.TOGGLE,
        children: List<TinyGlideItem> = emptyList(),
    ) = TinyGlideItem(
        key = key,
        icon = BottomBarIcon(resource = DrawableResource(key, emptySet()), contentDescription = key),
        interaction = BottomBarInteraction(enabled = enabled, selectionMode = mode),
        subTinyGlideItems = children,
        onClick = BottomBarClickListener { _, _ -> clicks += "item:$key" },
        onHover = BottomBarHoverListener { _, hovering -> hovers += "$key:$hovering" },
    )

    private fun show(
        close: Boolean = true,
        visibility: BottomBarVisibilityState = BottomBarVisibilityState(),
        dock: TinyGlideDockState? = null,
        children: Boolean = false,
        direction: LayoutDirection = LayoutDirection.Ltr,
        modifier: Modifier = Modifier.size(600.dp, 400.dp),
    ) {
        val dockState = dock ?: TinyGlideDockState()
        items = if (children) listOf(item("parent", children = listOf(
            item("first"), item("disabled", enabled = false), item("last"),
        ))) else listOf(item("first"), item("disabled", enabled = false), item("last"))
        rule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                TinyGlideBottomBar(
                    bottomBarItems = items,
                    parentModifier = modifier,
                    tinyGlideActionListener = object : TinyGlideActionListener {
                        override fun onClick(item: TinyGlideItem, index: Int?) { clicks += "parent:${item.key}" }
                        override fun onSubItemClickListener(item: TinyGlideItem, index: Pair<Int, Int>) {
                            clicks += "child:${item.key}"
                        }
                    },
                    state = state,
                    visibilityState = visibility,
                    dock = dock?.let { TinyGlideDockConfig() },
                    dockState = dockState,
                    closeOnItemSelect = close,
                    childrenLayout = TinyGlideChildrenLayout(itemsPerLine = 3),
                    parentContent = { _, _, _ -> },
                    childContent = { _, _, _ -> },
                )
            }
        }
        rule.waitForIdle()
        if (children) node("parent").performClick()
        clicks.clear()
    }

    private fun node(key: String) = rule.onNodeWithContentDescription(key)
    private fun focus(key: String) = node(key).performSemanticsAction(SemanticsActions.RequestFocus) { it() }
    private fun key(key: String, input: Key) = node(key).performKeyInput { pressKey(input) }
    private fun semanticClick(key: String) = node(key).performSemanticsAction(SemanticsActions.OnClick) { it() }

    @Test fun hiddenDockRejectsRetainedAccessibilityActions() {
        val visibility = BottomBarVisibilityState()
        val dock = TinyGlideDockState()
        val original = dock.edge
        show(visibility = visibility, dock = dock)
        val move = rule.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNode().config[SemanticsActions.CustomActions].first()
        rule.runOnIdle {
            visibility.hide()
            move.action()
            assertEquals(original, dock.edge)
        }
    }

    @Test fun overflowingGridCanScrollToAndActivateTheLastCommand() {
        show(close = false, children = true, modifier = Modifier.size(175.dp, 200.dp))
        rule.runOnIdle {
            items = listOf(item("parent", children = List(18) { item("child-$it") }))
        }
        node("child-17").performScrollTo().assertIsDisplayed()
        node("child-17").performTouchInput { click() }
        rule.runOnIdle { assertEquals(listOf("item:child-17", "child:child-17"), clicks) }
    }

    @Test fun rtlNavigationSkipsDisabledChildrenInVisualOrder() {
        show(close = false, children = true, direction = LayoutDirection.Rtl)
        focus("first")
        key("first", Key.DirectionLeft)
        node("last").assertIsFocused()
        key("last", Key.DirectionRight)
        node("first").assertIsFocused()
    }

    @Test fun disabledParentsExposeDisabledSemanticsAndIgnorePointerSemanticHoverAndFocus() {
        show()
        node("disabled").assertIsNotEnabled()
        semanticClick("disabled")
        node("disabled").performTouchInput { click() }
        node("disabled").performMouseInput { moveTo(center) }
        node("disabled").assert(SemanticsMatcher.keyNotDefined(SemanticsActions.RequestFocus))
        rule.runOnIdle {
            assertTrue(clicks.isEmpty())
            assertTrue(hovers.none { it.startsWith("disabled:") })
            assertNull(state.selectedKey)
            assertNull(state.expandedKey)
            assertNull(state.focusedItem)
        }
    }

    @Test fun parentKeyboardNavigationSkipsDisabledAndActivationStillToggles() {
        show()
        focus("first")
        key("first", Key.DirectionRight)
        node("last").assertIsFocused()
        key("last", Key.Enter)
        rule.runOnIdle { assertEquals("last", state.selectedKey) }
        key("last", Key.Spacebar)
        rule.runOnIdle {
            assertNull(state.selectedKey)
            assertEquals(listOf("item:last", "parent:last", "item:last", "parent:last"), clicks)
        }
        key("last", Key.DirectionLeft)
        node("first").assertIsFocused()
    }

    @Test fun disabledChildrenCannotDispatchOrDismissAndKeyboardSkipsThem() {
        show(children = true)
        node("disabled").assertIsNotEnabled()
        semanticClick("disabled")
        node("disabled").performTouchInput { click() }
        node("disabled").performMouseInput { moveTo(center) }
        rule.runOnIdle {
            assertTrue(clicks.isEmpty())
            assertTrue(hovers.none { it.startsWith("disabled:") })
            assertEquals("parent", state.selectedKey)
            assertEquals("parent", state.expandedKey)
        }
        focus("first")
        key("first", Key.DirectionRight)
        node("last").assertIsFocused()
        key("last", Key.DirectionLeft)
        node("first").assertIsFocused()
        key("first", Key.NumPadEnter)
        rule.runOnIdle {
            assertEquals(listOf("item:first", "child:first"), clicks)
            assertNull(state.selectedKey)
            assertNull(state.expandedKey)
        }
    }

    @Test fun childrenRemainRepeatableCommandsWhenCloseOnSelectIsFalse() {
        show(close = false, children = true)
        semanticClick("first")
        focus("last")
        key("last", Key.Spacebar)
        node("first").performTouchInput { click() }
        rule.runOnIdle {
            assertEquals(listOf("item:first", "child:first", "item:last", "child:last", "item:first", "child:first"), clicks)
            assertEquals("parent", state.selectedKey)
            assertEquals("parent", state.expandedKey)
        }
    }

    @Test fun exitingChildrenCannotBeActivatedAgain() {
        show(children = true)
        rule.mainClock.autoAdvance = false
        semanticClick("first")
        rule.mainClock.advanceTimeByFrame()
        node("first").assertExists().assertIsNotEnabled()
        semanticClick("first")
        node("first").performTouchInput { click() }
        rule.runOnIdle { assertEquals(listOf("item:first", "child:first"), clicks) }
        rule.mainClock.autoAdvance = true
    }

    @Test fun disablingFocusedParentRemovesFocusAndBlocksKeyboardActivation() {
        show()
        focus("first")
        rule.runOnIdle { items = items.map { it.copy(interaction = it.interaction.copy(enabled = false)) } }
        rule.onRoot().performKeyInput { pressKey(Key.Enter); pressKey(Key.Spacebar); pressKey(Key.Escape) }
        semanticClick("first")
        rule.runOnIdle {
            assertTrue(clicks.isEmpty())
            assertNull(state.focusedItem)
            assertEquals("first", state.expandedKey)
            assertNull(state.selectedKey)
        }
    }

    @Test fun disablingExpandedParentAlsoDisablesItsChildrenAndGroupHover() {
        show(close = false, children = true)
        focus("first")
        rule.runOnIdle {
            items = listOf(items.single().copy(interaction = BottomBarInteraction(enabled = false)))
            hovers.clear()
        }
        node("first").assertIsNotEnabled()
        semanticClick("first")
        node("first").performMouseInput { moveTo(center) }
        rule.onRoot().performKeyInput { pressKey(Key.Enter) }
        rule.runOnIdle {
            assertTrue(clicks.isEmpty())
            assertTrue(hovers.none { it.endsWith(":true") })
            assertNull(state.focusedItem)
            assertEquals("parent", state.selectedKey)
        }
    }

    @Test fun childrenIgnoreSelectionModesAndRemainCommandActions() {
        show(close = false, children = true)
        rule.runOnIdle {
            items = listOf(items.single().copy(subTinyGlideItems = BottomBarSelectionMode.entries.map {
                item(it.name, mode = it)
            }))
        }
        BottomBarSelectionMode.entries.forEach {
            semanticClick(it.name)
            semanticClick(it.name)
        }
        rule.runOnIdle {
            assertEquals(BottomBarSelectionMode.entries.flatMap {
                listOf("item:${it.name}", "child:${it.name}", "item:${it.name}", "child:${it.name}")
            }, clicks)
            assertEquals("parent", state.selectedKey)
            assertEquals("parent", state.expandedKey)
        }
    }

    @Test fun selectReselectSuppressionAndNoneBehaviorArePreserved() {
        show()
        rule.runOnIdle { items = listOf(item("first", mode = BottomBarSelectionMode.SELECT), item("last", mode = BottomBarSelectionMode.NONE)) }
        semanticClick("first")
        semanticClick("first")
        focus("last")
        key("last", Key.Enter)
        rule.runOnIdle {
            assertEquals(listOf("item:first", "parent:first", "item:last", "parent:last"), clicks)
            assertEquals("first", state.selectedKey)
        }
    }
}
