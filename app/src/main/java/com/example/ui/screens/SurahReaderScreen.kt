package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DownloadDone
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.audio.RepeatMode
import com.example.data.assets.AyahItem
import com.example.data.assets.QuranReciter
import com.example.data.assets.SurahItem
import com.example.data.local.QuranBookmarkEntity
import com.example.data.local.UserPreferences
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.AyahNumberMedallion
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DarkForestGreen
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    surah: SurahItem,
    initialAyah: Int,
    prefs: UserPreferences,
    isFavorite: Boolean,
    bookmarks: List<QuranBookmarkEntity>,
    isDownloaded: Boolean,
    downloadProgress: Float?,
    audioState: AudioPlaybackState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleNightMode: (Boolean) -> Unit,
    onUpdateTypography: (Float, Float, Float, Boolean, Boolean, Boolean) -> Unit,
    onToggleBookmark: (AyahItem, Boolean) -> Unit,
    onSaveLastRead: (Int) -> Unit,
    onPlaySurah: () -> Unit,
    onPlayAyah: (AyahItem) -> Unit,
    onTogglePlayPause: () -> Unit,
    onCycleRepeat: () -> Unit,
    onDownloadSurah: () -> Unit,
    onDeleteDownload: () -> Unit,
    onSelectReciter: (String) -> Unit = {}
) {
    val strings = LocalNoorStrings.current
    val isBn = prefs.language == AppLanguage.BENGALI
    val context = LocalContext.current

    var ayahByAyahMode by remember { mutableStateOf(true) }
    var showFontSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    LaunchedEffect(surah.number, initialAyah) {
        if (initialAyah > 1 && initialAyah <= surah.ayahs.size) {
            listState.scrollToItem(initialAyah)
        }
        onSaveLastRead(initialAyah.coerceIn(1, surah.ayahs.size))
    }

    val visibleAyahNumber by remember {
        derivedStateOf {
            val idx = listState.firstVisibleItemIndex
            (idx).coerceIn(1, surah.ayahs.size)
        }
    }

    LaunchedEffect(visibleAyahNumber) {
        onSaveLastRead(visibleAyahNumber)
    }

    val nightBg = if (prefs.quranNightMode) MatteBlack else MaterialTheme.colorScheme.background
    val nightCard = if (prefs.quranNightMode) Color(0xFF0E1B16) else MaterialTheme.colorScheme.surface
    val nightArabic = if (prefs.quranNightMode) ChampagneHighlight else MaterialTheme.colorScheme.onSurface
    val nightBody = if (prefs.quranNightMode) SoftIvory.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurface
    val nightMuted = if (prefs.quranNightMode) Color(0xFFABA79A) else MaterialTheme.colorScheme.onSurfaceVariant

    val bookmarkedKeys = remember(bookmarks) { bookmarks.map { it.bookmarkKey }.toSet() }
    val readingProgress = (visibleAyahNumber.toFloat() / surah.ayahs.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(nightBg)
    ) {
        LuxurySubScreenHeader(
            title = if (isBn) surah.bengaliName else surah.englishName,
            arabicTitle = "${surah.arabicName} · ${surah.numberOfAyahs} ${strings.ayahsCount}",
            onBack = onBack,
            actions = {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite Surah",
                        tint = if (isFavorite) ChampagneHighlight else SoftIvory.copy(alpha = 0.8f)
                    )
                }
                IconButton(onClick = { onToggleNightMode(!prefs.quranNightMode) }) {
                    Icon(
                        imageVector = Icons.Outlined.DarkMode,
                        contentDescription = strings.nightMode,
                        tint = if (prefs.quranNightMode) ChampagneHighlight else SoftIvory.copy(alpha = 0.8f)
                    )
                }
                IconButton(onClick = { showFontSheet = true }) {
                    Icon(
                        imageVector = Icons.Outlined.FormatSize,
                        contentDescription = strings.fontSettings,
                        tint = SoftIvory.copy(alpha = 0.9f)
                    )
                }
            }
        )

        LinearProgressIndicator(
            progress = { readingProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp),
            color = ChampagneGold,
            trackColor = DarkForestGreen
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Surah Audio & Mode Controls Header
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepEmerald)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = surah.arabicName,
                            fontFamily = AmiriFontFamily,
                            fontSize = 30.sp,
                            color = SoftGold,
                            fontWeight = FontWeight.Bold
                        )
                        if (surah.number != 9) {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp,
                                color = Color.White,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Text(
                                text = strings.bismillahBn,
                                fontFamily = NotoBengaliFontFamily,
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))

                        val isThisSurahPlaying = audioState.currentSurahNumber == surah.number && audioState.currentAyahNumber == null
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {
                                    if (isThisSurahPlaying) onTogglePlayPause() else onPlaySurah()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("play_full_surah_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = SoftGold, contentColor = DeepEmerald)
                            ) {
                                Icon(
                                    imageVector = if (isThisSurahPlaying && audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isThisSurahPlaying && audioState.isPlaying) "Pause"
                                    else if (isThisSurahPlaying) "Resume"
                                    else if (isBn) "সম্পূর্ণ তিলাওয়াত" else "Play Surah",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(onClick = onCycleRepeat) {
                                Icon(
                                    imageVector = if (audioState.repeatMode == RepeatMode.REPEAT_AYAH) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    contentDescription = "Repeat",
                                    tint = if (audioState.repeatMode == RepeatMode.NONE) Color.White.copy(alpha = 0.7f) else SoftGold
                                )
                            }

                            if (isDownloaded) {
                                IconButton(onClick = onDeleteDownload) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete offline audio", tint = SoftGold)
                                }
                            } else {
                                IconButton(onClick = onDownloadSurah) {
                                    Icon(Icons.Outlined.CloudDownload, contentDescription = strings.downloadAudio, tint = Color.White)
                                }
                            }
                        }

                        if (downloadProgress != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { downloadProgress },
                                modifier = Modifier.fillMaxWidth(),
                                color = SoftGold
                            )
                        } else if (isDownloaded) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                Icon(Icons.Outlined.DownloadDone, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.downloadedOffline, fontSize = 11.sp, color = SoftGold)
                            }
                        }

                        val activeAyahNum = if (audioState.currentSurahNumber == surah.number) {
                            audioState.currentAyahNumber ?: visibleAyahNumber
                        } else visibleAyahNumber
                        val prevAyah = surah.ayahs.firstOrNull { it.numberInSurah == activeAyahNum - 1 }
                        val nextAyah = surah.ayahs.firstOrNull { it.numberInSurah == activeAyahNum + 1 }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { prevAyah?.let(onPlayAyah) },
                                enabled = prevAyah != null,
                                modifier = Modifier.testTag("prev_ayah_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = if (isBn) "পূর্ববর্তী আয়াত" else "Previous Ayah",
                                    tint = if (prevAyah != null) Color.White else Color.White.copy(alpha = 0.35f)
                                )
                            }
                            Text(
                                text = if (isBn) "আয়াত ${toBengaliDigits(activeAyahNum)}/${toBengaliDigits(surah.numberOfAyahs)}"
                                else "Ayah $activeAyahNum/${surah.numberOfAyahs}",
                                fontSize = 12.sp,
                                color = SoftGold,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = { nextAyah?.let(onPlayAyah) },
                                enabled = nextAyah != null,
                                modifier = Modifier.testTag("next_ayah_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = if (isBn) "পরবর্তী আয়াত" else "Next Ayah",
                                    tint = if (nextAyah != null) Color.White else Color.White.copy(alpha = 0.35f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(QuranReciter.entries) { reciter ->
                                val selected = prefs.selectedReciterId == reciter.id
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectReciter(reciter.id) },
                                    label = {
                                        Text(
                                            text = if (isBn) reciter.nameBn else reciter.nameEn.substringAfterLast(" "),
                                            fontSize = 11.sp
                                        )
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = ayahByAyahMode,
                                onClick = { ayahByAyahMode = true },
                                label = { Text(strings.ayahByAyahMode) }
                            )
                            FilterChip(
                                selected = !ayahByAyahMode,
                                onClick = { ayahByAyahMode = false },
                                label = { Text(strings.fullSurahMode) }
                            )
                        }
                    }
                }
            }

            if (!ayahByAyahMode) {
                // Continuous Mushaf Full Surah Reading Card
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = nightCard)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            val combinedArabic = remember(surah.number) {
                                surah.ayahs.joinToString(" ") { "${it.arabic} ﴿${it.numberInSurah}﴾" }
                            }
                            Text(
                                text = combinedArabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = prefs.arabicFontSizeSp.sp,
                                lineHeight = (prefs.arabicFontSizeSp * 1.75f).sp,
                                textAlign = TextAlign.Right,
                                color = nightArabic,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (prefs.showBnTranslation) {
                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))
                                surah.ayahs.forEach { a ->
                                    Text(
                                        text = "${toBengaliDigits(a.numberInSurah)}. ${a.bnTranslation}",
                                        fontFamily = NotoBengaliFontFamily,
                                        fontSize = prefs.bnTransFontSizeSp.sp,
                                        lineHeight = (prefs.bnTransFontSizeSp * 1.55f).sp,
                                        color = nightBody,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Ayah-by-Ayah Detailed Cards
                items(surah.ayahs, key = { it.numberInSurah }) { ayah ->
                    val bmKey = "${surah.number}:${ayah.numberInSurah}"
                    val isBookmarked = bookmarkedKeys.contains(bmKey)
                    val isThisAyahPlaying = audioState.currentSurahNumber == surah.number &&
                        audioState.currentAyahNumber == ayah.numberInSurah

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = nightCard),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (prefs.quranNightMode) 0.dp else 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AyahNumberMedallion(
                                    numberText = if (isBn) toBengaliDigits(ayah.numberInSurah) else ayah.numberInSurah.toString(),
                                    textColor = if (prefs.quranNightMode) SoftGold else DeepEmerald
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (isThisAyahPlaying) onTogglePlayPause() else onPlayAyah(ayah)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isThisAyahPlaying && audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play Ayah ${ayah.numberInSurah}",
                                            tint = if (isThisAyahPlaying) SoftGold else nightMuted
                                        )
                                    }
                                    IconButton(onClick = { onToggleBookmark(ayah, isBookmarked) }) {
                                        Icon(
                                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                            contentDescription = "Bookmark Ayah",
                                            tint = if (isBookmarked) SoftGold else nightMuted
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val text = "${ayah.arabic}\n\n${ayah.bnPronunciation}\n${ayah.bnTranslation}\n— ${surah.bengaliName} (${surah.number}:${ayah.numberInSurah})"
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("Quran Ayah", text))
                                            Toast.makeText(context, if (isBn) "কপি করা হয়েছে" else "Copied", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy Ayah", tint = nightMuted)
                                    }
                                    IconButton(
                                        onClick = {
                                            val shareText = "${ayah.arabic}\n\n${ayah.bnTranslation}\n\n${ayah.enTranslation}\n— Surah ${surah.englishName} (${surah.number}:${ayah.numberInSurah})"
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Ayah"))
                                        }
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = "Share Ayah", tint = nightMuted)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = ayah.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = prefs.arabicFontSizeSp.sp,
                                lineHeight = (prefs.arabicFontSizeSp * 1.75f).sp,
                                textAlign = TextAlign.Right,
                                color = nightArabic,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (prefs.showBnPronunciation) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = strings.bnPronunciationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (prefs.quranNightMode) SoftGold else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = ayah.bnPronunciation,
                                    fontFamily = NotoBengaliFontFamily,
                                    fontSize = prefs.bnPronFontSizeSp.sp,
                                    lineHeight = (prefs.bnPronFontSizeSp * 1.5f).sp,
                                    color = nightMuted
                                )
                            }

                            if (prefs.showBnTranslation) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = strings.bnTranslationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (prefs.quranNightMode) SoftGold else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = ayah.bnTranslation,
                                    fontFamily = NotoBengaliFontFamily,
                                    fontSize = prefs.bnTransFontSizeSp.sp,
                                    lineHeight = (prefs.bnTransFontSizeSp * 1.55f).sp,
                                    color = nightBody
                                )
                            }

                            if (prefs.showEnTranslation) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = strings.enTranslationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (prefs.quranNightMode) SoftGold else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = ayah.enTranslation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = nightBody
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFontSheet) {
        ModalBottomSheet(onDismissRequest = { showFontSheet = false }) {
            var arSize by remember { mutableStateOf(prefs.arabicFontSizeSp) }
            var pronSize by remember { mutableStateOf(prefs.bnPronFontSizeSp) }
            var transSize by remember { mutableStateOf(prefs.bnTransFontSizeSp) }
            var showPron by remember { mutableStateOf(prefs.showBnPronunciation) }
            var showBnTrans by remember { mutableStateOf(prefs.showBnTranslation) }
            var showEnTrans by remember { mutableStateOf(prefs.showEnTranslation) }

            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.fontSettings, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Arabic Size: ${arSize.toInt()}sp")
                Slider(
                    value = arSize,
                    onValueChange = {
                        arSize = it
                        onUpdateTypography(arSize, pronSize, transSize, showPron, showBnTrans, showEnTrans)
                    },
                    valueRange = 20f..44f
                )
                Text("Bengali Pronunciation Size: ${pronSize.toInt()}sp")
                Slider(
                    value = pronSize,
                    onValueChange = {
                        pronSize = it
                        onUpdateTypography(arSize, pronSize, transSize, showPron, showBnTrans, showEnTrans)
                    },
                    valueRange = 12f..24f
                )
                Text("Bengali Translation Size: ${transSize.toInt()}sp")
                Slider(
                    value = transSize,
                    onValueChange = {
                        transSize = it
                        onUpdateTypography(arSize, pronSize, transSize, showPron, showBnTrans, showEnTrans)
                    },
                    valueRange = 12f..24f
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.bnPronunciationLabel)
                    Switch(checked = showPron, onCheckedChange = {
                        showPron = it
                        onUpdateTypography(arSize, pronSize, transSize, showPron, showBnTrans, showEnTrans)
                    })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.bnTranslationLabel)
                    Switch(checked = showBnTrans, onCheckedChange = {
                        showBnTrans = it
                        onUpdateTypography(arSize, pronSize, transSize, showPron, showBnTrans, showEnTrans)
                    })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.enTranslationLabel)
                    Switch(checked = showEnTrans, onCheckedChange = {
                        showEnTrans = it
                        onUpdateTypography(arSize, pronSize, transSize, showPron, showBnTrans, showEnTrans)
                    })
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
