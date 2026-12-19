package com.example.ui.screens

import com.example.domain.prayer.PrayerName
import com.example.i18n.NoorStrings
import java.util.Locale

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

fun formatMinutesOfDay(minutesOfDay: Int, use24Hour: Boolean): String {
    if (minutesOfDay < 0) return "—"
    val h24 = (minutesOfDay / 60) % 24
    val m = minutesOfDay % 60
    return if (use24Hour) {
        String.format(Locale.ENGLISH, "%02d:%02d", h24, m)
    } else {
        val period = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        String.format(Locale.ENGLISH, "%02d:%02d %s", h12, m, period)
    }
}
