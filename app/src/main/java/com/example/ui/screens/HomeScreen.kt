package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.assets.AsmaNameItem
import com.example.data.assets.DuaItem
import com.example.data.assets.HadithItem
import com.example.data.assets.SurahItem
import com.example.data.local.NotificationSoundMode
import com.example.data.local.SalahRecordEntity
import com.example.data.local.UserPreferences
import com.example.data.sync.SyncStatus
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerName
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.LocationStatusKind
import com.example.ui.LocationUiState
import com.example.ui.PrayerDashboardState
import com.example.ui.components.LuxuryLiveClockSection
import com.example.ui.components.LuxuryNextPrayerStrip
import com.example.ui.components.LuxuryPrayerTimeline
import com.example.ui.components.LuxuryQuickActionsGrid
import com.example.ui.components.LuxurySunriseSunsetBar
import com.example.ui.components.OrnateKalimahFrame
import com.example.ui.components.SanctuaryMihrabTriptych
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftIvory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun HomeScreen(
    dashboard: PrayerDashboardState,
    prefs: UserPreferences,
    syncStatus: SyncStatus,
    todaySalah: SalahRecordEntity,
    lastReadSurah: SurahItem?,
    dailyHadith: HadithItem?,
    dailyDua: DuaItem?,
    asmaNames: List<AsmaNameItem> = emptyList(),
    todayTasbihTotal: Int = 0,
    locationUiState: LocationUiState = LocationUiState(),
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
    onOpenNames99: () -> Unit = {},
    onOpenSalahTracker: () -> Unit = {},
    onOpenSpecialNights: () -> Unit = {},
    onRefreshNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    var showKalimahMeaning by remember { mutableStateOf(false) }

    val tz = remember(prefs.timezoneId) { TimeZone.getTimeZone(prefs.timezoneId) }
    val nowDate = remember(dashboard.nowMillis) { Date(dashboard.nowMillis) }

    val clockMainFmt = remember(prefs.timezoneId, prefs.use24HourTime) {
        SimpleDateFormat(if (prefs.use24HourTime) "HH:mm" else "hh:mm", Locale.ENGLISH).apply { timeZone = tz }
    }
    val clockSecFmt = remember(prefs.timezoneId) {
        SimpleDateFormat(":ss", Locale.ENGLISH).apply { timeZone = tz }
    }
    val clockAmPmFmt = remember(prefs.timezoneId) {
        SimpleDateFormat("a", Locale.ENGLISH).apply { timeZone = tz }
    }
    val gregorianFmt = remember(prefs.timezoneId) {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH).apply { timeZone = tz }
    }

    val liveMain = clockMainFmt.format(nowDate)
    val liveSec = clockSecFmt.format(nowDate)
    val liveAmPm = if (prefs.use24HourTime) "" else clockAmPmFmt.format(nowDate)
    val gregorianText = gregorianFmt.format(nowDate)
    val hijriText = dashboard.hijriDate.formatted(isBn)

    val pulse = rememberInfiniteTransition(label = "sanctuary_pulse")
    val liveDotAlpha by pulse.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "dot_alpha"
    )

    val gpsLabel = when {
        locationUiState.kind == LocationStatusKind.LOCATING -> if (isBn) "খোঁজা হচ্ছে..." else "Locating..."
        prefs.useGpsLocation -> if (isBn) "GPS সক্রিয়" else "GPS Active"
        else -> if (isBn) "ম্যানুয়াল" else "Manual City"
    }

    val reminderLabel = when {
        !prefs.notificationsEnabled -> if (isBn) "আযান রিমাইন্ডার বন্ধ" else "Azan reminders off"
        prefs.soundMode == NotificationSoundMode.FULL_AZAN -> if (isBn) "পূর্ণাঙ্গ আযান সক্রিয়" else "Full Azan alerts active"
        prefs.soundMode == NotificationSoundMode.ADHAN_CHIME -> if (isBn) "সংক্ষিপ্ত আযান সক্রিয়" else "Short Azan active"
        prefs.soundMode == NotificationSoundMode.SYSTEM_SOUND -> if (isBn) "সিস্টেম টোন সক্রিয়" else "System tone active"
        else -> if (isBn) "নীরব রিমাইন্ডার সক্রিয়" else "Silent alerts active"
    }

    val syncLabel = if (syncStatus.sourceLabel.contains("AlAdhan", true)) {
        if (isBn) "AlAdhan সিঙ্ক" else "Synced"
    } else {
        if (isBn) "অফলাইন হিসাব" else "Offline Calc."
    }

    val nextBnName = when (dashboard.status.nextPrayer) {
        PrayerName.FAJR -> "ফজর"
        PrayerName.DHUHR -> "যোহর"
        PrayerName.ASR -> "আসর"
        PrayerName.MAGHRIB -> "মাগরিব"
        PrayerName.ISHA -> "ইশা"
        PrayerName.SUNRISE -> "সূর্যোদয়"
        PrayerName.SUNSET -> "সূর্যাস্ত"
    }
    val nextEnName = prayerDisplayName(dashboard.status.nextPrayer, strings)
    val nextArName = prayerArabicName(dashboard.status.nextPrayer)
    val fivePrayers = dashboard.todayTimes.fiveObligatoryPrayers()
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to DarkForestGreen,
                        0.30f to Color(0xFF061B15),
                        0.66f to MatteBlack,
                        1.0f to Color(0xFF030705)
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 14.dp,
                end = 14.dp,
                top = 6.dp,
                bottom = navBottomInset + 108.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Compact Brand Header + Actions (Preserved)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "نور الهداية",
                            fontFamily = AmiriFontFamily,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneHighlight
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(16.dp)
                                .background(ChampagneGold.copy(alpha = 0.45f))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NOOR AL-HIDAYAH",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.8.sp,
                            color = SoftIvory.copy(alpha = 0.85f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefreshNow,
                            modifier = Modifier.testTag("home_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = strings.refreshNow,
                                tint = ChampagneGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = strings.notificationCenter,
                                tint = ChampagneGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // PRESERVED TOP HEADER: Ornate Islamic Kalimah & Shahadah Calligraphy
            item {
                OrnateKalimahFrame(
                    modifier = Modifier.testTag("home_kalimah_card"),
                    onClick = { showKalimahMeaning = !showKalimahMeaning }
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "لَا إِلَٰهَ إِلَّا ٱللَّٰهُ مُحَمَّدٌ رَّسُولُ ٱللَّٰهِ",
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp,
                                lineHeight = 35.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneHighlight,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            HorizontalDivider(
                                color = ChampagneGold.copy(alpha = 0.28f),
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                            Text(
                                text = "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا ٱللَّٰهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 30.sp,
                                color = SoftIvory,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                AnimatedVisibility(
                                    visible = showKalimahMeaning,
                                    enter = fadeIn(tween(220)) + expandVertically(),
                                    exit = fadeOut(tween(180)) + shrinkVertically()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(top = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isBn) {
                                                "১. আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই, মুহাম্মদ (সা.) আল্লাহর রাসূল।"
                                            } else {
                                                "1. There is no god worthy of worship except Allah; Muhammad is His Messenger."
                                            },
                                            fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                                            fontSize = 11.5.sp,
                                            color = SoftIvory.copy(alpha = 0.88f),
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = if (isBn) {
                                                "২. আমি সাক্ষ্য দিচ্ছি যে আল্লাহ এক, তাঁর কোনো শরীক নেই এবং মুহাম্মদ (সা.) তাঁর বান্দা ও রাসূল।"
                                            } else {
                                                "2. I bear witness that none has the right to be worshipped except Allah alone without partner, and Muhammad is His servant and Messenger."
                                            },
                                            fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                                            fontSize = 11.5.sp,
                                            color = ChampagneGold.copy(alpha = 0.92f),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // PRESERVED GRAND ARCHITECTURAL SANCTUARY ARTWORK
            // Madinah Green Dome (Left) — Grand Mosque Mihrab (Center) — Holy Kaaba Sharif (Right)
            item {
                SanctuaryMihrabTriptych(
                    isBn = isBn,
                    onOpenQibla = onOpenQibla,
                    onOpenSalahGuide = onOpenSalahGuide
                )
            }

            // REDESIGNED A: Elegant Open Watch-Face Live Clock, Dates & Location
            item {
                LuxuryLiveClockSection(
                    liveMain = liveMain,
                    liveSec = liveSec,
                    liveAmPm = liveAmPm,
                    gregorianText = gregorianText,
                    hijriText = hijriText,
                    cityLabel = if (isBn) prefs.cityNameBn else prefs.cityNameEn,
                    gpsLabel = gpsLabel,
                    isGpsActive = prefs.useGpsLocation,
                    isBn = isBn,
                    liveDotAlpha = liveDotAlpha,
                    onLocationClick = onOpenPrayerTab
                )
            }

            // REDESIGNED B: Single Sleek Horizontal Next Prayer Timepiece Bar
            item {
                LuxuryNextPrayerStrip(
                    prayerBnName = nextBnName,
                    prayerEnName = nextEnName,
                    prayerArabic = nextArName,
                    prayerTimeText = PrayerCalculator.formatTime(
                        dashboard.status.nextPrayerTimeMillis,
                        prefs.timezoneId,
                        prefs.use24HourTime
                    ),
                    countdownText = PrayerCalculator.formatCountdown(dashboard.status.remainingMillis),
                    progressFraction = dashboard.status.progressFraction,
                    reminderLabel = reminderLabel,
                    remindersEnabled = prefs.notificationsEnabled,
                    syncLabel = syncLabel,
                    isBn = isBn,
                    onOpenPrayerTab = onOpenPrayerTab,
                    onOpenNotifications = onOpenNotifications
                )
            }

            // REDESIGNED C: Minimal Five-Prayer Vertical Horology Timeline (Bangla + Arabic)
            item {
                LuxuryPrayerTimeline(
                    fivePrayers = fivePrayers,
                    nextPrayer = dashboard.status.nextPrayer,
                    todaySalah = todaySalah,
                    prefs = prefs,
                    onToggleSalah = onToggleSalah
                )
            }

            // REDESIGNED D: Compact Sunrise & Sunset Dual Horizon Arc Strip
            item {
                HorizontalDivider(
                    color = ChampagneGold.copy(alpha = 0.16f),
                    thickness = 0.6.dp,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                LuxurySunriseSunsetBar(
                    sunriseMillis = dashboard.todayTimes.sunriseMillis,
                    sunsetMillis = dashboard.todayTimes.sunsetMillis,
                    nowMillis = dashboard.nowMillis,
                    timezoneId = prefs.timezoneId,
                    use24Hour = prefs.use24HourTime,
                    isBn = isBn
                )
            }

            // REDESIGNED E: Hairline 2×3 Concierge Quick Islamic Actions Grid
            item {
                LuxuryQuickActionsGrid(
                    isBn = isBn,
                    onOpenQuran = onOpenQuran,
                    onOpenDua = onOpenDua,
                    onOpenTasbih = onOpenTasbih,
                    onOpenQibla = onOpenQibla,
                    onOpenSalahGuide = onOpenSalahGuide,
                    onOpenCalendar = onOpenCalendar
                )
            }

            // Quiet Inline Links Footer
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (lastReadSurah != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onContinueQuran(lastReadSurah.number, prefs.lastReadAyah) }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("home_continue_reading_card"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.MenuBook, null, tint = ChampagneGold, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isBn) "${lastReadSurah.bengaliName} • আয়াত ${prefs.lastReadAyah}"
                                else "Continue: ${lastReadSurah.englishName} (${prefs.lastReadAyah})",
                                fontSize = 12.5.sp,
                                color = SoftIvory.copy(alpha = 0.88f),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = ChampagneGold.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                        }
                        HorizontalDivider(color = ChampagneGold.copy(alpha = 0.12f), thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 8.dp))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenSpecialNights)
                            .padding(horizontal = 8.dp, vertical = 10.dp)
                            .testTag("home_special_nights_strip"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.NightsStay, null, tint = ChampagneGold, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isBn) "পবিত্র রাত ও দিবস • শবে কদর, শবে বরাত ও রমযান"
                            else "Blessed Nights • Shab-e-Qadr, Shab-e-Barat & Ramadan",
                            fontSize = 12.sp,
                            color = SoftIvory.copy(alpha = 0.82f),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = ChampagneGold.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Quiet Developer Signature
            item {
                Text(
                    text = "NOOR AL-HIDAYAH • نور الهداية\nDeveloped by MD. Jane Alam",
                    fontSize = 10.sp,
                    color = ChampagneGold.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        }
    }
}
