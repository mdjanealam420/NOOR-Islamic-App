package com.example.ui.screens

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MatteDarkGreen
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftGold

private enum class QuranFilter { ALL, FAVORITES, BOOKMARKS, DOWNLOADED }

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
    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(QuranFilter.ALL) }

    val lastReadSurah = remember(surahs, prefs.lastReadSurah) {
        surahs.firstOrNull { it.number == prefs.lastReadSurah }
    }

    val filteredSurahs = remember(surahs, query, activeFilter, favoriteSurahIds, downloadedSurahs) {
        surahs.filter { s ->
            val matchesQuery = query.isBlank() ||
                s.englishName.contains(query, ignoreCase = true) ||
                s.bengaliName.contains(query, ignoreCase = true) ||
                s.number.toString() == query.trim()
            val matchesFilter = when (activeFilter) {
                QuranFilter.ALL -> true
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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Header with Quran ornament
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MatteDarkGreen)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_quran_ornament),
                    contentDescription = "Juz Amma Header",
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.40f
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(MatteDarkGreen.copy(alpha = 0.90f), DeepEmerald.copy(alpha = 0.72f))
                            )
                        )
                )
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = strings.juzAmmaTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.headlineMedium.fontFamily,
                        fontWeight = FontWeight.Bold,
                        color = SoftGold
                    )
                    Text(
                        text = if (isBn) "সূরা আন-নাবা (৭৮) থেকে আন-নাস (১১৪) • ৩৭টি সূরা সম্পূর্ণ অফলাইন"
                        else "Surah An-Naba (78) to An-Nas (114) • All 37 Surahs Offline",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    if (lastReadSurah != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenSurah(lastReadSurah.number, prefs.lastReadAyah) }
                                .testTag("continue_reading_card"),
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = strings.continueReading,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftGold
                                    )
                                    Text(
                                        text = if (isBn) {
                                            "${lastReadSurah.bengaliName} • আয়াত ${toBengaliDigits(prefs.lastReadAyah)}"
                                        } else {
                                            "${lastReadSurah.englishName} • Ayah ${prefs.lastReadAyah}"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = strings.continueReading,
                                    tint = SoftGold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search bar
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                placeholder = { Text(strings.searchSurahHint) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_search_input"),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = activeFilter == QuranFilter.ALL,
                        onClick = { activeFilter = QuranFilter.ALL },
                        label = { Text(strings.allSurahs) }
                    )
                }
                item {
                    FilterChip(
                        selected = activeFilter == QuranFilter.FAVORITES,
                        onClick = { activeFilter = QuranFilter.FAVORITES },
                        label = { Text(strings.favorites) }
                    )
                }
                item {
                    FilterChip(
                        selected = activeFilter == QuranFilter.BOOKMARKS,
                        onClick = { activeFilter = QuranFilter.BOOKMARKS },
                        label = { Text("${strings.bookmarks} (${bookmarks.size})") }
                    )
                }
                item {
                    FilterChip(
                        selected = activeFilter == QuranFilter.DOWNLOADED,
                        onClick = { activeFilter = QuranFilter.DOWNLOADED },
                        label = { Text("${strings.downloaded} (${downloadedSurahs.size})") }
                    )
                }
            }
        }

        if (activeFilter == QuranFilter.BOOKMARKS) {
            if (bookmarks.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isBn) "কোনো আয়াত বুকমার্ক করা হয়নি" else "No Ayahs bookmarked yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            } else {
                items(bookmarks, key = { it.bookmarkKey }) { bm ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSurah(bm.surahNumber, bm.ayahNumber) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = SoftGold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) "${bm.surahNameBn} • আয়াত ${toBengaliDigits(bm.ayahNumber)}"
                                    else "${bm.surahNameEn} • Ayah ${bm.ayahNumber}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = bm.arabicPreview,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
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

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSurah(surah.number, 1) }
                        .testTag("surah_card_${surah.number}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AyahNumberMedallion(
                            numberText = if (isBn) toBengaliDigits(surah.number) else surah.number.toString(),
                            textColor = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) surah.bengaliName else surah.englishName,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isBn) {
                                    "${surah.bengaliMeaning} • ${toBengaliDigits(surah.numberOfAyahs)} ${strings.ayahsCount}"
                                } else {
                                    "${surah.englishNameTranslation} • ${surah.numberOfAyahs} ${strings.ayahsCount}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = surah.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (progress != null) {
                                    CircularProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    IconButton(onClick = { onDownloadSurah(surah) }) {
                                        Icon(
                                            imageVector = if (isDownloaded) Icons.Outlined.DownloadDone else Icons.Outlined.CloudDownload,
                                            contentDescription = "Download Surah ${surah.number}",
                                            tint = if (isDownloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { onToggleFavoriteSurah(surah, isFav) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Favorite Surah",
                                        tint = if (isFav) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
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
