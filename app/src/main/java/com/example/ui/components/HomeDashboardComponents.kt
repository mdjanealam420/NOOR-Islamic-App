package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SalahRecordEntity
import com.example.data.local.UserPreferences
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerName
import com.example.i18n.AppLanguage
import com.example.ui.screens.formatMinutesOfDay
import com.example.ui.screens.prayerArabicName
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftIvory
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Minimal watch-style live clock section with zero boxy card framing.
 */
@Composable
fun LuxuryLiveClockSection(
    liveMain: String,
    liveSec: String,
    liveAmPm: String,
    gregorianText: String,
    hijriText: String,
    cityLabel: String,
    gpsLabel: String,
    isGpsActive: Boolean,
    isBn: Boolean,
    liveDotAlpha: Float,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Large luminous timepiece clock
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = liveMain,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 54.sp,
                fontWeight = FontWeight.Light,
                color = SoftIvory,
                letterSpacing = (-1.5).sp
            )
            Column(
                modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (liveAmPm.isNotBlank()) {
                    Text(
                        text = liveAmPm,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = ChampagneHighlight
                    )
                }
                Text(
                    text = liveSec,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Medium,
                    color = ChampagneGold
                )
            }
        }

        // Hairline ornamental diamond rule
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 44.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(0.7.dp)
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, ChampagneGold.copy(alpha = 0.6f))))
            )
            Canvas(modifier = Modifier.padding(horizontal = 8.dp).size(7.dp)) {
                val r = size.minDimension / 2f
                val path = Path().apply {
                    moveTo(r, 0f)
                    lineTo(size.width, r)
                    lineTo(r, size.height)
                    lineTo(0f, r)
                    close()
                }
                drawPath(path, ChampagneHighlight)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(0.7.dp)
                    .background(Brush.horizontalGradient(listOf(ChampagneGold.copy(alpha = 0.6f), Color.Transparent)))
            )
        }

        // Gregorian & Hijri date pair
        Text(
            text = gregorianText,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.3.sp,
            color = SoftIvory.copy(alpha = 0.86f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = hijriText,
            fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = ChampagneHighlight,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quiet inline location indicator (no bulky pill/card)
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onLocationClick)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("home_location_pill"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isGpsActive) Icons.Outlined.GpsFixed else Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = cityLabel,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = SoftIvory.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "  •  ",
                fontSize = 10.sp,
                color = ChampagneGold.copy(alpha = 0.55f)
            )
            Box(
                modifier = Modifier
                    .size(5.5.dp)
                    .alpha(liveDotAlpha)
                    .background(ChampagneHighlight, CircleShape)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = gpsLabel,
                fontSize = 10.sp,
                letterSpacing = 0.4.sp,
                color = ChampagneGold.copy(alpha = 0.92f)
            )
        }
    }
}

/**
 * Single refined horizontal watch-instrument countdown widget with slim gold progress vernier.
 */
@Composable
fun LuxuryNextPrayerStrip(
    prayerBnName: String,
    prayerEnName: String,
    prayerArabic: String,
    prayerTimeText: String,
    countdownText: String,
    progressFraction: Float,
    reminderLabel: String,
    remindersEnabled: Boolean,
    syncLabel: String,
    isBn: Boolean,
    onOpenPrayerTab: () -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0.03f, 1f),
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "next_prayer_progress"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        DarkForestGreen.copy(alpha = 0.62f),
                        DeepEmerald.copy(alpha = 0.42f),
                        DarkForestGreen.copy(alpha = 0.62f)
                    )
                )
            )
            .clickable(onClick = onOpenPrayerTab)
            .padding(horizontal = 18.dp, vertical = 16.dp)
            .testTag("home_next_prayer_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = if (isBn) "পরবর্তী নামায" else "NEXT PRAYER",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.8.sp,
                    color = ChampagneGold.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isBn) prayerBnName else prayerEnName,
                        fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.titleLarge.fontFamily,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftIvory
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = prayerArabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        color = ChampagneHighlight
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = countdownText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ChampagneHighlight,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = prayerTimeText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.5.sp,
                    color = SoftIvory.copy(alpha = 0.78f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Ultra-slim champagne gold vernier progress track with luminous indicator bead
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            val cy = size.height / 2f
            val endX = size.width * animatedProgress

            drawLine(
                color = SoftIvory.copy(alpha = 0.16f),
                start = Offset(0f, cy),
                end = Offset(size.width, cy),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                brush = Brush.horizontalGradient(listOf(ChampagneGold.copy(alpha = 0.6f), ChampagneHighlight)),
                start = Offset(0f, cy),
                end = Offset(endX, cy),
                strokeWidth = 2.6.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = ChampagneHighlight.copy(alpha = 0.30f),
                radius = 5.5.dp.toPx(),
                center = Offset(endX, cy)
            )
            drawCircle(
                color = ChampagneHighlight,
                radius = 2.8.dp.toPx(),
                center = Offset(endX, cy)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenNotifications)
                .testTag("home_reminder_status_row"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (remindersEnabled) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                    contentDescription = null,
                    tint = if (remindersEnabled) ChampagneGold else SoftIvory.copy(alpha = 0.5f),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = reminderLabel,
                    fontSize = 11.sp,
                    color = SoftIvory.copy(alpha = 0.8f)
                )
            }
            Text(
                text = syncLabel,
                fontSize = 10.sp,
                letterSpacing = 0.4.sp,
                color = ChampagneGold.copy(alpha = 0.78f)
            )
        }
    }
}

/**
 * Minimal, sophisticated five-prayer vertical timeline on an open canvas.
 * Shows Bangla + Arabic name, actual time, completed indicator, Azan alert status, and next-prayer highlight.
 */
@Composable
fun LuxuryPrayerTimeline(
    fivePrayers: List<Pair<PrayerName, Long>>,
    nextPrayer: PrayerName,
    todaySalah: SalahRecordEntity,
    prefs: UserPreferences,
    onToggleSalah: (PrayerName) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = prefs.language == AppLanguage.BENGALI
    val pulse = rememberInfiniteTransition(label = "timeline_pulse")
    val haloAlpha by pulse.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "halo_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_five_prayers_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isBn) "দৈনিক পাঁচ ওয়াক্ত" else "DAILY TIMELINE",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = ChampagneHighlight
            )
            Text(
                text = if (isBn) "আদায় চিহ্ন দিতে ট্যাপ করুন" else "Tap row to mark prayed",
                fontSize = 10.sp,
                color = SoftIvory.copy(alpha = 0.52f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        fivePrayers.forEachIndexed { idx, (prayer, timeMillis) ->
            val isNext = nextPrayer == prayer
            val isDone = when (prayer) {
                PrayerName.FAJR -> todaySalah.fajr
                PrayerName.DHUHR -> todaySalah.dhuhr
                PrayerName.ASR -> todaySalah.asr
                PrayerName.MAGHRIB -> todaySalah.maghrib
                PrayerName.ISHA -> todaySalah.isha
                else -> false
            }
            val notifyOn = prefs.notificationsEnabled && prefs.isPrayerNotifyEnabled(prayer)
            val jamaatMin = if (prefs.showLocalJamaat) prefs.jamaatMinutesFor(prayer) else -1
            val bnName = when (prayer) {
                PrayerName.FAJR -> "ফজর"
                PrayerName.DHUHR -> "যোহর"
                PrayerName.ASR -> "আসর"
                PrayerName.MAGHRIB -> "মাগরিব"
                PrayerName.ISHA -> "ইশা"
                else -> prayer.key
            }
            val arName = prayerArabicName(prayer)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isNext) {
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    DeepEmerald.copy(alpha = 0.56f),
                                    ChampagneGold.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        } else {
                            Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .clickable { onToggleSalah(prayer) }
                    .padding(horizontal = 6.dp)
                    .height(58.dp)
                    .testTag("home_prayer_row_${prayer.key}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Vertical timeline rail + node
                Box(
                    modifier = Modifier
                        .width(28.dp)
                        .height(58.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        if (idx > 0) {
                            drawLine(
                                color = ChampagneGold.copy(alpha = 0.34f),
                                start = Offset(cx, 0f),
                                end = Offset(cx, cy - 10.dp.toPx()),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        if (idx < fivePrayers.lastIndex) {
                            drawLine(
                                color = ChampagneGold.copy(alpha = 0.34f),
                                start = Offset(cx, cy + 10.dp.toPx()),
                                end = Offset(cx, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        if (isNext) {
                            drawCircle(
                                color = ChampagneHighlight.copy(alpha = haloAlpha),
                                radius = 11.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isDone -> ChampagneHighlight
                                    isNext -> DeepEmerald
                                    else -> MatteBlack
                                }
                            )
                            .border(
                                width = if (isNext) 1.6.dp else 1.1.dp,
                                color = if (isDone || isNext) ChampagneHighlight else ChampagneGold.copy(alpha = 0.55f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = "Completed",
                                tint = MatteBlack,
                                modifier = Modifier.size(11.dp)
                            )
                        } else if (isNext) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(ChampagneHighlight)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Bangla + Arabic Prayer Name & Azan status micro-label
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = bnName,
                            fontFamily = NotoBengaliFontFamily,
                            fontSize = 15.5.sp,
                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                            color = if (isNext) ChampagneHighlight else SoftIvory
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = arName,
                            fontFamily = AmiriFontFamily,
                            fontSize = 16.sp,
                            color = if (isNext) ChampagneHighlight.copy(alpha = 0.95f) else ChampagneGold.copy(alpha = 0.72f)
                        )
                        if (isNext) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "চলমান/পরবর্তী" else "NEXT",
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = MatteBlack,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(ChampagneHighlight)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                // Azan reminder icon indicator
                Icon(
                    imageVector = if (notifyOn) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                    contentDescription = if (notifyOn) "Azan alert on" else "Azan alert off",
                    tint = if (notifyOn) ChampagneGold.copy(alpha = 0.85f) else SoftIvory.copy(alpha = 0.25f),
                    modifier = Modifier.size(14.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                // Tabular Mono Time + Optional Local Ref
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = PrayerCalculator.formatTime(timeMillis, prefs.timezoneId, prefs.use24HourTime),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 14.5.sp,
                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                        color = if (isNext) ChampagneHighlight else SoftIvory
                    )
                    if (jamaatMin >= 0) {
                        Text(
                            text = (if (isBn) "রেফ: " else "Ref: ") + formatMinutesOfDay(jamaatMin, prefs.use24HourTime),
                            fontSize = 9.5.sp,
                            color = ChampagneGold.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            if (idx < fivePrayers.lastIndex) {
                HorizontalDivider(
                    color = ChampagneGold.copy(alpha = 0.11f),
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(start = 44.dp, end = 6.dp)
                )
            }
        }
    }
}

/**
 * Compact horizontal Sunrise & Sunset horizon widget with parabolic solar arc.
 */
@Composable
fun LuxurySunriseSunsetBar(
    sunriseMillis: Long,
    sunsetMillis: Long,
    nowMillis: Long,
    timezoneId: String,
    use24Hour: Boolean,
    isBn: Boolean,
    modifier: Modifier = Modifier
) {
    val span = (sunsetMillis - sunriseMillis).coerceAtLeast(1L)
    val dayProgress = ((nowMillis - sunriseMillis).toFloat() / span.toFloat()).coerceIn(0f, 1f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.WbSunny, null, tint = ChampagneHighlight, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isBn) "সূর্যোদয়" else "SUNRISE",
                    fontSize = 9.5.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ChampagneGold
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = PrayerCalculator.formatTime(sunriseMillis, timezoneId, use24Hour),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = SoftIvory
            )
        }

        // Delicate golden solar horizon arc
        Canvas(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
                .height(32.dp)
        ) {
            val w = size.width
            val h = size.height
            val baseY = h - 4.dp.toPx()
            val arcPath = Path().apply {
                moveTo(0f, baseY)
                quadraticTo(w / 2f, -h * 0.35f, w, baseY)
            }
            drawLine(
                color = ChampagneGold.copy(alpha = 0.25f),
                start = Offset(0f, baseY),
                end = Offset(w, baseY),
                strokeWidth = 0.8.dp.toPx()
            )
            drawPath(
                path = arcPath,
                color = ChampagneGold.copy(alpha = 0.45f),
                style = Stroke(
                    width = 1.1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                )
            )
            // Compute sun position along quadratic Bezier
            val t = dayProgress
            val omt = 1f - t
            val sunX = omt * omt * 0f + 2f * omt * t * (w / 2f) + t * t * w
            val sunY = omt * omt * baseY + 2f * omt * t * (-h * 0.35f) + t * t * baseY
            drawCircle(
                color = ChampagneHighlight.copy(alpha = 0.30f),
                radius = 7.dp.toPx(),
                center = Offset(sunX, sunY)
            )
            drawCircle(
                color = ChampagneHighlight,
                radius = 3.2.dp.toPx(),
                center = Offset(sunX, sunY)
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isBn) "সূর্যাস্ত" else "SUNSET",
                    fontSize = 9.5.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ChampagneGold
                )
                Spacer(modifier = Modifier.width(5.dp))
                Icon(Icons.Outlined.WbTwilight, null, tint = ChampagneHighlight, modifier = Modifier.size(14.dp))
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = PrayerCalculator.formatTime(sunsetMillis, timezoneId, use24Hour),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = SoftIvory
            )
        }
    }
}

private data class ConciergeActionItem(
    val title: String,
    val arabic: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

/**
 * Refined 2×3 architectural quick-action grid separated by subtle gold hairlines (no heavy cards).
 */
@Composable
fun LuxuryQuickActionsGrid(
    isBn: Boolean,
    onOpenQuran: () -> Unit,
    onOpenDua: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenSalahGuide: () -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val row1 = listOf(
        ConciergeActionItem(if (isBn) "কুরআন" else "Quran", "القرآن", Icons.Outlined.MenuBook, "home_shortcut_quran", onOpenQuran),
        ConciergeActionItem(if (isBn) "দোয়া ও আযকার" else "Dua & Azkar", "الأدعية", Icons.Outlined.AutoStories, "home_shortcut_dua", onOpenDua),
        ConciergeActionItem(if (isBn) "তাসবীহ" else "Tasbih", "التسبيح", Icons.Outlined.TouchApp, "home_shortcut_tasbih", onOpenTasbih)
    )
    val row2 = listOf(
        ConciergeActionItem(if (isBn) "কিবলা" else "Qibla", "القبلة", Icons.Outlined.Explore, "home_shortcut_qibla", onOpenQibla),
        ConciergeActionItem(if (isBn) "সালাত শিক্ষা" else "Salah Guide", "الصلاة", Icons.Outlined.School, "home_shortcut_salah_guide", onOpenSalahGuide),
        ConciergeActionItem(if (isBn) "ক্যালেন্ডার" else "Calendar", "التقويم", Icons.Outlined.CalendarMonth, "home_shortcut_calendar", onOpenCalendar)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(0.6.dp, ChampagneGold.copy(alpha = 0.24f), RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(DarkForestGreen.copy(alpha = 0.28f))
    ) {
        ConciergeRow(row1)
        HorizontalDivider(color = ChampagneGold.copy(alpha = 0.16f), thickness = 0.6.dp)
        ConciergeRow(row2)
    }
}

@Composable
private fun ConciergeRow(items: List<ConciergeActionItem>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(86.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { idx, item ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(86.dp)
                    .clickable(onClick = item.onClick)
                    .padding(horizontal = 4.dp, vertical = 10.dp)
                    .testTag(item.testTag),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = ChampagneHighlight,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SoftIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = item.arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 11.sp,
                    color = ChampagneGold.copy(alpha = 0.72f),
                    maxLines = 1
                )
            }
            if (idx < items.lastIndex) {
                VerticalDivider(
                    color = ChampagneGold.copy(alpha = 0.16f),
                    thickness = 0.6.dp,
                    modifier = Modifier.height(52.dp)
                )
            }
        }
    }
}
