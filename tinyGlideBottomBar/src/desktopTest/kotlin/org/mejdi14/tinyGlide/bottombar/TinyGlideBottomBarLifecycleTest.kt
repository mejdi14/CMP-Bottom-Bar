package org.mejdi14.tinyGlide.bottombar

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.junit.Rule
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.listener.BottomBarHoverListener
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.data.TinyGlideItemPosition
import org.mejdi14.tinyGlide.data.TinyGlideState
import org.mejdi14.tinyGlide.listeners.TinyGlideActionListener
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(InternalResourceApi::class)
class TinyGlideBottomBarLifecycleTest {
    @get:Rule
    val rule = createComposeRule()

    private var composed by mutableStateOf(true)
    private var state by mutableStateOf(TinyGlideState(initialSelectedKey = "first"))
    private val visibility = BottomBarVisibilityState()
    private val events = mutableListOf<String>()
    private val itemHovers = mutableListOf<Pair<String, Boolean>>()
    private var listener by mutableStateOf(listener("original"))
    private val items = mutableStateListOf(item("first"), item("second"))

    private fun showBar() {
        rule.setContent {
            if (composed) {
                TinyGlideBottomBar(
                    bottomBarItems = items,
                    parentModifier = Modifier.size(600.dp, 400.dp),
                    tinyGlideActionListener = listener,
                    state = state,
                    visibilityState = visibility,
                    visibilityConfig = BottomBarVisibilityConfig(
                        animation = BottomBarVisibilityAnimation.NONE,
                    ),
                    parentContent = { _, _, _ -> },
                    childContent = { _, _, _ -> },
                )
            }
        }
        rule.waitForIdle()
    }

    private fun focusSecondParent() {
        rule.onNodeWithContentDescription("second")
            .performSemanticsAction(SemanticsActions.RequestFocus) { it() }
        rule.runOnIdle {
            assertEquals("second", state.focusedItem?.key)
            state.dispatchItemHover(items[1], true)
            state.updateHoveredItem(items[1], TinyGlideItemPosition(1))
            assertEquals("first", state.selectedKey)
            assertEquals("second", state.expandedKey)
        }
    }

    private fun assertDetached(detached: TinyGlideState = state) {
        assertNull(detached.actionListener)
        assertNull(detached.selectedItem)
        assertNull(detached.expandedItem)
        assertNull(detached.hoveredItem)
        assertNull(detached.focusedItem)
        assertNull(detached.hoverExitJob)
        assertEquals(listOf("second" to true, "second" to false), itemHovers)
        assertEquals("first", detached.selectedKey)
        assertEquals("second", detached.expandedKey)
        assertEquals(0, detached.selectedIndex)
        assertEquals(1, detached.expandedIndex)
        assertTrue(detached.isExpanded)
        runBlocking {
            detached.scrollTo(0)
            detached.scrollTo("second")
        }
    }

    @Test
    fun removingAndReaddingPublicEntryReleasesAndRestoresState() {
        showBar()
        focusSecondParent()

        rule.runOnIdle { composed = false }
        rule.runOnIdle { assertDetached() }
        rule.runOnIdle { composed = true }
        rule.runOnIdle {
            assertEquals("first", state.selectedItem?.key)
            assertEquals("second", state.expandedItem?.key)
            assertNull(state.hoveredItem)
            assertNull(state.focusedItem)
            assertEquals(listOf("original:focus", "original:hoverExit", "original:focusExit").sorted(), events.sorted())
        }
    }

    @Test
    fun hideAndShowDisposesTransientContentAndRestoresKeys() {
        showBar()
        focusSecondParent()

        rule.runOnIdle { visibility.hide() }
        rule.waitForIdle()
        rule.runOnIdle { assertDetached() }
        rule.onNodeWithContentDescription("second").assertDoesNotExist()
        rule.runOnIdle { visibility.show() }
        rule.runOnIdle {
            assertEquals("first", state.selectedItem?.key)
            assertEquals("second", state.expandedItem?.key)
            assertNull(state.hoveredItem)
            assertNull(state.focusedItem)
        }
    }

    @Test
    fun replacingStateDetachesTheOldInstance() {
        showBar()
        focusSecondParent()
        val previousState = state

        rule.runOnIdle { state = TinyGlideState(initialSelectedKey = "second") }
        rule.runOnIdle {
            assertDetached(previousState)
            assertSame(listener, state.actionListener)
            assertEquals("second", state.selectedItem?.key)
        }
    }

    @Test
    fun listenerReplacementKeepsAttachmentAndUsesTheNewListener() {
        showBar()
        focusSecondParent()

        rule.runOnIdle { listener = listener("replacement") }
        rule.runOnIdle {
            assertEquals("second", state.focusedItem?.key)
            assertEquals("second", state.hoveredItem?.key)
            state.select("second")
        }
        assertEquals(listOf("original:focus", "replacement:select"), events)
        rule.runOnIdle { composed = false }
        rule.runOnIdle {
            assertEquals(listOf("replacement:hoverExit", "replacement:focusExit").sorted(), events.drop(2).sorted())
        }
    }

    @Test
    fun observableListEditsReconcileParentAndChildStateThroughPublicEntry() {
        val child = item("child")
        val parent = items[1].copy(subTinyGlideItems = listOf(child))
        items[1] = parent
        showBar()
        rule.runOnIdle { state.expand(parent.key) }
        rule.onNodeWithContentDescription("child")
            .performSemanticsAction(SemanticsActions.RequestFocus) { it() }
        rule.runOnIdle {
            assertSame(child, state.focusedItem)
            state.updateHoveredItem(parent, TinyGlideItemPosition(1))
        }

        fun assertRetainedAt(index: Int) {
            assertSame(parent, state.hoveredItem)
            assertSame(child, state.focusedItem)
            assertEquals(TinyGlideItemPosition(index), state.hoveredPosition)
            assertEquals(TinyGlideItemPosition(index, 0), state.focusedPosition)
            assertEquals("first", state.selectedKey)
            assertEquals(items.indexOfFirst { it.key == "first" }, state.selectedIndex)
            assertEquals(parent.key, state.expandedKey)
            assertEquals(index, state.expandedIndex)
        }

        rule.runOnIdle { items.add(0, item("inserted")) }
        rule.runOnIdle { assertRetainedAt(2) }
        rule.runOnIdle { items.add(0, items.removeAt(2)) }
        rule.runOnIdle { assertRetainedAt(0) }
        rule.runOnIdle { items.removeAt(0) }
        rule.runOnIdle {
            assertNull(state.hoveredItem)
            assertNull(state.hoveredPosition)
            assertNull(state.focusedItem)
            assertNull(state.focusedPosition)
            assertEquals("first", state.selectedKey)
            assertEquals(1, state.selectedIndex)
            assertNull(state.expandedKey)
            assertNull(state.expandedIndex)
            assertEquals(listOf("original:focus", "original:hoverExit", "original:focusExit").sorted(), events.sorted())
        }
    }

    private fun item(key: String) = TinyGlideItem(
        key = key,
        icon = BottomBarIcon(resource = DrawableResource("resource-$key", emptySet()), contentDescription = key),
        onHover = BottomBarHoverListener { _, hovering -> itemHovers += key to hovering },
    )

    private fun listener(name: String) = object : TinyGlideActionListener {
        override fun onClick(item: TinyGlideItem, index: Int?) = Unit
        override fun onSubItemClickListener(item: TinyGlideItem, index: Pair<Int, Int>) = Unit
        override fun onSelect(item: TinyGlideItem, index: Int) { events += "$name:select" }
        override fun onFocus(item: TinyGlideItem, position: TinyGlideItemPosition) { events += "$name:focus" }
        override fun onHoverExit(item: TinyGlideItem, position: TinyGlideItemPosition) { events += "$name:hoverExit" }
        override fun onFocusExit(item: TinyGlideItem, position: TinyGlideItemPosition) { events += "$name:focusExit" }
    }
}
