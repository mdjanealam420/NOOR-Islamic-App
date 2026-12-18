package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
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
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a subtle Islamic 8-pointed star (Rub el Hizb) geometric lattice background on Canvas.
 */
@Composable
fun IslamicGeometricOverlay(
    modifier: Modifier = Modifier,
    lineColor: Color = ChampagneGold.copy(alpha = 0.12f),
    cellSizeDp: Dp = 60.dp
) {
    Canvas(modifier = modifier) {
        val cell = cellSizeDp.toPx()
        val cols = (size.width / cell).toInt() + 2
        val rows = (size.height / cell).toInt() + 2
        val stroke = Stroke(width = 1.0f)

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val cx = c * cell
                val cy = r * cell
                val radius = cell * 0.30f
                drawRect(
                    color = lineColor,
                    topLeft = Offset(cx - radius, cy - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = stroke
                )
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
    accentColor: Color = ChampagneGold,
    textColor: Color = DeepEmerald
) {
    Box(
        modifier = modifier.size(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rOuter = size.minDimension * 0.46f
            val rInner = rOuter * 0.74f
            val path = Path()
            for (i in 0 until 16) {
                val angle = Math.toRadians((i * 22.5) - 90.0)
                val r = if (i % 2 == 0) rOuter else rInner
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = accentColor.copy(alpha = 0.16f))
            drawPath(path, color = accentColor, style = Stroke(width = 2.0f))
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

/**
 * Luxury full-screen animated splash screen with matte black / emerald mihrab arch backdrop
 * and spinning champagne gold filigree halo.
 */
@Composable
fun NoorSplashOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    val scale = remember { Animatable(0.84f) }
    val contentAlpha = remember { Animatable(0f) }
    val infinite = rememberInfiniteTransition(label = "splash_ring")
    val ringRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = AnimRepeatMode.Restart
        ),
        label = "ring_rot"
    )

    LaunchedEffect(visible) {
        if (visible) {
            contentAlpha.animateTo(1f, animationSpec = tween(500, easing = FastOutSlowInEasing))
            scale.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
            delay(1300)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(450))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MatteBlack)
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_luxury_arch_hero_1797609621624),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.36f),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MatteBlack.copy(alpha = 0.72f),
                                DarkForestGreen.copy(alpha = 0.65f),
                                MatteBlack.copy(alpha = 0.94f)
                            )
                        )
                    )
            )
            IslamicGeometricOverlay(
                modifier = Modifier.fillMaxSize(),
                lineColor = ChampagneGold.copy(alpha = 0.06f),
                cellSizeDp = 72.dp
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(32.dp)
                    .alpha(contentAlpha.value)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(164.dp)) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(ringRotation)
                    ) {
                        val r = size.minDimension * 0.48f
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(Color.Transparent, ChampagneGold, Color.Transparent, ChampagneHighlight)
                            ),
                            radius = r,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        for (i in 0 until 8) {
                            val angle = Math.toRadians(i * 45.0)
                            drawCircle(
                                color = ChampagneGold.copy(alpha = 0.7f),
                                radius = 2.5.dp.toPx(),
                                center = Offset(
                                    size.width / 2f + (r * cos(angle)).toFloat(),
                                    size.height / 2f + (r * sin(angle)).toFloat()
                                )
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size((118 * scale.value).dp)
                            .clip(CircleShape)
                            .background(DarkForestGreen.copy(alpha = 0.92f))
                            .border(1.5.dp, ChampagneGold.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        NoorLuxuryEmblem(size = 72.dp)
                    }
                }
                Spacer(modifier = Modifier.height(28.dp))
                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    color = ChampagneGold.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "نور الهداية",
                    fontFamily = AmiriFontFamily,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChampagneHighlight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.width(24.dp).height(1.dp).background(ChampagneGold.copy(alpha = 0.5f)))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "NOOR AL-HIDAYAH",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SoftIvory,
                        letterSpacing = 4.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.width(24.dp).height(1.dp).background(ChampagneGold.copy(alpha = 0.5f)))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Your Complete Islamic Life Companion",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftIvory.copy(alpha = 0.74f),
                    letterSpacing = 0.4.sp
                )
                Spacer(modifier = Modifier.height(44.dp))
                Text(
                    text = "CRAFTED BY MD. JANE ALAM",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ChampagneGold.copy(alpha = 0.72f),
                    letterSpacing = 2.sp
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
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenPlayer),
        shape = RoundedCornerShape(20.dp),
        color = MatteBlack.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.36f))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DeepEmerald)
                            .border(1.dp, ChampagneGold.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (state.currentSurahNumber ?: 0).toString(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneHighlight
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.title.ifBlank { "Recitation" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = SoftIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (state.isBuffering) "Buffering recitation..." else "Mishary Rashid Alafasy",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onCycleRepeat) {
                        Icon(
                            imageVector = if (state.repeatMode == RepeatMode.REPEAT_AYAH) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Repeat mode",
                            tint = if (state.repeatMode == RepeatMode.NONE) SoftIvory.copy(alpha = 0.5f) else ChampagneHighlight
                        )
                    }
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            tint = ChampagneHighlight
                        )
                    }
                    IconButton(onClick = onStop) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Stop audio",
                            tint = SoftIvory.copy(alpha = 0.7f)
                        )
                    }
                }
            }
            val progress = if (state.durationMs > 0) {
                (state.positionMs.toFloat() / state.durationMs.toFloat()).coerceIn(0f, 1f)
            } else 0f
            if (state.isBuffering) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(2.5.dp),
                    color = ChampagneGold,
                    trackColor = DarkForestGreen
                )
            } else {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(2.5.dp),
                    color = ChampagneGold,
                    trackColor = DarkForestGreen
                )
            }
        }
    }
}
