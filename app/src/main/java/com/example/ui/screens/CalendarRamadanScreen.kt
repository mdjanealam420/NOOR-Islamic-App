package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.assets.HolidayItem
import com.example.data.local.SalahRecordEntity
import com.example.data.local.UserPreferences
import com.example.domain.prayer.HijriCalendarEngine
import com.example.domain.prayer.HijriDate
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.PrayerDashboardState
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.MatteDarkGreen
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private enum class CalendarSection { CALENDAR, RAMADAN, CONVERTER, HOLIDAYS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarRamadanScreen(
    dashboard: PrayerDashboardState,
    prefs: UserPreferences,
    todaySalah: SalahRecordEntity,
    holidays: List<HolidayItem>,
    onBack: () -> Unit,
    onToggleRamadanMode: (Boolean) -> Unit,
    onToggleFasting: () -> Unit,
    onAdjustHijriOffset: (Int) -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val hijri = dashboard.hijriDate
    val tz = remember(prefs.timezoneId) { TimeZone.getTimeZone(prefs.timezoneId) }

    var activeSection by remember { mutableStateOf(CalendarSection.CALENDAR) }
    var viewHijriYear by remember(hijri.year) { mutableIntStateOf(hijri.year) }
    var viewHijriMonth by remember(hijri.month) { mutableIntStateOf(hijri.month) }

    val daysInViewMonth = remember(viewHijriYear, viewHijriMonth) {
        HijriCalendarEngine.daysInHijriMonth(viewHijriYear, viewHijriMonth)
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
        LuxurySubScreenHeader(
            title = strings.islamicCalendar,
            arabicTitle = "التقويم الهجري ورمضان",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Luxury Ramadan & Hijri Sanctuary Banner
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(MatteBlack)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ramadan_crescent),
                        contentDescription = "Islamic Crescent",
                        modifier = Modifier.matchParentSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.42f
                    )
                    Box(
                        modifier = Modifier.matchParentSize()
                            .background(Brush.verticalGradient(listOf(MatteBlack.copy(alpha = 0.65f), DarkForestGreen.copy(alpha = 0.92f))))
                    )
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(hijri.formatted(isBn), style = MaterialTheme.typography.headlineMedium, color = ChampagneHighlight, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isBn) "হিজরি তারিখ চাঁদ দেখার ওপর নির্ভরশীল (আনুমানিক)" else "Hijri dates are estimated pending moon sighting",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftIvory.copy(alpha = 0.74f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(18.dp),
                                color = MatteBlack.copy(alpha = 0.56f),
                                border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.36f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(strings.sehriCountdown, fontSize = 10.sp, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                    Text(PrayerCalculator.formatCountdown(sehriRemaining), fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SoftIvory)
                                    Text(PrayerCalculator.formatTime(dashboard.todayTimes.fajrMillis, prefs.timezoneId, prefs.use24HourTime), fontSize = 12.sp, color = ChampagneHighlight.copy(alpha = 0.85f))
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(18.dp),
                                color = MatteBlack.copy(alpha = 0.56f),
                                border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.36f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(strings.iftarCountdown, fontSize = 10.sp, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                    Text(PrayerCalculator.formatCountdown(iftarRemaining), fontFamily = JetBrainsMonoFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SoftIvory)
                                    Text(PrayerCalculator.formatTime(dashboard.todayTimes.maghribMillis, prefs.timezoneId, prefs.use24HourTime), fontSize = 12.sp, color = ChampagneHighlight.copy(alpha = 0.85f))
                                }
                            }
                        }
                    }
                }
            }

            // Section Tabs
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = activeSection == CalendarSection.CALENDAR, onClick = { activeSection = CalendarSection.CALENDAR }, label = { Text(if (isBn) "১২ মাস" else "12 Months") }) }
                    item { FilterChip(selected = activeSection == CalendarSection.RAMADAN, onClick = { activeSection = CalendarSection.RAMADAN }, label = { Text(if (isBn) "রমযান" else "Ramadan") }) }
                    item { FilterChip(selected = activeSection == CalendarSection.CONVERTER, onClick = { activeSection = CalendarSection.CONVERTER }, label = { Text(strings.dateConverter) }) }
                    item { FilterChip(selected = activeSection == CalendarSection.HOLIDAYS, onClick = { activeSection = CalendarSection.HOLIDAYS }, label = { Text(if (isBn) "ছুটি ও দিবস" else "Holidays") }) }
                }
            }

            when (activeSection) {
                CalendarSection.CALENDAR -> {
                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = {
                                        if (viewHijriMonth == 1) {
                                            viewHijriMonth = 12
                                            viewHijriYear -= 1
                                        } else {
                                            viewHijriMonth -= 1
                                        }
                                    }) {
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous Hijri Month")
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = if (isBn) "${HijriDate.MONTH_NAMES_BN[viewHijriMonth - 1]} ${toBengaliDigits(viewHijriYear)}"
                                            else "${HijriDate.MONTH_NAMES_EN[viewHijriMonth - 1]} $viewHijriYear AH",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isBn) "মাস ${toBengaliDigits(viewHijriMonth)}/১২" else "Month $viewHijriMonth of 12",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = {
                                        if (viewHijriMonth == 12) {
                                            viewHijriMonth = 1
                                            viewHijriYear += 1
                                        } else {
                                            viewHijriMonth += 1
                                        }
                                    }) {
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next Hijri Month")
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(12) { idx ->
                                        val m = idx + 1
                                        val label = if (isBn) HijriDate.MONTH_NAMES_BN[idx] else HijriDate.MONTH_NAMES_EN[idx]
                                        FilterChip(
                                            selected = viewHijriMonth == m,
                                            onClick = { viewHijriMonth = m },
                                            label = { Text(label, fontSize = 11.sp) }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                val weekdayHeaders = if (isBn) listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
                                else listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    weekdayHeaders.forEachIndexed { idx, w ->
                                        Text(
                                            text = w,
                                            modifier = Modifier.weight(1f),
                                            textAlign = TextAlign.Center,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (idx == 5) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                val firstTriple = HijriCalendarEngine.hijriToGregorian(viewHijriYear, viewHijriMonth, 1, prefs.hijriOffsetDays)
                                val firstOffset = remember(firstTriple, tz) {
                                    Calendar.getInstance(tz).apply { set(firstTriple.first, firstTriple.second - 1, firstTriple.third) }.get(Calendar.DAY_OF_WEEK) - 1
                                }
                                val gridCells: List<Int?> = remember(daysInViewMonth, firstOffset) {
                                    List(firstOffset) { null } + (1..daysInViewMonth).toList()
                                }
                                gridCells.chunked(7).forEach { week ->
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        week.forEach { dayNum ->
                                            if (dayNum == null) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            } else {
                                                val isToday = viewHijriYear == hijri.year && viewHijriMonth == hijri.month && dayNum == hijri.day
                                                val gTriple = HijriCalendarEngine.hijriToGregorian(viewHijriYear, viewHijriMonth, dayNum, prefs.hijriOffsetDays)
                                                Surface(
                                                    modifier = Modifier.weight(1f).padding(vertical = 3.dp),
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (isToday) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(vertical = 6.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Text(
                                                            text = if (isBn) toBengaliDigits(dayNum) else dayNum.toString(),
                                                            fontFamily = JetBrainsMonoFontFamily,
                                                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold,
                                                            color = if (isToday) SoftGold else MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = "${gTriple.third}/${gTriple.second}",
                                                            fontSize = 9.sp,
                                                            color = if (isToday) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        repeat(7 - week.size) { Spacer(modifier = Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }

                    // Ramadan Mode & Hijri Offset Controls
                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(strings.ramadanMode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Switch(checked = prefs.ramadanModeEnabled || hijri.isRamadan(), onCheckedChange = onToggleRamadanMode)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(strings.fastingToday, style = MaterialTheme.typography.bodyLarge)
                                    Switch(checked = todaySalah.ramadanFasting, onCheckedChange = { onToggleFasting() })
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(strings.hijriAdjustment, style = MaterialTheme.typography.bodyLarge)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onAdjustHijriOffset(prefs.hijriOffsetDays - 1) }) { Icon(Icons.Rounded.Remove, contentDescription = "Decrease Hijri offset") }
                                        Text("${if (prefs.hijriOffsetDays > 0) "+" else ""}${prefs.hijriOffsetDays}", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold)
                                        IconButton(onClick = { onAdjustHijriOffset(prefs.hijriOffsetDays + 1) }) { Icon(Icons.Rounded.Add, contentDescription = "Increase Hijri offset") }
                                    }
                                }
                            }
                        }
                    }
                }

                CalendarSection.RAMADAN -> {
                    item {
                        val ramadanYear = if (hijri.month <= 9) hijri.year else hijri.year + 1
                        val ramadanDays = remember(ramadanYear, prefs.latitude, prefs.longitude, prefs.calculationMethod, prefs.offsets) {
                            (1..30).map { d ->
                                val (gy, gm, gd) = HijriCalendarEngine.hijriToGregorian(ramadanYear, 9, d, prefs.hijriOffsetDays)
                                val t = PrayerCalculator.calculateForDate(gy, gm, gd, prefs.latitude, prefs.longitude, prefs.timezoneId, prefs.calculationMethod, prefs.asrMadhab, prefs.offsets)
                                Triple(d, "$gd/$gm/$gy", t)
                            }
                        }
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (isBn) "রমযান ${toBengaliDigits(ramadanYear)} সেহরি ও ইফতার সময়সূচী"
                                    else "Ramadan $ramadanYear AH Sehri & Iftar Schedule",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isBn) "আনুমানিক জ্যোতির্বিজ্ঞান গণনা (চাঁদ দেখা সাপেক্ষে পরিবর্তিত)" else "Estimated astronomical times (pending moon sighting)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth().background(DeepEmerald, RoundedCornerShape(8.dp)).padding(8.dp)) {
                                    Text("Day", color = SoftGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.7f))
                                    Text("Date", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                    Text("Sehri", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("Iftar", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                }
                                ramadanDays.forEach { (rDay, gDate, t) ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 4.dp)) {
                                        Text(if (isBn) toBengaliDigits(rDay) else "$rDay", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(0.7f))
                                        Text(gDate, fontSize = 11.sp, modifier = Modifier.weight(1.2f))
                                        Text(PrayerCalculator.formatTime(t.fajrMillis, prefs.timezoneId, prefs.use24HourTime), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                        Text(PrayerCalculator.formatTime(t.maghribMillis, prefs.timezoneId, prefs.use24HourTime), fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }

                CalendarSection.CONVERTER -> {
                    item {
                        val todayCal = remember { Calendar.getInstance(tz) }
                        var gYear by remember { mutableStateOf(todayCal.get(Calendar.YEAR).toString()) }
                        var gMonth by remember { mutableStateOf((todayCal.get(Calendar.MONTH) + 1).toString()) }
                        var gDay by remember { mutableStateOf(todayCal.get(Calendar.DAY_OF_MONTH).toString()) }
                        var convResult by remember { mutableStateOf("") }

                        var hYear by remember { mutableStateOf(hijri.year.toString()) }
                        var hMonth by remember { mutableStateOf(hijri.month.toString()) }
                        var hDay by remember { mutableStateOf(hijri.day.toString()) }
                        var revResult by remember { mutableStateOf("") }

                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(if (isBn) "ইংরেজি → হিজরি" else "Gregorian → Hijri", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = gDay, onValueChange = { gDay = it.filter(Char::isDigit).take(2) }, label = { Text("DD") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = gMonth, onValueChange = { gMonth = it.filter(Char::isDigit).take(2) }, label = { Text("MM") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = gYear, onValueChange = { gYear = it.filter(Char::isDigit).take(4) }, label = { Text("YYYY") }, modifier = Modifier.weight(1.4f), singleLine = true)
                                }
                                Button(
                                    onClick = {
                                        val d = gDay.toIntOrNull() ?: 1
                                        val m = gMonth.toIntOrNull()?.coerceIn(1, 12) ?: 1
                                        val y = gYear.toIntOrNull() ?: 2026
                                        val out = HijriCalendarEngine.gregorianToHijri(y, m, d, prefs.hijriOffsetDays)
                                        convResult = out.formatted(isBn)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(if (isBn) "রূপান্তর করুন" else "Convert to Hijri") }
                                if (convResult.isNotEmpty()) {
                                    Text(convResult, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                }

                                HorizontalDivider()
                                Text(if (isBn) "হিজরি → ইংরেজি" else "Hijri → Gregorian", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(value = hDay, onValueChange = { hDay = it.filter(Char::isDigit).take(2) }, label = { Text("DD") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = hMonth, onValueChange = { hMonth = it.filter(Char::isDigit).take(2) }, label = { Text("MM") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(value = hYear, onValueChange = { hYear = it.filter(Char::isDigit).take(4) }, label = { Text("YYYY") }, modifier = Modifier.weight(1.4f), singleLine = true)
                                }
                                Button(
                                    onClick = {
                                        val d = hDay.toIntOrNull()?.coerceIn(1, 30) ?: 1
                                        val m = hMonth.toIntOrNull()?.coerceIn(1, 12) ?: 1
                                        val y = hYear.toIntOrNull() ?: 1448
                                        val (gy, gm, gd) = HijriCalendarEngine.hijriToGregorian(y, m, d, prefs.hijriOffsetDays)
                                        val c = Calendar.getInstance(tz).apply { set(gy, gm - 1, gd) }
                                        revResult = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH).format(Date(c.timeInMillis))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(if (isBn) "রূপান্তর করুন" else "Convert to Gregorian") }
                                if (revResult.isNotEmpty()) {
                                    Text(revResult, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                }

                CalendarSection.HOLIDAYS -> {
                    item {
                        Text(strings.importantDays, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(HijriCalendarEngine.importantDays) { day ->
                        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                    Text("${day.hijriDay}/${day.hijriMonth}", fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(if (isBn) day.titleBn else day.titleEn, fontWeight = FontWeight.Bold)
                                    Text(if (isBn) day.descriptionBn else day.descriptionEn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(if (isBn) "আনুমানিক (চাঁদ দেখা সাপেক্ষে)" else "Estimated (moon sighting)", style = MaterialTheme.typography.labelSmall, color = SoftGold)
                                }
                            }
                        }
                    }
                    if (holidays.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(strings.bdHolidays, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        items(holidays) { h ->
                            val isEstimated = h.type != "FIXED_BD"
                            val dateLabel = if (isEstimated && h.hijriLabel.isNotBlank()) {
                                h.hijriLabel
                            } else if (h.month > 0 && h.day > 0) {
                                "${h.day}/${h.month}"
                            } else {
                                h.hijriLabel.ifBlank { "Est." }
                            }
                            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = if (isEstimated) Color(0xFFFFF4E0) else MaterialTheme.colorScheme.primaryContainer) {
                                        Text(
                                            text = dateLabel,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isEstimated) Color(0xFF8A5300) else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(if (isBn) h.titleBn else h.titleEn, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (isEstimated) {
                                                if (isBn) "ইসলামিক • চাঁদ দেখার ওপর নির্ভরশীল" else "Islamic • Estimated (moon sighting)"
                                            } else {
                                                if (isBn) "বাংলাদেশ • নির্ধারিত তারিখ" else "Bangladesh • Fixed Date"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
}
