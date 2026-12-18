package com.example.ui.screens

import com.example.domain.prayer.PrayerName
import com.example.i18n.NoorStrings

fun prayerDisplayName(prayer: PrayerName, strings: NoorStrings): String = when (prayer) {
    PrayerName.FAJR -> strings.fajr
    PrayerName.SUNRISE -> strings.sunrise
    PrayerName.DHUHR -> strings.dhuhr
    PrayerName.ASR -> strings.asr
    PrayerName.SUNSET -> strings.sunset
    PrayerName.MAGHRIB -> strings.maghrib
    PrayerName.ISHA -> strings.isha
}

fun prayerArabicName(prayer: PrayerName): String = when (prayer) {
    PrayerName.FAJR -> "الفجر"
    PrayerName.SUNRISE -> "الشروق"
    PrayerName.DHUHR -> "الظهر"
    PrayerName.ASR -> "العصر"
    PrayerName.SUNSET -> "الغروب"
    PrayerName.MAGHRIB -> "المغرب"
    PrayerName.ISHA -> "العشاء"
}
