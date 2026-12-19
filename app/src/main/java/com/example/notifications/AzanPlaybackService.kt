package com.example.notifications

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Foreground MediaPlayback Service that plays either the full Azan recording (`noor_azan_full.mp3`)
 * or the short Adhan chime (`noor_adhan_chime.mp3`) asynchronously with a Stop action button.
 */
class AzanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopAzanAndSelf()
            return START_NOT_STICKY
        }

        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "Time for Salah"
        val body = intent?.getStringExtra(EXTRA_BODY) ?: "NOOR AL-HIDAYAH • Hayya 'alas-Salah"
        val useShortAzan = intent?.getBooleanExtra(EXTRA_USE_SHORT_AZAN, false) ?: false

        NotificationChannels.ensureCreated(this)

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, AzanPlaybackService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, NotificationChannels.CHANNEL_AZAN_SERVICE)
            .setSmallIcon(R.drawable.ic_notification_crescent)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_media_pause, "Stop Azan", stopIntent)
            .setAutoCancel(false)
            .build()

        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        runCatching {
            ServiceCompat.startForeground(this, NOTIF_ID, notification, fgsType)
        }.onFailure {
            stopSelf()
            return START_NOT_STICKY
        }

        playBundledAzan(useShortAzan)
        return START_NOT_STICKY
    }

    private fun playBundledAzan(useShortAzan: Boolean) {
        releasePlayer()
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "NoorAlHidayah:AzanWakeLock")
                .apply { acquire(3 * 60_000L) }

            val rawRes = if (useShortAzan) R.raw.noor_adhan_chime else R.raw.noor_azan_full
            val uri = Uri.parse("android.resource://$packageName/$rawRes")
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(applicationContext, uri)
                setOnPreparedListener { mp -> mp.start() }
                setOnCompletionListener { stopAzanAndSelf() }
                setOnErrorListener { _, _, _ ->
                    stopAzanAndSelf()
                    true
                }
                prepareAsync()
            }
        }.onFailure {
            stopAzanAndSelf()
        }
    }

    private fun releasePlayer() {
        runCatching {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        wakeLock = null
    }

    private fun stopAzanAndSelf() {
        releasePlayer()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        releasePlayer()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.example.action.PLAY_AZAN"
        const val ACTION_STOP = "com.example.action.STOP_AZAN"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_USE_SHORT_AZAN = "extra_use_short_azan"
        private const val NOTIF_ID = 7701

        fun start(context: Context, title: String, body: String, useShortAzan: Boolean = false): Boolean {
            val intent = Intent(context, AzanPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_USE_SHORT_AZAN, useShortAzan)
            }
            return runCatching {
                ContextCompat.startForegroundService(context, intent)
                true
            }.getOrDefault(false)
        }

        fun stop(context: Context) {
            val intent = Intent(context, AzanPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching {
                context.startService(intent)
            }
        }
    }
}
