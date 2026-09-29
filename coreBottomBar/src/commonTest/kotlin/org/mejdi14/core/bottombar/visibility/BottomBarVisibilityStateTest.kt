package org.mejdi14.core.bottombar.visibility

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BottomBarVisibilityStateTest {
    @Test
    fun stateCanShowHideAndToggle() {
        val state = BottomBarVisibilityState()

        state.hide()
        assertFalse(state.isVisible)

        state.show()
        assertTrue(state.isVisible)

        state.toggle()
        assertFalse(state.isVisible)
    }
}
