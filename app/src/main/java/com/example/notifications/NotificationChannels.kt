package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import com.example.R

object NotificationChannels {
    const val CHANNEL_AZAN_SERVICE = "noor_azan_playback"
    const val CHANNEL_ADHAN_CHIME = "noor_prayer_adhan"
    const val CHANNEL_SYSTEM = "noor_prayer_system"
    const val CHANNEL_SILENT = "noor_prayer_silent"
    const val CHANNEL_DAILY_REMINDER = "noor_daily_reminder"
    const val CHANNEL_SYNC = "noor_prayer_sync"

    // Any obsolete channel IDs from earlier builds to safely clean up
    private val LEGACY_CHANNEL_IDS = listOf(
        "prayer_alerts",
        "azan_channel",
        "noor_prayer_alerts",
        "noor_azan_channel"
    )

    fun ensureCreated(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        LEGACY_CHANNEL_IDS.forEach { oldId ->
            runCatching { nm.deleteNotificationChannel(oldId) }
        }

        val chimeUri = Uri.parse("android.resource://${context.packageName}/${R.raw.noor_adhan_chime}")
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        // High-importance silent channel for the foreground service playing actual Azan audio
        val azanServiceChannel = NotificationChannel(
            CHANNEL_AZAN_SERVICE,
            "Full Azan Playback",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Displays active Azan audio playback with Stop button"
            setSound(null, null)
            enableVibration(true)
            setShowBadge(true)
        }

        val chimeChannel = NotificationChannel(
            CHANNEL_ADHAN_CHIME,
            "Prayer Short Azan / Chime",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Prayer time alerts with short Adhan chime"
            setSound(chimeUri, attrs)
            enableVibration(true)
        }

        val systemChannel = NotificationChannel(
            CHANNEL_SYSTEM,
            "Prayer Alerts (System Sound)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Prayer time alerts with default notification sound"
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), attrs)
            enableVibration(true)
        }

        val silentChannel = NotificationChannel(
            CHANNEL_SILENT,
            "Silent Prayer Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Silent prayer time reminders"
            setSound(null, null)
            enableVibration(false)
        }

        val dailyChannel = NotificationChannel(
            CHANNEL_DAILY_REMINDER,
            "Daily Islamic Reminder",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily authentic Dua & Hadith reminder"
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), attrs)
            enableVibration(false)
        }

        val syncChannel = NotificationChannel(
            CHANNEL_SYNC,
            "Prayer Data Sync",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Background daily timetable sync updates"
            setSound(null, null)
            enableVibration(false)
        }

        nm.createNotificationChannel(azanServiceChannel)
        nm.createNotificationChannel(chimeChannel)
        nm.createNotificationChannel(systemChannel)
        nm.createNotificationChannel(silentChannel)
        nm.createNotificationChannel(dailyChannel)
        nm.createNotificationChannel(syncChannel)
    }
}
