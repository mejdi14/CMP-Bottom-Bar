package org.mejdi14.tinyGlide.bottombar

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.data.TinyGlideState

/** One attachment owns the live input targets. Lazy and animated content may outlive them. */
internal class TinyGlideInput(
    private val state: TinyGlideState,
    private val visibility: BottomBarVisibilityState,
) {
    val isVisible: Boolean get() = visibility.isVisible
    var items: List<TinyGlideItem> = emptyList()
    val focusTargets = mutableMapOf<String, () -> Unit>()
    private var focusJob: Job? = null

    fun parent(key: String, index: Int): TinyGlideItem? {
        if (!visibility.isVisible || !state.isAttachedTo(this)) return null
        return items.getOrNull(index)?.takeIf { it.key == key && it.interaction.enabled }
    }

    fun activate(key: String, index: Int) {
        val item = parent(key, index) ?: return
        if (!item.interaction.shouldDispatchClick(state.selectedIndex, index)) return
        val nextIndex = item.interaction.nextSelectedIndex(state.selectedIndex, index)
        val nextItem = nextIndex?.let(items::getOrNull)
        item.onClick.onClick(item, index)
        state.actionListener?.onClick(item, index)
        state.updateSelection(nextItem, nextIndex)
        state.updateExpandedItem(nextItem, nextIndex)
    }

    /** Callbacks from a disposed menu cannot act on a later menu reusing its keys. */
    inner class Menu(private val parentKey: String) {
        private var active = true

        fun dispose() {
            active = false
            if (state.isAttachedTo(this@TinyGlideInput)) state.releaseMenu(parentKey)
        }

        fun currentParent(index: Int): TinyGlideItem? {
            if (!active || state.expandedKey != parentKey || state.expandedIndex != index) return null
            return parent(parentKey, index)
        }

        fun child(parentIndex: Int, key: String, index: Int): TinyGlideItem? =
            currentParent(parentIndex)?.subTinyGlideItems?.getOrNull(index)
                ?.takeIf { it.key == key && it.interaction.enabled }

        fun activate(parentIndex: Int, key: String, index: Int, close: Boolean) {
            val item = child(parentIndex, key, index) ?: return
            item.onClick.onClick(item, index)
            state.actionListener?.onSubItemClickListener(item, parentIndex to index)
            if (close && currentParent(parentIndex) != null) state.dismiss()
        }
    }

    fun cancelFocusMove() {
        focusJob?.cancel()
        focusJob = null
    }

    fun moveFocus(scope: CoroutineScope, key: String, index: Int, step: Int): Boolean {
        cancelFocusMove()
        if (parent(key, index) == null) return false
        val targetIndex = generateSequence(index + step) { it + step }
            .takeWhile { it in items.indices }
            .firstOrNull { items[it].interaction.enabled } ?: return false
        val targetKey = items[targetIndex].key
        fun stillCurrent() = parent(key, index) != null && parent(targetKey, targetIndex) != null &&
            state.focusedItem?.key == key && state.focusedPosition?.childIndex == null

        focusJob = scope.launch {
            if (!stillCurrent()) return@launch
            state.scrollTo(targetIndex)
            // The list, focus owner and mounted requesters can all change during scrolling.
            if (stillCurrent()) focusTargets[targetKey]?.invoke()
        }
        return true
    }
}
