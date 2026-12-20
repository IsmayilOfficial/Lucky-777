package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.WinFlashEffect
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.EmeraldWin
import com.example.ui.theme.IvoryText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.RubyGlow
import com.example.ui.theme.VegasGoldBright
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val angleRad: Float,
    val speedFraction: Float,
    val sizeDp: Float,
    val spinDegrees: Float,
    val color: Color,
    val gravityFactor: Float,
)

/**
 * Non-blocking full-bleed Vegas neon screen-flash, confetti burst (on jackpots),
 * and floating payout popup overlay.
 */
@Composable
fun WinFlashOverlay(
    winFlashEffect: WinFlashEffect?,
    modifier: Modifier = Modifier,
) {
    val flashIntensity = remember { Animatable(0f) }
    val celebrationProgress = remember { Animatable(0f) }
    var lastPlayedFlashId by rememberSaveable { mutableLongStateOf(0L) }

    val confettiParticles = remember(winFlashEffect?.id) {
        if (winFlashEffect == null || !winFlashEffect.isJackpot) {
            emptyList()
        } else {
            val count = if (winFlashEffect.isTripleSeven) 54 else 34
            val rng = Random(winFlashEffect.id * 31L + 7L)
            val palette = if (winFlashEffect.isTripleSeven) {
                listOf(VegasGoldBright, NeonCyan, NeonMagenta, EmeraldWin, IvoryText)
            } else {
                listOf(EmeraldWin, VegasGoldBright, NeonCyan, NeonMagenta)
            }
            List(count) { idx ->
                val baseAngle = (idx.toFloat() / count) * (2f * PI.toFloat())
                val jitter = (rng.nextFloat() - 0.5f) * 0.38f
                ConfettiParticle(
                    angleRad = baseAngle + jitter,
                    speedFraction = 0.25f + rng.nextFloat() * 0.75f,
                    sizeDp = 6f + rng.nextFloat() * 8f,
                    spinDegrees = (rng.nextFloat() - 0.5f) * 720f,
                    color = palette[idx % palette.size],
                    gravityFactor = 0.22f + rng.nextFloat() * 0.35f,
                )
            }
        }
    }

    LaunchedEffect(winFlashEffect?.id) {
        if (winFlashEffect == null) {
            flashIntensity.snapTo(0f)
            celebrationProgress.snapTo(0f)
            return@LaunchedEffect
        }
        if (winFlashEffect.id <= lastPlayedFlashId) {
            return@LaunchedEffect
        }
        lastPlayedFlashId = winFlashEffect.id
        flashIntensity.snapTo(0f)
        celebrationProgress.snapTo(0f)

        val flashJob = launch {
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

        val popupJob = launch {
            val duration = if (winFlashEffect.isJackpot) 1450 else 1050
            celebrationProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = duration, easing = LinearEasing),
            )
        }

        flashJob.join()
        popupJob.join()
    }

    val intensity = flashIntensity.value
    val progress = celebrationProgress.value
    if (winFlashEffect == null || (intensity <= 0.005f && progress >= 0.995f) || progress <= 0.001f && intensity <= 0.005f) {
        return
    }

    val isJackpot = winFlashEffect.isJackpot
    val spotlightColor = VegasGoldBright
    val edgeGlowColor = if (winFlashEffect.isTripleSeven) NeonMagenta else if (isJackpot) EmeraldWin else RubyGlow

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("win_flash_overlay"),
        ) {
            val center = Offset(size.width * 0.5f, size.height * 0.42f)
            val maxDimension = max(size.width, size.height)

            if (intensity > 0.005f) {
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

            // 4. Radial neon confetti burst on 3-match jackpots
            if (confettiParticles.isNotEmpty() && progress < 1f) {
                val easeOut = 1f - (1f - progress) * (1f - progress)
                val alphaFade = (1f - ((progress - 0.55f) / 0.45f).coerceIn(0f, 1f))
                val burstRadius = maxDimension * 0.48f * easeOut

                confettiParticles.forEach { p ->
                    val dx = cos(p.angleRad) * burstRadius * p.speedFraction
                    val dy = sin(p.angleRad) * burstRadius * p.speedFraction +
                        (progress * progress * size.height * p.gravityFactor)
                    val px = center.x + dx
                    val py = center.y + dy
                    val w = p.sizeDp.dp.toPx()
                    val h = (p.sizeDp * 0.58f).dp.toPx()

                    rotate(degrees = p.spinDegrees * progress, pivot = Offset(px, py)) {
                        drawRect(
                            color = p.color.copy(alpha = alphaFade * 0.95f),
                            topLeft = Offset(px - w / 2f, py - h / 2f),
                            size = Size(w, h),
                        )
                    }
                }
            }
        }

        // 5. Floating Payout Popup above center reels
        if (progress < 0.99f) {
            val popupAlpha = when {
                progress < 0.14f -> (progress / 0.14f)
                progress > 0.72f -> (1f - (progress - 0.72f) / 0.28f).coerceIn(0f, 1f)
                else -> 1f
            }
            val popupScale = when {
                progress < 0.16f -> 0.72f + (progress / 0.16f) * 0.42f
                progress < 0.30f -> 1.14f - ((progress - 0.16f) / 0.14f) * 0.14f
                else -> 1f
            }
            val floatOffsetDp = (-14f - progress * 56f).roundToInt()

            val borderBrush = if (winFlashEffect.isTripleSeven) {
                Brush.linearGradient(listOf(VegasGoldBright, NeonMagenta, NeonCyan))
            } else if (isJackpot) {
                Brush.linearGradient(listOf(EmeraldWin, VegasGoldBright))
            } else {
                Brush.linearGradient(listOf(VegasGoldBright, NeonCyan))
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset { IntOffset(0, floatOffsetDp.dp.roundToPx()) }
                    .graphicsLayer {
                        alpha = popupAlpha
                        scaleX = popupScale
                        scaleY = popupScale
                    }
                    .testTag("floating_payout_popup"),
                shape = RoundedCornerShape(20.dp),
                color = DeepObsidian.copy(alpha = 0.94f),
                border = BorderStroke(2.dp, borderBrush),
                shadowElevation = 14.dp,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = winFlashEffect.headline,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isJackpot) NeonCyan else VegasGoldBright,
                    )
                    Text(
                        text = "+${winFlashEffect.payout}",
                        style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = if (winFlashEffect.isTripleSeven) VegasGoldBright else EmeraldWin,
                    )
                    Text(
                        text = "TOKENS",
                        style = MaterialTheme.typography.labelMedium,
                        color = IvoryText.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}
