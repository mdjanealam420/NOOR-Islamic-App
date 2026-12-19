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
import com.example.domain.prayer.PrayerCalculator
import com.example.i18n.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val prayerKey = intent.getStringExtra(EXTRA_PRAYER_KEY) ?: "fajr"
        val dateKey = intent.getStringExtra(EXTRA_DATE_KEY) ?: ""
        val prayerTimeMillis = intent.getLongExtra(EXTRA_TIME_MILLIS, 0L)
        val isPre = intent.getBooleanExtra(EXTRA_IS_PRE_REMINDER, false)
        val isDailyReminder = intent.getBooleanExtra(EXTRA_IS_DAILY_REMINDER, false)
        val preMinutes = intent.getIntExtra(EXTRA_PRE_MINUTES, 10)
        val notifId = intent.getIntExtra(EXTRA_REQUEST_CODE, 2001)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? NoorApplication
                val prefsRepo = app?.preferencesRepository ?: NoorPreferencesRepository(context)
                val prefs = prefsRepo.getSnapshot()
                NotificationChannels.ensureCreated(context)

                val dedupKey = "$dateKey|$prayerKey|$isPre|$isDailyReminder"
                if (dateKey.isNotEmpty() && prefs.lastFiredAlarmKeys.contains(dedupKey)) {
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
                    if (isDailyReminder) {
                        if (prefs.dailyReminderEnabled && hasPostPermission) {
                            val title = if (isBn) "দৈনিক ইসলামী স্মরণ — নূর আল-হিদায়াহ" else "Daily Islamic Reminder"
                            val body = if (isBn) {
                                "আজকের দোয়া, হাদীস ও যিকির পড়তে এবং সালাত ট্র্যাক করতে ট্যাপ করুন।"
                            } else {
                                "Tap to read today's authentic Dua, Hadith & track your Salah."
                            }
                            if (dateKey.isNotEmpty()) prefsRepo.markAlarmFired(dedupKey)
                            app?.noorRepository?.logNotification(title, body, "REMINDER")
                            postStandardNotification(context, notifId, NotificationChannels.CHANNEL_DAILY_REMINDER, title, body)
                        }
                    } else {
                        val prayerLabel = when (prayerKey) {
                            "fajr" -> if (isBn) "ফজর" else "Fajr"
                            "dhuhr" -> if (isBn) "যোহর" else "Dhuhr"
                            "asr" -> if (isBn) "আসর" else "Asr"
                            "maghrib" -> if (isBn) "মাগরিব" else "Maghrib"
                            else -> if (isBn) "ইশা" else "Isha"
                        }
                        val formattedTime = if (prayerTimeMillis > 0L) {
                            PrayerCalculator.formatTime(prayerTimeMillis, prefs.timezoneId, prefs.use24HourTime)
                        } else ""
                        val timeSuffix = if (formattedTime.isNotBlank()) " • $formattedTime" else ""

                        val title = if (isPre) {
                            if (isBn) "$prayerLabel-এর $preMinutes মিনিট বাকি$timeSuffix"
                            else "$prayerLabel in $preMinutes min$timeSuffix"
                        } else {
                            if (isBn) "$prayerLabel-এর ওয়াক্ত শুরু$timeSuffix"
                            else "$prayerLabel Prayer Time$timeSuffix"
                        }
                        val body = if (isBn) {
                            "${prefs.cityNameBn} • হাইয়্যা আলাস-সালাহ • নূর আল-হিদায়াহ"
                        } else {
                            "${prefs.cityNameEn} • Hayya 'alas-Salah • NOOR AL-HIDAYAH"
                        }

                        if (dateKey.isNotEmpty()) prefsRepo.markAlarmFired(dedupKey)

                        app?.noorRepository?.logNotification(
                            title = title,
                            body = body,
                            type = if (isPre) "REMINDER" else "AZAN"
                        )

                        var handledByService = false
                        if (!isPre && (prefs.soundMode == NotificationSoundMode.FULL_AZAN ||
                                prefs.soundMode == NotificationSoundMode.ADHAN_CHIME)
                        ) {
                            handledByService = AzanPlaybackService.start(
                                context = context,
                                title = title,
                                body = body,
                                useShortAzan = prefs.soundMode == NotificationSoundMode.ADHAN_CHIME
                            )
                        }

                        if (!handledByService && hasPostPermission) {
                            val channelId = when (prefs.soundMode) {
                                NotificationSoundMode.FULL_AZAN,
                                NotificationSoundMode.ADHAN_CHIME -> NotificationChannels.CHANNEL_ADHAN_CHIME
                                NotificationSoundMode.SYSTEM_SOUND -> NotificationChannels.CHANNEL_SYSTEM
                                NotificationSoundMode.SILENT -> NotificationChannels.CHANNEL_SILENT
                            }
                            postStandardNotification(context, notifId, channelId, title, body)
                        }
                    }
                }

                // Ensure tomorrow's prayers stay scheduled
                PrayerAlarmScheduler.rescheduleAll(context, prefsRepo)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun postStandardNotification(
        context: Context,
        notifId: Int,
        channelId: String,
        title: String,
        body: String
    ) {
        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_crescent)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notifId, notification)
    }

    companion object {
        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_DATE_KEY = "extra_date_key"
        const val EXTRA_TIME_MILLIS = "extra_time_millis"
        const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"
        const val EXTRA_IS_DAILY_REMINDER = "extra_is_daily_reminder"
        const val EXTRA_PRE_MINUTES = "extra_pre_minutes"
        const val EXTRA_REQUEST_CODE = "extra_request_code"
    }
}
