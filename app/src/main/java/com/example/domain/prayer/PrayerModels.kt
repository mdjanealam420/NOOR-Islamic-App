package com.example.domain.prayer

enum class PrayerName(val key: String) {
    FAJR("fajr"),
    SUNRISE("sunrise"),
    DHUHR("dhuhr"),
    ASR("asr"),
    SUNSET("sunset"),
    MAGHRIB("maghrib"),
    ISHA("isha")
}

enum class PrayerCalculationMethod(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val alAdhanMethodId: Int,
    val ishaMinutesAfterMaghrib: Int? = null,
    val maghribOffsetMinutes: Int = 0
) {
    KARACHI(
        id = "KARACHI",
        nameEn = "Karachi / Bangladesh Standard (18° / 18°)",
        nameBn = "করাচি / বাংলাদেশ স্ট্যান্ডার্ড (১৮° / ১৮°)",
        fajrAngle = 18.0,
        ishaAngle = 18.0,
        alAdhanMethodId = 1
    ),
    BANGLADESH_IF(
        id = "BANGLADESH_IF",
        nameEn = "Islamic Foundation Style (18° / 18°)",
        nameBn = "ইসলামিক ফাউন্ডেশন পদ্ধতি (১৮° / ১৮°)",
        fajrAngle = 18.0,
        ishaAngle = 18.0,
        alAdhanMethodId = 1,
        maghribOffsetMinutes = 1
    ),
    MWL(
        id = "MWL",
        nameEn = "Muslim World League (18° / 17°)",
        nameBn = "মুসলিম ওয়ার্ল্ড লিগ (১৮° / ১৭°)",
        fajrAngle = 18.0,
        ishaAngle = 17.0,
        alAdhanMethodId = 3
    ),
    ISNA(
        id = "ISNA",
        nameEn = "ISNA - North America (15° / 15°)",
        nameBn = "ইসনা - উত্তর আমেরিকা (১৫° / ১৫°)",
        fajrAngle = 15.0,
        ishaAngle = 15.0,
        alAdhanMethodId = 2
    ),
    UMM_AL_QURA(
        id = "UMM_AL_QURA",
        nameEn = "Umm al-Qura University, Makkah",
        nameBn = "উম্মুল কুরা, মক্কা (৯০ মিনিট)",
        fajrAngle = 18.5,
        ishaAngle = 0.0,
        alAdhanMethodId = 4,
        ishaMinutesAfterMaghrib = 90
    ),
    EGYPT(
        id = "EGYPT",
        nameEn = "Egyptian General Authority (19.5° / 17.5°)",
        nameBn = "মিশরীয় সাধারণ কর্তৃপক্ষ (১৯.৫° / ১৭.৫°)",
        fajrAngle = 19.5,
        ishaAngle = 17.5,
        alAdhanMethodId = 5
    ),
    SINGAPORE(
        id = "SINGAPORE",
        nameEn = "MUIS Singapore / SE Asia (20° / 18°)",
        nameBn = "সিঙ্গাপুর / দক্ষিণ-পূর্ব এশিয়া (২০° / ১৮°)",
        fajrAngle = 20.0,
        ishaAngle = 18.0,
        alAdhanMethodId = 11
    ),
    DUBAI(
        id = "DUBAI",
        nameEn = "Dubai / UAE (18.2° / 18.2°)",
        nameBn = "দুবাই / সংযুক্ত আরব আমিরাত (১৮.২° / ১৮.২°)",
        fajrAngle = 18.2,
        ishaAngle = 18.2,
        alAdhanMethodId = 16
    ),
    TEHRAN(
        id = "TEHRAN",
        nameEn = "Institute of Geophysics, Tehran",
        nameBn = "তেহরান পদ্ধতি (১৭.৭° / ১৪°)",
        fajrAngle = 17.7,
        ishaAngle = 14.0,
        alAdhanMethodId = 7
    );

    companion object {
        fun fromId(id: String): PrayerCalculationMethod =
            entries.firstOrNull { it.id == id } ?: KARACHI
    }
}

enum class AsrMadhab(val id: String, val shadowFactor: Double, val alAdhanSchoolId: Int) {
    HANAFI("HANAFI", 2.0, 1),
    SHAFI("SHAFI", 1.0, 0);

    companion object {
        fun fromId(id: String): AsrMadhab =
            entries.firstOrNull { it.id == id } ?: HANAFI
    }
}

data class PrayerOffsets(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
)

data class DailyPrayerTimes(
    val dateMillis: Long,
    val fajrMillis: Long,
    val sunriseMillis: Long,
    val dhuhrMillis: Long,
    val asrMillis: Long,
    val sunsetMillis: Long,
    val maghribMillis: Long,
    val ishaMillis: Long,
    val timezoneId: String,
    val sourceLabel: String = "Offline Astronomical Calculation"
) {
    val daylightDurationMillis: Long
        get() = (sunsetMillis - sunriseMillis).coerceAtLeast(0L)

    fun timeFor(prayer: PrayerName): Long = when (prayer) {
        PrayerName.FAJR -> fajrMillis
        PrayerName.SUNRISE -> sunriseMillis
        PrayerName.DHUHR -> dhuhrMillis
        PrayerName.ASR -> asrMillis
        PrayerName.SUNSET -> sunsetMillis
        PrayerName.MAGHRIB -> maghribMillis
        PrayerName.ISHA -> ishaMillis
    }

    fun fiveObligatoryPrayers(): List<Pair<PrayerName, Long>> = listOf(
        PrayerName.FAJR to fajrMillis,
        PrayerName.DHUHR to dhuhrMillis,
        PrayerName.ASR to asrMillis,
        PrayerName.MAGHRIB to maghribMillis,
        PrayerName.ISHA to ishaMillis
    )
}

data class PrayerStatusInfo(
    val currentWaqt: PrayerName,
    val nextPrayer: PrayerName,
    val nextPrayerTimeMillis: Long,
    val remainingMillis: Long,
    val progressFraction: Float
)
