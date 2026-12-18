package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.NoorApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fires shortly after local midnight (00:00:05) to automatically refresh daily prayer times,
 * trigger AlAdhan API sync if connected, and reschedule all upcoming alarms for the new day.
 */
class MidnightRefreshReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? NoorApplication
                if (app != null) {
                    app.dailySyncManager.syncIfNeeded(force = false)
                    PrayerAlarmScheduler.rescheduleAll(context, app.preferencesRepository)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
