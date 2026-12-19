package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SoftIvory

/**
 * Custom pointed Islamic Mihrab arch clip shape for crisp architectural framing.
 */
class PointedMihrabArchShape(private val archStartFraction: Float = 0.42f) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val archBaseY = h * archStartFraction
        val path = Path().apply {
            moveTo(0f, h)
            lineTo(0f, archBaseY)
            cubicTo(
                0f, archBaseY * 0.42f,
                w * 0.24f, h * 0.08f,
                w * 0.5f, 0f
            )
            cubicTo(
                w * 0.76f, h * 0.08f,
                w, archBaseY * 0.42f,
                w, archBaseY
            )
            lineTo(w, h)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Ornate double-lined champagne gold Islamic frame with corner medallions for the top Kalimah.
 */
@Composable
fun OrnateKalimahFrame(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        DarkForestGreen.copy(alpha = 0.94f),
                        MatteBlack.copy(alpha = 0.96f)
                    )
                )
            )
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val outerPad = 4.dp.toPx()
            val innerPad = 9.dp.toPx()
            val corner = 16.dp.toPx()
            val goldBright = ChampagneHighlight.copy(alpha = 0.85f)
            val goldMuted = ChampagneGold.copy(alpha = 0.42f)

            drawRoundRect(
                color = goldBright,
                topLeft = Offset(outerPad, outerPad),
                size = Size(w - outerPad * 2, h - outerPad * 2),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
                style = Stroke(width = 1.4.dp.toPx())
            )
            drawRoundRect(
                color = goldMuted,
                topLeft = Offset(innerPad, innerPad),
                size = Size(w - innerPad * 2, h - innerPad * 2),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner - 4.dp.toPx(), corner - 4.dp.toPx()),
                style = Stroke(width = 0.8.dp.toPx())
            )

            // Decorative diamond finials centered on top and bottom borders
            fun drawDiamond(cx: Float, cy: Float, r: Float) {
                val p = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 1.4f, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 1.4f, cy)
                    close()
                }
                drawPath(p, color = MatteBlack)
                drawPath(p, color = goldBright, style = Stroke(width = 1.1.dp.toPx()))
                drawCircle(color = ChampagneHighlight, radius = r * 0.35f, center = Offset(cx, cy))
            }
            drawDiamond(w / 2f, outerPad, 4.5.dp.toPx())
            drawDiamond(w / 2f, h - outerPad, 4.5.dp.toPx())

            // Corner filigree ticks
            val tick = 10.dp.toPx()
            listOf(
                Pair(innerPad, innerPad) to Pair(1f, 1f),
                Pair(w - innerPad, innerPad) to Pair(-1f, 1f),
                Pair(innerPad, h - innerPad) to Pair(1f, -1f),
                Pair(w - innerPad, h - innerPad) to Pair(-1f, -1f)
            ).forEach { (origin, dir) ->
                drawLine(
                    color = goldBright,
                    start = Offset(origin.first, origin.second + dir.second * 6.dp.toPx()),
                    end = Offset(origin.first + dir.first * tick, origin.second + dir.second * 6.dp.toPx()),
                    strokeWidth = 1.dp.toPx()
                )
                drawCircle(
                    color = ChampagneGold,
                    radius = 2.dp.toPx(),
                    center = Offset(origin.first + dir.first * 3.dp.toPx(), origin.second + dir.second * 3.dp.toPx())
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            content()
        }
    }
}

/**
 * Unobstructed Grand Sanctuary Triptych:
 * - Center: Grand Mosque Mihrab (tall primary focus)
 * - Left:   Madinah Green Dome (Masjid an-Nabawi)
 * - Right:  Holy Kaaba Sharif (Makkah)
 */
@Composable
fun SanctuaryMihrabTriptych(
    isBn: Boolean,
    onOpenQibla: () -> Unit,
    onOpenSalahGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goldBrush = Brush.verticalGradient(
        listOf(ChampagneHighlight, ChampagneGold, Color(0xFF9C7A3C))
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_sanctuary_triptych")
    ) {
        val totalW = maxWidth
        val centerHeight = (totalW * 0.90f).coerceIn(280.dp, 380.dp)
        val sideHeight = centerHeight * 0.66f
        val centerW = totalW * 0.56f
        val sideW = totalW * 0.34f

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(centerHeight + 18.dp)
        ) {
            // Subtle warm golden aura behind the sanctuary triptych
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(centerHeight)
                    .align(Alignment.Center)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ChampagneGold.copy(alpha = 0.22f),
                                DeepEmerald.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Ornamental thin gold baseline horizon shelf
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 6.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                ChampagneGold.copy(alpha = 0.65f),
                                ChampagneHighlight,
                                ChampagneGold.copy(alpha = 0.65f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // LEFT LANDMARK: Madinah Green Dome (Masjid an-Nabawi)
            LandmarkArchCard(
                imageRes = R.drawable.madinah_green_dome_1797691213695,
                contentDesc = "Masjid an-Nabawi Green Dome, Madinah",
                arabicLabel = "المسجد النبوي",
                label = if (isBn) "মসজিদে নববী" else "Green Dome",
                width = sideW,
                height = sideHeight,
                goldBrush = goldBrush,
                onClick = onOpenSalahGuide,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 2.dp)
                    .zIndex(1f)
                    .testTag("home_green_dome_landmark")
            )

            // RIGHT LANDMARK: Holy Kaaba Sharif (Makkah)
            LandmarkArchCard(
                imageRes = R.drawable.kaaba_sharif_art_1797691212112,
                contentDesc = "Holy Kaaba Sharif, Makkah",
                arabicLabel = "الكعبة المشرفة",
                label = if (isBn) "কাবা শরীফ" else "Kaaba Sharif",
                width = sideW,
                height = sideHeight,
                goldBrush = goldBrush,
                onClick = onOpenQibla,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 2.dp)
                    .zIndex(1f)
                    .testTag("home_kaaba_landmark")
            )

            // CENTER PRIMARY FOCUS: Grand Mosque Mihrab Arch
            val mihrabShape = PointedMihrabArchShape(archStartFraction = 0.44f)
            Box(
                modifier = Modifier
                    .width(centerW)
                    .height(centerHeight)
                    .align(Alignment.BottomCenter)
                    .zIndex(3f)
                    .padding(bottom = 2.dp)
                    .shadow(
                        elevation = 20.dp,
                        shape = mihrabShape,
                        ambientColor = ChampagneGold.copy(alpha = 0.55f),
                        spotColor = ChampagneGold.copy(alpha = 0.55f)
                    )
                    .clip(mihrabShape)
                    .border(width = 2.2.dp, brush = goldBrush, shape = mihrabShape)
                    .background(MatteBlack)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.grand_mihrab_center_1797691212180),
                    contentDescription = "Grand Mosque Mihrab",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Only a razor-light rim fade at the very bottom floor to blend into dark sanctuary
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, MatteBlack.copy(alpha = 0.72f))
                            )
                        )
                )
                // Subtle golden inner arch contour line
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val inset = 6.dp.toPx()
                    val startY = h * 0.44f
                    val p = Path().apply {
                        moveTo(inset, h)
                        lineTo(inset, startY)
                        cubicTo(inset, startY * 0.44f, w * 0.25f, h * 0.11f, w * 0.5f, inset + 4.dp.toPx())
                        cubicTo(w * 0.75f, h * 0.11f, w - inset, startY * 0.44f, w - inset, startY)
                        lineTo(w - inset, h)
                    }
                    drawPath(p, color = ChampagneHighlight.copy(alpha = 0.55f), style = Stroke(width = 0.9.dp.toPx()))
                }
            }

            // Crown crescent finial perched at the apex of the central Mihrab
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = 2.dp)
                    .zIndex(4f)
                    .size(20.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawCircle(
                        color = ChampagneHighlight,
                        radius = 7.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = MatteBlack,
                        radius = 5.4.dp.toPx(),
                        center = Offset(cx + 2.2.dp.toPx(), cy - 1.4.dp.toPx())
                    )
                    drawCircle(
                        color = ChampagneHighlight,
                        radius = 1.6.dp.toPx(),
                        center = Offset(cx + 3.2.dp.toPx(), cy - 2.2.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
private fun LandmarkArchCard(
    imageRes: Int,
    contentDesc: String,
    arabicLabel: String,
    label: String,
    width: Dp,
    height: Dp,
    goldBrush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val archShape = PointedMihrabArchShape(archStartFraction = 0.38f)
    Column(
        modifier = modifier
            .width(width)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .shadow(
                    elevation = 12.dp,
                    shape = archShape,
                    ambientColor = DeepEmerald,
                    spotColor = ChampagneGold.copy(alpha = 0.35f)
                )
                .clip(archShape)
                .border(width = 1.5.dp, brush = goldBrush, shape = archShape)
                .background(DarkForestGreen)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = contentDesc,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Soft bottom label scrim so the mosque dome & Kaaba remain fully visible above
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, MatteBlack.copy(alpha = 0.88f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp, start = 4.dp, end = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = arabicLabel,
                    fontFamily = AmiriFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChampagneHighlight,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    color = SoftIvory.copy(alpha = 0.92f),
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
