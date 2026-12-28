package basic.mejdi14.component.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

/** A key takes precedence over the last known index, including after restoration. */
internal data class BasicSelection(val index: Int?, val key: String?) {
    init {
        require(index == null || index >= 0) { "index cannot be negative" }
        require(key == null || key.isNotBlank()) { "key cannot be blank" }
    }

    fun resolve(keys: List<String?>, canSelect: (Int) -> Boolean = { true }): BasicSelection {
        val position = if (key == null) index else keys.indexOf(key)
        return if (position != null && position in keys.indices && canSelect(position)) {
            BasicSelection(position, keys[position])
        } else {
            BasicSelection(null, null)
        }
    }
}

/**
 * Selection for one Basic bar. [initialSelectedKey] takes precedence over [initialSelectedIndex].
 * A keyed selection follows the item through reordering. An unkeyed selection follows its slot.
 * An empty list suspends selection until items return. A missing key or out-of-range index in
 * a nonempty list clears it, as does a disabled or action-only destination.
 * These changes and programmatic selection never dispatch clicks.
 */
@Stable
class BasicBarState private constructor(initial: BasicSelection) {
    constructor(initialSelectedIndex: Int? = 0, initialSelectedKey: String? = null) : this(
        BasicSelection(initialSelectedIndex.takeIf { initialSelectedKey == null }, initialSelectedKey),
    )

    internal var selection by mutableStateOf(initial)
        private set
    private var empty by mutableStateOf(false)

    /** Current main-item index, or null while empty, deselected or resolving a key. */
    val selectedIndex: Int? get() = if (empty) null else selection.index

    /** Current main-item key, or null for an unkeyed item or no visible selection. */
    val selectedKey: String? get() = if (empty) null else selection.key

    /** Select a slot in the next displayed list, even if a different key held that slot. */
    fun select(index: Int?) {
        selection = BasicSelection(index, null)
    }

    /** Select a nonblank item key, or clear selection with null. */
    fun selectKey(key: String?) {
        selection = BasicSelection(null, key)
    }

    internal fun reconcile(expected: BasicSelection, resolved: BasicSelection, isEmpty: Boolean) {
        // An external request can arrive between composition and its SideEffect.
        if (selection != expected) return
        empty = isEmpty
        if (!isEmpty) selection = resolved
    }

    internal fun selectItem(index: Int?, key: String?) {
        selection = BasicSelection(index, key)
    }

    companion object {
        internal val Saver = listSaver<BasicBarState, Any?>(
            save = { listOf(it.selection.index, it.selection.key) },
            restore = { BasicBarState(BasicSelection(it[0] as Int?, it[1] as String?)) },
        )
    }
}

/** Remember selection across recreation using only its index and optional string key. */
@Composable
fun rememberBasicBarState(
    initialSelectedIndex: Int? = 0,
    initialSelectedKey: String? = null,
): BasicBarState = rememberSaveable(saver = BasicBarState.Saver) {
    BasicBarState(initialSelectedIndex, initialSelectedKey)
}
