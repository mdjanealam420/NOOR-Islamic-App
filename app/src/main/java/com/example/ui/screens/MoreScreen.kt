package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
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
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SoftIvory

private data class MoreMenuItem(
    val title: String,
    val arabic: String,
    val subtitle: String,
    val icon: ImageVector,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun MoreScreen(
    language: AppLanguage,
    onOpenDua: () -> Unit,
    onOpenEssentialTexts: () -> Unit,
    onOpenSalahGuide: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenNames99: () -> Unit,
    onOpenZakat: () -> Unit,
    onOpenSalahTracker: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTasbih: () -> Unit = {},
    onOpenSpecialNights: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI
    val isDark = isLuxuryDarkTheme()

    val featuredTools = listOf(
        MoreMenuItem(
            title = strings.tasbih,
            arabic = "التسبيح",
            subtitle = if (isBn) "ডিজিটাল যিকির" else "Digital Dhikr",
            icon = Icons.Outlined.TouchApp,
            testTag = "more_tasbih_card",
            onClick = onOpenTasbih
        ),
        MoreMenuItem(
            title = strings.names99,
            arabic = "أسماء الله",
            subtitle = if (isBn) "আসমাউল হুসনা" else "99 Names",
            icon = Icons.Outlined.FavoriteBorder,
            testTag = "more_names99_card",
            onClick = onOpenNames99
        ),
        MoreMenuItem(
            title = strings.calendar,
            arabic = "التقويم",
            subtitle = if (isBn) "হিজরি ও রমযান" else "Hijri Calendar",
            icon = Icons.Outlined.CalendarMonth,
            testTag = "more_calendar_card",
            onClick = onOpenCalendar
        ),
        MoreMenuItem(
            title = strings.zakat,
            arabic = "الزكاة",
            subtitle = if (isBn) "নিসাব হিসাব" else "2.5% Calculator",
            icon = Icons.Outlined.Calculate,
            testTag = "more_zakat_card",
            onClick = onOpenZakat
        )
    )

    val listItems = listOf(
        MoreMenuItem(
            title = strings.salahGuide,
            arabic = "دليل الصلاة",
            subtitle = if (isBn) "হানাফি • ওযু • ২/৩/৪ রাকাত • বিতর • জানাযা • ঈদ" else "Hanafi • Wudu • 2/3/4 Rak'ah • Witr • Janazah • Eid",
            icon = Icons.Outlined.School,
            testTag = "more_salah_guide_card",
            onClick = onOpenSalahGuide
        ),
        MoreMenuItem(
            title = if (isBn) "পবিত্র রাত ও গুরুত্বপূর্ণ দিন" else "Blessed Nights & Days",
            arabic = "الليالي المباركة",
            subtitle = if (isBn) "শবে কদর • শবে বরাত • রমযান ও শেষ দশক" else "Shab-e-Qadr • Shab-e-Barat • Ramadan & Last 10",
            icon = Icons.Outlined.NightsStay,
            testTag = "more_special_nights_card",
            onClick = onOpenSpecialNights
        ),
        MoreMenuItem(
            title = strings.essentialTexts,
            arabic = "الآيات المختارة",
            subtitle = if (isBn) "আয়াতুল কুরসী, ৪ কুল, দরূদ ও যিকির" else "Ayatul Kursi, 4 Quls, Last 2 of Baqarah & Durood",
            icon = Icons.Outlined.BookmarkBorder,
            testTag = "more_essential_texts_card",
            onClick = onOpenEssentialTexts
        ),
        MoreMenuItem(
            title = strings.dua,
            arabic = "الأدعية والأذكار",
            subtitle = if (isBn) "৪৫+ মাসনূন দোয়া ও আযকার (২২ বিভাগ)" else "45+ authentic Duas & Azkar across 22 categories",
            icon = Icons.Outlined.AutoStories,
            testTag = "more_dua_card",
            onClick = onOpenDua
        ),
        MoreMenuItem(
            title = strings.qibla,
            arabic = "القبلة",
            subtitle = if (isBn) "রিয়েল-টাইম কম্পাস ও কাবা দিকনির্দেশনা" else "Live magnetometer compass & distance to Makkah",
            icon = Icons.Outlined.Explore,
            testTag = "more_qibla_card",
            onClick = onOpenQibla
        ),
        MoreMenuItem(
            title = strings.salahTracker,
            arabic = "متابعة الصلاة",
            subtitle = if (isBn) "দৈনিক নামায, কাযা ট্র্যাকার ও পরিসংখ্যান" else "Daily checklist, Qaza tracker, streaks & stats",
            icon = Icons.Outlined.CheckCircle,
            testTag = "more_tracker_card",
            onClick = onOpenSalahTracker
        ),
        MoreMenuItem(
            title = strings.notificationCenter,
            arabic = "التنبيهات",
            subtitle = if (isBn) "আযান ইতিহাস, ডায়াগনস্টিকস ও টেস্ট আযান" else "Azan log history, diagnostics & test audio",
            icon = Icons.Outlined.Notifications,
            testTag = "more_notifications_card",
            onClick = onOpenNotifications
        ),
        MoreMenuItem(
            title = strings.settings,
            arabic = "الإعدادات",
            subtitle = if (isBn) "ভাষা, থিম, আযান সাউন্ড, সিঙ্ক ও ব্যাকআপ" else "Language, theme, Azan sound, sync & backup",
            icon = Icons.Outlined.Settings,
            testTag = "more_settings_card",
            onClick = onOpenSettings
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Luxury Identity Masthead
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(Brush.verticalGradient(listOf(DarkForestGreen, MatteBlack)))
            ) {
                IslamicGeometricOverlay(
                    modifier = Modifier.matchParentSize(),
                    lineColor = ChampagneGold.copy(alpha = 0.06f),
                    cellSizeDp = 58.dp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(DeepEmerald)
                            .border(1.2.dp, ChampagneGold.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        NoorLuxuryEmblem(size = 38.dp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "نور الهداية",
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneHighlight
                        )
                        Text(
                            text = strings.appName.uppercase(),
                            fontSize = 11.sp,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftIvory
                        )
                        Text(
                            text = "Developer · ${strings.developerName}",
                            fontSize = 11.sp,
                            color = ChampagneGold.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Featured 2x2 Bento Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LuxurySectionHeader(
                    title = if (isBn) "প্রধান টুলস" else "ESSENTIALS",
                    arabicSubtitle = "الأدوات الأساسية"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    featuredTools.take(2).forEach { tool ->
                        SanctuaryDarkCard(
                            modifier = Modifier
                                .weight(1f)
                                .height(126.dp)
                                .testTag(tool.testTag),
                            cornerRadius = 22.dp,
                            onClick = tool.onClick
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(ChampagneGold.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(tool.icon, contentDescription = null, tint = ChampagneHighlight, modifier = Modifier.size(18.dp))
                                    }
                                    Text(tool.arabic, fontFamily = AmiriFontFamily, fontSize = 15.sp, color = ChampagneGold)
                                }
                                Column {
                                    Text(tool.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SoftIvory, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(tool.subtitle, fontSize = 11.sp, color = SoftIvory.copy(alpha = 0.72f), maxLines = 1)
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    featuredTools.drop(2).forEach { tool ->
                        LuxuryCard(
                            modifier = Modifier
                                .weight(1f)
                                .height(120.dp)
                                .testTag(tool.testTag),
                            cornerRadius = 22.dp,
                            onClick = tool.onClick
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(DeepEmerald),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(tool.icon, contentDescription = null, tint = ChampagneHighlight, modifier = Modifier.size(18.dp))
                                    }
                                    Text(tool.arabic, fontFamily = AmiriFontFamily, fontSize = 15.sp, color = if (isDark) ChampagneGold else DeepGold)
                                }
                                Column {
                                    Text(tool.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (isDark) SoftIvory else DeepEmerald, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(tool.subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                LuxurySectionHeader(
                    title = if (isBn) "সকল সেবা" else "EXPLORE ALL",
                    arabicSubtitle = "الخدمات"
                )
            }
        }

        items(listItems) { item ->
            LuxuryCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag(item.testTag),
                cornerRadius = 22.dp,
                onClick = item.onClick
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(DeepEmerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(item.icon, contentDescription = null, tint = ChampagneHighlight, modifier = Modifier.size(21.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (isDark) SoftIvory else DeepEmerald)
                        Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (isDark) ChampagneGold else DeepGold
                    )
                }
            }
        }
    }
}
