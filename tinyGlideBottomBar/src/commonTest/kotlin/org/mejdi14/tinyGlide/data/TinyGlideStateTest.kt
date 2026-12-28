package org.mejdi14.tinyGlide.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import androidx.compose.runtime.saveable.SaverScope
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.test.assertNull
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode
import org.mejdi14.core.bottombar.listener.BottomBarClickListener
import org.mejdi14.core.bottombar.listener.BottomBarHoverListener
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.tinyGlide.bottombar.TinyGlideInput
import org.mejdi14.tinyGlide.helper.handleHoverAction
import org.mejdi14.tinyGlide.listeners.TinyGlideActionListener

@OptIn(InternalResourceApi::class)
class TinyGlideStateTest {
    private val saverScope = SaverScope { true }

    private fun restored(state: TinyGlideState) = with(TinyGlideState.Saver) {
        checkNotNull(restore(checkNotNull(saverScope.save(state))))
    }

    @Test
    fun initialAndRestoredRequestsSurviveRepeatedEmptyAttachments() {
        val items = listOf(item("first"), item("second"))
        val state = TinyGlideState(initialSelectedIndex = 1, initialExpandedKey = "first")
        state.attach(emptyList()) {}
        val loaded = restored(state)
        loaded.attach(emptyList()) {}
        loaded.attach(items) {}
        assertEquals("second", loaded.selectedKey)
        assertEquals("first", loaded.expandedKey)

        val reloaded = restored(loaded)
        reloaded.attach(emptyList()) {}
        reloaded.attach(items.reversed()) {}
        assertEquals(0, reloaded.selectedIndex)
        assertEquals(1, reloaded.expandedIndex)
        reloaded.attach(emptyList()) {}
        reloaded.attach(items) {}
        assertNull(reloaded.selectedKey)
        assertNull(reloaded.expandedKey)
    }

    @Test
    fun explicitClearsOverridePendingKeysAndIndicesIncludingLegacySaves() {
        val items = listOf(item("first"))
        val state = TinyGlideState(initialSelectedIndex = 0, initialSelectedKey = "first")
        state.attach(emptyList()) {}
        state.deselect()
        val cleared = restored(state)
        cleared.attach(items) {}
        assertNull(cleared.selectedItem)
        assertNull(cleared.expandedItem)

        val legacy = checkNotNull(TinyGlideState.Saver.restore(listOf("first", "first")))
        legacy.collapse()
        legacy.attach(items) {}
        assertEquals("first", legacy.selectedKey)
        assertNull(legacy.expandedKey)
    }

    @Test
    fun dockRestoresOnlyTheCommittedEdge() {
        val dock = TinyGlideDockState()
        dock.dockTo(TinyGlideDockEdge.START)
        dock.isDragging = true
        val restored = with(tinyGlideDockSaver) {
            checkNotNull(restore(checkNotNull(saverScope.save(dock))))
        }
        assertEquals(TinyGlideDockEdge.START, restored.edge)
        assertEquals(false, restored.isDragging)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun suspendedNavigationRequiresTheSameLiveTargetAndAttachment() = runTest {
        val first = item("first")
        val last = item("last")
        val disabled = last.copy(interaction = last.interaction.copy(enabled = false))
        for (change in listOf("remove", "disable", "reorder", "detach", "hide", "unmount", "blur", "keep")) {
            val state = TinyGlideState()
            val visibility = BottomBarVisibilityState()
            val input = TinyGlideInput(state, visibility)
            val items = mutableListOf(first, disabled.copy(key = "middle"), last)
            input.items = items
            val scrolling = CompletableDeferred<Unit>()
            val resume = CompletableDeferred<Unit>()
            state.attach(items, input) { index ->
                assertEquals(2, index)
                scrolling.complete(Unit)
                resume.await()
            }
            state.updateFocusedItem(first, TinyGlideItemPosition(0))
            var requests = 0
            input.focusTargets[last.key] = { requests++ }
            assertTrue(input.moveFocus(this, first.key, 0, 1))
            scrolling.await()
            when (change) {
                "remove" -> items.clear()
                "disable" -> items[2] = disabled
                "reorder" -> items.reverse()
                "detach" -> state.detach(input)
                "hide" -> visibility.hide()
                "unmount" -> input.focusTargets.clear()
                "blur" -> state.updateFocusedItem(null, null)
            }
            resume.complete(Unit)
            advanceUntilIdle()
            assertEquals(if (change == "keep") 1 else 0, requests, change)
        }
    }

    @Test
    fun menuCommandsResolveCurrentCallbacksAndRejectStalePositions() {
        val clicks = mutableListOf<String>()
        val child = item("same").copy(onClick = BottomBarClickListener { _, _ -> clicks += "old" })
        val parent = item("parent").copy(subTinyGlideItems = listOf(child))
        val state = TinyGlideState(initialSelectedKey = parent.key)
        val visibility = BottomBarVisibilityState()
        val input = TinyGlideInput(state, visibility)
        fun attach(children: List<TinyGlideItem>) {
            input.items = listOf(parent.copy(subTinyGlideItems = children))
            state.attach(input.items, input) {}
        }
        attach(listOf(child))
        val menu = input.Menu(parent.key)
        val replacement = child.copy(onClick = BottomBarClickListener { _, index -> clicks += "new:$index" })
        attach(listOf(replacement))
        menu.activate(0, child.key, 0, close = false)
        attach(listOf(item("inserted"), replacement))
        menu.activate(0, child.key, 0, close = true)
        menu.activate(0, child.key, 1, close = false)
        attach(listOf(child.copy(interaction = child.interaction.copy(enabled = false))))
        menu.activate(0, child.key, 0, close = true)
        attach(emptyList())
        menu.activate(0, child.key, 0, close = true)
        attach(listOf(child))
        visibility.hide()
        menu.activate(0, child.key, 0, close = true)
        visibility.show()
        menu.dispose()
        menu.activate(0, child.key, 0, close = true)
        assertEquals(listOf("new:0", "new:1"), clicks)
        assertEquals(parent.key, state.expandedKey)
    }

    @Test
    fun switchingGroupsBalancesHoversAndClearsChildFocusOnce() {
        val events = mutableListOf<String>()
        val child = item("shared").copy(onHover = BottomBarHoverListener { _, over -> events += "child:$over" })
        val parent = item("parent").copy(
            subTinyGlideItems = listOf(child),
            onHover = BottomBarHoverListener { _, over -> events += "group:$over" },
        )
        val state = TinyGlideState(initialSelectedKey = parent.key)
        val input = TinyGlideInput(state, BottomBarVisibilityState())
        input.items = listOf(parent, parent.copy(key = "other"))
        state.attach(input.items, input) {}
        val menu = input.Menu(parent.key)
        state.updateGroupHover(parent, true)
        state.updateGroupHover(parent, true)
        state.dispatchItemHover(child, true, parent.key)
        state.updateHoveredItem(child, TinyGlideItemPosition(0, 0))
        state.updateFocusedItem(child, TinyGlideItemPosition(0, 0))
        state.expand("other")
        assertNull(menu.child(0, child.key, 0))
        menu.dispose()
        assertNull(state.focusedItem)
        assertNull(state.hoveredItem)
        assertEquals(listOf("group:true", "child:true", "group:false", "child:false"), events)
    }

    @Test
    fun defaultHoverScalesAre130Percent() {
        val item = item("default-scale")

        assertEquals(1.3f, item.animation.parentHoverScale)
        assertEquals(1.3f, item.animation.childHoverScale)
    }

    @Test
    fun restoredKeysNeverFallBackToAnotherSlotOrReactivateDisabledParents() {
        val target = item("target")
        val disabled = target.copy(interaction = target.interaction.copy(enabled = false))
        val events = mutableListOf<String>()
        for (replacement in listOf(item("other"), disabled)) {
            val state = restored(TinyGlideState(initialSelectedIndex = 0, initialSelectedKey = "target"))
            state.attach(emptyList()) {}
            state.attach(listOf(replacement), actionListener = listener(events)) {}
            assertNull(state.selectedKey)
            assertNull(state.expandedKey)
        }
        val state = TinyGlideState(initialSelectedIndex = 0)
        state.attach(listOf(target)) {}
        state.attach(listOf(disabled), actionListener = listener(events)) {}
        state.attach(listOf(target), actionListener = listener(events)) {}
        assertNull(state.selectedIndex)
        assertNull(state.expandedIndex)
        assertTrue(events.isEmpty())
    }

    @Test
    fun enabledActionCanExpandWithoutBeingSelected() {
        val target = item("target")
        val action = target.copy(interaction = target.interaction.copy(selectionMode = BottomBarSelectionMode.NONE))
        val state = TinyGlideState(initialSelectedKey = target.key)
        state.attach(listOf(target)) {}
        state.attach(listOf(action)) {}
        assertNull(state.selectedKey)
        assertEquals(action.key, state.expandedKey)
        state.collapse()
        state.select(0)
        assertNull(state.selectedKey)
        state.expand(action.key)
        assertEquals(action.key, state.expandedKey)
    }

    @Test
    fun selectionSurvivesReorderingByKey() {
        val first = item("first")
        val second = item("second")
        val state = TinyGlideState()

        state.attach(listOf(first, second)) {}
        state.select("second")
        state.attach(listOf(second.copy(), first.copy())) {}

        assertEquals("second", state.selectedKey)
        assertEquals(0, state.selectedIndex)
        assertEquals("second", state.expandedKey)
        assertEquals(0, state.expandedIndex)
    }

    @Test
    fun keyBasedInitialSelectionAndActionsResolveCurrentIndexes() {
        val state = TinyGlideState(initialSelectedKey = "third")
        val items = listOf(item("first"), item("second"), item("third"))

        state.attach(items) {}
        assertEquals(2, state.selectedIndex)

        state.expand("first")
        assertEquals("first", state.expandedKey)
        assertEquals(0, state.expandedIndex)

        state.deselect()
        assertNull(state.selectedKey)
        assertNull(state.expandedKey)
    }

    @Test
    fun disabledAndRemovedProgrammaticTargetsLeaveSelectionAndExpansionUntouched() {
        val events = mutableListOf<String>()
        val enabled = item("enabled")
        val disabled = item("disabled").let { it.copy(interaction = it.interaction.copy(enabled = false)) }
        val state = TinyGlideState(initialSelectedKey = enabled.key)
        state.attach(listOf(enabled, disabled), actionListener = listener(events)) {}
        state.select(1)
        state.expand(disabled.key)
        state.attach(listOf(enabled)) {}
        state.select(disabled.key)
        state.expand(1)
        assertSame(enabled, state.selectedItem)
        assertSame(enabled, state.expandedItem)
        assertTrue(events.isEmpty())
    }

    @Test
    fun duplicateSiblingKeysAreRejected() {
        val state = TinyGlideState()

        assertFailsWith<IllegalArgumentException> {
            state.attach(listOf(item("same"), item("same"))) {}
        }
    }

    @Test
    fun selectionAndDismissEventsHaveStableOrdering() {
        val events = mutableListOf<String>()
        val state = TinyGlideState()
        state.actionListener = listener(events)
        state.attach(listOf(item("first"), item("second"))) {}

        state.select("second")
        state.dismiss()

        assertEquals(
            listOf("select:1", "expand:1", "collapse:1", "deselect:1", "dismiss:1"),
            events,
        )
    }

    @Test
    fun hoverAndFocusStateExposeCurrentPositions() {
        val state = TinyGlideState()
        val parent = item("parent")
        val child = item("child")
        val parentPosition = TinyGlideItemPosition(parentIndex = 0)
        val childPosition = TinyGlideItemPosition(parentIndex = 0, childIndex = 0)
        state.attach(listOf(parent)) {}

        state.updateHoveredItem(parent, parentPosition)
        state.updateFocusedItem(child, childPosition)

        assertEquals("parent", state.hoveredItem?.key)
        assertEquals(parentPosition, state.hoveredPosition)
        assertEquals("child", state.focusedItem?.key)
        assertEquals(childPosition, state.focusedPosition)
    }

    @Test
    fun collapseKeepsTheParentSelected() {
        val state = TinyGlideState()
        state.attach(listOf(item("first"))) {}

        state.select(0)
        state.collapse()

        assertEquals("first", state.selectedKey)
        assertNull(state.expandedKey)
    }

    @Test
    fun detachReleasesContentAndRestoresDurableKeysWithoutSelectionEvents() = runTest {
        val owner = Any()
        val events = mutableListOf<String>()
        val state = TinyGlideState(initialSelectedKey = "second", initialExpandedKey = "first")
        var scrolls = 0
        state.attach(listOf(item("first"), item("second")), owner) { scrolls++ }
        state.actionListener = listener(events)
        state.updateHoveredItem(state.expandedItem, TinyGlideItemPosition(0))
        state.updateFocusedItem(state.selectedItem, TinyGlideItemPosition(1))

        state.detach(owner)
        state.scrollTo(0)
        state.scrollTo("first")
        assertEquals(0, scrolls)
        assertNull(state.actionListener)
        assertNull(state.selectedItem)
        assertEquals(1, state.selectedIndex)
        assertNull(state.expandedItem)
        assertEquals(0, state.expandedIndex)
        assertNull(state.hoveredItem)
        assertNull(state.hoveredPosition)
        assertNull(state.focusedItem)
        assertNull(state.focusedPosition)
        assertEquals("second", state.selectedKey)
        assertEquals("first", state.expandedKey)
        assertTrue(state.isExpanded)

        state.attach(listOf(item("second"), item("first")), Any()) { scrolls++ }
        assertEquals(0, state.selectedIndex)
        assertEquals(1, state.expandedIndex)
        assertTrue(state.isExpanded)
        assertEquals(listOf("hover:0:null", "focus:1:null", "hoverExit:0:null", "focusExit:1:null"), events)
        state.scrollTo("first")
        assertEquals(1, scrolls)
    }

    @Test
    fun staleOwnerCannotDetachTheCurrentAttachment() = runTest {
        val firstOwner = Any()
        val secondOwner = Any()
        val state = TinyGlideState(initialSelectedKey = "first")
        var scrolls = 0
        state.attach(listOf(item("first")), firstOwner) {}
        state.attach(listOf(item("first")), secondOwner) { scrolls++ }
        val currentListener = listener(mutableListOf())
        state.actionListener = currentListener

        state.detach(firstOwner)
        state.scrollTo(0)
        assertSame(currentListener, state.actionListener)
        assertEquals("first", state.selectedItem?.key)
        assertEquals(1, scrolls)
    }

    @Test
    fun parentAndChildPositionsReconcileByScopedKeysWithoutNewEntryEvents() {
        val child = item("shared-child")
        val parent = item("parent").copy(subTinyGlideItems = listOf(item("sibling"), child))
        val other = item("other").copy(subTinyGlideItems = listOf(item("shared-child")))
        val state = TinyGlideState(initialSelectedKey = "parent")
        val events = mutableListOf<String>()
        state.attach(listOf(other, parent)) {}
        state.actionListener = listener(events)
        state.updateHoveredItem(parent, TinyGlideItemPosition(1))
        state.updateFocusedItem(child, TinyGlideItemPosition(1, 1))
        events.clear()
        val replacementChild = child.copy(size = child.size * 2)
        val replacementParent = parent.copy(subTinyGlideItems = listOf(replacementChild, item("sibling")))

        state.attach(listOf(replacementParent, other)) {}

        assertSame(replacementParent, state.hoveredItem)
        assertSame(replacementChild, state.focusedItem)
        assertSame(replacementParent, state.selectedItem)
        assertSame(replacementParent, state.expandedItem)
        assertEquals(TinyGlideItemPosition(0), state.hoveredPosition)
        assertEquals(TinyGlideItemPosition(0, 0), state.focusedPosition)
        assertEquals(emptyList(), events)
    }

    @Test
    fun replacingObjectsAtUnchangedPositionsRefreshesTransientItems() {
        val child = item("child")
        val parent = item("parent").copy(subTinyGlideItems = listOf(child))
        val state = TinyGlideState()
        state.attach(listOf(parent)) {}
        state.updateHoveredItem(child, TinyGlideItemPosition(0, 0))
        state.updateFocusedItem(parent, TinyGlideItemPosition(0))
        val newChild = child.copy(size = child.size * 2)
        val newParent = parent.copy(subTinyGlideItems = listOf(newChild))

        state.attach(listOf(newParent)) {}

        assertSame(newChild, state.hoveredItem)
        assertSame(newParent, state.focusedItem)
    }

    @Test
    fun removedChildDoesNotMoveToAnIdenticallyKeyedChildOfAnotherParent() {
        val child = item("child")
        val parent = item("parent").copy(subTinyGlideItems = listOf(child))
        val other = item("other").copy(subTinyGlideItems = listOf(item("child")))
        val state = TinyGlideState()
        val events = mutableListOf<String>()
        state.attach(listOf(parent, other)) {}
        state.actionListener = listener(events)
        state.updateHoveredItem(child, TinyGlideItemPosition(0, 0))
        state.updateFocusedItem(child, TinyGlideItemPosition(0, 0))
        events.clear()

        state.attach(listOf(other, parent.copy(subTinyGlideItems = emptyList()))) {}
        state.attach(listOf(other)) {}

        assertNull(state.hoveredItem)
        assertNull(state.focusedItem)
        assertEquals(listOf("hoverExit:0:0", "focusExit:0:0"), events)
    }

    @Test
    fun removingParentClearsParentAndChildTransientsAndDurableKeys() {
        val child = item("child")
        val parent = item("parent").copy(subTinyGlideItems = listOf(child))
        val state = TinyGlideState(initialSelectedKey = "parent")
        state.attach(listOf(parent, item("other"))) {}
        state.updateHoveredItem(parent, TinyGlideItemPosition(0))
        state.updateFocusedItem(child, TinyGlideItemPosition(0, 0))

        state.attach(listOf(item("other"))) {}

        assertNull(state.hoveredItem)
        assertNull(state.focusedItem)
        assertNull(state.selectedKey)
        assertNull(state.expandedKey)
    }

    @Test
    fun disablingChildOrItsParentClearsTransientState() {
        val child = item("child")
        val parent = item("parent").copy(subTinyGlideItems = listOf(child))
        val state = TinyGlideState()
        state.attach(listOf(parent)) {}
        state.updateHoveredItem(child, TinyGlideItemPosition(0, 0))
        state.updateFocusedItem(parent, TinyGlideItemPosition(0))

        state.attach(listOf(parent.copy(subTinyGlideItems = listOf(
            child.copy(interaction = child.interaction.copy(enabled = false)),
        )))) {}
        assertNull(state.hoveredItem)
        assertEquals("parent", state.focusedItem?.key)

        state.updateHoveredItem(child, TinyGlideItemPosition(0, 0))
        state.attach(listOf(parent.copy(interaction = parent.interaction.copy(enabled = false)))) {}
        assertNull(state.hoveredItem)
        assertNull(state.focusedItem)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun detachCancelsPendingHoverFallbackAndReattachKeepsExpansion() = runTest {
        val state = TinyGlideState(initialSelectedKey = "selected")
        val owner = Any()
        val hovered = item("hovered")
        val items = listOf(item("selected"), hovered)
        state.attach(items, owner) {}
        state.expand("hovered")
        var callbacks = 0
        handleHoverAction(false, hovered, 1, state, this) {
            callbacks++
            state.selectedItem?.let { it to 0 }
        }
        val job = state.hoverExitJob!!

        state.detach(owner)
        state.attach(items, Any()) {}
        advanceUntilIdle()

        assertTrue(job.isCancelled)
        assertNull(state.hoverExitJob)
        assertEquals(0, callbacks)
        assertEquals("hovered", state.expandedKey)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun replacingItemsCancelsPendingHoverFallback() = runTest {
        val state = TinyGlideState()
        val hovered = item("hovered")
        state.attach(listOf(hovered)) {}
        var callbacks = 0
        handleHoverAction(false, hovered, 0, state, this) {
            callbacks++
            null
        }
        val job = state.hoverExitJob!!

        state.attach(emptyList()) {}
        advanceUntilIdle()

        assertTrue(job.isCancelled)
        assertEquals(0, callbacks)
    }

    @Test
    fun detachBalancesItemHoverCallbacksWithoutDuplicatingOrdinaryExit() = runTest {
        val events = mutableListOf<Boolean>()
        val hovered = item("hovered").copy(onHover = BottomBarHoverListener { _, hovering ->
            events += hovering
        })
        val state = TinyGlideState()
        val owner = Any()
        state.attach(listOf(hovered), owner) {}
        handleHoverAction(true, hovered, 0, state, this) { null }
        state.detach(owner)
        assertEquals(listOf(true, false), events)

        state.attach(listOf(hovered), owner) {}
        handleHoverAction(true, hovered, 0, state, this) { null }
        handleHoverAction(false, hovered, 0, state, this) { null }
        state.detach(owner)
        assertEquals(listOf(true, false, true, false), events)
    }

    @Test
    fun removalAndDisablementBalanceScopedChildAndGroupHoverCallbacks() {
        val events = mutableListOf<String>()
        val child = item("child").copy(onHover = BottomBarHoverListener { _, hovering ->
            events += "child:$hovering"
        })
        val parent = item("parent").copy(
            subTinyGlideItems = listOf(child),
            onHover = BottomBarHoverListener { _, hovering -> events += "parent:$hovering" },
        )
        val other = item("other").copy(subTinyGlideItems = listOf(item("child")))
        val state = TinyGlideState()
        state.attach(listOf(parent, other)) {}
        // A children container and its child can both be hovered at disposal.
        state.dispatchItemHover(parent, true)
        state.dispatchItemHover(child, true, parentKey = parent.key)
        state.attach(listOf(other)) {}
        // Pointer exits delivered after removal must not repeat the cleanup callbacks.
        state.dispatchItemHover(parent, false)
        state.dispatchItemHover(child, false, parentKey = parent.key)
        state.detach(state)
        assertEquals(listOf("parent:true", "child:true", "parent:false", "child:false"), events)

        events.clear()
        state.attach(listOf(parent)) {}
        state.dispatchItemHover(child, true, parentKey = parent.key)
        state.attach(listOf(parent.copy(subTinyGlideItems = listOf(
            child.copy(interaction = child.interaction.copy(enabled = false)),
        )))) {}
        state.detach(state)
        assertEquals(listOf("child:true", "child:false"), events)
    }

    @Test
    fun replacingHoveredItemCallbackReleasesTheOldCallbackAndBalancesTheNewOne() {
        val events = mutableListOf<String>()
        val original = item("parent").copy(onHover = BottomBarHoverListener { _, hovering ->
            events += "old:$hovering"
        })
        val replacement = original.copy(onHover = BottomBarHoverListener { _, hovering ->
            events += "new:$hovering"
        })
        val state = TinyGlideState()
        state.attach(listOf(original)) {}
        state.dispatchItemHover(original, true)

        state.attach(listOf(replacement)) {}
        state.attach(listOf(replacement)) {}
        state.detach(state)

        assertEquals(listOf("old:true", "old:false", "new:true", "new:false"), events)
    }

    @Test
    fun inPlaceInsertionKeepsParentAndChildTransientIdentities() {
        assertTransientStateAfterInPlaceMutation(expectedParentIndex = 2) {
            it.add(0, item("inserted"))
        }
    }

    @Test
    fun inPlaceReorderKeepsParentAndChildTransientIdentities() {
        assertTransientStateAfterInPlaceMutation(expectedParentIndex = 0) {
            it.add(0, it.removeAt(1))
        }
    }

    @Test
    fun inPlaceRemovalBeforeTrackedParentKeepsParentAndChildTransientIdentities() {
        assertTransientStateAfterInPlaceMutation(expectedParentIndex = 0) {
            it.removeAt(0)
        }
    }

    @Test
    fun inPlaceRemovalOfTrackedParentClearsParentAndChildTransients() {
        assertTransientStateAfterInPlaceMutation(expectedParentIndex = null) {
            it.removeAt(1)
        }
    }

    private fun assertTransientStateAfterInPlaceMutation(
        expectedParentIndex: Int?,
        mutate: (MutableList<TinyGlideItem>) -> Unit,
    ) {
        // Exercise hover and focus on both parent and child; other parents deliberately
        // reuse the child key so a stale index cannot silently bind to another group.
        for (hoverChild in listOf(false, true)) {
            val child = item("shared-child")
            val parent = item("parent").copy(subTinyGlideItems = listOf(child))
            val items = mutableListOf(
                item("before").copy(subTinyGlideItems = listOf(item("shared-child"))),
                parent,
                item("after").copy(subTinyGlideItems = listOf(item("shared-child"))),
            )
            val state = TinyGlideState(initialSelectedKey = parent.key)
            val events = mutableListOf<String>()
            state.attach(items, actionListener = listener(events)) {}
            val hovered = if (hoverChild) child else parent
            val focused = if (hoverChild) parent else child
            val hoveredChildIndex = if (hoverChild) 0 else null
            val focusedChildIndex = if (hoverChild) null else 0
            state.updateHoveredItem(hovered, TinyGlideItemPosition(1, hoveredChildIndex))
            state.updateFocusedItem(focused, TinyGlideItemPosition(1, focusedChildIndex))
            events.clear()

            mutate(items)
            state.attach(items) {}

            if (expectedParentIndex == null) {
                assertNull(state.hoveredItem)
                assertNull(state.hoveredPosition)
                assertNull(state.focusedItem)
                assertNull(state.focusedPosition)
                assertNull(state.selectedKey)
                assertNull(state.selectedIndex)
                assertNull(state.expandedKey)
                assertNull(state.expandedIndex)
                assertEquals(
                    listOf("hoverExit:1:$hoveredChildIndex", "focusExit:1:$focusedChildIndex"),
                    events,
                )
            } else {
                assertSame(hovered, state.hoveredItem)
                assertSame(focused, state.focusedItem)
                assertEquals(TinyGlideItemPosition(expectedParentIndex, hoveredChildIndex), state.hoveredPosition)
                assertEquals(TinyGlideItemPosition(expectedParentIndex, focusedChildIndex), state.focusedPosition)
                assertSame(parent, state.selectedItem)
                assertSame(parent, state.expandedItem)
                assertEquals(parent.key, state.selectedKey)
                assertEquals(parent.key, state.expandedKey)
                assertEquals(expectedParentIndex, state.selectedIndex)
                assertEquals(expectedParentIndex, state.expandedIndex)
                assertEquals(emptyList(), events)
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun inPlaceMutationCancelsPendingHoverFallback() = runTest {
        val state = TinyGlideState()
        val hovered = item("hovered")
        val items = mutableListOf(hovered)
        state.attach(items) {}
        var callbacks = 0
        handleHoverAction(false, hovered, 0, state, this) {
            callbacks++
            null
        }
        val job = state.hoverExitJob!!

        items.add(0, item("inserted"))
        state.attach(items) {}
        advanceUntilIdle()

        assertTrue(job.isCancelled)
        assertEquals(0, callbacks)
    }

    private fun item(key: String): TinyGlideItem = TinyGlideItem(
        key = key,
        icon = BottomBarIcon(
            resource = DrawableResource("resource-$key", emptySet()),
            contentDescription = key,
        ),
    )

    private fun listener(events: MutableList<String>): TinyGlideActionListener =
        object : TinyGlideActionListener {
            override fun onClick(item: TinyGlideItem, index: Int?) = Unit

            override fun onSubItemClickListener(
                item: TinyGlideItem,
                index: Pair<Int, Int>,
            ) = Unit

            override fun onHover(item: TinyGlideItem, position: TinyGlideItemPosition) {
                events += "hover:${position.parentIndex}:${position.childIndex}"
            }

            override fun onHoverExit(item: TinyGlideItem, position: TinyGlideItemPosition) {
                events += "hoverExit:${position.parentIndex}:${position.childIndex}"
            }

            override fun onFocus(item: TinyGlideItem, position: TinyGlideItemPosition) {
                events += "focus:${position.parentIndex}:${position.childIndex}"
            }

            override fun onFocusExit(item: TinyGlideItem, position: TinyGlideItemPosition) {
                events += "focusExit:${position.parentIndex}:${position.childIndex}"
            }

            override fun onSelect(item: TinyGlideItem, index: Int) {
                events += "select:$index"
            }

            override fun onDeselect(item: TinyGlideItem, index: Int) {
                events += "deselect:$index"
            }

            override fun onExpand(item: TinyGlideItem, index: Int) {
                events += "expand:$index"
            }

            override fun onCollapse(item: TinyGlideItem, index: Int) {
                events += "collapse:$index"
            }

            override fun onDismiss(selectedItem: TinyGlideItem?, selectedIndex: Int?) {
                events += "dismiss:$selectedIndex"
            }
        }
}
