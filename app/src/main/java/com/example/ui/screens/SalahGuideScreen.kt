package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NotoBengaliFontFamily
import com.example.ui.theme.SoftGold

private data class SalahStep(
    val titleEn: String,
    val titleBn: String,
    val arabic: String = "",
    val bnPron: String = "",
    val descEn: String,
    val descBn: String,
    val ref: String = ""
)

private data class RakatRow(
    val prayerEn: String,
    val prayerBn: String,
    val sunnahBefore: String,
    val fard: String,
    val sunnahAfter: String,
    val naflWitr: String,
    val total: String
)

private enum class GuideTab { STEPS, WUDU, SEQUENCES, WITR, JANAZAH, EID, RAKATS }

private val wuduSteps = listOf(
    SalahStep(
        "1. Niyyah & Bismillah", "১. নিয়ত ও বিসমিল্লাহ",
        "بِسْمِ اللَّهِ", "বিসমিল্লাহ",
        "Make intention in the heart for purification (Wudu) and say Bismillah.",
        "মনে মনে ওযুর নিয়ত করুন এবং বিসমিল্লাহ বলে শুরু করুন।"
    ),
    SalahStep(
        "2. Wash Hands (3x)", "২. উভয় হাত কবজি পর্যন্ত ধৌত করা (৩ বার)",
        "", "",
        "Wash both hands thoroughly up to the wrists three times, including between the fingers.",
        "আঙুলের ফাঁকসহ উভয় হাত কবজি পর্যন্ত তিনবার ভালোভাবে ধৌত করুন।"
    ),
    SalahStep(
        "3. Rinse Mouth (3x)", "৩. কুলি করা (৩ বার)",
        "", "",
        "Rinse the mouth thoroughly with water three times.",
        "তিনবার ভালোভাবে কুলি করুন।"
    ),
    SalahStep(
        "4. Clean Nose (3x)", "৪. নাকে পানি দেওয়া (৩ বার)",
        "", "",
        "Sniff water gently into the nostrils with the right hand and blow it out with the left hand three times.",
        "ডান হাতে নরমভাবে নাকে পানি দিয়ে বাম হাতে পরিষ্কার করুন (৩ বার)।"
    ),
    SalahStep(
        "5. Wash Face (3x) — Fard", "৫. মুখমণ্ডল ধৌত করা (৩ বার) — ফরয",
        "", "",
        "Wash the entire face from the hairline to the chin and ear to ear three times.",
        "কপালের চুলের গোড়া থেকে থুতনির নিচ পর্যন্ত এবং এক কান থেকে অন্য কান পর্যন্ত সম্পূর্ণ মুখমণ্ডল ধৌত করুন (ফরয)।"
    ),
    SalahStep(
        "6. Wash Arms to Elbows (3x) — Fard", "৬. কনুইসহ উভয় হাত ধৌত করা (৩ বার) — ফরয",
        "", "",
        "Wash the right arm including the elbow 3 times, then the left arm 3 times.",
        "প্রথমে ডান হাত কনুইসহ ৩ বার এবং পরে বাম হাত কনুইসহ ৩ বার ধৌত করুন (ফরয)।"
    ),
    SalahStep(
        "7. Masah of Head & Ears (1x) — Fard", "৭. মাথা ও কান মাসেহ করা (১ বার) — ফরয",
        "", "",
        "Wipe wet hands over the head (at least a quarter is Fard in Hanafi; full head is Sunnah), then wipe the ears and nape.",
        "ভেজা হাতে মাথা মাসেহ করুন (হানাফী মতে এক-চতুর্থাংশ ফরয, পূর্ণ মাথা সুন্নাহ) এবং কান ও ঘাড় মাসেহ করুন।"
    ),
    SalahStep(
        "8. Wash Feet to Ankles (3x) — Fard", "৮. টাখনুসহ উভয় পা ধৌত করা (৩ বার) — ফরয",
        "", "",
        "Wash the right foot including the ankle 3 times, then the left foot 3 times.",
        "প্রথমে ডান পা টাখনুসহ ৩ বার এবং পরে বাম পা টাখনুসহ ৩ বার ধৌত করুন (ফরয)।"
    ),
    SalahStep(
        "Dua After Wudu", "ওযুর পরের দোয়া",
        "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
        "আশহাদু আল-লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারীকা লাহু, ওয়া আশহাদু আন্না মুহাম্মাদান আবদুহু ওয়া রাসূলুহু।",
        "I bear witness that none has the right to be worshipped except Allah alone, and Muhammad is His servant and Messenger.",
        "আমি সাক্ষ্য দিচ্ছি যে আল্লাহ ছাড়া কোনো উপাস্য নেই, তাঁর কোনো শরীক নেই; এবং মুহাম্মদ (সা.) তাঁর বান্দা ও রাসূল।",
        "Sahih Muslim 234"
    )
)

private val salahSteps = listOf(
    SalahStep(
        "1. Niyyah & Facing Qibla", "১. কিবলামুখী হয়ে নিয়ত",
        "", "",
        "Stand cleanly facing the Qibla with calm focus and intend the specific prayer (Fard/Sunnah/Witr/Nafl) in your heart. Verbal utterance is not required.",
        "পবিত্র হয়ে কিবলামুখী হয়ে দাঁড়ান এবং মনে মনে নির্দিষ্ট ওয়াক্তের নিয়ত করুন। মুখে উচ্চারণ করা আবশ্যক নয়।"
    ),
    SalahStep(
        "2. Takbiratul Ihram", "২. তাকবীরে তাহরীমা",
        "اللَّهُ أَكْبَرُ", "আল্লাহু আকবার",
        "Raise both hands up to the earlobes (Hanafi men) or shoulders (women), say 'Allahu Akbar', and fold the right hand over the left below the navel (men) or on the chest (women).",
        "কান পর্যন্ত (পুরুষ) বা কাঁধ পর্যন্ত (নারী) হাত তুলে 'আল্লাহু আকবার' বলুন এবং নাভির নিচে (পুরুষ) বা বুকের ওপর (নারী) হাত বাঁধুন।"
    ),
    SalahStep(
        "3. Sana (Opening Supplication)", "৩. ছানা পাঠ",
        "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالَى جَدُّكَ وَلَا إِلَهَ غَيْرُكَ",
        "সুবহানাকা আল্লাহুম্মা ওয়া বিহামদিকা, ওয়া তাবারাকাসমুকা, ওয়া তাআলা জাদ্দুকা, ওয়া লা ইলাহা গাইরুক।",
        "Glory be to You, O Allah, and praise. Blessed is Your Name and exalted is Your Majesty, and there is no deity worthy of worship besides You.",
        "হে আল্লাহ! আপনি পবিত্র ও প্রশংসাময়, আপনার নাম বরকতময়, আপনার মর্যাদা অতি উচ্চ এবং আপনি ছাড়া কোনো ইলাহ নেই।",
        "Sunan Abi Dawud 775"
    ),
    SalahStep(
        "4. Ta'awwudh, Tasmiyah & Al-Fatihah", "৪. আউযুবিল্লাহ, বিসমিল্লাহ ও সূরা ফাতিহা",
        "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ • بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
        "আউযুবিল্লাহি মিনাশ শাইতানির রাজীম। বিসমিল্লাহির রাহমানির রাহীম।",
        "Recite Ta'awwudh (1st rakat), Bismillah, then Surah Al-Fatihah completely. In Hanafi fiqh, say Ameen softly. Note: a follower behind an Imam reciting aloud/silently remains silent and listens attentively.",
        "প্রথম রাকাতে আউযুবিল্লাহ ও প্রতি রাকাতে বিসমিল্লাহ পড়ে সূরা ফাতিহা পাঠ করুন এবং হানাফী মতে নীরবে আমীন বলুন। জামাতে ইমামের পেছনে মুক্তাদী নীরব থাকবে।"
    ),
    SalahStep(
        "5. Additional Surah Recitation", "৫. অন্য একটি সূরা মিলানো",
        "قُلْ هُوَ اللَّهُ أَحَدٌ", "কুল হুয়াল্লাহু আহাদ...",
        "In the first two rakats of Fard (and all rakats of Sunnah/Witr/Nafl), recite at least three short ayahs or one complete surah after Al-Fatihah.",
        "ফরযের প্রথম দুই রাকাতে এবং সুন্নাহ/নফল/বিতরের সব রাকাতে ফাতিহার পর অন্য একটি সূরা বা অন্তত ৩টি ছোট আয়াত পড়ুন।"
    ),
    SalahStep(
        "6. Ruku (Bowing) & Tasbih", "৬. রুকু ও তাসবীহ",
        "سُبْحَانَ رَبِّيَ الْعَظِيمِ", "সুবহানা রাব্বিয়াল আযীম (৩/৫/৭ বার)",
        "Say 'Allahu Akbar', bow with a flat back gripping the knees, and recite 'Subhana Rabbiyal Azim' 3, 5, or 7 times.",
        "'আল্লাহু আকবার' বলে রুকুতে যান, হাঁটু ধরুন, পিঠ সোজা রাখুন এবং কমপক্ষে ৩ বার 'সুবহানা রাব্বিয়াল আযীম' পড়ুন।"
    ),
    SalahStep(
        "7. Qawmah (Standing from Ruku)", "৭. কওমা (রুকু থেকে দাঁড়ানো)",
        "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ • رَبَّنَا لَكَ الْحَمْدُ",
        "সামিআল্লাহু লিমান হামিদাহ • রাব্বানা লাকাল হামদ",
        "Rise upright saying 'Sami'Allahu liman hamidah' (Imam/alone), then say 'Rabbana lakal hamd' (all).",
        "সোজা হয়ে দাঁড়ান; ইমাম ও একাকী 'সামিআল্লাহু লিমান হামিদাহ' এবং সবাই 'রাব্বানা লাকাল হামদ' বলবেন।"
    ),
    SalahStep(
        "8. Sajdah (First Prostration)", "৮. প্রথম সিজদা ও তাসবীহ",
        "سُبْحَانَ رَبِّيَ الْأَعْلَى", "সুবহানা রাব্বিয়াল আ'লা (৩/৫/৭ বার)",
        "Say 'Allahu Akbar' and prostrate with forehead, nose, palms, knees, and toes touching the ground. Recite 3+ times.",
        "'আল্লাহু আকবার' বলে সিজদায় যান। কপাল, নাক, দুই হাত, দুই হাঁটু ও পায়ের আঙুল মাটিতে লাগিয়ে কমপক্ষে ৩ বার পড়ুন।"
    ),
    SalahStep(
        "9. Jalsa (Sitting Between Sajdahs)", "৯. জলসা (দুই সিজদার মাঝে বসা)",
        "رَبِّ اغْفِرْ لِي", "রাব্বিগফিরলী",
        "Sit upright briefly with composure between the two prostrations and seek Allah's forgiveness.",
        "'আল্লাহু আকবার' বলে স্থির হয়ে বসুন এবং 'রাব্বিগফিরলী' পড়ুন।"
    ),
    SalahStep(
        "10. Second Sajdah", "১০. দ্বিতীয় সিজদা",
        "سُبْحَانَ رَبِّيَ الْأَعْلَى", "সুবহানা রাব্বিয়াল আ'লা (৩ বার)",
        "Say 'Allahu Akbar' and perform the second prostration. This completes one Rak'ah.",
        "'আল্লাহু আকবার' বলে দ্বিতীয় সিজদা আদায় করুন। এতে ১ রাকাত পূর্ণ হলো।"
    ),
    SalahStep(
        "11. Tashahhud (At-Tahiyyat)", "১১. তাশাহহুদ (আত্তাহিয়্যাতু)",
        "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
        "আত্তাহিয়্যাতু লিল্লাহি ওয়াস সালাওয়াতু ওয়াত তাইয়্যিবাতু, আসসালামু আলাইকা আইয়্যুহান নাবিয়্যু ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু, আসসালামু আলাইনা ওয়া আলা ইবাদিল্লাহিস সালিহীন। আশহাদু আল-লা ইলাহা ইল্লাল্লাহু ওয়া আশহাদু আন্না মুহাম্মাদান আবদুহু ওয়া রাসূলুহু।",
        "Recited while seated after the 2nd Rak'ah and final Rak'ah. In Hanafi fiqh, raise the right index finger on 'La ilaha' and lower it on 'illallah'.",
        "দুই রাকাত পর এবং শেষ রাকাতে বসে তাশাহহুদ পড়ুন। হানাফী মতে 'লা ইলাহা' বলার সময় ডান হাতের শাহাদাত আঙুল তুলে 'ইল্লাল্লাহ' বলে নামানো হয়।",
        "Sahih al-Bukhari 831"
    ),
    SalahStep(
        "12. Durood Ibrahim", "১২. দরূদ ইবরাহীম",
        "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ • اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
        "আল্লাহুম্মা সাল্লি আলা মুহাম্মাদিউ ওয়া আলা আলি মুহাম্মাদ, কামা সাল্লাইতা আলা ইবরাহীমা ওয়া আলা আলি ইবরাহীম ইন্নাকা হামীদুম মাজীদ। আল্লাহুম্মা বারিক আলা মুহাম্মাদিউ ওয়া আলা আলি মুহাম্মাদ, কামা বারাকতা আলা ইবরাহীমা ওয়া আলা আলি ইবরাহীম ইন্নাকা হামীদুম মাজীদ।",
        "Recited in the final sitting after Tashahhud.",
        "শেষ বৈঠকে তাশাহহুদের পর দরূদ ইবরাহীম পাঠ করুন।",
        "Sahih al-Bukhari 3370"
    ),
    SalahStep(
        "13. Dua Masura (After Durood)", "১৩. দোয়া মাসূরা",
        "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ وَارْحَمْنِي إِنَّكَ أَنْتَ الْغَفُورُ الرَّحِيمُ",
        "আল্লাহুম্মা ইন্নী যালামতু নাফসী যুলমান কাছীরা, ওয়া লা ইয়াগফিরুয যুনূবা ইল্লা আনতা, ফাগফিরলী মাগফিরাতাম মিন ইনদিকা ওয়ারহামনী, ইন্নাকা আনতাল গাফূরুর রাহীম।",
        "O Allah, I have greatly wronged myself and none forgives sins except You. Grant me forgiveness from You and have mercy upon me.",
        "হে আল্লাহ! আমি নিজের ওপর অনেক জুলুম করেছি; আপনি ছাড়া কেউ গুনাহ ক্ষমা করতে পারে না। আমাকে ক্ষমা করুন ও দয়া করুন।",
        "Sahih al-Bukhari 834"
    ),
    SalahStep(
        "14. Salam & Post-Salah Dhikr", "১৪. সালাম ও নামায শেষের যিকির",
        "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
        "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ (ডানে ও বামে)",
        "Turn your face to the right shoulder saying Salam, then to the left. Afterwards recite Astaghfirullah (3x), Allahumma Antas-Salam, Ayatul Kursi, and Tasbih Fatimi (33-33-34).",
        "প্রথমে ডানে ও পরে বামে সালাম ফিরিয়ে নামায শেষ করুন। এরপর ৩ বার আস্তাগফিরুল্লাহ, আয়াতুল কুরসী ও তাসবীহে ফাতেমী পড়ুন।"
    )
)

private val rakahSequenceSteps = listOf(
    SalahStep(
        "2 Rak'ah Salah Sequence", "২ রাকাত সালাতের ধারাবাহিকতা (ফজর / সুন্নাহ / নফল)",
        "", "",
        "1st Rak'ah: Takbir → Sana → Ta'awwudh → Bismillah → Al-Fatihah → Surah → Ruku → Qawmah → 2 Sajdahs.\n2nd Rak'ah: Bismillah → Al-Fatihah → Surah → Ruku → Qawmah → 2 Sajdahs → Sitting: Tashahhud → Durood Ibrahim → Dua → Salam.",
        "১ম রাকাত: তাকবীর → ছানা → আউযুবিল্লাহ → বিসমিল্লাহ → ফাতিহা → সূরা → রুকু → কওমা → ২ সিজদা।\n২য় রাকাত: বিসমিল্লাহ → ফাতিহা → সূরা → রুকু → কওমা → ২ সিজদা → শেষ বৈঠক: তাশাহহুদ → দরূদ → দোয়া → সালাম।"
    ),
    SalahStep(
        "3 Rak'ah Fard Sequence (Maghrib)", "৩ রাকাত ফরয সালাতের ধারাবাহিকতা (মাগরিব)",
        "", "",
        "1st & 2nd Rak'ah: Same as 2 Rak'ah, then sit for Tashahhud ONLY (first sitting — Qadah Ula).\n3rd Rak'ah: Stand saying Allahu Akbar → Bismillah → Al-Fatihah ONLY (no extra surah in Fard 3rd rakat) → Ruku → Qawmah → 2 Sajdahs → Final sitting: Tashahhud → Durood → Dua → Salam.",
        "১ম ও ২য় রাকাত পড়ে প্রথম বৈঠকে শুধু তাশাহহুদ পড়ে দাঁড়িয়ে যান।\n৩য় রাকাতে ফরযে শুধু সূরা ফাতিহা (অন্য সূরা নেই) → রুকু → কওমা → ২ সিজদা → শেষ বৈঠকে তাশাহহুদ, দরূদ, দোয়া ও সালাম।"
    ),
    SalahStep(
        "4 Rak'ah Fard Sequence (Dhuhr / Asr / Isha)", "৪ রাকাত ফরয সালাতের ধারাবাহিকতা (যোহর / আসর / ইশা)",
        "", "",
        "1st & 2nd Rak'ah: Al-Fatihah + Surah → First sitting: Tashahhud ONLY.\n3rd & 4th Rak'ah: Al-Fatihah ONLY in Fard (in 4 Rak'ah Sunnah/Nafl, add a Surah in ALL 4 rakats) → Final sitting: Tashahhud → Durood → Dua → Salam.",
        "১ম ও ২য় রাকাতে ফাতিহা + সূরা → প্রথম বৈঠকে শুধু তাশাহহুদ।\n৩য় ও ৪র্থ রাকাতে ফরযে শুধু সূরা ফাতিহা (তবে ৪ রাকাত সুন্নাহ/নফলে সব রাকাতেই সূরা মিলাতে হয়) → শেষ বৈঠক ও সালাম।"
    )
)

private val witrSteps = listOf(
    SalahStep(
        "Witr Overview (Hanafi / Bangladesh)", "বিতর নামায (হানাফী নিয়ম — ওয়াজিব)",
        "", "",
        "Witr is 3 Rak'ahs performed after Isha Salah (Wajib in Hanafi fiqh). Recite Tashahhud after 2nd Rak'ah, stand for 3rd Rak'ah, recite Al-Fatihah + a Surah, then raise hands to earlobes saying 'Allahu Akbar', refold hands, and recite Dua Qunoot before Ruku.",
        "ইশার নামাযের পর ৩ রাকাত বিতর (হানাফী মতে ওয়াজিব)। ২য় রাকাতে শুধু তাশাহহুদ পড়ে ৩য় রাকাতে দাঁড়ান; ফাতিহা ও সূরা পড়ে 'আল্লাহু আকবার' বলে কান পর্যন্ত হাত তুলে আবার হাত বেঁধে দোয়া কুনূত পড়ুন, তারপর রুকু ও সিজদা করুন।"
    ),
    SalahStep(
        "Dua Qunoot (Hanafi)", "দোয়া কুনূত",
        "اللَّهُمَّ إِنَّا نَسْتَعِينُكَ وَنَسْتَغْفِرُكَ وَنُؤْمِنُ بِكَ وَنَتَوَكَّلُ عَلَيْكَ وَنُثْنِي عَلَيْكَ الْخَيْرَ وَنَشْكُرُكَ وَلَا نَكْفُرُكَ وَنَخْلَعُ وَنَتْرُكُ مَنْ يَفْجُرُكَ • اللَّهُمَّ إِيَّاكَ نَعْبُدُ وَلَكَ نُصَلِّي وَنَسْجُدُ وَإِلَيْكَ نَسْعَى وَنَحْفِدُ وَنَرْجُو رَحْمَتَكَ وَنَخْشَى عَذَابَكَ إِنَّ عَذَابَكَ بِالْكُفَّارِ مُلْحَقٌ",
        "আল্লাহুম্মা ইন্না নাস্তাঈনুকা ওয়া নাস্তাগফিরুকা, ওয়া নু'মিনু বিকা ওয়া নাতাওয়াক্কালু আলাইকা, ওয়া নুছনী আলাইকাল খাইর, ওয়া নাশকুরুকা ওয়া লা নাকফুরুকা, ওয়া নাখলাউ ওয়া নাতরুকু মাইঁ-ইয়াফজুরুক। আল্লাহুম্মা ইয়্যাকা না'বুদু ওয়া লাকা নুসাল্লী ওয়া নাসজুদু, ওয়া ইলাইকা নাস'আ ওয়া নাহফিদু, ওয়া নারজু রাহমাতাকা ওয়া নাখশা আযাবাকা, ইন্না আযাবাকা বিল-কুফফারি মুলহাক।",
        "O Allah, we seek Your help and forgiveness, believe in You, rely upon You, praise You for all good, thank You and do not deny You. O Allah, You alone we worship, to You we pray and prostrate, hoping for Your mercy and fearing Your punishment.",
        "হে আল্লাহ! আমরা আপনার সাহায্য ও ক্ষমা চাই, আপনার ওপর ঈমান ও ভরসা করি, আপনার প্রশংসা ও শুকরিয়া আদায় করি। আমরা কেবল আপনারই ইবাদত করি, আপনার জন্যই নামায ও সিজদা করি, আপনার রহমতের আশা করি ও শাস্তিকে ভয় করি।",
        "Musannaf Ibn Abi Shaybah / Sunan al-Kubra al-Bayhaqi"
    )
)

private val janazahSteps = listOf(
    SalahStep(
        "Purpose, Conditions & Positions", "জানাযা নামাযের উদ্দেশ্য, শর্ত ও দাঁড়ানোর নিয়ম",
        "", "",
        "Janazah Salah is Fard Kifayah (communal obligation) praying for the deceased Muslim. Conditions: Wudu, clean clothes/place, facing Qibla, deceased bathed (Ghusl) and shrouded (Kafan) in front of the Imam. There is NO Ruku and NO Sajdah.\n• Imam's position (Hanafi): Aligned with the chest of the deceased (both male and female). Rows stand closely behind the Imam (odd number of rows preferred).",
        "জানাযা নামায মৃত মুসলিমের মাগফিরাতের জন্য ফরযে কিফায়া। শর্ত: ওযু, পবিত্রতা, কিবলামুখী হওয়া, মাইয়্যেতের গোসল ও কাফন সম্পন্ন হওয়া। এতে রুকু ও সিজদা নেই।\n• দাঁড়ানোর নিয়ম (হানাফী): ইমাম মাইয়্যেতের বক্ষ বরাবর দাঁড়াবেন এবং মুক্তাদীরা পেছনে সারিবদ্ধভাবে দাঁড়াবেন (বেজোড় কাতার উত্তম)।"
    ),
    SalahStep(
        "1st Takbir → Sana", "১ম তাকবীর → ছানা পাঠ",
        "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالَى جَدُّكَ وَجَلَّ ثَنَاؤُكَ وَلَا إِلَهَ غَيْرُكَ",
        "সুবহানাকা আল্লাহুম্মা ওয়া বিহামদিকা, ওয়া তাবারাকাসমুকা, ওয়া তাআলা জাদ্দুকা, ওয়া জাল্লা ছানাউকা, ওয়া লা ইলাহা গাইরুক।",
        "Raise hands to earlobes saying 'Allahu Akbar', fold hands below the navel, and recite Sana silently (note 'Wa jalla thana'uka' is included in Hanafi Janazah).",
        "কান পর্যন্ত হাত তুলে 'আল্লাহু আকবার' বলে হাত বাঁধুন এবং নীরবে ছানা পড়ুন ('ওয়া জাল্লা ছানাউকা'সহ)।"
    ),
    SalahStep(
        "2nd Takbir → Durood Ibrahim", "২য় তাকবীর → দরূদ ইবরাহীম",
        "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ...",
        "আল্লাহুম্মা সাল্লি আলা মুহাম্মাদ... (সম্পূর্ণ দরূদ ইবরাহীম)",
        "Say 'Allahu Akbar' WITHOUT raising hands, and recite Durood Ibrahim silently.",
        "হাত না তুলে 'আল্লাহু আকবার' বলুন এবং নীরবে সম্পূর্ণ দরূদ ইবরাহীম পাঠ করুন।"
    ),
    SalahStep(
        "3rd Takbir → Dua for Adult (Male / Female)", "৩য় তাকবীর → প্রাপ্তবয়স্ক মৃতের দোয়া",
        "اللَّهُمَّ اغْفِرْ لِحَيِّنَا وَمَيِّتِنَا وَشَاهِدِنَا وَغَائِبِنَا وَصَغِيرِنَا وَكَبِيرِنَا وَذَكَرِنَا وَأُنْثَانَا • اللَّهُمَّ مَنْ أَحْيَيْتَهُ مِنَّا فَأَحْيِهِ عَلَى الْإِسْلَامِ وَمَنْ تَوَفَّيْتَهُ مِنَّا فَتَوَفَّهُ عَلَى الْإِيمَانِ",
        "আল্লাহুম্মাগফির লিহাইয়্যিনা ওয়া মাইয়্যিতিনা ওয়া শাহিদিনা ওয়া গাইবিনা ওয়া সাগীরিনা ওয়া কাবীরিনা ওয়া যাকারিনা ওয়া উনছানা। আল্লাহুম্মা মান আহইয়াইতাহু মিন্না ফাআহয়িহি আলাল ইসলাম, ওয়া মান তাওয়াফফাইতাহু মিন্না ফাতাওয়াফফাহু আলাল ঈমান।",
        "Say 'Allahu Akbar' WITHOUT raising hands. Recite this authentic comprehensive supplication for adult male or female deceased.",
        "হাত না তুলে 'আল্লাহু আকবার' বলুন এবং প্রাপ্তবয়স্ক পুরুষ বা নারী উভয়ের জন্য এই সহিহ দোয়া পাঠ করুন।",
        "Sunan Abi Dawud 3201; Sunan at-Tirmidhi 1024"
    ),
    SalahStep(
        "Alternative 3rd Takbir Dua (Boy / Girl)", "নাবালক ছেলে বা মেয়ের জন্য জানাযার দোয়া",
        "اللَّهُمَّ اجْعَلْهُ لَنَا فَرَطًا وَاجْعَلْهُ لَنَا أَجْرًا وَذُخْرًا وَاجْعَلْهُ لَنَا شَافِعًا وَمُشَفَّعًا",
        "ছেলের জন্য: আল্লাহুম্মাজআলহু লানা ফারাতাও ওয়াজআলহু লানা আজরাও ওয়া যুখরাও ওয়াজআলহু লানা শাফিআও ওয়া মুশাফফাআ। (মেয়ের জন্য 'হু'-এর স্থলে 'হা' পড়ুন: اجْعَلْهَا)",
        "For a minor boy use '-hu' (male pronoun). For a minor girl replace '-hu' with '-ha' (اللَّهُمَّ اجْعَلْهَا لَنَا فَرَطًا...).",
        "নাবালক ছেলের জন্য 'আল্লাহুম্মাজআলহু...' এবং মেয়ের জন্য 'আল্লাহুম্মাজআলহা...' পাঠ করুন।",
        "Hanafi Fiqh (Hidayah / Fatawa Alamgiri)"
    ),
    SalahStep(
        "4th Takbir → Salam & Etiquette", "৪র্থ তাকবীর → সালাম ও সুন্নাহ আদব",
        "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
        "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ (ডানে ও বামে)",
        "Say 'Allahu Akbar' WITHOUT raising hands, then turn right and left giving Salam while dropping the hands. Afterwards quietly make Dua for the deceased without delaying burial.",
        "হাত না তুলে ৪র্থ 'আল্লাহু আকবার' বলে হাত ছেড়ে ডানে ও বামে সালাম ফিরিয়ে জানাযা শেষ করুন। দাফনে অযথা বিলম্ব না করা সুন্নাহ।"
    )
)

private val eidSteps = listOf(
    SalahStep(
        "Eid-ul-Fitr & Eid-ul-Adha Overview (Hanafi)", "ঈদুল ফিতর ও ঈদুল আযহা (হানাফী পদ্ধতি — ওয়াজিব)",
        "", "",
        "Eid Salah is 2 Rak'ahs performed in congregation without Adhan or Iqamah (Wajib in Hanafi fiqh). It includes 6 EXTRA Takbirs (3 in the 1st Rak'ah after Sana, and 3 in the 2nd Rak'ah before Ruku).\n• Sunnah before Eid-ul-Fitr: Eat odd number of dates before going.\n• Sunnah before Eid-ul-Adha: Delay eating until after the prayer.",
        "ঈদের নামায ২ রাকাত (হানাফী মতে ওয়াজিব), আযান ও ইকামত নেই। এতে অতিরিক্ত ৬টি তাকবীর রয়েছে (১ম রাকাতে ছানার পর ৩টি, ২য় রাকাতে রুকুর আগে ৩টি)।\n• ঈদুল ফিতর: যাওয়ার আগে বেজোড় সংখ্যক খেজুর খাওয়া সুন্নাহ।\n• ঈদুল আযহা: নামাযের পর কুরবানির গোশত দিয়ে খাওয়া শুরু করা সুন্নাহ।"
    ),
    SalahStep(
        "Eid Takbir (Takbir-e-Tashriq)", "ঈদের তাকবীর (তাকবীরে তাশরীক)",
        "اللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ لَا إِلَهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ اللَّهُ أَكْبَرُ وَلِلَّهِ الْحَمْدُ",
        "আল্লাহু আকবার, আল্লাহু আকবার, লা ইলাহা ইল্লাল্লাহু ওয়াল্লাহু আকবার, আল্লাহু আকবার, ওয়া লিল্লাহিল হামদ।",
        "Recite softly on the way to Eid-ul-Fitr prayer and aloud on the way to Eid-ul-Adha (and after every Fard prayer from Fajr of 9th Dhu al-Hijjah to Asr of 13th Dhu al-Hijjah).",
        "ঈদুল ফিতরের পথে নীরবে ও ঈদুল আযহার পথে উচ্চস্বরে পড়ুন। জিলহজের ৯ তারিখ ফজর থেকে ১৩ তারিখ আসর পর্যন্ত প্রতি ফরয নামাযের পর ১ বার পড়া ওয়াজিব (হানাফী)।"
    ),
    SalahStep(
        "1st Rak'ah (3 Extra Takbirs After Sana)", "১ম রাকাত (ছানার পর অতিরিক্ত ৩ তাকবীর)",
        "", "",
        "1. Say Takbiratul Ihram (raise hands & fold).\n2. Recite Sana silently.\n3. Extra Takbir #1: Raise hands, say 'Allahu Akbar', drop hands to sides.\n4. Extra Takbir #2: Raise hands, say 'Allahu Akbar', drop hands to sides.\n5. Extra Takbir #3: Raise hands, say 'Allahu Akbar', FOLD hands below the navel.\n6. Imam recites Al-Fatihah + Surah aloud, then complete Ruku, Qawmah, and 2 Sajdahs.",
        "১. তাকবীরে তাহরীমা বলে হাত বাঁধুন ও ছানা পড়ুন।\n২. অতিরিক্ত ১ম তাকবীর: হাত তুলে 'আল্লাহু আকবার' বলে হাত ছেড়ে দিন।\n৩. অতিরিক্ত ২য় তাকবীর: হাত তুলে 'আল্লাহু আকবার' বলে হাত ছেড়ে দিন।\n৪. অতিরিক্ত ৩য় তাকবীর: হাত তুলে 'আল্লাহু আকবার' বলে নাভির নিচে হাত বাঁধুন।\n৫. এরপর ইমাম ফাতিহা ও সূরা পড়বেন; রুকু ও ২ সিজদা সম্পন্ন করুন।"
    ),
    SalahStep(
        "2nd Rak'ah (3 Extra Takbirs Before Ruku)", "২য় রাকাত (রুকুর পূর্বে অতিরিক্ত ৩ তাকবীর)",
        "", "",
        "1. Imam recites Al-Fatihah + Surah aloud.\n2. Extra Takbir #4: Raise hands, say 'Allahu Akbar', drop hands.\n3. Extra Takbir #5: Raise hands, say 'Allahu Akbar', drop hands.\n4. Extra Takbir #6: Raise hands, say 'Allahu Akbar', drop hands.\n5. 4th Takbir (for Ruku): Say 'Allahu Akbar' WITHOUT raising hands and go directly into Ruku.\n6. Complete Qawmah, 2 Sajdahs, Tashahhud, Durood, Dua, and Salam.",
        "১. ইমাম ফাতিহা ও সূরা পাঠ করবেন।\n২. অতিরিক্ত ৪র্থ, ৫ম ও ৬ষ্ঠ তাকবীর: প্রতিবার হাত তুলে 'আল্লাহু আকবার' বলে হাত ছেড়ে দিন।\n৩. এরপর হাত না তুলে রুকুর তাকবীর বলে রুকুতে যান।\n৪. কওমা, ২ সিজদা, তাশাহহুদ, দরূদ, দোয়া ও সালামের মাধ্যমে নামায শেষ করুন।"
    ),
    SalahStep(
        "Eid Sermon (Khutbah) & Etiquette", "ঈদের খুতবা ও আদব",
        "", "",
        "Listening to the two Eid Khutbahs AFTER the prayer is Sunnah/Wajib to attend silently. Perform Ghusl, wear clean best clothes, apply itr (men), take different routes going and returning if possible, and greet fellow Muslims: 'Taqabbal Allahu minna wa minkum.'",
        "নামাযের পর ২টি খুতবা নীরবে শোনা অত্যন্ত গুরুত্বপূর্ণ। গোসল করা, উত্তম পোশাক পরা, সুগন্ধি ব্যবহার (পুরুষ), ভিন্ন পথে যাতায়াত করা এবং পরস্পরকে শুভেচ্ছা জানানো সুন্নাহ।"
    )
)

private val rakatChart = listOf(
    RakatRow("Fajr", "ফজর", "2 Sunnah", "2 Fard", "—", "—", "4"),
    RakatRow("Dhuhr", "যোহর", "4 Sunnah", "4 Fard", "2 Sunnah", "2 Nafl", "12"),
    RakatRow("Asr", "আসর", "4 Sunnah*", "4 Fard", "—", "—", "8"),
    RakatRow("Maghrib", "মাগরিব", "—", "3 Fard", "2 Sunnah", "2 Nafl", "7"),
    RakatRow("Isha", "ইশা", "4 Sunnah*", "4 Fard", "2 Sunnah", "2 Nafl + 3 Witr + 2 Nafl", "17"),
    RakatRow("Jumu'ah (Fri)", "জুমা", "4 Sunnah", "2 Fard", "4+2 Sunnah", "2 Nafl", "14")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalahGuideScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI
    var activeTab by remember { mutableStateOf(GuideTab.STEPS) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LuxurySubScreenHeader(
            title = if (isBn) "সালাত, জানাযা ও ঈদ শিক্ষা" else "Salah, Janazah & Eid",
            arabicTitle = "دليل الصلاة والجنازة والعيد",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (isBn) {
                            "সুন্নি ইসলাম ও বাংলাদেশের প্রচলিত হানাফী মাযহাব অনুসারে সাজানো হয়েছে। অন্যান্য গ্রহণযোগ্য সুন্নি মাযহাবে (শাফেয়ী, মালেকী, হাম্বলী) হাত বাঁধা, আমীন, কুনূত ও ঈদের তাকবীর সংখ্যায় সম্মানজনক পার্থক্য রয়েছে।"
                        } else {
                            "Prepared following mainstream Sunni Islam with Bangladesh's Hanafi fiqh as default. Other respected Sunni madhabs (Shafi'i, Maliki, Hanbali) hold valid differences in hand placement, Ameen, Qunoot, and Eid takbir counts."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = activeTab == GuideTab.STEPS,
                            onClick = { activeTab = GuideTab.STEPS },
                            label = { Text(if (isBn) "নামাযের ধাপ" else "Salah Steps") },
                            modifier = Modifier.testTag("guide_tab_steps")
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeTab == GuideTab.SEQUENCES,
                            onClick = { activeTab = GuideTab.SEQUENCES },
                            label = { Text(if (isBn) "২/৩/৪ রাকাত" else "2/3/4 Rakat") },
                            modifier = Modifier.testTag("guide_tab_sequences")
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeTab == GuideTab.WUDU,
                            onClick = { activeTab = GuideTab.WUDU },
                            label = { Text(if (isBn) "ওযু" else "Wudu") },
                            modifier = Modifier.testTag("guide_tab_wudu")
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeTab == GuideTab.WITR,
                            onClick = { activeTab = GuideTab.WITR },
                            label = { Text(if (isBn) "বিতর ও কুনূত" else "Witr") },
                            modifier = Modifier.testTag("guide_tab_witr")
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeTab == GuideTab.JANAZAH,
                            onClick = { activeTab = GuideTab.JANAZAH },
                            label = { Text(if (isBn) "জানাযা" else "Janazah") },
                            modifier = Modifier.testTag("guide_tab_janazah")
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeTab == GuideTab.EID,
                            onClick = { activeTab = GuideTab.EID },
                            label = { Text(if (isBn) "ঈদের নামায" else "Eid Salah") },
                            modifier = Modifier.testTag("guide_tab_eid")
                        )
                    }
                    item {
                        FilterChip(
                            selected = activeTab == GuideTab.RAKATS,
                            onClick = { activeTab = GuideTab.RAKATS },
                            label = { Text(if (isBn) "রাকাত ছক" else "Rakat Chart") },
                            modifier = Modifier.testTag("guide_tab_rakats")
                        )
                    }
                }
            }

            when (activeTab) {
                GuideTab.STEPS -> itemsIndexed(salahSteps) { _, step -> StepCard(step, isBn) }
                GuideTab.SEQUENCES -> itemsIndexed(rakahSequenceSteps) { _, step -> StepCard(step, isBn) }
                GuideTab.WUDU -> itemsIndexed(wuduSteps) { _, step -> StepCard(step, isBn) }
                GuideTab.WITR -> itemsIndexed(witrSteps) { _, step -> StepCard(step, isBn) }
                GuideTab.JANAZAH -> itemsIndexed(janazahSteps) { _, step -> StepCard(step, isBn) }
                GuideTab.EID -> itemsIndexed(eidSteps) { _, step -> StepCard(step, isBn) }
                GuideTab.RAKATS -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(DeepEmerald, RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                ) {
                                    Text("Prayer", color = SoftGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                    Text("Before", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("Fard", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                                    Text("After", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("Total", color = SoftGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                                }
                                rakatChart.forEach { row ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(if (isBn) row.prayerBn else row.prayerEn, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                        Text(row.sunnahBefore, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                        Text(row.fard, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                                        Text(if (row.naflWitr != "—") "${row.sunnahAfter}\n${row.naflWitr}" else row.sunnahAfter, fontSize = 10.sp, modifier = Modifier.weight(1f))
                                        Text(if (isBn) toBengaliDigits(row.total) else row.total, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                                    }
                                    HorizontalDivider()
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isBn) "* আসর ও ইশার ফরযের পূর্বের ৪ রাকাত সুন্নাহ গাইরে মুয়াক্কাদাহ।"
                                    else "* 4 Sunnah before Asr & Isha are Sunnah Ghayr Mu'akkadah (recommended).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepCard(step: SalahStep, isBn: Boolean) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isBn) step.titleBn else step.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.titleMedium.fontFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (step.arabic.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = step.arabic,
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        lineHeight = 36.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            if (step.bnPron.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = step.bnPron,
                    fontFamily = NotoBengaliFontFamily,
                    fontSize = 14.sp,
                    color = ChampagneGold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isBn) step.descBn else step.descEn,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (step.ref.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ref: ${step.ref}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold
                )
            }
        }
    }
}
