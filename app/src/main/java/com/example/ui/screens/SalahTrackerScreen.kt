package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SalahRecordEntity
import com.example.domain.prayer.PrayerName
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.ChampagneRadialProgress
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySectionHeader
import com.example.ui.components.LuxuryStatTile
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.components.SanctuaryDarkCard
import com.example.ui.components.isLuxuryDarkTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarmGold
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun SalahTrackerScreen(
    language: AppLanguage,
    todayRecord: SalahRecordEntity,
    allRecords: List<SalahRecordEntity>,
    missedCounts: Map<String, Int>,
    onBack: () -> Unit,
    onToggleToday: (PrayerName) -> Unit,
    onAdjustMissed: (String, Int) -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI
    val isDark = isLuxuryDarkTheme()

    val recordsMap = remember(allRecords) { allRecords.associateBy { it.dateKey } }
    val fmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH) }
    val shortDayFmt = remember { SimpleDateFormat("EEE", Locale.ENGLISH) }

    val last7Days = remember(recordsMap) {
        (6 downTo 0).map { daysAgo ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -daysAgo) }
            val key = fmt.format(cal.time)
            val label = shortDayFmt.format(cal.time)
            val count = recordsMap[key]?.completedCount() ?: 0
            Triple(key, label, count)
        }
    }

    val weeklyCompleted = last7Days.sumOf { it.third }
    val monthlyCompleted = remember(allRecords) {
        val monthPrefix = SimpleDateFormat("yyyy-MM", Locale.ENGLISH).format(Calendar.getInstance().time)
        allRecords.filter { it.dateKey.startsWith(monthPrefix) }.sumOf { it.completedCount() }
    }

    val streakDays = remember(recordsMap) {
        var streak = 0
        val cal = Calendar.getInstance()
        while (true) {
            val key = fmt.format(cal.time)
            val rec = recordsMap[key]
            if (rec != null && rec.completedCount() == 5) {
                streak++
                cal.add(Calendar.DAY_OF_MONTH, -1)
            } else {
                break
            }
        }
        streak
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
    ) {
        LuxurySubScreenHeader(
            title = strings.salahTracker,
            arabicTitle = "متابعة الصلاة",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Luxury Streak & Today Ring Summary
            item {
                SanctuaryDarkCard(cornerRadius = 26.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = ChampagneHighlight, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBn) "ধারাবাহিক স্ট্রিক" else "CURRENT STREAK",
                                    fontSize = 10.sp,
                                    letterSpacing = 1.4.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampagneGold
                                )
                            }
                            Text(
                                text = if (isBn) "${toBengaliDigits(streakDays)} দিন" else "$streakDays Days",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftIvory
                            )
                            Text(
                                text = if (isBn) "৭ দিনে $weeklyCompleted/৩৫ · মাসে $monthlyCompleted" else "$weeklyCompleted/35 this week · $monthlyCompleted month",
                                fontSize = 12.sp,
                                color = SoftIvory.copy(alpha = 0.72f)
                            )
                        }
                        ChampagneRadialProgress(
                            progress = todayRecord.completedCount() / 5f,
                            size = 92.dp,
                            strokeWidth = 6.5.dp
                        ) {
                            Text(
                                text = if (isBn) "${toBengaliDigits(todayRecord.completedCount())}/৫" else "${todayRecord.completedCount()}/5",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneHighlight
                            )
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LuxuryStatTile(label = if (isBn) "৭ দিনে" else "7 DAYS", value = if (isBn) "${toBengaliDigits(weeklyCompleted)}/৩৫" else "$weeklyCompleted/35", modifier = Modifier.weight(1f))
                    LuxuryStatTile(label = if (isBn) "এই মাসে" else "THIS MONTH", value = if (isBn) toBengaliDigits(monthlyCompleted) else monthlyCompleted.toString(), modifier = Modifier.weight(1f))
                }
            }

            // Today's 5 Prayer Checklist
            item {
                LuxuryCard(cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LuxurySectionHeader(title = strings.dailySalahTracker)
                        Spacer(modifier = Modifier.height(4.dp))
                        val rows = listOf(
                            PrayerName.FAJR to todayRecord.fajr,
                            PrayerName.DHUHR to todayRecord.dhuhr,
                            PrayerName.ASR to todayRecord.asr,
                            PrayerName.MAGHRIB to todayRecord.maghrib,
                            PrayerName.ISHA to todayRecord.isha
                        )
                        rows.forEachIndexed { idx, (prayer, done) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onToggleToday(prayer) }
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = prayerDisplayName(prayer, strings),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) SoftIvory else DeepEmerald
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(if (done) SuccessGreen.copy(alpha = 0.2f) else ChampagneGold.copy(alpha = 0.08f))
                                        .border(1.2.dp, if (done) SuccessGreen else ChampagneGold.copy(alpha = 0.5f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (done) {
                                        Icon(Icons.Rounded.Check, contentDescription = "Done", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            if (idx < rows.lastIndex) HorizontalDivider(color = ChampagneGold.copy(alpha = 0.14f))
                        }
                    }
                }
            }

            // Missed / Qaza Salah Tracker
            item {
                LuxuryCard(cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        val totalQaza = missedCounts.values.sum()
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(strings.qazaTracker, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (isDark) SoftIvory else DeepEmerald)
                            Text(
                                text = if (isBn) "মোট: ${toBengaliDigits(totalQaza)}" else "Total: $totalQaza",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) ChampagneHighlight else DeepGold
                            )
                        }
                        Text(
                            text = if (isBn) "আদায় বাকি থাকা কাযা নামায হিসাব রাখুন" else "Track pending missed (Qaza) prayers locally",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val qazaItems = listOf(
                            "fajr" to strings.fajr,
                            "dhuhr" to strings.dhuhr,
                            "asr" to strings.asr,
                            "maghrib" to strings.maghrib,
                            "isha" to strings.isha,
                            "witr" to (if (isBn) "বিতর" else "Witr")
                        )
                        qazaItems.forEachIndexed { idx, (key, label) ->
                            val cnt = missedCounts[key] ?: 0
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, style = MaterialTheme.typography.titleMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onAdjustMissed(key, -1) }, modifier = Modifier.testTag("qaza_minus_$key")) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label Qaza", tint = if (isDark) ChampagneGold else DeepEmerald)
                                    }
                                    Text(
                                        text = if (isBn) toBengaliDigits(cnt) else cnt.toString(),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        modifier = Modifier.width(36.dp)
                                    )
                                    IconButton(onClick = { onAdjustMissed(key, +1) }, modifier = Modifier.testTag("qaza_plus_$key")) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase $label Qaza", tint = if (isDark) ChampagneGold else DeepEmerald)
                                    }
                                }
                            }
                            if (idx < qazaItems.lastIndex) HorizontalDivider(color = ChampagneGold.copy(alpha = 0.14f))
                        }
                    }
                }
            }

            // Weekly Bar Chart
            item {
                LuxuryCard(cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(if (isBn) "সাপ্তাহিক পরিসংখ্যান" else "Weekly Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (isDark) SoftIvory else DeepEmerald)
                        Spacer(modifier = Modifier.height(14.dp))
                        val trackColor = ChampagneGold.copy(alpha = 0.14f)
                        Canvas(modifier = Modifier.fillMaxWidth().height(124.dp)) {
                            val barWidth = size.width / (last7Days.size * 2f)
                            val maxH = size.height
                            last7Days.forEachIndexed { i, (_, _, count) ->
                                val x = (i * 2f + 0.5f) * barWidth
                                drawRoundRect(color = trackColor, topLeft = Offset(x, 0f), size = Size(barWidth, maxH), cornerRadius = CornerRadius(14f, 14f))
                                val fillH = maxH * (count / 5f).coerceIn(0f, 1f)
                                if (fillH > 0f) {
                                    drawRoundRect(
                                        brush = Brush.verticalGradient(
                                            if (count == 5) listOf(ChampagneHighlight, WarmGold)
                                            else listOf(ChampagneGold, DeepEmerald)
                                        ),
                                        topLeft = Offset(x, maxH - fillH),
                                        size = Size(barWidth, fillH),
                                        cornerRadius = CornerRadius(14f, 14f)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            last7Days.forEach { (_, label, count) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(label, style = MaterialTheme.typography.labelSmall)
                                    Text("$count/5", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = if (isDark) ChampagneGold else DeepGold)
                                }
                            }
                        }
                    }
                }
            }

            if (allRecords.isNotEmpty()) {
                item { LuxurySectionHeader(title = if (isBn) "পূর্ববর্তী ইতিহাস" else "Prayer History") }
                items(allRecords.take(30), key = { it.dateKey }) { rec ->
                    LuxuryCard(cornerRadius = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(rec.dateKey, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Medium)
                            Text(
                                text = if (isBn) "${toBengaliDigits(rec.completedCount())}/৫ ওয়াক্ত" else "${rec.completedCount()}/5 Prayers",
                                fontWeight = FontWeight.Bold,
                                color = if (rec.completedCount() == 5) SuccessGreen else if (isDark) ChampagneGold else DeepEmerald
                            )
                        }
                    }
                }
            }
        }
    }
}
