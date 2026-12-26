package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.SlotConstants
import com.example.model.WheelSpinEvent
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LocalArcadePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.graphics.nativeCanvas

private val WheelSpinEasing = CubicBezierEasing(0.12f, 0.85f, 0.22f, 1.0f)

@Composable
fun PrizeWheelCard(
    canSpinWheel: Boolean,
    isWheelSpinning: Boolean,
    wheelSpinEvent: WheelSpinEvent?,
    lastWheelReward: Int?,
    onSpinWheelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current
    val segments = SlotConstants.WHEEL_SEGMENTS
    val sweepAngle = 360f / segments.size

    val rotation = remember { Animatable(0f) }
    var lastAnimatedEventId by rememberSaveable { mutableLongStateOf(0L) }

    LaunchedEffect(wheelSpinEvent?.id) {
        if (wheelSpinEvent == null || wheelSpinEvent.id <= lastAnimatedEventId) {
            return@LaunchedEffect
        }
        lastAnimatedEventId = wheelSpinEvent.id
        // Align selected segment center directly under the top pointer (-90 deg)
        val segmentCenterAngle = wheelSpinEvent.segmentIndex * sweepAngle + sweepAngle / 2f
        val targetModulo = (360f - (segmentCenterAngle % 360f)) % 360f
        val currentMod = ((rotation.value % 360f) + 360f) % 360f
        val deltaToTarget = (targetModulo - currentMod + 360f) % 360f
        val finalAngle = rotation.value + 360f * 5f + deltaToTarget

        rotation.animateTo(
            targetValue = finalAngle,
            animationSpec = tween(durationMillis = 2300, easing = WheelSpinEasing),
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("prize_wheel_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.5.dp, palette.primaryAccent.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Casino,
                        contentDescription = null,
                        tint = palette.goldBright,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "DAILY PRIZE WHEEL",
                            style = MaterialTheme.typography.headlineSmall,
                            color = palette.goldBright,
                        )
                        Text(
                            text = "1 free spin every day — up to +1,000 tokens",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.mutedText,
                        )
                    }
                }

                if (!canSpinWheel && !isWheelSpinning) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Daily wheel already spun",
                        tint = palette.winAccent,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .widthIn(max = 260.dp)
                    .fillMaxWidth(0.78f)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center,
            ) {
                val wedgeColors = listOf(
                    palette.surfaceElevated,
                    palette.primaryDeep,
                    palette.winContainer,
                    palette.surfaceElevated,
                    palette.goldAccent.copy(alpha = 0.35f),
                    palette.primaryDeep,
                    palette.secondaryAccent.copy(alpha = 0.25f),
                    palette.goldAccent.copy(alpha = 0.45f),
                )

                val textPaint = remember {
                    android.graphics.Paint().apply {
                        isAntiAlias = true
                        textAlign = android.graphics.Paint.Align.CENTER
                        typeface = android.graphics.Typeface.create(
                            android.graphics.Typeface.DEFAULT,
                            android.graphics.Typeface.BOLD,
                        )
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val diameter = size.minDimension - 16.dp.toPx()
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = diameter / 2f

                    // Outer neon halo rim
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(
                                palette.secondaryAccent,
                                palette.goldBright,
                                palette.primaryAccent,
                                palette.secondaryAccent,
                            ),
                            center = center,
                        ),
                        radius = radius + 6.dp.toPx(),
                        center = center,
                        style = Stroke(width = 6.dp.toPx()),
                    )

                    rotate(degrees = rotation.value, pivot = center) {
                        segments.forEachIndexed { index, reward ->
                            val startAngle = -90f + index * sweepAngle
                            drawArc(
                                color = wedgeColors[index % wedgeColors.size],
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                            )
                            drawArc(
                                color = if (reward >= 777) palette.goldBright else palette.secondaryAccent.copy(alpha = 0.6f),
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = true,
                                topLeft = topLeft,
                                size = Size(diameter, diameter),
                                style = Stroke(width = 2.dp.toPx()),
                            )

                            val midAngleDeg = startAngle + sweepAngle / 2f
                            val midAngleRad = midAngleDeg * (PI / 180.0)
                            val labelRadius = radius * 0.64f
                            val lx = center.x + (cos(midAngleRad) * labelRadius).toFloat()
                            val ly = center.y + (sin(midAngleRad) * labelRadius).toFloat()

                            textPaint.color = if (reward >= 777) {
                                android.graphics.Color.rgb(255, 234, 148)
                            } else {
                                android.graphics.Color.rgb(249, 247, 255)
                            }
                            textPaint.textSize = (diameter * 0.088f).coerceAtLeast(24f)

                            rotate(degrees = midAngleDeg + 90f, pivot = Offset(lx, ly)) {
                                drawContext.canvas.nativeCanvas.drawText(
                                    "+$reward",
                                    lx,
                                    ly + textPaint.textSize * 0.35f,
                                    textPaint,
                                )
                            }
                        }
                    }

                    // Center hub button decoration
                    drawCircle(
                        color = palette.backgroundBase,
                        radius = radius * 0.21f,
                        center = center,
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(palette.goldBright, palette.goldAccent),
                            center = center,
                            radius = radius * 0.19f,
                        ),
                        radius = radius * 0.17f,
                        center = center,
                    )

                    // Top pointer triangle
                    val pointerSize = 18.dp.toPx()
                    val pointerPath = Path().apply {
                        moveTo(center.x - pointerSize * 0.6f, topLeft.y - 4.dp.toPx())
                        lineTo(center.x + pointerSize * 0.6f, topLeft.y - 4.dp.toPx())
                        lineTo(center.x, topLeft.y + pointerSize * 0.9f)
                        close()
                    }
                    drawPath(path = pointerPath, color = palette.goldBright)
                    drawPath(
                        path = pointerPath,
                        color = palette.backgroundBase,
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            }

            if (lastWheelReward != null && !isWheelSpinning) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.winContainer,
                    border = BorderStroke(1.dp, palette.winAccent),
                ) {
                    Text(
                        text = "Last Spin Won +$lastWheelReward Tokens!",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.winAccent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onSpinWheelClick,
                enabled = canSpinWheel,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("spin_daily_wheel_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primaryAccent,
                    contentColor = IvoryText,
                    disabledContainerColor = palette.surfaceElevated,
                    disabledContentColor = palette.mutedText,
                ),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (canSpinWheel) palette.goldBright else palette.mutedText.copy(alpha = 0.25f),
                ),
            ) {
                Text(
                    text = when {
                        isWheelSpinning -> "SPINNING WHEEL…"
                        canSpinWheel -> "SPIN FREE DAILY WHEEL"
                        else -> "WHEEL SPUN TODAY • BACK TOMORROW"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}
