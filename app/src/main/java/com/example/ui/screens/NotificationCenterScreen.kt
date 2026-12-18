package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.NotificationLogEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.notifications.PrayerAlarmScheduler
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySectionHeader
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.components.SanctuaryDarkCard
import com.example.ui.components.isLuxuryDarkTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationCenterScreen(
    language: AppLanguage,
    logs: List<NotificationLogEntity>,
    onBack: () -> Unit,
    onTestAzan: () -> Unit,
    onStopAzan: () -> Unit,
    onClearLogs: () -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI
    val isDark = isLuxuryDarkTheme()
    val context = LocalContext.current

    val hasPostNotif = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true
    }
    val canExact = remember { PrayerAlarmScheduler.canScheduleExactAlarms(context) }
    val ignoringBattery = remember {
        context.getSystemService(PowerManager::class.java)?.isIgnoringBatteryOptimizations(context.packageName) ?: true
    }
    val fmt = remember { SimpleDateFormat("dd MMM · hh:mm a", Locale.ENGLISH) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LuxurySubScreenHeader(
            title = strings.notificationCenter,
            arabicTitle = "مركز التنبيهات",
            onBack = onBack,
            actions = {
                if (logs.isNotEmpty()) {
                    IconButton(onClick = onClearLogs) {
                        Icon(Icons.Outlined.DeleteSweep, contentDescription = "Clear notification history", tint = ChampagneGold)
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SanctuaryDarkCard(cornerRadius = 26.dp) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isBn) "আযান সিস্টেম ডায়াগনস্টিকস" else "Azan System Diagnostics",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneHighlight
                        )
                        DiagnosticRow(if (isBn) "নোটিফিকেশন অনুমতি" else "Notification Permission", hasPostNotif, isBn)
                        DiagnosticRow(if (isBn) "সঠিক অ্যালার্ম (Exact Alarm)" else "Exact Alarms", canExact, isBn)
                        DiagnosticRow(if (isBn) "ব্যাটারি অপ্টিমাইজেশন মুক্ত" else "Battery Unoptimized", ignoringBattery, isBn)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onTestAzan,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = MatteBlack)
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.testAzan, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onStopAzan,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftIvory)
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.stopAzan)
                            }
                        }
                        if (!canExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        })
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampagneHighlight)
                            ) { Text(if (isBn) "সঠিক অ্যালার্ম সেটিংস খুলুন" else "Open Exact Alarm Settings") }
                        }
                    }
                }
            }

            item {
                LuxurySectionHeader(
                    title = if (isBn) "নোটিফিকেশন ইতিহাস" else "Notification History",
                    arabicSubtitle = "السجل"
                )
            }

            if (logs.isEmpty()) {
                item {
                    LuxuryCard(cornerRadius = 22.dp) {
                        Text(
                            text = if (isBn) "এখনো কোনো আযান বা সিঙ্ক লগ নেই।" else "No Azan or sync notifications logged yet.",
                            modifier = Modifier.padding(24.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(logs, key = { it.id }) { log ->
                    LuxuryCard(cornerRadius = 20.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(DeepEmerald),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (log.type == "SYNC") Icons.Outlined.Sync else Icons.Outlined.NotificationsActive,
                                    contentDescription = log.type,
                                    tint = ChampagneHighlight,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(log.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = if (isDark) SoftIvory else DeepEmerald)
                                Text(log.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(fmt.format(Date(log.timestamp)), fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, ok: Boolean, isBn: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SoftIvory.copy(alpha = 0.88f))
        GoldPillBadge(
            text = if (ok) (if (isBn) "চালু ✓" else "ACTIVE ✓") else (if (isBn) "সেটআপ প্রয়োজন" else "SETUP"),
            darkBg = true
        )
    }
}
