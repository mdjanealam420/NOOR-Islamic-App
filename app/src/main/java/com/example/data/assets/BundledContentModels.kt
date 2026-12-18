package com.example.data.assets

enum class DuaCategory(val id: String, val nameEn: String, val nameBn: String) {
    ALL("ALL", "All", "সবগুলো"),
    MORNING_AZKAR("MORNING_AZKAR", "Morning Azkar", "সকালের যিকির"),
    EVENING_AZKAR("EVENING_AZKAR", "Evening Azkar", "সন্ধ্যার যিকির"),
    SLEEPING("SLEEPING", "Sleeping", "ঘুমানোর দোয়া"),
    WAKING_UP("WAKING_UP", "Waking Up", "ঘুম থেকে ওঠা"),
    EATING("EATING", "Eating", "খাওয়ার দোয়া"),
    HOME("HOME", "Home", "ঘরে প্রবেশ/বের"),
    MOSQUE("MOSQUE", "Mosque", "মসজিদের দোয়া"),
    WUDU("WUDU", "Wudu", "অযুর দোয়া"),
    TRAVEL("TRAVEL", "Travel", "সফরের দোয়া"),
    PROTECTION("PROTECTION", "Protection", "নিরাপত্তা ও আশ্রয়"),
    ISTIGHFAR("ISTIGHFAR", "Istighfar", "ইস্তিগফার"),
    DUROOD("DUROOD", "Durood Sharif", "দরূদ শরীফ"),
    DAILY_SUNNAH("DAILY_SUNNAH", "Daily Sunnah", "দৈনন্দিন সুন্নাহ"),
    PARENTS("PARENTS", "Parents", "পিতা-মাতার দোয়া"),
    FORGIVENESS("FORGIVENESS", "Forgiveness", "ক্ষমা ও তওবা"),
    RIZQ("RIZQ", "Rizq & Barakah", "রিযিক ও বরকত"),
    HEALTH("HEALTH", "Health", "সুস্থতা ও আরোগ্য"),
    RAMADAN("RAMADAN", "Ramadan", "রমযানের দোয়া"),
    SEHRI_IFTAR("SEHRI_IFTAR", "Sehri & Iftar", "সেহরি ও ইফতার"),
    JANAZAH("JANAZAH", "Janazah", "জানাযা ও মৃত"),
    TASBIH_ZIKR("TASBIH_ZIKR", "Tasbih & Zikr", "তাসবীহ ও যিকির"),
    SHORT_DUAS("SHORT_DUAS", "Short Duas", "ছোট দোয়া");

    companion object {
        fun fromId(id: String): DuaCategory =
            entries.firstOrNull { it.id == id } ?: SHORT_DUAS
    }
}

data class AyahItem(
    val numberInSurah: Int,
    val globalNumber: Int,
    val juz: Int = 30,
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
    val juzStart: Int,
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

data class HadithItem(
    val id: Int,
    val arabic: String,
    val bn: String,
    val en: String,
    val reference: String
)

data class HolidayItem(
    val month: Int,
    val day: Int,
    val titleEn: String,
    val titleBn: String,
    val type: String, // FIXED_BD or ISLAMIC_EST
    val hijriLabel: String = ""
)
