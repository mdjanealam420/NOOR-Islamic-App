package com.example.domain.prayer

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure Kotlin astronomical Islamic Prayer Time Calculator based on Jean Meeus solar algorithms
 * (matching BatoulApps Adhan / PrayTimes precision), supporting full offline calculations
 * across all timezones, Bangladesh Islamic Foundation / Karachi methods, Hanafi & Shafi Asr,
 * and high-latitude fallback.
 */
object PrayerCalculator {

    private const val DTR = Math.PI / 180.0
    private const val RTD = 180.0 / Math.PI

    fun calculateForDate(
        year: Int,
        month: Int, // 1..12
        day: Int,   // 1..31
        latitude: Double,
        longitude: Double,
        timezoneId: String,
        method: PrayerCalculationMethod = PrayerCalculationMethod.KARACHI,
        madhab: AsrMadhab = AsrMadhab.HANAFI,
        offsets: PrayerOffsets = PrayerOffsets()
    ): DailyPrayerTimes {
        val tz = TimeZone.getTimeZone(timezoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0
        val jd = julianDay(year, month, day) - longitude / (15.0 * 24.0)

        val sunDeclination = sunDeclination(jd + 0.5)
        val eqt = equationOfTime(jd + 0.5)
        val transitHours = 12.0 + tzOffsetHours - longitude / 15.0 - eqt

        val sunriseAngle = 0.8333 // standard atmospheric refraction + solar radius
        val sunriseDiff = hourAngleHours(latitude, sunDeclination, -sunriseAngle)
        val sunsetDiff = sunriseDiff

        var sunriseH = transitHours - sunriseDiff
        var sunsetH = transitHours + sunsetDiff

        val dhuhrH = transitHours + 1.0 / 60.0 // 1 min past zenith safety margin

        // Asr altitude angle: acot(shadowFactor + tan(|lat - decl|))
        val asrCot = madhab.shadowFactor + tan(kotlin.math.abs(latitude - sunDeclination) * DTR)
        val asrAltDeg = atan(1.0 / asrCot) * RTD
        val asrH = transitHours + hourAngleHours(latitude, sunDeclination, asrAltDeg)

        val fajrDiff = safeHourAngle(latitude, sunDeclination, -method.fajrAngle)
        var fajrH = if (!fajrDiff.isNaN()) {
            transitHours - fajrDiff
        } else {
            // High latitude fallback (Middle of the night / 1/7th night approximation)
            val nightDuration = 24.0 - (sunsetH - sunriseH)
            sunriseH - nightDuration * (method.fajrAngle / 60.0)
        }

        val maghribH = sunsetH + method.maghribOffsetMinutes / 60.0

        var ishaH = if (method.ishaMinutesAfterMaghrib != null) {
            maghribH + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            val ishaDiff = safeHourAngle(latitude, sunDeclination, -method.ishaAngle)
            if (!ishaDiff.isNaN()) {
                transitHours + ishaDiff
            } else {
                val nightDuration = 24.0 - (sunsetH - sunriseH)
                sunsetH + nightDuration * (method.ishaAngle / 60.0)
            }
        }

        // Apply user minute adjustments
        fajrH += offsets.fajr / 60.0
        sunriseH += offsets.sunrise / 60.0
        val finalDhuhrH = dhuhrH + offsets.dhuhr / 60.0
        val finalAsrH = asrH + offsets.asr / 60.0
        val finalMaghribH = maghribH + offsets.maghrib / 60.0
        ishaH += offsets.isha / 60.0

        val startOfDayCal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayStartMillis = startOfDayCal.timeInMillis

        fun hoursToMillis(h: Double): Long {
            val roundedMinutes = kotlin.math.round(h * 60.0).toLong()
            return dayStartMillis + roundedMinutes * 60_000L
        }

        return DailyPrayerTimes(
            dateMillis = dayStartMillis,
            fajrMillis = hoursToMillis(fajrH),
            sunriseMillis = hoursToMillis(sunriseH),
            dhuhrMillis = hoursToMillis(finalDhuhrH),
            asrMillis = hoursToMillis(finalAsrH),
            sunsetMillis = hoursToMillis(sunsetH),
            maghribMillis = hoursToMillis(finalMaghribH),
            ishaMillis = hoursToMillis(ishaH),
            timezoneId = timezoneId,
            sourceLabel = "Offline Astronomical Calculation"
        )
    }

    fun calculateMonthlyTimetable(
        year: Int,
        month: Int, // 1..12
        latitude: Double,
        longitude: Double,
        timezoneId: String,
        method: PrayerCalculationMethod,
        madhab: AsrMadhab,
        offsets: PrayerOffsets
    ): List<DailyPrayerTimes> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timezoneId)).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..daysInMonth).map { day ->
            calculateForDate(year, month, day, latitude, longitude, timezoneId, method, madhab, offsets)
        }
    }

    fun computeStatus(
        nowMillis: Long,
        today: DailyPrayerTimes,
        tomorrow: DailyPrayerTimes,
        yesterday: DailyPrayerTimes? = null
    ): PrayerStatusInfo {
        return when {
            nowMillis < today.fajrMillis -> {
                val prevWindowStart = yesterday?.ishaMillis ?: (today.fajrMillis - 8 * 3_600_000L)
                val total = (today.fajrMillis - prevWindowStart).coerceAtLeast(1L)
                val elapsed = (nowMillis - prevWindowStart).coerceIn(0L, total)
                PrayerStatusInfo(
                    currentWaqt = PrayerName.ISHA,
                    nextPrayer = PrayerName.FAJR,
                    nextPrayerTimeMillis = today.fajrMillis,
                    remainingMillis = today.fajrMillis - nowMillis,
                    progressFraction = elapsed.toFloat() / total.toFloat()
                )
            }
            nowMillis < today.sunriseMillis -> {
                val total = (today.sunriseMillis - today.fajrMillis).coerceAtLeast(1L)
                PrayerStatusInfo(
                    currentWaqt = PrayerName.FAJR,
                    nextPrayer = PrayerName.DHUHR,
                    nextPrayerTimeMillis = today.dhuhrMillis,
                    remainingMillis = today.dhuhrMillis - nowMillis,
                    progressFraction = (nowMillis - today.fajrMillis).toFloat() / total.toFloat()
                )
            }
            nowMillis < today.dhuhrMillis -> {
                val total = (today.dhuhrMillis - today.sunriseMillis).coerceAtLeast(1L)
                PrayerStatusInfo(
                    currentWaqt = PrayerName.SUNRISE,
                    nextPrayer = PrayerName.DHUHR,
                    nextPrayerTimeMillis = today.dhuhrMillis,
                    remainingMillis = today.dhuhrMillis - nowMillis,
                    progressFraction = (nowMillis - today.sunriseMillis).toFloat() / total.toFloat()
                )
            }
            nowMillis < today.asrMillis -> {
                val total = (today.asrMillis - today.dhuhrMillis).coerceAtLeast(1L)
                PrayerStatusInfo(
                    currentWaqt = PrayerName.DHUHR,
                    nextPrayer = PrayerName.ASR,
                    nextPrayerTimeMillis = today.asrMillis,
                    remainingMillis = today.asrMillis - nowMillis,
                    progressFraction = (nowMillis - today.dhuhrMillis).toFloat() / total.toFloat()
                )
            }
            nowMillis < today.maghribMillis -> {
                val total = (today.maghribMillis - today.asrMillis).coerceAtLeast(1L)
                PrayerStatusInfo(
                    currentWaqt = PrayerName.ASR,
                    nextPrayer = PrayerName.MAGHRIB,
                    nextPrayerTimeMillis = today.maghribMillis,
                    remainingMillis = today.maghribMillis - nowMillis,
                    progressFraction = (nowMillis - today.asrMillis).toFloat() / total.toFloat()
                )
            }
            nowMillis < today.ishaMillis -> {
                val total = (today.ishaMillis - today.maghribMillis).coerceAtLeast(1L)
                PrayerStatusInfo(
                    currentWaqt = PrayerName.MAGHRIB,
                    nextPrayer = PrayerName.ISHA,
                    nextPrayerTimeMillis = today.ishaMillis,
                    remainingMillis = today.ishaMillis - nowMillis,
                    progressFraction = (nowMillis - today.maghribMillis).toFloat() / total.toFloat()
                )
            }
            else -> {
                val total = (tomorrow.fajrMillis - today.ishaMillis).coerceAtLeast(1L)
                PrayerStatusInfo(
                    currentWaqt = PrayerName.ISHA,
                    nextPrayer = PrayerName.FAJR,
                    nextPrayerTimeMillis = tomorrow.fajrMillis,
                    remainingMillis = (tomorrow.fajrMillis - nowMillis).coerceAtLeast(0L),
                    progressFraction = ((nowMillis - today.ishaMillis).coerceAtLeast(0L)).toFloat() / total.toFloat()
                )
            }
        }
    }

    fun formatTime(millis: Long, timezoneId: String, use24Hour: Boolean = false): String {
        val pattern = if (use24Hour) "HH:mm" else "hh:mm a"
        val sdf = SimpleDateFormat(pattern, Locale.ENGLISH)
        sdf.timeZone = TimeZone.getTimeZone(timezoneId)
        return sdf.format(Date(millis))
    }

    fun formatCountdown(millis: Long): String {
        val totalSec = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSec / 3600L
        val mins = (totalSec % 3600L) / 60L
        val secs = totalSec % 60L
        return String.format(Locale.ENGLISH, "%02d:%02d:%02d", hours, mins, secs)
    }

    fun formatDuration(millis: Long, isBn: Boolean = false): String {
        val totalMin = (millis / 60_000L).coerceAtLeast(0L)
        val h = totalMin / 60L
        val m = totalMin % 60L
        return if (isBn) "${h} ঘণ্টা ${m} মি." else "${h}h ${m}m"
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunDeclination(jd: Double): Double {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(g * DTR) + 0.020 * sin(2.0 * g * DTR))
        val e = 23.439 - 0.00000036 * d
        return asin(sin(e * DTR) * sin(l * DTR)) * RTD
    }

    private fun equationOfTime(jd: Double): Double {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(g * DTR) + 0.020 * sin(2.0 * g * DTR))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2(cos(e * DTR) * sin(l * DTR), cos(l * DTR)) * RTD / 15.0
        return q / 15.0 - fixHour(ra)
    }

    private fun hourAngleHours(lat: Double, decl: Double, altDeg: Double): Double {
        val cosVal = (sin(altDeg * DTR) - sin(lat * DTR) * sin(decl * DTR)) /
            (cos(lat * DTR) * cos(decl * DTR))
        val clamped = cosVal.coerceIn(-1.0, 1.0)
        return acos(clamped) * RTD / 15.0
    }

    private fun safeHourAngle(lat: Double, decl: Double, altDeg: Double): Double {
        val cosVal = (sin(altDeg * DTR) - sin(lat * DTR) * sin(decl * DTR)) /
            (cos(lat * DTR) * cos(decl * DTR))
        if (cosVal < -1.0 || cosVal > 1.0) return Double.NaN
        return acos(cosVal) * RTD / 15.0
    }

    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }

    private fun fixHour(h: Double): Double {
        val res = h - 24.0 * floor(h / 24.0)
        return if (res < 0) res + 24.0 else res
    }
}
