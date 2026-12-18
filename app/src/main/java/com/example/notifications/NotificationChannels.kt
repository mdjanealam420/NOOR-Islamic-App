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
    const val CHANNEL_ADHAN = "noor_prayer_adhan"
    const val CHANNEL_SYSTEM = "noor_prayer_system"
    const val CHANNEL_SILENT = "noor_prayer_silent"

    fun ensureCreated(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val chimeUri = Uri.parse("android.resource://${context.packageName}/${R.raw.noor_adhan_chime}")
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val adhanChannel = NotificationChannel(
            CHANNEL_ADHAN,
            "Adhan & Prayer Chime",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Prayer time alerts with gentle Adhan chime"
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

        nm.createNotificationChannel(adhanChannel)
        nm.createNotificationChannel(systemChannel)
        nm.createNotificationChannel(silentChannel)
    }
}
