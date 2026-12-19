package com.example.data.assets

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class BundledContentRepository(private val context: Context) {

    @Volatile private var cachedSurahs: List<SurahItem>? = null
    @Volatile private var cachedDuas: List<DuaItem>? = null
    @Volatile private var cachedAsmaNames: List<AsmaNameItem>? = null
    @Volatile private var cachedCities: List<CityOption>? = null
    @Volatile private var cachedHadiths: List<HadithItem>? = null
    @Volatile private var cachedHolidays: List<HolidayItem>? = null

    suspend fun getAllSurahs(): List<SurahItem> = cachedSurahs ?: withContext(Dispatchers.IO) {
        cachedSurahs?.let { return@withContext it }
        val jsonStr = context.assets.open("quran_full.json").bufferedReader().use { it.readText() }
        val arr = JSONObject(jsonStr).getJSONArray("s")
        val list = ArrayList<SurahItem>(arr.length())
        for (i in 0 until arr.length()) {
            val sObj = arr.getJSONObject(i)
            val sNum = sObj.getInt("n")
            val ayahsArr = sObj.getJSONArray("ay")
            val ayahs = ArrayList<AyahItem>(ayahsArr.length())
            for (j in 0 until ayahsArr.length()) {
                val aObj = ayahsArr.getJSONObject(j)
                val gNum = aObj.getInt("g")
                val rawArabic = aObj.getString("a").replace("\ufeff", "").trim()
                val rawPron = aObj.getString("p")
                    .replace("লইয়্যাকা নাসতাঈন", "ইয়্যাকা নাসতাঈন")
                    .trim()
                ayahs.add(
                    AyahItem(
                        numberInSurah = aObj.getInt("n"),
                        globalNumber = gNum,
                        juz = aObj.optInt("j", sObj.optInt("jz", 1)),
                        arabic = rawArabic,
                        bnPronunciation = rawPron,
                        bnTranslation = aObj.getString("b").trim(),
                        enTransliteration = rawPron,
                        enTranslation = aObj.getString("e").trim(),
                        audioUrl = QuranReciter.ALAFASY.ayahAudioUrl(gNum)
                    )
                )
            }
            list.add(
                SurahItem(
                    number = sNum,
                    arabicName = sObj.getString("an"),
                    englishName = sObj.getString("en"),
                    englishNameTranslation = sObj.getString("et"),
                    bengaliName = sObj.getString("bn"),
                    bengaliMeaning = sObj.getString("et"),
                    revelationType = sObj.getString("rt"),
                    numberOfAyahs = sObj.getInt("c"),
                    juzStart = sObj.optInt("jz", 1),
                    surahAudioUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/$sNum.mp3",
                    ayahs = ayahs
                )
            )
        }
        cachedSurahs = list
        list
    }

    suspend fun getJuzAmmaSurahs(): List<SurahItem> =
        getAllSurahs().filter { it.number >= 78 }

    suspend fun getSurahByNumber(number: Int): SurahItem? =
        getAllSurahs().firstOrNull { it.number == number }

    suspend fun getDuas(): List<DuaItem> = cachedDuas ?: withContext(Dispatchers.IO) {
        cachedDuas?.let { return@withContext it }
        val jsonStr = context.assets.open("duas.json").bufferedReader().use { it.readText() }
        val arr = JSONObject(jsonStr).getJSONArray("duas")
        val list = ArrayList<DuaItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                DuaItem(
                    id = obj.getString("id"),
                    category = DuaCategory.fromId(obj.getString("category")),
                    titleEn = obj.getString("titleEn"),
                    titleBn = obj.getString("titleBn"),
                    arabic = obj.getString("arabic"),
                    bnPronunciation = obj.getString("bnPronunciation"),
                    bnMeaning = obj.getString("bnMeaning"),
                    enTransliteration = obj.getString("enTransliteration"),
                    enTranslation = obj.getString("enTranslation"),
                    reference = obj.getString("reference"),
                    targetCount = obj.optInt("targetCount", 1)
                )
            )
        }
        cachedDuas = list
        list
    }

    suspend fun getAsmaUlHusna(): List<AsmaNameItem> = cachedAsmaNames ?: withContext(Dispatchers.IO) {
        cachedAsmaNames?.let { return@withContext it }
        val jsonStr = context.assets.open("asma_ul_husna.json").bufferedReader().use { it.readText() }
        val arr = JSONObject(jsonStr).getJSONArray("names")
        val list = ArrayList<AsmaNameItem>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                AsmaNameItem(
                    number = obj.getInt("number"),
                    arabic = obj.getString("arabic"),
                    transliteration = obj.getString("transliteration"),
                    bnPronunciation = obj.getString("bnPronunciation"),
                    bnMeaning = obj.getString("bnMeaning"),
                    enMeaning = obj.getString("enMeaning")
                )
            )
        }
        cachedAsmaNames = list
        list
    }

    suspend fun getCities(): List<CityOption> = cachedCities ?: withContext(Dispatchers.IO) {
        cachedCities?.let { return@withContext it }
        val jsonStr = context.assets.open("cities.json").bufferedReader().use { it.readText() }
        val arr = JSONObject(jsonStr).getJSONArray("cities")
        val list = ArrayList<CityOption>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                CityOption(
                    nameEn = obj.getString("nameEn"),
                    nameBn = obj.getString("nameBn"),
                    country = obj.getString("country"),
                    lat = obj.getDouble("lat"),
                    lng = obj.getDouble("lng"),
                    tz = obj.getString("tz"),
                    defaultMethodId = obj.getString("method")
                )
            )
        }
        cachedCities = list
        list
    }

    suspend fun getDailyHadiths(): List<HadithItem> = cachedHadiths ?: withContext(Dispatchers.IO) {
        cachedHadiths?.let { return@withContext it }
        val jsonStr = context.assets.open("hadith_daily.json").bufferedReader().use { it.readText() }
        val arr = JSONObject(jsonStr).getJSONArray("hadiths")
        val list = ArrayList<HadithItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                HadithItem(
                    id = o.getInt("id"),
                    arabic = o.getString("arabic"),
                    bn = o.getString("bn"),
                    en = o.getString("en"),
                    reference = o.getString("reference")
                )
            )
        }
        cachedHadiths = list
        list
    }

    suspend fun getBangladeshHolidays(): List<HolidayItem> = cachedHolidays ?: withContext(Dispatchers.IO) {
        cachedHolidays?.let { return@withContext it }
        val jsonStr = context.assets.open("bd_holidays.json").bufferedReader().use { it.readText() }
        val arr = JSONObject(jsonStr).getJSONArray("holidays")
        val list = ArrayList<HolidayItem>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                HolidayItem(
                    month = o.getInt("month"),
                    day = o.getInt("day"),
                    titleEn = o.getString("titleEn"),
                    titleBn = o.getString("titleBn"),
                    type = o.getString("type"),
                    hijriLabel = o.optString("hijri", "")
                )
            )
        }
        cachedHolidays = list
        list
    }
}
