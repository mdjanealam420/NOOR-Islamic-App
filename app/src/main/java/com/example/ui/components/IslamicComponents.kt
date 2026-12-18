package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.audio.RepeatMode
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteDarkGreen
import com.example.ui.theme.SoftGold
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a subtle Islamic 8-pointed star (Rub el Hizb) geometric lattice background on Canvas.
 */
@Composable
fun IslamicGeometricOverlay(
    modifier: Modifier = Modifier,
    lineColor: Color = SoftGold.copy(alpha = 0.14f),
    cellSizeDp: Dp = 56.dp
) {
    Canvas(modifier = modifier) {
        val cell = cellSizeDp.toPx()
        val cols = (size.width / cell).toInt() + 2
        val rows = (size.height / cell).toInt() + 2
        val stroke = Stroke(width = 1.2f)

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cx = c * cell
                val cy = r * cell
                val radius = cell * 0.34f
                // Square 1
                drawRect(
                    color = lineColor,
                    topLeft = Offset(cx - radius, cy - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = stroke
                )
                // Rotated 45-degree diamond
                val diag = radius * 1.414f
                val path = Path().apply {
                    moveTo(cx, cy - diag)
                    lineTo(cx + diag, cy)
                    lineTo(cx, cy + diag)
                    lineTo(cx - diag, cy)
                    close()
                }
                drawPath(path = path, color = lineColor, style = stroke)
            }
        }
    }
}

/**
 * Eight-pointed Islamic star rosette badge for Ayah and Surah numbers.
 */
@Composable
fun AyahNumberMedallion(
    numberText: String,
    modifier: Modifier = Modifier,
    accentColor: Color = SoftGold,
    textColor: Color = DeepEmerald
) {
    Box(
        modifier = modifier.size(38.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rOuter = size.minDimension * 0.46f
            val rInner = rOuter * 0.72f
            val path = Path()
            for (i in 0 until 16) {
                val angle = Math.toRadians((i * 22.5) - 90.0)
                val r = if (i % 2 == 0) rOuter else rInner
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = accentColor.copy(alpha = 0.22f))
            drawPath(path, color = accentColor, style = Stroke(width = 2.2f))
        }
        Text(
            text = numberText,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = textColor
        )
    }
}

@Composable
fun NoorSplashOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    val scale = remember { Animatable(0.86f) }
    LaunchedEffect(visible) {
        if (visible) {
            scale.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
            delay(1150)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(420))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(MatteDarkGreen, DeepEmerald, Color(0xFF071D16))
                    )
                )
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            IslamicGeometricOverlay(
                modifier = Modifier.fillMaxSize(),
                lineColor = SoftGold.copy(alpha = 0.10f),
                cellSizeDp = 64.dp
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size((110 * scale.value).dp)
                        .clip(CircleShape)
                        .border(2.dp, SoftGold.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_icon_noor),
                        contentDescription = "NOOR Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "نُور",
                    fontFamily = AmiriFontFamily,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftGold
                )
                Text(
                    text = "NOOR",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 6.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Your Daily Companion for Salah, Quran & Dhikr",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.82f)
                )
            }
        }
    }
}

@Composable
fun MiniAudioPlayerBar(
    state: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onCycleRepeat: () -> Unit,
    onStop: () -> Unit,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.currentSurahNumber == null && !state.isBuffering) return

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable(onClick = onOpenPlayer),
        shape = RoundedCornerShape(16.dp),
        color = DeepEmerald,
        tonalElevation = 6.dp,
        shadowElevation = 6.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.title.ifBlank { "Recitation" },
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (state.isBuffering) "Buffering Mishary Alafasy..." else "Mishary Rashid Alafasy",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftGold.copy(alpha = 0.9f),
                        maxLines = 1
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCycleRepeat) {
                        Icon(
                            imageVector = if (state.repeatMode == RepeatMode.REPEAT_AYAH) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Repeat mode",
                            tint = if (state.repeatMode == RepeatMode.NONE) Color.White.copy(alpha = 0.65f) else SoftGold
                        )
                    }
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            tint = SoftGold
                        )
                    }
                    IconButton(onClick = onStop) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Stop audio",
                            tint = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            val progress = if (state.durationMs > 0) {
                (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
            } else 0f
            if (state.isBuffering) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = SoftGold,
                    trackColor = MatteDarkGreen
                )
            } else {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = SoftGold,
                    trackColor = MatteDarkGreen
                )
            }
        }
    }
}
