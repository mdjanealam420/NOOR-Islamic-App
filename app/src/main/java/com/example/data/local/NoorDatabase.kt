package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SalahRecordEntity::class,
        MissedSalahEntity::class,
        CachedPrayerDayEntity::class,
        NotificationLogEntity::class,
        TasbihStateEntity::class,
        TasbihHistoryEntity::class,
        QuranBookmarkEntity::class,
        FavoriteItemEntity::class,
        DuaProgressEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NoorDatabase : RoomDatabase() {
    abstract fun salahDao(): SalahDao
    abstract fun missedSalahDao(): MissedSalahDao
    abstract fun cachedPrayerDao(): CachedPrayerDao
    abstract fun notificationLogDao(): NotificationLogDao
    abstract fun tasbihDao(): TasbihDao
    abstract fun quranBookmarkDao(): QuranBookmarkDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun duaProgressDao(): DuaProgressDao

    companion object {
        @Volatile
        private var INSTANCE: NoorDatabase? = null

        fun getInstance(context: Context): NoorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NoorDatabase::class.java,
                    "noor_companion.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
