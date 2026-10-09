package org.mejdi14.project

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.mejdi14.project.demo.AztopiaDemo
import org.mejdi14.project.demo.BasicDemo
import org.mejdi14.project.demo.ExpandableDemo
import org.mejdi14.project.demo.FigmaDemo
import org.mejdi14.project.demo.GooeyDemo
import org.mejdi14.project.demo.GalleryDemo
import org.mejdi14.project.demo.GlassDemo
import org.mejdi14.project.demo.MagnifyingDemo
import org.mejdi14.project.demo.RevealDemo
import org.mejdi14.project.demo.TinyGlideDemo

@Composable
@Preview
fun App() {
    var destination by remember { mutableStateOf<DemoDestination?>(null) }

    MaterialTheme(colorScheme = DemoColorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = AppBackground,
        ) {
            val currentDestination = destination
            if (currentDestination == null) {
                DemoCatalog(onOpen = { destination = it })
            } else {
                DemoDetail(
                    destination = currentDestination,
                    onBack = { destination = null },
                )
            }
        }
    }
}

@Composable
private fun DemoCatalog(onOpen: (DemoDestination) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxWidth < 700.dp
        val horizontalPadding = when {
            maxWidth < 520.dp -> 20.dp
            maxWidth < 900.dp -> 36.dp
            else -> 64.dp
        }
        LazyColumn(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 1040.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                top = 24.dp,
                end = horizontalPadding,
                bottom = 56.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            item {
                CatalogHeader(compact = compact)
            }

            items(DemoDestination.entries, key = DemoDestination::name) { destination ->
                DemoCatalogItem(
                    destination = destination,
                    compact = compact,
                    onClick = { onOpen(destination) },
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 44.dp)
                        .border(1.dp, OutlineColor, RoundedCornerShape(18.dp))
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Built for Compose Multiplatform",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryText,
                    )
                    Text(
                        text = "Android · iOS · Desktop · Web",
                        style = MaterialTheme.typography.labelMedium,
                        color = TertiaryText,
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogHeader(compact: Boolean) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "CMP",
                    fontFamily = FontFamily.Serif,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText,
                )
                Text(
                    text = "BOTTOM BAR STUDIES",
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.6.sp,
                    color = TertiaryText,
                )
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .border(1.dp, OutlineColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "✦",
                    fontSize = 17.sp,
                    color = PrimaryText,
                )
            }
        }

        Spacer(Modifier.height(if (compact) 56.dp else 88.dp))

        Text(
            text = "Navigation,\nwith feeling.",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            color = PrimaryText,
            fontFamily = FontFamily.Serif,
            fontSize = if (compact) 46.sp else 60.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = if (compact) 47.sp else 61.sp,
            letterSpacing = (-1.1).sp,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Eleven bottom-bar studies, each with its own rhythm. Open one, tune it, and make it yours.",
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .widthIn(max = 620.dp),
            color = SecondaryText,
            fontSize = if (compact) 16.sp else 17.sp,
            lineHeight = 25.sp,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(if (compact) 20.dp else 24.dp))
    }
}

@Composable
private fun DemoCatalogItem(
    destination: DemoDestination,
    compact: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val titleOffset by animateDpAsState(if (hovered) 6.dp else 0.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        HorizontalDivider(color = OutlineColor)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = if (hovered) ItemSurface else Color.Transparent,
                    shape = RoundedCornerShape(14.dp),
                )
                .padding(
                    horizontal = if (compact) 10.dp else 16.dp,
                    vertical = if (compact) 22.dp else 28.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = (destination.ordinal + 1).toString().padStart(2, '0'),
                modifier = Modifier
                    .width(if (compact) 42.dp else 58.dp)
                    .align(Alignment.Top),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = if (hovered) PrimaryText else TertiaryText,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = titleOffset),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = destination.mood,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 1.15.sp,
                    color = TertiaryText,
                )
                Text(
                    text = destination.title,
                    fontFamily = FontFamily.Serif,
                    fontSize = if (compact) 27.sp else 32.sp,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryText,
                )
                Text(
                    text = destination.description,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp,
                    color = SecondaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Text(
                text = if (compact) "↗" else "OPEN  ↗",
                modifier = Modifier.padding(start = 14.dp),
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = if (compact) 0.sp else 1.sp,
                color = PrimaryText,
            )
        }
    }
}

@Composable
private fun DemoDetail(
    destination: DemoDestination,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppBackground)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onBack),
                color = ItemSurface,
                shape = CircleShape,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "‹",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText,
                    )
                }
            }

            Column(
                modifier = Modifier.padding(start = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = destination.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText,
                )
                Text(
                    text = destination.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        HorizontalDivider(color = OutlineColor)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            Text(
                text = destination.hint,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(28.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText,
            )

            when (destination) {
                DemoDestination.Basic -> BasicDemo(Modifier.fillMaxSize())
                DemoDestination.TinyGlide -> TinyGlideDemo(Modifier.fillMaxSize())
                DemoDestination.Aztopia -> AztopiaDemo(Modifier.fillMaxSize())
                DemoDestination.Expandable -> ExpandableDemo(Modifier.fillMaxSize())
                DemoDestination.Gooey -> GooeyDemo(Modifier.fillMaxSize())
                DemoDestination.Figma -> FigmaDemo(Modifier.fillMaxSize())
                DemoDestination.Gallery -> GalleryDemo(Modifier.fillMaxSize())
                DemoDestination.Reveal -> RevealDemo(Modifier.fillMaxSize())
                DemoDestination.Glass -> GlassDemo(Modifier.fillMaxSize())
                DemoDestination.Magnifying -> MagnifyingDemo(Modifier.fillMaxSize())
            }
        }
    }
}

private enum class DemoDestination(
    val title: String,
    val mood: String,
    val description: String,
    val hint: String,
) {
    Basic(
        title = "Basic",
        mood = "FOUNDATION · STEADY",
        description = "A flexible bar with multiple indicators and orientations.",
        hint = "Tune the bar, then select an item to test it.",
    ),
    TinyGlide(
        title = "Tiny Glide",
        mood = "PLAYFUL · UNFOLDING",
        description = "A selectable bottom bar that expands into balanced rows.",
        hint = "Tune the motion, then hover or tap an item.",
    ),
    Aztopia(
        title = "Aztopia",
        mood = "RADIAL · BLOOMING",
        description = "A centered action that expands into a circular menu.",
        hint = "Customize the actions, then open the circular menu.",
    ),
    Expandable(
        title = "Expandable",
        mood = "CONTEXTUAL · TRANSFORMING",
        description = "A compact toolbar that unfolds into a different control panel for every tool.",
        hint = "Select a tool, switch panels, and try every live control.",
    ),
    Gooey(
        title = "Gooey",
        mood = "FLUID · MERGING",
        description = "A fluid blurred selection treatment.",
        hint = "Shape the effect, then select a label.",
    ),
    Figma(
        title = "Figma Bottom Bar",
        mood = "TOOLS · PRECISE",
        description = "A compact grouped toolbar inspired by Figma.",
        hint = "Select a tool or mode, then try the light and dark palettes.",
    ),
    Gallery(
        title = "Gallery Spotlight",
        mood = "EDITORIAL · FOCUSED",
        description = "A scrollable artwork dock that lifts and frames the current selection.",
        hint = "Choose a thumbnail and watch the dock recenter around it.",
    ),
    Reveal(
        title = "Reveal",
        mood = "RESPONSIVE · DISCLOSING",
        description = "A compact command dock that stretches to reveal labels on hover or tap.",
        hint = "Move across the icons to reveal each destination.",
    ),
    Glass(
        title = "Chromatic Glass",
        mood = "TRANSLUCENT · ATMOSPHERIC",
        description = "A centered glass capsule with chromatic hover states and a precise active marker.",
        hint = "Hover across the destinations to reveal their individual color worlds.",
    ),
    Magnifying(
        title = "Magnetic Dock",
        mood = "TACTILE · RESPONSIVE",
        description = "A cursor-reactive dock whose neighboring tiles rise and expand together.",
        hint = "Move across the dock, launch a tile, and watch the surrounding motion follow.",
    ),
}

private val DemoColorScheme = lightColorScheme(
    primary = Color(0xFF26251F),
    onPrimary = Color.White,
    background = Color(0xFFF7F4EE),
    onBackground = Color(0xFF26251F),
    surface = Color(0xFFF7F4EE),
    onSurface = Color(0xFF26251F),
)

private val AppBackground = Color(0xFFF7F4EE)
private val ItemSurface = Color(0xFFEDE8DE)
private val OutlineColor = Color(0xFFD9D2C7)
private val PrimaryText = Color(0xFF26251F)
private val SecondaryText = Color(0xFF666158)
private val TertiaryText = Color(0xFF827B70)
