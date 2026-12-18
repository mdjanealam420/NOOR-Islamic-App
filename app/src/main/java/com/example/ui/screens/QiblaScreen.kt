package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserPreferences
import com.example.domain.qibla.CompassAccuracy
import com.example.domain.qibla.CompassReading
import com.example.domain.qibla.QiblaCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteDarkGreen
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QiblaScreen(
    prefs: UserPreferences,
    compassReading: CompassReading,
    qiblaBearing: Double,
    distanceKm: Double,
    onBack: () -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    var showCalibrationDialog by remember { mutableStateOf(false) }

    val relativeQibla = ((qiblaBearing - compassReading.azimuthDegrees + 360.0) % 360.0).toFloat()
    val angleDiff = abs(((qiblaBearing - compassReading.azimuthDegrees + 540.0) % 360.0) - 180.0)
    val isFacingQibla = compassReading.sensorsAvailable && angleDiff <= 6.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text(strings.qiblaCompass, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(onClick = { showCalibrationDialog = true }) {
                    Icon(Icons.Outlined.Info, contentDescription = strings.calibrationTitle)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBn) prefs.cityNameBn else prefs.cityNameEn,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (!compassReading.sensorsAvailable) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WarningAmber.copy(alpha = 0.16f)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = WarningAmber)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(strings.sensorUnavailable, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Live Rotating Compass Dial + Kaaba Pointer
            Box(
                modifier = Modifier.size(290.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerR = size.minDimension * 0.46f

                    drawCircle(
                        color = MatteDarkGreen,
                        radius = outerR
                    )
                    drawCircle(
                        color = if (isFacingQibla) SuccessGreen else SoftGold,
                        radius = outerR,
                        style = Stroke(width = if (isFacingQibla) 8f else 5f)
                    )

                    // Rotate compass rose opposite device azimuth so N always points North
                    rotate(degrees = -compassReading.azimuthDegrees, pivot = Offset(cx, cy)) {
                        for (deg in 0 until 360 step 10) {
                            val rad = Math.toRadians(deg - 90.0)
                            val isMajor = deg % 90 == 0
                            val isMed = deg % 30 == 0
                            val inner = outerR * (if (isMajor) 0.80f else if (isMed) 0.86f else 0.91f)
                            val outer = outerR * 0.96f
                            drawLine(
                                color = if (deg == 0) Color(0xFFE5534B) else Color.White.copy(alpha = if (isMajor) 0.9f else 0.45f),
                                start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                                end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                                strokeWidth = if (isMajor) 4f else 2f
                            )
                        }
                    }

                    // Rotate Qibla Kaaba needle to relative Qibla angle
                    rotate(degrees = relativeQibla, pivot = Offset(cx, cy)) {
                        val needlePath = Path().apply {
                            moveTo(cx, cy - outerR * 0.78f)
                            lineTo(cx - 16f, cy)
                            lineTo(cx, cy + 28f)
                            lineTo(cx + 16f, cy)
                            close()
                        }
                        drawPath(needlePath, color = SoftGold)
                        // Kaaba square marker at tip
                        drawRect(
                            color = Color(0xFF111111),
                            topLeft = Offset(cx - 13f, cy - outerR * 0.88f),
                            size = androidx.compose.ui.geometry.Size(26f, 26f)
                        )
                        drawRect(
                            color = SoftGold,
                            topLeft = Offset(cx - 13f, cy - outerR * 0.88f),
                            size = androidx.compose.ui.geometry.Size(26f, 26f),
                            style = Stroke(width = 3f)
                        )
                    }

                    drawCircle(color = SoftGold, radius = 10f, center = Offset(cx, cy))
                }
            }

            if (isFacingQibla) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SuccessGreen
                ) {
                    Text(
                        text = strings.facingQibla,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.qiblaAngle, style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = String.format(Locale.ENGLISH, "%.1f° %s", qiblaBearing, QiblaCalculator.cardinalLabel(qiblaBearing)),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.distanceToKaaba, style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = String.format(Locale.ENGLISH, "%,.0f km", distanceKm),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.calibrationTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Start
                    )
                }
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
