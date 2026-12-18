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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.prayer.toBengaliDigits
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.theme.AmiriFontFamily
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
    val descBn: String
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

private enum class GuideTab { STEPS, WITR, RAKATS, WUDU }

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
        "5. Wash Face (3x)", "৫. মুখমণ্ডল ধৌত করা (৩ বার)",
        "", "",
        "Wash the entire face from the hairline to the chin and ear to ear three times (Fard).",
        "কপালের চুলের গোড়া থেকে থুতনির নিচ পর্যন্ত এবং এক কান থেকে অন্য কান পর্যন্ত সম্পূর্ণ মুখমণ্ডল তিনবার ধৌত করুন (ফরয)।"
    ),
    SalahStep(
        "6. Wash Arms to Elbows (3x)", "৬. কনুইসহ উভয় হাত ধৌত করা (৩ বার)",
        "", "",
        "Wash the right arm including the elbow 3 times, then the left arm 3 times (Fard).",
        "প্রথমে ডান হাত কনুইসহ ৩ বার এবং পরে বাম হাত কনুইসহ ৩ বার ধৌত করুন (ফরয)।"
    ),
    SalahStep(
        "7. Masah of Head & Ears (1x)", "৭. মাথা ও কান মাসেহ করা (১ বার)",
        "", "",
        "Wipe wet hands over the head (at least a quarter is Fard in Hanafi; full head is Sunnah), then wipe the ears and nape.",
        "ভেজা হাতে মাথা মাসেহ করুন (হানাফী মতে এক-চতুর্থাংশ ফরয, পূর্ণ মাথা সুন্নাহ) এবং কান ও ঘাড় মাসেহ করুন।"
    ),
    SalahStep(
        "8. Wash Feet to Ankles (3x)", "৮. টাখনুসহ উভয় পা ধৌত করা (৩ বার)",
        "", "",
        "Wash the right foot including the ankle 3 times, then the left foot 3 times (Fard).",
        "প্রথমে ডান পা টাখনুসহ ৩ বার এবং পরে বাম পা টাখনুসহ ৩ বার ধৌত করুন (ফরয)।"
    ),
    SalahStep(
        "Dua After Wudu", "ওযুর পরের দোয়া",
        "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
        "আশহাদু আল-লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারীকা লাহু, ওয়া আশহাদু আন্না মুহাম্মাদান আবদুহু ওয়া রাসূলুহু।",
        "I bear witness that none has the right to be worshipped except Allah alone, and Muhammad is His servant and Messenger. (Sahih Muslim 234)",
        "আমি সাক্ষ্য দিচ্ছি যে আল্লাহ ছাড়া কোনো উপাস্য নেই, তাঁর কোনো শরীক নেই; এবং মুহাম্মদ (সা.) তাঁর বান্দা ও রাসূল। (সহিহ মুসলিম ২৩৪)"
    )
)

private val salahSteps = listOf(
    SalahStep(
        "1. Niyyah & Facing Qibla", "১. কিবলামুখী হয়ে নিয়ত",
        "", "",
        "Stand cleanly facing the Qibla with calm focus and intend the specific prayer (Fard/Sunnah/Witr) in your heart.",
        "পবিত্র হয়ে কিবলামুখী হয়ে দাঁড়ান এবং মনে মনে নির্দিষ্ট ওয়াক্তের নিয়ত করুন।"
    ),
    SalahStep(
        "2. Takbir-e-Tahrima", "২. তাকবীরে তাহরীমা",
        "اللَّهُ أَكْبَرُ", "আল্লাহু আকবার",
        "Raise both hands up to the earlobes (Hanafi men) or shoulders (women), say 'Allahu Akbar', and fold hands below the navel (men) or on the chest (women).",
        "কান পর্যন্ত (পুরুষ) বা কাঁধ পর্যন্ত (নারী) হাত তুলে 'আল্লাহু আকবার' বলুন এবং নাভির নিচে (পুরুষ) বা বুকের ওপর (নারী) হাত বাঁধুন।"
    ),
    SalahStep(
        "3. Sana (Opening Supplication)", "৩. ছানা পাঠ",
        "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالَى جَدُّكَ وَلَا إِلَهَ غَيْرُكَ",
        "সুবহানাকা আল্লাহুম্মা ওয়া বিহামদিকা, ওয়া তাবারাকাসমুকা, ওয়া তাআলা জাদ্দুকা, ওয়া লা ইলাহা গাইরুক।",
        "Glory be to You, O Allah, and praise. Blessed is Your Name and exalted is Your Majesty, and there is no deity worthy of worship besides You.",
        "হে আল্লাহ! আপনি পবিত্র ও প্রশংসাময়, আপনার নাম বরকতময়, আপনার মর্যাদা অতি উচ্চ এবং আপনি ছাড়া কোনো ইলাহ নেই।"
    ),
    SalahStep(
        "4. Ta'awwudh, Tasmiyah & Al-Fatihah", "৪. আউযুবিল্লাহ, বিসমিল্লাহ ও সূরা ফাতিহা",
        "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ • بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
        "আউযুবিল্লাহি মিনাশ শাইতানির রাজীম। বিসমিল্লাহির রাহমানির রাহীম।",
        "Recite Ta'awwudh, Bismillah, then Surah Al-Fatihah completely. In silent prayers say Ameen softly.",
        "আউযুবিল্লাহ ও বিসমিল্লাহ পড়ে সূরা ফাতিহা সম্পূর্ণ পাঠ করুন এবং শেষে আমীন বলুন।"
    ),
    SalahStep(
        "5. Recite Another Surah", "৫. অন্য একটি সূরা মিলানো",
        "قُلْ هُوَ اللَّهُ أَحَدٌ", "কুল হুয়াল্লাহু আহাদ...",
        "In the first two rakats of Fard (and all rakats of Sunnah/Witr/Nafl), recite at least three short ayahs or one complete surah.",
        "ফরযের প্রথম দুই রাকাতে এবং সুন্নাহ/নফল/বিতরের সব রাকাতে ফাতিহার পর অন্য একটি সূরা বা অন্তত ৩টি ছোট আয়াত পড়ুন।"
    ),
    SalahStep(
        "6. Ruku (Bowing)", "৬. রুকু",
        "سُبْحَانَ رَبِّيَ الْعَظِيمِ", "সুবহানা রাব্বিয়াল আযীম (৩ বার)",
        "Say 'Allahu Akbar', bow with a flat back gripping the knees, and recite 'Subhana Rabbiyal Azim' 3, 5, or 7 times.",
        "'আল্লাহু আকবার' বলে রুকুতে যান, হাঁটু শক্ত করে ধরুন, পিঠ সোজা রাখুন এবং কমপক্ষে ৩ বার তাসবীহ পড়ুন।"
    ),
    SalahStep(
        "7. Qaumah (Standing from Ruku)", "৭. কওমা (রুকু থেকে দাঁড়ানো)",
        "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ • رَبَّنَا لَكَ الْحَمْدُ",
        "সামিআল্লাহু লিমান হামিদাহ • রাব্বানা লাকাল হামদ",
        "Stand upright saying 'Sami'Allahu liman hamidah', then say 'Rabbana lakal hamd'.",
        "সোজা হয়ে দাঁড়ান এবং বলুন 'সামিআল্লাহু লিমান হামিদাহ', এরপর 'রাব্বানা লাকাল হামদ'।"
    ),
    SalahStep(
        "8. Sajdah (First Prostration)", "৮. প্রথম সিজদা",
        "سُبْحَانَ رَبِّيَ الْأَعْلَى", "সুবহানা রাব্বিয়াল আ'লা (৩ বার)",
        "Say 'Allahu Akbar', go into prostration touching forehead, nose, palms, knees, and toes to the ground. Recite 3+ times.",
        "'আল্লাহু আকবার' বলে সিজদায় যান। কপাল, নাক, দুই হাত, দুই হাঁটু ও পায়ের আঙুল মাটিতে লাগিয়ে কমপক্ষে ৩ বার পড়ুন।"
    ),
    SalahStep(
        "9. Jalsa (Sitting Between Sajdahs)", "৯. জলসা (দুই সিজদার মাঝে বসা)",
        "رَبِّ اغْفِرْ لِي", "রাব্বিগফিরলী",
        "Sit upright briefly between the two prostrations with composure and ask Allah for forgiveness.",
        "'আল্লাহু আকবার' বলে স্থির হয়ে বসুন এবং ক্ষমা প্রার্থনা করুন।"
    ),
    SalahStep(
        "10. Second Sajdah", "১০. দ্বিতীয় সিজদা",
        "سُبْحَانَ رَبِّيَ الْأَعْلَى", "সুবহানা রাব্বিয়াল আ'লা (৩ বার)",
        "Say 'Allahu Akbar' and perform the second prostration just like the first. This completes one rakat.",
        "'আল্লাহু আকবার' বলে দ্বিতীয় সিজদা আদায় করুন। এতে ১ রাকাত পূর্ণ হলো।"
    ),
    SalahStep(
        "11. Tashahhud (At-Tahiyyat)", "১১. তাশাহহুদ (আত্তাহিয়্যাতু)",
        "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
        "আত্তাহিয়্যাতু লিল্লাহি ওয়াস সালাওয়াতু ওয়াত তাইয়্যিবাতু, আসসালামু আলাইকা আইয়্যুহান নাবিয়্যু ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু, আসসালামু আলাইনা ওয়া আলা ইবাদিল্লাহিস সালিহীন। আশহাদু আল-লা ইলাহা ইল্লাল্লাহু ওয়া আশহাদু আন্না মুহাম্মাদান আবদুহু ওয়া রাসূলুহু।",
        "Recite while seated in Qadah (after 2nd rakat and final rakat). Raise the right index finger on 'La ilaha' and lower on 'illallah'.",
        "দুই রাকাত পর এবং শেষ রাকাতে বসে তাশাহহুদ পড়ুন।"
    ),
    SalahStep(
        "12. Durood Ibrahim", "১২. দরূদ ইবরাহীম",
        "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ • اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
        "আল্লাহুম্মা সাল্লি আলা মুহাম্মাদিউ ওয়া আলা আলি মুহাম্মাদ, কামা সাল্লাইতা আলা ইবরাহীমা ওয়া আলা আলি ইবরাহীম ইন্নাকা হামীদুম মাজীদ। আল্লাহুম্মা বারিক আলা মুহাম্মাদিউ ওয়া আলা আলি মুহাম্মাদ, কামা বারাকতা আলা ইবরাহীমা ওয়া আলা আলি ইবরাহীম ইন্নাকা হামীদুম মাজীদ।",
        "Recited in the final sitting after Tashahhud.",
        "শেষ বৈঠকে তাশাহহুদের পর দরূদ ইবরাহীম পাঠ করুন।"
    ),
    SalahStep(
        "13. Dua Masura", "১৩. দোয়া মাসূরা",
        "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ وَارْحَمْنِي إِنَّكَ أَنْتَ الْغَفُورُ الرَّحِيمُ",
        "আল্লাহুম্মা ইন্নী যালামতু নাফসী যুলমান কাছীরা, ওয়া লা ইয়াগফিরুয যুনূবা ইল্লা আনতা, ফাগফিরলী মাগফিরাতাম মিন ইনদিকা ওয়ারহামনী, ইন্নাকা আনতাল গাফূরুর রাহীম।",
        "O Allah, I have greatly wronged myself and none forgives sins except You. Grant me forgiveness from You and have mercy upon me. (Bukhari 834)",
        "হে আল্লাহ! আমি নিজের ওপর অনেক জুলুম করেছি; আপনি ছাড়া কেউ গুনাহ ক্ষমা করতে পারে না। আমাকে ক্ষমা করুন ও দয়া করুন। (বুখারী ৮৩৪)"
    ),
    SalahStep(
        "14. Salam & Dua After Salah", "১৪. সালাম ও নামায শেষের যিকির",
        "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
        "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ (ডানে ও বামে)",
        "Turn your face to the right shoulder and say Salam, then to the left shoulder. Afterwards recite Astaghfirullah (3x), Ayatul Kursi, and Tasbih Fatimi (33-33-34).",
        "প্রথমে ডান দিকে ও পরে বাম দিকে সালাম ফিরিয়ে নামায শেষ করুন। এরপর ৩ বার আস্তাগফিরুল্লাহ, আয়াতুল কুরসী ও তাসবীহে ফাতেমী পড়ুন।"
    )
)

private val witrSteps = listOf(
    SalahStep(
        "Witr Overview (Hanafi / Bangladesh)", "বিতর নামায (হানাফী / বাংলাদেশ নিয়ম)",
        "", "",
        "Witr is 3 rakats performed after Isha Salah (Wajib in Hanafi fiqh). Recite Tashahhud after 2nd rakat, stand for 3rd rakat, recite Al-Fatihah and a Surah, then raise hands saying 'Allahu Akbar' and recite Dua Qunoot before Ruku.",
        "ইশার নামাযের পর ৩ রাকাত বিতর (হানাফী মতে ওয়াজিব)। ২য় রাকাতে তাশাহহুদ পড়ে ৩য় রাকাতে দাঁড়ান; ফাতিহা ও সূরা পড়ে 'আল্লাহু আকবার' বলে হাত তুলে দোয়া কুনূত পড়ুন, তারপর রুকু ও সিজদা করুন।"
    ),
    SalahStep(
        "Dua Qunoot (Hanafi)", "দোয়া কুনূত",
        "اللَّهُمَّ إِنَّا نَسْتَعِينُكَ وَنَسْتَغْفِرُكَ وَنُؤْمِنُ بِكَ وَنَتَوَكَّلُ عَلَيْكَ وَنُثْنِي عَلَيْكَ الْخَيْرَ وَنَشْكُرُكَ وَلَا نَكْفُرُكَ وَنَخْلَعُ وَنَتْرُكُ مَنْ يَفْجُرُكَ • اللَّهُمَّ إِيَّاكَ نَعْبُدُ وَلَكَ نُصَلِّي وَنَسْجُدُ وَإِلَيْكَ نَسْعَى وَنَحْفِدُ وَنَرْجُو رَحْمَتَكَ وَنَخْشَى عَذَابَكَ إِنَّ عَذَابَكَ بِالْكُفَّارِ مُلْحَقٌ",
        "আল্লাহুম্মা ইন্না নাস্তাঈনুকা ওয়া নাস্তাগফিরুকা, ওয়া নু'মিনু বিকা ওয়া নাতাওয়াক্কালু আলাইকা, ওয়া নুছনী আলাইকাল খাইর, ওয়া নাশকুরুকা ওয়া লা নাকফুরুকা, ওয়া নাখলাউ ওয়া নাতরুকু মাইঁ-ইয়াফজুরুক। আল্লাহুম্মা ইয়্যাকা না'বুদু ওয়া লাকা নুসাল্লী ওয়া নাসজুদু, ওয়া ইলাইকা নাস'আ ওয়া নাহফিদু, ওয়া নারজু রাহমাতাকা ওয়া নাখশা আযাবাকা, ইন্না আযাবাকা বিল-কুফফারি মুলহাক।",
        "O Allah, we seek Your help and forgiveness, believe in You, rely upon You, praise You for all good, thank You and do not deny You. O Allah, You alone we worship, to You we pray and prostrate, hoping for Your mercy and fearing Your punishment.",
        "হে আল্লাহ! আমরা আপনার সাহায্য ও ক্ষমা চাই, আপনার ওপর ঈমান ও ভরসা করি, আপনার প্রশংসা ও শুকরিয়া আদায় করি। আমরা কেবল আপনারই ইবাদত করি, আপনার জন্যই নামায ও সিজদা করি, আপনার রহমতের আশা করি ও শাস্তিকে ভয় করি।"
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

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LuxurySubScreenHeader(
            title = strings.salahGuide,
            arabicTitle = "دليل الصلاة والوضوء",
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
                            "এই গাইডটি বাংলাদেশের প্রচলিত হানাফী মাযহাব অনুসারে সাজানো হয়েছে। অন্যান্য গ্রহণযোগ্য মাযহাবে (শাফেয়ী, মালেকী, হাম্বলী) হাত বাঁধা, আমীন বলা বা কুনূত পড়ার ক্ষেত্রে সম্মানজনক পার্থক্য রয়েছে।"
                        } else {
                            "Prepared following the Hanafi guide common in Bangladesh. Other valid madhabs (Shafi'i, Maliki, Hanbali) have respected differences in hand placement, Ameen, and Qunoot."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = activeTab == GuideTab.STEPS, onClick = { activeTab = GuideTab.STEPS }, label = { Text(if (isBn) "নামাযের ধাপ" else "Salah Steps") }) }
                    item { FilterChip(selected = activeTab == GuideTab.WUDU, onClick = { activeTab = GuideTab.WUDU }, label = { Text(if (isBn) "ওযু শিক্ষা" else "Wudu") }) }
                    item { FilterChip(selected = activeTab == GuideTab.WITR, onClick = { activeTab = GuideTab.WITR }, label = { Text(if (isBn) "বিতর ও কুনূত" else "Witr & Qunoot") }) }
                    item { FilterChip(selected = activeTab == GuideTab.RAKATS, onClick = { activeTab = GuideTab.RAKATS }, label = { Text(if (isBn) "রাকাত ছক" else "Rakat Chart") }) }
                }
            }

            when (activeTab) {
                GuideTab.STEPS -> itemsIndexed(salahSteps) { _, step -> StepCard(step, isBn) }
                GuideTab.WUDU -> itemsIndexed(wuduSteps) { _, step -> StepCard(step, isBn) }
                GuideTab.WITR -> itemsIndexed(witrSteps) { _, step -> StepCard(step, isBn) }
                GuideTab.RAKATS -> {
                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth().background(DeepEmerald, RoundedCornerShape(8.dp)).padding(8.dp)) {
                                    Text("Prayer", color = SoftGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                    Text("Before", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("Fard", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.9f))
                                    Text("After", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text("Total", color = SoftGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                                }
                                rakatChart.forEach { row ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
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
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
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
                Text(
                    text = step.arabic,
                    fontFamily = AmiriFontFamily,
                    fontSize = 22.sp,
                    lineHeight = 36.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (step.bnPron.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = step.bnPron,
                    fontFamily = NotoBengaliFontFamily,
                    fontSize = 14.sp,
                    color = SoftGold.copy(alpha = 0.95f)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isBn) step.descBn else step.descEn,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = if (isBn) NotoBengaliFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
