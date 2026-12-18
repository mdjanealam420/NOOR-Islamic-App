package com.example

import com.example.domain.prayer.AsrMadhab
import com.example.domain.prayer.HijriCalendarEngine
import com.example.domain.prayer.PrayerCalculationMethod
import com.example.domain.prayer.PrayerCalculator
import com.example.domain.qibla.QiblaCalculator
import com.example.domain.zakat.NisabBasis
import com.example.domain.zakat.ZakatCalculator
import com.example.domain.zakat.ZakatInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoorDomainUnitTest {

    @Test
    fun dhakaPrayerTimes_areStrictlyOrdered_andHanafiLaterThanShafi() {
        val hanafi = PrayerCalculator.calculateForDate(
            year = 2026,
            month = 3,
            day = 15,
            latitude = 23.8103,
            longitude = 90.4125,
            timezoneId = "Asia/Dhaka",
            method = PrayerCalculationMethod.KARACHI,
            madhab = AsrMadhab.HANAFI
        )
        val shafi = PrayerCalculator.calculateForDate(
            year = 2026,
            month = 3,
            day = 15,
            latitude = 23.8103,
            longitude = 90.4125,
            timezoneId = "Asia/Dhaka",
            method = PrayerCalculationMethod.KARACHI,
            madhab = AsrMadhab.SHAFI
        )

        assertTrue(hanafi.fajrMillis < hanafi.sunriseMillis)
        assertTrue(hanafi.sunriseMillis < hanafi.dhuhrMillis)
        assertTrue(hanafi.dhuhrMillis < hanafi.asrMillis)
        assertTrue(hanafi.asrMillis < hanafi.sunsetMillis)
        assertTrue(hanafi.sunsetMillis <= hanafi.maghribMillis)
        assertTrue(hanafi.maghribMillis < hanafi.ishaMillis)
        assertTrue(hanafi.daylightDurationMillis > 0L)
        assertTrue("Hanafi Asr must be later than Shafi Asr", hanafi.asrMillis > shafi.asrMillis)
    }

    @Test
    fun computeStatus_beforeFajr_usesRealYesterdayIsha() {
        val yesterday = PrayerCalculator.calculateForDate(
            year = 2026, month = 3, day = 14,
            latitude = 23.8103, longitude = 90.4125, timezoneId = "Asia/Dhaka",
            method = PrayerCalculationMethod.KARACHI, madhab = AsrMadhab.HANAFI
        )
        val today = PrayerCalculator.calculateForDate(
            year = 2026, month = 3, day = 15,
            latitude = 23.8103, longitude = 90.4125, timezoneId = "Asia/Dhaka",
            method = PrayerCalculationMethod.KARACHI, madhab = AsrMadhab.HANAFI
        )
        val tomorrow = PrayerCalculator.calculateForDate(
            year = 2026, month = 3, day = 16,
            latitude = 23.8103, longitude = 90.4125, timezoneId = "Asia/Dhaka",
            method = PrayerCalculationMethod.KARACHI, madhab = AsrMadhab.HANAFI
        )

        val now = (yesterday.ishaMillis + today.fajrMillis) / 2L
        val status = PrayerCalculator.computeStatus(now, today, tomorrow, yesterday)
        assertEquals(com.example.domain.prayer.PrayerName.ISHA, status.currentWaqt)
        assertEquals(com.example.domain.prayer.PrayerName.FAJR, status.nextPrayer)
        assertEquals(today.fajrMillis - now, status.remainingMillis)
        assertTrue("Expected progress ~0.5, got ${status.progressFraction}", status.progressFraction in 0.48f..0.52f)
    }

    @Test
    fun qiblaBearingAndDistance_forDhaka_areAccurate() {
        val bearing = QiblaCalculator.calculateBearingDegrees(23.8103, 90.4125)
        val distanceKm = QiblaCalculator.distanceToKaabaKm(23.8103, 90.4125)

        // Dhaka to Makkah is ~277.6 degrees (W), ~5175 km
        assertTrue("Expected bearing ~277.6, got $bearing", bearing in 275.0..280.0)
        assertEquals("W", QiblaCalculator.cardinalLabel(bearing))
        assertTrue("Expected distance ~5170km, got $distanceKm", distanceKm in 5050.0..5300.0)
    }

    @Test
    fun hijriConversion_producesValidMonthAndDay_andRoundTrips() {
        val hijri = HijriCalendarEngine.gregorianToHijri(2026, 3, 20)
        assertTrue(hijri.year in 1446..1448)
        assertTrue(hijri.month in 1..12)
        assertTrue(hijri.day in 1..30)

        val roundTrip = HijriCalendarEngine.hijriToGregorian(hijri.year, hijri.month, hijri.day)
        assertEquals(Triple(2026, 3, 20), roundTrip)
    }

    @Test
    fun zakatCalculator_respectsNisabAndComputesTwoPointFivePercent() {
        val below = ZakatCalculator.calculate(
            ZakatInput(cashInHand = 10_000.0, silverPricePerGram = 175.0, nisabBasis = NisabBasis.SILVER)
        )
        assertFalse(below.isEligible)
        assertEquals(0.0, below.zakatDue, 0.01)

        val above = ZakatCalculator.calculate(
            ZakatInput(
                cashInHand = 200_000.0,
                bankSavings = 300_000.0,
                liabilities = 50_000.0,
                silverPricePerGram = 175.0,
                nisabBasis = NisabBasis.SILVER
            )
        )
        assertTrue(above.isEligible)
        assertEquals(450_000.0, above.netZakatableWealth, 0.01)
        assertEquals(11_250.0, above.zakatDue, 0.01)
    }

    @Test
    fun bundledAssets_fullQuranDuasHadithHolidays99NamesCities_areComplete() {
        val assetsDir = listOf(
            java.io.File("src/main/assets"),
            java.io.File("app/src/main/assets")
        ).first { it.exists() }

        val fullQuranText = java.io.File(assetsDir, "quran_full.json").readText()
        assertTrue(fullQuranText.contains("\"s\":"))
        assertTrue(fullQuranText.contains("\"n\":1"))
        assertTrue(fullQuranText.contains("\"n\":114"))
        assertTrue(fullQuranText.contains("Al-Fatiha") || fullQuranText.contains("Al-Faatiha") || fullQuranText.contains("ٱلْفَاتِحَةِ") || fullQuranText.contains("الفاتحة"))

        val quranText = java.io.File(assetsDir, "juz_amma.json").readText()
        assertTrue(quranText.contains("\"number\": 78"))
        assertTrue(quranText.contains("\"number\": 114"))
        assertTrue(quranText.contains("قُلْ هُوَ ٱللَّهُ أَحَدٌ"))

        val duasText = java.io.File(assetsDir, "duas.json").readText()
        val expectedCategories = com.example.data.assets.DuaCategory.entries.filter { it.id != "ALL" }
        expectedCategories.forEach { cat ->
            assertTrue("Missing Dua category ${cat.id} in duas.json", duasText.contains("\"${cat.id}\""))
        }

        val hadithText = java.io.File(assetsDir, "hadith_daily.json").readText()
        assertTrue(hadithText.contains("\"reference\""))
        assertTrue(hadithText.contains("\"arabic\""))

        val holidaysText = java.io.File(assetsDir, "bd_holidays.json").readText()
        assertTrue(holidaysText.contains("FIXED_BD"))
        assertTrue(holidaysText.contains("ISLAMIC_EST"))

        val asmaText = java.io.File(assetsDir, "asma_ul_husna.json").readText()
        assertTrue(asmaText.contains("\"number\": 1"))
        assertTrue(asmaText.contains("\"number\": 99"))

        val citiesText = java.io.File(assetsDir, "cities.json").readText()
        assertTrue(citiesText.contains("Dhaka"))
    }
}
