package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "salah_records")
data class SalahRecordEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false,
    val ramadanFasting: Boolean = false
) {
    fun completedCount(): Int =
        listOf(fajr, dhuhr, asr, maghrib, isha).count { it }
}

@Entity(tableName = "missed_salah")
data class MissedSalahEntity(
    @PrimaryKey val prayerKey: String, // fajr, dhuhr, asr, maghrib, isha, witr
    val missedCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_prayer_days")
data class CachedPrayerDayEntity(
    @PrimaryKey val cacheKey: String, // "yyyy-MM-dd|latRounded|lngRounded|method|school"
    val dateKey: String,
    val fajrMillis: Long,
    val sunriseMillis: Long,
    val dhuhrMillis: Long,
    val asrMillis: Long,
    val sunsetMillis: Long,
    val maghribMillis: Long,
    val ishaMillis: Long,
    val hijriDay: Int,
    val hijriMonth: Int,
    val hijriYear: Int,
    val source: String, // "AlAdhan API"
    val fetchedAt: Long
)

@Entity(tableName = "notification_logs")
data class NotificationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val type: String, // AZAN, REMINDER, SYNC
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_states")
data class TasbihStateEntity(
    @PrimaryKey val dhikrId: String,
    val titleEn: String,
    val titleBn: String,
    val arabic: String,
    val currentCount: Int = 0,
    val targetCount: Int = 33,
    val totalLifetime: Long = 0L,
    val isCustom: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_history")
data class TasbihHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val dhikrId: String,
    val titleEn: String,
    val titleBn: String,
    val countCompleted: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey val bookmarkKey: String, // "surah:ayah"
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahNameEn: String,
    val surahNameBn: String,
    val arabicPreview: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_items")
data class FavoriteItemEntity(
    @PrimaryKey val compositeKey: String, // "TYPE:id"
    val type: String, // SURAH, DUA, NAME99
    val itemId: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dua_progress")
data class DuaProgressEntity(
    @PrimaryKey val duaId: String,
    val readCount: Int = 0,
    val lastReadAt: Long = System.currentTimeMillis()
)
