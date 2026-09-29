package org.mejdi14.core.bottombar.visibility

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.roundToInt

enum class BottomBarVisibilityAnimation {
    NONE,
    FADE,
    SLIDE,
    SCALE,
    FADE_SLIDE,
    SCALE_SLIDE,
}

enum class BottomBarVisibilityDirection {
    UP,
    DOWN,
    START,
    END,
}

data class BottomBarVisibilityConfig(
    val animation: BottomBarVisibilityAnimation = BottomBarVisibilityAnimation.FADE_SLIDE,
    val durationMillis: Int = 240,
    val slideDistanceFraction: Float = 0.35f,
    val initialScale: Float = 0.86f,
) {
    init {
        require(durationMillis >= 0) { "durationMillis must not be negative." }
        require(slideDistanceFraction >= 0f) { "slideDistanceFraction must not be negative." }
        require(initialScale > 0f) { "initialScale must be greater than zero." }
    }
}

@Composable
fun AnimatedBottomBarVisibility(
    state: BottomBarVisibilityState,
    modifier: Modifier = Modifier,
    config: BottomBarVisibilityConfig = BottomBarVisibilityConfig(),
    direction: BottomBarVisibilityDirection = BottomBarVisibilityDirection.DOWN,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val resolvedDirection = when {
        direction == BottomBarVisibilityDirection.START &&
            layoutDirection == LayoutDirection.Rtl -> BottomBarVisibilityDirection.END
        direction == BottomBarVisibilityDirection.END &&
            layoutDirection == LayoutDirection.Rtl -> BottomBarVisibilityDirection.START
        else -> direction
    }
    AnimatedVisibility(
        visible = state.isVisible,
        modifier = modifier,
        enter = bottomBarEnterTransition(config, resolvedDirection),
        exit = bottomBarExitTransition(config, resolvedDirection),
        content = content,
    )
}

private fun bottomBarEnterTransition(
    config: BottomBarVisibilityConfig,
    direction: BottomBarVisibilityDirection,
): EnterTransition {
    val animationSpec = tween<Float>(config.durationMillis)
    val fade = fadeIn(animationSpec)
    val scale = scaleIn(animationSpec, initialScale = config.initialScale)
    val slide = when (direction) {
        BottomBarVisibilityDirection.UP -> slideInVertically(
            animationSpec = tween(config.durationMillis),
            initialOffsetY = { (-it * config.slideDistanceFraction).roundToInt() },
        )
        BottomBarVisibilityDirection.DOWN -> slideInVertically(
            animationSpec = tween(config.durationMillis),
            initialOffsetY = { (it * config.slideDistanceFraction).roundToInt() },
        )
        BottomBarVisibilityDirection.START -> slideInHorizontally(
            animationSpec = tween(config.durationMillis),
            initialOffsetX = { (-it * config.slideDistanceFraction).roundToInt() },
        )
        BottomBarVisibilityDirection.END -> slideInHorizontally(
            animationSpec = tween(config.durationMillis),
            initialOffsetX = { (it * config.slideDistanceFraction).roundToInt() },
        )
    }
    return when (config.animation) {
        BottomBarVisibilityAnimation.NONE -> EnterTransition.None
        BottomBarVisibilityAnimation.FADE -> fade
        BottomBarVisibilityAnimation.SLIDE -> slide
        BottomBarVisibilityAnimation.SCALE -> scale
        BottomBarVisibilityAnimation.FADE_SLIDE -> fade + slide
        BottomBarVisibilityAnimation.SCALE_SLIDE -> scale + slide
    }
}

private fun bottomBarExitTransition(
    config: BottomBarVisibilityConfig,
    direction: BottomBarVisibilityDirection,
): ExitTransition {
    val animationSpec = tween<Float>(config.durationMillis)
    val fade = fadeOut(animationSpec)
    val scale = scaleOut(animationSpec, targetScale = config.initialScale)
    val slide = when (direction) {
        BottomBarVisibilityDirection.UP -> slideOutVertically(
            animationSpec = tween(config.durationMillis),
            targetOffsetY = { (-it * config.slideDistanceFraction).roundToInt() },
        )
        BottomBarVisibilityDirection.DOWN -> slideOutVertically(
            animationSpec = tween(config.durationMillis),
            targetOffsetY = { (it * config.slideDistanceFraction).roundToInt() },
        )
        BottomBarVisibilityDirection.START -> slideOutHorizontally(
            animationSpec = tween(config.durationMillis),
            targetOffsetX = { (-it * config.slideDistanceFraction).roundToInt() },
        )
        BottomBarVisibilityDirection.END -> slideOutHorizontally(
            animationSpec = tween(config.durationMillis),
            targetOffsetX = { (it * config.slideDistanceFraction).roundToInt() },
        )
    }
    return when (config.animation) {
        BottomBarVisibilityAnimation.NONE -> ExitTransition.None
        BottomBarVisibilityAnimation.FADE -> fade
        BottomBarVisibilityAnimation.SLIDE -> slide
        BottomBarVisibilityAnimation.SCALE -> scale
        BottomBarVisibilityAnimation.FADE_SLIDE -> fade + slide
        BottomBarVisibilityAnimation.SCALE_SLIDE -> scale + slide
    }
}
