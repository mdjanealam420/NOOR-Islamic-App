package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserPreferences
import com.example.domain.qibla.CompassAccuracy
import com.example.domain.qibla.CompassReading
import com.example.domain.qibla.QiblaCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryStatTile
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.components.isLuxuryDarkTheme
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmGold
import com.example.ui.theme.WarningAmber
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    prefs: UserPreferences,
    compassReading: CompassReading,
    qiblaBearing: Double,
    distanceKm: Double,
    onBack: () -> Unit,
    showBackButton: Boolean = true
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val isDark = isLuxuryDarkTheme()
    var showCalibrationDialog by remember { mutableStateOf(false) }

    val relativeQibla = ((qiblaBearing - compassReading.azimuthDegrees + 360.0) % 360.0).toFloat()
    val angleDiff = abs(((qiblaBearing - compassReading.azimuthDegrees + 540.0) % 360.0) - 180.0)
    val isFacingQibla = compassReading.sensorsAvailable && angleDiff <= 6.0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(DarkForestGreen, MatteBlack, MatteBlack))
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_luxury_arch_hero_1797609621624),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().alpha(0.14f),
            contentScale = ContentScale.Crop
        )
        IslamicGeometricOverlay(
            modifier = Modifier.fillMaxSize(),
            lineColor = ChampagneGold.copy(alpha = 0.05f),
            cellSizeDp = 64.dp
        )

        Column(modifier = Modifier.fillMaxSize()) {
            if (showBackButton) {
                LuxurySubScreenHeader(
                    title = strings.qiblaCompass,
                    arabicTitle = "اتجاه القبلة",
                    onBack = onBack,
                    actions = {
                        IconButton(onClick = { showCalibrationDialog = true }) {
                            Icon(Icons.Outlined.Info, contentDescription = strings.calibrationTitle, tint = ChampagneGold)
                        }
                    }
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "اتجاه القبلة",
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            color = ChampagneHighlight
                        )
                        Text(
                            text = strings.qiblaCompass,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = SoftIvory
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MatteBlack.copy(alpha = 0.65f),
                        border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.45f))
                    ) {
                        IconButton(onClick = { showCalibrationDialog = true }) {
                            Icon(Icons.Outlined.Info, contentDescription = strings.calibrationTitle, tint = ChampagneHighlight)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Location pill
                Surface(
                    shape = CircleShape,
                    color = DeepEmerald.copy(alpha = 0.72f),
                    border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBn) prefs.cityNameBn else prefs.cityNameEn,
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftIvory
                        )
                    }
                }

                if (!compassReading.sensorsAvailable) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = WarningAmber.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f))
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = WarningAmber)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(strings.sensorUnavailable, style = MaterialTheme.typography.bodyMedium, color = SoftIvory)
                        }
                    }
                }

                // Luxury Astrolabe Compass Dial
                Box(
                    modifier = Modifier
                        .size(318.dp)
                        .shadow(22.dp, CircleShape, ambientColor = Color.Black, spotColor = if (isFacingQibla) SuccessGreen else ChampagneGold),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = size.minDimension * 0.47f

                        // Outer metallic gold ring halo
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(DeepEmerald, MatteBlack),
                                center = Offset(cx, cy),
                                radius = outerR
                            ),
                            radius = outerR
                        )
                        drawCircle(
                            brush = Brush.sweepGradient(
                                if (isFacingQibla) listOf(SuccessGreen, ChampagneHighlight, SuccessGreen)
                                else listOf(WarmGold, ChampagneHighlight, WarmGold, ChampagneGold)
                            ),
                            radius = outerR,
                            style = Stroke(width = if (isFacingQibla) 9f else 5f)
                        )
                        drawCircle(
                            color = ChampagneGold.copy(alpha = 0.24f),
                            radius = outerR * 0.78f,
                            style = Stroke(width = 1.6f)
                        )
                        drawCircle(
                            color = ChampagneGold.copy(alpha = 0.18f),
                            radius = outerR * 0.56f,
                            style = Stroke(width = 1.2f)
                        )

                        val labelPaint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            textAlign = android.graphics.Paint.Align.CENTER
                        }

                        // Rotate compass rose opposite device azimuth so N always points North
                        rotate(degrees = -compassReading.azimuthDegrees, pivot = Offset(cx, cy)) {
                            for (deg in 0 until 360 step 5) {
                                val rad = Math.toRadians(deg - 90.0)
                                val isMajor = deg % 90 == 0
                                val isMed = deg % 30 == 0
                                val inner = outerR * (if (isMajor) 0.83f else if (isMed) 0.87f else 0.92f)
                                val outer = outerR * 0.965f
                                drawLine(
                                    color = if (deg == 0) Color(0xFFE5685E)
                                    else ChampagneHighlight.copy(alpha = if (isMajor) 0.95f else if (isMed) 0.55f else 0.25f),
                                    start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                                    end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                                    strokeWidth = if (isMajor) 4.2f else if (isMed) 2.2f else 1.2f
                                )
                            }

                            val directions = listOf(
                                0 to "N", 45 to "NE", 90 to "E", 135 to "SE",
                                180 to "S", 225 to "SW", 270 to "W", 315 to "NW"
                            )
                            directions.forEach { (deg, txt) ->
                                val rad = Math.toRadians(deg - 90.0)
                                val isCard = deg % 90 == 0
                                val r = outerR * 0.68f
                                val tx = cx + (r * cos(rad)).toFloat()
                                val ty = cy + (r * sin(rad)).toFloat() + 10f
                                labelPaint.color = if (deg == 0) android.graphics.Color.parseColor("#FF7A70")
                                else if (isCard) android.graphics.Color.parseColor("#F7F3EA")
                                else android.graphics.Color.parseColor("#D9BC7B")
                                labelPaint.textSize = if (isCard) 34f else 22f
                                labelPaint.isFakeBoldText = isCard
                                drawContext.canvas.nativeCanvas.drawText(txt, tx, ty, labelPaint)
                            }
                        }

                        // Rotate Qibla pointer needle
                        rotate(degrees = relativeQibla, pivot = Offset(cx, cy)) {
                            val needlePath = Path().apply {
                                moveTo(cx, cy - outerR * 0.78f)
                                lineTo(cx - 20f, cy - 30f)
                                lineTo(cx, cy - 48f)
                                lineTo(cx + 20f, cy - 30f)
                                close()
                            }
                            drawPath(needlePath, color = if (isFacingQibla) SuccessGreen else ChampagneHighlight)
                            // Luxury Kaaba diamond marker at outer edge
                            drawRect(
                                color = MatteBlack,
                                topLeft = Offset(cx - 14f, cy - outerR * 0.90f),
                                size = androidx.compose.ui.geometry.Size(28f, 28f)
                            )
                            drawRect(
                                color = if (isFacingQibla) SuccessGreen else ChampagneGold,
                                topLeft = Offset(cx - 14f, cy - outerR * 0.90f),
                                size = androidx.compose.ui.geometry.Size(28f, 28f),
                                style = Stroke(width = 3.2f)
                            )
                        }
                    }

                    // Kaaba Emblem Centerpiece
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, if (isFacingQibla) SuccessGreen else ChampagneGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_kaaba_emblem),
                            contentDescription = "Kaaba Emblem",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                if (isFacingQibla) {
                    Surface(shape = CircleShape, color = SuccessGreen) {
                        Text(
                            text = strings.facingQibla,
                            color = SoftIvory,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 9.dp)
                        )
                    }
                } else {
                    GoldPillBadge(
                        text = if (isBn) "কাবা নির্দেশকের সাথে সারিবদ্ধ করুন" else "ALIGN NEEDLE WITH KAABA",
                        darkBg = true
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LuxuryStatTile(
                        label = strings.qiblaAngle,
                        value = String.format(Locale.ENGLISH, "%.1f° %s", qiblaBearing, QiblaCalculator.cardinalLabel(qiblaBearing)),
                        modifier = Modifier.weight(1f),
                        onDarkSurface = true
                    )
                    LuxuryStatTile(
                        label = strings.distanceToKaaba,
                        value = String.format(Locale.ENGLISH, "%,.0f km", distanceKm),
                        modifier = Modifier.weight(1f),
                        onDarkSurface = true
                    )
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MatteBlack.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.28f))
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val accText = when (compassReading.accuracy) {
                            CompassAccuracy.HIGH -> if (isBn) "উচ্চ নির্ভুলতা" else "High Accuracy"
                            CompassAccuracy.MEDIUM -> if (isBn) "মাঝারি নির্ভুলতা" else "Medium Accuracy"
                            CompassAccuracy.LOW -> if (isBn) "কম নির্ভুলতা — ক্যালিব্রেট করুন" else "Low Accuracy — Calibrate"
                            CompassAccuracy.UNRELIABLE -> if (isBn) "ক্যালিব্রেশন প্রয়োজন" else "Needs Calibration"
                            CompassAccuracy.UNAVAILABLE -> if (isBn) "সেন্সর অনুপলব্ধ" else "Sensor Unavailable"
                        }
                        Text(
                            text = "${strings.calibrationTitle}: $accText",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneHighlight
                        )
                        Text(
                            text = strings.calibrationTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftIvory.copy(alpha = 0.76f),
                            textAlign = TextAlign.Start
                        )
                        Text(
                            text = if (isBn) "ডিভাইস হেডিং: ${compassReading.azimuthDegrees.toInt()}°" else "Device Heading: ${compassReading.azimuthDegrees.toInt()}°",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (showBackButton) 24.dp else 108.dp))
            }
        }
    }

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            title = { Text(strings.calibrationTitle) },
            text = { Text(strings.calibrationTip) },
            confirmButton = { TextButton(onClick = { showCalibrationDialog = false }) { Text("OK") } }
        )
    }
}
