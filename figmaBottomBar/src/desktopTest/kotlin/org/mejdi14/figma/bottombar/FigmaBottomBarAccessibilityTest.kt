package org.mejdi14.figma.bottombar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.jetbrains.compose.resources.ResourceItem
import org.junit.Rule
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.data.BottomBarItemGroup
import org.mejdi14.core.bottombar.interaction.BottomBarInteraction
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode
import org.mejdi14.core.bottombar.listener.BottomBarClickListener
import org.mejdi14.core.bottombar.listener.BottomBarHoverListener
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(InternalResourceApi::class, ExperimentalTestApi::class)
class FigmaBottomBarAccessibilityTest {
    @get:Rule val rule = createComposeRule()
    private val resource = DrawableResource("figma-test-icon", setOf(ResourceItem(emptySet(), "figma-test-icon.xml", -1, -1)))
    private val state = FigmaBarState(mapOf(0 to 0, 1 to 0))
    private val clicks = mutableListOf<String>()
    private val hovers = mutableListOf<String>()

    private fun item(label: String?, enabled: Boolean = true, mode: BottomBarSelectionMode = BottomBarSelectionMode.SELECT) = FigmaBarItem(
        icon = BottomBarIcon(resource, contentDescription = label),
        hasMenu = true,
        interaction = BottomBarInteraction(enabled = enabled, selectionMode = mode),
        onClick = BottomBarClickListener { _, index -> clicks += "$label:$index" },
        onHover = BottomBarHoverListener { _, entered -> hovers += "$label:$entered" },
    )

    private fun show(withMenu: Boolean = true) {
        rule.setContent {
            Box(Modifier.size(800.dp)) {
                FigmaBottomBar(
                    groups = listOf(
                        BottomBarItemGroup(listOf(item("Select"), item("Toggle", mode = BottomBarSelectionMode.TOGGLE))),
                        BottomBarItemGroup(listOf(item("Other"), item("Command", mode = BottomBarSelectionMode.NONE), item("Disabled", enabled = false), item(null))),
                    ),
                    state = state,
                    onItemClick = { _, position -> clicks += "bar:${position.groupIndex}:${position.itemIndex}:${position.flatIndex}" },
                    onItemHover = { _, _, entered -> hovers += "bar:$entered" },
                    onMenuClick = { _, position -> clicks += "menu:${position.flatIndex}" },
                    onMenuHover = { _, _, entered -> hovers += "menu:$entered" },
                    menuContent = if (withMenu) ({ _, _ -> Text("Popup action") }) else null,
                )
            }
        }
        rule.waitForIdle()
    }

    private fun node(label: String) = rule.onNodeWithContentDescription(label)
    private fun focus(label: String) = node(label).performSemanticsAction(SemanticsActions.RequestFocus) { it() }
    private fun role(label: String, role: Role) = node(label).assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, role))
    private fun expanded(label: String, expanded: Boolean) = node(label).assert(
        SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, if (expanded) "Expanded" else "Collapsed"),
    )

    @Test fun rolesAndGroupedSelectionPreserveDefaultReselectSuppression() {
        show()
        role("Select", Role.Tab).assertIsSelected().performClick().performClick()
        role("Other", Role.Tab).assertIsSelected()
        role("Toggle", Role.Tab).assertIsNotSelected().performClick().assertIsSelected()
        node("Select").assertIsNotSelected()
        node("Other").assertIsSelected()
        node("Toggle").performClick().assertIsNotSelected()
        assertEquals(mapOf(1 to 0), state.selectedIndices)
        assertEquals(listOf("Toggle:1", "bar:0:1:1", "Toggle:1", "bar:0:1:1"), clicks)
        rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).assertCountEquals(2)
    }

    @Test fun menuHasNameButtonRoleAndExpandedStateAndCanDismiss() {
        show()
        role("Select menu", Role.Button)
        expanded("Select menu", false)
        node("Select menu").performClick()
        expanded("Select menu", true)
        rule.onNodeWithText("Popup action").assertIsDisplayed()
        assertEquals(listOf("menu:0"), clicks)
        rule.runOnIdle { state.dismissMenu() }
        expanded("Select menu", false)
        rule.onNodeWithText("Popup action").assertDoesNotExist()
        role("Menu", Role.Button)
        expanded("Menu", false)
        rule.onAllNodesWithContentDescription("Select", useUnmergedTree = true).assertCountEquals(1)
    }

    @Test fun disabledItemAndMenuRejectSemanticsPointerAndKeyboardActions() {
        show()
        listOf("Disabled", "Disabled menu").forEach { label ->
            node(label).assertIsNotEnabled().assert(SemanticsMatcher.keyNotDefined(SemanticsActions.RequestFocus))
            node(label).performSemanticsAction(SemanticsActions.OnClick) { it() }
            node(label).performTouchInput { click() }
            node(label).performKeyInput { pressKey(Key.Enter); pressKey(Key.Spacebar) }
        }
        assertTrue(clicks.isEmpty())
        assertEquals(mapOf(0 to 0, 1 to 0), state.selectedIndices)
        assertEquals(null, state.expandedMenuIndex)
    }

    private fun assertVisibleFocus(label: String) {
        focus("Other")
        val before = node(label).captureToImage().toPixelMap()
        focus(label)
        val after = node(label).assertIsFocused().captureToImage().toPixelMap()
        assertTrue((0 until before.width).any { x -> (0 until before.height).any { y -> before[x, y] != after[x, y] } }, "Focus must be visible on $label")
    }

    @Test fun keyboardFocusAndActivationDoNotDispatchHoverAndCommandsKeepSelection() {
        show(withMenu = false)
        // Focus remains visible even on a selected item.
        assertVisibleFocus("Select")
        node("Select").performKeyInput { pressKey(Key.Enter) }
        assertTrue(clicks.isEmpty())
        assertVisibleFocus("Toggle")
        node("Toggle").performKeyInput { pressKey(Key.Enter) }.assertIsSelected()
        node("Toggle").performKeyInput { pressKey(Key.Spacebar) }.assertIsNotSelected()
        assertVisibleFocus("Command")
        role("Command", Role.Button).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Selected))
        node("Command").performKeyInput { pressKey(Key.Enter); pressKey(Key.Spacebar) }
        assertEquals(mapOf(1 to 0), state.selectedIndices)
        assertVisibleFocus("Command menu")
        node("Command menu").performKeyInput { pressKey(Key.Enter); pressKey(Key.Spacebar) }
        expanded("Command menu", false)
        assertEquals(null, state.expandedMenuIndex)
        assertEquals(listOf("Toggle:1", "bar:0:1:1", "Toggle:1", "bar:0:1:1", "Command:3", "bar:1:1:3", "Command:3", "bar:1:1:3", "menu:3", "menu:3"), clicks)
        assertTrue(hovers.isEmpty())
        assertEquals(null, state.hoveredIndex)
        assertEquals(null, state.hoveredMenuIndex)
        focus("Select")
        node("Select").performKeyInput { pressKey(Key.Tab) }
        node("Select menu").assertIsFocused()
    }

    @Test fun keyboardMenuActivationExpandsExactlyOnce() {
        show()
        focus("Select menu")
        node("Select menu").performKeyInput { pressKey(Key.Enter) }
        expanded("Select menu", true)
        assertEquals(listOf("menu:0"), clicks)
        assertTrue(hovers.isEmpty())
    }
}
