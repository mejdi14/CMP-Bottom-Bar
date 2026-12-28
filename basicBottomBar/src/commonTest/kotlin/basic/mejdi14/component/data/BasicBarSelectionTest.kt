package basic.mejdi14.component.data

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull

class BasicBarSelectionTest {
    private fun BasicBarState.display(vararg keys: String?) {
        reconcile(selection, selection.resolve(keys.toList()), keys.isEmpty())
    }

    private fun <T : Any, S : Any> Saver<T, S>.roundTrip(value: T): T {
        val scope = SaverScope { it is String || it is Int }
        return requireNotNull(restore(requireNotNull(scope.save(value))))
    }

    @Test
    fun restoredKeyWinsOverIndexAndMissingKeyClearsSelection() {
        val state = BasicBarState(1)
        state.display("home", "search")
        val restored = BasicBarState.Saver.roundTrip(state)
        restored.display()
        assertNull(restored.selectedIndex)
        assertNull(restored.selectedKey)
        restored.display("search", "home")
        assertEquals(0, restored.selectedIndex)
        assertEquals("search", restored.selectedKey)
        restored.display("home")
        assertNull(restored.selectedIndex)
        restored.display("search", "home")
        assertNull(restored.selectedKey)
    }

    @Test
    fun externalRequestOverridesAnEarlierReconciliationEvenAtTheSameIndex() {
        val state = BasicBarState(initialSelectedKey = "second")
        state.display("first", "second")
        val previous = state.selection
        state.select(1)
        state.reconcile(previous, previous.resolve(listOf("second", "first")), false)
        state.display("second", "first")
        assertEquals("first", state.selectedKey)
        state.selectKey("second")
        state.display("second", "first")
        assertEquals(0, state.selectedIndex)
        state.selectKey(null)
        assertNull(BasicBarState.Saver.roundTrip(state).selectedIndex)
        assertFailsWith<IllegalArgumentException> { state.selectKey(" ") }
    }

    @Test
    fun indexOnlySelectionSurvivesLoadingAndRestoration() {
        val state = BasicBarState(1)
        state.display()
        val restored = BasicBarState.Saver.roundTrip(state)
        restored.display(null, null)
        assertEquals(1, restored.selectedIndex)
        assertNull(restored.selectedKey)
        restored.display(null)
        assertNull(restored.selectedIndex)
    }

    @Test
    fun onlyDockPositionSurvivesRestoration() {
        val dock = BasicBarDockState(BasicBarPosition.VerticalRight)
        dock.isDragging = true
        val restored = BasicBarDockState.PositionSaver.roundTrip(dock)
        assertEquals(BasicBarPosition.VerticalRight, restored.position)
        assertFalse(restored.isDragging)
    }
}
