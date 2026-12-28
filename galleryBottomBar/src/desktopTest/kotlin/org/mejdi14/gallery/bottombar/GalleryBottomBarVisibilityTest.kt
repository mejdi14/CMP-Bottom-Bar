package org.mejdi14.gallery.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityAnimation
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityConfig
import org.mejdi14.core.bottombar.visibility.BottomBarVisibilityState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GalleryBottomBarVisibilityTest {
    @get:Rule val rule = createComposeRule()
    private val visibility = BottomBarVisibilityState()
    private val state = GalleryBarState(1)
    private var items by mutableStateOf(listOf(0, 1, 2))
    private var present by mutableStateOf(true)

    private fun show(mode: BottomBarVisibilityAnimation, duration: Int = 400, fraction: Float = .5f,
                     initialScale: Float = .5f, stagger: Int = 200) {
        rule.setContent {
            Box(Modifier.size(240.dp, 100.dp).background(Color.Black).testTag("scene")) {
                if (present) GalleryBottomBar(
                    items = items, modifier = Modifier.align(Alignment.Center).testTag("bar"),
                    state = state, visibilityState = visibility,
                    visibilityConfig = BottomBarVisibilityConfig(mode, duration, fraction, initialScale),
                    config = GalleryBarConfig(
                        itemSize = 40.dp, selectedItemSize = 40.dp, neighborItemScale = 1f,
                        itemSpacing = 20.dp, selectedBottomOffset = 10.dp,
                        cornerRadius = 0.dp, selectedCornerRadius = 0.dp,
                        frameWidth = 0.dp, haloWidth = 0.dp, visibilityStaggerMillis = stagger,
                    ), key = { it }, contentDescription = { "item-$it" },
                ) { _, _ -> Box(Modifier.fillMaxSize().background(Color.Red)) }
            }
        }
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
    }

    private data class Ink(val left: Int, val top: Int, val width: Int, val height: Int, val red: Float)
    // Measure the public rendered output, including graphics-layer alpha/scale,
    // which semantics bounds alone do not expose reliably.
    private fun ink(index: Int = 1): Ink {
        val pixels = rule.onNodeWithTag("scene").captureToImage().toPixelMap()
        val center = pixels.width * (index + 1) / 4
        val halfRegion = pixels.width / 9
        val points = buildList {
            for (x in center - halfRegion until center + halfRegion) {
                for (y in 0 until pixels.height) if (pixels[x, y].red > .01f) add(x to y)
            }
        }
        assertTrue(points.isNotEmpty(), "item-$index should have rendered pixels")
        return Ink(points.minOf { it.first }, points.minOf { it.second },
            points.maxOf { it.first } - points.minOf { it.first } + 1,
            points.maxOf { it.second } - points.minOf { it.second } + 1,
            points.maxOf { pixels[it.first, it.second].red })
    }

    private fun changeVisibility(visible: Boolean, elapsed: Long = 112) {
        rule.runOnIdle { if (visible) visibility.show() else visibility.hide() }
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeBy(elapsed)
        rule.waitForIdle()
    }

    @Test fun noneSnapsBothWaysWithoutStagger() {
        show(BottomBarVisibilityAnimation.NONE)
        val full = ink(0)
        changeVisibility(false, 0)
        rule.onNodeWithTag("bar").assertDoesNotExist()
        changeVisibility(true, 0)
        assertEquals(full, ink(0))
        assertEquals(full.width, ink(2).width)
    }

    @Test fun zeroDurationSnapsCombinedModeWithoutStagger() {
        show(BottomBarVisibilityAnimation.SCALE_SLIDE, duration = 0, stagger = 10_000)
        val full = ink(0)
        changeVisibility(false, 0)
        rule.onNodeWithTag("bar").assertDoesNotExist()
        changeVisibility(true, 0)
        assertEquals(full, ink(0))
        assertEquals(full.width, ink(2).width)
    }

    @Test fun fadeChangesPixelsWithoutMovingOrScalingAndRetainsStagger() {
        show(BottomBarVisibilityAnimation.FADE)
        val full = ink()
        val neighbor = ink(0)
        changeVisibility(false)
        val fading = ink()
        assertEquals(full.copy(red = fading.red), fading)
        assertTrue(fading.red in .1f.. .99f)
        assertEquals(neighbor, ink(0), "neighbor waits for its stagger")
        rule.mainClock.advanceTimeBy(700)
        rule.onNodeWithTag("bar").assertDoesNotExist()
        changeVisibility(true, 112)
        val entering = ink()
        assertEquals(full.copy(red = entering.red), entering)
        assertTrue(entering.red < .5f)
        rule.mainClock.advanceTimeBy(800)
        assertEquals(full, ink())
    }

    private fun assertNear(expected: Int, actual: Int, tolerance: Int) {
        assertTrue(kotlin.math.abs(expected - actual) <= tolerance, "expected $expected ± $tolerance, actual $actual")
    }

    private fun slide(fraction: Float) {
        show(BottomBarVisibilityAnimation.SLIDE, fraction = fraction, stagger = 0)
        val full = ink()
        changeVisibility(false, 368)
        val sliding = ink()
        // Near the end, DOWN moves by itemHeight * fraction (not container height).
        assertNear(full.top + (full.height * fraction).toInt(), sliding.top, 2)
        assertEquals(full.left, sliding.left)
        assertEquals(full.width, sliding.width)
        assertEquals(1f, sliding.red)
    }
    @Test fun slideUsesQuarterItemHeight() = slide(.25f)
    @Test fun slideUsesThreeQuartersItemHeight() = slide(.75f)
    @Test fun zeroSlideDistanceDoesNotMove() {
        show(BottomBarVisibilityAnimation.SLIDE, fraction = 0f, stagger = 0)
        val full = ink()
        changeVisibility(false, 500)
        changeVisibility(true, 32)
        assertEquals(full, ink())
    }

    private fun entrance(mode: BottomBarVisibilityAnimation) {
        show(mode, stagger = 0)
        val full = ink()
        changeVisibility(false, 500)
        changeVisibility(true, 0)
        val entering = ink()
        when (mode) {
            BottomBarVisibilityAnimation.SLIDE -> {
                assertTrue(entering.top > full.top)
                assertEquals(full.width, entering.width)
                assertEquals(1f, entering.red)
            }
            BottomBarVisibilityAnimation.SCALE -> {
                assertTrue(entering.width < full.width * .65f)
                assertNear(full.top + full.height / 2, entering.top + entering.height / 2, 1)
            }
            else -> error("unsupported entrance assertion")
        }
        rule.mainClock.advanceTimeBy(500)
        assertEquals(full, ink())
    }
    @Test fun slideEntranceStartsBelowAndSettles() = entrance(BottomBarVisibilityAnimation.SLIDE)
    @Test fun scaleEntranceStartsAtConfiguredScale() = entrance(BottomBarVisibilityAnimation.SCALE)

    private fun scale(initialScale: Float) {
        show(BottomBarVisibilityAnimation.SCALE, initialScale = initialScale, stagger = 0)
        val full = ink()
        changeVisibility(false, 368)
        val scaled = ink()
        assertNear((full.width * initialScale).toInt(), scaled.width, 2)
        assertNear((full.height * initialScale).toInt(), scaled.height, 2)
        assertNear(full.left + full.width / 2, scaled.left + scaled.width / 2, 1)
        assertNear(full.top + full.height / 2, scaled.top + scaled.height / 2, 1)
        assertEquals(1f, scaled.red)
    }
    @Test fun scaleUsesInitialScaleWithoutTranslation() = scale(.5f)
    @Test fun scaleHonorsAnotherInitialScale() = scale(.75f)

    @Test fun fadeSlideCombinesOpacityAndDownwardMotion() {
        show(BottomBarVisibilityAnimation.FADE_SLIDE, stagger = 0)
        val full = ink()
        changeVisibility(false)
        val hiding = ink()
        assertTrue(hiding.top > full.top)
        assertEquals(full.width, hiding.width)
        assertTrue(hiding.red in .1f.. .99f)
    }

    @Test fun scaleSlideCombinesScaleAndDownwardMotion() {
        show(BottomBarVisibilityAnimation.SCALE_SLIDE, stagger = 0)
        val full = ink()
        changeVisibility(false)
        val hiding = ink()
        assertTrue(hiding.width < full.width)
        assertTrue(hiding.top + hiding.height / 2 > full.top + full.height / 2)
        assertEquals(1f, hiding.red)
    }

    @Test fun interruptedHideShowAndRemovalSettleWithoutStaleItems() {
        show(BottomBarVisibilityAnimation.SCALE_SLIDE)
        val full = ink()
        changeVisibility(false)
        changeVisibility(true, 32)
        rule.mainClock.advanceTimeBy(1000)
        assertEquals(full, ink())
        changeVisibility(false)
        rule.runOnIdle { items = listOf(1) }
        changeVisibility(true)
        rule.mainClock.advanceTimeBy(1000)
        rule.onNodeWithContentDescription("item-0").assertDoesNotExist()
        rule.onNodeWithContentDescription("item-2").assertDoesNotExist()
        rule.onNodeWithContentDescription("item-1").assertIsDisplayed()
        changeVisibility(false)
        rule.runOnIdle { present = false }
        rule.mainClock.advanceTimeBy(1000)
        rule.onNodeWithTag("bar").assertDoesNotExist()
        rule.runOnIdle { present = true; visibility.show() }
        rule.mainClock.advanceTimeBy(1000)
        rule.onNodeWithContentDescription("item-1").assertIsDisplayed()
    }
}
