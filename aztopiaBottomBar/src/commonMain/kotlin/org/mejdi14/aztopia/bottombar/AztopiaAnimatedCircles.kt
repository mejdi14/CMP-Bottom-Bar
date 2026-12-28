package org.mejdi14.aztopia.bottombar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.mejdi14.aztopia.data.AztopiaAnimatedComposable
import org.mejdi14.aztopia.listeners.AztopiaActionListener
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun AztopiaAnimatedCircles(
    aztopiaAnimatedComposable: AztopiaAnimatedComposable,
    parentMaxWidth: Dp,
    parentMaxHeight: Dp,
    spreadOut: MutableState<Boolean>,
    aztopiaActionListener: AztopiaActionListener,
) {
    val initialAngle = (PI / 2).toFloat()
    val angles = remember {
        List(4) { Animatable(initialAngle) }
    }

    // Changing the target cancels all children of the previous animation effect.
    LaunchedEffect(spreadOut.value) {
        val targets = if (spreadOut.value) {
            listOf(initialAngle, PI.toFloat(), (3 * PI / 2).toFloat(), (2 * PI).toFloat())
        } else {
            List(4) { initialAngle }
        }
        angles.forEachIndexed { index, angle ->
            launch {
                angle.animateTo(
                    targets[index],
                    spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow,
                    ),
                )
            }
        }
    }

    val baseIconRotation = animateFloatAsState(
        if (spreadOut.value) 45f else 0f
    )
    val baseIconColorAnimation = animateColorAsState(
        if (spreadOut.value) aztopiaAnimatedComposable.icon.selectedTint else aztopiaAnimatedComposable.icon.tint
    )
    val bonusIconsScale = animateFloatAsState(
        if (spreadOut.value) 1f else 0f
    )

    val circleSize: Dp = aztopiaAnimatedComposable.size
    val radius = aztopiaAnimatedComposable.circularMovementRadius.value

    val colors = listOf(
        aztopiaAnimatedComposable.backgroundColor,
        aztopiaAnimatedComposable.animatedCircleItems.first.backgroundColor,
        aztopiaAnimatedComposable.animatedCircleItems.second.backgroundColor,
        aztopiaAnimatedComposable.animatedCircleItems.third.backgroundColor
    )
    val icons =
        listOf(
            null,
            aztopiaAnimatedComposable.animatedCircleItems.first.icon,
            aztopiaAnimatedComposable.animatedCircleItems.second.icon,
            aztopiaAnimatedComposable.animatedCircleItems.third.icon
        )

    Box(contentAlignment = Alignment.Center) {
        angles.forEachIndexed { index, animatable ->
            val x = cos(animatable.value) * radius
            val y = sin(animatable.value) * radius
            val additionalVerticalOffset = if (index != 0 && !spreadOut.value) {
                (aztopiaAnimatedComposable.itemsOffsetOverlayFriction * (4 - index)).dp
            } else 0.dp
            Box(
                modifier = Modifier.align(Alignment.TopCenter)
                    .size(if (index == 0) circleSize else circleSize - aztopiaAnimatedComposable.sizeDifference)
                    .offset(
                        x = (x.dp - circleSize / 2) + (parentMaxWidth / 2),
                        y = (y.dp - circleSize / 2) - (parentMaxHeight / 2) + additionalVerticalOffset
                    )
                    .background(colors[index], CircleShape)
                    .then(
                        if (index != 0 && spreadOut.value && bonusIconsScale.value > 0f) {
                            Modifier.aztopiaFocusRing(CircleShape).clickable(role = Role.Button) {
                                if (spreadOut.value) {
                                    aztopiaActionListener.onAnimatedCircularItemClickListener(index)
                                }
                            }
                        } else Modifier.clearAndSetSemantics {},
                    )
            ) {
                icons[index]?.let {
                    Icon(
                        painter = painterResource(it.resource),
                        contentDescription = it.contentDescription,
                        tint = it.tint,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(circleSize / 3)
                            .scale(bonusIconsScale.value)
                    )
                }
            }
        }
    }
    Box(
        modifier = Modifier
            .size(aztopiaAnimatedComposable.size)
            .offset(
                x = (parentMaxWidth / 2) - (circleSize / 2),
                y = -(parentMaxHeight / 2) + 20.dp
            )
            .aztopiaFocusRing(CircleShape)
            .clickable(role = Role.Button) { spreadOut.value = !spreadOut.value }
            .semantics {
                contentDescription = aztopiaAnimatedComposable.icon.contentDescription ?: "Quick actions"
                stateDescription = if (spreadOut.value) "Expanded" else "Collapsed"
            },
    ) {
        Icon(
            painter = painterResource(aztopiaAnimatedComposable.icon.resource),
            tint = baseIconColorAnimation.value,
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .size(circleSize / 2)
                .rotate(baseIconRotation.value)
                .then(aztopiaAnimatedComposable.icon.modifier),
        )
    }
}
