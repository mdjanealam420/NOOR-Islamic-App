package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.assets.SurahItem
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftGold

private data class EssentialBlock(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val ref: String,
    val arabic: String,
    val bnPron: String,
    val bnMeaning: String,
    val enMeaning: String,
    val surahNum: Int? = null,
    val ayahNum: Int? = null,
    val audioUrl: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EssentialTextsScreen(
    surahs: List<SurahItem>,
    language: AppLanguage,
    onBack: () -> Unit,
    onPlayAudio: (Int, Int?, String, String) -> Unit,
    onOpenSurah: (Int, Int) -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI
    val context = LocalContext.current

    val blocks = remember(surahs) {
        val list = mutableListOf<EssentialBlock>()

        // Ayatul Kursi (2:255) from verified offline Quran
        val baqarah = surahs.firstOrNull { it.number == 2 }
        baqarah?.ayahs?.firstOrNull { it.numberInSurah == 255 }?.let { a ->
            list.add(
                EssentialBlock(
                    id = "ayatul_kursi",
                    titleEn = "Ayatul Kursi",
                    titleBn = "আয়াতুল কুরসী",
                    ref = "Surah Al-Baqarah 2:255",
                    arabic = a.arabic,
                    bnPron = a.bnPronunciation,
                    bnMeaning = a.bnTranslation,
                    enMeaning = a.enTranslation,
                    surahNum = 2,
                    ayahNum = 255,
                    audioUrl = a.audioUrl
                )
            )
        }

        // Last 2 Ayahs of Al-Baqarah (2:285-286)
        baqarah?.let { s ->
            val a285 = s.ayahs.firstOrNull { it.numberInSurah == 285 }
            val a286 = s.ayahs.firstOrNull { it.numberInSurah == 286 }
            if (a285 != null && a286 != null) {
                list.add(
                    EssentialBlock(
                        id = "baqarah_last_2",
                        titleEn = "Last 2 Verses of Al-Baqarah",
                        titleBn = "সূরা বাকারার শেষ ২ আয়াত",
                        ref = "Surah Al-Baqarah 2:285–286",
                        arabic = "${a285.arabic} ﴿٢٨٥﴾\n${a286.arabic} ﴿٢٨٦﴾",
                        bnPron = "${a285.bnPronunciation}\n${a286.bnPronunciation}",
                        bnMeaning = "${a285.bnTranslation}\n${a286.bnTranslation}",
                        enMeaning = "${a285.enTranslation}\n${a286.enTranslation}",
                        surahNum = 2,
                        ayahNum = 285,
                        audioUrl = a285.audioUrl
                    )
                )
            }
        }

        // Al-Fatihah & 4 Quls (1, 109, 112, 113, 114)
        listOf(1, 109, 112, 113, 114).forEach { sNum ->
            surahs.firstOrNull { it.number == sNum }?.let { s ->
                list.add(
                    EssentialBlock(
                        id = "surah_$sNum",
                        titleEn = "Surah ${s.englishName}",
                        titleBn = "সূরা ${s.bengaliName}",
                        ref = "Quran ${s.number}:1–${s.numberOfAyahs}",
                        arabic = s.ayahs.joinToString(" ") { "${it.arabic} ﴿${it.numberInSurah}﴾" },
                        bnPron = s.ayahs.joinToString(" ") { it.bnPronunciation },
                        bnMeaning = s.ayahs.joinToString(" ") { it.bnTranslation },
                        enMeaning = s.ayahs.joinToString(" ") { it.enTranslation },
                        surahNum = s.number,
                        ayahNum = null,
                        audioUrl = s.surahAudioUrl
                    )
                )
            }
        }

        // Sayyidul Istighfar
        list.add(
            EssentialBlock(
                id = "sayyidul_istighfar",
                titleEn = "Sayyidul Istighfar",
                titleBn = "সাইয়্যেদুল ইস্তিগফার",
                ref = "Sahih al-Bukhari 6306",
                arabic = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ خَلَقْتَنِي وَأَنَا عَبْدُكَ وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
                bnPron = "আল্লাহুম্মা আনতা রাব্বী লা ইলাহা ইল্লা আনতা, খালাকতানী ওয়া আনা আবদুকা, ওয়া আনা আলা আহদিকা ওয়া ওয়া'দিকা মাসতাতা'তু। আউযুবিকা মিন শাররি মা সানা'তু, আবূউ লাকা বিনি'মাতিকা আলাইয়্যা ওয়া আবূউ বিযাম্বী, ফাগফিরলী ফাইন্নাহু লা ইয়াগফিরুয যুনূবা ইল্লা আনতা।",
                bnMeaning = "হে আল্লাহ! আপনিই আমার প্রতিপালক, আপনি ছাড়া কোনো ইলাহ নেই। আপনি আমাকে সৃষ্টি করেছেন এবং আমি আপনার বান্দা। আমি আমার সাধ্যমতো আপনার অঙ্গীকারের ওপর আছি। আমাকে ক্ষমা করুন, নিশ্চয় আপনি ছাড়া কেউ গুনাহ ক্ষমা করতে পারে না।",
                enMeaning = "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant. I seek refuge in You from the evil of what I have done. Forgive me, for none forgives sins except You."
            )
        )

        // Durood Ibrahim
        list.add(
            EssentialBlock(
                id = "durood_ibrahim",
                titleEn = "Durood Ibrahim",
                titleBn = "দরূদ ইবরাহীম",
                ref = "Sahih al-Bukhari 3370",
                arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ • اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
                bnPron = "আল্লাহুম্মা সাল্লি আলা মুহাম্মাদিউ ওয়া আলা আলি মুহাম্মাদ, কামা সাল্লাইতা আলা ইবরাহীমা ওয়া আলা আলি ইবরাহীম ইন্নাকা হামীদুম মাজীদ। আল্লাহুম্মা বারিক আলা মুহাম্মাদিউ ওয়া আলা আলি মুহাম্মাদ, কামা বারাকতা আলা ইবরাহীমা ওয়া আলা আলি ইবরাহীম ইন্নাকা হামীদুম মাজীদ।",
                bnMeaning = "হে আল্লাহ! মুহাম্মদ (সা.) ও তাঁর পরিবারের ওপর রহমত বর্ষণ করুন, যেভাবে ইবরাহীম (আ.) ও তাঁর পরিবারের ওপর রহমত বর্ষণ করেছেন। নিশ্চয় আপনি প্রশংসিত ও সম্মানিত।",
                enMeaning = "O Allah, send prayers and blessings upon Muhammad and his family as You sent upon Ibrahim and his family. Truly You are Praiseworthy and Glorious."
            )
        )

        // SubhanAllahi wa bihamdihi
        list.add(
            EssentialBlock(
                id = "zikr_tasbih",
                titleEn = "Daily Tasbih & Remembrance",
                titleBn = "দৈনিক শ্রেষ্ঠ যিকির",
                ref = "Sahih al-Bukhari 6406",
                arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ • سُبْحَانَ اللَّهِ الْعَظِيمِ",
                bnPron = "সুবহানাল্লাহি ওয়া বিহামদিহী • সুবহানাল্লাহিল আযীম",
                bnMeaning = "আল্লাহর পবিত্রতা ও প্রশংসা; মহান আল্লাহর পবিত্রতা ঘোষণা করছি। (জিহ্বায় হালকা, মীযানের পাল্লায় ভারী)",
                enMeaning = "Glory and praise be to Allah; Glory be to Allah the Supreme. (Light on the tongue, heavy on the scale)"
            )
        )
        list
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LuxurySubScreenHeader(
            title = strings.essentialTexts,
            arabicTitle = "الآيات والأذكار المختارة",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(blocks, key = { it.id }) { block ->
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (isBn) block.titleBn else block.titleEn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(block.ref, style = MaterialTheme.typography.labelSmall, color = SoftGold)
                            }
                            Row {
                                if (block.audioUrl != null && block.surahNum != null) {
                                    IconButton(onClick = { onPlayAudio(block.surahNum, block.ayahNum, if (isBn) block.titleBn else block.titleEn, block.audioUrl) }) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play recitation", tint = DeepEmerald)
                                    }
                                }
                                IconButton(onClick = {
                                    val txt = "${block.arabic}\n\n${block.bnMeaning}\n\n— ${block.ref}"
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText(block.titleEn, txt))
                                    Toast.makeText(context, if (isBn) "কপি করা হয়েছে" else "Copied", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(block.arabic, fontFamily = AmiriFontFamily, fontSize = 23.sp, lineHeight = 39.sp, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(block.bnPron, fontFamily = NotoBengaliFontFamily, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(if (isBn) block.bnMeaning else block.enMeaning, fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily, style = MaterialTheme.typography.bodyMedium)
                        if (block.surahNum != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                onClick = { onOpenSurah(block.surahNum, block.ayahNum ?: 1) },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (isBn) "কুরআনে খুলুন" else "Open in Quran Reader",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
