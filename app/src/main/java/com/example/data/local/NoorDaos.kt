package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SalahDao {
    @Query("SELECT * FROM salah_records ORDER BY dateKey DESC")
    fun observeAllRecords(): Flow<List<SalahRecordEntity>>

    @Query("SELECT * FROM salah_records WHERE dateKey = :dateKey LIMIT 1")
    fun observeRecordForDate(dateKey: String): Flow<SalahRecordEntity?>

    @Query("SELECT * FROM salah_records WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getRecordForDate(dateKey: String): SalahRecordEntity?

    @Query("SELECT * FROM salah_records ORDER BY dateKey DESC")
    suspend fun getAllRecordsSnapshot(): List<SalahRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecord(record: SalahRecordEntity)
}

@Dao
interface MissedSalahDao {
    @Query("SELECT * FROM missed_salah")
    fun observeAll(): Flow<List<MissedSalahEntity>>

    @Query("SELECT * FROM missed_salah WHERE prayerKey = :key LIMIT 1")
    suspend fun getByKey(key: String): MissedSalahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MissedSalahEntity)
}

@Dao
interface CachedPrayerDao {
    @Query("SELECT * FROM cached_prayer_days WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getByKey(cacheKey: String): CachedPrayerDayEntity?

    @Query("SELECT * FROM cached_prayer_days WHERE dateKey = :dateKey ORDER BY fetchedAt DESC LIMIT 1")
    fun observeForDate(dateKey: String): Flow<CachedPrayerDayEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(days: List<CachedPrayerDayEntity>)

    @Query("DELETE FROM cached_prayer_days WHERE fetchedAt < :cutoffMillis")
    suspend fun pruneOlderThan(cutoffMillis: Long)
}

@Dao
interface NotificationLogDao {
    @Query("SELECT * FROM notification_logs ORDER BY timestamp DESC LIMIT 100")
    fun observeLogs(): Flow<List<NotificationLogEntity>>

    @Insert
    suspend fun insertLog(log: NotificationLogEntity)

    @Query("DELETE FROM notification_logs")
    suspend fun clearAll()
}

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_states ORDER BY isCustom ASC, updatedAt DESC")
    fun observeAllStates(): Flow<List<TasbihStateEntity>>

    @Query("SELECT * FROM tasbih_states WHERE dhikrId = :dhikrId LIMIT 1")
    suspend fun getStateById(dhikrId: String): TasbihStateEntity?

    @Query("SELECT * FROM tasbih_states")
    suspend fun getAllStatesSnapshot(): List<TasbihStateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertState(state: TasbihStateEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(states: List<TasbihStateEntity>)

    @Query("SELECT * FROM tasbih_history ORDER BY timestamp DESC LIMIT 100")
    fun observeRecentHistory(): Flow<List<TasbihHistoryEntity>>

    @Query("SELECT COALESCE(SUM(countCompleted), 0) FROM tasbih_history WHERE dateKey = :dateKey")
    fun observeTodayHistoryTotal(dateKey: String): Flow<Int>

    @Insert
    suspend fun insertHistory(entry: TasbihHistoryEntity)
}

@Dao
interface QuranBookmarkDao {
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun observeAllBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Query("SELECT * FROM quran_bookmarks")
    suspend fun getAllBookmarksSnapshot(): List<QuranBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: QuranBookmarkEntity)

    @Query("DELETE FROM quran_bookmarks WHERE bookmarkKey = :key")
    suspend fun deleteBookmark(key: String)
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_items WHERE type = :type ORDER BY createdAt DESC")
    fun observeFavoritesByType(type: String): Flow<List<FavoriteItemEntity>>

    @Query("SELECT * FROM favorite_items")
    suspend fun getAllFavoritesSnapshot(): List<FavoriteItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(item: FavoriteItemEntity)

    @Query("DELETE FROM favorite_items WHERE compositeKey = :compositeKey")
    suspend fun deleteFavorite(compositeKey: String)
}

@Dao
interface DuaProgressDao {
    @Query("SELECT * FROM dua_progress")
    fun observeAllProgress(): Flow<List<DuaProgressEntity>>

    @Query("SELECT * FROM dua_progress WHERE duaId = :duaId LIMIT 1")
    suspend fun getProgress(duaId: String): DuaProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: DuaProgressEntity)
}
