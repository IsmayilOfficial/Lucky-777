package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.SpinHistoryEntry
import com.example.model.SpinOutcome
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LocalArcadePalette
import com.example.ui.theme.SoftCoral

@Composable
fun BalanceTrendChartCard(
    history: List<SpinHistoryEntry>,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current
    // Oldest -> newest for left-to-right trend chart
    val ordered = history.reversed()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("balance_trend_chart_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.5.dp, palette.secondaryAccent.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ShowChart,
                        contentDescription = null,
                        tint = palette.secondaryAccent,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TOKEN BALANCE TREND",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.goldBright,
                    )
                }
                if (ordered.isNotEmpty()) {
                    Text(
                        text = "LAST ${ordered.size} SPINS",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.mutedText,
                    )
                }
            }

            if (ordered.size < 2) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceElevated,
                ) {
                    Text(
                        text = "Complete at least 2 spins to plot your live virtual token balance curve.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedText,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            } else {
                val minBalance = ordered.minOf { it.balanceAfter }
                val maxBalance = ordered.maxOf { it.balanceAfter }
                val range = (maxBalance - minBalance).coerceAtLeast(1)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "HIGH: $maxBalance",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.winAccent,
                    )
                    Text(
                        text = "LOW: $minBalance",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.mutedText,
                    )
                }

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .testTag("balance_trend_canvas"),
                ) {
                    val padX = 12.dp.toPx()
                    val padY = 14.dp.toPx()
                    val chartW = (size.width - padX * 2f).coerceAtLeast(1f)
                    val chartH = (size.height - padY * 2f).coerceAtLeast(1f)

                    // Subtle horizontal grid lines
                    listOf(0f, 0.5f, 1f).forEach { frac ->
                        val y = padY + chartH * frac
                        drawLine(
                            color = palette.mutedText.copy(alpha = 0.16f),
                            start = Offset(padX, y),
                            end = Offset(size.width - padX, y),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    val points = ordered.mapIndexed { idx, entry ->
                        val x = padX + (idx.toFloat() / (ordered.size - 1)) * chartW
                        val norm = (entry.balanceAfter - minBalance).toFloat() / range.toFloat()
                        val y = padY + (1f - norm) * chartH
                        Offset(x, y)
                    }

                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            lineTo(points[i].x, points[i].y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(points.last().x, padY + chartH)
                        lineTo(points.first().x, padY + chartH)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                palette.secondaryAccent.copy(alpha = 0.34f),
                                palette.secondaryAccent.copy(alpha = 0.02f),
                            ),
                            startY = padY,
                            endY = padY + chartH,
                        ),
                    )

                    drawPath(
                        path = linePath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                palette.primaryAccent,
                                palette.secondaryAccent,
                                palette.goldBright,
                            )
                        ),
                        style = Stroke(
                            width = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        ),
                    )

                    points.forEachIndexed { idx, pt ->
                        val isLast = idx == points.lastIndex
                        drawCircle(
                            color = if (isLast) palette.goldBright else palette.secondaryAccent,
                            radius = if (isLast) 6.dp.toPx() else 3.dp.toPx(),
                            center = pt,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecentSpinsFeedCard(
    history: List<SpinHistoryEntry>,
    modifier: Modifier = Modifier,
) {
    val palette = LocalArcadePalette.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("recent_spins_feed_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.5.dp, palette.primaryAccent.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.History,
                        contentDescription = null,
                        tint = palette.goldBright,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RECENT SPINS",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.goldBright,
                    )
                }
                Text(
                    text = "${history.size.coerceAtMost(12)} SHOWN",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.mutedText,
                )
            }

            if (history.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceElevated,
                ) {
                    Text(
                        text = "No spins logged yet — jump into Play and pull the lever!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedText,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            } else {
                history.take(12).forEachIndexed { idx, entry ->
                    if (idx > 0) {
                        HorizontalDivider(color = palette.mutedText.copy(alpha = 0.14f))
                    }
                    SpinHistoryRow(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun SpinHistoryRow(entry: SpinHistoryEntry) {
    val palette = LocalArcadePalette.current
    val isWin = entry.payout > 0
    val badgeColor = when (entry.outcome) {
        SpinOutcome.THREE_MATCH -> palette.goldBright
        SpinOutcome.TWO_MATCH -> palette.winAccent
        else -> SoftCoral
    }
    val deltaText = if (entry.netDelta >= 0) "+${entry.netDelta}" else "${entry.netDelta}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            entry.reels.forEach { symbol ->
                SlotSymbolArtwork(
                    symbol = symbol,
                    iconSize = 24.dp,
                    includeContentDescription = false,
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = when (entry.outcome) {
                        SpinOutcome.THREE_MATCH -> "JACKPOT"
                        SpinOutcome.TWO_MATCH -> "PAIR WIN"
                        else -> "NO MATCH"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = badgeColor,
                )
                Text(
                    text = "Stake ${entry.betAmount} • Bal ${entry.balanceAfter}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedText,
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isWin) palette.winContainer else palette.surfaceElevated,
            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.55f)),
        ) {
            Text(
                text = deltaText,
                style = MaterialTheme.typography.labelLarge,
                color = if (isWin) badgeColor else IvoryText.copy(alpha = 0.8f),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}
