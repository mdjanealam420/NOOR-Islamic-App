package com.example.ui

import android.annotation.SuppressLint
import android.app.Application
import android.location.Geocoder
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NoorApplication
import com.example.audio.AudioPlaybackState
import com.example.data.assets.AsmaNameItem
import com.example.data.assets.CityOption
import com.example.data.assets.DuaItem
import com.example.data.assets.HadithItem
import com.example.data.assets.HolidayItem
import com.example.data.assets.SurahItem
import com.example.data.local.NotificationLogEntity
import com.example.data.local.NotificationSoundMode
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.SalahRecordEntity
import com.example.data.local.TasbihHistoryEntity
import com.example.data.local.TasbihStateEntity
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.data.sync.SyncStatus
import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.DailyPrayerTimes
import com.example.domain.prayer.HijriCalendarEngine
import com.example.domain.prayer.HijriDate
import com.example.domain.prayer.PrayerCalculationMethod
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.prayer.PrayerName
import com.example.domain.prayer.PrayerStatusInfo
import com.example.domain.qibla.CompassReading
import com.example.domain.qibla.CompassSensorManager
import com.example.domain.qibla.QiblaCalculator
import com.example.i18n.AppLanguage
import com.example.notifications.AzanPlaybackService
import com.example.notifications.PrayerAlarmScheduler
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

data class PrayerDashboardState(
    val nowMillis: Long,
    val yesterdayTimes: DailyPrayerTimes,
    val todayTimes: DailyPrayerTimes,
    val tomorrowTimes: DailyPrayerTimes,
    val status: PrayerStatusInfo,
    val hijriDate: HijriDate,
    val qiblaBearing: Double,
    val distanceToKaabaKm: Double
)

enum class LocationStatusKind {
    IDLE, LOCATING, PERMISSION_DENIED, SERVICES_OFF, SUCCESS, FALLBACK_MANUAL
}

data class LocationUiState(
    val kind: LocationStatusKind = LocationStatusKind.IDLE,
    val message: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class NoorViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as NoorApplication
    private val prefsRepo = app.preferencesRepository
    private val contentRepo = app.bundledContentRepository
    private val repo = app.noorRepository
    private val syncManager = app.dailySyncManager
    val audioManager = app.audioManager
    private val compassManager = CompassSensorManager(application)

    val prefs: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserPreferences()
    )

    val syncStatus: StateFlow<SyncStatus> = syncManager.syncStatus

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _cachedDaysVersion = MutableStateFlow(0)
    private var cachedToday: DailyPrayerTimes? = null
    private var cachedTomorrow: DailyPrayerTimes? = null
    private var cachedYesterday: DailyPrayerTimes? = null
    private var cachedSignature: String = ""
    private var lastObservedDateKey: String = ""

    private val _surahs = MutableStateFlow<List<SurahItem>>(emptyList())
    val surahs: StateFlow<List<SurahItem>> = _surahs.asStateFlow()

    private val _duas = MutableStateFlow<List<DuaItem>>(emptyList())
    val duas: StateFlow<List<DuaItem>> = _duas.asStateFlow()

    private val _hadiths = MutableStateFlow<List<HadithItem>>(emptyList())
    val hadiths: StateFlow<List<HadithItem>> = _hadiths.asStateFlow()

    private val _holidays = MutableStateFlow<List<HolidayItem>>(emptyList())
    val holidays: StateFlow<List<HolidayItem>> = _holidays.asStateFlow()

    private val _asmaNames = MutableStateFlow<List<AsmaNameItem>>(emptyList())
    val asmaNames: StateFlow<List<AsmaNameItem>> = _asmaNames.asStateFlow()

    private val _cities = MutableStateFlow<List<CityOption>>(emptyList())
    val cities: StateFlow<List<CityOption>> = _cities.asStateFlow()

    private val _locationStatusMessage = MutableStateFlow<String?>(null)
    val locationStatusMessage: StateFlow<String?> = _locationStatusMessage.asStateFlow()

    private val _locationUiState = MutableStateFlow(LocationUiState())
    val locationUiState: StateFlow<LocationUiState> = _locationUiState.asStateFlow()

    val todaySalah: StateFlow<SalahRecordEntity> = repo.observeSalahForToday().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        SalahRecordEntity(repo.todayDateKey())
    )

    val allSalahRecords: StateFlow<List<SalahRecordEntity>> = repo.observeAllSalahRecords().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val missedSalah: StateFlow<Map<String, Int>> = repo.observeMissedSalah().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyMap()
    )

    val notificationLogs: StateFlow<List<NotificationLogEntity>> = repo.observeNotificationLogs().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val tasbihStates: StateFlow<List<TasbihStateEntity>> = repo.observeTasbihStates().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val tasbihHistory: StateFlow<List<TasbihHistoryEntity>> = repo.observeTasbihHistory().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val todayTasbihTotal: StateFlow<Int> = repo.observeTodayTasbihTotal().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0
    )

    val quranBookmarks: StateFlow<List<QuranBookmarkEntity>> = repo.observeQuranBookmarks().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val favoriteSurahs: StateFlow<Set<String>> = repo.observeFavorites("SURAH").stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptySet()
    )

    val favoriteDuas: StateFlow<Set<String>> = repo.observeFavorites("DUA").stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptySet()
    )

    val favoriteNames99: StateFlow<Set<String>> = repo.observeFavorites("NAME99").stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptySet()
    )

    val duaReadCounts: StateFlow<Map<String, Int>> = repo.observeDuaReadCounts().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyMap()
    )

    val audioState: StateFlow<AudioPlaybackState> = audioManager.playbackState
    val downloadedSurahs: StateFlow<Set<Int>> = audioManager.downloadedSurahs
    val downloadProgress: StateFlow<Map<Int, Float>> = audioManager.downloadProgress

    val compassReading: StateFlow<CompassReading> = prefs.flatMapLatest { p ->
        compassManager.observeAzimuth(p.latitude, p.longitude)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        CompassReading(0f, com.example.domain.qibla.CompassAccuracy.MEDIUM, true)
    )

    val dashboardState: StateFlow<PrayerDashboardState> = combine(
        prefs,
        _nowMillis,
        _cachedDaysVersion
    ) { p, now, _ ->
        computeDashboard(p, now)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        computeDashboard(UserPreferences(), System.currentTimeMillis())
    )

    init {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val allS = contentRepo.getAllSurahs()
                val allD = contentRepo.getDuas()
                val allH = contentRepo.getDailyHadiths()
                val allHol = contentRepo.getBangladeshHolidays()
                val allNames = contentRepo.getAsmaUlHusna()
                val allCities = contentRepo.getCities()
                _surahs.value = allS
                _duas.value = allD
                _hadiths.value = allH
                _holidays.value = allHol
                _asmaNames.value = allNames
                _cities.value = allCities
            }
        }
        viewModelScope.launch {
            prefs.collect { p ->
                loadCachedPrayerWindow(p, System.currentTimeMillis())
            }
        }
        viewModelScope.launch {
            syncManager.syncCompletedVersion.collect { version ->
                if (version > 0) {
                    loadCachedPrayerWindow(prefs.value, System.currentTimeMillis())
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                val p = prefs.value
                val todayKey = dateKeyFor(now, p.timezoneId)
                if (lastObservedDateKey.isNotEmpty() && todayKey != lastObservedDateKey) {
                    lastObservedDateKey = todayKey
                    onDayRollover()
                } else if (lastObservedDateKey.isEmpty()) {
                    lastObservedDateKey = todayKey
                }
                val delayMs = (1000L - (now % 1000L) + 15L).coerceIn(100L, 1020L)
                delay(delayMs)
            }
        }
    }

    private fun dateKeyFor(millis: Long, timezoneId: String): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timezoneId)).apply { timeInMillis = millis }
        return String.format(
            Locale.ENGLISH,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun onDayRollover() {
        viewModelScope.launch {
            syncManager.syncIfNeeded(force = false)
            loadCachedPrayerWindow(prefs.value, System.currentTimeMillis())
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    fun onAppForeground() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            _nowMillis.value = now
            syncManager.syncIfNeeded(force = false)
            loadCachedPrayerWindow(prefs.value, now)
        }
    }

    fun refreshNow() {
        viewModelScope.launch {
            syncManager.syncIfNeeded(force = true)
            loadCachedPrayerWindow(prefs.value, System.currentTimeMillis())
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    private suspend fun loadCachedPrayerWindow(p: UserPreferences, now: Long) {
        val tz = TimeZone.getTimeZone(p.timezoneId)
        val calToday = Calendar.getInstance(tz).apply { timeInMillis = now }
        val calYesterday = (calToday.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -1) }
        val calTomorrow = (calToday.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }

        val sig = "${syncManager.locationSignature(p)}|${dateKeyFor(now, p.timezoneId)}|${p.offsets}"
        val y = syncManager.getCachedDailyTimes(
            calYesterday.get(Calendar.YEAR),
            calYesterday.get(Calendar.MONTH) + 1,
            calYesterday.get(Calendar.DAY_OF_MONTH),
            p
        )
        val t = syncManager.getCachedDailyTimes(
            calToday.get(Calendar.YEAR),
            calToday.get(Calendar.MONTH) + 1,
            calToday.get(Calendar.DAY_OF_MONTH),
            p
        )
        val tm = syncManager.getCachedDailyTimes(
            calTomorrow.get(Calendar.YEAR),
            calTomorrow.get(Calendar.MONTH) + 1,
            calTomorrow.get(Calendar.DAY_OF_MONTH),
            p
        )
        cachedYesterday = y
        cachedToday = t
        cachedTomorrow = tm
        cachedSignature = sig
        _cachedDaysVersion.value += 1
    }

    private fun computeDashboard(p: UserPreferences, now: Long): PrayerDashboardState {
        val tz = TimeZone.getTimeZone(p.timezoneId)
        val calToday = Calendar.getInstance(tz).apply { timeInMillis = now }
        val calYesterday = (calToday.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -1) }
        val calTomorrow = (calToday.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }

        val sig = "${syncManager.locationSignature(p)}|${dateKeyFor(now, p.timezoneId)}|${p.offsets}"
        val useCache = sig == cachedSignature

        val yesterdayTimes = (if (useCache) cachedYesterday else null) ?: PrayerCalculator.calculateForDate(
            year = calYesterday.get(Calendar.YEAR),
            month = calYesterday.get(Calendar.MONTH) + 1,
            day = calYesterday.get(Calendar.DAY_OF_MONTH),
            latitude = p.latitude,
            longitude = p.longitude,
            timezoneId = p.timezoneId,
            method = p.calculationMethod,
            madhab = p.asrMadhab,
            offsets = p.offsets
        )
        val todayTimes = (if (useCache) cachedToday else null) ?: PrayerCalculator.calculateForDate(
            year = calToday.get(Calendar.YEAR),
            month = calToday.get(Calendar.MONTH) + 1,
            day = calToday.get(Calendar.DAY_OF_MONTH),
            latitude = p.latitude,
            longitude = p.longitude,
            timezoneId = p.timezoneId,
            method = p.calculationMethod,
            madhab = p.asrMadhab,
            offsets = p.offsets
        )
        val tomorrowTimes = (if (useCache) cachedTomorrow else null) ?: PrayerCalculator.calculateForDate(
            year = calTomorrow.get(Calendar.YEAR),
            month = calTomorrow.get(Calendar.MONTH) + 1,
            day = calTomorrow.get(Calendar.DAY_OF_MONTH),
            latitude = p.latitude,
            longitude = p.longitude,
            timezoneId = p.timezoneId,
            method = p.calculationMethod,
            madhab = p.asrMadhab,
            offsets = p.offsets
        )
        val status = PrayerCalculator.computeStatus(now, todayTimes, tomorrowTimes, yesterdayTimes)
        val hijri = HijriCalendarEngine.gregorianToHijri(now, p.timezoneId, p.hijriOffsetDays)
        val bearing = QiblaCalculator.calculateBearingDegrees(p.latitude, p.longitude)
        val dist = QiblaCalculator.distanceToKaabaKm(p.latitude, p.longitude)

        return PrayerDashboardState(
            nowMillis = now,
            yesterdayTimes = yesterdayTimes,
            todayTimes = todayTimes,
            tomorrowTimes = tomorrowTimes,
            status = status,
            hijriDate = hijri,
            qiblaBearing = bearing,
            distanceToKaabaKm = dist
        )
    }

    fun getMonthlyTimetable(year: Int, month: Int): List<DailyPrayerTimes> {
        val p = prefs.value
        return PrayerCalculator.calculateMonthlyTimetable(
            year = year,
            month = month,
            latitude = p.latitude,
            longitude = p.longitude,
            timezoneId = p.timezoneId,
            method = p.calculationMethod,
            madhab = p.asrMadhab,
            offsets = p.offsets
        )
    }

    suspend fun getMonthlyTimetableWithCache(year: Int, month: Int): List<DailyPrayerTimes> {
        val p = prefs.value
        val tz = TimeZone.getTimeZone(p.timezoneId)
        val cal = Calendar.getInstance(tz).apply { set(year, month - 1, 1) }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..daysInMonth).map { day ->
            syncManager.getCachedDailyTimes(year, month, day, p) ?: PrayerCalculator.calculateForDate(
                year = year,
                month = month,
                day = day,
                latitude = p.latitude,
                longitude = p.longitude,
                timezoneId = p.timezoneId,
                method = p.calculationMethod,
                madhab = p.asrMadhab,
                offsets = p.offsets
            )
        }
    }

    fun dailyHadith(nowMillis: Long): HadithItem? {
        val list = _hadiths.value
        if (list.isEmpty()) return null
        val dayOfYear = Calendar.getInstance(TimeZone.getTimeZone(prefs.value.timezoneId)).apply {
            timeInMillis = nowMillis
        }.get(Calendar.DAY_OF_YEAR)
        return list[dayOfYear % list.size]
    }

    fun dailyDua(nowMillis: Long): DuaItem? {
        val list = _duas.value
        if (list.isEmpty()) return null
        val dayOfYear = Calendar.getInstance(TimeZone.getTimeZone(prefs.value.timezoneId)).apply {
            timeInMillis = nowMillis
        }.get(Calendar.DAY_OF_YEAR)
        return list[dayOfYear % list.size]
    }

    fun testAzan() {
        val isBn = prefs.value.language == AppLanguage.BENGALI
        val title = if (isBn) "আযান পরীক্ষা (নূর আল-হিদায়াহ)" else "Test Azan (NOOR AL-HIDAYAH)"
        val body = if (isBn) "পূর্ণাঙ্গ আযান অডিও চলছে • বন্ধ করতে ট্যাপ করুন" else "Full Azan audio playing • Tap Stop to end"
        viewModelScope.launch {
            repo.logNotification(title, body, "AZAN")
        }
        AzanPlaybackService.start(app, title, body, useShortAzan = false)
    }

    fun testShortAzan() {
        val isBn = prefs.value.language == AppLanguage.BENGALI
        val title = if (isBn) "সংক্ষিপ্ত আযান পরীক্ষা" else "Short Azan Test"
        val body = if (isBn) "আযান চাইম অডিও চলছে" else "Short Adhan chime playing"
        viewModelScope.launch {
            repo.logNotification(title, body, "REMINDER")
        }
        AzanPlaybackService.start(app, title, body, useShortAzan = true)
    }

    fun stopAzan() {
        AzanPlaybackService.stop(app)
    }

    fun clearNotificationLogs() {
        viewModelScope.launch { repo.clearNotificationLogs() }
    }

    fun adjustMissedSalah(prayerKey: String, delta: Int) {
        viewModelScope.launch { repo.adjustMissedSalah(prayerKey, delta) }
    }

    @SuppressLint("MissingPermission")
    fun detectGpsLocation() {
        val isBn = prefs.value.language == AppLanguage.BENGALI
        val hasFine = androidx.core.content.ContextCompat.checkSelfPermission(
            app, android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val hasCoarse = androidx.core.content.ContextCompat.checkSelfPermission(
            app, android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            val msg = if (isBn) "লোকেশন অনুমতি দেওয়া হয়নি। ম্যানুয়াল শহর (${prefs.value.cityNameBn}) ব্যবহৃত হচ্ছে।"
            else "Location permission denied. Using ${prefs.value.cityNameEn}."
            _locationStatusMessage.value = msg
            _locationUiState.value = LocationUiState(LocationStatusKind.PERMISSION_DENIED, msg)
            return
        }

        val lm = app.getSystemService(android.content.Context.LOCATION_SERVICE) as? android.location.LocationManager
        val gpsEnabled = runCatching { lm?.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ?: false }.getOrDefault(false)
        val netEnabled = runCatching { lm?.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER) ?: false }.getOrDefault(false)

        if (!gpsEnabled && !netEnabled) {
            val msg = if (isBn) "ডিভাইসের লোকেশন (GPS) বন্ধ আছে। চালু করুন অথবা ম্যানুয়াল শহর ব্যবহার করুন।"
            else "Device Location (GPS) is turned off. Turn it on or pick a city manually."
            _locationStatusMessage.value = msg
            _locationUiState.value = LocationUiState(LocationStatusKind.SERVICES_OFF, msg)
            return
        }

        viewModelScope.launch {
            val locatingMsg = if (isBn) "লোকেশন নির্ণয় করা হচ্ছে..." else "Locating via GPS / Network..."
            _locationStatusMessage.value = locatingMsg
            _locationUiState.value = LocationUiState(LocationStatusKind.LOCATING, locatingMsg)

            val fused = LocationServices.getFusedLocationProviderClient(app)
            val priority = if (hasFine) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY
            val cts = CancellationTokenSource()

            var location: android.location.Location? = kotlinx.coroutines.withTimeoutOrNull(10_000L) {
                suspendCancellableCoroutine { cont ->
                    cont.invokeOnCancellation { cts.cancel() }
                    fused.getCurrentLocation(priority, cts.token)
                        .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }
            }

            // Fast fallback #1: Fused lastLocation
            if (location == null) {
                location = kotlinx.coroutines.withTimeoutOrNull(3_000L) {
                    suspendCancellableCoroutine { cont ->
                        fused.lastLocation
                            .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                    }
                }
            }

            // Fast fallback #2: Android LocationManager last known location (Network or GPS)
            if (location == null && lm != null) {
                location = runCatching {
                    val netLoc = if (netEnabled) lm.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER) else null
                    val gpsLoc = if (gpsEnabled && hasFine) lm.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER) else null
                    when {
                        gpsLoc != null && netLoc != null -> if (gpsLoc.time >= netLoc.time) gpsLoc else netLoc
                        gpsLoc != null -> gpsLoc
                        else -> netLoc
                    }
                }.getOrNull()
            }

            if (location != null) {
                val tzId = TimeZone.getDefault().id
                val cityLabel = resolveCityName(location.latitude, location.longitude)
                prefsRepo.setLocation(
                    cityEn = cityLabel,
                    cityBn = cityLabel,
                    lat = location.latitude,
                    lng = location.longitude,
                    timezoneId = tzId,
                    useGps = true
                )
                syncManager.syncIfNeeded(force = true)
                PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
                val okMsg = if (isBn) "GPS আপডেট হয়েছে: $cityLabel" else "Updated via GPS: $cityLabel"
                _locationStatusMessage.value = okMsg
                _locationUiState.value = LocationUiState(LocationStatusKind.SUCCESS, okMsg)
            } else {
                val fallbackMsg = if (isBn) "দুর্বল GPS সিগন্যাল — ${prefs.value.cityNameBn} ম্যানুয়াল শহর ব্যবহৃত হচ্ছে। খোলা জায়গায় আবার চেষ্টা করুন।"
                else "Weak GPS signal indoors — using ${prefs.value.cityNameEn}. Retry outdoors or select city."
                _locationStatusMessage.value = fallbackMsg
                _locationUiState.value = LocationUiState(LocationStatusKind.FALLBACK_MANUAL, fallbackMsg)
            }
        }
    }

    private suspend fun resolveCityName(lat: Double, lng: Double): String {
        val fallback = String.format(Locale.ENGLISH, "%.2f°, %.2f°", lat, lng)
        return runCatching {
            val geocoder = Geocoder(app, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine<String?> { cont ->
                    geocoder.getFromLocation(lat, lng, 1) { addresses ->
                        val addr = addresses.firstOrNull()
                        val name = addr?.locality ?: addr?.adminArea
                        if (cont.isActive) cont.resume(name)
                    }
                }
            } else {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    val list = geocoder.getFromLocation(lat, lng, 1)
                    list?.firstOrNull()?.locality ?: list?.firstOrNull()?.adminArea
                }
            }
        }.getOrNull() ?: fallback
    }

    fun clearLocationStatus() {
        _locationStatusMessage.value = null
    }

    fun selectCity(city: CityOption) {
        viewModelScope.launch {
            prefsRepo.setLocation(
                cityEn = city.nameEn,
                cityBn = city.nameBn,
                lat = city.lat,
                lng = city.lng,
                timezoneId = city.tz,
                useGps = false
            )
            prefsRepo.setCalculationMethod(PrayerCalculationMethod.fromId(city.defaultMethodId))
            syncManager.syncIfNeeded(force = true)
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(language) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setQuranNightMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setQuranNightMode(enabled) }
    }

    fun setCalculationMethod(method: PrayerCalculationMethod) {
        viewModelScope.launch {
            prefsRepo.setCalculationMethod(method)
            syncManager.syncIfNeeded(force = true)
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    fun setAsrMadhab(madhab: AsrMadhab) {
        viewModelScope.launch {
            prefsRepo.setAsrMadhab(madhab)
            syncManager.syncIfNeeded(force = true)
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    fun setHijriOffset(days: Int) {
        viewModelScope.launch { prefsRepo.setHijriOffset(days) }
    }

    fun setPrayerOffset(prayer: PrayerName, minutes: Int) {
        viewModelScope.launch {
            prefsRepo.setPrayerOffset(prayer, minutes)
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    fun setShowLocalJamaat(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowLocalJamaat(enabled) }
    }

    fun setLocalJamaatTime(prayer: PrayerName, minutesOfDay: Int) {
        viewModelScope.launch { prefsRepo.setLocalJamaatTime(prayer, minutesOfDay) }
    }

    fun setDailyReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDailyReminderEnabled(enabled)
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    fun setSelectedReciterId(reciterId: String) {
        viewModelScope.launch { prefsRepo.setSelectedReciterId(reciterId) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setNotificationsEnabled(enabled)
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    fun setPrayerNotify(prayer: PrayerName, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPrayerNotify(prayer, enabled)
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    fun setReminderBeforeMinutes(minutes: Int) {
        viewModelScope.launch {
            prefsRepo.setReminderBeforeMinutes(minutes)
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    fun setSoundMode(mode: NotificationSoundMode) {
        viewModelScope.launch {
            prefsRepo.setSoundMode(mode)
            PrayerAlarmScheduler.rescheduleAll(app, prefsRepo)
        }
    }

    fun setUse24Hour(use24: Boolean) {
        viewModelScope.launch { prefsRepo.setUse24Hour(use24) }
    }

    fun setRamadanMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setRamadanMode(enabled) }
    }

    fun updateQuranTypography(
        arabicSp: Float,
        bnPronSp: Float,
        bnTransSp: Float,
        showBnPron: Boolean,
        showBnTrans: Boolean,
        showEnTrans: Boolean
    ) {
        viewModelScope.launch {
            prefsRepo.setQuranTypography(arabicSp, bnPronSp, bnTransSp, showBnPron, showBnTrans, showEnTrans)
        }
    }

    fun saveLastRead(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { prefsRepo.setLastReadPosition(surahNumber, ayahNumber) }
    }

    fun toggleTodaySalah(prayer: PrayerName) {
        viewModelScope.launch { repo.toggleSalah(repo.todayDateKey(), prayer) }
    }

    fun toggleSalahForDate(dateKey: String, prayer: PrayerName) {
        viewModelScope.launch { repo.toggleSalah(dateKey, prayer) }
    }

    fun toggleTodayFasting() {
        viewModelScope.launch { repo.toggleRamadanFasting(repo.todayDateKey()) }
    }

    fun incrementTasbih(dhikrId: String, onTargetReached: () -> Unit) {
        viewModelScope.launch {
            val hit = repo.incrementTasbih(dhikrId)
            if (hit) onTargetReached()
        }
    }

    fun undoTasbih(dhikrId: String) {
        viewModelScope.launch { repo.undoTasbih(dhikrId) }
    }

    fun resetTasbih(dhikrId: String) {
        viewModelScope.launch { repo.resetTasbih(dhikrId) }
    }

    fun setTasbihTarget(dhikrId: String, target: Int) {
        viewModelScope.launch { repo.setTasbihTarget(dhikrId, target) }
    }

    fun addCustomDhikr(title: String, arabic: String, target: Int, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val id = repo.addCustomDhikr(title, arabic, target)
            onCreated(id)
        }
    }

    fun toggleQuranBookmark(surah: SurahItem, ayahNumber: Int, arabicPreview: String, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            repo.toggleQuranBookmark(
                surahNumber = surah.number,
                ayahNumber = ayahNumber,
                surahNameEn = surah.englishName,
                surahNameBn = surah.bengaliName,
                arabicPreview = arabicPreview,
                currentlyBookmarked = currentlyBookmarked
            )
        }
    }

    fun toggleFavorite(type: String, itemId: String, title: String, currentlyFavorite: Boolean) {
        viewModelScope.launch { repo.toggleFavorite(type, itemId, title, currentlyFavorite) }
    }

    fun incrementDuaRead(duaId: String) {
        viewModelScope.launch { repo.incrementDuaReadCount(duaId) }
    }

    suspend fun exportBackupJson(): String = repo.exportBackupJson()

    suspend fun importBackupJson(json: String): Boolean = repo.importBackupJson(json)
}
