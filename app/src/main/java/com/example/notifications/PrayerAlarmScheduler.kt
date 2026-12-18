package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.NoorApplication
import com.example.data.local.NoorPreferencesRepository
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerName
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object PrayerAlarmScheduler {

    private const val WORK_NAME = "noor_prayer_reschedule_work"
    private const val MIDNIGHT_REQ_CODE = 8900

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return am.canScheduleExactAlarms()
    }

    suspend fun rescheduleAll(context: Context, prefsRepo: NoorPreferencesRepository) {
        NotificationChannels.ensureCreated(context)
        val prefs = prefsRepo.getSnapshot()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val app = context.applicationContext as? NoorApplication

        // Cancel existing prayer & pre-reminder alarms first to prevent duplicates
        for (dayOffset in 0..1) {
            for (prayer in listOf(
                PrayerName.FAJR,
                PrayerName.DHUHR,
                PrayerName.ASR,
                PrayerName.MAGHRIB,
                PrayerName.ISHA
            )) {
                cancelAlarm(alarmManager, context, requestCodeFor(dayOffset, prayer, isPre = false))
                cancelAlarm(alarmManager, context, requestCodeFor(dayOffset, prayer, isPre = true))
            }
        }

        // Always keep midnight rollover alarm active
        scheduleMidnightRefresh(alarmManager, context, prefs.timezoneId)

        if (!prefs.notificationsEnabled) return

        val tz = TimeZone.getTimeZone(prefs.timezoneId)
        val nowMillis = System.currentTimeMillis()

        for (dayOffset in 0..1) {
            val cal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_MONTH, dayOffset)
            }
            val y = cal.get(Calendar.YEAR)
            val m = cal.get(Calendar.MONTH) + 1
            val d = cal.get(Calendar.DAY_OF_MONTH)
            val dateKey = String.format(Locale.ENGLISH, "%04d-%02d-%02d", y, m, d)

            val cached = app?.dailySyncManager?.getCachedDailyTimes(y, m, d, prefs)
            val times = cached ?: PrayerCalculator.calculateForDate(
                year = y,
                month = m,
                day = d,
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                timezoneId = prefs.timezoneId,
                method = prefs.calculationMethod,
                madhab = prefs.asrMadhab,
                offsets = prefs.offsets
            )

            for ((prayer, triggerMillis) in times.fiveObligatoryPrayers()) {
                if (!prefs.isPrayerNotifyEnabled(prayer)) continue

                if (triggerMillis > nowMillis + 5_000L) {
                    scheduleExactOrInexact(
                        alarmManager = alarmManager,
                        context = context,
                        triggerAtMillis = triggerMillis,
                        requestCode = requestCodeFor(dayOffset, prayer, isPre = false),
                        prayerName = prayer.key,
                        dateKey = dateKey,
                        isPreReminder = false,
                        preMinutes = 0
                    )
                }

                if (prefs.reminderBeforeMinutes > 0) {
                    val preMillis = triggerMillis - prefs.reminderBeforeMinutes * 60_000L
                    if (preMillis > nowMillis + 5_000L) {
                        scheduleExactOrInexact(
                            alarmManager = alarmManager,
                            context = context,
                            triggerAtMillis = preMillis,
                            requestCode = requestCodeFor(dayOffset, prayer, isPre = true),
                            prayerName = prayer.key,
                            dateKey = dateKey,
                            isPreReminder = true,
                            preMinutes = prefs.reminderBeforeMinutes
                        )
                    }
                }
            }
        }

        ensurePeriodicWorker(context)
    }

    private fun scheduleMidnightRefresh(
        alarmManager: AlarmManager,
        context: Context,
        timezoneId: String
    ) {
        val tz = TimeZone.getTimeZone(timezoneId)
        val nextMidnight = Calendar.getInstance(tz).apply {
            add(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 5)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val pi = PendingIntent.getBroadcast(
            context,
            MIDNIGHT_REQ_CODE,
            Intent(context, MidnightRefreshReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMidnight, pi)
    }

    private fun ensurePeriodicWorker(context: Context) {
        val request = PeriodicWorkRequestBuilder<PrayerRescheduleWorker>(12, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    private fun scheduleExactOrInexact(
        alarmManager: AlarmManager,
        context: Context,
        triggerAtMillis: Long,
        requestCode: Int,
        prayerName: String,
        dateKey: String,
        isPreReminder: Boolean,
        preMinutes: Int
    ) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_KEY, prayerName)
            putExtra(PrayerAlarmReceiver.EXTRA_DATE_KEY, dateKey)
            putExtra(PrayerAlarmReceiver.EXTRA_IS_PRE_REMINDER, isPreReminder)
            putExtra(PrayerAlarmReceiver.EXTRA_PRE_MINUTES, preMinutes)
            putExtra(PrayerAlarmReceiver.EXTRA_REQUEST_CODE, requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (canScheduleExactAlarms(context)) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun cancelAlarm(alarmManager: AlarmManager, context: Context, requestCode: Int) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun requestCodeFor(dayOffset: Int, prayer: PrayerName, isPre: Boolean): Int {
        return 1000 + dayOffset * 100 + prayer.ordinal * 2 + if (isPre) 1 else 0
    }
}

class PrayerRescheduleWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        PrayerAlarmScheduler.rescheduleAll(applicationContext, NoorPreferencesRepository(applicationContext))
        return Result.success()
    }
}
