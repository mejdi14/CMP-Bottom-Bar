package org.mejdi14.tinyGlide.bottombar

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.mejdi14.tinyGlide.data.TinyGlideItem
import org.mejdi14.tinyGlide.enum.TinyGlideChildrenPlacement
import org.mejdi14.tinyGlide.enum.TinyGlideOrientation
import org.mejdi14.tinyGlide.enum.TinyGlideVerticalSide

internal data class TinyGlideGroupOffset(
    val x: Dp,
    val y: Dp,
    val maxWidth: Dp,
    val maxHeight: Dp,
)

internal data class TinyGlideGridSize(
    val width: Dp,
    val height: Dp,
)

internal fun tinyGlideGridSize(
    items: List<TinyGlideItem>,
    itemsPerLine: Int,
    childrenAreHorizontal: Boolean,
    lineSpacing: Dp,
): TinyGlideGridSize {
    if (items.isEmpty()) {
        return TinyGlideGridSize(0.dp, 0.dp)
    }
    val lines = items.chunked(itemsPerLine.coerceAtLeast(1))
    return if (childrenAreHorizontal) {
        TinyGlideGridSize(
            width = lines.maxOf { line ->
                line.fold(0.dp) { width, item ->
                    width + (item.subItemSize?.width ?: item.size) +
                        (item.itemSeparationSpace * 2)
                }
            },
            height = lines.foldIndexed(0.dp) { index, height, line ->
                height +
                    (line.maxOfOrNull { it.subItemSize?.height ?: it.size } ?: 0.dp) +
                    if (index == 0) 0.dp else lineSpacing
            },
        )
    } else {
        TinyGlideGridSize(
            width = lines.foldIndexed(0.dp) { index, width, line ->
                width +
                    (line.maxOfOrNull { it.subItemSize?.width ?: it.size } ?: 0.dp) +
                    if (index == 0) 0.dp else lineSpacing
            },
            height = lines.maxOf { line ->
                line.fold(0.dp) { height, item ->
                    height + (item.subItemSize?.height ?: item.size) +
                        (item.itemSeparationSpace * 2)
                }
            },
        )
    }
}

internal fun resolveTinyGlideChildrenPlacement(
    placement: TinyGlideChildrenPlacement,
    orientation: TinyGlideOrientation,
    verticalSide: TinyGlideVerticalSide,
): TinyGlideChildrenPlacement = when (placement) {
    TinyGlideChildrenPlacement.AUTO -> when (orientation) {
        TinyGlideOrientation.HORIZONTAL -> TinyGlideChildrenPlacement.ABOVE
        TinyGlideOrientation.VERTICAL -> when (verticalSide) {
            TinyGlideVerticalSide.START -> TinyGlideChildrenPlacement.END
            TinyGlideVerticalSide.END -> TinyGlideChildrenPlacement.START
        }
    }

    else -> placement
}

internal fun tinyGlideGroupOffset(
    placement: TinyGlideChildrenPlacement,
    childrenAreOnLeft: Boolean,
    parentLeft: Dp,
    parentTop: Dp,
    parentRight: Dp,
    parentBottom: Dp,
    parentCenterX: Dp,
    parentCenterY: Dp,
    parentGap: Dp,
    groupWidth: Dp,
    groupHeight: Dp,
    containerWidth: Dp,
    containerHeight: Dp,
    edgePadding: Dp,
): TinyGlideGroupOffset {
    val horizontal = placement == TinyGlideChildrenPlacement.ABOVE ||
        placement == TinyGlideChildrenPlacement.BELOW
    val before = if (horizontal) parentTop else parentLeft
    val after = if (horizontal) parentBottom else parentRight
    val extent = if (horizontal) containerHeight else containerWidth
    val beforeSpace = before - parentGap - edgePadding
    val afterSpace = extent - after - parentGap - edgePadding
    val preferBefore = if (horizontal) placement == TinyGlideChildrenPlacement.ABOVE else childrenAreOnLeft
    // An outward-facing placement may have no usable space at the dock edge.
    val minimumSpace = minOf(if (horizontal) groupHeight else groupWidth, 48.dp)
    val openBefore = when {
        preferBefore && beforeSpace >= minimumSpace -> true
        !preferBefore && afterSpace >= minimumSpace -> false
        else -> beforeSpace >= afterSpace
    }
    val space = if (openBefore) beforeSpace else afterSpace
    val width = (containerWidth - edgePadding * 2).takeIf { it > 0.dp } ?: containerWidth
    val height = (containerHeight - edgePadding * 2).takeIf { it > 0.dp } ?: containerHeight
    val maxWidth = if (horizontal || space <= 0.dp) width else minOf(space, width)
    val maxHeight = if (!horizontal || space <= 0.dp) height else minOf(space, height)
    val visibleWidth = minOf(groupWidth, maxWidth)
    val visibleHeight = minOf(groupHeight, maxHeight)
    val x = when {
        horizontal -> parentCenterX - visibleWidth / 2
        openBefore -> parentLeft - parentGap - visibleWidth
        else -> parentRight + parentGap
    }
    val y = when {
        !horizontal -> parentCenterY - visibleHeight / 2
        openBefore -> parentTop - parentGap - visibleHeight
        else -> parentBottom + parentGap
    }
    return TinyGlideGroupOffset(
        x = keepGroupInsideContainer(x, visibleWidth, containerWidth, edgePadding),
        y = keepGroupInsideContainer(y, visibleHeight, containerHeight, edgePadding),
        maxWidth = maxWidth,
        maxHeight = maxHeight,
    )
}

internal fun keepGroupInsideContainer(
    preferredOffset: Dp,
    groupSize: Dp,
    containerSize: Dp,
    edgePadding: Dp,
): Dp {
    val maximumOffset = containerSize - groupSize - edgePadding
    return if (maximumOffset >= edgePadding) {
        preferredOffset.coerceIn(edgePadding, maximumOffset)
    } else {
        ((containerSize - groupSize) / 2).coerceAtLeast(0.dp)
    }
}
