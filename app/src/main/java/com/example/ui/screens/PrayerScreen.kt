package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.assets.CityOption
import com.example.data.local.UserPreferences
import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.DailyPrayerTimes
import com.example.domain.prayer.PrayerCalculationMethod
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerName
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.PrayerDashboardState
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SoftGold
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
    cities: List<CityOption>,
    locationStatus: String?,
    onDetectGps: () -> Unit,
    onSelectCity: (CityOption) -> Unit,
    onSetMethod: (PrayerCalculationMethod) -> Unit,
    onSetMadhab: (AsrMadhab) -> Unit,
    onTogglePrayerNotify: (PrayerName, Boolean) -> Unit,
    onAdjustOffset: (PrayerName, Int) -> Unit,
    getMonthlyTimetable: (Int, Int) -> List<DailyPrayerTimes>,
    modifier: Modifier = Modifier
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val context = LocalContext.current

    var showCitySheet by remember { mutableStateOf(false) }
    var showMonthlySheet by remember { mutableStateOf(false) }
    var showMethodSheet by remember { mutableStateOf(false) }
    var showOffsetSheet by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) onDetectGps()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = strings.prayerTimesTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = dashboard.hijriDate.formatted(isBn),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Location + GPS bar
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) prefs.cityNameBn else prefs.cityNameEn,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = String.format(
                                    Locale.ENGLISH,
                                    "%.3f°, %.3f° • %s",
                                    prefs.latitude,
                                    prefs.longitude,
                                    prefs.timezoneId
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (!locationStatus.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = locationStatus,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasFine || hasCoarse) {
                                    onDetectGps()
                                } else {
                                    locationLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        )
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prayer_gps_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                        ) {
                            Icon(Icons.Outlined.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.useGps)
                        }

                        OutlinedButton(
                            onClick = { showCitySheet = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("prayer_city_button")
                        ) {
                            Icon(Icons.Outlined.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.selectCity)
                        }
                    }
                }
            }
        }

        // Sehri & Iftar quick highlight
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(strings.sehriEnds, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = PrayerCalculator.formatTime(dashboard.todayTimes.fajrMillis, prefs.timezoneId, prefs.use24HourTime),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(strings.iftar, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = PrayerCalculator.formatTime(dashboard.todayTimes.maghribMillis, prefs.timezoneId, prefs.use24HourTime),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Full 6-slot Prayer Schedule (Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    val slots = listOf(
                        PrayerName.FAJR,
                        PrayerName.SUNRISE,
                        PrayerName.DHUHR,
                        PrayerName.ASR,
                        PrayerName.MAGHRIB,
                        PrayerName.ISHA
                    )
                    slots.forEachIndexed { index, prayer ->
                        val isNext = prayer == dashboard.status.nextPrayer
                        val timeStr = PrayerCalculator.formatTime(
                            dashboard.todayTimes.timeFor(prayer),
                            prefs.timezoneId,
                            prefs.use24HourTime
                        )
                        val notifyEnabled = prefs.isPrayerNotifyEnabled(prayer)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isNext) DeepEmerald.copy(alpha = 0.12f) else Color.Transparent)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = prayerDisplayName(prayer, strings),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                if (isNext) {
                                    Text(
                                        text = "${strings.nextPrayer} • ${PrayerCalculator.formatCountdown(dashboard.status.remainingMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = timeStr,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                if (prayer != PrayerName.SUNRISE) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = { onTogglePrayerNotify(prayer, !notifyEnabled) }
                                    ) {
                                        Icon(
                                            imageVector = if (notifyEnabled) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                                            contentDescription = "Toggle ${prayer.key} reminder",
                                            tint = if (notifyEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        if (index < slots.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        // Asr Madhab & Calculation Method & Adjustments & Monthly Timetable buttons
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(strings.asrJuristic, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = prefs.asrMadhab == AsrMadhab.HANAFI,
                            onClick = { onSetMadhab(AsrMadhab.HANAFI) },
                            label = { Text(strings.hanafi) }
                        )
                        FilterChip(
                            selected = prefs.asrMadhab == AsrMadhab.SHAFI,
                            onClick = { onSetMadhab(AsrMadhab.SHAFI) },
                            label = { Text(strings.shafi) }
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMethodSheet = true }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.calculationMethod, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (isBn) prefs.calculationMethod.nameBn else prefs.calculationMethod.nameEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(Icons.Outlined.Tune, contentDescription = null)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showOffsetSheet = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isBn) "সময় সমন্বয়" else "Adjust")
                        }
                        Button(
                            onClick = { showMonthlySheet = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("monthly_timetable_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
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
                    query.isBlank() ||
                        it.nameEn.contains(query, ignoreCase = true) ||
                        it.nameBn.contains(query, ignoreCase = true) ||
                        it.country.contains(query, ignoreCase = true)
                }
            }
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(strings.selectCity, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchCity) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(360.dp)) {
                    items(filtered) { city ->
                        val selected = city.nameEn == prefs.cityNameEn && !prefs.useGpsLocation
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city)
                                    showCitySheet = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isBn) "${city.nameBn} (${city.nameEn})" else city.nameEn,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(city.country, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        HorizontalDivider()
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
                                .clickable {
                                    onSetMethod(method)
                                    showMethodSheet = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBn) method.nameBn else method.nameEn,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        HorizontalDivider()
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(prayerDisplayName(prayer, strings), style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onAdjustOffset(prayer, offset - 1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease offset")
                            }
                            Text(
                                text = "${if (offset > 0) "+" else ""}$offset min",
                                fontFamily = JetBrainsMonoFontFamily,
                                modifier = Modifier.width(68.dp)
                            )
                            IconButton(onClick = { onAdjustOffset(prayer, offset + 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase offset")
                            }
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
            val monthTimes = remember(prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.asrMadhab, prefs.offsets) {
                getMonthlyTimetable(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
            }
            val dateFmt = remember { SimpleDateFormat("dd MMM", Locale.ENGLISH).apply { timeZone = tz } }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(strings.monthlyTimetable, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepEmerald, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Date", color = SoftGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.1f))
                    Text("Fajr", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Dhuhr", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Asr", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Magh.", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("Isha", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                }
                LazyColumn(modifier = Modifier.height(420.dp)) {
                    items(monthTimes) { day ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(dateFmt.format(Date(day.dateMillis)), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.1f))
                            Text(PrayerCalculator.formatTime(day.fajrMillis, prefs.timezoneId, true), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text(PrayerCalculator.formatTime(day.dhuhrMillis, prefs.timezoneId, true), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text(PrayerCalculator.formatTime(day.asrMillis, prefs.timezoneId, true), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text(PrayerCalculator.formatTime(day.maghribMillis, prefs.timezoneId, true), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text(PrayerCalculator.formatTime(day.ishaMillis, prefs.timezoneId, true), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
