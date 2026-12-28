package org.mejdi14.core.bottombar.visibility

import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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

    @Test
    fun saverRestoresTheLastRequestInAnIndependentState() {
        val scope = SaverScope { it is Boolean }
        val state = BottomBarVisibilityState()
        state.hide()
        val saved = with(bottomBarVisibilitySaver) { scope.save(state) }
        state.show()
        val restored = requireNotNull(bottomBarVisibilitySaver.restore(requireNotNull(saved)))
        assertFalse(restored.isVisible)
        restored.toggle()
        assertTrue(restored.isVisible)
        assertEquals(true, with(bottomBarVisibilitySaver) { scope.save(restored) })
    }

    @Test
    fun visibilityMotionRequiresFiniteScaleAndSlideDistance() {
        for (invalid in listOf(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, -1f)) {
            assertFailsWith<IllegalArgumentException> { BottomBarVisibilityConfig(slideDistanceFraction = invalid) }
            assertFailsWith<IllegalArgumentException> { BottomBarVisibilityConfig(initialScale = invalid) }
        }
        assertFailsWith<IllegalArgumentException> { BottomBarVisibilityConfig(initialScale = 0f) }
        assertFailsWith<IllegalArgumentException> { BottomBarVisibilityConfig(durationMillis = -1) }
        assertEquals(0f, BottomBarVisibilityConfig(durationMillis = 0, slideDistanceFraction = 0f).slideDistanceFraction)
    }

    @Test
    fun onlyHorizontalDirectionsReverseInRtl() {
        for (direction in BottomBarVisibilityDirection.entries) {
            assertEquals(direction, direction.resolve(LayoutDirection.Ltr))
            val expected = when (direction) {
                BottomBarVisibilityDirection.START -> BottomBarVisibilityDirection.END
                BottomBarVisibilityDirection.END -> BottomBarVisibilityDirection.START
                else -> direction
            }
            assertEquals(expected, direction.resolve(LayoutDirection.Rtl))
        }
    }
}
