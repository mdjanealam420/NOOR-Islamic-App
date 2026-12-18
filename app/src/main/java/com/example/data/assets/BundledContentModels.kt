package com.example.data.assets

enum class DuaCategory(val id: String, val nameEn: String, val nameBn: String) {
    ALL("ALL", "All", "সবগুলো"),
    MORNING_AZKAR("MORNING_AZKAR", "Morning Azkar", "সকালের যিকির"),
    EVENING_AZKAR("EVENING_AZKAR", "Evening Azkar", "সন্ধ্যার যিকির"),
    AFTER_SALAH("AFTER_SALAH", "After Salah", "সালাতের পর"),
    SLEEPING("SLEEPING", "Sleeping", "ঘুমানোর দোয়া"),
    WAKING_UP("WAKING_UP", "Waking Up", "ঘুম থেকে ওঠা"),
    TRAVEL("TRAVEL", "Travel", "সফরের দোয়া"),
    PROTECTION("PROTECTION", "Protection", "নিরাপত্তা ও আশ্রয়"),
    FORGIVENESS("FORGIVENESS", "Forgiveness", "ক্ষমা ও তওবা"),
    DAILY_SUNNAH("DAILY_SUNNAH", "Daily Sunnah", "দৈনন্দিন সুন্নাহ"),
    RAMADAN("RAMADAN", "Ramadan", "রমযানের দোয়া"),
    MASNOON("MASNOON", "Masnoon", "মাসনূন দোয়া");

    companion object {
        fun fromId(id: String): DuaCategory =
            entries.firstOrNull { it.id == id } ?: MASNOON
    }
}

data class AyahItem(
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabic: String,
    val bnPronunciation: String,
    val bnTranslation: String,
    val enTransliteration: String,
    val enTranslation: String,
    val audioUrl: String
)

data class SurahItem(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishNameTranslation: String,
    val bengaliName: String,
    val bengaliMeaning: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val surahAudioUrl: String,
    val ayahs: List<AyahItem>
)

data class DuaItem(
    val id: String,
    val category: DuaCategory,
    val titleEn: String,
    val titleBn: String,
    val arabic: String,
    val bnPronunciation: String,
    val bnMeaning: String,
    val enTransliteration: String,
    val enTranslation: String,
    val reference: String,
    val targetCount: Int
)

data class AsmaNameItem(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val bnPronunciation: String,
    val bnMeaning: String,
    val enMeaning: String
)

data class CityOption(
    val nameEn: String,
    val nameBn: String,
    val country: String,
    val lat: Double,
    val lng: Double,
    val tz: String,
    val defaultMethodId: String
)
