package org.mejdi14.project.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState
import org.mejdi14.reveal.bottombar.RevealBarConfig
import org.mejdi14.reveal.bottombar.RevealBottomBar
import org.mejdi14.reveal.bottombar.rememberRevealBarState

@Composable
fun RevealDemo(modifier: Modifier = Modifier) {
    var settingsVisible by remember { mutableStateOf(false) }
    var itemSize by remember { mutableStateOf(48f) }
    var expandedWidth by remember { mutableStateOf(112f) }
    var itemSpacing by remember { mutableStateOf(3f) }
    var springStiffness by remember { mutableStateOf(380f) }
    var contentDuration by remember { mutableStateOf(190f) }
    var accentName by remember { mutableStateOf("Electric blue") }
    var visibilityAnimation by remember {
        mutableStateOf(BottomBarVisibilityAnimation.FADE_SLIDE)
    }
    val state = rememberRevealBarState()
    val visibilityState = rememberBottomBarVisibilityState()
    val accentColor = when (accentName) {
        "Signal orange" -> Color(0xFFF06432)
        "Acid lime" -> Color(0xFF91C83E)
        else -> Color(0xFF3166E8)
    }
    val config = RevealBarConfig(
        itemSize = itemSize.dp,
        expandedItemWidth = expandedWidth.coerceAtLeast(itemSize).dp,
        itemSpacing = itemSpacing.dp,
        activeItemColor = accentColor,
        widthAnimationStiffness = springStiffness,
        contentAnimationMillis = contentDuration.toInt(),
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF111111)),
    ) {
        PlaygroundSettings(
            visible = settingsVisible,
            onVisibleChange = { settingsVisible = it },
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 82.dp),
        ) {
            PlaygroundVisibilityControls(
                state = visibilityState,
                animation = visibilityAnimation,
                onAnimationChange = { visibilityAnimation = it },
            )
            PlaygroundOptions(
                label = "Accent",
                options = listOf("Electric blue", "Signal orange", "Acid lime"),
                selected = accentName,
                onSelected = { accentName = it },
            )
            PlaygroundOptions(
                label = "Selected item",
                options = listOf("None") + RevealDemoItem.entries.map(RevealDemoItem::label),
                selected = state.selectedIndex?.let { RevealDemoItem.entries[it].label } ?: "None",
                onSelected = { selection ->
                    if (selection == "None") {
                        state.clearSelection()
                    } else {
                        state.select(RevealDemoItem.entries.indexOfFirst { it.label == selection })
                    }
                },
            )
            PlaygroundSlider(
                label = "Item size",
                value = itemSize,
                valueRange = 40f..58f,
                onValueChange = {
                    itemSize = it
                    if (expandedWidth < it) expandedWidth = it
                },
            )
            PlaygroundSlider(
                label = "Reveal width",
                value = expandedWidth,
                valueRange = itemSize..132f,
                onValueChange = { expandedWidth = it },
            )
            PlaygroundSlider(
                label = "Item spacing",
                value = itemSpacing,
                valueRange = 1f..8f,
                onValueChange = { itemSpacing = it },
            )
            PlaygroundSlider(
                label = "Spring",
                value = springStiffness,
                valueRange = 180f..700f,
                onValueChange = { springStiffness = it },
                valueText = springStiffness.toInt().toString(),
            )
            PlaygroundSlider(
                label = "Content motion",
                value = contentDuration,
                valueRange = 100f..360f,
                onValueChange = { contentDuration = it },
                valueText = "${contentDuration.toInt()} ms",
            )
        }

        RevealBottomBar(
            items = RevealDemoItem.entries,
            state = state,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 34.dp),
            config = config,
            visibilityState = visibilityState,
            visibilityConfig = BottomBarVisibilityConfig(animation = visibilityAnimation),
            key = RevealDemoItem::name,
            label = RevealDemoItem::label,
            hasBadge = { _, index -> index == 0 },
        ) { item, visualState ->
            RevealDemoIcon(
                item = item,
                color = visualState.contentColor,
                modifier = Modifier.size(itemSize.dp * 0.45f),
            )
        }
    }
}

@Composable
private fun RevealDemoIcon(
    item: RevealDemoItem,
    color: Color,
    modifier: Modifier = Modifier,
) {
    if (item == RevealDemoItem.HOME) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "⌘",
                color = color,
                fontSize = 21.sp,
                fontWeight = FontWeight.Normal,
            )
        }
        return
    }

    Canvas(modifier) {
        val strokeWidth = 1.6.dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        when (item) {
            RevealDemoItem.HOME -> Unit
            RevealDemoItem.ABOUT -> {
                val path = Path().apply {
                    moveTo(size.width * 0.12f, size.height * 0.2f)
                    lineTo(size.width * 0.45f, size.height * 0.2f)
                    lineTo(size.width * 0.64f, size.height * 0.78f)
                    lineTo(size.width * 0.9f, size.height * 0.78f)
                }
                drawPath(path, color, style = stroke)
            }
            RevealDemoItem.PORTFOLIO -> {
                drawLine(
                    color = color,
                    start = Offset(size.width * 0.12f, center.y),
                    end = Offset(size.width * 0.88f, center.y),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
                drawLine(color, Offset(size.width * 0.12f, center.y), Offset(size.width * 0.3f, size.height * 0.32f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.12f, center.y), Offset(size.width * 0.3f, size.height * 0.68f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.88f, center.y), Offset(size.width * 0.7f, size.height * 0.32f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.88f, center.y), Offset(size.width * 0.7f, size.height * 0.68f), strokeWidth, StrokeCap.Round)
            }
            RevealDemoItem.CONTACT -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(size.width * 0.08f, size.height * 0.16f),
                    size = Size(size.width * 0.84f, size.height * 0.68f),
                    cornerRadius = CornerRadius(2.5.dp.toPx()),
                    style = stroke,
                )
                repeat(3) { column ->
                    repeat(2) { row ->
                        drawCircle(
                            color = color,
                            radius = 1.15.dp.toPx(),
                            center = Offset(
                                x = size.width * (0.32f + column * 0.18f),
                                y = size.height * (0.38f + row * 0.22f),
                            ),
                        )
                    }
                }
            }
        }
    }
}

private enum class RevealDemoItem(val label: String) {
    HOME("Home"),
    ABOUT("About"),
    PORTFOLIO("Portfolio"),
    CONTACT("Contact"),
}
