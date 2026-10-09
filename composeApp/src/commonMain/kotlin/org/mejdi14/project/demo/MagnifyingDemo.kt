package org.mejdi14.project.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState
import org.mejdi14.magnifying.bottombar.MagnifyingBarConfig
import org.mejdi14.magnifying.bottombar.MagnifyingBarItemVisualState
import org.mejdi14.magnifying.bottombar.MagnifyingBottomBar
import org.mejdi14.magnifying.bottombar.rememberMagnifyingBarState
import kmp_bottom_bar.composeapp.generated.resources.Res
import kmp_bottom_bar.composeapp.generated.resources.macos_calculator
import kmp_bottom_bar.composeapp.generated.resources.macos_calendar
import kmp_bottom_bar.composeapp.generated.resources.macos_finder
import kmp_bottom_bar.composeapp.generated.resources.macos_mail
import kmp_bottom_bar.composeapp.generated.resources.macos_music
import kmp_bottom_bar.composeapp.generated.resources.macos_notes
import kmp_bottom_bar.composeapp.generated.resources.macos_photos
import kmp_bottom_bar.composeapp.generated.resources.macos_safari
import kmp_bottom_bar.composeapp.generated.resources.macos_terminal

@Composable
fun MagnifyingDemo(modifier: Modifier = Modifier) {
    var settingsVisible by remember { mutableStateOf(false) }
    var requestedItemSize by remember { mutableStateOf(64f) }
    var maxScale by remember { mutableStateOf(1.8f) }
    var effectWidth by remember { mutableStateOf(300f) }
    var spacing by remember { mutableStateOf(5f) }
    var glassOpacity by remember { mutableStateOf(0.75f) }
    var visibilityAnimation by remember { mutableStateOf(BottomBarVisibilityAnimation.FADE_SLIDE) }
    var openItems by remember { mutableStateOf(setOf(DockItem.FINDER, DockItem.SAFARI)) }
    val state = rememberMagnifyingBarState()
    val visibilityState = rememberBottomBarVisibilityState()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val safeItemSize = minOf(
            requestedItemSize.dp,
            (maxWidth - 20.dp - spacing.dp * (DockItem.entries.size - 1)) /
                (DockItem.entries.size + (maxScale - 1f) * 2.5f),
        )
        val safeEffectWidth = minOf(effectWidth.dp, maxWidth * 0.42f)
        val containerPadding = maxOf(8.dp, safeItemSize * 0.12f)
        val containerRadius = maxOf(12.dp, safeItemSize * 0.4f)

        MacDesktopWallpaper(Modifier.fillMaxSize())

        PlaygroundSettings(
            visible = settingsVisible,
            onVisibleChange = { settingsVisible = it },
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 118.dp),
        ) {
            PlaygroundVisibilityControls(
                state = visibilityState,
                animation = visibilityAnimation,
                onAnimationChange = { visibilityAnimation = it },
            )
            PlaygroundSlider(
                label = "Icon size",
                value = requestedItemSize,
                valueRange = 40f..80f,
                onValueChange = { requestedItemSize = it },
            )
            PlaygroundSlider(
                label = "Maximum scale",
                value = maxScale,
                valueRange = 1.2f..2f,
                onValueChange = { maxScale = it },
                valueText = "${(maxScale * 100).toInt()}%",
            )
            PlaygroundSlider(
                label = "Influence width",
                value = effectWidth,
                valueRange = 140f..380f,
                onValueChange = { effectWidth = it },
            )
            PlaygroundSlider(
                label = "Icon spacing",
                value = spacing,
                valueRange = 4f..12f,
                onValueChange = { spacing = it },
            )
            PlaygroundSlider(
                label = "Dock opacity",
                value = glassOpacity,
                valueRange = 0.45f..0.95f,
                onValueChange = { glassOpacity = it },
                valueText = "${(glassOpacity * 100).toInt()}%",
            )
        }

        MagnifyingBottomBar(
            items = DockItem.entries,
            state = state,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 6.dp, vertical = 18.dp),
            config = MagnifyingBarConfig(
                baseItemSize = safeItemSize,
                maxScale = maxScale,
                effectWidth = safeEffectWidth,
                itemSpacing = spacing.dp,
                containerPadding = containerPadding,
                containerShape = RoundedCornerShape(containerRadius),
                containerColor = Color(0xFF2D2D2D).copy(alpha = glassOpacity),
                borderColor = Color.White.copy(alpha = 0.15f),
                openIndicatorColor = Color.White.copy(alpha = 0.82f),
                elevation = 24.dp,
            ),
            visibilityState = visibilityState,
            visibilityConfig = BottomBarVisibilityConfig(animation = visibilityAnimation),
            key = DockItem::name,
            label = DockItem::label,
            isOpen = { item, _ -> item in openItems },
            onItemClick = { item, _ ->
                openItems = if (item in openItems) openItems - item else openItems + item
            },
        ) { item, visualState ->
            MacDockIcon(item, visualState)
        }
    }
}

@Composable
private fun MacDesktopWallpaper(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF071B45),
                    Color(0xFF21499C),
                    Color(0xFF713F94),
                    Color(0xFFD64F78),
                ),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
        )

        val blueWave = Path().apply {
            moveTo(-size.width * 0.15f, size.height * 0.78f)
            cubicTo(
                size.width * 0.08f,
                size.height * 0.34f,
                size.width * 0.38f,
                size.height * 0.28f,
                size.width * 0.58f,
                size.height * 0.52f,
            )
            cubicTo(
                size.width * 0.76f,
                size.height * 0.74f,
                size.width * 0.92f,
                size.height * 0.58f,
                size.width * 1.18f,
                size.height * 0.2f,
            )
            lineTo(size.width * 1.2f, size.height * 1.1f)
            lineTo(-size.width * 0.2f, size.height * 1.1f)
            close()
        }
        drawPath(
            path = blueWave,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xEE105CB5), Color(0xCC5B45C6), Color(0xAAEF5D8D)),
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height * 0.2f),
            ),
        )

        val warmRibbon = Path().apply {
            moveTo(-size.width * 0.12f, size.height * 0.28f)
            cubicTo(
                size.width * 0.24f,
                -size.height * 0.16f,
                size.width * 0.56f,
                size.height * 0.12f,
                size.width * 0.72f,
                size.height * 0.34f,
            )
            cubicTo(
                size.width * 0.84f,
                size.height * 0.5f,
                size.width * 0.96f,
                size.height * 0.46f,
                size.width * 1.14f,
                size.height * 0.18f,
            )
            lineTo(size.width * 1.14f, -size.height * 0.2f)
            lineTo(-size.width * 0.12f, -size.height * 0.2f)
            close()
        }
        drawPath(
            path = warmRibbon,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF8C65), Color(0xFFF35D91), Color(0xFF754CCB)),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height * 0.5f),
            ),
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xAA9EDEFF), Color.Transparent),
                center = Offset(size.width * 0.82f, size.height * 0.18f),
                radius = size.minDimension * 0.46f,
            ),
            radius = size.minDimension * 0.46f,
            center = Offset(size.width * 0.82f, size.height * 0.18f),
        )
        drawRect(Color(0x22020A1C))
    }
}

@Composable
private fun MacDockIcon(item: DockItem, visualState: MagnifyingBarItemVisualState) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (visualState.hovered) {
            Text(
                text = item.label,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-34).dp)
                    .background(Color(0xDD27272A), RoundedCornerShape(7.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                color = Color.White,
                maxLines = 1,
            )
        }
        Image(
            painter = painterResource(item.icon),
            contentDescription = item.label,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

private enum class DockItem(
    val label: String,
    val icon: DrawableResource,
) {
    FINDER("Finder", Res.drawable.macos_finder),
    CALCULATOR("Calculator", Res.drawable.macos_calculator),
    TERMINAL("Terminal", Res.drawable.macos_terminal),
    MAIL("Mail", Res.drawable.macos_mail),
    NOTES("Notes", Res.drawable.macos_notes),
    SAFARI("Safari", Res.drawable.macos_safari),
    PHOTOS("Photos", Res.drawable.macos_photos),
    MUSIC("Music", Res.drawable.macos_music),
    CALENDAR("Calendar", Res.drawable.macos_calendar),
}
