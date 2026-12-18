package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

class QuranAudioService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_PAUSE_TOGGLE -> {
                QuranAudioHolder.manager?.togglePlayPause()
                val state = QuranAudioHolder.manager?.playbackState?.value
                startForeground(NOTIFICATION_ID, buildNotification(state?.title ?: "NOOR Quran", state?.isPlaying == true))
            }
            else -> {
                val title = intent?.getStringExtra(EXTRA_TITLE) ?: "NOOR Quran Recitation"
                val isPlaying = intent?.getBooleanExtra(EXTRA_IS_PLAYING, true) ?: true
                createChannel()
                startForeground(NOTIFICATION_ID, buildNotification(title, isPlaying))
            }
        }
        return START_NOT_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Quran Recitation Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background Quran audio playback controls"
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, isPlaying: Boolean): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val toggleIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, QuranAudioService::class.java).setAction(ACTION_PAUSE_TOGGLE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, QuranAudioService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(if (isPlaying) "Mishary Rashid Alafasy" else "Paused")
            .setContentIntent(openIntent)
            .setOngoing(isPlaying)
            .setSilent(true)
            .addAction(
                0,
                if (isPlaying) "Pause" else "Resume",
                toggleIntent
            )
            .addAction(0, "Stop", stopIntent)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "noor_quran_playback"
        const val NOTIFICATION_ID = 4401
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_IS_PLAYING = "extra_is_playing"
        const val ACTION_PAUSE_TOGGLE = "com.example.audio.PAUSE_TOGGLE"
        const val ACTION_STOP = "com.example.audio.STOP"

        fun updateNotification(context: Context, title: String, isPlaying: Boolean) {
            val intent = Intent(context, QuranAudioService::class.java).apply {
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_IS_PLAYING, isPlaying)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            context.startService(Intent(context, QuranAudioService::class.java).setAction(ACTION_STOP))
        }
    }
}

object QuranAudioHolder {
    var manager: QuranAudioManager? = null
}
