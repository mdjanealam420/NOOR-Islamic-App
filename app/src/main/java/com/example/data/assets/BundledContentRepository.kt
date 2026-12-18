package com.example.data.assets

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class BundledContentRepository(private val context: Context) {

    @Volatile
    private var cachedSurahs: List<SurahItem>? = null

    @Volatile
    private var cachedDuas: List<DuaItem>? = null

    @Volatile
    private var cachedAsmaNames: List<AsmaNameItem>? = null

    @Volatile
    private var cachedCities: List<CityOption>? = null

    suspend fun getJuzAmmaSurahs(): List<SurahItem> = cachedSurahs ?: withContext(Dispatchers.IO) {
        cachedSurahs?.let { return@withContext it }
        val jsonStr = context.assets.open("juz_amma.json").bufferedReader().use { it.readText() }
        val root = JSONObject(jsonStr)
        val surahsArr = root.getJSONArray("surahs")
        val list = ArrayList<SurahItem>(surahsArr.length())
        for (i in 0 until surahsArr.length()) {
            val sObj = surahsArr.getJSONObject(i)
            val ayahsArr = sObj.getJSONArray("ayahs")
            val ayahs = ArrayList<AyahItem>(ayahsArr.length())
            for (j in 0 until ayahsArr.length()) {
                val aObj = ayahsArr.getJSONObject(j)
                ayahs.add(
                    AyahItem(
                        numberInSurah = aObj.getInt("numberInSurah"),
                        globalNumber = aObj.getInt("globalNumber"),
                        arabic = aObj.getString("arabic"),
                        bnPronunciation = aObj.getString("bnPronunciation"),
                        bnTranslation = aObj.getString("bnTranslation"),
                        enTransliteration = aObj.getString("enTransliteration"),
                        enTranslation = aObj.getString("enTranslation"),
                        audioUrl = aObj.getString("audioUrl")
                    )
                )
            }
            list.add(
                SurahItem(
                    number = sObj.getInt("number"),
                    arabicName = sObj.getString("arabicName"),
                    englishName = sObj.getString("englishName"),
                    englishNameTranslation = sObj.getString("englishNameTranslation"),
                    bengaliName = sObj.getString("bengaliName"),
                    bengaliMeaning = sObj.getString("bengaliMeaning"),
                    revelationType = sObj.getString("revelationType"),
                    numberOfAyahs = sObj.getInt("numberOfAyahs"),
                    surahAudioUrl = sObj.getString("surahAudioUrl"),
                    ayahs = ayahs
                )
            )
        }
        cachedSurahs = list
        list
    }

    suspend fun getSurahByNumber(number: Int): SurahItem? {
        return getJuzAmmaSurahs().firstOrNull { it.number == number }
    }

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
}
