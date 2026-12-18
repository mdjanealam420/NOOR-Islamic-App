package com.example.domain.prayer

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.floor

data class HijriDate(
    val day: Int,
    val month: Int, // 1..12
    val year: Int
) {
    fun monthNameEn(): String = MONTH_NAMES_EN.getOrElse(month - 1) { "" }
    fun monthNameBn(): String = MONTH_NAMES_BN.getOrElse(month - 1) { "" }
    fun isRamadan(): Boolean = month == 9

    fun formatted(isBengali: Boolean): String {
        return if (isBengali) {
            "${toBengaliDigits(day)} ${monthNameBn()}, ${toBengaliDigits(year)} হিজরি"
        } else {
            "$day ${monthNameEn()} $year AH"
        }
    }

    companion object {
        val MONTH_NAMES_EN = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        val MONTH_NAMES_BN = listOf(
            "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
            "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান",
            "রমযান", "শাওয়াল", "জিলকদ", "জিলহজ"
        )
    }
}

data class IslamicImportantDay(
    val hijriMonth: Int,
    val hijriDay: Int,
    val titleEn: String,
    val titleBn: String,
    val descriptionEn: String,
    val descriptionBn: String
)

object HijriCalendarEngine {

    val importantDays = listOf(
        IslamicImportantDay(1, 1, "Islamic New Year", "হিজরি নববর্ষ", "1st of Muharram", "মুহাররমের প্রথম দিন"),
        IslamicImportantDay(1, 10, "Day of Ashura", "আশুরা", "10th of Muharram — Recommended Sunnah fast", "১০ই মুহাররম — নফল রোযার ফযিলতপূর্ণ দিন"),
        IslamicImportantDay(3, 12, "12th Rabi' al-Awwal", "১২ই রবিউল আউয়াল", "Birth & Passing of Prophet Muhammad (PBUH)", "রাসূলুল্লাহ (সা.)-এর সিরাত স্মরণ"),
        IslamicImportantDay(7, 27, "Isra and Mi'raj", "শবে মিরাজ", "27th of Rajab", "২৭শে রজব"),
        IslamicImportantDay(8, 15, "Mid-Sha'ban (Shab-e-Barat)", "শবে বরাত (নিসফ শাবান)", "15th of Sha'ban", "১৫ই শাবান"),
        IslamicImportantDay(9, 1, "Start of Ramadan", "পবিত্র রমযান শুরু", "First day of blessed fasting month", "সিয়াম সাধনার মহিমান্বিত মাসের সূচনা"),
        IslamicImportantDay(9, 27, "Laylatul Qadr (Odd Nights 21-29)", "লাইলাতুল কদর (শেষ দশকের বিজোড় রাত)", "Night of Decree — better than a thousand months", "হাজার মাসের চেয়েও উত্তম রাত"),
        IslamicImportantDay(10, 1, "Eid al-Fitr", "পবিত্র ঈদুল ফিতর", "Festival of breaking the fast", "সিয়াম শেষে আনন্দের ঈদ"),
        IslamicImportantDay(12, 9, "Day of Arafah", "আরাফার দিন", "9th Dhu al-Hijjah — Recommended fast for non-pilgrims", "৯ই জিলহজ — নফল রোযার বিশেষ ফযিলত"),
        IslamicImportantDay(12, 10, "Eid al-Adha", "পবিত্র ঈদুল আযহা", "10th Dhu al-Hijjah — Festival of Sacrifice", "১০ই জিলহজ — ত্যাগের মহিমান্বিত ঈদ")
    )

    /**
     * Kuwaiti / Tabular Civil Hijri conversion algorithm with optional user moon-sighting offset (-2..+2 days).
     */
    fun gregorianToHijri(year: Int, month: Int, day: Int, offsetDays: Int = 0): HijriDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(year, month - 1, day, 12, 0, 0)
            add(Calendar.DAY_OF_MONTH, offsetDays)
        }
        val gY = cal.get(Calendar.YEAR)
        val gM = cal.get(Calendar.MONTH) + 1
        val gD = cal.get(Calendar.DAY_OF_MONTH)

        val jd = gregorianToJulianDay(gY, gM, gD)
        return julianDayToHijri(jd)
    }

    fun gregorianToHijri(millis: Long, timezoneId: String, offsetDays: Int = 0): HijriDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timezoneId)).apply {
            timeInMillis = millis
        }
        return gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            offsetDays
        )
    }

    fun hijriToGregorian(hijriYear: Int, hijriMonth: Int, hijriDay: Int, offsetDays: Int = 0): Triple<Int, Int, Int> {
        val jd = hijriToJulianDay(hijriYear, hijriMonth, hijriDay) - offsetDays
        return julianDayToGregorian(jd)
    }

    fun daysInHijriMonth(hijriYear: Int, hijriMonth: Int): Int {
        // Odd months 30, even months 29, 12th month 30 in leap year
        return if (hijriMonth % 2 == 1) 30
        else if (hijriMonth == 12 && isHijriLeapYear(hijriYear)) 30
        else 29
    }

    private fun isHijriLeapYear(year: Int): Boolean = ((11 * year + 14) % 30) < 11

    private fun hijriToJulianDay(y: Int, m: Int, d: Int): Int {
        return ((11 * y + 3) / 30) + 354 * y + 30 * m - ((m - 1) / 2) + d + 1948440 - 385
    }

    private fun julianDayToGregorian(jd: Int): Triple<Int, Int, Int> {
        val l0 = jd + 68569
        val n = (4 * l0) / 146097
        val l1 = l0 - (146097 * n + 3) / 4
        val i = (4000 * (l1 + 1)) / 1461001
        val l2 = l1 - (1461 * i) / 4 + 31
        val j = (80 * l2) / 2447
        val day = l2 - (2447 * j) / 80
        val l3 = j / 11
        val month = j + 2 - 12 * l3
        val year = 100 * (n - 49) + i + l3
        return Triple(year, month, day)
    }

    private fun gregorianToJulianDay(y: Int, m: Int, d: Int): Int {
        var year = y
        var month = m
        if (month < 3) {
            year -= 1
            month += 12
        }
        val a = floor(year / 100.0).toInt()
        val b = 2 - a + floor(a / 4.0).toInt()
        return floor(365.25 * (year + 4716)).toInt() +
            floor(30.6001 * (month + 1)).toInt() + d + b - 1524
    }

    private fun julianDayToHijri(jd: Int): HijriDate {
        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        var rem = l - 10631 * n + 354
        val j = (floor((10985 - rem) / 5316.0).toInt()) *
            (floor((50 * rem) / 17719.0).toInt()) +
            (floor(rem / 5670.0).toInt()) *
            (floor((43 * rem) / 15238.0).toInt())
        rem = rem - (floor((30 - j) / 15.0).toInt()) *
            (floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt()) *
            (floor((15238 * j) / 43.0).toInt()) + 29
        val m = floor((24 * rem) / 709.0).toInt()
        val d = rem - floor((709 * m) / 24.0).toInt()
        val y = 30 * n + j - 30
        return HijriDate(day = d, month = m, year = y)
    }
}

fun toBengaliDigits(value: Int): String = toBengaliDigits(value.toString())

fun toBengaliDigits(input: String): String {
    val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    val sb = StringBuilder(input.length)
    for (ch in input) {
        if (ch in '0'..'9') sb.append(bnDigits[ch - '0'])
        else sb.append(ch)
    }
    return sb.toString()
}
