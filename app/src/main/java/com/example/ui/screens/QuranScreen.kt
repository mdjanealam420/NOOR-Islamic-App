package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.assets.SurahItem
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.UserPreferences
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.AyahNumberMedallion
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.components.LuxuryCard
import com.example.ui.components.isLuxuryDarkTheme
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DeepGold
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftIvory

private enum class QuranFilter { ALL, JUZ_AMMA, JUZ, FAVORITES, BOOKMARKS, DOWNLOADED }

@Composable
fun QuranScreen(
    surahs: List<SurahItem>,
    prefs: UserPreferences,
    favoriteSurahIds: Set<String>,
    bookmarks: List<QuranBookmarkEntity>,
    downloadedSurahs: Set<Int>,
    downloadProgress: Map<Int, Float>,
    onOpenSurah: (Int, Int) -> Unit,
    onToggleFavoriteSurah: (SurahItem, Boolean) -> Unit,
    onDownloadSurah: (SurahItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val isDark = isLuxuryDarkTheme()
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(QuranFilter.ALL) }
    var selectedJuz by remember { mutableIntStateOf(30) }

    val lastReadSurah = remember(surahs, prefs.lastReadSurah) {
        surahs.firstOrNull { it.number == prefs.lastReadSurah }
    }

    val filteredSurahs = remember(surahs, query, activeFilter, selectedJuz, favoriteSurahIds, downloadedSurahs) {
        surahs.filter { s ->
            val matchesQuery = query.isBlank() ||
                s.englishName.contains(query, ignoreCase = true) ||
                s.bengaliName.contains(query, ignoreCase = true) ||
                s.englishNameTranslation.contains(query, ignoreCase = true) ||
                s.number.toString() == query.trim()
            val matchesFilter = when (activeFilter) {
                QuranFilter.ALL -> true
                QuranFilter.JUZ_AMMA -> s.number in 78..114
                QuranFilter.JUZ -> s.ayahs.any { it.juz == selectedJuz } || s.juzStart == selectedJuz
                QuranFilter.FAVORITES -> favoriteSurahIds.contains(s.number.toString())
                QuranFilter.DOWNLOADED -> downloadedSurahs.contains(s.number)
                QuranFilter.BOOKMARKS -> true
            }
            matchesQuery && matchesFilter
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Luxury Editorial Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(MatteBlack)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_luxury_quran_gold_1797609621363),
                    contentDescription = "Al-Quran Header",
                    modifier = Modifier.matchParentSize().alpha(0.45f),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(MatteBlack.copy(alpha = 0.72f), DarkForestGreen.copy(alpha = 0.88f))
                            )
                        )
                )
                IslamicGeometricOverlay(
                    modifier = Modifier.matchParentSize(),
                    lineColor = ChampagneGold.copy(alpha = 0.06f),
                    cellSizeDp = 56.dp
                )
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                    Text(
                        text = "القرآن الكريم",
                        fontFamily = AmiriFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneHighlight
                    )
                    Text(
                        text = strings.fullQuranTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.headlineMedium.fontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SoftIvory
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isBn) "১১৪ সূরা · ৩০ পারা · ৬,২৩৬ আয়াত অফলাইন"
                        else "114 Surahs · 30 Juz · 6,236 Ayahs Offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftIvory.copy(alpha = 0.78f)
                    )
                    if (lastReadSurah != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onOpenSurah(lastReadSurah.number, prefs.lastReadAyah) }
                                .testTag("continue_reading_card"),
                            color = MatteBlack.copy(alpha = 0.62f),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.42f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = strings.continueReading.uppercase(),
                                        fontSize = 9.sp,
                                        letterSpacing = 1.4.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ChampagneGold
                                    )
                                    Text(
                                        text = if (isBn) "${lastReadSurah.bengaliName} · আয়াত ${toBengaliDigits(prefs.lastReadAyah)}"
                                        else "${lastReadSurah.englishName} · Ayah ${prefs.lastReadAyah}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SoftIvory,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(shape = CircleShape, color = ChampagneGold) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = strings.continueReading,
                                        tint = MatteBlack,
                                        modifier = Modifier.padding(8.dp).size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (surahs.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = ChampagneGold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isBn) "সম্পূর্ণ কুরআন লোড হচ্ছে..." else "Loading full Quran (114 Surahs)...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            return@LazyColumn
        }

        // Search
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = if (isDark) ChampagneGold else DeepEmerald) },
                placeholder = { Text(strings.searchSurahHint) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("quran_search_input"),
                shape = RoundedCornerShape(20.dp),
                singleLine = true
            )
        }

        // Luxury Filter Pills
        item {
            val pills = listOf(
                QuranFilter.ALL to strings.allSurahs,
                QuranFilter.JUZ_AMMA to (if (isBn) "জুয আম্মা" else "Juz Amma"),
                QuranFilter.JUZ to strings.juzTab,
                QuranFilter.FAVORITES to strings.favorites,
                QuranFilter.BOOKMARKS to "${strings.bookmarks} (${bookmarks.size})",
                QuranFilter.DOWNLOADED to "${strings.downloaded} (${downloadedSurahs.size})"
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(pills) { (filter, label) ->
                    val selected = activeFilter == filter
                    Surface(
                        shape = CircleShape,
                        color = if (selected) DeepEmerald else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) ChampagneGold else ChampagneGold.copy(alpha = 0.28f)
                        ),
                        modifier = Modifier.clickable { activeFilter = filter }
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) ChampagneHighlight else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        if (activeFilter == QuranFilter.JUZ) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items((1..30).toList()) { juzNum ->
                        val active = selectedJuz == juzNum
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) ChampagneGold else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                            modifier = Modifier.clickable { selectedJuz = juzNum }
                        ) {
                            Text(
                                text = if (isBn) "পারা ${toBengaliDigits(juzNum)}" else "Juz $juzNum",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) MatteBlack else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        if (activeFilter == QuranFilter.BOOKMARKS) {
            if (bookmarks.isEmpty()) {
                item {
                    LuxuryCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(38.dp), tint = if (isDark) ChampagneGold else DeepEmerald)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(if (isBn) "কোনো আয়াত বুকমার্ক করা হয়নি" else "No Ayahs bookmarked yet", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            } else {
                items(bookmarks, key = { it.bookmarkKey }) { bm ->
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        cornerRadius = 22.dp,
                        onClick = { onOpenSurah(bm.surahNumber, bm.ayahNumber) }
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = ChampagneGold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) "${bm.surahNameBn} · আয়াত ${toBengaliDigits(bm.ayahNumber)}"
                                    else "${bm.surahNameEn} · Ayah ${bm.ayahNumber}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(bm.arabicPreview, fontFamily = AmiriFontFamily, fontSize = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredSurahs, key = { it.number }) { surah ->
                val isFav = favoriteSurahIds.contains(surah.number.toString())
                val isDownloaded = downloadedSurahs.contains(surah.number)
                val progress = downloadProgress[surah.number]

                LuxuryCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("surah_card_${surah.number}"),
                    cornerRadius = 22.dp,
                    onClick = {
                        val startAyah = if (activeFilter == QuranFilter.JUZ) {
                            surah.ayahs.firstOrNull { it.juz == selectedJuz }?.numberInSurah ?: 1
                        } else 1
                        onOpenSurah(surah.number, startAyah)
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AyahNumberMedallion(
                            numberText = if (isBn) toBengaliDigits(surah.number) else surah.number.toString(),
                            accentColor = ChampagneGold,
                            textColor = if (isDark) ChampagneHighlight else DeepEmerald
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) surah.bengaliName else surah.englishName,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) SoftIvory else DeepEmerald
                            )
                            Text(
                                text = if (isBn) {
                                    "${surah.bengaliMeaning} · ${toBengaliDigits(surah.numberOfAyahs)} ${strings.ayahsCount}"
                                } else {
                                    "${surah.englishNameTranslation} · ${surah.numberOfAyahs} ${strings.ayahsCount}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            GoldPillBadge(
                                text = if (isBn) "পারা ${toBengaliDigits(surah.juzStart)}" else "JUZ ${surah.juzStart}",
                                darkBg = isDark
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = surah.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                color = if (isDark) ChampagneHighlight else DeepEmerald
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (progress != null) {
                                    CircularProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = ChampagneGold
                                    )
                                } else {
                                    IconButton(onClick = { onDownloadSurah(surah) }) {
                                        Icon(
                                            imageVector = if (isDownloaded) Icons.Outlined.DownloadDone else Icons.Outlined.CloudDownload,
                                            contentDescription = "Download Surah ${surah.number}",
                                            tint = if (isDownloaded) (if (isDark) ChampagneHighlight else DeepEmerald) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { onToggleFavoriteSurah(surah, isFav) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Favorite Surah",
                                        tint = if (isFav) ChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
