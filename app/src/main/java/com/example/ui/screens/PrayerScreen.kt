package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.assets.CityOption
import com.example.data.local.UserPreferences
import com.example.data.sync.SyncStatus
import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.DailyPrayerTimes
import com.example.domain.prayer.PrayerCalculationMethod
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerName
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.notifications.PrayerAlarmScheduler
import com.example.ui.PrayerDashboardState
import com.example.ui.components.ChampagneRadialProgress
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySectionHeader
import com.example.ui.components.LuxuryStatTile
import com.example.ui.components.isLuxuryDarkTheme
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerScreen(
    dashboard: PrayerDashboardState,
    prefs: UserPreferences,
    syncStatus: SyncStatus,
    cities: List<CityOption>,
    locationStatus: String?,
    onDetectGps: () -> Unit,
    onSelectCity: (CityOption) -> Unit,
    onSetMethod: (PrayerCalculationMethod) -> Unit,
    onSetMadhab: (AsrMadhab) -> Unit,
    onTogglePrayerNotify: (PrayerName, Boolean) -> Unit,
    onAdjustOffset: (PrayerName, Int) -> Unit,
    onRefreshNow: () -> Unit,
    onTestAzan: () -> Unit,
    onStopAzan: () -> Unit,
    getMonthlyTimetableWithCache: suspend (Int, Int) -> List<DailyPrayerTimes>,
    modifier: Modifier = Modifier
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val isDark = isLuxuryDarkTheme()
    val context = LocalContext.current

    var showCitySheet by remember { mutableStateOf(false) }
    var showMonthlySheet by remember { mutableStateOf(false) }
    var showMethodSheet by remember { mutableStateOf(false) }
    var showOffsetSheet by remember { mutableStateOf(false) }

    val hasPostNotif = remember(dashboard.nowMillis / 10000L) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
    }
    val canExactAlarms = remember(dashboard.nowMillis / 10000L) {
        PrayerAlarmScheduler.canScheduleExactAlarms(context)
    }
    val isBatteryIgnoring = remember(dashboard.nowMillis / 10000L) {
        val pm = context.getSystemService(PowerManager::class.java)
        pm?.isIgnoringBatteryOptimizations(context.packageName) ?: true
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) onDetectGps()
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Luxury Header Sanctuary
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(MatteBlack)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_luxury_arch_hero_1797609621624),
                    contentDescription = null,
                    modifier = Modifier.matchParentSize().alpha(0.32f),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(MatteBlack.copy(alpha = 0.78f), DarkForestGreen.copy(alpha = 0.86f))
                            )
                        )
                )
                IslamicGeometricOverlay(
                    modifier = Modifier.matchParentSize(),
                    lineColor = ChampagneGold.copy(alpha = 0.06f),
                    cellSizeDp = 58.dp
                )
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "أوقات الصلاة",
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                color = ChampagneHighlight
                            )
                            Text(
                                text = strings.prayerTimesTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = SoftIvory
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dashboard.hijriDate.formatted(isBn),
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampagneGold.copy(alpha = 0.88f)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = DeepEmerald.copy(alpha = 0.8f),
                            border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.45f))
                        ) {
                            IconButton(
                                onClick = onRefreshNow,
                                modifier = Modifier.testTag("prayer_refresh_button")
                            ) {
                                if (syncStatus.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = ChampagneHighlight
                                    )
                                } else {
                                    Icon(
                                        Icons.Outlined.Sync,
                                        contentDescription = strings.refreshNow,
                                        tint = ChampagneHighlight
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Next Prayer spotlight row inside header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(MatteBlack.copy(alpha = 0.56f))
                            .border(0.8.dp, ChampagneGold.copy(alpha = 0.34f), RoundedCornerShape(22.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = strings.nextPrayer.uppercase(),
                                fontSize = 9.sp,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneGold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = prayerDisplayName(dashboard.status.nextPrayer, strings),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = SoftIvory
                            )
                            Text(
                                text = PrayerCalculator.formatTime(
                                    dashboard.status.nextPrayerTimeMillis,
                                    prefs.timezoneId,
                                    prefs.use24HourTime
                                ),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneHighlight
                            )
                        }
                        ChampagneRadialProgress(
                            progress = dashboard.status.progressFraction,
                            size = 86.dp,
                            strokeWidth = 5.5.dp
                        ) {
                            Text(
                                text = PrayerCalculator.formatCountdown(dashboard.status.remainingMillis),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftIvory
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Source badge
                    val isApi = dashboard.todayTimes.sourceLabel.contains("AlAdhan")
                    val lastFmt = remember(syncStatus.lastSyncedMillis, prefs.timezoneId) {
                        if (syncStatus.lastSyncedMillis > 0L) {
                            SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH)
                                .apply { timeZone = TimeZone.getTimeZone(prefs.timezoneId) }
                                .format(Date(syncStatus.lastSyncedMillis))
                        } else null
                    }
                    Text(
                        text = if (isApi) {
                            if (isBn) "সূত্র: AlAdhan API (${prefs.cityNameBn}) • লাইভ সিঙ্ককৃত"
                            else "Source: AlAdhan API (${prefs.cityNameEn}) • Synced"
                        } else {
                            if (isBn) "সূত্র: অফলাইন জ্যোতির্বিজ্ঞান গণনা"
                            else "Source: Offline Astronomical Calc (Not Baitul Mukarram PDF)"
                        } + if (lastFmt != null) " • $lastFmt" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isApi) ChampagneHighlight.copy(alpha = 0.85f) else SoftIvory.copy(alpha = 0.7f)
                    )
                    if (!syncStatus.lastError.isNullOrBlank()) {
                        Text(
                            text = syncStatus.lastError,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFB4AB)
                        )
                    }
                }
            }
        }

        // Permission Diagnostics Warnings
        if (!hasPostNotif || !canExactAlarms || !isBatteryIgnoring) {
            item {
                LuxuryCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    goldBorderAlpha = 0.55f
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = WarningAmber)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isBn) "নির্ভুল আযানের জন্য অনুমতি প্রয়োজন" else "Permissions Recommended for Reliable Azan",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) ChampagneHighlight else DeepEmerald
                            )
                        }
                        if (!hasPostNotif && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(
                                onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                border = BorderStroke(1.dp, ChampagneGold)
                            ) {
                                Text(if (isBn) "নোটিফিকেশন অনুমতি দিন" else "Allow Notifications")
                            }
                        }
                        if (!canExactAlarms && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        })
                                    }
                                },
                                border = BorderStroke(1.dp, ChampagneGold)
                            ) {
                                Text(if (isBn) "সঠিক অ্যালার্ম চালু করুন" else "Enable Exact Alarms")
                            }
                        }
                        if (!isBatteryIgnoring) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                                    }
                                },
                                border = BorderStroke(1.dp, ChampagneGold)
                            ) {
                                Text(if (isBn) "ব্যাটারি অপ্টিমাইজেশন বন্ধ করুন" else "Disable Battery Optimization")
                            }
                        }
                    }
                }
            }
        }

        // Sehri, Iftar & Daylight Luxury Stat Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LuxuryStatTile(
                    label = strings.sehriEnds,
                    value = PrayerCalculator.formatTime(dashboard.todayTimes.fajrMillis, prefs.timezoneId, prefs.use24HourTime),
                    modifier = Modifier.weight(1f)
                )
                LuxuryStatTile(
                    label = strings.iftar,
                    value = PrayerCalculator.formatTime(dashboard.todayTimes.maghribMillis, prefs.timezoneId, prefs.use24HourTime),
                    modifier = Modifier.weight(1f)
                )
                LuxuryStatTile(
                    label = strings.daylight,
                    value = PrayerCalculator.formatDuration(dashboard.todayTimes.daylightDurationMillis, isBn),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Full 7-slot Prayer & Solar Schedule
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                LuxurySectionHeader(
                    title = strings.todaysPrayers,
                    arabicSubtitle = "جدول الصلاة"
                )
                Spacer(modifier = Modifier.height(10.dp))
                LuxuryCard(cornerRadius = 26.dp) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        val slots = listOf(
                            PrayerName.FAJR,
                            PrayerName.SUNRISE,
                            PrayerName.DHUHR,
                            PrayerName.ASR,
                            PrayerName.SUNSET,
                            PrayerName.MAGHRIB,
                            PrayerName.ISHA
                        )
                        slots.forEachIndexed { index, prayer ->
                            val isNext = prayer == dashboard.status.nextPrayer
                            val timeStr = PrayerCalculator.formatTime(dashboard.todayTimes.timeFor(prayer), prefs.timezoneId, prefs.use24HourTime)
                            val notifyEnabled = prefs.isPrayerNotifyEnabled(prayer)
                            val isObligatory = prayer != PrayerName.SUNRISE && prayer != PrayerName.SUNSET
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (isNext) DeepEmerald else Color.Transparent)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = prayerDisplayName(prayer, strings),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                                            color = if (isNext) SoftIvory else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isNext) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            GoldPillBadge(text = if (isBn) "পরবর্তী" else "NEXT", darkBg = true)
                                        }
                                    }
                                    Text(
                                        text = prayerArabicName(prayer),
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 14.sp,
                                        color = if (isNext) ChampagneHighlight else if (isDark) ChampagneGold else DeepGold
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = timeStr,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = if (isNext) ChampagneHighlight else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isObligatory) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        IconButton(onClick = { onTogglePrayerNotify(prayer, !notifyEnabled) }) {
                                            Icon(
                                                imageVector = if (notifyEnabled) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                                                contentDescription = "Toggle ${prayer.key} reminder",
                                                tint = when {
                                                    isNext && notifyEnabled -> ChampagneHighlight
                                                    isNext -> SoftIvory.copy(alpha = 0.55f)
                                                    notifyEnabled && isDark -> ChampagneGold
                                                    notifyEnabled -> DeepEmerald
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                            if (index < slots.lastIndex && !isNext) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                    color = ChampagneGold.copy(alpha = 0.14f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Location + GPS Luxury Card
        item {
            LuxuryCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                cornerRadius = 24.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) "অবস্থান" else "LOCATION",
                                fontSize = 9.sp,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) ChampagneGold else DeepGold
                            )
                            Text(
                                text = if (isBn) prefs.cityNameBn else prefs.cityNameEn,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) SoftIvory else DeepEmerald
                            )
                            Text(
                                text = String.format(Locale.ENGLISH, "%.3f°, %.3f° · %s", prefs.latitude, prefs.longitude, prefs.timezoneId),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (!locationStatus.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(locationStatus, style = MaterialTheme.typography.labelSmall, color = if (isDark) ChampagneHighlight else DeepEmerald)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                                if (hasFine || hasCoarse) onDetectGps()
                                else locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                            },
                            modifier = Modifier.weight(1f).testTag("prayer_gps_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = ChampagneHighlight)
                        ) {
                            Icon(Icons.Outlined.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.useGps)
                        }
                        OutlinedButton(
                            onClick = { showCitySheet = true },
                            modifier = Modifier.weight(1f).testTag("prayer_city_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Outlined.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.selectCity)
                        }
                    }
                }
            }
        }

        // Azan Playback Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onTestAzan,
                    modifier = Modifier.weight(1f).testTag("test_azan_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MatteBlack)
                ) {
                    Icon(Icons.Outlined.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.testAzan, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onStopAzan,
                    modifier = Modifier.weight(1f).testTag("stop_azan_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.stopAzan)
                }
            }
        }

        // Calculation Preferences & Monthly Timetable
        item {
            LuxuryCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                cornerRadius = 24.dp
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.asrJuristic,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) SoftIvory else DeepEmerald
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(AsrMadhab.HANAFI to strings.hanafi, AsrMadhab.SHAFI to strings.shafi).forEach { (madhab, label) ->
                            val active = prefs.asrMadhab == madhab
                            Surface(
                                shape = CircleShape,
                                color = if (active) DeepEmerald else Color.Transparent,
                                border = BorderStroke(1.dp, if (active) ChampagneGold else ChampagneGold.copy(alpha = 0.35f)),
                                modifier = Modifier.clickable { onSetMadhab(madhab) }
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) ChampagneHighlight else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = ChampagneGold.copy(alpha = 0.16f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMethodSheet = true }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.calculationMethod, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = if (isBn) prefs.calculationMethod.nameBn else prefs.calculationMethod.nameEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDark) ChampagneGold else DeepGold
                            )
                        }
                        Icon(Icons.Outlined.Tune, contentDescription = null, tint = if (isDark) ChampagneGold else DeepEmerald)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showOffsetSheet = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f))
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isBn) "সময় সমন্বয়" else "Adjust")
                        }
                        Button(
                            onClick = { showMonthlySheet = true },
                            modifier = Modifier.weight(1f).testTag("monthly_timetable_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = ChampagneHighlight)
                        ) {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.monthlyTimetable)
                        }
                    }
                }
            }
        }
    }

    if (showCitySheet) {
        ModalBottomSheet(onDismissRequest = { showCitySheet = false }) {
            var query by remember { mutableStateOf("") }
            val filtered = remember(cities, query) {
                cities.filter {
                    query.isBlank() || it.nameEn.contains(query, true) || it.nameBn.contains(query, true) || it.country.contains(query, true)
                }
            }
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(strings.selectCity, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = query, onValueChange = { query = it }, placeholder = { Text(strings.searchCity) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), singleLine = true)
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(360.dp)) {
                    items(filtered) { city ->
                        val selected = city.nameEn == prefs.cityNameEn && !prefs.useGpsLocation
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCity(city); showCitySheet = false }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(if (isBn) "${city.nameBn} (${city.nameEn})" else city.nameEn, style = MaterialTheme.typography.titleMedium)
                                Text(city.country, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (selected) Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = if (isDark) ChampagneGold else DeepEmerald)
                        }
                        HorizontalDivider(color = ChampagneGold.copy(alpha = 0.14f))
                    }
                }
            }
        }
    }

    if (showMethodSheet) {
        ModalBottomSheet(onDismissRequest = { showMethodSheet = false }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(strings.calculationMethod, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.height(380.dp)) {
                    items(PrayerCalculationMethod.entries) { method ->
                        val selected = method == prefs.calculationMethod
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSetMethod(method); showMethodSheet = false }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isBn) method.nameBn else method.nameEn, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            if (selected) Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = if (isDark) ChampagneGold else DeepEmerald)
                        }
                        HorizontalDivider(color = ChampagneGold.copy(alpha = 0.14f))
                    }
                }
            }
        }
    }

    if (showOffsetSheet) {
        ModalBottomSheet(onDismissRequest = { showOffsetSheet = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.prayerAdjustments, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                val items = listOf(
                    PrayerName.FAJR to prefs.offsets.fajr,
                    PrayerName.SUNRISE to prefs.offsets.sunrise,
                    PrayerName.DHUHR to prefs.offsets.dhuhr,
                    PrayerName.ASR to prefs.offsets.asr,
                    PrayerName.MAGHRIB to prefs.offsets.maghrib,
                    PrayerName.ISHA to prefs.offsets.isha
                )
                items.forEach { (prayer, offset) ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(prayerDisplayName(prayer, strings), style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onAdjustOffset(prayer, offset - 1) }) { Icon(Icons.Rounded.Remove, contentDescription = "Decrease offset") }
                            Text("${if (offset > 0) "+" else ""}$offset min", fontFamily = JetBrainsMonoFontFamily, modifier = Modifier.width(68.dp))
                            IconButton(onClick = { onAdjustOffset(prayer, offset + 1) }) { Icon(Icons.Rounded.Add, contentDescription = "Increase offset") }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showMonthlySheet) {
        ModalBottomSheet(onDismissRequest = { showMonthlySheet = false }) {
            val tz = TimeZone.getTimeZone(prefs.timezoneId)
            val cal = remember { Calendar.getInstance(tz) }
            var monthTimes by remember { mutableStateOf<List<DailyPrayerTimes>>(emptyList()) }
            LaunchedEffect(prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.asrMadhab, prefs.offsets) {
                monthTimes = getMonthlyTimetableWithCache(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
            }
            val dateFmt = remember { SimpleDateFormat("dd MMM", Locale.ENGLISH).apply { timeZone = tz } }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(strings.monthlyTimetable, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                val firstSrc = monthTimes.firstOrNull()?.sourceLabel ?: ""
                if (firstSrc.isNotEmpty()) {
                    Text(firstSrc, style = MaterialTheme.typography.labelSmall, color = if (isDark) ChampagneGold else DeepEmerald)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().background(DeepEmerald, RoundedCornerShape(10.dp)).padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Date", color = ChampagneHighlight, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.1f))
                    Text("Fajr", color = SoftIvory, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Dhuhr", color = SoftIvory, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Asr", color = SoftIvory, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Magh.", color = SoftIvory, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Isha", color = SoftIvory, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                }
                LazyColumn(modifier = Modifier.height(420.dp)) {
                    items(monthTimes) { day ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(dateFmt.format(Date(day.dateMillis)), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.1f))
                            Text(PrayerCalculator.formatTime(day.fajrMillis, prefs.timezoneId, true), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text(PrayerCalculator.formatTime(day.dhuhrMillis, prefs.timezoneId, true), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text(PrayerCalculator.formatTime(day.asrMillis, prefs.timezoneId, true), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text(PrayerCalculator.formatTime(day.maghribMillis, prefs.timezoneId, true), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text(PrayerCalculator.formatTime(day.ishaMillis, prefs.timezoneId, true), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        }
                        HorizontalDivider(color = ChampagneGold.copy(alpha = 0.14f))
                    }
                }
            }
        }
    }
}
