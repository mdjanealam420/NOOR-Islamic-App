package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.assets.DuaCategory
import com.example.data.assets.DuaItem
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftIvory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaLibraryScreen(
    duas: List<DuaItem>,
    language: AppLanguage,
    favoriteDuaIds: Set<String>,
    readCounts: Map<String, Int>,
    onBack: () -> Unit,
    onToggleFavorite: (DuaItem, Boolean) -> Unit,
    onIncrementRead: (String) -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI
    val context = LocalContext.current

    var selectedCategory by remember { mutableStateOf(DuaCategory.ALL) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val filtered = remember(duas, selectedCategory, favoritesOnly, query, favoriteDuaIds) {
        duas.filter { d ->
            val catOk = selectedCategory == DuaCategory.ALL || d.category == selectedCategory
            val favOk = !favoritesOnly || favoriteDuaIds.contains(d.id)
            val qOk = query.isBlank() ||
                d.titleEn.contains(query, ignoreCase = true) ||
                d.titleBn.contains(query, ignoreCase = true) ||
                d.bnMeaning.contains(query, ignoreCase = true) ||
                d.enTranslation.contains(query, ignoreCase = true)
            catOk && favOk && qOk
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LuxurySubScreenHeader(
            title = strings.duaLibrary,
            arabicTitle = "الأدعية والأذكار",
            onBack = onBack,
            actions = {
                IconButton(onClick = { favoritesOnly = !favoritesOnly }) {
                    Icon(
                        imageVector = if (favoritesOnly) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = strings.favorites,
                        tint = if (favoritesOnly) ChampagneHighlight else SoftIvory.copy(alpha = 0.8f)
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    placeholder = { Text(strings.searchDua) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DuaCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(if (isBn) cat.nameBn else cat.nameEn) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = if (isBn) "এই বিভাগে কোনো দোয়া পাওয়া যায়নি" else "No Duas found in this category",
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { dua ->
                val isFav = favoriteDuaIds.contains(dua.id)
                val count = readCounts[dua.id] ?: 0
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = if (isBn) dua.category.nameBn else dua.category.nameEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isBn) dua.titleBn else dua.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = { onToggleFavorite(dua, isFav) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite Dua",
                                    tint = if (isFav) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = dua.arabic,
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 40.sp,
                            textAlign = TextAlign.Right,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${strings.bnPronunciationLabel} ${dua.bnPronunciation}",
                            fontFamily = NotoBengaliFontFamily,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isBn) dua.bnMeaning else dua.enTranslation,
                            fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyLarge.fontFamily,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isBn) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dua.enTransliteration,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${strings.referenceLabel} ${dua.reference}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onIncrementRead(dua.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isBn) "${strings.readCountLabel}: ${toBengaliDigits(count)} (x${toBengaliDigits(dua.targetCount)})"
                                    else "${strings.readCountLabel}: $count (rec. x${dua.targetCount})",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = {
                                        val txt = "${dua.arabic}\n\n${dua.bnPronunciation}\n${dua.bnMeaning}\n— ${dua.reference}"
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText("Dua", txt))
                                        Toast.makeText(context, if (isBn) "কপি করা হয়েছে" else "Copied", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy Dua")
                                }
                                IconButton(
                                    onClick = {
                                        val share = "${dua.titleEn}\n\n${dua.arabic}\n\n${dua.bnMeaning}\n\n${dua.enTranslation}\n(${dua.reference})"
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, share)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share Dua"))
                                    }
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = "Share Dua")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
