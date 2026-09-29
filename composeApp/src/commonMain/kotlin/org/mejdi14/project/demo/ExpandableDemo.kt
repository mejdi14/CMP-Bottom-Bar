package org.mejdi14.project.demo

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState
import org.mejdi14.expandable.bottombar.ExpandableBarConfig
import org.mejdi14.expandable.bottombar.ExpandableBarItemVisualState
import org.mejdi14.expandable.bottombar.ExpandableBottomBar
import org.mejdi14.expandable.bottombar.rememberExpandableBarState

@Composable
fun ExpandableDemo(modifier: Modifier = Modifier) {
    var darkMode by remember { mutableStateOf(true) }
    var settingsVisible by remember { mutableStateOf(false) }
    var itemHeight by remember { mutableStateOf(34f) }
    var panelWidth by remember { mutableStateOf(264f) }
    var animationDuration by remember { mutableStateOf(220f) }
    var framework by remember { mutableStateOf("Compose") }
    var glassmorphism by remember { mutableStateOf(true) }
    var innerShadows by remember { mutableStateOf(true) }
    var filmGrain by remember { mutableStateOf(false) }
    var dynamicGlow by remember { mutableStateOf(false) }
    var springPhysics by remember { mutableStateOf(true) }
    var hoverScale by remember { mutableStateOf(true) }
    var infiniteLoop by remember { mutableStateOf(false) }
    var tailwind by remember { mutableStateOf(true) }
    var framerMotion by remember { mutableStateOf(true) }
    var gsap by remember { mutableStateOf(false) }
    var visibilityAnimation by remember {
        mutableStateOf(BottomBarVisibilityAnimation.FADE_SLIDE)
    }
    val barState = rememberExpandableBarState()
    val visibilityState = rememberBottomBarVisibilityState()
    val backgroundColor by animateColorAsState(
        if (darkMode) Color(0xFF09090B) else Color(0xFFF1F2F4),
    )
    val baseConfig = if (darkMode) ExpandableBarConfig() else ExpandableBarConfig.light()
    val config = baseConfig.copy(
        itemHeight = itemHeight.dp,
        panelWidth = panelWidth.dp,
        contentAnimationMillis = animationDuration.toInt(),
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
    ) {
        PlaygroundSettings(
            visible = settingsVisible,
            onVisibleChange = { settingsVisible = it },
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 84.dp),
        ) {
            PlaygroundVisibilityControls(
                state = visibilityState,
                animation = visibilityAnimation,
                onAnimationChange = { visibilityAnimation = it },
            )
            PlaygroundOptions(
                label = "Palette",
                options = listOf("Dark", "Light"),
                selected = if (darkMode) "Dark" else "Light",
                onSelected = { darkMode = it == "Dark" },
            )
            PlaygroundOptions(
                label = "Panel",
                options = listOf("Collapsed") + MorphingDemoSection.entries.map(MorphingDemoSection::label),
                selected = if (barState.isExpanded) {
                    MorphingDemoSection.entries[barState.selectedIndex ?: 0].label
                } else {
                    "Collapsed"
                },
                onSelected = { selection ->
                    if (selection == "Collapsed") {
                        barState.collapse()
                    } else {
                        barState.select(MorphingDemoSection.entries.indexOfFirst { it.label == selection })
                    }
                },
            )
            PlaygroundSlider(
                label = "Item height",
                value = itemHeight,
                valueRange = 30f..44f,
                onValueChange = { itemHeight = it },
            )
            PlaygroundSlider(
                label = "Panel width",
                value = panelWidth,
                valueRange = 224f..310f,
                onValueChange = { panelWidth = it },
            )
            PlaygroundSlider(
                label = "Animation",
                value = animationDuration,
                valueRange = 120f..420f,
                onValueChange = { animationDuration = it },
                valueText = "${animationDuration.toInt()} ms",
            )
        }

        ExpandableBottomBar(
            items = MorphingDemoSection.entries,
            state = barState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 28.dp),
            config = config,
            visibilityState = visibilityState,
            visibilityConfig = BottomBarVisibilityConfig(animation = visibilityAnimation),
            key = MorphingDemoSection::name,
            label = MorphingDemoSection::label,
            panelWidth = { section, _ ->
                when (section) {
                    MorphingDemoSection.TEXTURE -> (panelWidth + 10f).dp
                    MorphingDemoSection.EXPORT -> (panelWidth + 24f).dp
                    else -> panelWidth.dp
                }
            },
            iconContent = { section, visualState ->
                MorphingDemoIcon(section, visualState)
            },
            panelContent = { section, _ ->
                when (section) {
                    MorphingDemoSection.PALETTE -> MorphingStylePanel(config)
                    MorphingDemoSection.TEXTURE -> MorphingEffectsPanel(
                        config = config,
                        glassmorphism = glassmorphism,
                        onGlassmorphismChange = { glassmorphism = it },
                        innerShadows = innerShadows,
                        onInnerShadowsChange = { innerShadows = it },
                        filmGrain = filmGrain,
                        onFilmGrainChange = { filmGrain = it },
                        dynamicGlow = dynamicGlow,
                        onDynamicGlowChange = { dynamicGlow = it },
                    )
                    MorphingDemoSection.RHYTHM -> MorphingMotionPanel(
                        config = config,
                        springPhysics = springPhysics,
                        onSpringPhysicsChange = { springPhysics = it },
                        hoverScale = hoverScale,
                        onHoverScaleChange = { hoverScale = it },
                        infiniteLoop = infiniteLoop,
                        onInfiniteLoopChange = { infiniteLoop = it },
                    )
                    MorphingDemoSection.EXPORT -> MorphingCodePanel(
                        config = config,
                        framework = framework,
                        onFrameworkChange = { framework = it },
                        tailwind = tailwind,
                        onTailwindChange = { tailwind = it },
                        framerMotion = framerMotion,
                        onFramerMotionChange = { framerMotion = it },
                        gsap = gsap,
                        onGsapChange = { gsap = it },
                    )
                    MorphingDemoSection.DISPLAY -> MorphingThemePanel(
                        config = config,
                        darkMode = darkMode,
                        onDarkModeChange = { darkMode = it },
                    )
                }
            },
        )
    }
}

@Composable
private fun MorphingStylePanel(config: ExpandableBarConfig) {
    MorphingPanelRow(
        label = "Accent Set",
        glyph = 0,
        config = config,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf(Color(0xFFDCEBFF), Color(0xFF168A78), Color(0xFF22C98D)).forEach { color ->
                Box(
                    Modifier
                        .size(16.dp)
                        .background(color, RoundedCornerShape(8.dp)),
                )
            }
        }
    }
    MorphingPanelRow(
        label = "Type Scale",
        glyph = 1,
        config = config,
        showDivider = false,
    ) {
        Text(
            text = "Inter / 500",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = config.contentColor,
        )
    }
}

@Composable
private fun MorphingEffectsPanel(
    config: ExpandableBarConfig,
    glassmorphism: Boolean,
    onGlassmorphismChange: (Boolean) -> Unit,
    innerShadows: Boolean,
    onInnerShadowsChange: (Boolean) -> Unit,
    filmGrain: Boolean,
    onFilmGrainChange: (Boolean) -> Unit,
    dynamicGlow: Boolean,
    onDynamicGlowChange: (Boolean) -> Unit,
) {
    val rows = listOf(
        MorphingToggleRow("Frosted Surface", 2, glassmorphism, onGlassmorphismChange),
        MorphingToggleRow("Soft Inset", 3, innerShadows, onInnerShadowsChange),
        MorphingToggleRow("Paper Grain", 4, filmGrain, onFilmGrainChange),
        MorphingToggleRow("Edge Bloom", 5, dynamicGlow, onDynamicGlowChange),
    )
    MorphingToggleRows(rows, config)
}

@Composable
private fun MorphingMotionPanel(
    config: ExpandableBarConfig,
    springPhysics: Boolean,
    onSpringPhysicsChange: (Boolean) -> Unit,
    hoverScale: Boolean,
    onHoverScaleChange: (Boolean) -> Unit,
    infiniteLoop: Boolean,
    onInfiniteLoopChange: (Boolean) -> Unit,
) {
    val rows = listOf(
        MorphingToggleRow("Elastic Response", 6, springPhysics, onSpringPhysicsChange),
        MorphingToggleRow("Pointer Lift", 7, hoverScale, onHoverScaleChange),
        MorphingToggleRow("Ambient Loop", 8, infiniteLoop, onInfiniteLoopChange),
    )
    MorphingToggleRows(rows, config)
}

@Composable
private fun MorphingCodePanel(
    config: ExpandableBarConfig,
    framework: String,
    onFrameworkChange: (String) -> Unit,
    tailwind: Boolean,
    onTailwindChange: (Boolean) -> Unit,
    framerMotion: Boolean,
    onFramerMotionChange: (Boolean) -> Unit,
    gsap: Boolean,
    onGsapChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(config.hoverContainerColor, RoundedCornerShape(8.dp))
            .padding(3.dp),
    ) {
        listOf("Compose", "SwiftUI").forEach { option ->
            val selected = framework == option
            Text(
                text = option,
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (selected) config.selectedContainerColor else Color.Transparent,
                        RoundedCornerShape(6.dp),
                    )
                    .clickable { onFrameworkChange(option) }
                    .padding(vertical = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) config.contentColor else config.secondaryContentColor,
                textAlign = TextAlign.Center,
            )
        }
    }
    Spacer(Modifier.height(7.dp))
    MorphingToggleRows(
        rows = listOf(
            MorphingToggleRow("Vector Assets", 9, tailwind, onTailwindChange),
            MorphingToggleRow("Design Tokens", 10, framerMotion, onFramerMotionChange),
            MorphingToggleRow("Motion Specs", 11, gsap, onGsapChange),
        ),
        config = config,
    )
}

@Composable
private fun MorphingThemePanel(
    config: ExpandableBarConfig,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
) {
    MorphingPanelRow(
        label = "Dark Canvas",
        glyph = 12,
        config = config,
        showDivider = false,
    ) {
        MorphingDemoToggle(
            checked = darkMode,
            onCheckedChange = onDarkModeChange,
            config = config,
        )
    }
}

@Composable
private fun MorphingToggleRows(
    rows: List<MorphingToggleRow>,
    config: ExpandableBarConfig,
) {
    rows.forEachIndexed { index, row ->
        MorphingPanelRow(
            label = row.label,
            glyph = row.glyph,
            config = config,
            showDivider = index != rows.lastIndex,
        ) {
            MorphingDemoToggle(
                checked = row.checked,
                onCheckedChange = row.onCheckedChange,
                config = config,
            )
        }
    }
}

@Composable
private fun MorphingPanelRow(
    label: String,
    glyph: Int,
    config: ExpandableBarConfig,
    showDivider: Boolean = true,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MorphingPanelGlyph(
            glyph = glyph,
            color = config.secondaryContentColor,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = label,
            modifier = Modifier.padding(start = 10.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = config.contentColor,
        )
        Spacer(Modifier.weight(1f))
        trailing()
    }
    if (showDivider) {
        HorizontalDivider(color = config.dividerColor)
    }
}

@Composable
private fun MorphingDemoToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    config: ExpandableBarConfig,
) {
    val knobOffset by animateDpAsState(if (checked) 14.dp else 2.dp)
    Box(
        modifier = Modifier
            .width(30.dp)
            .height(18.dp)
            .background(
                if (checked) Color(0xFF2E7CF6) else config.dividerColor,
                RoundedCornerShape(9.dp),
            )
            .clickable { onCheckedChange(!checked) },
    ) {
        Box(
            Modifier
                .offset(x = knobOffset, y = 2.dp)
                .size(14.dp)
                .background(Color.White, RoundedCornerShape(7.dp)),
        )
    }
}

@Composable
private fun MorphingDemoIcon(
    section: MorphingDemoSection,
    visualState: ExpandableBarItemVisualState,
) {
    Canvas(Modifier.fillMaxSize()) {
        val color = visualState.contentColor
        val stroke = Stroke(width = 1.45.dp.toPx(), cap = StrokeCap.Round)
        when (section) {
            MorphingDemoSection.PALETTE -> {
                drawCircle(color, radius = size.minDimension * 0.18f, center = Offset(size.width * 0.31f, size.height * 0.34f), style = stroke)
                drawCircle(color, radius = size.minDimension * 0.18f, center = Offset(size.width * 0.69f, size.height * 0.34f), style = stroke)
                drawCircle(color, radius = size.minDimension * 0.18f, center = Offset(center.x, size.height * 0.7f), style = stroke)
                drawLine(color, Offset(size.width * 0.42f, size.height * 0.46f), Offset(size.width * 0.5f, size.height * 0.57f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.58f, size.height * 0.46f), Offset(size.width * 0.5f, size.height * 0.57f), stroke.width, StrokeCap.Round)
            }
            MorphingDemoSection.TEXTURE -> {
                repeat(2) { column ->
                    repeat(2) { row ->
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(
                                x = size.width * (0.12f + column * 0.45f),
                                y = size.height * (0.12f + row * 0.45f),
                            ),
                            size = androidx.compose.ui.geometry.Size(size.width * 0.31f, size.height * 0.31f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx()),
                            style = stroke,
                        )
                    }
                }
            }
            MorphingDemoSection.RHYTHM -> {
                val path = Path().apply {
                    moveTo(size.width * 0.08f, size.height * 0.62f)
                    cubicTo(size.width * 0.24f, size.height * 0.14f, size.width * 0.38f, size.height * 0.14f, center.x, size.height * 0.62f)
                    cubicTo(size.width * 0.62f, size.height * 0.94f, size.width * 0.78f, size.height * 0.94f, size.width * 0.92f, size.height * 0.38f)
                }
                drawPath(path, color, style = stroke)
            }
            MorphingDemoSection.EXPORT -> {
                drawLine(color, Offset(center.x, size.height * 0.08f), Offset(center.x, size.height * 0.62f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(center.x, size.height * 0.08f), Offset(size.width * 0.31f, size.height * 0.28f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(center.x, size.height * 0.08f), Offset(size.width * 0.69f, size.height * 0.28f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.16f, size.height * 0.61f), Offset(size.width * 0.16f, size.height * 0.86f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.16f, size.height * 0.86f), Offset(size.width * 0.84f, size.height * 0.86f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.84f, size.height * 0.86f), Offset(size.width * 0.84f, size.height * 0.61f), stroke.width, StrokeCap.Round)
            }
            MorphingDemoSection.DISPLAY -> {
                drawCircle(color, radius = size.minDimension * 0.23f, center = center, style = stroke)
                repeat(8) { index ->
                    val angle = index * kotlin.math.PI.toFloat() / 4f
                    val startRadius = size.minDimension * 0.35f
                    val endRadius = size.minDimension * 0.46f
                    drawLine(
                        color = color,
                        start = Offset(center.x + kotlin.math.cos(angle) * startRadius, center.y + kotlin.math.sin(angle) * startRadius),
                        end = Offset(center.x + kotlin.math.cos(angle) * endRadius, center.y + kotlin.math.sin(angle) * endRadius),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun MorphingPanelGlyph(
    glyph: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val strokeWidth = 1.15.dp.toPx()
        val inset = (glyph % 4) * size.minDimension * 0.045f
        when (glyph % 4) {
            0 -> {
                drawCircle(color, radius = size.minDimension * 0.32f - inset, style = Stroke(strokeWidth))
                drawCircle(color, radius = 1.dp.toPx(), center = center)
            }
            1 -> {
                drawRect(
                    color = color,
                    topLeft = Offset(size.width * 0.18f, size.height * 0.18f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.24f, size.height * 0.24f),
                    style = Stroke(strokeWidth),
                )
                drawRect(
                    color = color,
                    topLeft = Offset(size.width * 0.58f, size.height * 0.58f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.24f, size.height * 0.24f),
                    style = Stroke(strokeWidth),
                )
            }
            2 -> {
                drawLine(color, Offset(center.x, size.height * 0.1f), Offset(center.x, size.height * 0.9f), strokeWidth, StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.1f, center.y), Offset(size.width * 0.9f, center.y), strokeWidth, StrokeCap.Round)
            }
            else -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(size.width * 0.16f, size.height * 0.22f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.68f, size.height * 0.56f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
                    style = Stroke(strokeWidth),
                )
            }
        }
    }
}

private data class MorphingToggleRow(
    val label: String,
    val glyph: Int,
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit,
)

private enum class MorphingDemoSection(val label: String) {
    PALETTE("Palette"),
    TEXTURE("Texture"),
    RHYTHM("Rhythm"),
    EXPORT("Export"),
    DISPLAY("Display"),
}
