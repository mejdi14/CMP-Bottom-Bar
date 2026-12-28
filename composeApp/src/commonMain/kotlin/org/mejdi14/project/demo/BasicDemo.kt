package org.mejdi14.project.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import basic.mejdi14.component.bottombar.BasicBottomBar
import basic.mejdi14.component.data.BasicBarBadge
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicBarDockConfig
import basic.mejdi14.component.data.BasicBarIconStyle
import basic.mejdi14.component.data.BasicBarPosition
import basic.mejdi14.component.data.rememberBasicBarDockState
import basic.mejdi14.component.data.rememberBasicBarState
import org.mejdi14.core.bottombar.indicator.BottomBarIndicatorConfig
import org.mejdi14.core.bottombar.indicator.BottomBarIndicatorPosition
import org.mejdi14.core.bottombar.indicator.BottomBarIndicatorShape
import org.mejdi14.core.bottombar.tooltip.MorphTooltipConfig
import org.mejdi14.core.bottombar.tooltip.MorphTooltipHost
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.rememberSaveableBottomBarVisibilityState
import org.mejdi14.project.data.basicDemoItems

@Composable
fun BasicDemo(modifier: Modifier = Modifier) {
    var itemSize by remember { mutableStateOf(55f) }
    var itemSpacing by remember { mutableStateOf(3f) }
    var indicatorShape by remember { mutableStateOf(BottomBarIndicatorShape.LINE) }
    var indicatorPosition by remember { mutableStateOf(BottomBarIndicatorPosition.END) }
    var tooltip by remember { mutableStateOf("Morph") }
    var dockEnabled by rememberSaveable { mutableStateOf(true) }
    val dockState = rememberBasicBarDockState(BasicBarPosition.HorizontalBottom)
    val barPosition = dockState.position
    var settingsVisible by remember { mutableStateOf(false) }
    var visibilityAnimation by remember {
        mutableStateOf(BottomBarVisibilityAnimation.FADE_SLIDE)
    }
    val visibilityState = rememberSaveableBottomBarVisibilityState()

    val state = rememberBasicBarState(initialSelectedKey = "home")
    var unread by rememberSaveable { mutableStateOf(true) }
    val items = remember(unread) {
        basicDemoItems.take(5).map { item ->
            item.copy(
                badge = if (item.key == "papers" && unread) BasicBarBadge("3 unread papers", "3") else null,
                backgroundColor = Color(0xFF27272A),
                selectedBackgroundColor = Color(0xFF52525B),
            )
        }
    }
    val destination = items.firstOrNull { it.key == state.selectedKey }?.icon?.contentDescription.orEmpty()
    val hint = if (tooltip == "Classic") "Hover over an icon." else "Hover or use Tab to move the tooltip."
    val barAlignment = when (barPosition) {
        BasicBarPosition.HorizontalBottom -> Alignment.BottomCenter
        BasicBarPosition.HorizontalTop -> Alignment.TopCenter
        BasicBarPosition.VerticalLeft -> Alignment.CenterStart
        BasicBarPosition.VerticalRight -> Alignment.CenterEnd
    }

    Box(modifier.fillMaxSize().background(Color(0xFFF7F4EE))) {
        // Docking places the bar itself, so it gets the whole demo area to move around in.
        val barModifier = if (dockEnabled) Modifier.fillMaxSize() else Modifier.align(barAlignment)
        Text(
            text = "$destination\n$hint",
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 70.dp),
            color = Color(0xFF666158),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
        )
        MorphTooltipHost(
            modifier = Modifier.fillMaxSize().padding(top = 68.dp),
            enabled = tooltip != "Classic",
            visible = visibilityState.isVisible && !dockState.isDragging && !settingsVisible,
            config = MorphTooltipConfig(reducedMotion = tooltip == "Reduced"),
        ) {
            BasicBottomBar(
                items = items,
                state = state,
                modifier = barModifier,
                config = BasicBarConfig(
                    itemSize = itemSize.dp,
                    outerPadding = 7.dp,
                    contentPadding = 4.dp,
                    itemSpacing = itemSpacing.dp,
                    position = barPosition,
                    shape = RoundedCornerShape(14.dp),
                    containerColor = Color(0xFF18181B),
                    hoverColor = Color(0xFF3F3F46),
                    iconStyle = BasicBarIconStyle(
                        tint = Color(0xFFA1A1AA),
                        selectedTint = Color.White,
                    ),
                    indicator = BottomBarIndicatorConfig(
                        shapeType = indicatorShape,
                        position = indicatorPosition,
                        thickness = 4.dp,
                        color = Color.White,
                    ),
                    dock = if (dockEnabled) BasicBarDockConfig(positions = BasicBarPosition.entries.toSet()) else null,
                ),
                dockState = dockState,
                visibilityState = visibilityState,
                visibilityConfig = BottomBarVisibilityConfig(animation = visibilityAnimation),
            ) { item, _ ->
                if (item.key == "papers") unread = false
            }
        }
        PlaygroundSettings(
            visible = settingsVisible,
            onVisibleChange = { settingsVisible = it },
            modifier = Modifier
                .align(Alignment.Center)
                .padding(
                    top = if (barPosition == BasicBarPosition.HorizontalTop) 148.dp else 68.dp,
                    bottom = if (barPosition == BasicBarPosition.HorizontalBottom) 76.dp else 8.dp,
                ),
        ) {
            PlaygroundOptions(
                label = "Papers badge",
                options = listOf("Unread", "Read"),
                selected = if (unread) "Unread" else "Read",
                onSelected = { unread = it == "Unread" },
            )
            PlaygroundOptions(
                label = "Tooltip",
                options = listOf("Classic", "Morph", "Reduced"),
                selected = tooltip,
                onSelected = { tooltip = it },
            )
            PlaygroundOptions(
                label = "Bar position",
                options = listOf("Bottom", "Top", "Left", "Right"),
                selected = barPosition.label,
                onSelected = { dockState.dockTo(it.toBarPosition()) },
            )
            PlaygroundVisibilityControls(
                state = visibilityState,
                animation = visibilityAnimation,
                onAnimationChange = { visibilityAnimation = it },
            )
            PlaygroundSlider(
                label = "Item size",
                value = itemSize,
                valueRange = 55f..68f,
                onValueChange = { itemSize = it },
            )
            PlaygroundSlider(
                label = "Item spacing",
                value = itemSpacing,
                valueRange = 2f..18f,
                onValueChange = { itemSpacing = it },
            )
            PlaygroundOptions(
                label = "Indicator",
                options = listOf("Line", "Dot", "Square", "Circle"),
                selected = indicatorShape.label,
                onSelected = { indicatorShape = it.toIndicatorShape() },
            )
            PlaygroundOptions(
                label = "Indicator side",
                options = listOf("Start", "End"),
                selected = indicatorPosition.label,
                onSelected = {
                    indicatorPosition = if (it == "Start") {
                        BottomBarIndicatorPosition.START
                    } else {
                        BottomBarIndicatorPosition.END
                    }
                },
            )
            PlaygroundOptions(
                label = "Drag to dock (long-press the bar)",
                options = listOf("On", "Off"),
                selected = if (dockEnabled) "On" else "Off",
                onSelected = { dockEnabled = it == "On" },
            )
        }
    }
}

private val BottomBarIndicatorShape.label: String
    get() = name.lowercase().replaceFirstChar { it.uppercase() }

private fun String.toIndicatorShape(): BottomBarIndicatorShape = when (this) {
    "Dot" -> BottomBarIndicatorShape.DOT
    "Square" -> BottomBarIndicatorShape.SQUARE
    "Circle" -> BottomBarIndicatorShape.CIRCLE
    else -> BottomBarIndicatorShape.LINE
}

private val BottomBarIndicatorPosition.label: String
    get() = if (this == BottomBarIndicatorPosition.START) "Start" else "End"

private val BasicBarPosition.label: String
    get() = when (this) {
        BasicBarPosition.HorizontalTop -> "Top"
        BasicBarPosition.VerticalLeft -> "Left"
        BasicBarPosition.VerticalRight -> "Right"
        else -> "Bottom"
    }

private fun String.toBarPosition(): BasicBarPosition = when (this) {
    "Top" -> BasicBarPosition.HorizontalTop
    "Left" -> BasicBarPosition.VerticalLeft
    "Right" -> BasicBarPosition.VerticalRight
    else -> BasicBarPosition.HorizontalBottom
}
