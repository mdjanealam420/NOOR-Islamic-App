package com.example.notifications

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.NoorApplication
import com.example.R
import com.example.data.local.NoorPreferencesRepository
import com.example.data.local.NotificationSoundMode
import com.example.i18n.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val prayerKey = intent.getStringExtra(EXTRA_PRAYER_KEY) ?: "fajr"
        val dateKey = intent.getStringExtra(EXTRA_DATE_KEY) ?: ""
        val isPre = intent.getBooleanExtra(EXTRA_IS_PRE_REMINDER, false)
        val preMinutes = intent.getIntExtra(EXTRA_PRE_MINUTES, 10)
        val notifId = intent.getIntExtra(EXTRA_REQUEST_CODE, 2001)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? NoorApplication
                val prefsRepo = app?.preferencesRepository ?: NoorPreferencesRepository(context)
                val prefs = prefsRepo.getSnapshot()
                NotificationChannels.ensureCreated(context)

                val dedupKey = "$dateKey|$prayerKey|$isPre"
                if (dateKey.isNotEmpty() && prefs.lastFiredAlarmKey == dedupKey) {
                    return@launch
                }

                val hasPostPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                        PackageManager.PERMISSION_GRANTED
                } else {
                    true
                }

                if (prefs.notificationsEnabled) {
                    val isBn = prefs.language == AppLanguage.BENGALI
                    val prayerLabel = when (prayerKey) {
                        "fajr" -> if (isBn) "ফজর" else "Fajr"
                        "dhuhr" -> if (isBn) "যোহর" else "Dhuhr"
                        "asr" -> if (isBn) "আসর" else "Asr"
                        "maghrib" -> if (isBn) "মাগরিব" else "Maghrib"
                        else -> if (isBn) "ইশা" else "Isha"
                    }

                    val title = if (isPre) {
                        if (isBn) "$prayerLabel-এর $preMinutes মিনিট বাকি"
                        else "$prayerLabel in $preMinutes minutes"
                    } else {
                        if (isBn) "$prayerLabel-এর ওয়াক্ত শুরু হয়েছে"
                        else "Time for $prayerLabel Prayer"
                    }
                    val body = if (isBn) {
                        "নূর আল-হিদায়াহ: ${prefs.cityNameBn} • সালাতের জন্য প্রস্তুত হোন"
                    } else {
                        "NOOR AL-HIDAYAH: ${prefs.cityNameEn} • Hayya 'alas-Salah"
                    }

                    if (dateKey.isNotEmpty()) {
                        prefsRepo.markAlarmFired(dedupKey)
                    }

                    app?.noorRepository?.logNotification(
                        title = title,
                        body = body,
                        type = if (isPre) "REMINDER" else "AZAN"
                    )

                    if (!isPre && prefs.soundMode == NotificationSoundMode.FULL_AZAN) {
                        AzanPlaybackService.start(context, title, body)
                    } else if (hasPostPermission) {
                        val channelId = when (prefs.soundMode) {
                            NotificationSoundMode.FULL_AZAN,
                            NotificationSoundMode.ADHAN_CHIME -> NotificationChannels.CHANNEL_ADHAN_CHIME
                            NotificationSoundMode.SYSTEM_SOUND -> NotificationChannels.CHANNEL_SYSTEM
                            NotificationSoundMode.SILENT -> NotificationChannels.CHANNEL_SILENT
                        }

                        val openIntent = PendingIntent.getActivity(
                            context,
                            0,
                            Intent(context, MainActivity::class.java),
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )

                        val notification = NotificationCompat.Builder(context, channelId)
                            .setSmallIcon(R.drawable.ic_launcher_foreground)
                            .setContentTitle(title)
                            .setContentText(body)
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setCategory(NotificationCompat.CATEGORY_REMINDER)
                            .setContentIntent(openIntent)
                            .setAutoCancel(true)
                            .build()

                        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        nm.notify(notifId, notification)
                    }
                }

                // Ensure tomorrow's prayers stay scheduled
                PrayerAlarmScheduler.rescheduleAll(context, prefsRepo)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_DATE_KEY = "extra_date_key"
        const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"
        const val EXTRA_PRE_MINUTES = "extra_pre_minutes"
        const val EXTRA_REQUEST_CODE = "extra_request_code"
    }
}
