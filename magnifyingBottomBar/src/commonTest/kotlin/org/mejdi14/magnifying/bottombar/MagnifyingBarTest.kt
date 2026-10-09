package org.mejdi14.magnifying.bottombar

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MagnifyingBarTest {
    @Test
    fun pointerMagnifiesTheNearestItem() {
        val first = magnifyingTargetScale(0, 26f, 52f, 5f, 240f, 1.7f)
        val third = magnifyingTargetScale(2, 26f, 52f, 5f, 240f, 1.7f)

        assertTrue(first > third)
        assertEquals(1.7f, first, absoluteTolerance = 0.001f)
    }

    @Test
    fun offsetsUseScaledWidthsWithoutOverlap() {
        val offsets = magnifyingItemOffsets(
            scaledSizes = listOf(52.dp, 78.dp, 52.dp),
            itemSpacing = 5.dp,
            padding = 8.dp,
        )

        assertEquals(listOf(8.dp, 65.dp, 148.dp), offsets)
    }

    @Test
    fun invalidConfigurationIsRejected() {
        assertFailsWith<IllegalArgumentException> {
            MagnifyingBarConfig(maxScale = 0.9f)
        }
        assertFailsWith<IllegalArgumentException> {
            MagnifyingBarConfig(effectWidth = 0.dp)
        }
    }
}
