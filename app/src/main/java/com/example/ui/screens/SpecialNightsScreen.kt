package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.AppLanguage
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftGold

private enum class SpecialNightTab { QADR, BARAT, RAMADAN, IMPORTANT }

private data class NightInfoBlock(
    val titleEn: String,
    val titleBn: String,
    val bodyEn: String,
    val bodyBn: String,
    val arabic: String = "",
    val bnPron: String = "",
    val ref: String = "",
    val authenticityNoteEn: String = "",
    val authenticityNoteBn: String = ""
)

private val qadrBlocks = listOf(
    NightInfoBlock(
        "Significance of Laylat al-Qadr",
        "লাইলাতুল কদরের গুরুত্ব ও ফযিলত",
        "The Night of Decree (Laylat al-Qadr) is better than a thousand months of worship. It is the night the Noble Quran began to be revealed. Angels descend with peace until dawn.",
        "লাইলাতুল কদর হাজার মাসের ইবাদতের চেয়েও উত্তম। এ রাতেই পবিত্র কুরআন নাযিল শুরু হয় এবং ফেরেশতাগণ শান্তি নিয়ে অবতরণ করেন।",
        "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ",
        "লাইলাতুল কাদরি খাইরুম মিন আলফি শাহর।",
        "Surah Al-Qadr 97:1–5"
    ),
    NightInfoBlock(
        "When to Seek Laylat al-Qadr",
        "লাইলাতুল কদর অনুসন্ধানের রাতসমূহ",
        "The Prophet (PBUH) instructed believers to seek it in the odd-numbered nights of the last ten nights of Ramadan (21st, 23rd, 25th, 27th, or 29th). It is not permanently fixed to one single night.",
        "রাসূলুল্লাহ (সা.) রমযানের শেষ দশকের বিজোড় রাতগুলোতে (২১, ২৩, ২৫, ২৭ বা ২৯) লাইলাতুল কদর অনুসন্ধান করতে বলেছেন। এটি স্থায়ীভাবে কেবল ২৭তম রাতে নির্দিষ্ট নয়।",
        ref = "Sahih al-Bukhari 2017; Sahih Muslim 1169"
    ),
    NightInfoBlock(
        "Authentic Dua for Laylat al-Qadr",
        "লাইলাতুল কদরের সহিহ দোয়া",
        "O Allah, You are Pardoning and You love to pardon, so pardon me.",
        "হে আল্লাহ! আপনি ক্ষমাশীল এবং ক্ষমা করতে ভালোবাসেন; অতএব আমাকে ক্ষমা করুন।",
        "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
        "আল্লাহুম্মা ইন্নাকা আফুউউন তুহিব্বুল আফওয়া ফা'ফু আন্নী।",
        "Sunan at-Tirmidhi 3513 (Sahih)"
    )
)

private val baratBlocks = listOf(
    NightInfoBlock(
        "Laylat al-Bara'ah (15th Sha'ban)",
        "শবে বরাত / নিসফ শাবান (১৫ই শাবান)",
        "The night preceding the 15th of Sha'ban is known in South Asia as Shab-e-Barat (Mid-Sha'ban). Scholars note authentic/hasan chains mentioning Allah's mercy and forgiveness for those who avoid shirk and harboring malice toward others.",
        "১৫ই শাবানের রাত বাংলাদেশে শবে বরাত নামে পরিচিত। কিছু নির্ভরযোগ্য সনদে বর্ণিত হয়েছে যে এ রাতে আল্লাহ শিরক ও পরস্পর বিদ্বেষমুক্ত বান্দাদের প্রতি বিশেষ ক্ষমার দৃষ্টি দেন।",
        ref = "Sunan Ibn Majah 1390 (scholarly debate on chain; graded hasan by some through supporting narrations)",
        authenticityNoteEn = "Scholarly Note: Narrations regarding virtues of Mid-Sha'ban are debated among Hadith scholars. Specific fixed-rakat prayers (like 100-rakat Salat al-Raghaib/Alfiya), fireworks, or mandatory special foods have NO authentic basis in Sunnah.",
        authenticityNoteBn = "তাহকীক নোট: শবে বরাত বিষয়ে হাদীসের সনদ নিয়ে আলেমদের মধ্যে মতপার্থক্য রয়েছে। নির্দিষ্ট ১০০ রাকাত নামায, আতশবাজি বা বিশেষ খাবারের বাধ্যতামূলক প্রথা সুন্নাহ দ্বারা প্রমাণিত নয়।"
    ),
    NightInfoBlock(
        "Recommended Balanced Approach",
        "নিরাপদ ও সুন্নাহসম্মত আমল",
        "Avoid disputes and fabricated rituals. If choosing to worship individually, pray quiet Nafl Salah, recite Quran, seek forgiveness (Istighfar), reconcile broken ties, and consider fasting the White Days (13, 14, 15 Sha'ban) which are established Sunnah every lunar month.",
        "ভিত্তিহীন রসম-রেওয়াজ পরিহার করুন। ব্যক্তিগতভাবে নীরবে নফল নামায, কুরআন তিলাওয়াত ও ইস্তিগফার করা যেতে পারে এবং প্রতি চান্দ্র মাসের আইয়ামে বীয (১৩, ১৪ ও ১৫ শাবান) রোযা রাখা সহিহ সুন্নাহ দ্বারা প্রমাণিত।",
        ref = "Sahih al-Bukhari 1981 (Fasting 3 days each month)"
    )
)

private val ramadanBlocks = listOf(
    NightInfoBlock(
        "Ramadan & Last Ten Nights",
        "পবিত্র রমযান ও শেষ দশক",
        "Ramadan is the month of obligatory fasting (Sawm), Quran revelation, and mercy. The Prophet (PBUH) intensified devotion during the last ten nights: staying awake in worship, waking his family, and performing I'tikaf.",
        "রমযান ফরয রোযা, কুরআন নাযিল ও রহমতের মাস। শেষ দশকে রাসূলুল্লাহ (সা.) ইবাদত বৃদ্ধি করতেন, পরিবারকে জাগিয়ে দিতেন এবং ইতিকাফ করতেন।",
        "شَهْرُ رَمَضَانَ الَّذِي أُنزِلَ فِيهِ الْقُرْآنُ",
        "শাহরু রামাদানাল্লাযী উনযিলা ফীহিল কুরআন।",
        "Surah Al-Baqarah 2:185; Sahih al-Bukhari 2024"
    ),
    NightInfoBlock(
        "Sahur & Iftar Etiquette",
        "সেহরি ও ইফতারের সুন্নাহ",
        "Taking pre-dawn meal (Sahur) carries blessing even with a sip of water. Hasten Iftar right after sunset, breaking fast with dates or water, and recite the authentic Iftar supplication.",
        "সেহরি খাওয়ায় বরকত রয়েছে। সূর্যাস্ত নিশ্চিত হওয়ার পরপরই খেজুর বা পানি দিয়ে দ্রুত ইফতার করা এবং সহিহ দোয়া পড়া সুন্নাহ।",
        "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
        "যাহাবায যামাউ ওয়াবতাল্লাতিল উরূকু ওয়া ছাবাতাল আজরু ইনশাআল্লাহ।",
        "Sunan Abi Dawud 2357"
    )
)

private val importantBlocks = listOf(
    NightInfoBlock(
        "Day of Ashura (10th Muharram)",
        "পবিত্র আশুরা (১০ই মুহাররম)",
        "Fasting on the 10th of Muharram (along with the 9th or 11th) expiates sins of the previous year.",
        "৯ ও ১০ (বা ১০ ও ১১) মুহাররম রোযা রাখলে পূর্ববর্তী এক বছরের সগীরা গুনাহ মাফ হয়।",
        ref = "Sahih Muslim 1162"
    ),
    NightInfoBlock(
        "Day of Arafah (9th Dhu al-Hijjah)",
        "আরাফার দিন (৯ই জিলহজ)",
        "For those not performing Hajj, fasting on the Day of Arafah expiates sins of the previous and coming year.",
        "হজ পালনকারী ব্যতীত অন্যদের জন্য ৯ই জিলহজের রোযা পূর্ববর্তী ও পরবর্তী দুই বছরের গুনাহের কাফফারা।",
        ref = "Sahih Muslim 1162"
    ),
    NightInfoBlock(
        "Isra and Mi'raj (27th Rajab)",
        "শবে মিরাজ (২৭শে রজব)",
        "Commemorates the miraculous night journey and ascension when the five daily prayers were gifted to the Ummah.",
        "ইসরা ও মিরাজের ঐতিহাসিক ঘটনায় উম্মতে মুহাম্মদীর জন্য ৫ ওয়াক্ত নামায ফরয হয়।",
        authenticityNoteEn = "Note: While Isra & Mi'raj itself is confirmed in Surah Al-Isra (17:1) and Sahih Hadith, the exact calendar date (27 Rajab) is a later historical estimate with no fixed special ritual prescribed in authentic Sunnah.",
        authenticityNoteBn = "নোট: ইসরা ও মিরাজ কুরআন (১৭:১) ও সহিহ হাদীস দ্বারা প্রমাণিত; তবে ২৭শে রজব তারিখটি ঐতিহাসিক অনুমান এবং এ রাতের নির্দিষ্ট কোনো বিশেষ ইবাদত সুন্নাহ দ্বারা প্রমাণিত নয়।"
    ),
    NightInfoBlock(
        "12th Rabi' al-Awwal",
        "১২ই রবিউল আউয়াল (সিরাত স্মরণ)",
        "Remembering the noble life, mercy, and character of Prophet Muhammad (PBUH) throughout the year through learning Sirah and sending Salawat.",
        "নবী করীম (সা.)-এর পবিত্র সিরাত অধ্যয়ন, দরূদ পাঠ এবং তাঁর সুন্নাহ অনুসরণের মাধ্যমে ভালোবাসা প্রকাশ করা প্রতিটি মুমিনের কর্তব্য।"
    )
)

@Composable
fun SpecialNightsScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val isBn = language == AppLanguage.BENGALI
    var tab by remember { mutableStateOf(SpecialNightTab.QADR) }

    val blocks = when (tab) {
        SpecialNightTab.QADR -> qadrBlocks
        SpecialNightTab.BARAT -> baratBlocks
        SpecialNightTab.RAMADAN -> ramadanBlocks
        SpecialNightTab.IMPORTANT -> importantBlocks
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LuxurySubScreenHeader(
            title = if (isBn) "পবিত্র রাত ও গুরুত্বপূর্ণ দিন" else "Blessed Nights & Days",
            arabicTitle = "الليالي المباركة",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = tab == SpecialNightTab.QADR,
                            onClick = { tab = SpecialNightTab.QADR },
                            label = { Text(if (isBn) "শবে কদর" else "Shab-e-Qadr") },
                            modifier = Modifier.testTag("special_tab_qadr")
                        )
                    }
                    item {
                        FilterChip(
                            selected = tab == SpecialNightTab.BARAT,
                            onClick = { tab = SpecialNightTab.BARAT },
                            label = { Text(if (isBn) "শবে বরাত" else "Shab-e-Barat") },
                            modifier = Modifier.testTag("special_tab_barat")
                        )
                    }
                    item {
                        FilterChip(
                            selected = tab == SpecialNightTab.RAMADAN,
                            onClick = { tab = SpecialNightTab.RAMADAN },
                            label = { Text(if (isBn) "রমযান ও শেষ দশক" else "Ramadan & Last 10") },
                            modifier = Modifier.testTag("special_tab_ramadan")
                        )
                    }
                    item {
                        FilterChip(
                            selected = tab == SpecialNightTab.IMPORTANT,
                            onClick = { tab = SpecialNightTab.IMPORTANT },
                            label = { Text(if (isBn) "অন্যান্য দিবস" else "Important Days") },
                            modifier = Modifier.testTag("special_tab_important")
                        )
                    }
                }
            }

            items(blocks) { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isBn) item.titleBn else item.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (item.arabic.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = item.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 22.sp,
                                    lineHeight = 36.sp,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        if (item.bnPron.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.bnPron,
                                fontFamily = NotoBengaliFontFamily,
                                fontSize = 14.sp,
                                color = ChampagneGold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isBn) item.bodyBn else item.bodyEn,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (item.ref.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Ref: ${item.ref}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }
                        val note = if (isBn) item.authenticityNoteBn else item.authenticityNoteEn
                        if (note.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                border = BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = note,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                                    modifier = Modifier.padding(10.dp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
