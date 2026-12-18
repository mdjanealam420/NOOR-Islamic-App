package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.assets.AsmaNameItem
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.AyahNumberMedallion
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftGold

@OptIn(ExperimentalMaterial3Api::class)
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
        TopAppBar(
            title = { Text(strings.names99, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(onClick = { readingMode = !readingMode }) {
                    Icon(
                        Icons.Outlined.AutoStories,
                        contentDescription = "Reading Mode",
                        tint = if (readingMode) SoftGold else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = { favoritesOnly = !favoritesOnly }) {
                    Icon(
                        imageVector = if (favoritesOnly) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = strings.favorites,
                        tint = if (favoritesOnly) SoftGold else MaterialTheme.colorScheme.onSurface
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
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepEmerald)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AyahNumberMedallion(
                                numberText = if (isBn) toBengaliDigits(item.number) else item.number.toString(),
                                textColor = SoftGold
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = item.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 52.sp,
                                color = SoftGold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isBn) item.bnPronunciation else item.transliteration,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (isBn) item.bnMeaning else item.enMeaning,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center
                            )
                            if (isBn) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.enMeaning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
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
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        placeholder = { Text(if (isBn) "নাম বা অর্থ খুঁজুন..." else "Search 99 Names...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )
                }

                items(filtered, key = { it.number }) { item ->
                    val isFav = favoriteIds.contains(item.number.toString())
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AyahNumberMedallion(
                                numberText = if (isBn) toBengaliDigits(item.number) else item.number.toString(),
                                textColor = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) item.bnPronunciation else item.transliteration,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isBn) item.bnMeaning else item.enMeaning,
                                    fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = item.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = { onToggleFavorite(item, isFav) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite",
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
