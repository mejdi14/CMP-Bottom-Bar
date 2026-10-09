package org.mejdi14.project.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState
import org.mejdi14.glass.bottombar.GlassBarConfig
import org.mejdi14.glass.bottombar.GlassBarItemColors
import org.mejdi14.glass.bottombar.GlassBottomBar
import org.mejdi14.glass.bottombar.rememberGlassBarState

@Composable
fun GlassDemo(modifier: Modifier = Modifier) {
    var settingsVisible by remember { mutableStateOf(false) }
    var barWidth by remember { mutableStateOf(365f) }
    var glassOpacity by remember { mutableStateOf(0.5f) }
    var itemPadding by remember { mutableStateOf(12f) }
    var animationDuration by remember { mutableStateOf(180f) }
    var paletteName by remember { mutableStateOf("Spectrum") }
    var visibilityAnimation by remember {
        mutableStateOf(BottomBarVisibilityAnimation.FADE_SLIDE)
    }
    val state = rememberGlassBarState(initialSelectedIndex = 2)
    val visibilityState = rememberBottomBarVisibilityState()
    val palette = when (paletteName) {
        "Cool" -> CoolGlassColors
        "Warm" -> WarmGlassColors
        else -> SpectrumGlassColors
    }
    val config = GlassBarConfig(
        maxWidth = barWidth.dp,
        itemHorizontalPadding = itemPadding.dp,
        containerColor = Color(0xFF121212).copy(alpha = glassOpacity),
        animationMillis = animationDuration.toInt(),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF101015),
                        Color(0xFF17151F),
                        Color(0xFF0E0E12),
                    ),
                ),
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                color = palette[0].accentColor.copy(alpha = 0.18f),
                radius = size.minDimension * 0.42f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.14f, size.height * 0.85f),
            )
            drawCircle(
                color = palette[3].accentColor.copy(alpha = 0.13f),
                radius = size.minDimension * 0.35f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.86f, size.height * 0.78f),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 560.dp)
                .padding(horizontal = 30.dp, vertical = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "COLOR IN MOTION",
                color = Color(0xFFFAFAFA),
                fontFamily = FontFamily.Serif,
                fontSize = 42.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "A quiet glass dock with a different atmosphere behind every destination.",
                color = Color(0xFFA9A7B2),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
            )
        }

        PlaygroundSettings(
            visible = settingsVisible,
            onVisibleChange = { settingsVisible = it },
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 92.dp),
        ) {
            PlaygroundVisibilityControls(
                state = visibilityState,
                animation = visibilityAnimation,
                onAnimationChange = { visibilityAnimation = it },
            )
            PlaygroundOptions(
                label = "Palette",
                options = listOf("Spectrum", "Cool", "Warm"),
                selected = paletteName,
                onSelected = { paletteName = it },
            )
            PlaygroundOptions(
                label = "Selected item",
                options = GlassDemoItem.entries.map(GlassDemoItem::label),
                selected = GlassDemoItem.entries[state.selectedIndex ?: 0].label,
                onSelected = { selection ->
                    state.select(GlassDemoItem.entries.indexOfFirst { it.label == selection })
                },
            )
            PlaygroundSlider(
                label = "Bar width",
                value = barWidth,
                valueRange = 300f..430f,
                onValueChange = { barWidth = it },
            )
            PlaygroundSlider(
                label = "Glass opacity",
                value = glassOpacity,
                valueRange = 0.25f..0.9f,
                onValueChange = { glassOpacity = it },
                valueText = "${(glassOpacity * 100).toInt()}%",
            )
            PlaygroundSlider(
                label = "Item padding",
                value = itemPadding,
                valueRange = 6f..18f,
                onValueChange = { itemPadding = it },
            )
            PlaygroundSlider(
                label = "Transition",
                value = animationDuration,
                valueRange = 80f..420f,
                onValueChange = { animationDuration = it },
                valueText = "${animationDuration.toInt()} ms",
            )
        }

        GlassBottomBar(
            items = GlassDemoItem.entries,
            state = state,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 13.dp, vertical = 28.dp),
            config = config,
            visibilityState = visibilityState,
            visibilityConfig = BottomBarVisibilityConfig(animation = visibilityAnimation),
            key = GlassDemoItem::name,
            label = GlassDemoItem::label,
            colors = { _, index -> palette[index] },
        ) { item, visualState ->
            Text(
                text = item.label,
                color = visualState.contentColor,
                style = config.labelStyle,
                maxLines = 1,
            )
        }
    }
}

private enum class GlassDemoItem(val label: String) {
    GALLERY("Gallery"),
    SOUND("Sound"),
    MOTION("Motion"),
    LAB("Lab"),
    JOURNAL("Journal"),
}

private val SpectrumGlassColors = listOf(
    GlassBarItemColors(Color(0xFF8B84F2), Color(0xFF302D68)),
    GlassBarItemColors(Color(0xFFFF8FB7), Color(0xFF5A2B40)),
    GlassBarItemColors(Color(0xFFEEE86A), Color(0xFF514E20)),
    GlassBarItemColors(Color(0xFF7ED6EC), Color(0xFF234B58)),
    GlassBarItemColors(Color(0xFF9AD39A), Color(0xFF29492B)),
)

private val CoolGlassColors = listOf(
    GlassBarItemColors(Color(0xFF8F9DFF), Color(0xFF303864)),
    GlassBarItemColors(Color(0xFF6ED6F1), Color(0xFF214D59)),
    GlassBarItemColors(Color(0xFF81E1C4), Color(0xFF245246)),
    GlassBarItemColors(Color(0xFFB699FF), Color(0xFF443568)),
    GlassBarItemColors(Color(0xFF8BB8FF), Color(0xFF2B4266)),
)

private val WarmGlassColors = listOf(
    GlassBarItemColors(Color(0xFFFFA66B), Color(0xFF603923)),
    GlassBarItemColors(Color(0xFFFF7E8B), Color(0xFF622C34)),
    GlassBarItemColors(Color(0xFFFFCE6B), Color(0xFF5B4920)),
    GlassBarItemColors(Color(0xFFE99A72), Color(0xFF563426)),
    GlassBarItemColors(Color(0xFFFF91C9), Color(0xFF5C2F49)),
)
