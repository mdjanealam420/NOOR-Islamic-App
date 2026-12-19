package com.example.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.NoorApplication
import com.example.data.local.CachedPrayerDayEntity
import com.example.data.local.NoorPreferencesRepository
import com.example.data.local.NoorRepository
import com.example.data.local.UserPreferences
import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.DailyPrayerTimes
import com.example.domain.prayer.PrayerCalculationMethod
import com.example.domain.prayer.PrayerOffsets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class SyncStatus(
    val isSyncing: Boolean = false,
    val lastError: String? = null,
    val lastSyncedMillis: Long = 0L,
    val sourceLabel: String = "Offline Astronomical Calculation"
)

class DailySyncManager(
    private val context: Context,
    private val repo: NoorRepository,
    private val prefsRepo: NoorPreferencesRepository
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val syncMutex = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var networkCallbackRegistered = false
    private var lastSyncedLocationSignature = ""

    private val _syncStatus = MutableStateFlow(SyncStatus())
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private val _syncCompletedVersion = MutableStateFlow(0)
    val syncCompletedVersion: StateFlow<Int> = _syncCompletedVersion.asStateFlow()

    fun locationSignature(prefs: UserPreferences): String {
        val latR = (prefs.latitude * 100.0).roundToInt()
        val lngR = (prefs.longitude * 100.0).roundToInt()
        return "$latR|$lngR|${prefs.calculationMethod.id}|${prefs.asrMadhab.alAdhanSchoolId}"
    }

    fun cacheKey(dateKey: String, prefs: UserPreferences): String =
        "$dateKey|${locationSignature(prefs)}"

    suspend fun getCachedDailyTimes(
        year: Int,
        month: Int,
        day: Int,
        prefs: UserPreferences
    ): DailyPrayerTimes? {
        val dateKey = String.format(Locale.ENGLISH, "%04d-%02d-%02d", year, month, day)
        val cached = repo.getCachedPrayerDay(cacheKey(dateKey, prefs)) ?: return null
        val offsets = prefs.offsets
        val tz = TimeZone.getTimeZone(prefs.timezoneId)
        val startCal = Calendar.getInstance(tz).apply {
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return DailyPrayerTimes(
            dateMillis = startCal.timeInMillis,
            fajrMillis = cached.fajrMillis + offsets.fajr * 60_000L,
            sunriseMillis = cached.sunriseMillis + offsets.sunrise * 60_000L,
            dhuhrMillis = cached.dhuhrMillis + offsets.dhuhr * 60_000L,
            asrMillis = cached.asrMillis + offsets.asr * 60_000L,
            sunsetMillis = cached.sunsetMillis + offsets.sunrise * 60_000L,
            maghribMillis = cached.maghribMillis + offsets.maghrib * 60_000L,
            ishaMillis = cached.ishaMillis + offsets.isha * 60_000L,
            timezoneId = prefs.timezoneId,
            sourceLabel = cached.source
        )
    }

    suspend fun syncIfNeeded(force: Boolean = false): Boolean = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            val prefs = prefsRepo.getSnapshot()
            val sig = locationSignature(prefs)
            val now = System.currentTimeMillis()
            val minIntervalMs = 15L * 60_000L

            if (!force && sig == lastSyncedLocationSignature &&
                prefs.lastSyncedMillis > 0L && (now - prefs.lastSyncedMillis) < minIntervalMs
            ) {
                _syncStatus.value = SyncStatus(
                    isSyncing = false,
                    lastError = null,
                    lastSyncedMillis = prefs.lastSyncedMillis,
                    sourceLabel = prefs.lastSyncedSource
                )
                return@withLock true
            }

            _syncStatus.value = _syncStatus.value.copy(isSyncing = true, lastError = null)

            val tz = TimeZone.getTimeZone(prefs.timezoneId)
            val cal = Calendar.getInstance(tz)
            val curYear = cal.get(Calendar.YEAR)
            val curMonth = cal.get(Calendar.MONTH) + 1
            cal.add(Calendar.MONTH, 1)
            val nextYear = cal.get(Calendar.YEAR)
            val nextMonth = cal.get(Calendar.MONTH) + 1

            var fetchedCount = 0
            var errorMsg: String? = null
            try {
                val month1 = fetchMonthCalendar(curYear, curMonth, prefs, now)
                val month2 = runCatching { fetchMonthCalendar(nextYear, nextMonth, prefs, now) }
                    .getOrDefault(emptyList())
                val allDays = month1 + month2
                if (allDays.isNotEmpty()) {
                    repo.saveCachedPrayerDays(allDays)
                    fetchedCount = allDays.size
                    lastSyncedLocationSignature = sig
                    val label = "AlAdhan API (${prefs.cityNameEn})"
                    prefsRepo.recordSyncMeta(now, label)
                    _syncStatus.value = SyncStatus(
                        isSyncing = false,
                        lastError = null,
                        lastSyncedMillis = now,
                        sourceLabel = label
                    )
                    _syncCompletedVersion.value += 1
                    if (force) {
                        repo.logNotification(
                            title = "Prayer Times Updated",
                            body = "Synced $fetchedCount days from AlAdhan API for ${prefs.cityNameEn}.",
                            type = "SYNC"
                        )
                    }
                } else {
                    errorMsg = "Empty API response; using offline calculation."
                }
            } catch (e: Exception) {
                errorMsg = e.localizedMessage ?: "Network unavailable; using offline calculation."
            }

            if (fetchedCount == 0) {
                _syncStatus.value = SyncStatus(
                    isSyncing = false,
                    lastError = errorMsg,
                    lastSyncedMillis = prefs.lastSyncedMillis,
                    sourceLabel = if (prefs.lastSyncedMillis > 0L) {
                        prefs.lastSyncedSource
                    } else {
                        "Offline Astronomical Calculation"
                    }
                )
            }
            fetchedCount > 0
        }
    }

    private fun fetchMonthCalendar(
        year: Int,
        month: Int,
        prefs: UserPreferences,
        fetchedAt: Long
    ): List<CachedPrayerDayEntity> {
        val encodedTz = java.net.URLEncoder.encode(prefs.timezoneId, "UTF-8")
        val url = String.format(
            Locale.ENGLISH,
            "https://api.aladhan.com/v1/calendar/%d/%d?latitude=%.4f&longitude=%.4f&method=%d&school=%d&timezonestring=%s",
            year,
            month,
            prefs.latitude,
            prefs.longitude,
            prefs.calculationMethod.alAdhanMethodId,
            prefs.asrMadhab.alAdhanSchoolId,
            encodedTz
        )
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "NoorAlHidayahAndroid/2.0")
            .build()

        client.newCall(req).execute().use { response ->
            if (!response.isSuccessful) error("HTTP ${response.code}")
            val bodyStr = response.body?.string() ?: error("Empty body")
            val root = JSONObject(bodyStr)
            val dataArr = root.optJSONArray("data") ?: return emptyList()
            val tz = TimeZone.getTimeZone(prefs.timezoneId)
            val sig = locationSignature(prefs)
            val results = ArrayList<CachedPrayerDayEntity>(dataArr.length())

            for (i in 0 until dataArr.length()) {
                val dayObj = dataArr.optJSONObject(i) ?: continue
                val timings = dayObj.optJSONObject("timings") ?: continue
                val dateObj = dayObj.optJSONObject("date") ?: continue
                val greg = dateObj.optJSONObject("gregorian") ?: continue
                val hijri = dateObj.optJSONObject("hijri") ?: continue

                val gDay = greg.optString("day").toIntOrNull() ?: continue
                val gMonth = greg.optJSONObject("month")?.optInt("number") ?: month
                val gYear = greg.optString("year").toIntOrNull() ?: year
                val dateKey = String.format(Locale.ENGLISH, "%04d-%02d-%02d", gYear, gMonth, gDay)

                val hDay = hijri.optString("day").toIntOrNull() ?: 1
                val hMonth = hijri.optJSONObject("month")?.optInt("number") ?: 1
                val hYear = hijri.optString("year").toIntOrNull() ?: 1448

                fun parseTiming(key: String): Long? {
                    val raw = timings.optString(key, "").substringBefore(" ").trim()
                    val parts = raw.split(":")
                    if (parts.size < 2) return null
                    val hh = parts[0].toIntOrNull() ?: return null
                    val mm = parts[1].toIntOrNull() ?: return null
                    val c = Calendar.getInstance(tz).apply {
                        set(Calendar.YEAR, gYear)
                        set(Calendar.MONTH, gMonth - 1)
                        set(Calendar.DAY_OF_MONTH, gDay)
                        set(Calendar.HOUR_OF_DAY, hh)
                        set(Calendar.MINUTE, mm)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    return c.timeInMillis
                }

                val fajr = parseTiming("Fajr") ?: continue
                val sunrise = parseTiming("Sunrise") ?: continue
                val dhuhr = parseTiming("Dhuhr") ?: continue
                val asr = parseTiming("Asr") ?: continue
                val sunset = parseTiming("Sunset") ?: parseTiming("Maghrib") ?: continue
                val maghrib = parseTiming("Maghrib") ?: sunset
                val isha = parseTiming("Isha") ?: continue

                results.add(
                    CachedPrayerDayEntity(
                        cacheKey = "$dateKey|$sig",
                        dateKey = dateKey,
                        fajrMillis = fajr,
                        sunriseMillis = sunrise,
                        dhuhrMillis = dhuhr,
                        asrMillis = asr,
                        sunsetMillis = sunset,
                        maghribMillis = maghrib,
                        ishaMillis = isha,
                        hijriDay = hDay,
                        hijriMonth = hMonth,
                        hijriYear = hYear,
                        source = "AlAdhan API",
                        fetchedAt = fetchedAt
                    )
                )
            }
            return results
        }
    }

    fun registerNetworkCallback() {
        if (networkCallbackRegistered) return
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val req = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching {
            cm.registerNetworkCallback(req, object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    scope.launch {
                        val synced = syncIfNeeded(force = false)
                        if (synced) {
                            com.example.notifications.PrayerAlarmScheduler.rescheduleAll(
                                context,
                                prefsRepo
                            )
                        }
                    }
                }
            })
            networkCallbackRegistered = true
        }
    }

    fun schedulePeriodicWork() {
        val work = PeriodicWorkRequestBuilder<DailyPrayerSyncWorker>(6, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "noor_daily_api_sync",
            ExistingPeriodicWorkPolicy.KEEP,
            work
        )
    }
}

class DailyPrayerSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? NoorApplication ?: return Result.success()
        val ok = app.dailySyncManager.syncIfNeeded(force = false)
        if (ok) {
            com.example.notifications.PrayerAlarmScheduler.rescheduleAll(
                applicationContext,
                app.preferencesRepository
            )
        }
        return Result.success()
    }
}
