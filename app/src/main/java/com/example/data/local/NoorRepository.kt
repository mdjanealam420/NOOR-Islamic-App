package com.example.data.local

import com.example.domain.prayer.PrayerName
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NoorRepository(
    private val db: NoorDatabase,
    private val prefsRepo: NoorPreferencesRepository
) {
    private val salahDao = db.salahDao()
    private val tasbihDao = db.tasbihDao()
    private val bookmarkDao = db.quranBookmarkDao()
    private val favoriteDao = db.favoriteDao()
    private val duaProgressDao = db.duaProgressDao()
    private val missedSalahDao = db.missedSalahDao()
    private val cachedPrayerDao = db.cachedPrayerDao()
    private val notificationLogDao = db.notificationLogDao()

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())

    // --- Salah & Fasting Tracker ---
    fun observeAllSalahRecords(): Flow<List<SalahRecordEntity>> = salahDao.observeAllRecords()

    fun observeSalahForToday(): Flow<SalahRecordEntity> =
        salahDao.observeRecordForDate(todayDateKey()).map { it ?: SalahRecordEntity(todayDateKey()) }

    suspend fun toggleSalah(dateKey: String, prayer: PrayerName) {
        val current = salahDao.getRecordForDate(dateKey) ?: SalahRecordEntity(dateKey)
        val updated = when (prayer) {
            PrayerName.FAJR -> current.copy(fajr = !current.fajr)
            PrayerName.DHUHR -> current.copy(dhuhr = !current.dhuhr)
            PrayerName.ASR -> current.copy(asr = !current.asr)
            PrayerName.MAGHRIB -> current.copy(maghrib = !current.maghrib)
            PrayerName.ISHA -> current.copy(isha = !current.isha)
            PrayerName.SUNRISE, PrayerName.SUNSET -> current
        }
        salahDao.upsertRecord(updated)
    }

    // --- Missed / Qaza Salah ---
    fun observeMissedSalah(): Flow<Map<String, Int>> =
        missedSalahDao.observeAll().map { list -> list.associate { it.prayerKey to it.missedCount } }

    suspend fun adjustMissedSalah(prayerKey: String, delta: Int) {
        val current = missedSalahDao.getByKey(prayerKey)
        val next = ((current?.missedCount ?: 0) + delta).coerceAtLeast(0)
        missedSalahDao.upsert(MissedSalahEntity(prayerKey, next, System.currentTimeMillis()))
    }

    // --- Cached Prayer API Days ---
    suspend fun getCachedPrayerDay(cacheKey: String): CachedPrayerDayEntity? =
        cachedPrayerDao.getByKey(cacheKey)

    suspend fun saveCachedPrayerDays(days: List<CachedPrayerDayEntity>) {
        cachedPrayerDao.upsertAll(days)
        val cutoff = System.currentTimeMillis() - 90L * 86_400_000L
        cachedPrayerDao.pruneOlderThan(cutoff)
    }

    // --- Notification History Logs ---
    fun observeNotificationLogs(): Flow<List<NotificationLogEntity>> =
        notificationLogDao.observeLogs()

    suspend fun logNotification(title: String, body: String, type: String) {
        notificationLogDao.insertLog(NotificationLogEntity(title = title, body = body, type = type))
    }

    suspend fun clearNotificationLogs() {
        notificationLogDao.clearAll()
    }

    suspend fun toggleRamadanFasting(dateKey: String) {
        val current = salahDao.getRecordForDate(dateKey) ?: SalahRecordEntity(dateKey)
        salahDao.upsertRecord(current.copy(ramadanFasting = !current.ramadanFasting))
    }

    // --- Tasbih ---
    suspend fun ensureDefaultTasbihPresets() {
        val defaults = listOf(
            TasbihStateEntity("subhanallah", "SubhanAllah", "সুবহানাল্লাহ", "سُبْحَانَ اللَّهِ", 0, 33, 0L, false, 6L),
            TasbihStateEntity("alhamdulillah", "Alhamdulillah", "আলহামদুলিল্লাহ", "الْحَمْدُ لِلَّهِ", 0, 33, 0L, false, 5L),
            TasbihStateEntity("allahu_akbar", "Allahu Akbar", "আল্লাহু আকবার", "اللَّهُ أَكْبَرُ", 0, 34, 0L, false, 4L),
            TasbihStateEntity("astaghfirullah", "Astaghfirullah", "আস্তাগফিরুল্লাহ", "أَسْتَغْفِرُ اللَّهَ", 0, 100, 0L, false, 3L),
            TasbihStateEntity("tahlil", "La ilaha illallah", "লা ইলাহা ইল্লাল্লাহ", "لَا إِلَهَ إِلَّا اللَّهُ", 0, 100, 0L, false, 2L),
            TasbihStateEntity("salawat", "Salawat (Durood)", "দরূদ শরীফ", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", 0, 100, 0L, false, 1L)
        )
        tasbihDao.insertIfAbsent(defaults)
    }

    fun observeTasbihStates(): Flow<List<TasbihStateEntity>> = tasbihDao.observeAllStates()
    fun observeTasbihHistory(): Flow<List<TasbihHistoryEntity>> = tasbihDao.observeRecentHistory()
    fun observeTodayTasbihTotal(): Flow<Int> = tasbihDao.observeTodayHistoryTotal(todayDateKey())

    suspend fun incrementTasbih(dhikrId: String): Boolean {
        val current = tasbihDao.getStateById(dhikrId) ?: return false
        val newCount = current.currentCount + 1
        val newLifetime = current.totalLifetime + 1L
        val targetHit = newCount == current.targetCount
        tasbihDao.upsertState(
            current.copy(
                currentCount = newCount,
                totalLifetime = newLifetime,
                updatedAt = System.currentTimeMillis()
            )
        )
        tasbihDao.insertHistory(
            TasbihHistoryEntity(
                dateKey = todayDateKey(),
                dhikrId = current.dhikrId,
                titleEn = current.titleEn,
                titleBn = current.titleBn,
                countCompleted = 1
            )
        )
        return targetHit
    }

    suspend fun undoTasbih(dhikrId: String) {
        val current = tasbihDao.getStateById(dhikrId) ?: return
        if (current.currentCount <= 0) return
        tasbihDao.upsertState(
            current.copy(
                currentCount = current.currentCount - 1,
                totalLifetime = (current.totalLifetime - 1L).coerceAtLeast(0L),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetTasbih(dhikrId: String) {
        val current = tasbihDao.getStateById(dhikrId) ?: return
        tasbihDao.upsertState(current.copy(currentCount = 0, updatedAt = System.currentTimeMillis()))
    }

    suspend fun setTasbihTarget(dhikrId: String, target: Int) {
        val current = tasbihDao.getStateById(dhikrId) ?: return
        tasbihDao.upsertState(current.copy(targetCount = target.coerceAtLeast(1)))
    }

    suspend fun addCustomDhikr(title: String, arabic: String, target: Int): String {
        val id = "custom_${System.currentTimeMillis()}"
        tasbihDao.upsertState(
            TasbihStateEntity(
                dhikrId = id,
                titleEn = title,
                titleBn = title,
                arabic = arabic.ifBlank { title },
                currentCount = 0,
                targetCount = target.coerceAtLeast(1),
                totalLifetime = 0L,
                isCustom = true,
                updatedAt = System.currentTimeMillis()
            )
        )
        return id
    }

    // --- Bookmarks & Favorites ---
    fun observeQuranBookmarks(): Flow<List<QuranBookmarkEntity>> = bookmarkDao.observeAllBookmarks()

    suspend fun toggleQuranBookmark(
        surahNumber: Int,
        ayahNumber: Int,
        surahNameEn: String,
        surahNameBn: String,
        arabicPreview: String,
        currentlyBookmarked: Boolean
    ) {
        val key = "$surahNumber:$ayahNumber"
        if (currentlyBookmarked) {
            bookmarkDao.deleteBookmark(key)
        } else {
            bookmarkDao.upsertBookmark(
                QuranBookmarkEntity(
                    bookmarkKey = key,
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    surahNameEn = surahNameEn,
                    surahNameBn = surahNameBn,
                    arabicPreview = arabicPreview.take(90)
                )
            )
        }
    }

    fun observeFavorites(type: String): Flow<Set<String>> =
        favoriteDao.observeFavoritesByType(type).map { list -> list.map { it.itemId }.toSet() }

    suspend fun toggleFavorite(type: String, itemId: String, title: String, currentlyFavorite: Boolean) {
        val composite = "$type:$itemId"
        if (currentlyFavorite) {
            favoriteDao.deleteFavorite(composite)
        } else {
            favoriteDao.upsertFavorite(
                FavoriteItemEntity(
                    compositeKey = composite,
                    type = type,
                    itemId = itemId,
                    title = title
                )
            )
        }
    }

    // --- Dua Counter ---
    fun observeDuaReadCounts(): Flow<Map<String, Int>> =
        duaProgressDao.observeAllProgress().map { list -> list.associate { it.duaId to it.readCount } }

    suspend fun incrementDuaReadCount(duaId: String) {
        val current = duaProgressDao.getProgress(duaId)
        duaProgressDao.upsertProgress(
            DuaProgressEntity(
                duaId = duaId,
                readCount = (current?.readCount ?: 0) + 1
            )
        )
    }

    // --- Local JSON Backup & Restore ---
    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        val prefs = prefsRepo.getSnapshot()
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("lastReadSurah", prefs.lastReadSurah)
        root.put("lastReadAyah", prefs.lastReadAyah)
        root.put("cityNameEn", prefs.cityNameEn)
        root.put("cityNameBn", prefs.cityNameBn)
        root.put("latitude", prefs.latitude)
        root.put("longitude", prefs.longitude)
        root.put("timezoneId", prefs.timezoneId)
        root.put("calcMethod", prefs.calculationMethod.id)
        root.put("asrMadhab", prefs.asrMadhab.id)

        val salahArr = JSONArray()
        salahDao.getAllRecordsSnapshot().forEach { r ->
            salahArr.put(
                JSONObject().apply {
                    put("dateKey", r.dateKey)
                    put("fajr", r.fajr)
                    put("dhuhr", r.dhuhr)
                    put("asr", r.asr)
                    put("maghrib", r.maghrib)
                    put("isha", r.isha)
                    put("ramadanFasting", r.ramadanFasting)
                }
            )
        }
        root.put("salahRecords", salahArr)

        val bmArr = JSONArray()
        bookmarkDao.getAllBookmarksSnapshot().forEach { b ->
            bmArr.put(
                JSONObject().apply {
                    put("bookmarkKey", b.bookmarkKey)
                    put("surahNumber", b.surahNumber)
                    put("ayahNumber", b.ayahNumber)
                    put("surahNameEn", b.surahNameEn)
                    put("surahNameBn", b.surahNameBn)
                    put("arabicPreview", b.arabicPreview)
                }
            )
        }
        root.put("bookmarks", bmArr)

        val favArr = JSONArray()
        favoriteDao.getAllFavoritesSnapshot().forEach { f ->
            favArr.put(
                JSONObject().apply {
                    put("compositeKey", f.compositeKey)
                    put("type", f.type)
                    put("itemId", f.itemId)
                    put("title", f.title)
                }
            )
        }
        root.put("favorites", favArr)

        val tasbihArr = JSONArray()
        tasbihDao.getAllStatesSnapshot().forEach { t ->
            tasbihArr.put(
                JSONObject().apply {
                    put("dhikrId", t.dhikrId)
                    put("titleEn", t.titleEn)
                    put("titleBn", t.titleBn)
                    put("arabic", t.arabic)
                    put("currentCount", t.currentCount)
                    put("targetCount", t.targetCount)
                    put("totalLifetime", t.totalLifetime)
                    put("isCustom", t.isCustom)
                }
            )
        }
        root.put("tasbihStates", tasbihArr)

        val missedArr = JSONArray()
        listOf("fajr", "dhuhr", "asr", "maghrib", "isha", "witr").forEach { key ->
            val entity = missedSalahDao.getByKey(key)
            if (entity != null) {
                missedArr.put(
                    JSONObject().apply {
                        put("prayerKey", entity.prayerKey)
                        put("missedCount", entity.missedCount)
                    }
                )
            }
        }
        root.put("missedSalah", missedArr)

        return root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Boolean = runCatching {
        val root = JSONObject(jsonString)
        if (root.has("lastReadSurah") && root.has("lastReadAyah")) {
            prefsRepo.setLastReadPosition(root.getInt("lastReadSurah"), root.getInt("lastReadAyah"))
        }
        val salahArr = root.optJSONArray("salahRecords")
        if (salahArr != null) {
            for (i in 0 until salahArr.length()) {
                val o = salahArr.getJSONObject(i)
                salahDao.upsertRecord(
                    SalahRecordEntity(
                        dateKey = o.getString("dateKey"),
                        fajr = o.optBoolean("fajr"),
                        dhuhr = o.optBoolean("dhuhr"),
                        asr = o.optBoolean("asr"),
                        maghrib = o.optBoolean("maghrib"),
                        isha = o.optBoolean("isha"),
                        ramadanFasting = o.optBoolean("ramadanFasting")
                    )
                )
            }
        }
        val bmArr = root.optJSONArray("bookmarks")
        if (bmArr != null) {
            for (i in 0 until bmArr.length()) {
                val o = bmArr.getJSONObject(i)
                bookmarkDao.upsertBookmark(
                    QuranBookmarkEntity(
                        bookmarkKey = o.getString("bookmarkKey"),
                        surahNumber = o.getInt("surahNumber"),
                        ayahNumber = o.getInt("ayahNumber"),
                        surahNameEn = o.getString("surahNameEn"),
                        surahNameBn = o.getString("surahNameBn"),
                        arabicPreview = o.optString("arabicPreview")
                    )
                )
            }
        }
        val favArr = root.optJSONArray("favorites")
        if (favArr != null) {
            for (i in 0 until favArr.length()) {
                val o = favArr.getJSONObject(i)
                favoriteDao.upsertFavorite(
                    FavoriteItemEntity(
                        compositeKey = o.getString("compositeKey"),
                        type = o.getString("type"),
                        itemId = o.getString("itemId"),
                        title = o.getString("title")
                    )
                )
            }
        }
        val tasbihArr = root.optJSONArray("tasbihStates")
        if (tasbihArr != null) {
            for (i in 0 until tasbihArr.length()) {
                val o = tasbihArr.getJSONObject(i)
                tasbihDao.upsertState(
                    TasbihStateEntity(
                        dhikrId = o.getString("dhikrId"),
                        titleEn = o.getString("titleEn"),
                        titleBn = o.getString("titleBn"),
                        arabic = o.getString("arabic"),
                        currentCount = o.optInt("currentCount"),
                        targetCount = o.optInt("targetCount", 33),
                        totalLifetime = o.optLong("totalLifetime"),
                        isCustom = o.optBoolean("isCustom")
                    )
                )
            }
        }
        val missedArr = root.optJSONArray("missedSalah")
        if (missedArr != null) {
            for (i in 0 until missedArr.length()) {
                val o = missedArr.getJSONObject(i)
                missedSalahDao.upsert(
                    MissedSalahEntity(
                        prayerKey = o.getString("prayerKey"),
                        missedCount = o.optInt("missedCount", 0).coerceAtLeast(0),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
        true
    }.getOrDefault(false)
}
