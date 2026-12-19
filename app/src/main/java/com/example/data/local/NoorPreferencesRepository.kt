package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.PrayerCalculationMethod
import com.example.domain.prayer.PrayerName
import com.example.domain.prayer.PrayerOffsets
import com.example.i18n.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.noorDataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_preferences")

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class NotificationSoundMode { FULL_AZAN, ADHAN_CHIME, SYSTEM_SOUND, SILENT }

data class UserPreferences(
    val language: AppLanguage = AppLanguage.BENGALI,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val quranNightMode: Boolean = false,
    val cityNameEn: String = "Dhaka",
    val cityNameBn: String = "ঢাকা",
    val latitude: Double = 23.8103,
    val longitude: Double = 90.4125,
    val timezoneId: String = "Asia/Dhaka",
    val useGpsLocation: Boolean = false,
    val calculationMethod: PrayerCalculationMethod = PrayerCalculationMethod.KARACHI,
    val asrMadhab: AsrMadhab = AsrMadhab.HANAFI,
    val hijriOffsetDays: Int = 0,
    val offsets: PrayerOffsets = PrayerOffsets(),
    val showLocalJamaat: Boolean = true,
    val localDhuhrRefMinutes: Int = 12 * 60 + 45, // 12:45 PM requested default local Dhuhr reference (configurable)
    val jamaatFajrMinutes: Int = -1,
    val jamaatAsrMinutes: Int = -1,
    val jamaatMaghribMinutes: Int = -1,
    val jamaatIshaMinutes: Int = -1,
    val notificationsEnabled: Boolean = true,
    val fajrNotify: Boolean = true,
    val dhuhrNotify: Boolean = true,
    val asrNotify: Boolean = true,
    val maghribNotify: Boolean = true,
    val ishaNotify: Boolean = true,
    val dailyReminderEnabled: Boolean = true,
    val reminderBeforeMinutes: Int = 10,
    val soundMode: NotificationSoundMode = NotificationSoundMode.FULL_AZAN,
    val selectedReciterId: String = "ar.alafasy",
    val arabicFontSizeSp: Float = 28f,
    val bnPronFontSizeSp: Float = 15f,
    val bnTransFontSizeSp: Float = 15f,
    val showBnPronunciation: Boolean = true,
    val showBnTranslation: Boolean = true,
    val showEnTranslation: Boolean = false,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val ramadanModeEnabled: Boolean = false,
    val use24HourTime: Boolean = false,
    val lastSyncedMillis: Long = 0L,
    val lastSyncedSource: String = "Offline Astronomical Calculation",
    val lastFiredAlarmKey: String = "",
    val lastFiredAlarmKeys: Set<String> = emptySet()
) {
    fun isPrayerNotifyEnabled(prayer: PrayerName): Boolean = when (prayer) {
        PrayerName.FAJR -> fajrNotify
        PrayerName.DHUHR -> dhuhrNotify
        PrayerName.ASR -> asrNotify
        PrayerName.MAGHRIB -> maghribNotify
        PrayerName.ISHA -> ishaNotify
        PrayerName.SUNRISE, PrayerName.SUNSET -> false
    }

    fun jamaatMinutesFor(prayer: PrayerName): Int = when (prayer) {
        PrayerName.FAJR -> jamaatFajrMinutes
        PrayerName.DHUHR -> localDhuhrRefMinutes
        PrayerName.ASR -> jamaatAsrMinutes
        PrayerName.MAGHRIB -> jamaatMaghribMinutes
        PrayerName.ISHA -> jamaatIshaMinutes
        PrayerName.SUNRISE, PrayerName.SUNSET -> -1
    }
}

class NoorPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val QURAN_NIGHT_MODE = booleanPreferencesKey("quran_night_mode")
        val CITY_NAME_EN = stringPreferencesKey("city_name_en")
        val CITY_NAME_BN = stringPreferencesKey("city_name_bn")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val USE_GPS = booleanPreferencesKey("use_gps")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_MADHAB = stringPreferencesKey("asr_madhab")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val OFFSET_FAJR = intPreferencesKey("offset_fajr")
        val OFFSET_SUNRISE = intPreferencesKey("offset_sunrise")
        val OFFSET_DHUHR = intPreferencesKey("offset_dhuhr")
        val OFFSET_ASR = intPreferencesKey("offset_asr")
        val OFFSET_MAGHRIB = intPreferencesKey("offset_maghrib")
        val OFFSET_ISHA = intPreferencesKey("offset_isha")
        val SHOW_LOCAL_JAMAAT = booleanPreferencesKey("show_local_jamaat")
        val LOCAL_DHUHR_REF_MIN = intPreferencesKey("local_dhuhr_ref_min")
        val JAMAAT_FAJR_MIN = intPreferencesKey("jamaat_fajr_min")
        val JAMAAT_ASR_MIN = intPreferencesKey("jamaat_asr_min")
        val JAMAAT_MAGHRIB_MIN = intPreferencesKey("jamaat_maghrib_min")
        val JAMAAT_ISHA_MIN = intPreferencesKey("jamaat_isha_min")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val NOTIFY_FAJR = booleanPreferencesKey("notify_fajr")
        val NOTIFY_DHUHR = booleanPreferencesKey("notify_dhuhr")
        val NOTIFY_ASR = booleanPreferencesKey("notify_asr")
        val NOTIFY_MAGHRIB = booleanPreferencesKey("notify_maghrib")
        val NOTIFY_ISHA = booleanPreferencesKey("notify_isha")
        val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        val REMINDER_BEFORE_MIN = intPreferencesKey("reminder_before_min")
        val SOUND_MODE = stringPreferencesKey("sound_mode")
        val SELECTED_RECITER_ID = stringPreferencesKey("selected_reciter_id")
        val ARABIC_FONT_SP = floatPreferencesKey("arabic_font_sp")
        val BN_PRON_FONT_SP = floatPreferencesKey("bn_pron_font_sp")
        val BN_TRANS_FONT_SP = floatPreferencesKey("bn_trans_font_sp")
        val SHOW_BN_PRON = booleanPreferencesKey("show_bn_pron")
        val SHOW_BN_TRANS = booleanPreferencesKey("show_bn_trans")
        val SHOW_EN_TRANS = booleanPreferencesKey("show_en_trans")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val RAMADAN_MODE = booleanPreferencesKey("ramadan_mode")
        val USE_24H = booleanPreferencesKey("use_24h")
        val LAST_SYNCED_MILLIS = longPreferencesKey("last_synced_millis")
        val LAST_SYNCED_SOURCE = stringPreferencesKey("last_synced_source")
        val LAST_FIRED_ALARM_KEY = stringPreferencesKey("last_fired_alarm_key")
        val LAST_FIRED_ALARM_KEYS = stringPreferencesKey("last_fired_alarm_keys")
    }

    val preferencesFlow: Flow<UserPreferences> = context.noorDataStore.data.map { prefs ->
        val firedCsv = prefs[Keys.LAST_FIRED_ALARM_KEYS].orEmpty()
        val firedSet = firedCsv.split(",").filter { it.isNotBlank() }.toSet()
        UserPreferences(
            language = prefs[Keys.LANGUAGE]?.let { code ->
                AppLanguage.entries.firstOrNull { it.code == code }
            } ?: AppLanguage.BENGALI,
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                runCatching { ThemeMode.valueOf(name) }.getOrNull()
            } ?: ThemeMode.SYSTEM,
            quranNightMode = prefs[Keys.QURAN_NIGHT_MODE] ?: false,
            cityNameEn = prefs[Keys.CITY_NAME_EN] ?: "Dhaka",
            cityNameBn = prefs[Keys.CITY_NAME_BN] ?: "ঢাকা",
            latitude = prefs[Keys.LATITUDE] ?: 23.8103,
            longitude = prefs[Keys.LONGITUDE] ?: 90.4125,
            timezoneId = prefs[Keys.TIMEZONE_ID] ?: "Asia/Dhaka",
            useGpsLocation = prefs[Keys.USE_GPS] ?: false,
            calculationMethod = PrayerCalculationMethod.fromId(prefs[Keys.CALC_METHOD] ?: "KARACHI"),
            asrMadhab = AsrMadhab.fromId(prefs[Keys.ASR_MADHAB] ?: "HANAFI"),
            hijriOffsetDays = prefs[Keys.HIJRI_OFFSET] ?: 0,
            offsets = PrayerOffsets(
                fajr = prefs[Keys.OFFSET_FAJR] ?: 0,
                sunrise = prefs[Keys.OFFSET_SUNRISE] ?: 0,
                dhuhr = prefs[Keys.OFFSET_DHUHR] ?: 0,
                asr = prefs[Keys.OFFSET_ASR] ?: 0,
                maghrib = prefs[Keys.OFFSET_MAGHRIB] ?: 0,
                isha = prefs[Keys.OFFSET_ISHA] ?: 0
            ),
            showLocalJamaat = prefs[Keys.SHOW_LOCAL_JAMAAT] ?: true,
            localDhuhrRefMinutes = prefs[Keys.LOCAL_DHUHR_REF_MIN] ?: (12 * 60 + 45),
            jamaatFajrMinutes = prefs[Keys.JAMAAT_FAJR_MIN] ?: -1,
            jamaatAsrMinutes = prefs[Keys.JAMAAT_ASR_MIN] ?: -1,
            jamaatMaghribMinutes = prefs[Keys.JAMAAT_MAGHRIB_MIN] ?: -1,
            jamaatIshaMinutes = prefs[Keys.JAMAAT_ISHA_MIN] ?: -1,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            fajrNotify = prefs[Keys.NOTIFY_FAJR] ?: true,
            dhuhrNotify = prefs[Keys.NOTIFY_DHUHR] ?: true,
            asrNotify = prefs[Keys.NOTIFY_ASR] ?: true,
            maghribNotify = prefs[Keys.NOTIFY_MAGHRIB] ?: true,
            ishaNotify = prefs[Keys.NOTIFY_ISHA] ?: true,
            dailyReminderEnabled = prefs[Keys.DAILY_REMINDER_ENABLED] ?: true,
            reminderBeforeMinutes = prefs[Keys.REMINDER_BEFORE_MIN] ?: 10,
            soundMode = prefs[Keys.SOUND_MODE]?.let {
                runCatching { NotificationSoundMode.valueOf(it) }.getOrNull()
            } ?: NotificationSoundMode.FULL_AZAN,
            selectedReciterId = prefs[Keys.SELECTED_RECITER_ID] ?: "ar.alafasy",
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SP] ?: 28f,
            bnPronFontSizeSp = prefs[Keys.BN_PRON_FONT_SP] ?: 15f,
            bnTransFontSizeSp = prefs[Keys.BN_TRANS_FONT_SP] ?: 15f,
            showBnPronunciation = prefs[Keys.SHOW_BN_PRON] ?: true,
            showBnTranslation = prefs[Keys.SHOW_BN_TRANS] ?: true,
            showEnTranslation = prefs[Keys.SHOW_EN_TRANS] ?: false,
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            ramadanModeEnabled = prefs[Keys.RAMADAN_MODE] ?: false,
            use24HourTime = prefs[Keys.USE_24H] ?: false,
            lastSyncedMillis = prefs[Keys.LAST_SYNCED_MILLIS] ?: 0L,
            lastSyncedSource = prefs[Keys.LAST_SYNCED_SOURCE] ?: "Offline Astronomical Calculation",
            lastFiredAlarmKey = prefs[Keys.LAST_FIRED_ALARM_KEY] ?: "",
            lastFiredAlarmKeys = firedSet
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

    suspend fun setLanguage(language: AppLanguage) {
        context.noorDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.noorDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setQuranNightMode(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.QURAN_NIGHT_MODE] = enabled }
    }

    suspend fun setLocation(
        cityEn: String,
        cityBn: String,
        lat: Double,
        lng: Double,
        timezoneId: String,
        useGps: Boolean
    ) {
        context.noorDataStore.edit {
            it[Keys.CITY_NAME_EN] = cityEn
            it[Keys.CITY_NAME_BN] = cityBn
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lng
            it[Keys.TIMEZONE_ID] = timezoneId
            it[Keys.USE_GPS] = useGps
        }
    }

    suspend fun setCalculationMethod(method: PrayerCalculationMethod) {
        context.noorDataStore.edit { it[Keys.CALC_METHOD] = method.id }
    }

    suspend fun setAsrMadhab(madhab: AsrMadhab) {
        context.noorDataStore.edit { it[Keys.ASR_MADHAB] = madhab.id }
    }

    suspend fun setHijriOffset(days: Int) {
        context.noorDataStore.edit { it[Keys.HIJRI_OFFSET] = days.coerceIn(-2, 2) }
    }

    suspend fun setPrayerOffset(prayer: PrayerName, minutes: Int) {
        val clamped = minutes.coerceIn(-30, 30)
        context.noorDataStore.edit {
            when (prayer) {
                PrayerName.FAJR -> it[Keys.OFFSET_FAJR] = clamped
                PrayerName.SUNRISE, PrayerName.SUNSET -> it[Keys.OFFSET_SUNRISE] = clamped
                PrayerName.DHUHR -> it[Keys.OFFSET_DHUHR] = clamped
                PrayerName.ASR -> it[Keys.OFFSET_ASR] = clamped
                PrayerName.MAGHRIB -> it[Keys.OFFSET_MAGHRIB] = clamped
                PrayerName.ISHA -> it[Keys.OFFSET_ISHA] = clamped
            }
        }
    }

    suspend fun setShowLocalJamaat(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.SHOW_LOCAL_JAMAAT] = enabled }
    }

    suspend fun setLocalJamaatTime(prayer: PrayerName, minutesOfDay: Int) {
        val normalized = if (minutesOfDay < 0) -1 else minutesOfDay.coerceIn(0, 1439)
        context.noorDataStore.edit {
            when (prayer) {
                PrayerName.FAJR -> it[Keys.JAMAAT_FAJR_MIN] = normalized
                PrayerName.DHUHR -> it[Keys.LOCAL_DHUHR_REF_MIN] = if (normalized < 0) 12 * 60 + 45 else normalized
                PrayerName.ASR -> it[Keys.JAMAAT_ASR_MIN] = normalized
                PrayerName.MAGHRIB -> it[Keys.JAMAAT_MAGHRIB_MIN] = normalized
                PrayerName.ISHA -> it[Keys.JAMAAT_ISHA_MIN] = normalized
                PrayerName.SUNRISE, PrayerName.SUNSET -> Unit
            }
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDailyReminderEnabled(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.DAILY_REMINDER_ENABLED] = enabled }
    }

    suspend fun setPrayerNotify(prayer: PrayerName, enabled: Boolean) {
        context.noorDataStore.edit {
            when (prayer) {
                PrayerName.FAJR -> it[Keys.NOTIFY_FAJR] = enabled
                PrayerName.DHUHR -> it[Keys.NOTIFY_DHUHR] = enabled
                PrayerName.ASR -> it[Keys.NOTIFY_ASR] = enabled
                PrayerName.MAGHRIB -> it[Keys.NOTIFY_MAGHRIB] = enabled
                PrayerName.ISHA -> it[Keys.NOTIFY_ISHA] = enabled
                PrayerName.SUNRISE, PrayerName.SUNSET -> Unit
            }
        }
    }

    suspend fun setReminderBeforeMinutes(minutes: Int) {
        context.noorDataStore.edit { it[Keys.REMINDER_BEFORE_MIN] = minutes.coerceIn(0, 45) }
    }

    suspend fun setSoundMode(mode: NotificationSoundMode) {
        context.noorDataStore.edit { it[Keys.SOUND_MODE] = mode.name }
    }

    suspend fun setSelectedReciterId(reciterId: String) {
        context.noorDataStore.edit { it[Keys.SELECTED_RECITER_ID] = reciterId }
    }

    suspend fun setQuranTypography(
        arabicSp: Float,
        bnPronSp: Float,
        bnTransSp: Float,
        showBnPron: Boolean,
        showBnTrans: Boolean,
        showEnTrans: Boolean
    ) {
        context.noorDataStore.edit {
            it[Keys.ARABIC_FONT_SP] = arabicSp.coerceIn(20f, 44f)
            it[Keys.BN_PRON_FONT_SP] = bnPronSp.coerceIn(12f, 24f)
            it[Keys.BN_TRANS_FONT_SP] = bnTransSp.coerceIn(12f, 24f)
            it[Keys.SHOW_BN_PRON] = showBnPron
            it[Keys.SHOW_BN_TRANS] = showBnTrans
            it[Keys.SHOW_EN_TRANS] = showEnTrans
        }
    }

    suspend fun setLastReadPosition(surahNumber: Int, ayahNumber: Int) {
        context.noorDataStore.edit {
            it[Keys.LAST_READ_SURAH] = surahNumber
            it[Keys.LAST_READ_AYAH] = ayahNumber
        }
    }

    suspend fun setRamadanMode(enabled: Boolean) {
        context.noorDataStore.edit { it[Keys.RAMADAN_MODE] = enabled }
    }

    suspend fun setUse24Hour(use24: Boolean) {
        context.noorDataStore.edit { it[Keys.USE_24H] = use24 }
    }

    suspend fun recordSyncMeta(timestamp: Long, source: String) {
        context.noorDataStore.edit {
            it[Keys.LAST_SYNCED_MILLIS] = timestamp
            it[Keys.LAST_SYNCED_SOURCE] = source
        }
    }

    suspend fun markAlarmFired(key: String) {
        context.noorDataStore.edit { prefs ->
            prefs[Keys.LAST_FIRED_ALARM_KEY] = key
            val existing = prefs[Keys.LAST_FIRED_ALARM_KEYS].orEmpty()
                .split(",")
                .filter { it.isNotBlank() && it != key }
                .toMutableList()
            existing.add(key)
            val trimmed = if (existing.size > 25) existing.takeLast(25) else existing
            prefs[Keys.LAST_FIRED_ALARM_KEYS] = trimmed.joinToString(",")
        }
    }
}
