package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.assets.AsmaNameItem
import com.example.data.assets.DuaItem
import com.example.data.assets.HadithItem
import com.example.data.assets.SurahItem
import com.example.data.local.SalahRecordEntity
import com.example.data.local.UserPreferences
import com.example.data.sync.SyncStatus
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerName
import com.example.domain.prayer.toBengaliDigits
import com.example.domain.qibla.QiblaCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.PrayerDashboardState
import com.example.ui.components.ChampagneRadialProgress
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySectionHeader
import com.example.ui.components.NoorLuxuryEmblem
import com.example.ui.components.SanctuaryDarkCard
import com.example.ui.components.isLuxuryDarkTheme
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepGold
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmGold
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HomeScreen(
    dashboard: PrayerDashboardState,
    prefs: UserPreferences,
    syncStatus: SyncStatus,
    todaySalah: SalahRecordEntity,
    lastReadSurah: SurahItem?,
    dailyHadith: HadithItem?,
    dailyDua: DuaItem?,
    onToggleSalah: (PrayerName) -> Unit,
    onOpenPrayerTab: () -> Unit,
    onOpenQuran: () -> Unit,
    onContinueQuran: (Int, Int) -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenDua: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSalahGuide: () -> Unit,
    onOpenEssentialTexts: () -> Unit,
    onOpenNotifications: () -> Unit,
    onRefreshNow: () -> Unit,
    asmaNames: List<AsmaNameItem> = emptyList(),
    todayTasbihTotal: Int = 0,
    onOpenNames99: () -> Unit = {},
    onOpenSalahTracker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val isDark = isLuxuryDarkTheme()
    val tz = remember(prefs.timezoneId) { TimeZone.getTimeZone(prefs.timezoneId) }

    val liveTimeMain = remember(dashboard.nowMillis / 1000L, prefs.use24HourTime, prefs.timezoneId) {
        val pattern = if (prefs.use24HourTime) "HH:mm" else "hh:mm"
        SimpleDateFormat(pattern, Locale.US).apply { timeZone = tz }.format(Date(dashboard.nowMillis))
    }
    val liveSeconds = remember(dashboard.nowMillis / 1000L, prefs.timezoneId) {
        SimpleDateFormat("ss", Locale.US).apply { timeZone = tz }.format(Date(dashboard.nowMillis))
    }
    val liveAmPm = remember(dashboard.nowMillis / 60000L, prefs.use24HourTime, prefs.timezoneId) {
        if (prefs.use24HourTime) "" else SimpleDateFormat("a", Locale.US).apply { timeZone = tz }.format(Date(dashboard.nowMillis))
    }
    val weekdayText = remember(dashboard.nowMillis / 60000L, prefs.timezoneId, isBn) {
        SimpleDateFormat("EEEE", if (isBn) Locale.forLanguageTag("bn-BD") else Locale.US)
            .apply { timeZone = tz }
            .format(Date(dashboard.nowMillis))
    }
    val gregorianShort = remember(dashboard.nowMillis / 60000L, prefs.timezoneId) {
        SimpleDateFormat("d MMMM yyyy", Locale.US)
            .apply { timeZone = tz }
            .format(Date(dashboard.nowMillis))
    }

    val hijriDisplay = dashboard.hijriDate.formatted(isBn)

    val prayerEntries = listOf(
        Triple(PrayerName.FAJR, if (isBn) strings.fajr else "Fajr", "الفجر") to dashboard.todayTimes.fajrMillis,
        Triple(PrayerName.DHUHR, if (isBn) strings.dhuhr else "Dhuhr", "الظهر") to dashboard.todayTimes.dhuhrMillis,
        Triple(PrayerName.ASR, if (isBn) strings.asr else "Asr", "العصر") to dashboard.todayTimes.asrMillis,
        Triple(PrayerName.MAGHRIB, if (isBn) strings.maghrib else "Maghrib", "المغرب") to dashboard.todayTimes.maghribMillis,
        Triple(PrayerName.ISHA, if (isBn) strings.isha else "Isha", "العشاء") to dashboard.todayTimes.ishaMillis
    )

    fun prayerDone(name: PrayerName): Boolean = when (name) {
        PrayerName.FAJR -> todaySalah.fajr
        PrayerName.DHUHR -> todaySalah.dhuhr
        PrayerName.ASR -> todaySalah.asr
        PrayerName.MAGHRIB -> todaySalah.maghrib
        PrayerName.ISHA -> todaySalah.isha
        else -> false
    }

    val completedCount = listOf(
        todaySalah.fajr, todaySalah.dhuhr, todaySalah.asr, todaySalah.maghrib, todaySalah.isha
    ).count { it }

    val countdownText = remember(dashboard.status.remainingMillis) {
        PrayerCalculator.formatCountdown(dashboard.status.remainingMillis)
    }

    val featuredNames = remember(asmaNames) {
        if (asmaNames.size > 10) asmaNames.take(10) else asmaNames
    }

    val daylightProgress = remember(dashboard.nowMillis, dashboard.todayTimes.sunriseMillis, dashboard.todayTimes.sunsetMillis) {
        val total = (dashboard.todayTimes.sunsetMillis - dashboard.todayTimes.sunriseMillis).coerceAtLeast(1L)
        ((dashboard.nowMillis - dashboard.todayTimes.sunriseMillis).toFloat() / total.toFloat()).coerceIn(0f, 1f)
    }

    val pulse = rememberInfiniteTransition(label = "live_dot")
    val liveAlpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "live_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isDark) {
                    Brush.verticalGradient(listOf(DarkForestGreen, MatteBlack, MatteBlack))
                } else {
                    Brush.verticalGradient(listOf(SoftIvory, Color(0xFFF3ECE0), SoftIvory))
                }
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // ════════════════════════════════════════════════════════════════
            // 1. LUXURY SANCTUARY HEADER + LIVE CLOCK + HERO NEXT PRAYER ARCH
            // ════════════════════════════════════════════════════════════════
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
                        .background(MatteBlack)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_luxury_arch_hero_1797609621624),
                        contentDescription = null,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.55f),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        MatteBlack.copy(alpha = 0.78f),
                                        DarkForestGreen.copy(alpha = 0.56f),
                                        MatteBlack.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    IslamicGeometricOverlay(
                        modifier = Modifier.matchParentSize(),
                        lineColor = ChampagneGold.copy(alpha = 0.06f),
                        cellSizeDp = 64.dp
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        // Top Brand Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                NoorLuxuryEmblem(size = 38.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "نور الهداية",
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ChampagneHighlight,
                                        lineHeight = 22.sp
                                    )
                                    Text(
                                        text = "NOOR AL-HIDAYAH",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.4.sp,
                                        color = SoftIvory.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MatteBlack.copy(alpha = 0.58f),
                                    border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.35f)),
                                    modifier = Modifier.clickable(onClick = onRefreshNow)
                                ) {
                                    IconButton(
                                        onClick = onRefreshNow,
                                        modifier = Modifier.testTag("home_refresh_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Sync,
                                            contentDescription = strings.refreshNow,
                                            tint = if (syncStatus.isSyncing) ChampagneHighlight else SoftIvory.copy(alpha = 0.86f),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = MatteBlack.copy(alpha = 0.58f),
                                    border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.35f))
                                ) {
                                    Box {
                                        IconButton(
                                            onClick = onOpenNotifications,
                                            modifier = Modifier.testTag("home_notifications_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Notifications,
                                                contentDescription = strings.notificationCenter,
                                                tint = ChampagneHighlight,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 11.dp, end = 11.dp)
                                                .size(7.dp)
                                                .background(ChampagneGold, CircleShape)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Location pill & Live status
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(DeepEmerald.copy(alpha = 0.72f))
                                    .border(0.8.dp, ChampagneGold.copy(alpha = 0.32f), CircleShape)
                                    .clickable(onClick = onOpenPrayerTab)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isBn) prefs.cityNameBn else prefs.cityNameEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SoftIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .alpha(liveAlpha)
                                        .background(ChampagneHighlight, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (syncStatus.sourceLabel.contains("AlAdhan", true)) "LIVE SYNC" else "OFFLINE CALC",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                    color = ChampagneGold.copy(alpha = 0.9f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Elegant Live Clock with Seconds + Next Prayer Radial Countdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = weekdayText.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp,
                                    color = ChampagneGold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = liveTimeMain,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 44.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SoftIvory,
                                        letterSpacing = (-1).sp,
                                        lineHeight = 46.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column(modifier = Modifier.padding(bottom = 6.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = ChampagneGold.copy(alpha = 0.18f),
                                            border = BorderStroke(0.7.dp, ChampagneGold.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = liveSeconds,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ChampagneHighlight,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (liveAmPm.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = liveAmPm,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SoftIvory.copy(alpha = 0.68f),
                                                letterSpacing = 1.sp
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                val nextLabel = when (dashboard.status.nextPrayer) {
                                    PrayerName.FAJR -> strings.fajr
                                    PrayerName.DHUHR -> strings.dhuhr
                                    PrayerName.ASR -> strings.asr
                                    PrayerName.MAGHRIB -> strings.maghrib
                                    PrayerName.ISHA -> strings.isha
                                    else -> strings.fajr
                                }
                                Text(
                                    text = "${strings.nextPrayer.uppercase()} · ${nextLabel.uppercase()}",
                                    fontSize = 10.sp,
                                    letterSpacing = 1.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ChampagneGold.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = PrayerCalculator.formatTime(
                                        dashboard.status.nextPrayerTimeMillis,
                                        prefs.timezoneId,
                                        prefs.use24HourTime
                                    ),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneHighlight
                                )
                            }

                            // Radial Champagne Gold Countdown Ring
                            ChampagneRadialProgress(
                                progress = dashboard.status.progressFraction,
                                size = 122.dp,
                                strokeWidth = 6.5.dp,
                                trackColor = SoftIvory.copy(alpha = 0.14f)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (isBn) "বাকি" else "LEFT",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.4.sp,
                                        color = ChampagneGold.copy(alpha = 0.8f)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = countdownText,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SoftIvory
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = dashboard.status.currentWaqt.name,
                                        fontSize = 8.sp,
                                        letterSpacing = 1.2.sp,
                                        color = SoftIvory.copy(alpha = 0.62f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Modern Dual Hijri & Gregorian Date Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(MatteBlack.copy(alpha = 0.62f))
                                .border(0.8.dp, ChampagneGold.copy(alpha = 0.30f), RoundedCornerShape(18.dp))
                                .clickable(onClick = onOpenCalendar)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) "হিজরি তারিখ" else "HIJRI CALENDAR",
                                    fontSize = 9.sp,
                                    letterSpacing = 1.4.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = hijriDisplay,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SoftIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .height(28.dp)
                                    .width(1.dp)
                                    .background(ChampagneGold.copy(alpha = 0.3f))
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isBn) "ইংরেজি তারিখ" else "GREGORIAN",
                                    fontSize = 9.sp,
                                    letterSpacing = 1.4.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftIvory.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = gregorianShort,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SoftIvory,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // ════════════════════════════════════════════════════════════════
            // 2. SUNRISE / SUNSET & DAYLIGHT SOLAR ARC
            // ════════════════════════════════════════════════════════════════
            item {
                LuxuryCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    onClick = onOpenPrayerTab
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ChampagneGold.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WbSunny,
                                        contentDescription = strings.sunrise,
                                        tint = if (isDark) ChampagneHighlight else DeepGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = strings.sunrise.uppercase(),
                                        fontSize = 9.sp,
                                        letterSpacing = 1.2.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = PrayerCalculator.formatTime(dashboard.todayTimes.sunriseMillis, prefs.timezoneId, prefs.use24HourTime),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isDark) SoftIvory else DeepEmerald
                                    )
                                }
                            }
                            GoldPillBadge(
                                text = PrayerCalculator.formatDuration(dashboard.todayTimes.daylightDurationMillis, isBn),
                                darkBg = isDark
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = strings.sunset.uppercase(),
                                        fontSize = 9.sp,
                                        letterSpacing = 1.2.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = PrayerCalculator.formatTime(dashboard.todayTimes.sunsetMillis, prefs.timezoneId, prefs.use24HourTime),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isDark) SoftIvory else DeepEmerald
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(WarmGold.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WbTwilight,
                                        contentDescription = strings.sunset,
                                        tint = if (isDark) ChampagneGold else DeepGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        // Minimal solar horizon line
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                        ) {
                            val pad = 8.dp.toPx()
                            val trackW = size.width - pad * 2
                            val baseY = size.height * 0.72f
                            drawLine(
                                color = if (isDark) SoftIvory.copy(alpha = 0.16f) else DeepEmerald.copy(alpha = 0.14f),
                                start = Offset(pad, baseY),
                                end = Offset(size.width - pad, baseY),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            val dotX = pad + trackW * daylightProgress
                            drawLine(
                                brush = Brush.horizontalGradient(listOf(WarmGold, ChampagneHighlight)),
                                start = Offset(pad, baseY),
                                end = Offset(dotX, baseY),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = ChampagneGold.copy(alpha = 0.28f),
                                radius = 9.dp.toPx(),
                                center = Offset(dotX, baseY)
                            )
                            drawCircle(
                                color = ChampagneHighlight,
                                radius = 4.5.dp.toPx(),
                                center = Offset(dotX, baseY)
                            )
                        }
                    }
                }
            }

            // ════════════════════════════════════════════════════════════════
            // 3. FIVE DAILY PRAYERS — VERTICAL CHAMPAGNE TIMELINE
            // ════════════════════════════════════════════════════════════════
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    LuxurySectionHeader(
                        title = strings.todaysPrayers,
                        arabicSubtitle = "أوقات الصلاة اليومية",
                        actionText = if (isBn) "সব দেখুন" else "VIEW ALL",
                        onActionClick = onOpenPrayerTab
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LuxuryCard(cornerRadius = 26.dp) {
                        Column(modifier = Modifier.padding(vertical = 8.dp)) {
                            prayerEntries.forEachIndexed { index, (meta, timeMillis) ->
                                val (prayerEnum, label, arabicName) = meta
                                val isNext = dashboard.status.nextPrayer == prayerEnum
                                val isCurrent = dashboard.status.currentWaqt == prayerEnum
                                val done = prayerDone(prayerEnum)
                                val timeStr = PrayerCalculator.formatTime(timeMillis, prefs.timezoneId, prefs.use24HourTime)
                                val rowBg = when {
                                    isNext && isDark -> DeepEmerald.copy(alpha = 0.65f)
                                    isNext && !isDark -> DeepEmerald
                                    isCurrent && isDark -> ObsidianElevated.copy(alpha = 0.6f)
                                    isCurrent && !isDark -> Color(0xFFF3ECE0)
                                    else -> Color.Transparent
                                }
                                val primaryTextColor = when {
                                    isNext -> SoftIvory
                                    isDark -> SoftIvory
                                    else -> DeepEmerald
                                }
                                val secondaryTextColor = when {
                                    isNext -> ChampagneHighlight
                                    isDark -> ChampagneGold
                                    else -> DeepGold
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 2.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(rowBg)
                                        .clickable { onToggleSalah(prayerEnum) }
                                        .padding(horizontal = 12.dp, vertical = 12.dp)
                                        .testTag("home_timeline_${prayerEnum.name.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Vertical champagne rail node
                                    Box(
                                        modifier = Modifier.width(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (index > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .width(1.5.dp)
                                                    .height(14.dp)
                                                    .background(ChampagneGold.copy(alpha = 0.35f))
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(if (isNext) 13.dp else 9.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        done -> SuccessGreen
                                                        isNext -> ChampagneHighlight
                                                        isCurrent -> ChampagneGold
                                                        else -> ChampagneGold.copy(alpha = 0.35f)
                                                    }
                                                )
                                                .border(
                                                    width = if (isNext) 2.dp else 0.dp,
                                                    color = ChampagneGold.copy(alpha = 0.5f),
                                                    shape = CircleShape
                                                )
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = if (isNext || isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                                                color = primaryTextColor
                                            )
                                            if (isNext) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                GoldPillBadge(text = if (isBn) "পরবর্তী" else "NEXT", darkBg = true)
                                            }
                                        }
                                        Text(
                                            text = arabicName,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 14.sp,
                                            color = secondaryTextColor
                                        )
                                    }
                                    Text(
                                        text = timeStr,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNext) ChampagneHighlight else primaryTextColor
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (done) SuccessGreen.copy(alpha = 0.22f)
                                                else if (isNext) ChampagneGold.copy(alpha = 0.14f)
                                                else Color.Transparent
                                            )
                                            .border(
                                                1.dp,
                                                if (done) SuccessGreen else secondaryTextColor.copy(alpha = 0.45f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (done) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Prayed",
                                                tint = SuccessGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ════════════════════════════════════════════════════════════════
            // 4. PREMIUM QURAN CONTINUE READING FOIL CARD
            // ════════════════════════════════════════════════════════════════
            item {
                val surahNum = lastReadSurah?.number ?: prefs.lastReadSurah
                val surahTitle = lastReadSurah?.let { if (isBn) it.bengaliName else it.englishName } ?: "Al-Fatiha"
                val surahArabic = lastReadSurah?.arabicName ?: "سُورَةُ ٱلْفَاتِحَةِ"
                val ayahProgress = if (lastReadSurah != null && lastReadSurah.numberOfAyahs > 0) {
                    (prefs.lastReadAyah.toFloat() / lastReadSurah.numberOfAyahs.toFloat()).coerceIn(0.05f, 1f)
                } else 0.25f

                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    LuxurySectionHeader(
                        title = strings.continueReading,
                        arabicSubtitle = "القرآن الكريم",
                        actionText = if (isBn) "লাইব্রেরি" else "LIBRARY",
                        onActionClick = onOpenQuran
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .shadow(14.dp, RoundedCornerShape(28.dp), ambientColor = Color.Black, spotColor = DeepEmerald.copy(alpha = 0.4f))
                            .clip(RoundedCornerShape(28.dp))
                            .border(1.dp, ChampagneGold.copy(alpha = 0.42f), RoundedCornerShape(28.dp))
                            .clickable { onContinueQuran(surahNum, prefs.lastReadAyah) }
                            .testTag("home_continue_quran_card")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_luxury_quran_gold_1797609621363),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            MatteBlack.copy(alpha = 0.94f),
                                            DarkForestGreen.copy(alpha = 0.80f),
                                            MatteBlack.copy(alpha = 0.35f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GoldPillBadge(
                                    text = if (isBn) "সূরা ${toBengaliDigits(surahNum)}" else "SURAH $surahNum",
                                    darkBg = true
                                )
                                Text(
                                    text = surahArabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 24.sp,
                                    color = ChampagneHighlight
                                )
                            }
                            Column {
                                Text(
                                    text = surahTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftIvory
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isBn) {
                                        "আয়াত ${toBengaliDigits(prefs.lastReadAyah)} থেকে পড়া চালিয়ে যান"
                                    } else {
                                        "Resume from Ayah ${prefs.lastReadAyah}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftIvory.copy(alpha = 0.78f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(SoftIvory.copy(alpha = 0.18f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(ayahProgress)
                                                .height(4.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(listOf(WarmGold, ChampagneHighlight))
                                                )
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = ChampagneGold
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isBn) "পড়ুন" else "RESUME",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 1.sp,
                                                color = MatteBlack
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.PlayArrow,
                                                contentDescription = null,
                                                tint = MatteBlack,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ════════════════════════════════════════════════════════════════
            // 5. LUXURY BENTO DOCK: QIBLA COMPASS + SALAH TRACKER + TASBIH + CALENDAR
            // ════════════════════════════════════════════════════════════════
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    LuxurySectionHeader(
                        title = strings.quickAccess,
                        arabicSubtitle = "الأدوات اليومية"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Qibla Mini Compass Card
                        SanctuaryDarkCard(
                            modifier = Modifier
                                .weight(1f)
                                .height(166.dp),
                            onClick = onOpenQibla
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = strings.qibla.uppercase(),
                                            fontSize = 10.sp,
                                            letterSpacing = 1.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ChampagneGold
                                        )
                                        Image(
                                            painter = painterResource(id = R.drawable.img_kaaba_emblem),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .border(1.dp, ChampagneGold.copy(alpha = 0.6f), CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "${dashboard.qiblaBearing.roundToInt()}°",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 30.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ChampagneHighlight
                                        )
                                        Text(
                                            text = "${QiblaCalculator.cardinalLabel(dashboard.qiblaBearing)} · ${dashboard.distanceToKaabaKm.roundToInt()} km",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftIvory.copy(alpha = 0.72f)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (isBn) "কম্পাস খুলুন" else "Open Compass",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SoftIvory
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Salah Tracker Ring Card
                        LuxuryCard(
                            modifier = Modifier
                                .weight(1f)
                                .height(166.dp),
                            cornerRadius = 28.dp,
                            onClick = onOpenSalahTracker
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = strings.salahTracker.uppercase(),
                                    fontSize = 10.sp,
                                    letterSpacing = 1.3.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) ChampagneGold else DeepGold,
                                    maxLines = 1
                                )
                                ChampagneRadialProgress(
                                    progress = completedCount / 5f,
                                    size = 78.dp,
                                    strokeWidth = 6.dp,
                                    trackColor = if (isDark) SoftIvory.copy(alpha = 0.14f) else DeepEmerald.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = if (isBn) "${toBengaliDigits(completedCount)}/৫" else "$completedCount/5",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) SoftIvory else DeepEmerald
                                    )
                                }
                                Text(
                                    text = if (isBn) "আজকের নামায" else "Today's Prayers",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Row 2: Tasbih & Islamic Calendar Shortcuts
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LuxuryCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 22.dp,
                            onClick = onOpenTasbih
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(DeepEmerald),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.TouchApp,
                                        contentDescription = strings.tasbih,
                                        tint = ChampagneHighlight,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = strings.tasbih,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) SoftIvory else DeepEmerald,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (isBn) "আজ ${toBengaliDigits(todayTasbihTotal)}" else "$todayTasbihTotal today",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        color = if (isDark) ChampagneGold else DeepGold
                                    )
                                }
                            }
                        }
                        LuxuryCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 22.dp,
                            onClick = onOpenCalendar
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(DeepEmerald),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = strings.calendar,
                                        tint = ChampagneHighlight,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = strings.calendar,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) SoftIvory else DeepEmerald,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (isBn) "হিজরি ও রমযান" else "Hijri & Ramadan",
                                        fontSize = 11.sp,
                                        color = if (isDark) ChampagneGold else DeepGold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Row 3: Salah Guide & Essential Texts refined pill buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LuxuryCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 18.dp,
                            onClick = onOpenSalahGuide
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.School,
                                    contentDescription = null,
                                    tint = if (isDark) ChampagneGold else DeepEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = strings.salahGuide,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) SoftIvory else DeepEmerald,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        LuxuryCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 18.dp,
                            onClick = onOpenEssentialTexts
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = null,
                                    tint = if (isDark) ChampagneGold else DeepEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = strings.essentialTexts,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) SoftIvory else DeepEmerald,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // ════════════════════════════════════════════════════════════════
            // 6. BEAUTIFUL 99 NAMES OF ALLAH SPOTLIGHT CAROUSEL
            // ════════════════════════════════════════════════════════════════
            if (featuredNames.isNotEmpty()) {
                item {
                    Column {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            LuxurySectionHeader(
                                title = strings.names99,
                                arabicSubtitle = "أسماء الله الحسنى",
                                actionText = if (isBn) "সব ৯৯টি" else "SEE ALL 99",
                                onActionClick = onOpenNames99
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(featuredNames, key = { it.number }) { item ->
                                SanctuaryDarkCard(
                                    modifier = Modifier
                                        .width(136.dp)
                                        .height(148.dp),
                                    cornerRadius = 24.dp,
                                    onClick = onOpenNames99
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        IslamicGeometricOverlay(
                                            modifier = Modifier.matchParentSize(),
                                            lineColor = ChampagneGold.copy(alpha = 0.06f),
                                            cellSizeDp = 42.dp
                                        )
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(14.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = if (isBn) toBengaliDigits(item.number) else item.number.toString().padStart(2, '0'),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 10.sp,
                                                color = ChampagneGold.copy(alpha = 0.85f),
                                                letterSpacing = 1.sp
                                            )
                                            Text(
                                                text = item.arabic,
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 26.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ChampagneHighlight,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1
                                            )
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = if (isBn) item.bnPronunciation else item.transliteration,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SoftIvory,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (isBn) item.bnMeaning else item.enMeaning,
                                                    fontSize = 10.sp,
                                                    color = SoftIvory.copy(alpha = 0.7f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ════════════════════════════════════════════════════════════════
            // 7. DAILY HADITH EDITORIAL CARD
            // ════════════════════════════════════════════════════════════════
            if (dailyHadith != null) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        LuxurySectionHeader(
                            title = strings.dailyHadith,
                            arabicSubtitle = "الحديث اليومي"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SanctuaryDarkCard(cornerRadius = 26.dp) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                IslamicGeometricOverlay(
                                    modifier = Modifier.matchParentSize(),
                                    lineColor = ChampagneGold.copy(alpha = 0.06f),
                                    cellSizeDp = 56.dp
                                )
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = ChampagneHighlight,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        GoldPillBadge(text = if (isBn) "আজকের হাদিস" else "PROPHETIC WISDOM", darkBg = true)
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = dailyHadith.arabic,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 23.sp,
                                        lineHeight = 38.sp,
                                        textAlign = TextAlign.Right,
                                        color = ChampagneHighlight,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(ChampagneGold.copy(alpha = 0.25f))
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = if (isBn) dailyHadith.bn else dailyHadith.en,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                                        color = SoftIvory.copy(alpha = 0.92f)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "— ${dailyHadith.reference}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ════════════════════════════════════════════════════════════════
            // 8. DAILY DUA EDITORIAL CARD
            // ════════════════════════════════════════════════════════════════
            if (dailyDua != null) {
                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        LuxurySectionHeader(
                            title = strings.dailyDua,
                            arabicSubtitle = "دعاء اليوم",
                            actionText = if (isBn) "সকল দোয়া" else "ALL DUAS",
                            onActionClick = onOpenDua
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LuxuryCard(
                            cornerRadius = 26.dp,
                            goldBorderAlpha = 0.4f,
                            onClick = onOpenDua
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = if (isBn) dailyDua.titleBn else dailyDua.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) ChampagneHighlight else DeepEmerald
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = dailyDua.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 24.sp,
                                    lineHeight = 40.sp,
                                    textAlign = TextAlign.Right,
                                    color = if (isDark) SoftIvory else DeepEmerald,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (isBn) dailyDua.bnMeaning else dailyDua.enTranslation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "— ${dailyDua.reference}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isDark) ChampagneGold else DeepGold
                                )
                            }
                        }
                    }
                }
            }

            // Signature Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "نور الهداية",
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        color = if (isDark) ChampagneGold.copy(alpha = 0.6f) else DeepGold.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "NOOR AL-HIDAYAH · ${strings.developerName}",
                        fontSize = 9.sp,
                        letterSpacing = 1.6.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}
