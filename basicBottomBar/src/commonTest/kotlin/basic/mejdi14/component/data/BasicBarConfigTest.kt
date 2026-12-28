package basic.mejdi14.component.data

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.mejdi14.core.bottombar.indicator.BottomBarIndicatorConfig
import org.mejdi14.core.bottombar.indicator.BottomBarIndicatorShape

class BasicBarConfigTest {
    @Test
    fun defaultsDescribeABottomHorizontalBar() {
        val config = BasicBarConfig()

        assertEquals(BasicBarPosition.HorizontalBottom, config.position)
        assertEquals(Color(0xFF18181B), config.containerColor)
        assertEquals(Color(0xFF27272A), config.hoverColor)
        assertEquals(Color(0xFF3F3F46), config.indicator.color)
        assertTrue(config.position.isHorizontal)
        assertFalse(BasicBarPosition.VerticalLeft.isHorizontal)
    }

    @Test
    fun invalidDimensionsAreRejected() {
        assertFailsWith<IllegalArgumentException> { BasicBarConfig(itemSize = 0.dp) }
        assertFailsWith<IllegalArgumentException> { BasicBarConfig(itemSpacing = (-1).dp) }
        assertFailsWith<IllegalArgumentException> {
            BasicBarConfig(
                itemSize = 10.dp,
                indicator = BottomBarIndicatorConfig(
                    shapeType = BottomBarIndicatorShape.LINE,
                    thickness = 6.dp,
                    padding = 4.dp,
                ),
            )
        }
    }

    @Test
    fun badgeNeedsAnAccessibleStatusAndOptionalNonblankText() {
        assertNull(BasicBarBadge("New activity").text)
        assertEquals("9+", BasicBarBadge("12 unread messages", "9+").text)
        assertFailsWith<IllegalArgumentException> { BasicBarBadge(" ") }
        assertFailsWith<IllegalArgumentException> { BasicBarBadge("New activity", " ") }
    }

    @Test
    fun stateSupportsSelectionAndDeselection() {
        val state = BasicBarState(initialSelectedIndex = 1)

        assertEquals(1, state.selectedIndex)
        state.select(3)
        assertEquals(3, state.selectedIndex)
        state.select(null)
        assertNull(state.selectedIndex)
        assertFailsWith<IllegalArgumentException> { state.select(-1) }
    }
}
