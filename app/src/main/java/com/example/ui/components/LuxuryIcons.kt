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
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom geometric Islamic emblem (8-pointed Rub el Hizb enclosing a slender crescent & star).
 */
@Composable
fun NoorLuxuryEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    primaryColor: Color = ChampagneGold,
    glowColor: Color = ChampagneHighlight
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val r = this.size.minDimension * 0.44f
        val strokeW = (this.size.minDimension * 0.042f).coerceAtLeast(1.4f)

        val starPath = Path().apply {
            for (i in 0 until 16) {
                val angle = Math.toRadians(i * 22.5 - 90.0)
                val rad = if (i % 2 == 0) r else r * 0.78f
                val x = cx + (rad * cos(angle)).toFloat()
                val y = cy + (rad * sin(angle)).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(
            path = starPath,
            brush = Brush.linearGradient(listOf(glowColor, primaryColor)),
            style = Stroke(width = strokeW, join = StrokeJoin.Round)
        )

        // Subtle inner circle
        drawCircle(
            color = primaryColor.copy(alpha = 0.22f),
            radius = r * 0.6f,
            center = Offset(cx, cy),
            style = Stroke(width = strokeW * 0.7f)
        )

        // Delicate crescent
        val cresR = r * 0.34f
        val crescent = Path().apply {
            addOval(
                androidx.compose.ui.geometry.Rect(
                    cx - cresR,
                    cy - cresR,
                    cx + cresR,
                    cy + cresR
                )
            )
        }
        val cutout = Path().apply {
            addOval(
                androidx.compose.ui.geometry.Rect(
                    cx - cresR * 0.68f + cresR * 0.38f,
                    cy - cresR * 0.84f - cresR * 0.14f,
                    cx + cresR * 0.68f + cresR * 0.38f,
                    cy + cresR * 0.84f - cresR * 0.14f
                )
            )
        }
        val finalCrescent = Path().apply {
            op(crescent, cutout, androidx.compose.ui.graphics.PathOperation.Difference)
        }
        drawPath(
            path = finalCrescent,
            brush = Brush.linearGradient(listOf(glowColor, primaryColor)),
            style = Fill
        )
        // Small light star dot
        drawCircle(
            color = glowColor,
            radius = r * 0.085f,
            center = Offset(cx + cresR * 0.42f, cy - cresR * 0.32f)
        )
    }
}

/**
 * Custom bottom navigation icons crafted specifically for NOOR AL-HIDAYAH.
 */
@Composable
fun LuxuryHomeNavIcon(selected: Boolean, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = if (selected) 2.2.dp.toPx() else 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val arch = Path().apply {
            moveTo(w * 0.18f, h * 0.88f)
            lineTo(w * 0.18f, h * 0.48f)
            quadraticTo(w * 0.18f, h * 0.24f, w * 0.50f, h * 0.12f)
            quadraticTo(w * 0.82f, h * 0.24f, w * 0.82f, h * 0.48f)
            lineTo(w * 0.82f, h * 0.88f)
            close()
        }
        if (selected) {
            drawPath(arch, color = color.copy(alpha = 0.18f), style = Fill)
        }
        drawPath(arch, color = color, style = stroke)
        // Inner doorway arch
        val door = Path().apply {
            moveTo(w * 0.40f, h * 0.88f)
            lineTo(w * 0.40f, h * 0.62f)
            quadraticTo(w * 0.50f, h * 0.48f, w * 0.60f, h * 0.62f)
            lineTo(w * 0.60f, h * 0.88f)
        }
        drawPath(door, color = color, style = if (selected) Fill else stroke)
    }
}

@Composable
fun LuxuryPrayerNavIcon(selected: Boolean, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = Stroke(width = if (selected) 2.2.dp.toPx() else 1.7.dp.toPx(), cap = StrokeCap.Round)
        val r = w * 0.39f
        if (selected) {
            drawCircle(color = color.copy(alpha = 0.18f), radius = r, center = Offset(cx, cy))
        }
        drawCircle(color = color, radius = r, center = Offset(cx, cy), style = stroke)
        // Clock hands
        drawLine(color = color, start = Offset(cx, cy), end = Offset(cx, cy - r * 0.52f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(color = color, start = Offset(cx, cy), end = Offset(cx + r * 0.42f, cy + r * 0.14f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        // Small crest dot at top
        drawCircle(color = color, radius = 1.6.dp.toPx(), center = Offset(cx, h * 0.08f))
    }
}

@Composable
fun LuxuryQuranNavIcon(selected: Boolean, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = if (selected) 2.1.dp.toPx() else 1.65.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val leftPage = Path().apply {
            moveTo(w * 0.50f, h * 0.80f)
            quadraticTo(w * 0.30f, h * 0.72f, w * 0.10f, h * 0.76f)
            lineTo(w * 0.10f, h * 0.24f)
            quadraticTo(w * 0.30f, h * 0.18f, w * 0.50f, h * 0.28f)
            close()
        }
        val rightPage = Path().apply {
            moveTo(w * 0.50f, h * 0.80f)
            quadraticTo(w * 0.70f, h * 0.72f, w * 0.90f, h * 0.76f)
            lineTo(w * 0.90f, h * 0.24f)
            quadraticTo(w * 0.70f, h * 0.18f, w * 0.50f, h * 0.28f)
            close()
        }
        if (selected) {
            drawPath(leftPage, color = color.copy(alpha = 0.20f), style = Fill)
            drawPath(rightPage, color = color.copy(alpha = 0.20f), style = Fill)
        }
        drawPath(leftPage, color = color, style = stroke)
        drawPath(rightPage, color = color, style = stroke)
        // Gold bookmark line
        drawLine(color = color, start = Offset(w * 0.50f, h * 0.28f), end = Offset(w * 0.50f, h * 0.88f), strokeWidth = stroke.width, cap = StrokeCap.Round)
    }
}

@Composable
fun LuxuryQiblaNavIcon(selected: Boolean, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = Stroke(width = if (selected) 2.1.dp.toPx() else 1.65.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val r = w * 0.40f
        if (selected) {
            drawCircle(color = color.copy(alpha = 0.16f), radius = r, center = Offset(cx, cy))
        }
        drawCircle(color = color, radius = r, center = Offset(cx, cy), style = stroke)
        // Compass needle tilted northeast
        val needle = Path().apply {
            moveTo(cx + r * 0.44f, cy - r * 0.44f)
            lineTo(cx + r * 0.12f, cy + r * 0.12f)
            lineTo(cx - r * 0.44f, cy + r * 0.44f)
            lineTo(cx - r * 0.12f, cy - r * 0.12f)
            close()
        }
        drawPath(needle, color = color, style = if (selected) Fill else stroke)
    }
}

@Composable
fun LuxuryMoreNavIcon(selected: Boolean, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(22.dp)) {
        val w = size.width
        val stroke = Stroke(width = if (selected) 2.0.dp.toPx() else 1.6.dp.toPx(), cap = StrokeCap.Round)
        val s = w * 0.28f
        val cr = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        val positions = listOf(
            Offset(w * 0.16f, w * 0.16f),
            Offset(w * 0.56f, w * 0.16f),
            Offset(w * 0.16f, w * 0.56f),
            Offset(w * 0.56f, w * 0.56f)
        )
        positions.forEachIndexed { idx, pos ->
            val fillNow = selected || idx == 1
            if (fillNow && selected) {
                drawRoundRect(color = color.copy(alpha = 0.24f), topLeft = pos, size = Size(s, s), cornerRadius = cr)
            }
            if (idx == 1) {
                // Diamond accent tile
                val cx = pos.x + s / 2f
                val cy = pos.y + s / 2f
                val d = s * 0.56f
                val diamond = Path().apply {
                    moveTo(cx, cy - d)
                    lineTo(cx + d, cy)
                    lineTo(cx, cy + d)
                    lineTo(cx - d, cy)
                    close()
                }
                drawPath(diamond, color = color, style = if (selected) Fill else stroke)
            } else {
                drawRoundRect(color = color, topLeft = pos, size = Size(s, s), cornerRadius = cr, style = stroke)
            }
        }
    }
}
