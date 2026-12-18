package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.zakat.NisabBasis
import com.example.domain.zakat.ZakatCalculator
import com.example.domain.zakat.ZakatInput
import com.example.i18n.AppLanguage
import com.example.i18n.LocalNoorStrings
import com.example.ui.components.GoldPillBadge
import com.example.ui.components.IslamicGeometricOverlay
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySubScreenHeader
import com.example.ui.components.SanctuaryDarkCard
import com.example.ui.components.isLuxuryDarkTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneHighlight
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SoftIvory
import java.util.Locale

@Composable
fun ZakatCalculatorScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI
    val isDark = isLuxuryDarkTheme()

    var cash by remember { mutableStateOf("") }
    var bank by remember { mutableStateOf("") }
    var goldGrams by remember { mutableStateOf("") }
    var goldPrice by remember { mutableStateOf("11500") }
    var silverGrams by remember { mutableStateOf("") }
    var silverPrice by remember { mutableStateOf("175") }
    var business by remember { mutableStateOf("") }
    var otherAssets by remember { mutableStateOf("") }
    var liabilities by remember { mutableStateOf("") }
    var nisabBasis by remember { mutableStateOf(NisabBasis.SILVER) }

    val result = remember(cash, bank, goldGrams, goldPrice, silverGrams, silverPrice, business, otherAssets, liabilities, nisabBasis) {
        ZakatCalculator.calculate(
            ZakatInput(
                cashInHand = cash.toDoubleOrNull() ?: 0.0,
                bankSavings = bank.toDoubleOrNull() ?: 0.0,
                goldGrams = goldGrams.toDoubleOrNull() ?: 0.0,
                goldPricePerGram = goldPrice.toDoubleOrNull() ?: 0.0,
                silverGrams = silverGrams.toDoubleOrNull() ?: 0.0,
                silverPricePerGram = silverPrice.toDoubleOrNull() ?: 0.0,
                businessAssets = business.toDoubleOrNull() ?: 0.0,
                otherAssets = otherAssets.toDoubleOrNull() ?: 0.0,
                liabilities = liabilities.toDoubleOrNull() ?: 0.0,
                nisabBasis = nisabBasis
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LuxurySubScreenHeader(
            title = strings.zakatCalculator,
            arabicTitle = "حاسبة الزكاة",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SanctuaryDarkCard(cornerRadius = 28.dp) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        IslamicGeometricOverlay(
                            modifier = Modifier.matchParentSize(),
                            lineColor = ChampagneGold.copy(alpha = 0.06f),
                            cellSizeDp = 56.dp
                        )
                        Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoldPillBadge(
                                text = if (result.isEligible) strings.zakatEligible else strings.zakatNotEligible,
                                darkBg = true
                            )
                            Text(
                                text = String.format(Locale.ENGLISH, "%,.2f", result.zakatDue),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChampagneHighlight,
                                modifier = Modifier.testTag("zakat_due_amount")
                            )
                            Text(strings.zakatPayable, style = MaterialTheme.typography.bodyMedium, color = SoftIvory.copy(alpha = 0.78f))
                            HorizontalDivider(color = ChampagneGold.copy(alpha = 0.25f))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.totalNetWealth, color = SoftIvory.copy(alpha = 0.8f), fontSize = 13.sp)
                                Text(String.format(Locale.ENGLISH, "%,.2f", result.netZakatableWealth), fontFamily = JetBrainsMonoFontFamily, color = SoftIvory, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(strings.nisabThreshold, color = SoftIvory.copy(alpha = 0.8f), fontSize = 13.sp)
                                Text(String.format(Locale.ENGLISH, "%,.2f", result.nisabThreshold), fontFamily = JetBrainsMonoFontFamily, color = ChampagneHighlight, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                LuxuryCard(cornerRadius = 22.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isBn) "নিসাব মানদণ্ড নির্বাচন করুন" else "Nisab Standard",
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) ChampagneHighlight else DeepEmerald
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                NisabBasis.SILVER to (if (isBn) "রূপা (৬১২.৩৬ গ্রাম)" else "Silver (612.36g)"),
                                NisabBasis.GOLD to (if (isBn) "স্বর্ণ (৮৭.৪৮ গ্রাম)" else "Gold (87.48g)")
                            ).forEach { (basis, label) ->
                                val active = nisabBasis == basis
                                Surface(
                                    shape = CircleShape,
                                    color = if (active) DeepEmerald else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (active) ChampagneGold else ChampagneGold.copy(alpha = 0.35f)),
                                    modifier = Modifier.clickable { nisabBasis = basis }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) ChampagneHighlight else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                LuxuryCard(cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ZakatNumberField(if (isBn) "নগদ অর্থ (Cash)" else "Cash in Hand", cash) { cash = it }
                        ZakatNumberField(if (isBn) "ব্যাংক সঞ্চয় (Bank Savings)" else "Bank Savings", bank) { bank = it }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ZakatNumberField(if (isBn) "স্বর্ণ (গ্রাম)" else "Gold (grams)", goldGrams, Modifier.weight(1f)) { goldGrams = it }
                            ZakatNumberField(if (isBn) "স্বর্ণের দাম/গ্রাম" else "Gold Price/g", goldPrice, Modifier.weight(1f)) { goldPrice = it }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ZakatNumberField(if (isBn) "রূপা (গ্রাম)" else "Silver (grams)", silverGrams, Modifier.weight(1f)) { silverGrams = it }
                            ZakatNumberField(if (isBn) "রূপার দাম/গ্রাম" else "Silver Price/g", silverPrice, Modifier.weight(1f)) { silverPrice = it }
                        }
                        ZakatNumberField(if (isBn) "ব্যবসায়িক পণ্য ও পুঁজি" else "Business Inventory & Assets", business) { business = it }
                        ZakatNumberField(if (isBn) "অন্যান্য যাকাতযোগ্য সম্পদ" else "Other Eligible Assets & Shares", otherAssets) { otherAssets = it }
                        ZakatNumberField(if (isBn) "বাদযোগ্য ঋণ ও দায় (Liabilities)" else "Short-term Liabilities / Debts", liabilities) { liabilities = it }
                    }
                }
            }

            item {
                LuxuryCard(cornerRadius = 20.dp, goldBorderAlpha = 0.35f) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isBn) "যাকাত সংক্রান্ত নোট" else "Islamic Jurisprudence Note",
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) ChampagneHighlight else DeepEmerald
                        )
                        Text(
                            text = if (isBn) {
                                "নিসাব পরিমাণ সম্পদ পূর্ণ এক চান্দ্র বছর (হওল) অতিক্রম করলে মোট নিট সম্পদের ২.৫% যাকাত ফরয হয়। হানাফী মাযহাবে মিশ্র সম্পদের ক্ষেত্রে দরিদ্রদের কল্যাণে রূপার নিসাব (৫২.৫ তোলা / ৬১২.৩৬ গ্রাম) অনুসরণ করা হয়।"
                            } else {
                                "Zakat (2.5%) becomes obligatory when net zakatable wealth meets or exceeds the Nisab threshold for one full lunar year (Hawl). Many scholars recommend Silver Nisab (612.36g) for mixed assets to maximize benefit for the poor."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZakatNumberField(
    label: String,
    value: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.isEmpty() || input.matches(Regex("""^\d*\.?\d*$"""))) {
                onChange(input)
            }
        },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        modifier = modifier
    )
}
