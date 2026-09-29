package org.mejdi14.project.demo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState

private val PanelBackground = Color(0xFFFFFFFF)
private val PanelOutline = Color(0xFFE4E4E7)
private val ChipBackground = Color(0xFFF4F4F5)
private val SelectedChipBackground = Color(0xFF18181B)
private val PrimaryText = Color(0xFF18181B)
private val SecondaryText = Color(0xFF71717A)

@Composable
internal fun BoxScope.PlaygroundSettings(
    visible: Boolean,
    onVisibleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Text(
        text = if (visible) "Close settings" else "Settings",
        modifier = Modifier
            .align(Alignment.TopStart)
            .padding(16.dp)
            .background(PanelBackground, RoundedCornerShape(12.dp))
            .border(1.dp, PanelOutline, RoundedCornerShape(12.dp))
            .clickable { onVisibleChange(!visible) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Medium,
        color = PrimaryText,
    )

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(160)) + scaleIn(tween(180), initialScale = 0.96f),
        exit = fadeOut(tween(120)) + scaleOut(tween(140), targetScale = 0.96f),
    ) {
        PlaygroundPanel(content = content)
    }
}

@Composable
internal fun PlaygroundPanel(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .widthIn(max = 620.dp)
            .fillMaxWidth(0.9f)
            .heightIn(max = 390.dp)
            .background(PanelBackground, RoundedCornerShape(20.dp))
            .border(1.dp, PanelOutline, RoundedCornerShape(20.dp))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Live controls",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = PrimaryText,
        )
        content()
    }
}

@Composable
internal fun PlaygroundSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    valueText: String = "${value.roundToInt()} dp",
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = PrimaryText)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = SecondaryText)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
        )
    }
}

@Composable
internal fun PlaygroundOptions(
    label: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = PrimaryText)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                Text(
                    text = option,
                    modifier = Modifier
                        .background(
                            color = if (isSelected) SelectedChipBackground else ChipBackground,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { onSelected(option) }
                        .padding(horizontal = 13.dp, vertical = 9.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) Color.White else PrimaryText,
                )
            }
        }
    }
}

@Composable
internal fun PlaygroundVisibilityControls(
    state: BottomBarVisibilityState,
    animation: BottomBarVisibilityAnimation,
    onAnimationChange: (BottomBarVisibilityAnimation) -> Unit,
) {
    PlaygroundOptions(
        label = "Visibility",
        options = listOf("Show", "Hide"),
        selected = if (state.isVisible) "Show" else "Hide",
        onSelected = {
            if (it == "Show") state.show() else state.hide()
        },
    )
    PlaygroundOptions(
        label = "Visibility animation",
        options = BottomBarVisibilityAnimation.entries.map { it.visibilityLabel },
        selected = animation.visibilityLabel,
        onSelected = { selected ->
            onAnimationChange(
                BottomBarVisibilityAnimation.entries.first { it.visibilityLabel == selected },
            )
        },
    )
}

private val BottomBarVisibilityAnimation.visibilityLabel: String
    get() = when (this) {
        BottomBarVisibilityAnimation.NONE -> "None"
        BottomBarVisibilityAnimation.FADE -> "Fade"
        BottomBarVisibilityAnimation.SLIDE -> "Slide"
        BottomBarVisibilityAnimation.SCALE -> "Scale"
        BottomBarVisibilityAnimation.FADE_SLIDE -> "Fade + slide"
        BottomBarVisibilityAnimation.SCALE_SLIDE -> "Scale + slide"
    }
