package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings

private data class MoreMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun MoreScreen(
    language: AppLanguage,
    onOpenDua: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenNames99: () -> Unit,
    onOpenZakat: () -> Unit,
    onOpenSalahTracker: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI

    val itemsList = listOf(
        MoreMenuItem(
            title = strings.dua,
            subtitle = if (isBn) "সকাল-সন্ধ্যার যিকির, মাসনূন ও সালাতের দোয়া" else "Morning, Evening, After Salah & Masnoon Duas",
            icon = Icons.Outlined.AutoStories,
            testTag = "more_dua_card",
            onClick = onOpenDua
        ),
        MoreMenuItem(
            title = strings.qibla,
            subtitle = if (isBn) "রিয়েল-টাইম কম্পাস ও কাবা দিকনির্দেশনা" else "Live magnetometer compass & distance to Makkah",
            icon = Icons.Outlined.Explore,
            testTag = "more_qibla_card",
            onClick = onOpenQibla
        ),
        MoreMenuItem(
            title = strings.calendar,
            subtitle = if (isBn) "হিজরি তারিখ, রমযান সেহরি ও ইফতার কাউন্টডাউন" else "Hijri calendar, Ramadan mode, Sehri & Iftar",
            icon = Icons.Outlined.CalendarMonth,
            testTag = "more_calendar_card",
            onClick = onOpenCalendar
        ),
        MoreMenuItem(
            title = strings.names99,
            subtitle = if (isBn) "আসমাউল হুসনা — আরবি, বাংলা উচ্চারণ ও অর্থ" else "Asma ul Husna with Arabic, Bengali & English meanings",
            icon = Icons.Outlined.FavoriteBorder,
            testTag = "more_names99_card",
            onClick = onOpenNames99
        ),
        MoreMenuItem(
            title = strings.zakat,
            subtitle = if (isBn) "নিসাব ও ২.৫% যাকাত হিসাব ক্যালকুলেটর" else "Calculate Nisab & 2.5% Zakat on assets",
            icon = Icons.Outlined.Calculate,
            testTag = "more_zakat_card",
            onClick = onOpenZakat
        ),
        MoreMenuItem(
            title = strings.salahTracker,
            subtitle = if (isBn) "দৈনিক নামায, সাপ্তাহিক পরিসংখ্যান ও স্ট্রিক" else "Daily checklist, streaks & weekly prayer stats",
            icon = Icons.Outlined.CheckCircle,
            testTag = "more_tracker_card",
            onClick = onOpenSalahTracker
        ),
        MoreMenuItem(
            title = strings.settings,
            subtitle = if (isBn) "ভাষা, থিম, আযান অ্যালার্ট, অফলাইন ও ব্যাকআপ" else "Language, theme, Adhan alerts, offline audio & backup",
            icon = Icons.Outlined.Settings,
            testTag = "more_settings_card",
            onClick = onOpenSettings
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = strings.navMore,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        items(itemsList) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = item.onClick)
                    .testTag(item.testTag),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
