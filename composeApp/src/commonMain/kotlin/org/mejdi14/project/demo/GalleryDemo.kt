package org.mejdi14.project.demo

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kmp_bottom_bar.composeapp.generated.resources.Res
import kmp_bottom_bar.composeapp.generated.resources.lorelei_01
import kmp_bottom_bar.composeapp.generated.resources.lorelei_02
import kmp_bottom_bar.composeapp.generated.resources.lorelei_03
import kmp_bottom_bar.composeapp.generated.resources.lorelei_04
import kmp_bottom_bar.composeapp.generated.resources.lorelei_05
import kmp_bottom_bar.composeapp.generated.resources.lorelei_06
import kmp_bottom_bar.composeapp.generated.resources.lorelei_07
import kmp_bottom_bar.composeapp.generated.resources.lorelei_08
import kmp_bottom_bar.composeapp.generated.resources.lorelei_09
import kmp_bottom_bar.composeapp.generated.resources.lorelei_10
import kmp_bottom_bar.composeapp.generated.resources.lorelei_11
import kmp_bottom_bar.composeapp.generated.resources.lorelei_12
import kmp_bottom_bar.composeapp.generated.resources.lorelei_13
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.rememberBottomBarVisibilityState
import org.mejdi14.gallery.bottombar.GalleryBarConfig
import org.mejdi14.gallery.bottombar.GalleryBottomBar
import org.mejdi14.gallery.bottombar.rememberGalleryBarState

private val GalleryBackground = Color(0xFFF4F0E8)

@Composable
fun GalleryDemo(modifier: Modifier = Modifier) {
    var itemSize by remember { mutableStateOf(42f) }
    var selectedItemSize by remember { mutableStateOf(76f) }
    var neighborItemScale by remember { mutableStateOf(1.14f) }
    var itemSpacing by remember { mutableStateOf(10f) }
    var selectOnHover by remember { mutableStateOf(false) }
    var settingsVisible by remember { mutableStateOf(false) }
    var lastAction by remember { mutableStateOf("Indigo selected") }
    var visibilityAnimation by remember {
        mutableStateOf(BottomBarVisibilityAnimation.FADE_SLIDE)
    }
    val state = rememberGalleryBarState()
    val visibilityState = rememberBottomBarVisibilityState()
    val selectedIndex = state.selectedIndex?.coerceIn(galleryDemoItems.indices) ?: 0
    val selectedItem = galleryDemoItems[selectedIndex]

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(GalleryBackground),
    ) {
        val compact = maxWidth < 760.dp

        GalleryFeature(
            item = selectedItem,
            compact = compact,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(
                    top = if (compact && settingsVisible) 180.dp else 0.dp,
                    bottom = selectedItemSize.dp + 68.dp,
                ),
        )

        PlaygroundSettings(
            visible = settingsVisible,
            onVisibleChange = { settingsVisible = it },
            modifier = if (compact) {
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 64.dp)
                    .heightIn(max = 176.dp)
            } else {
                Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 24.dp, bottom = selectedItemSize.dp + 28.dp)
                    .width(320.dp)
            },
        ) {
            PlaygroundVisibilityControls(
                state = visibilityState,
                animation = visibilityAnimation,
                onAnimationChange = { visibilityAnimation = it },
            )
            PlaygroundOptions(
                label = "Selection",
                options = listOf("Click", "Hover"),
                selected = if (selectOnHover) "Hover" else "Click",
                onSelected = { selectOnHover = it == "Hover" },
            )
            PlaygroundSlider(
                label = "Thumbnail size",
                value = itemSize,
                valueRange = 32f..56f,
                onValueChange = {
                    itemSize = it
                    selectedItemSize = selectedItemSize.coerceAtLeast(it)
                },
            )
            PlaygroundSlider(
                label = "Selected size",
                value = selectedItemSize,
                valueRange = 58f..104f,
                onValueChange = { selectedItemSize = it.coerceAtLeast(itemSize) },
            )
            PlaygroundSlider(
                label = "Neighbor scale",
                value = neighborItemScale,
                valueRange = 1f..1.3f,
                onValueChange = { neighborItemScale = it },
                valueText = "${(neighborItemScale * 100).toInt()}%",
            )
            PlaygroundSlider(
                label = "Spacing",
                value = itemSpacing,
                valueRange = 4f..18f,
                onValueChange = { itemSpacing = it },
            )
            Text(
                text = lastAction,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF6D675E),
            )
            Text(
                text = "Lorelei avatars by Lisa Wischofsky, generated with DiceBear · CC0 1.0",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF817A70),
            )
        }

        GalleryBottomBar(
            items = galleryDemoItems,
            state = state,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            config = GalleryBarConfig(
                itemSize = itemSize.dp,
                selectedItemSize = selectedItemSize.dp,
                neighborItemScale = neighborItemScale,
                itemSpacing = itemSpacing.dp,
                cornerRadius = (itemSize * 0.24f).dp,
                selectedCornerRadius = (selectedItemSize * 0.22f).dp,
                selectOnHover = selectOnHover,
            ),
            visibilityState = visibilityState,
            visibilityConfig = BottomBarVisibilityConfig(animation = visibilityAnimation),
            key = GalleryDemoItem::title,
            contentDescription = GalleryDemoItem::title,
            onItemSelected = { item, _ -> lastAction = "${item.title} selected" },
            onItemHover = { item, _, hovered ->
                if (hovered) lastAction = "Hovering ${item.title}"
            },
        ) { item, _ ->
            GalleryArtwork(item = item, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun GalleryFeature(
    item: GalleryDemoItem,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = item,
        modifier = modifier,
        transitionSpec = {
            (
                fadeIn(tween(durationMillis = 280, delayMillis = 90)) +
                    scaleIn(tween(360), initialScale = 0.94f) +
                    slideInVertically(tween(360)) { it / 12 }
                ) togetherWith (
                fadeOut(tween(180)) +
                    scaleOut(tween(260), targetScale = 1.04f) +
                    slideOutVertically(tween(260)) { -it / 12 }
                )
        },
    ) { current ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 18.dp),
        ) {
            GalleryArtwork(
                item = current,
                modifier = Modifier
                    .size(if (compact) 148.dp else 224.dp)
                    .clip(RoundedCornerShape(if (compact) 28.dp else 40.dp)),
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = current.title,
                    style = if (compact) {
                        MaterialTheme.typography.headlineSmall
                    } else {
                        MaterialTheme.typography.headlineMedium
                    },
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF292722),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = current.description,
                    modifier = Modifier.padding(
                        start = if (compact) 20.dp else 28.dp,
                        end = if (compact) 20.dp else 28.dp,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF817A70),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun GalleryArtwork(
    item: GalleryDemoItem,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(item.artwork),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    }
}

private data class GalleryDemoItem(
    val title: String,
    val description: String,
    val artwork: DrawableResource,
)

private val galleryDemoItems = listOf(
    GalleryDemoItem(
        "Indigo",
        "Quiet confidence with a sharp creative streak. Indigo listens closely, spots the detail everyone missed, and turns thoughtful ideas into beautifully simple work.",
        Res.drawable.lorelei_01,
    ),
    GalleryDemoItem(
        "Sienna",
        "Warm, curious, and always ready with a new idea. Sienna brings people together, asks the right questions, and makes every conversation feel a little brighter.",
        Res.drawable.lorelei_02,
    ),
    GalleryDemoItem(
        "Marlow",
        "A thoughtful observer who notices the smallest details. Marlow prefers calm spaces, careful choices, and creative solutions that reward a second look.",
        Res.drawable.lorelei_03,
    ),
    GalleryDemoItem(
        "Zuri",
        "Bold energy wrapped in effortless charm. Zuri moves quickly, trusts strong instincts, and brings a fearless sense of color to every new adventure.",
        Res.drawable.lorelei_04,
    ),
    GalleryDemoItem(
        "Felix",
        "Easygoing, inventive, and impossible not to like. Felix can turn an ordinary afternoon into a clever experiment, usually with a laugh along the way.",
        Res.drawable.lorelei_05,
    ),
    GalleryDemoItem(
        "Mina",
        "Bright-minded with a taste for playful surprises. Mina follows curiosity wherever it leads and always finds an unexpected way to make an idea memorable.",
        Res.drawable.lorelei_06,
    ),
    GalleryDemoItem(
        "Otis",
        "Calm under pressure and endlessly dependable. Otis brings steady focus to complicated moments and knows exactly when a quiet joke will help.",
        Res.drawable.lorelei_07,
    ),
    GalleryDemoItem(
        "Nola",
        "A daydreamer with a wonderfully curious imagination. Nola collects small moments, strange questions, and half-finished sketches for the stories still to come.",
        Res.drawable.lorelei_08,
    ),
    GalleryDemoItem(
        "Ravi",
        "Quick-witted, expressive, and full of momentum. Ravi loves lively debates, bold plans, and any challenge that can become a shared adventure.",
        Res.drawable.lorelei_09,
    ),
    GalleryDemoItem(
        "Cleo",
        "Confident, artistic, and drawn to the unexpected. Cleo mixes intuition with discipline and never settles for the first version of a good idea.",
        Res.drawable.lorelei_10,
    ),
    GalleryDemoItem(
        "Theo",
        "Thoughtful, grounded, and quietly adventurous. Theo takes time to understand the path ahead, then surprises everyone by choosing the most interesting one.",
        Res.drawable.lorelei_11,
    ),
    GalleryDemoItem(
        "Lumi",
        "Radiant optimism with a mischievous spark. Lumi notices possibilities everywhere and has a talent for making even difficult days feel lighter.",
        Res.drawable.lorelei_12,
    ),
    GalleryDemoItem(
        "Ari",
        "Gentle, focused, and always looking ahead. Ari values meaningful progress, honest conversations, and the patience required to build something lasting.",
        Res.drawable.lorelei_13,
    ),
)
