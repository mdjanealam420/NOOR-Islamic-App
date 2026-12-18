package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SalahRecordEntity
import com.example.domain.prayer.PrayerName
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalahTrackerScreen(
    language: AppLanguage,
    todayRecord: SalahRecordEntity,
    allRecords: List<SalahRecordEntity>,
    onBack: () -> Unit,
    onToggleToday: (PrayerName) -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI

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
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text(strings.salahTracker, fontWeight = FontWeight.Bold) },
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
            // Summary Cards: Streak, Weekly, Monthly
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = DeepEmerald
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isBn) "স্ট্রিক" else "Streak", color = SoftGold, fontSize = 12.sp)
                            }
                            Text(
                                text = if (isBn) "${toBengaliDigits(streakDays)} দিন" else "$streakDays d",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(if (isBn) "৭ দিনে" else "7 Days", fontSize = 12.sp)
                            Text(
                                text = if (isBn) "${toBengaliDigits(weeklyCompleted)}/৩৫" else "$weeklyCompleted/35",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(if (isBn) "এই মাসে" else "This Month", fontSize = 12.sp)
                            Text(
                                text = if (isBn) toBengaliDigits(monthlyCompleted) else monthlyCompleted.toString(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Today's 5 Prayer Checklist
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.dailySalahTracker, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(
                            progress = { todayRecord.completedCount() / 5f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = SuccessGreen
                        )
                        val rows = listOf(
                            PrayerName.FAJR to todayRecord.fajr,
                            PrayerName.DHUHR to todayRecord.dhuhr,
                            PrayerName.ASR to todayRecord.asr,
                            PrayerName.MAGHRIB to todayRecord.maghrib,
                            PrayerName.ISHA to todayRecord.isha
                        )
                        rows.forEach { (prayer, done) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onToggleToday(prayer) }
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(prayerDisplayName(prayer, strings), style = MaterialTheme.typography.titleMedium)
                                Icon(
                                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = prayerDisplayName(prayer, strings),
                                    tint = if (done) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Weekly 7-Day Bar Chart
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(if (isBn) "সাপ্তাহিক পরিসংখ্যান" else "Weekly Statistics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(14.dp))
                        val barColor = MaterialTheme.colorScheme.primary
                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                            val barWidth = size.width / (last7Days.size * 2f)
                            val maxH = size.height
                            last7Days.forEachIndexed { i, (_, _, count) ->
                                val x = (i * 2f + 0.5f) * barWidth
                                drawRoundRect(
                                    color = trackColor,
                                    topLeft = Offset(x, 0f),
                                    size = Size(barWidth, maxH),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                                val fillH = maxH * (count / 5f).coerceIn(0f, 1f)
                                if (fillH > 0f) {
                                    drawRoundRect(
                                        color = if (count == 5) SoftGold else barColor,
                                        topLeft = Offset(x, maxH - fillH),
                                        size = Size(barWidth, fillH),
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            last7Days.forEach { (_, label, count) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(label, style = MaterialTheme.typography.labelSmall)
                                    Text("$count/5", fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            // History Log
            if (allRecords.isNotEmpty()) {
                item {
                    Text(if (isBn) "পূর্ববর্তী ইতিহাস" else "Prayer History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(allRecords.take(30), key = { it.dateKey }) { rec ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(rec.dateKey, fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Medium)
                        Text(
                            text = if (isBn) "${toBengaliDigits(rec.completedCount())}/৫ ওয়াক্ত" else "${rec.completedCount()}/5 Prayers",
                            fontWeight = FontWeight.Bold,
                            color = if (rec.completedCount() == 5) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
