package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.assets.BundledContentRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NOOR", appName)
    }

    @Test
    fun `bundled juz amma duas and asma ul husna are complete`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = BundledContentRepository(context)

        val surahs = repo.getJuzAmmaSurahs()
        assertEquals(37, surahs.size)
        assertEquals(78, surahs.first().number)
        assertEquals(114, surahs.last().number)
        assertEquals(564, surahs.sumOf { it.ayahs.size })
        assertTrue(surahs.all { s ->
            s.ayahs.all { a ->
                a.arabic.isNotBlank() &&
                    a.bnPronunciation.isNotBlank() &&
                    a.bnTranslation.isNotBlank() &&
                    a.enTranslation.isNotBlank()
            }
        })

        val duas = repo.getDuas()
        assertTrue(duas.size >= 25)

        val names = repo.getAsmaUlHusna()
        assertEquals(99, names.size)

        val cities = repo.getCities()
        assertTrue(cities.any { it.nameEn == "Dhaka" })
    }
}
