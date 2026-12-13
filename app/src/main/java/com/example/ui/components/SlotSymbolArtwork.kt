package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.SlotSymbol

/**
 * Custom Neon Arcade Canvas artwork for each slot symbol, featuring
 * glowing gold 777s and neon-rimmed arcade icons.
 */
@Composable
fun SlotSymbolArtwork(
    symbol: SlotSymbol,
    modifier: Modifier = Modifier,
    iconSize: Dp = 56.dp,
    includeContentDescription: Boolean = true,
) {
    val semanticsModifier = if (includeContentDescription) {
        modifier.semantics { contentDescription = symbol.displayName }
    } else {
        modifier
    }

    Canvas(modifier = semanticsModifier.size(iconSize)) {
        val w = size.width
        val h = size.height

        when (symbol) {
            SlotSymbol.CHERRY -> drawNeonCherries(w, h)
            SlotSymbol.LEMON -> drawNeonLemon(w, h)
            SlotSymbol.BELL -> drawNeonBell(w, h)
            SlotSymbol.SEVEN -> drawGlowingGold777(w, h)
        }
    }
}

private fun DrawScope.drawNeonCherries(w: Float, h: Float) {
    // Subtle magenta neon halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x55FF2E93), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.62f),
            radius = w * 0.48f,
        ),
        radius = w * 0.48f,
        center = Offset(w * 0.5f, h * 0.62f),
    )

    val stemPath = Path().apply {
        moveTo(w * 0.30f, h * 0.58f)
        quadraticTo(w * 0.42f, h * 0.25f, w * 0.56f, h * 0.16f)
        moveTo(w * 0.70f, h * 0.62f)
        quadraticTo(w * 0.62f, h * 0.32f, w * 0.56f, h * 0.16f)
    }
    drawPath(
        path = stemPath,
        color = Color(0xFF00F59B),
        style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    val leafPath = Path().apply {
        moveTo(w * 0.56f, h * 0.16f)
        quadraticTo(w * 0.78f, h * 0.10f, w * 0.80f, h * 0.26f)
        quadraticTo(w * 0.65f, h * 0.30f, w * 0.56f, h * 0.16f)
    }
    drawPath(leafPath, color = Color(0xFF00E676))

    val radius = w * 0.19f
    listOf(Offset(w * 0.31f, h * 0.67f), Offset(w * 0.68f, h * 0.71f)).forEach { center ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF75B5), Color(0xFFFF2E93), Color(0xFF880E4F)),
                center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                radius = radius * 1.3f,
            ),
            radius = radius,
            center = center,
        )
        drawCircle(
            color = Color(0xFFFFB8DA),
            radius = radius,
            center = center,
            style = Stroke(width = w * 0.025f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = radius * 0.22f,
            center = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f),
        )
    }
}

private fun DrawScope.drawNeonLemon(w: Float, h: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x44FFD166), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.5f),
            radius = w * 0.48f,
        ),
        radius = w * 0.48f,
        center = Offset(w * 0.5f, h * 0.5f),
    )

    val lemonPath = Path().apply {
        moveTo(w * 0.16f, h * 0.56f)
        cubicTo(w * 0.18f, h * 0.25f, w * 0.58f, h * 0.18f, w * 0.84f, h * 0.42f)
        cubicTo(w * 0.88f, h * 0.47f, w * 0.88f, h * 0.53f, w * 0.84f, h * 0.58f)
        cubicTo(w * 0.76f, h * 0.84f, w * 0.32f, h * 0.86f, w * 0.16f, h * 0.60f)
        close()
    }
    drawPath(
        path = lemonPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFF59D), Color(0xFFFFD166), Color(0xFFE09F1F)),
            start = Offset(w * 0.2f, h * 0.2f),
            end = Offset(w * 0.8f, h * 0.85f),
        ),
    )
    drawPath(
        path = lemonPath,
        color = Color(0xFFFFEA94),
        style = Stroke(width = w * 0.032f),
    )

    val leafPath = Path().apply {
        moveTo(w * 0.68f, h * 0.28f)
        quadraticTo(w * 0.86f, h * 0.14f, w * 0.88f, h * 0.32f)
        quadraticTo(w * 0.74f, h * 0.36f, w * 0.68f, h * 0.28f)
    }
    drawPath(leafPath, color = Color(0xFF00F59B))

    drawOval(
        color = Color.White.copy(alpha = 0.60f),
        topLeft = Offset(w * 0.32f, h * 0.36f),
        size = Size(w * 0.22f, h * 0.09f),
    )
}

private fun DrawScope.drawNeonBell(w: Float, h: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x4400F0FF), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.5f),
            radius = w * 0.48f,
        ),
        radius = w * 0.48f,
        center = Offset(w * 0.5f, h * 0.5f),
    )

    drawCircle(
        color = Color(0xFF00F0FF),
        radius = w * 0.095f,
        center = Offset(w * 0.5f, h * 0.80f),
    )
    drawCircle(
        color = Color(0xFFFFEA94),
        radius = w * 0.07f,
        center = Offset(w * 0.5f, h * 0.16f),
    )

    val bellPath = Path().apply {
        moveTo(w * 0.5f, h * 0.20f)
        cubicTo(w * 0.25f, h * 0.22f, w * 0.24f, h * 0.56f, w * 0.15f, h * 0.71f)
        lineTo(w * 0.85f, h * 0.71f)
        cubicTo(w * 0.76f, h * 0.56f, w * 0.75f, h * 0.22f, w * 0.5f, h * 0.20f)
        close()
    }
    drawPath(
        path = bellPath,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFF8D6), Color(0xFFFFD166), Color(0xFFD48806)),
            start = Offset(w * 0.2f, h * 0.2f),
            end = Offset(w * 0.85f, h * 0.75f),
        ),
    )
    drawPath(
        path = bellPath,
        color = Color(0xFF00F0FF).copy(alpha = 0.65f),
        style = Stroke(width = w * 0.03f, join = StrokeJoin.Round),
    )

    drawRoundRect(
        brush = Brush.horizontalGradient(
            listOf(Color(0xFFD48806), Color(0xFFFFEA94), Color(0xFFD48806))
        ),
        topLeft = Offset(w * 0.13f, h * 0.68f),
        size = Size(w * 0.74f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.045f, w * 0.045f),
    )
}

/**
 * Signature Glowing Gold 777 symbol: three staggered metallic gold 7s
 * backed by a radiant gold & cyan neon aura.
 */
private fun DrawScope.drawGlowingGold777(w: Float, h: Float) {
    // Outer radiant gold halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0x77FFD166),
                Color(0x3300F0FF),
                Color.Transparent,
            ),
            center = Offset(w * 0.5f, h * 0.5f),
            radius = w * 0.54f,
        ),
        radius = w * 0.54f,
        center = Offset(w * 0.5f, h * 0.5f),
    )

    fun buildSevenPath(left: Float, top: Float, width: Float, height: Float): Path = Path().apply {
        moveTo(left, top)
        lineTo(left + width, top)
        lineTo(left + width, top + height * 0.20f)
        lineTo(left + width * 0.44f, top + height)
        lineTo(left + width * 0.16f, top + height)
        lineTo(left + width * 0.68f, top + height * 0.22f)
        lineTo(left, top + height * 0.22f)
        close()
    }

    // Back-left & back-right glowing gold 7s
    val sideSevens = listOf(
        buildSevenPath(w * 0.07f, h * 0.28f, w * 0.30f, h * 0.50f),
        buildSevenPath(w * 0.63f, h * 0.28f, w * 0.30f, h * 0.50f),
    )
    sideSevens.forEach { path ->
        drawPath(
            path = path,
            color = Color(0xFFFFD166).copy(alpha = 0.35f),
            style = Stroke(width = w * 0.07f, join = StrokeJoin.Round),
        )
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFEA94), Color(0xFFD48806)),
            ),
        )
    }

    // Center hero glowing gold 7
    val centerSeven = buildSevenPath(w * 0.26f, h * 0.14f, w * 0.48f, h * 0.72f)
    drawPath(
        path = centerSeven,
        color = Color(0xFFFFD166).copy(alpha = 0.55f),
        style = Stroke(width = w * 0.10f, join = StrokeJoin.Round),
    )
    drawPath(
        path = centerSeven,
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFF8DC), Color(0xFFFFD166), Color(0xFFD48806)),
            start = Offset(w * 0.3f, h * 0.14f),
            end = Offset(w * 0.7f, h * 0.86f),
        ),
    )
    drawPath(
        path = centerSeven,
        color = Color(0xFFFFFFFF).copy(alpha = 0.85f),
        style = Stroke(width = w * 0.028f, join = StrokeJoin.Round),
    )
}
