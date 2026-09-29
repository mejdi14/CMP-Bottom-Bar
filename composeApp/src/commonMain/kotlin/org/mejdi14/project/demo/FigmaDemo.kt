package org.mejdi14.project.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.mejdi14.figma.bottombar.FigmaBarConfig
import org.mejdi14.figma.bottombar.FigmaBarState
import org.mejdi14.figma.bottombar.FigmaBottomBar
import org.mejdi14.project.data.figmaDemoGroups
import org.mejdi14.project.data.figmaDemoMenuOptions
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState

@Composable
fun FigmaDemo(modifier: Modifier = Modifier) {
    var palette by remember { mutableStateOf("Light") }
    var itemSize by remember { mutableStateOf(38f) }
    var iconSize by remember { mutableStateOf(20f) }
    var groupSpacing by remember { mutableStateOf(8f) }
    var lastAction by remember { mutableStateOf("Move selected") }
    var activeTool by remember { mutableStateOf("Move") }
    var activeMode by remember { mutableStateOf("Design") }
    var hoveredTool by remember { mutableStateOf<String?>(null) }
    var selectedMenuOptions by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var settingsVisible by remember { mutableStateOf(false) }
    var visibilityAnimation by remember {
        mutableStateOf(BottomBarVisibilityAnimation.FADE_SLIDE)
    }
    val state = remember { FigmaBarState(mapOf(0 to 0, 1 to 1)) }
    val visibilityState = rememberBottomBarVisibilityState()
    val baseConfig = if (palette == "Light") FigmaBarConfig.light() else FigmaBarConfig()
    val demoBackground = if (palette == "Light") Color(0xFFD8D8D8) else Color(0xFF202020)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(demoBackground),
    ) {
        FigmaWorkspace(
            palette = palette,
            activeTool = activeTool,
            activeMode = activeMode,
            hoveredTool = hoveredTool,
            lastAction = lastAction,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = itemSize.dp + 64.dp),
        )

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
                label = "Palette",
                options = listOf("Light", "Dark"),
                selected = palette,
                onSelected = { palette = it },
            )
            PlaygroundSlider(
                label = "Item size",
                value = itemSize,
                valueRange = 34f..46f,
                onValueChange = {
                    itemSize = it
                    iconSize = iconSize.coerceAtMost(it)
                },
            )
            PlaygroundSlider(
                label = "Icon size",
                value = iconSize,
                valueRange = 17f..24f,
                onValueChange = { iconSize = it.coerceAtMost(itemSize) },
            )
            PlaygroundSlider(
                label = "Group spacing",
                value = groupSpacing,
                valueRange = 4f..14f,
                onValueChange = { groupSpacing = it },
            )
            Text(
                text = "Last action: $lastAction",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF52525B),
            )
            Text(
                text = "Inspired by Figma’s toolbar. Figma is a trademark of Figma, Inc. This project is not affiliated with Figma.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF71717A),
            )
        }

        FigmaBottomBar(
            groups = figmaDemoGroups,
            state = state,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 24.dp),
            config = baseConfig.copy(
                itemSize = itemSize.dp,
                iconSize = iconSize.dp,
                groupSpacing = groupSpacing.dp,
            ),
            visibilityState = visibilityState,
            visibilityConfig = BottomBarVisibilityConfig(animation = visibilityAnimation),
            onItemClick = { item, position ->
                val label = item.icon.contentDescription.orEmpty()
                if (position.groupIndex == 0) activeTool = label else activeMode = label
                lastAction = "$label selected"
            },
            onItemHover = { item, _, hovered ->
                val label = item.icon.contentDescription.orEmpty()
                hoveredTool = if (hovered) label else hoveredTool.takeUnless { it == label }
            },
            onMenuClick = { item, _ ->
                lastAction = "Opened ${item.icon.contentDescription.orEmpty()} options"
            },
            onMenuHover = { item, _, hovered ->
                val label = "${item.icon.contentDescription.orEmpty()} options"
                hoveredTool = if (hovered) label else hoveredTool.takeUnless { it == label }
            },
            menuContent = { item, position ->
                val options = figmaDemoMenuOptions[item.icon.contentDescription].orEmpty()
                options.forEachIndexed { optionIndex, option ->
                    val selected = selectedMenuOptions[position.flatIndex] == optionIndex ||
                        selectedMenuOptions[position.flatIndex] == null && optionIndex == 0
                    DropdownMenuItem(
                        modifier = Modifier.widthIn(min = 190.dp),
                        text = { Text(option.label) },
                        leadingIcon = {
                            if (selected) {
                                Text("✓", color = contentColor)
                            } else {
                                Icon(
                                    painter = painterResource(option.icon),
                                    contentDescription = null,
                                )
                            }
                        },
                        trailingIcon = { Text(option.shortcut) },
                        colors = MenuDefaults.itemColors(
                            textColor = contentColor,
                            leadingIconColor = contentColor,
                            trailingIconColor = Color(0xFFB3B3B3),
                        ),
                        onClick = {
                            selectedMenuOptions = selectedMenuOptions +
                                (position.flatIndex to optionIndex)
                            state.select(position.groupIndex, position.itemIndex)
                            if (position.groupIndex == 0) activeTool = option.label
                            lastAction = "${option.label} selected"
                            dismiss()
                        },
                    )
                }
            },
        )
    }
}

@Composable
private fun FigmaWorkspace(
    palette: String,
    activeTool: String,
    activeMode: String,
    hoveredTool: String?,
    lastAction: String,
    modifier: Modifier = Modifier,
) {
    val dark = palette == "Dark"
    val gridColor = if (dark) Color(0xFF353535) else Color(0xFFC5C5C5)
    val chromeColor = if (dark) Color(0xFFE5E5E5) else Color(0xFF333333)
    val secondaryColor = if (dark) Color(0xFF9B9B9B) else Color(0xFF6F6F6F)
    val artboardColor = if (dark) Color(0xFF303030) else Color.White
    val artboardText = if (dark) Color(0xFFF3F3F3) else Color(0xFF202124)
    val cardColor = if (dark) Color(0xFF3A3A3A) else Color(0xFFF4F4F4)
    val selectionColor = Color(0xFF0D99FF)

    BoxWithConstraints(modifier) {
        val compact = maxWidth < 620.dp || maxHeight < 500.dp
        val artboardWidth = if (compact) 286.dp else 560.dp
        val artboardHeight = if (compact) 248.dp else 330.dp

        Canvas(Modifier.fillMaxSize()) {
            val spacing = 24.dp.toPx()
            val radius = 1.dp.toPx()
            var x = spacing / 2f
            while (x < size.width) {
                var y = spacing / 2f
                while (y < size.height) {
                    drawCircle(gridColor, radius, center = androidx.compose.ui.geometry.Offset(x, y))
                    y += spacing
                }
                x += spacing
            }
        }

        if (compact) {
            Text(
                text = "$activeMode · 100%",
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(artboardColor, RoundedCornerShape(9.dp))
                    .border(1.dp, gridColor, RoundedCornerShape(9.dp))
                    .padding(horizontal = 11.dp, vertical = 7.dp),
                style = MaterialTheme.typography.labelMedium,
                color = chromeColor,
            )
        } else {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(start = 142.dp, top = 18.dp, end = 22.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Toolbar playground",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = chromeColor,
                    )
                    Text(
                        text = "Drafts / Landing concept",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryColor,
                    )
                }
                Text(
                    text = "$activeMode · 100%",
                    modifier = Modifier
                        .background(artboardColor, RoundedCornerShape(9.dp))
                        .border(1.dp, gridColor, RoundedCornerShape(9.dp))
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = chromeColor,
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 42.dp)
                .width(artboardWidth)
                .height(artboardHeight)
                .shadow(18.dp, RoundedCornerShape(4.dp))
                .background(artboardColor, RoundedCornerShape(4.dp))
                .border(1.dp, gridColor, RoundedCornerShape(4.dp))
                .padding(if (compact) 18.dp else 28.dp),
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 22.dp else 28.dp)
                            .background(selectionColor, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "F",
                            color = Color.White,
                            fontSize = if (compact) 10.sp else 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Text(
                        text = "Frame Studio",
                        modifier = Modifier.padding(start = 9.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = artboardText,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = activeTool,
                        modifier = Modifier
                            .background(selectionColor.copy(alpha = 0.12f), RoundedCornerShape(7.dp))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = selectionColor,
                    )
                }

                Spacer(Modifier.height(if (compact) 20.dp else 30.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (compact) 1f else 0.78f)
                        .border(1.5.dp, selectionColor, RoundedCornerShape(2.dp))
                        .padding(if (compact) 10.dp else 14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "Make room for better ideas.",
                            color = artboardText,
                            fontSize = if (compact) 17.sp else 25.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "A focused canvas for thoughtful products and playful experiments.",
                            color = secondaryColor,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                Spacer(Modifier.height(if (compact) 14.dp else 22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
                ) {
                    listOf("Explore", "Shape", "Share").forEachIndexed { index, label ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .height(if (compact) 58.dp else 76.dp)
                                .background(
                                    if (index == 0) selectionColor.copy(alpha = 0.14f) else cardColor,
                                    RoundedCornerShape(8.dp),
                                )
                                .padding(if (compact) 9.dp else 12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                Modifier
                                    .size(if (compact) 10.dp else 13.dp)
                                    .background(
                                        if (index == 0) selectionColor else secondaryColor,
                                        CircleShape,
                                    ),
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = artboardText,
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = hoveredTool?.let { "Previewing $it" } ?: lastAction,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .background(artboardColor, RoundedCornerShape(10.dp))
                .border(1.dp, gridColor, RoundedCornerShape(10.dp))
                .padding(horizontal = 13.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = chromeColor,
        )
    }
}
