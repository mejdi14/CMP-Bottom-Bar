package org.mejdi14.aztopia.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import org.mejdi14.aztopia.data.AztopiaAnimatedComposable
import org.mejdi14.aztopia.data.AztopiaBarStyle
import org.mejdi14.aztopia.data.AztopiaItem

/**
 * Measure the surface, two scrolling lanes, toggle and optional trio together. The
 * expanded area contributes to the parent's height, including the outer hit targets.
 */
@Composable
internal fun AztopiaLayout(
    modifier: Modifier,
    style: AztopiaBarStyle,
    menu: AztopiaAnimatedComposable,
    items: List<AztopiaItem>,
    navigation: @Composable (Int) -> Unit,
    toggle: @Composable () -> Unit,
    actions: @Composable () -> Unit,
) {
    Layout(
        modifier = modifier,
        content = {
            Spacer(Modifier.background(style.backgroundColor, style.shape))
            navigation(0)
            navigation(1)
            toggle()
            actions()
        },
    ) { children, constraints ->
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth
        else constraints.constrainWidth(360.dp.roundToPx())
        val minTarget = 48.dp.roundToPx()
        val toggleSize = maxOf(minTarget, menu.size.roundToPx()).coerceAtMost(width)
        val laneHeight = maxOf(minTarget, items.maxOfOrNull { it.size.roundToPx() } ?: 0)
        val stacked = items.isNotEmpty() && width - toggleSize < 2 * minTarget
        val desiredHeight = if (stacked) toggleSize + laneHeight else maxOf(toggleSize, laneHeight)
        val expanded = children.size > 4
        // Reserve a row for actions before shrinking controls under tight height constraints.
        val rows = if (stacked) 2 else 1
        val reserved = if (expanded) minOf(minTarget, constraints.maxHeight / (rows + 1)) else 0
        val barHeight = minOf(maxOf(desiredHeight, style.height.roundToPx()), constraints.maxHeight - reserved)
        val center = if (stacked) minOf(toggleSize, barHeight - minOf(laneHeight, barHeight / 2))
        else minOf(toggleSize, barHeight)
        val laneWidth = if (stacked) width / 2 else (width - center) / 2
        val laneSpace = if (stacked) barHeight - center else barHeight
        val surfacePlaceable = children[0].measure(Constraints.fixed(width, barHeight))
        val lanes = (1..2).map { children[it].measure(Constraints.fixed(laneWidth, laneSpace)) }
        val button = children[3].measure(Constraints.fixed(center, center))

        val available = constraints.maxHeight - barHeight
        val column = width < 3 * minTarget && available >= 3 * minTarget
        val preferred = maxOf(minTarget, (menu.size - menu.sizeDifference).roundToPx())
        val diameter = when {
            !expanded -> 0
            column -> minOf(preferred, width, available / 3)
            else -> minOf(preferred, width / 3, available)
        }
        val gap = minOf(style.actionGap.roundToPx(), (available - diameter) / 3)
        val requestedRadius = menu.circularMovementRadius.roundToPx().coerceAtLeast(0)
        val spread = if (column || !expanded) 0 else {
            // Integer coordinates ensure adjacent targets never share a pixel, even at fractional density.
            val limit = (width - diameter) / 2
            maxOf(diameter + gap, requestedRadius).coerceAtMost(limit)
        }
        val rise = when {
            !expanded -> 0
            column -> 2 * (diameter + minOf(gap, (available - 3 * diameter) / 3))
            else -> minOf(requestedRadius, spread / 2, available - diameter - gap)
        }
        val actionHeight = if (expanded) minOf(available, diameter + rise + gap) else 0
        val circles = children.drop(4).map { it.measure(Constraints.fixed(diameter, diameter)) }
        val height = constraints.constrainHeight(barHeight + actionHeight)
        layout(width, height) {
            val top = height - barHeight
            surfacePlaceable.placeRelative(0, top)
            lanes[0].placeRelative(0, height - laneSpace)
            lanes[1].placeRelative(width - laneWidth, height - laneSpace)
            button.placeRelative((width - center) / 2, top + if (stacked) 0 else (barHeight - center) / 2)
            circles.forEachIndexed { index, circle ->
                val x = (width - diameter) / 2 + (index - 1) * spread
                val y = if (column) index * (rise / 2) else if (index == 1) 0 else rise
                circle.placeRelative(x, top - actionHeight + y)
            }
        }
    }
}
