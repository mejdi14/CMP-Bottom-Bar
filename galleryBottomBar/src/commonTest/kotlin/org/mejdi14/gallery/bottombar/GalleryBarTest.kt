package org.mejdi14.gallery.bottombar

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class GalleryBarTest {
    @Test
    fun selectionCanBeChangedAndCleared() {
        val state = GalleryBarState(1)

        state.select(3)
        assertEquals(3, state.selectedIndex)

        state.clearSelection()
        assertNull(state.selectedIndex)
    }

    @Test
    fun selectionOutsideTheItemsIsNotRendered() {
        assertNull(normalizedGalleryBarIndex(index = 4, itemCount = 4))
    }

    @Test
    fun selectedItemCannotBeSmallerThanAnItem() {
        assertFailsWith<IllegalArgumentException> {
            GalleryBarConfig(itemSize = 48.dp, selectedItemSize = 40.dp)
        }
    }

    @Test
    fun frameAndBottomOffsetCannotBeNegative() {
        assertFailsWith<IllegalArgumentException> {
            GalleryBarConfig(frameWidth = (-1).dp)
        }
        assertFailsWith<IllegalArgumentException> {
            GalleryBarConfig(selectedBottomOffset = (-1).dp)
        }
        assertFailsWith<IllegalArgumentException> {
            GalleryBarConfig(visibilityStaggerMillis = -1)
        }
    }

    @Test
    fun itemScaleProgressFollowsItsDistanceFromCenter() {
        assertEquals(1f, gallerySelectionProgress(200f, 200f, 50f))
        assertEquals(0.5f, gallerySelectionProgress(225f, 200f, 50f))
        assertEquals(0f, gallerySelectionProgress(250f, 200f, 50f))
    }

    @Test
    fun adjacentItemsKeepASecondaryScale() {
        assertEquals(1.8f, galleryItemScale(0f, 1.8f, 1.14f))
        assertEquals(1.14f, galleryItemScale(1f, 1.8f, 1.14f))
        assertEquals(1f, galleryItemScale(2f, 1.8f, 1.14f))
    }

    @Test
    fun activeItemIsPlacedAtTheExactViewportCenter() {
        val centers = galleryItemCentersPx(
            scales = listOf(1.14f, 1.14f, 1.8f),
            itemSizePx = 40f,
            itemSpacingPx = 10f,
        )
        val firstItemOffset = galleryItemOffsetPx(
            itemCenterPx = centers[0],
            focusCenterPx = centers[0],
            viewportWidthPx = 400f,
            itemSizePx = 40f,
        )
        val thirdItemOffset = galleryItemOffsetPx(
            itemCenterPx = centers[2],
            focusCenterPx = centers[2],
            viewportWidthPx = 400f,
            itemSizePx = 40f,
        )

        assertEquals(200f, firstItemOffset + 20f)
        assertEquals(200f, thirdItemOffset + 20f)
    }

    @Test
    fun animatedItemWidthsKeepAConstantVisibleGap() {
        val itemSize = 40f
        val spacing = 10f
        val scales = listOf(1.14f, 1.8f, 1.14f, 1f)
        val centers = galleryItemCentersPx(scales, itemSize, spacing)

        for (index in 1 until centers.size) {
            val previousRightEdge = centers[index - 1] + itemSize * scales[index - 1] / 2f
            val currentLeftEdge = centers[index] - itemSize * scales[index] / 2f
            assertEquals(spacing, currentLeftEdge - previousRightEdge, 0.001f)
        }
    }
}
