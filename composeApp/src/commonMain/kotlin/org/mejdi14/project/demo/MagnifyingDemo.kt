package org.mejdi14.project.demo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState
import org.mejdi14.magnifying.bottombar.MagnifyingBarConfig
import org.mejdi14.magnifying.bottombar.MagnifyingBarItemVisualState
import org.mejdi14.magnifying.bottombar.MagnifyingBottomBar
import org.mejdi14.magnifying.bottombar.rememberMagnifyingBarState

@Composable
fun MagnifyingDemo(modifier: Modifier = Modifier) {
    var settingsVisible by remember { mutableStateOf(false) }
    var requestedItemSize by remember { mutableStateOf(52f) }
    var maxScale by remember { mutableStateOf(1.7f) }
    var effectWidth by remember { mutableStateOf(240f) }
    var spacing by remember { mutableStateOf(5f) }
    var glassOpacity by remember { mutableStateOf(0.78f) }
    var visibilityAnimation by remember { mutableStateOf(BottomBarVisibilityAnimation.FADE_SLIDE) }
    var openItems by remember { mutableStateOf(setOf(DockItem.ORBIT, DockItem.ATLAS)) }
    val state = rememberMagnifyingBarState()
    val visibilityState = rememberBottomBarVisibilityState()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF101830),
                        Color(0xFF1D2B4A),
                        Color(0xFF4C496D),
                    ),
                ),
            ),
    ) {
        val safeItemSize = minOf(
            requestedItemSize.dp,
            (maxWidth - 28.dp - spacing.dp * (DockItem.entries.size - 1)) /
                (DockItem.entries.size + (maxScale - 1f) * 2.5f),
        )

        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x668DC8FF), Color.Transparent),
                    center = Offset(size.width * 0.2f, size.height * 0.22f),
                    radius = size.minDimension * 0.55f,
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.2f, size.height * 0.22f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FF9BAE), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.72f),
                    radius = size.minDimension * 0.48f,
                ),
                radius = size.minDimension * 0.48f,
                center = Offset(size.width * 0.88f, size.height * 0.72f),
            )
            repeat(9) { index ->
                val y = size.height * (0.14f + index * 0.08f)
                drawLine(
                    color = Color.White.copy(alpha = 0.025f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y - size.height * 0.08f),
                    strokeWidth = 1f,
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 560.dp)
                .padding(horizontal = 30.dp, vertical = 130.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "A DESKTOP WITH GRAVITY",
                color = Color(0xFFF7F4FF),
                fontFamily = FontFamily.Serif,
                fontSize = 40.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = state.magnifiedIndex?.let { DockItem.entries[it].label }
                    ?: "Move across the dock and every tile responds to your momentum.",
                color = Color(0xFFCBD4E9),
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
                .padding(bottom = 108.dp),
        ) {
            PlaygroundVisibilityControls(
                state = visibilityState,
                animation = visibilityAnimation,
                onAnimationChange = { visibilityAnimation = it },
            )
            PlaygroundSlider(
                label = "Tile size",
                value = requestedItemSize,
                valueRange = 38f..64f,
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
                valueRange = 120f..340f,
                onValueChange = { effectWidth = it },
            )
            PlaygroundSlider(
                label = "Tile spacing",
                value = spacing,
                valueRange = 2f..12f,
                onValueChange = { spacing = it },
            )
            PlaygroundSlider(
                label = "Glass opacity",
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
                .padding(horizontal = 8.dp, vertical = 24.dp),
            config = MagnifyingBarConfig(
                baseItemSize = safeItemSize,
                maxScale = maxScale,
                effectWidth = effectWidth.dp,
                itemSpacing = spacing.dp,
                containerColor = Color(0xFF161821).copy(alpha = glassOpacity),
                borderColor = Color.White.copy(alpha = 0.16f),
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
            DockTile(item, visualState)
        }
    }
}

@Composable
private fun DockTile(item: DockItem, visualState: MagnifyingBarItemVisualState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(2.dp)
            .background(
                brush = Brush.linearGradient(listOf(item.topColor, item.bottomColor)),
                shape = RoundedCornerShape(14.dp),
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (visualState.magnified) 0.58f else 0.28f),
                shape = RoundedCornerShape(14.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        DockGlyph(
            item = item,
            modifier = Modifier.fillMaxSize(0.58f),
            color = Color.White.copy(alpha = 0.94f),
        )
    }
}

@Composable
private fun DockGlyph(item: DockItem, modifier: Modifier, color: Color) {
    Canvas(modifier) {
        val stroke = size.minDimension * 0.075f
        val center = Offset(size.width / 2f, size.height / 2f)
        when (item) {
            DockItem.ORBIT -> {
                drawCircle(color, size.minDimension * 0.23f, center, style = Stroke(stroke))
                drawOval(
                    color = color,
                    topLeft = Offset(size.width * 0.08f, size.height * 0.35f),
                    size = Size(size.width * 0.84f, size.height * 0.3f),
                    style = Stroke(stroke),
                )
                drawCircle(color, size.minDimension * 0.055f, Offset(size.width * 0.79f, size.height * 0.38f))
            }
            DockItem.CANVAS -> {
                drawRoundRect(
                    color,
                    Offset(size.width * 0.12f, size.height * 0.16f),
                    Size(size.width * 0.76f, size.height * 0.68f),
                    CornerRadius(stroke),
                    style = Stroke(stroke),
                )
                val path = Path().apply {
                    moveTo(size.width * 0.2f, size.height * 0.7f)
                    lineTo(size.width * 0.42f, size.height * 0.45f)
                    lineTo(size.width * 0.57f, size.height * 0.6f)
                    lineTo(size.width * 0.7f, size.height * 0.48f)
                    lineTo(size.width * 0.82f, size.height * 0.7f)
                }
                drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round))
                drawCircle(color, size.minDimension * 0.06f, Offset(size.width * 0.68f, size.height * 0.34f))
            }
            DockItem.PULSE -> {
                val path = Path().apply {
                    moveTo(size.width * 0.08f, center.y)
                    lineTo(size.width * 0.28f, center.y)
                    lineTo(size.width * 0.39f, size.height * 0.24f)
                    lineTo(size.width * 0.54f, size.height * 0.76f)
                    lineTo(size.width * 0.67f, center.y)
                    lineTo(size.width * 0.92f, center.y)
                }
                drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round))
            }
            DockItem.INBOX -> {
                drawRoundRect(
                    color,
                    Offset(size.width * 0.1f, size.height * 0.22f),
                    Size(size.width * 0.8f, size.height * 0.58f),
                    CornerRadius(stroke),
                    style = Stroke(stroke),
                )
                drawLine(color, Offset(size.width * 0.14f, size.height * 0.3f), center, stroke, StrokeCap.Round)
                drawLine(color, center, Offset(size.width * 0.86f, size.height * 0.3f), stroke, StrokeCap.Round)
            }
            DockItem.ATLAS -> {
                drawCircle(color, size.minDimension * 0.36f, center, style = Stroke(stroke))
                drawOval(
                    color = color,
                    topLeft = Offset(size.width * 0.34f, size.height * 0.14f),
                    size = Size(size.width * 0.32f, size.height * 0.72f),
                    style = Stroke(stroke),
                )
                drawLine(color, Offset(size.width * 0.14f, center.y), Offset(size.width * 0.86f, center.y), stroke, StrokeCap.Round)
            }
            DockItem.PRISM -> {
                val path = Path().apply {
                    moveTo(center.x, size.height * 0.1f)
                    lineTo(size.width * 0.88f, size.height * 0.82f)
                    lineTo(size.width * 0.12f, size.height * 0.82f)
                    close()
                }
                drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round))
                drawLine(color, Offset(center.x, size.height * 0.1f), Offset(center.x, size.height * 0.82f), stroke, StrokeCap.Round)
            }
        }
    }
}

private enum class DockItem(
    val label: String,
    val topColor: Color,
    val bottomColor: Color,
) {
    ORBIT("Orbit", Color(0xFF6C8DFF), Color(0xFF3B4DB5)),
    CANVAS("Canvas", Color(0xFFFF8E9E), Color(0xFFC94E72)),
    PULSE("Pulse", Color(0xFFFFB65E), Color(0xFFD76F32)),
    INBOX("Inbox", Color(0xFF73D6C2), Color(0xFF268E8C)),
    ATLAS("Atlas", Color(0xFF79B6FF), Color(0xFF3971C8)),
    PRISM("Prism", Color(0xFFBD8AFF), Color(0xFF7448BD)),
}
