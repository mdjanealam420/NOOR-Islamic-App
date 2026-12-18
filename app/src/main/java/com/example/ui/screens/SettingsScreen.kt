package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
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
import com.example.data.local.NotificationSoundMode
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.theme.DeepEmerald
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    offlineBytes: Long,
    onBack: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetUse24Hour: (Boolean) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetReminderBefore: (Int) -> Unit,
    onSetSoundMode: (NotificationSoundMode) -> Unit,
    onClearDownloads: () -> Unit,
    onExportBackup: suspend () -> String,
    onImportBackup: suspend (String) -> Boolean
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
    ) { granted ->
        onSetNotificationsEnabled(granted)
    }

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = { Text(strings.settings, fontWeight = FontWeight.Bold) },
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
            // Language & Theme
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(strings.languageSetting, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = prefs.language == AppLanguage.BENGALI,
                                onClick = { onSetLanguage(AppLanguage.BENGALI) },
                                label = { Text("বাংলা (Bengali)") },
                                modifier = Modifier.testTag("lang_bn_chip")
                            )
                            FilterChip(
                                selected = prefs.language == AppLanguage.ENGLISH,
                                onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                                label = { Text("English") },
                                modifier = Modifier.testTag("lang_en_chip")
                            )
                        }

                        Text(strings.themeSetting, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = prefs.themeMode == ThemeMode.SYSTEM,
                                onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                                label = { Text(strings.systemMode) }
                            )
                            FilterChip(
                                selected = prefs.themeMode == ThemeMode.LIGHT,
                                onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                                label = { Text(strings.lightMode) }
                            )
                            FilterChip(
                                selected = prefs.themeMode == ThemeMode.DARK,
                                onClick = { onSetThemeMode(ThemeMode.DARK) },
                                label = { Text(strings.darkMode) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isBn) "২৪-ঘণ্টা সময় ফরম্যাট" else "24-Hour Time Format")
                            Switch(checked = prefs.use24HourTime, onCheckedChange = onSetUse24Hour)
                        }
                    }
                }
            }

            // Notifications & Adhan Sound
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.notificationsTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Switch(
                                checked = prefs.notificationsEnabled,
                                onCheckedChange = { enable ->
                                    if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) onSetNotificationsEnabled(true)
                                        else notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onSetNotificationsEnabled(enable)
                                    }
                                }
                            )
                        }

                        Text(strings.reminderBeforePrayer, style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0, 5, 10, 15, 30).forEach { mins ->
                                FilterChip(
                                    selected = prefs.reminderBeforeMinutes == mins,
                                    onClick = { onSetReminderBefore(mins) },
                                    label = { Text(if (mins == 0) (if (isBn) "বন্ধ" else "Off") else "${mins}m") }
                                )
                            }
                        }

                        Text(strings.notificationSound, style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = prefs.soundMode == NotificationSoundMode.ADHAN_CHIME,
                                onClick = { onSetSoundMode(NotificationSoundMode.ADHAN_CHIME) },
                                label = { Text(if (isBn) "আযান টোন" else "Adhan Chime") }
                            )
                            FilterChip(
                                selected = prefs.soundMode == NotificationSoundMode.SYSTEM_SOUND,
                                onClick = { onSetSoundMode(NotificationSoundMode.SYSTEM_SOUND) },
                                label = { Text(if (isBn) "ডিফল্ট" else "System") }
                            )
                            FilterChip(
                                selected = prefs.soundMode == NotificationSoundMode.SILENT,
                                onClick = { onSetSoundMode(NotificationSoundMode.SILENT) },
                                label = { Text(if (isBn) "নীরব" else "Silent") }
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.batteryGuidance)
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
                        Text(
                            text = String.format(Locale.ENGLISH, "%.2f MB", mb),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = {
                                onClearDownloads()
                                storageBytes = 0L
                                Toast.makeText(context, if (isBn) "অফলাইন অডিও মুছে ফেলা হয়েছে" else "Offline audio cleared", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isBn) "ডাউনলোডকৃত অডিও মুছুন" else "Clear Downloaded Audio")
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(strings.backupRestore, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { exportLauncher.launch("noor_backup.json") },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald)
                            ) {
                                Text(strings.exportBackup, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { importLauncher.launch(arrayOf("application/json")) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.restoreBackup, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Privacy Policy & About NOOR
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = strings.privacyPolicy,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPrivacyDialog = true }
                                .padding(vertical = 6.dp)
                        )
                        Text(
                            text = strings.aboutNoor,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAboutDialog = true }
                                .padding(vertical = 6.dp)
                        )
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
                    if (isBn) "নূর (NOOR) সম্পূর্ণ গোপনীয়তা-বান্ধব অ্যাপ। আপনার নামায ট্র্যাকার, তাসবীহ, বুকমার্ক এবং অবস্থান শুধুমাত্র আপনার ফোনের লোকাল ডাটাবেসে সংরক্ষিত থাকে। কোনো অ্যাকাউন্ট নিবন্ধন বা ব্যক্তিগত তথ্য সংগ্রহের প্রয়োজন নেই।"
                    else "NOOR is privacy-first. Your Salah logs, Tasbih counts, Quran bookmarks, and location remain strictly on your device in local Room & DataStore storage. No account registration or personal tracking is performed."
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("OK") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(strings.aboutNoor) },
            text = {
                Text(
                    if (isBn) "NOOR – Islamic Prayer Companion\nভার্সন ১.০\n\nনামায, জুয আম্মা (৩৭ সূরা), কিবলা কম্পাস, ডিজিটাল তাসবীহ, দোয়া ও যিকির, হিজরি ক্যালেন্ডার, আসমাউল হুসনা এবং যাকাত হিসাবের নির্ভরযোগ্য অফলাইন ও অনলাইন সঙ্গী।"
                    else "NOOR – Islamic Prayer Companion\nVersion 1.0\n\nYour Daily Companion for Salah, Juz Amma (37 Surahs), Qibla Compass, Digital Tasbih, Dua & Azkar, Hijri Calendar, 99 Names of Allah, and Zakat Calculator."
                )
            },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("OK") } }
        )
    }
}
