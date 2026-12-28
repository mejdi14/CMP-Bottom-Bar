package org.mejdi14.tinyGlide.helper

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.data.TinyGlideItemPosition
import org.mejdi14.tinyGlide.data.TinyGlideState

internal fun handleHoverAction(
    onHover: Boolean,
    item: TinyGlideItem,
    itemIndex: Int,
    state: TinyGlideState,
    scope: CoroutineScope,
    isCurrent: () -> Boolean = { true },
    selectedItemAfterHover: () -> Pair<TinyGlideItem, Int>?,
) {
    val position = TinyGlideItemPosition(parentIndex = itemIndex)
    state.dispatchItemHover(item, onHover)
    if (onHover) {
        state.hoverExitJob = null
        state.updateHoveredItem(item, position)
        state.updateExpandedItem(item, itemIndex)
    } else {
        if (state.hoveredItem?.key == item.key && state.hoveredPosition == position) {
            state.updateHoveredItem(null, null)
        }
        if (state.hasHover || (state.expandedKey != null && state.expandedKey != item.key)) return
        state.scheduleHoverExit(scope, item, isCurrent, selectedItemAfterHover)
    }
}

internal fun TinyGlideState.scheduleHoverExit(
    scope: CoroutineScope,
    item: TinyGlideItem,
    isCurrent: () -> Boolean,
    selectedItemAfterHover: () -> Pair<TinyGlideItem, Int>? = {
        selectedItem?.let { selected -> selectedIndex?.let { selected to it } }
    },
) {
    hoverExitJob = scope.launch {
        delay(item.hoverCancelDurationMillis)
        if (isCurrent() && !hasHover && focusedItem == null) {
            val fallback = selectedItemAfterHover()
            updateExpandedItem(fallback?.first, fallback?.second)
        }
    }
}
