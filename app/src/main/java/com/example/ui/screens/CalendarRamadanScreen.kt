package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SalahRecordEntity
import com.example.data.local.UserPreferences
import com.example.domain.prayer.HijriCalendarEngine
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.PrayerDashboardState
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteDarkGreen
import com.example.ui.theme.SoftGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarRamadanScreen(
    dashboard: PrayerDashboardState,
    prefs: UserPreferences,
    todaySalah: SalahRecordEntity,
    onBack: () -> Unit,
    onToggleRamadanMode: (Boolean) -> Unit,
    onToggleFasting: () -> Unit,
    onAdjustHijriOffset: (Int) -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val hijri = dashboard.hijriDate
    val daysInHijriMonth = remember(hijri.year, hijri.month) {
        HijriCalendarEngine.daysInHijriMonth(hijri.year, hijri.month)
    }

    val sehriRemaining = (dashboard.todayTimes.fajrMillis - dashboard.nowMillis).let {
        if (it >= 0) it else (dashboard.tomorrowTimes.fajrMillis - dashboard.nowMillis).coerceAtLeast(0L)
    }
    val iftarRemaining = (dashboard.todayTimes.maghribMillis - dashboard.nowMillis).let {
        if (it >= 0) it else (dashboard.tomorrowTimes.maghribMillis - dashboard.nowMillis).coerceAtLeast(0L)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text(strings.islamicCalendar, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Ramadan & Hijri Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(MatteDarkGreen)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ramadan_crescent),
                        contentDescription = "Islamic Crescent",
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.55f
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Brush.verticalGradient(listOf(MatteDarkGreen.copy(alpha = 0.5f), DeepEmerald.copy(alpha = 0.9f))))
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = hijri.formatted(isBn),
                            style = MaterialTheme.typography.headlineMedium,
                            color = SoftGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(strings.sehriCountdown, fontSize = 11.sp, color = SoftGold)
                                    Text(
                                        text = PrayerCalculator.formatCountdown(sehriRemaining),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = PrayerCalculator.formatTime(dashboard.todayTimes.fajrMillis, prefs.timezoneId, prefs.use24HourTime),
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(strings.iftarCountdown, fontSize = 11.sp, color = SoftGold)
                                    Text(
                                        text = PrayerCalculator.formatCountdown(iftarRemaining),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = PrayerCalculator.formatTime(dashboard.todayTimes.maghribMillis, prefs.timezoneId, prefs.use24HourTime),
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ramadan Mode & Fasting Tracker
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.ramadanMode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Switch(checked = prefs.ramadanModeEnabled || hijri.isRamadan(), onCheckedChange = onToggleRamadanMode)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.fastingToday, style = MaterialTheme.typography.bodyLarge)
                            Switch(checked = todaySalah.ramadanFasting, onCheckedChange = { onToggleFasting() })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.hijriAdjustment, style = MaterialTheme.typography.bodyLarge)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onAdjustHijriOffset(prefs.hijriOffsetDays - 1) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease Hijri offset")
                                }
                                Text(
                                    text = "${if (prefs.hijriOffsetDays > 0) "+" else ""}${prefs.hijriOffsetDays}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onAdjustHijriOffset(prefs.hijriOffsetDays + 1) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase Hijri offset")
                                }
                            }
                        }
                    }
                }
            }

            // Hijri Month Grid
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isBn) "${hijri.monthNameBn()} ${toBengaliDigits(hijri.year)}"
                            else "${hijri.monthNameEn()} ${hijri.year} AH",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val rows = (1..daysInHijriMonth).chunked(7)
                        rows.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                week.forEach { dayNum ->
                                    val isToday = dayNum == hijri.day
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(vertical = 3.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isToday) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = if (isBn) toBengaliDigits(dayNum) else dayNum.toString(),
                                            textAlign = TextAlign.Center,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isToday) SoftGold else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                                repeat(7 - week.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Important Islamic Days
            item {
                Text(strings.importantDays, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(HijriCalendarEngine.importantDays) { day ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${day.hijriDay}/${day.hijriMonth}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(if (isBn) day.titleBn else day.titleEn, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (isBn) day.descriptionBn else day.descriptionEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
