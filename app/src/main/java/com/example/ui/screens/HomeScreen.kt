package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SalahRecordEntity
import com.example.data.local.UserPreferences
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerName
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.i18n.NoorStrings
import com.example.ui.PrayerDashboardState
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteDarkGreen
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private data class DailyReminderQuote(
    val arabic: String,
    val bnText: String,
    val enText: String,
    val ref: String
)

private val dailyReminders = listOf(
    DailyReminderQuote(
        arabic = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
        bnText = "জেনে রেখো, আল্লাহর যিকিরেই অন্তরসমূহ প্রশান্ত হয়।",
        enText = "Unquestionably, by the remembrance of Allah hearts are assured.",
        ref = "Quran 13:28"
    ),
    DailyReminderQuote(
        arabic = "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ",
        bnText = "সুতরাং তোমরা আমাকে স্মরণ করো, আমিও তোমাদের স্মরণ করব এবং আমার কৃতজ্ঞতা আদায় করো।",
        enText = "So remember Me; I will remember you. And be grateful to Me and do not deny Me.",
        ref = "Quran 2:152"
    ),
    DailyReminderQuote(
        arabic = "إِنَّ مَعَ الْعُسْرِ يُسْرًا",
        bnText = "নিশ্চয়ই কষ্টের সাথেই রয়েছে স্বস্তি।",
        enText = "Indeed, with hardship will be ease.",
        ref = "Quran 94:6"
    ),
    DailyReminderQuote(
        arabic = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
        bnText = "তোমাদের মধ্যে সর্বোত্তম সেই ব্যক্তি, যে কুরআন শিক্ষা করে এবং অন্যকে শিক্ষা দেয়।",
        enText = "The best among you are those who learn the Quran and teach it.",
        ref = "Sahih al-Bukhari 5027"
    ),
    DailyReminderQuote(
        arabic = "وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ",
        bnText = "তোমরা ধৈর্য ও সালাতের মাধ্যমে সাহায্য প্রার্থনা করো।",
        enText = "And seek help through patience and prayer.",
        ref = "Quran 2:45"
    )
)

@Composable
fun HomeScreen(
    dashboard: PrayerDashboardState,
    prefs: UserPreferences,
    todaySalah: SalahRecordEntity,
    onToggleSalah: (PrayerName) -> Unit,
    onOpenPrayerTab: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenDua: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenNames99: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val tz = remember(prefs.timezoneId) { TimeZone.getTimeZone(prefs.timezoneId) }

    val formattedDate = remember(dashboard.nowMillis / 60000L, prefs.timezoneId) {
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH)
        sdf.timeZone = tz
        sdf.format(Date(dashboard.nowMillis))
    }
    val formattedClock = remember(dashboard.nowMillis / 1000L, prefs.timezoneId, prefs.use24HourTime) {
        val pattern = if (prefs.use24HourTime) "HH:mm:ss" else "hh:mm:ss a"
        val sdf = SimpleDateFormat(pattern, Locale.ENGLISH)
        sdf.timeZone = tz
        sdf.format(Date(dashboard.nowMillis))
    }

    val dayOfYear = remember(dashboard.nowMillis / 86400000L) {
        Calendar.getInstance(tz).get(Calendar.DAY_OF_YEAR)
    }
    val reminder = dailyReminders[dayOfYear % dailyReminders.size]

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Emerald Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MatteDarkGreen)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_noor_hero),
                    contentDescription = "NOOR Hero Banner",
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.42f
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MatteDarkGreen.copy(alpha = 0.72f),
                                    DeepEmerald.copy(alpha = 0.90f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dashboard.hijriDate.formatted(isBn),
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                color = SoftGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenPrayerTab)
                                .testTag("home_location_chip"),
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocationOn,
                                    contentDescription = "Location",
                                    tint = SoftGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isBn) prefs.cityNameBn else prefs.cityNameEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "${strings.currentWaqt}: ${prayerDisplayName(dashboard.status.currentWaqt, strings)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = SoftGold.copy(alpha = 0.92f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${strings.nextPrayer}: ${prayerDisplayName(dashboard.status.nextPrayer, strings)}",
                                style = MaterialTheme.typography.headlineLarge,
                                fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.headlineLarge.fontFamily,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = PrayerCalculator.formatTime(
                                    dashboard.status.nextPrayerTimeMillis,
                                    prefs.timezoneId,
                                    prefs.use24HourTime
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = strings.timeRemaining,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                            Text(
                                text = PrayerCalculator.formatCountdown(dashboard.status.remainingMillis),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = SoftGold
                            )
                            Text(
                                text = formattedClock,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { dashboard.status.progressFraction.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = SoftGold,
                        trackColor = Color.White.copy(alpha = 0.18f)
                    )
                }
            }
        }

        // 2. Today's 5 Prayer Times Strip
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.todaysPrayers,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${strings.sunrise}: ${
                            PrayerCalculator.formatTime(
                                dashboard.todayTimes.sunriseMillis,
                                prefs.timezoneId,
                                prefs.use24HourTime
                            )
                        }",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenPrayerTab)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(dashboard.todayTimes.fiveObligatoryPrayers()) { (prayer, timeMillis) ->
                        val isNext = prayer == dashboard.status.nextPrayer
                        val isCurrent = prayer == dashboard.status.currentWaqt
                        Surface(
                            modifier = Modifier
                                .width(106.dp)
                                .clickable(onClick = onOpenPrayerTab)
                                .testTag("prayer_strip_${prayer.key}"),
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isNext -> DeepEmerald
                                isCurrent -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            },
                            tonalElevation = if (isNext) 4.dp else 1.dp,
                            border = androidx.compose.foundation.BorderStroke(
                                width = if (isNext) 1.5.dp else 1.dp,
                                color = if (isNext) SoftGold else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = prayerDisplayName(prayer, strings),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isNext) SoftGold else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = PrayerCalculator.formatTime(timeMillis, prefs.timezoneId, prefs.use24HourTime),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNext) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                if (isNext) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isBn) "পরবর্তী" else "NEXT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SoftGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Daily Salah Completion Tracker Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.dailySalahTracker,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val done = todaySalah.completedCount()
                        Text(
                            text = if (isBn) "${toBengaliDigits(done)}/৫" else "$done/5",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val checks = listOf(
                            PrayerName.FAJR to todaySalah.fajr,
                            PrayerName.DHUHR to todaySalah.dhuhr,
                            PrayerName.ASR to todaySalah.asr,
                            PrayerName.MAGHRIB to todaySalah.maghrib,
                            PrayerName.ISHA to todaySalah.isha
                        )
                        checks.forEach { (prayer, completed) ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onToggleSalah(prayer) }
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .testTag("home_salah_toggle_${prayer.key}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = prayerDisplayName(prayer, strings),
                                    tint = if (completed) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = prayerDisplayName(prayer, strings),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (completed) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Quick Access Grid
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = strings.quickAccess,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                val actions = listOf(
                    Triple(strings.quran, Icons.Outlined.MenuBook, onOpenQuran),
                    Triple(strings.tasbih, Icons.Outlined.TouchApp, onOpenTasbih),
                    Triple(strings.dua, Icons.Outlined.AutoStories, onOpenDua),
                    Triple(strings.qibla, Icons.Outlined.Explore, onOpenQibla),
                    Triple(strings.calendar, Icons.Outlined.CalendarMonth, onOpenCalendar),
                    Triple(strings.names99, Icons.Outlined.FavoriteBorder, onOpenNames99)
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    actions.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { (label, icon, onClick) ->
                                QuickActionTile(
                                    label = label,
                                    icon = icon,
                                    onClick = onClick,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Daily Islamic Reminder Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    IslamicGeometricOverlay(
                        modifier = Modifier.matchParentSize(),
                        lineColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    )
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.dailyReminder,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = reminder.arabic,
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 36.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isBn) reminder.bnText else reminder.enText,
                            style = MaterialTheme.typography.bodyLarge,
                            fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "— ${reminder.ref}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("quick_action_${label.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun prayerDisplayName(prayer: PrayerName, strings: NoorStrings): String = when (prayer) {
    PrayerName.FAJR -> strings.fajr
    PrayerName.SUNRISE -> strings.sunrise
    PrayerName.DHUHR -> strings.dhuhr
    PrayerName.ASR -> strings.asr
    PrayerName.MAGHRIB -> strings.maghrib
    PrayerName.ISHA -> strings.isha
}
