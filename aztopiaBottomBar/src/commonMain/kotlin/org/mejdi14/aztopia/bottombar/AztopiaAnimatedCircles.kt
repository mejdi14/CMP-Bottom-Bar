package org.mejdi14.aztopia.bottombar

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.mejdi14.aztopia.data.AztopiaActionLabels
import org.mejdi14.aztopia.data.AztopiaAnimatedComposable

@Composable
internal fun AztopiaToggle(
    menu: AztopiaAnimatedComposable,
    enabled: Boolean,
    expanded: Boolean,
    reducedMotion: Boolean,
    labels: AztopiaActionLabels,
    onToggle: () -> Unit,
) {
    val target = if (expanded) 1f else 0f
    val progress = if (reducedMotion) target else animateFloatAsState(target, tween(200)).value
    val actions = menu.animatedCircleItems
    val icon = menu.icon
    Box(
        modifier = Modifier
            .drawBehind {
                // Keep the decorative stack inside the same hit box as the rotating icon.
                val step = menu.itemsOffsetOverlayFriction.dp.toPx().coerceIn(0f, size.height / 12) * (1f - progress)
                val radius = (size.minDimension - 3 * step) / 2
                val origin = center - Offset(0f, 1.5f * step)
                drawCircle(actions.first.backgroundColor, radius, origin + Offset(0f, 3 * step))
                drawCircle(actions.second.backgroundColor, radius, origin + Offset(0f, 2 * step))
                drawCircle(actions.third.backgroundColor, radius, origin + Offset(0f, step))
                drawCircle(menu.backgroundColor, radius, origin)
            }
            .aztopiaFocusRing(CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = if (expanded) labels.collapse else labels.expand,
                onClick = onToggle,
            )
            .semantics {
                contentDescription = icon.contentDescription?.takeIf { it.isNotBlank() } ?: labels.toggle
                stateDescription = if (expanded) labels.expanded else labels.collapsed
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon.resource),
            contentDescription = null,
            tint = when {
                icon.tint.isSpecified && icon.selectedTint.isSpecified -> lerp(icon.tint, icon.selectedTint, progress)
                expanded -> icon.selectedTint
                else -> icon.tint
            },
            modifier = Modifier.fillMaxSize(0.5f).rotate(45f * progress).then(icon.modifier),
        )
    }
}

@Composable
internal fun AztopiaAnimatedCircles(
    menu: AztopiaAnimatedComposable,
    labels: AztopiaActionLabels,
    reducedMotion: Boolean,
    onAction: (Int) -> Unit,
) {
    val actions = menu.animatedCircleItems
    // Leaving composition cancels entry immediately, including focus and hit testing.
    val scale = remember(reducedMotion) { Animatable(if (reducedMotion) 1f else 0.75f) }
    LaunchedEffect(scale) {
        if (!reducedMotion) scale.animateTo(1f, tween(180))
    }
    val descriptions = listOf(labels.first, labels.second, labels.third)
    listOf(actions.first, actions.second, actions.third).forEachIndexed { index, action ->
        Box(
            modifier = Modifier
                .aztopiaFocusRing(CircleShape)
                .clickable(enabled = action.enabled, role = Role.Button) {
                    if (action.enabled) onAction(index + 1)
                },
            contentAlignment = Alignment.Center,
        ) {
            val icon = action.icon
            Box(
                modifier = Modifier.fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                    }
                    .background(action.backgroundColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(icon.resource),
                    contentDescription = icon.contentDescription?.takeIf { it.isNotBlank() } ?: descriptions[index],
                    tint = icon.tint,
                    modifier = Modifier.fillMaxSize(0.4f).then(icon.modifier),
                )
            }
        }
    }
}
