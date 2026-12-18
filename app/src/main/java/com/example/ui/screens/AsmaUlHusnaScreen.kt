package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.assets.AsmaNameItem
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.AyahNumberMedallion
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.components.SanctuaryDarkCard
import com.example.ui.components.isLuxuryDarkTheme
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftIvory

@Composable
fun AsmaUlHusnaScreen(
    names: List<AsmaNameItem>,
    language: AppLanguage,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onToggleFavorite: (AsmaNameItem, Boolean) -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI
    val isDark = isLuxuryDarkTheme()
    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var readingMode by remember { mutableStateOf(false) }

    val filtered = remember(names, query, favoritesOnly, favoriteIds) {
        names.filter { n ->
            val favOk = !favoritesOnly || favoriteIds.contains(n.number.toString())
            val qOk = query.isBlank() ||
                n.transliteration.contains(query, ignoreCase = true) ||
                n.bnPronunciation.contains(query, ignoreCase = true) ||
                n.bnMeaning.contains(query, ignoreCase = true) ||
                n.enMeaning.contains(query, ignoreCase = true) ||
                n.number.toString() == query.trim()
            favOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LuxurySubScreenHeader(
            title = strings.names99,
            arabicTitle = "أسماء الله الحسنى",
            onBack = onBack,
            actions = {
                IconButton(onClick = { readingMode = !readingMode }) {
                    Icon(
                        Icons.Outlined.AutoStories,
                        contentDescription = "Reading Mode",
                        tint = if (readingMode) ChampagneHighlight else SoftIvory.copy(alpha = 0.78f)
                    )
                }
                IconButton(onClick = { favoritesOnly = !favoritesOnly }) {
                    Icon(
                        imageVector = if (favoritesOnly) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = strings.favorites,
                        tint = if (favoritesOnly) ChampagneHighlight else SoftIvory.copy(alpha = 0.78f)
                    )
                }
            }
        )

        if (readingMode && filtered.isNotEmpty()) {
            val pagerState = rememberPagerState(pageCount = { filtered.size })
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { idx ->
                    val item = filtered[idx]
                    SanctuaryDarkCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        cornerRadius = 32.dp
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            IslamicGeometricOverlay(
                                modifier = Modifier.matchParentSize(),
                                lineColor = ChampagneGold.copy(alpha = 0.08f),
                                cellSizeDp = 56.dp
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(36.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AyahNumberMedallion(
                                    numberText = if (isBn) toBengaliDigits(item.number) else item.number.toString(),
                                    accentColor = ChampagneGold,
                                    textColor = ChampagneHighlight
                                )
                                Spacer(modifier = Modifier.height(28.dp))
                                Text(
                                    text = item.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 56.sp,
                                    color = ChampagneHighlight,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Text(
                                    text = if (isBn) item.bnPronunciation else item.transliteration,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = SoftIvory,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (isBn) item.bnMeaning else item.enMeaning,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                    color = ChampagneGold.copy(alpha = 0.92f),
                                    textAlign = TextAlign.Center
                                )
                                if (isBn) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = item.enMeaning,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SoftIvory.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = if (isBn) "বামে/ডানে সোয়াইপ করুন" else "Swipe left or right",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = if (isDark) ChampagneGold else DeepEmerald) },
                        placeholder = { Text(if (isBn) "নাম বা অর্থ খুঁজুন..." else "Search 99 Names...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        singleLine = true
                    )
                }

                items(filtered, key = { it.number }) { item ->
                    val isFav = favoriteIds.contains(item.number.toString())
                    LuxuryCard(cornerRadius = 22.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AyahNumberMedallion(
                                numberText = if (isBn) toBengaliDigits(item.number) else item.number.toString(),
                                accentColor = ChampagneGold,
                                textColor = if (isDark) ChampagneHighlight else DeepEmerald
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) item.bnPronunciation else item.transliteration,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) SoftIvory else DeepEmerald
                                )
                                Text(
                                    text = if (isBn) item.bnMeaning else item.enMeaning,
                                    fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = item.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 26.sp,
                                color = if (isDark) ChampagneHighlight else DeepEmerald
                            )
                            IconButton(onClick = { onToggleFavorite(item, isFav) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite",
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
