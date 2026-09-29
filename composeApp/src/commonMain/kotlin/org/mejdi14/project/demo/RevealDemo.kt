package org.mejdi14.project.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.dp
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
    Canvas(modifier) {
        val strokeWidth = 1.6.dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        when (item) {
            RevealDemoItem.DISCOVER -> {
                val path = Path().apply {
                    moveTo(center.x, size.height * 0.08f)
                    lineTo(size.width * 0.59f, size.height * 0.4f)
                    lineTo(size.width * 0.92f, center.y)
                    lineTo(size.width * 0.59f, size.height * 0.6f)
                    lineTo(center.x, size.height * 0.92f)
                    lineTo(size.width * 0.41f, size.height * 0.6f)
                    lineTo(size.width * 0.08f, center.y)
                    lineTo(size.width * 0.41f, size.height * 0.4f)
                    close()
                }
                drawPath(path, color, style = stroke)
                drawCircle(color, radius = 1.1.dp.toPx(), center = center)
            }
            RevealDemoItem.CREATE -> {
                drawLine(color, Offset(size.width * 0.2f, size.height * 0.8f), Offset(size.width * 0.7f, size.height * 0.3f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.3f, size.height * 0.9f), Offset(size.width * 0.8f, size.height * 0.4f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.7f, size.height * 0.3f), Offset(size.width * 0.8f, size.height * 0.4f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.2f, size.height * 0.8f), Offset(size.width * 0.16f, size.height * 0.94f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.16f, size.height * 0.94f), Offset(size.width * 0.3f, size.height * 0.9f), strokeWidth, StrokeCap.Round)
            }
            RevealDemoItem.ORGANIZE -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(size.width * 0.08f, size.height * 0.12f),
                    size = Size(size.width * 0.58f, size.height * 0.58f),
                    cornerRadius = CornerRadius(2.5.dp.toPx()),
                    style = stroke,
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(size.width * 0.34f, size.height * 0.3f),
                    size = Size(size.width * 0.58f, size.height * 0.58f),
                    cornerRadius = CornerRadius(2.5.dp.toPx()),
                    style = stroke,
                )
            }
            RevealDemoItem.VAULT -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(size.width * 0.1f, size.height * 0.22f),
                    size = Size(size.width * 0.8f, size.height * 0.64f),
                    cornerRadius = CornerRadius(2.5.dp.toPx()),
                    style = stroke,
                )
                drawLine(color, Offset(size.width * 0.1f, size.height * 0.42f), Offset(size.width * 0.9f, size.height * 0.42f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.41f, size.height * 0.58f), Offset(size.width * 0.59f, size.height * 0.58f), strokeWidth, StrokeCap.Round)
            }
        }
    }
}

private enum class RevealDemoItem(val label: String) {
    DISCOVER("Discover"),
    CREATE("Create"),
    ORGANIZE("Organize"),
    VAULT("Vault"),
}
