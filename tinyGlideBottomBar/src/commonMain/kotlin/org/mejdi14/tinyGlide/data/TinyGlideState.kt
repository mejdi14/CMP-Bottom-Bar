package org.mejdi14.tinyGlide.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.Job
import org.mejdi14.core.bottombar.interaction.BottomBarSelectionMode
import org.mejdi14.tinyGlide.listeners.TinyGlideActionListener

/**
 * Selection and expansion follow unique, nonblank sibling keys across reorders.
 * Initial keys take precedence over indices on the first nonempty attachment.
 * Removing or disabling a loaded item clears selection and expansion for that item.
 * An enabled action-only parent can expand without acquiring selection.
 */
@Stable
class TinyGlideState(
    initialSelectedIndex: Int? = null,
    initialExpandedIndex: Int? = initialSelectedIndex,
    initialSelectedKey: String? = null,
    initialExpandedKey: String? = initialSelectedKey,
) {
    internal val selectedIndexState = mutableStateOf<Int?>(null)
    internal val expandedItemState = mutableStateOf<TinyGlideItem?>(null)
    internal var actionListener: TinyGlideActionListener? = null

    private val selectedItemState = mutableStateOf<TinyGlideItem?>(null)
    private val selectedKeyState = mutableStateOf<String?>(null)
    private val expandedIndexState = mutableStateOf<Int?>(null)
    private val expandedKeyState = mutableStateOf<String?>(null)
    private val hoveredItemState = mutableStateOf<TinyGlideItem?>(null)
    private val hoveredPositionState = mutableStateOf<TinyGlideItemPosition?>(null)
    private val focusedItemState = mutableStateOf<TinyGlideItem?>(null)
    private val focusedPositionState = mutableStateOf<TinyGlideItemPosition?>(null)
    private var pendingSelectedIndex = initialSelectedIndex
    private var pendingExpandedIndex = initialExpandedIndex
    private var pendingSelectedKey = initialSelectedKey
    private var pendingExpandedKey = initialExpandedKey
    private var items: List<TinyGlideItem> = emptyList()
    private var scrollHandler: suspend (Int) -> Unit = {}
    private var attachmentOwner: Any? = null
    private val activeItemHovers = mutableMapOf<Pair<String, String?>, TinyGlideItem>()

    private var hoveredGroupKey: String? = null

    internal val hasHover: Boolean
        get() = hoveredItem != null || hoveredGroupKey != null

    // Only one delayed hover/focus exit may outlive the current pointer event.
    internal var hoverExitJob: Job? = null
        set(value) {
            field?.cancel()
            field = value
        }

    /** The current item while attached; null when the bar content is disposed. */
    val selectedItem: TinyGlideItem?
        get() = selectedItemState.value

    val selectedIndex: Int?
        get() = selectedIndexState.value

    val selectedKey: String?
        get() = selectedKeyState.value

    /** The current item while attached; null when the bar content is disposed. */
    val expandedItem: TinyGlideItem?
        get() = expandedItemState.value

    val expandedIndex: Int?
        get() = expandedIndexState.value

    val expandedKey: String?
        get() = expandedKeyState.value

    val hoveredItem: TinyGlideItem?
        get() = hoveredItemState.value

    val hoveredPosition: TinyGlideItemPosition?
        get() = hoveredPositionState.value

    val focusedItem: TinyGlideItem?
        get() = focusedItemState.value

    val focusedPosition: TinyGlideItemPosition?
        get() = focusedPositionState.value

    val isExpanded: Boolean
        get() = expandedKeyState.value != null

    internal fun attach(
        items: List<TinyGlideItem>,
        owner: Any = this,
        actionListener: TinyGlideActionListener? = this.actionListener,
        scrollHandler: suspend (Int) -> Unit,
    ) {
        // Keep old positions tied to their original parents even when the caller
        // edits an observable or mutable list before the next attachment.
        val attachedItems = items.toList()
        validateKeys(attachedItems)
        if (attachmentOwner !== owner) {
            attachmentOwner?.let(::detach)
        }
        this.actionListener = actionListener
        val hovered = reconcileTransient(hoveredItem, hoveredPosition, attachedItems)
        val focused = reconcileTransient(focusedItem, focusedPosition, attachedItems)
        if (this.items != attachedItems) hoverExitJob = null
        reconcileItemHovers(attachedItems)
        attachmentOwner = owner
        this.scrollHandler = scrollHandler
        // Empty loading frames must not consume initial, restored or detached keys.
        if (this.items.isEmpty() && attachedItems.isEmpty()) return
        this.items = attachedItems
        // Reconciliation is silent for retained keys, like selection restoration below.
        // Only disappearance/disablement dispatches the matching exit callback.
        if (hovered == null) {
            updateHoveredItem(null, null)
        } else {
            hoveredItemState.value = hovered.first
            hoveredPositionState.value = hovered.second
        }
        if (focused == null) {
            updateFocusedItem(null, null)
        } else {
            focusedItemState.value = focused.first
            focusedPositionState.value = focused.second
        }

        val selectedIndex = resolveIndex(
            key = pendingSelectedKey ?: selectedKeyState.value,
            index = pendingSelectedIndex,
        )?.takeIf { attachedItems[it].interaction.selectionMode != BottomBarSelectionMode.NONE }
        val expandedIndex = resolveIndex(
            key = pendingExpandedKey ?: expandedKeyState.value,
            index = pendingExpandedIndex,
        )
        selectedIndexState.value = selectedIndex
        selectedItemState.value = selectedIndex?.let(attachedItems::getOrNull)
        selectedKeyState.value = selectedItemState.value?.key
        expandedIndexState.value = expandedIndex
        expandedItemState.value = expandedIndex?.let(attachedItems::getOrNull)
        expandedKeyState.value = expandedItemState.value?.key
        pendingSelectedIndex = null
        pendingExpandedIndex = null
        pendingSelectedKey = null
        pendingExpandedKey = null
    }

    internal fun isAttachedTo(owner: Any): Boolean = attachmentOwner === owner

    internal fun detach(owner: Any) {
        if (attachmentOwner !== owner) return
        clearInput()
        actionListener = null
        items = emptyList()
        scrollHandler = {}
        attachmentOwner = null
        // Keys and indices are durable; item objects belong to the disposed content.
        selectedItemState.value = null
        expandedItemState.value = null
    }

    internal fun clearInput() {
        hoveredGroupKey = null
        hoverExitJob = null
        val hoveredItems = activeItemHovers.values.toList()
        activeItemHovers.clear()
        hoveredItems.forEach { it.onHover.onHover(it, false) }
        updateHoveredItem(null, null)
        updateFocusedItem(null, null)
    }

    internal fun updateGroupHover(parent: TinyGlideItem, hovering: Boolean) {
        if (hovering) {
            hoverExitJob = null
            hoveredGroupKey = parent.key
        } else {
            if (hoveredGroupKey != parent.key) return
            hoveredGroupKey = null
        }
        dispatchItemHover(parent, hovering)
    }

    /** Release the old menu even if Compose retains it to draw the exit transition. */
    internal fun releaseMenu(key: String) {
        val groupHovered = hoveredGroupKey == key
        if (groupHovered) hoveredGroupKey = null
        activeItemHovers.keys.filter { it.first == key && (it.second != null || groupHovered) }
            .forEach { target ->
                val item = activeItemHovers.remove(target) ?: return@forEach
                item.onHover.onHover(item, false)
            }
        fun belongsToMenu(position: TinyGlideItemPosition?) =
            position?.childIndex != null && items.getOrNull(position.parentIndex)?.key == key
        if (belongsToMenu(hoveredPosition)) updateHoveredItem(null, null)
        if (belongsToMenu(focusedPosition)) updateFocusedItem(null, null)
    }

    internal fun dispatchItemHover(
        item: TinyGlideItem,
        hovering: Boolean,
        parentKey: String? = null,
    ) {
        val target = (parentKey ?: item.key) to parentKey?.let { item.key }
        if (hovering) {
            if (target in activeItemHovers) return
            activeItemHovers[target] = item
            item.onHover.onHover(item, true)
        } else {
            val previousItem = activeItemHovers.remove(target) ?: return
            previousItem.onHover.onHover(previousItem, false)
        }
    }

    private fun reconcileItemHovers(newItems: List<TinyGlideItem>) {
        activeItemHovers.toMap().forEach { (target, previousItem) ->
            val parent = newItems.firstOrNull { it.key == target.first && it.interaction.enabled }
            val currentItem = if (target.second == null) parent else {
                parent?.subTinyGlideItems?.firstOrNull {
                    it.key == target.second && it.interaction.enabled
                }
            }
            if (currentItem == null) {
                if (parent == null && hoveredGroupKey == target.first) hoveredGroupKey = null
                activeItemHovers.remove(target)
                previousItem.onHover.onHover(previousItem, false)
            } else {
                activeItemHovers[target] = currentItem
                if (previousItem.onHover != currentItem.onHover) {
                    previousItem.onHover.onHover(previousItem, false)
                    currentItem.onHover.onHover(currentItem, true)
                }
            }
        }
    }

    private fun reconcileTransient(
        item: TinyGlideItem?,
        position: TinyGlideItemPosition?,
        newItems: List<TinyGlideItem>,
    ): Pair<TinyGlideItem, TinyGlideItemPosition>? {
        if (item == null || position == null) return null
        val parentKey = items.getOrNull(position.parentIndex)?.key ?: return null
        val parentIndex = newItems.indexOfFirst { it.key == parentKey }
        val parent = newItems.getOrNull(parentIndex)?.takeIf { it.interaction.enabled }
            ?: return null
        if (position.childIndex == null) {
            return parent to TinyGlideItemPosition(parentIndex)
        }
        val childIndex = parent.subTinyGlideItems.indexOfFirst { it.key == item.key }
        val child = parent.subTinyGlideItems.getOrNull(childIndex)
            ?.takeIf { it.interaction.enabled } ?: return null
        return child to TinyGlideItemPosition(parentIndex, childIndex)
    }

    /** Selects and expands an enabled destination. For action-only parents use [expand]. */
    fun select(index: Int) {
        val item = items.getOrNull(index)?.takeIf { it.interaction.enabled } ?: return
        if (item.interaction.selectionMode == BottomBarSelectionMode.NONE) return
        updateSelection(item, index)
        updateExpandedItem(item, index)
    }

    /** Selects the enabled destination with this key in the attached list. */
    fun select(key: String) {
        findIndex(key)?.let(::select)
    }

    /** Clears both selection and expansion, including pending initial values. */
    fun deselect() {
        updateSelection(null, null)
        updateExpandedItem(null, null)
    }

    /** Expands an enabled parent without changing the selection. */
    fun expand(index: Int) {
        val item = items.getOrNull(index)?.takeIf { it.interaction.enabled } ?: return
        updateExpandedItem(item, index)
    }

    /** Expands the enabled parent with this key in the attached list. */
    fun expand(key: String) {
        findIndex(key)?.let(::expand)
    }

    /** Cancels pending expansion without changing selection. */
    fun collapse() {
        updateExpandedItem(null, null)
    }

    suspend fun scrollTo(index: Int) {
        if (index in items.indices) {
            scrollHandler(index)
        }
    }

    suspend fun scrollTo(key: String) {
        findIndex(key)?.let { scrollHandler(it) }
    }

    internal fun updateSelection(item: TinyGlideItem?, index: Int?) {
        pendingSelectedIndex = null
        pendingSelectedKey = null
        val previousItem = selectedItemState.value
        val previousIndex = selectedIndexState.value
        if (selectedKeyState.value == item?.key && previousIndex == index) return

        if (previousItem != null && previousIndex != null) {
            actionListener?.onDeselect(previousItem, previousIndex)
        }
        selectedItemState.value = item
        selectedIndexState.value = index
        selectedKeyState.value = item?.key
        if (item != null && index != null) {
            actionListener?.onSelect(item, index)
        }
    }

    internal fun updateExpandedItem(item: TinyGlideItem?, index: Int?) {
        pendingExpandedIndex = null
        pendingExpandedKey = null
        val previousItem = expandedItemState.value
        val previousIndex = expandedIndexState.value
        if (expandedKeyState.value == item?.key && previousIndex == index) return

        hoverExitJob = null
        if (previousItem != null && previousIndex != null) {
            releaseMenu(previousItem.key)
            actionListener?.onCollapse(previousItem, previousIndex)
        }
        expandedItemState.value = item
        expandedIndexState.value = index
        expandedKeyState.value = item?.key
        if (item != null && index != null) {
            actionListener?.onExpand(item, index)
        }
    }

    internal fun updateHoveredItem(item: TinyGlideItem?, position: TinyGlideItemPosition?) {
        val previousItem = hoveredItemState.value
        val previousPosition = hoveredPositionState.value
        if (previousItem?.key == item?.key && previousPosition == position) return

        if (previousItem != null && previousPosition != null) {
            actionListener?.onHoverExit(previousItem, previousPosition)
        }
        hoveredItemState.value = item
        hoveredPositionState.value = position
        if (item != null && position != null) {
            actionListener?.onHover(item, position)
        }
    }

    internal fun updateFocusedItem(item: TinyGlideItem?, position: TinyGlideItemPosition?) {
        val previousItem = focusedItemState.value
        val previousPosition = focusedPositionState.value
        if (previousItem?.key == item?.key && previousPosition == position) return

        if (previousItem != null && previousPosition != null) {
            actionListener?.onFocusExit(previousItem, previousPosition)
        }
        focusedItemState.value = item
        focusedPositionState.value = position
        if (item != null && position != null) {
            actionListener?.onFocus(item, position)
        }
    }

    /** Clears transient input, expansion and selection, then reports the previous selection. */
    fun dismiss() {
        hoverExitJob = null
        val dismissedItem = selectedItemState.value
        val dismissedIndex = selectedIndexState.value
        updateFocusedItem(null, null)
        updateHoveredItem(null, null)
        updateExpandedItem(null, null)
        updateSelection(null, null)
        actionListener?.onDismiss(dismissedItem, dismissedIndex)
    }

    private fun findIndex(key: String): Int? = items
        .indexOfFirst { it.key == key }
        .takeIf { it >= 0 }

    private fun resolveIndex(key: String?, index: Int?): Int? {
        val position = if (key != null) findIndex(key) else index
        return position?.takeIf { items.getOrNull(it)?.interaction?.enabled == true }
    }

    private fun validateKeys(items: List<TinyGlideItem>) {
        require(items.all { it.key.isNotBlank() }) { "Tiny Glide item keys cannot be blank" }
        require(items.map(TinyGlideItem::key).distinct().size == items.size) {
            "Tiny Glide item keys must be unique among siblings"
        }
        items.forEach { validateKeys(it.subTinyGlideItems) }
    }

    companion object {
        internal val Saver = listSaver<TinyGlideState, String>(
            save = {
                listOf(
                    (it.pendingSelectedKey ?: it.selectedKey).orEmpty(),
                    (it.pendingExpandedKey ?: it.expandedKey).orEmpty(),
                    it.pendingSelectedIndex?.toString().orEmpty(),
                    it.pendingExpandedIndex?.toString().orEmpty(),
                )
            },
            restore = {
                TinyGlideState(
                    // Earlier saves contain only the two keys.
                    initialSelectedIndex = it.getOrNull(2)?.toIntOrNull(),
                    initialExpandedIndex = it.getOrNull(3)?.toIntOrNull(),
                    initialSelectedKey = it[0].ifEmpty { null },
                    initialExpandedKey = it[1].ifEmpty { null },
                )
            },
        )
    }
}

/** Saves selection and expansion, including requests awaiting the first nonempty list. */
@Composable
fun rememberTinyGlideState(
    initialSelectedIndex: Int? = null,
    initialSelectedKey: String? = null,
): TinyGlideState = rememberSaveable(
    initialSelectedIndex,
    initialSelectedKey,
    saver = TinyGlideState.Saver,
) {
    TinyGlideState(
        initialSelectedIndex = initialSelectedIndex,
        initialExpandedIndex = initialSelectedIndex,
        initialSelectedKey = initialSelectedKey,
        initialExpandedKey = initialSelectedKey,
    )
}
