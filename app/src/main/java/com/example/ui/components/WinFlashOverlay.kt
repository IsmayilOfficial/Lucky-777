package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.WinFlashEffect
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.RubyGlow
import com.example.ui.theme.VegasGoldBright
import kotlin.math.max

/**
 * Non-blocking full-bleed Vegas neon screen-flash overlay.
 * Renders a brisk gold-and-ruby flash on 2-match wins and a stronger
 * double-pulse emerald-and-gold strobe flash on 3-match jackpots.
 */
@Composable
fun WinFlashOverlay(
    winFlashEffect: WinFlashEffect?,
    modifier: Modifier = Modifier,
) {
    val flashIntensity = remember { Animatable(0f) }
    var lastPlayedFlashId by rememberSaveable { mutableLongStateOf(0L) }

    LaunchedEffect(winFlashEffect?.id) {
        if (winFlashEffect == null) {
            flashIntensity.snapTo(0f)
            return@LaunchedEffect
        }
        if (winFlashEffect.id <= lastPlayedFlashId) {
            return@LaunchedEffect
        }
        lastPlayedFlashId = winFlashEffect.id
        flashIntensity.snapTo(0f)

        if (winFlashEffect.isJackpot) {
            flashIntensity.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 950
                    0f at 0
                    0.92f at 85 using FastOutLinearInEasing
                    0.26f at 280 using LinearOutSlowInEasing
                    0.86f at 420 using FastOutLinearInEasing
                    0f at 950 using LinearOutSlowInEasing
                },
            )
        } else {
            flashIntensity.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 550
                    0f at 0
                    0.58f at 80 using FastOutLinearInEasing
                    0f at 550 using LinearOutSlowInEasing
                },
            )
        }
    }

    val intensity = flashIntensity.value
    if (intensity <= 0.005f || winFlashEffect == null) return

    val isJackpot = winFlashEffect.isJackpot
    val spotlightColor = if (isJackpot) VegasGoldBright else VegasGoldBright
    val edgeGlowColor = if (isJackpot) EmeraldWin else RubyGlow

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("win_flash_overlay"),
    ) {
        val center = Offset(size.width * 0.5f, size.height * 0.42f)
        val maxDimension = max(size.width, size.height)

        // 1. Central cabinet spotlight wash
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    spotlightColor.copy(alpha = intensity * (if (isJackpot) 0.34f else 0.22f)),
                    edgeGlowColor.copy(alpha = intensity * (if (isJackpot) 0.16f else 0.08f)),
                    Color.Transparent,
                ),
                center = center,
                radius = maxDimension * 0.72f,
            ),
        )

        // 2. Outer neon perimeter vignette wash
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.45f to Color.Transparent,
                    0.82f to edgeGlowColor.copy(alpha = intensity * (if (isJackpot) 0.28f else 0.16f)),
                    1.0f to spotlightColor.copy(alpha = intensity * (if (isJackpot) 0.48f else 0.28f)),
                ),
                center = Offset(size.width * 0.5f, size.height * 0.5f),
                radius = maxDimension * 0.75f,
            ),
        )

        // 3. Crisp neon bezel flash along the screen perimeter
        val strokeWidthPx = (if (isJackpot) 14.dp else 8.dp).toPx() * intensity.coerceIn(0.25f, 1f)
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    spotlightColor.copy(alpha = intensity * 0.85f),
                    edgeGlowColor.copy(alpha = intensity * 0.90f),
                    spotlightColor.copy(alpha = intensity * 0.85f),
                ),
            ),
            style = Stroke(width = strokeWidthPx),
        )
    }
}
