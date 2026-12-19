package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.assets.QuranReciter
import com.example.data.local.NotificationSoundMode
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.data.sync.SyncStatus
import com.example.domain.prayer.PrayerName
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.theme.DeepEmerald
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    syncStatus: SyncStatus,
    offlineBytes: Long,
    onBack: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetUse24Hour: (Boolean) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetReminderBefore: (Int) -> Unit,
    onSetSoundMode: (NotificationSoundMode) -> Unit,
    onTestAzan: () -> Unit,
    onStopAzan: () -> Unit,
    onRefreshSync: () -> Unit,
    onClearDownloads: () -> Unit,
    onExportBackup: suspend () -> String,
    onImportBackup: suspend (String) -> Boolean,
    onSetShowLocalJamaat: (Boolean) -> Unit = {},
    onSetLocalJamaatTime: (PrayerName, Int) -> Unit = { _, _ -> },
    onSetDailyReminderEnabled: (Boolean) -> Unit = {},
    onSetSelectedReciterId: (String) -> Unit = {},
    onTestShortAzan: () -> Unit = {}
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var storageBytes by remember(offlineBytes) { mutableStateOf(offlineBytes) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> onSetNotificationsEnabled(granted) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = onExportBackup()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }
                Toast.makeText(context, if (isBn) "ব্যাকআপ সংরক্ষিত হয়েছে" else "Backup exported", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }
                val ok = if (text != null) onImportBackup(text) else false
                Toast.makeText(
                    context,
                    if (ok) (if (isBn) "ব্যাকআপ পুনরুদ্ধার হয়েছে" else "Backup restored")
                    else (if (isBn) "ভুল ব্যাকআপ ফাইল" else "Invalid backup file"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LuxurySubScreenHeader(
            title = strings.settings,
            arabicTitle = "الإعدادات",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Language & Theme
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(strings.languageSetting, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(selected = prefs.language == AppLanguage.BENGALI, onClick = { onSetLanguage(AppLanguage.BENGALI) }, label = { Text("বাংলা (Bengali)") }, modifier = Modifier.testTag("lang_bn_chip"))
                            FilterChip(selected = prefs.language == AppLanguage.ENGLISH, onClick = { onSetLanguage(AppLanguage.ENGLISH) }, label = { Text("English") }, modifier = Modifier.testTag("lang_en_chip"))
                        }
                        Text(strings.themeSetting, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = prefs.themeMode == ThemeMode.SYSTEM, onClick = { onSetThemeMode(ThemeMode.SYSTEM) }, label = { Text(strings.systemMode) })
                            FilterChip(selected = prefs.themeMode == ThemeMode.LIGHT, onClick = { onSetThemeMode(ThemeMode.LIGHT) }, label = { Text(strings.lightMode) })
                            FilterChip(selected = prefs.themeMode == ThemeMode.DARK, onClick = { onSetThemeMode(ThemeMode.DARK) }, label = { Text(strings.darkMode) })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isBn) "২৪-ঘণ্টা সময় ফরম্যাট" else "24-Hour Time Format")
                            Switch(checked = prefs.use24HourTime, onCheckedChange = onSetUse24Hour)
                        }
                    }
                }
            }

            // Notifications & Full Azan Sound
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(strings.notificationsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Switch(
                                checked = prefs.notificationsEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                                        if (granted) onSetNotificationsEnabled(true)
                                        else notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else onSetNotificationsEnabled(enable)
                                }
                            )
                        }
                        Text(strings.reminderBeforePrayer, style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(5) { idx ->
                                val mins = listOf(0, 5, 10, 15, 30)[idx]
                                FilterChip(
                                    selected = prefs.reminderBeforeMinutes == mins,
                                    onClick = { onSetReminderBefore(mins) },
                                    label = { Text(if (mins == 0) (if (isBn) "বন্ধ" else "Off") else "${mins}m") }
                                )
                            }
                        }
                        Text(strings.notificationSound, style = MaterialTheme.typography.labelLarge)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(selected = prefs.soundMode == NotificationSoundMode.FULL_AZAN, onClick = { onSetSoundMode(NotificationSoundMode.FULL_AZAN) }, label = { Text(if (isBn) "পূর্ণাঙ্গ আযান" else "Full Azan") })
                            }
                            item {
                                FilterChip(selected = prefs.soundMode == NotificationSoundMode.ADHAN_CHIME, onClick = { onSetSoundMode(NotificationSoundMode.ADHAN_CHIME) }, label = { Text(if (isBn) "চাইম টোন" else "Chime") })
                            }
                            item {
                                FilterChip(selected = prefs.soundMode == NotificationSoundMode.SYSTEM_SOUND, onClick = { onSetSoundMode(NotificationSoundMode.SYSTEM_SOUND) }, label = { Text(if (isBn) "ডিফল্ট" else "System") })
                            }
                            item {
                                FilterChip(selected = prefs.soundMode == NotificationSoundMode.SILENT, onClick = { onSetSoundMode(NotificationSoundMode.SILENT) }, label = { Text(if (isBn) "নীরব" else "Silent") })
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = onTestAzan, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)) {
                                Text(strings.testAzan, maxLines = 1)
                            }
                            OutlinedButton(onClick = onTestShortAzan, modifier = Modifier.weight(1f)) {
                                Text(if (isBn) "ছোট আযান" else "Short Azan", maxLines = 1)
                            }
                        }
                        OutlinedButton(onClick = onStopAzan, modifier = Modifier.fillMaxWidth()) {
                            Text(strings.stopAzan, maxLines = 1)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isBn) "দৈনিক ইসলামিক রিমাইন্ডার" else "Daily Islamic Reminder", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(if (isBn) "প্রতিদিন সকাল ৮:০০ টায় যিকির ও দোয়ার স্মরণ" else "Daily Dhikr & Dua prompt at 8:00 AM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = prefs.dailyReminderEnabled, onCheckedChange = onSetDailyReminderEnabled)
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        })
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (isBn) "সঠিক অ্যালার্ম অনুমতি সেটিংস" else "Exact Alarm Permission Settings")
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(strings.batteryGuidance) }
                    }
                }
            }

            // Local Mosque / Dhuhr Reference & Quran Reciter
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isBn) "স্থানীয় মসজিদ / যোহর রেফারেন্স" else "Local Mosque / Dhuhr Reference", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    if (isBn) "হোম স্ক্রিনে হিসাবকৃত শুরুর সময়ের পাশে আপনার মসজিদের রেফারেন্স সময় দেখাবে (সরকারি বায়তুল মুকাররম লাইভ ফিড নয়)।"
                                    else "Shows your configurable local reference beside calculated start time (not an official Baitul Mukarram live feed).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = prefs.showLocalJamaat, onCheckedChange = onSetShowLocalJamaat)
                        }
                        val dhuhrRefText = formatMinutesOfDay(prefs.localDhuhrRefMinutes, prefs.use24HourTime)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isBn) "যোহর রেফারেন্স: $dhuhrRefText" else "Dhuhr Ref: $dhuhrRefText", fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { onSetLocalJamaatTime(PrayerName.DHUHR, (prefs.localDhuhrRefMinutes - 5).coerceIn(11 * 60 + 30, 14 * 60 + 30)) }) {
                                    Text("-5m")
                                }
                                OutlinedButton(onClick = { onSetLocalJamaatTime(PrayerName.DHUHR, (prefs.localDhuhrRefMinutes + 5).coerceIn(11 * 60 + 30, 14 * 60 + 30)) }) {
                                    Text("+5m")
                                }
                            }
                        }
                        TextButton(onClick = { onSetLocalJamaatTime(PrayerName.DHUHR, 12 * 60 + 45) }) {
                            Text(if (isBn) "ডিফল্ট ১২:৪৫ PM-এ রিসেট করুন" else "Reset to 12:45 PM default")
                        }
                        Text(if (isBn) "কুরআন কারী (তিলাওয়াতকারী)" else "Quran Reciter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(QuranReciter.entries) { reciter ->
                                FilterChip(
                                    selected = prefs.selectedReciterId == reciter.id,
                                    onClick = { onSetSelectedReciterId(reciter.id) },
                                    label = { Text(if (isBn) reciter.nameBn else reciter.nameEn) }
                                )
                            }
                        }
                    }
                }
            }

            // Data Sync Status
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (isBn) "দৈনিক অটো আপডেট ও সিঙ্ক" else "Daily Auto-Update & Sync", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(syncStatus.sourceLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        if (syncStatus.lastSyncedMillis > 0L) {
                            val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date(syncStatus.lastSyncedMillis))
                            Text(if (isBn) "সর্বশেষ সিঙ্ক: $fmt" else "Last synced: $fmt", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(onClick = onRefreshSync, enabled = !syncStatus.isSyncing, colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald), modifier = Modifier.fillMaxWidth()) {
                            Text(if (syncStatus.isSyncing) (if (isBn) "আপডেট হচ্ছে..." else "Syncing...") else strings.refreshNow)
                        }
                    }
                }
            }

            // Offline Storage & Backup
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.offlineStorage, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val mb = storageBytes / (1024.0 * 1024.0)
                        Text(String.format(Locale.ENGLISH, "%.2f MB", mb), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                        OutlinedButton(
                            onClick = {
                                onClearDownloads()
                                storageBytes = 0L
                                Toast.makeText(context, if (isBn) "অফলাইন অডিও মুছে ফেলা হয়েছে" else "Offline audio cleared", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (isBn) "ডাউনলোডকৃত অডিও মুছুন" else "Clear Downloaded Audio") }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(strings.backupRestore, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { exportLauncher.launch("noor_al_hidayah_backup.json") }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)) {
                                Text(strings.exportBackup, maxLines = 1)
                            }
                            OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json")) }, modifier = Modifier.weight(1f)) {
                                Text(strings.restoreBackup, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Privacy Policy & About
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(strings.privacyPolicy, style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth().clickable { showPrivacyDialog = true }.padding(vertical = 6.dp))
                        Text(strings.aboutNoor, style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth().clickable { showAboutDialog = true }.padding(vertical = 6.dp))
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(strings.privacyPolicy) },
            text = {
                Text(
                    if (isBn) "নূর আল-হিদায়াহ (NOOR AL-HIDAYAH) সম্পূর্ণ গোপনীয়তা-বান্ধব অ্যাপ। আপনার নামায ট্র্যাকার, কাযা হিসাব, তাসবীহ, বুকমার্ক ও অবস্থান শুধুমাত্র আপনার ফোনের লোকাল ডাটাবেসে সংরক্ষিত থাকে।\n\nলোকেশন অনুমতি: শুধুমাত্র নামাযের সময় ও কিবলা দিক নির্ণয়ের জন্য ফোনেই ব্যবহৃত হয়; কোনো ব্যক্তিগত তথ্য সার্ভারে পাঠানো বা বিক্রি করা হয় না। আপনি চাইলে ম্যানুয়াল শহর (যেমন ঢাকা) নির্বাচন করতে পারবেন।"
                    else "NOOR AL-HIDAYAH is privacy-first. Your Salah logs, Qaza counts, Tasbih counts, Quran bookmarks, and location remain strictly on your device in local Room & DataStore storage.\n\nLocation disclosure: GPS coordinates are requested only when you tap Detect GPS, solely to compute prayer times and Qibla bearing. No personal data is sold or tracked; manual city selection (e.g., Dhaka) always works offline."
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("OK") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("NOOR AL-HIDAYAH (نور الهداية)") },
            text = {
                Text(
                    if (isBn) "নূর আল-হিদায়াহ — আপনার পূর্ণাঙ্গ ইসলামিক জীবনসঙ্গী\nভার্সন ২.০\n\nডেভেলপার: MD. Jane Alam\nGitHub: github.com/mdjanealam420/NOOR-Islamic-App\n\n১১৪ সূরা আল-কুরআন (৬,২৩৬ আয়াত), ৪৫+ মাসনূন দোয়া ও আযকার, পূর্ণাঙ্গ ও সংক্ষিপ্ত আযান অ্যালার্ট, ১২ মাসের হিজরি ক্যালেন্ডার, হানাফি নামায শিক্ষা (ওযু, বিতর, জানাযা, ঈদ), পবিত্র রাত ও দিবস গাইড, কিবলা কম্পাস, ডিজিটাল তাসবীহ, কাযা ট্র্যাকার ও যাকাত ক্যালকুলেটর।"
                    else "NOOR AL-HIDAYAH (نور الهداية)\nYour Complete Islamic Life Companion\nVersion 2.0\n\nDeveloper: MD. Jane Alam\nGitHub: github.com/mdjanealam420/NOOR-Islamic-App\n\nComplete Quran (114 Surahs / 6,236 Ayahs offline with multi-reciter audio), 45+ authentic Duas & Azkar, Full & Short Azan alerts, Daily Islamic Reminder, 12-Month Hijri Calendar, Hanafi Salah Guide (Wudu, 2/3/4 Rak'ah, Witr, Janazah, Eid), Blessed Nights & Days guide, Qibla Compass, Digital Tasbih, Salah & Qaza Tracker, 99 Names of Allah, and Zakat Calculator."
                )
            },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("OK") } }
        )
    }
}
