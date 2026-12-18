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
        assertTrue(hanafi.asrMillis < hanafi.maghribMillis)
        assertTrue(hanafi.maghribMillis < hanafi.ishaMillis)
        assertTrue("Hanafi Asr must be later than Shafi Asr", hanafi.asrMillis > shafi.asrMillis)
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
    fun hijriConversion_producesValidMonthAndDay() {
        val hijri = HijriCalendarEngine.gregorianToHijri(2026, 3, 20)
        assertTrue(hijri.year in 1446..1448)
        assertTrue(hijri.month in 1..12)
        assertTrue(hijri.day in 1..30)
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
    fun bundledAssets_juzAmmaDuas99NamesCities_areComplete() {
        val assetsDir = listOf(
            java.io.File("src/main/assets"),
            java.io.File("app/src/main/assets")
        ).first { it.exists() }

        val quranText = java.io.File(assetsDir, "juz_amma.json").readText()
        assertTrue(quranText.contains("\"number\": 78"))
        assertTrue(quranText.contains("\"number\": 114"))
        assertTrue(quranText.contains("قُلْ هُوَ ٱللَّهُ أَحَدٌ"))

        val duasText = java.io.File(assetsDir, "duas.json").readText()
        assertTrue(duasText.contains("MORNING_AZKAR"))
        assertTrue(duasText.contains("RAMADAN"))

        val asmaText = java.io.File(assetsDir, "asma_ul_husna.json").readText()
        assertTrue(asmaText.contains("\"number\": 1"))
        assertTrue(asmaText.contains("\"number\": 99"))

        val citiesText = java.io.File(assetsDir, "cities.json").readText()
        assertTrue(citiesText.contains("Dhaka"))
    }
}
