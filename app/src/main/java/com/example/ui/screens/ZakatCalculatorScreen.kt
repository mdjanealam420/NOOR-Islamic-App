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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SoftGold
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZakatCalculatorScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    val strings = LocalNoorStrings.current
    val isBn = language == AppLanguage.BENGALI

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
        TopAppBar(
            title = { Text(strings.zakatCalculator, fontWeight = FontWeight.Bold) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Zakat Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepEmerald)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (result.isEligible) strings.zakatEligible else strings.zakatNotEligible,
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGold
                        )
                        Text(
                            text = String.format(Locale.ENGLISH, "%,.2f", result.zakatDue),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.testTag("zakat_due_amount")
                        )
                        Text(strings.zakatPayable, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.totalNetWealth, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                            Text(String.format(Locale.ENGLISH, "%,.2f", result.netZakatableWealth), fontFamily = JetBrainsMonoFontFamily, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.nisabThreshold, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                            Text(String.format(Locale.ENGLISH, "%,.2f", result.nisabThreshold), fontFamily = JetBrainsMonoFontFamily, color = SoftGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Nisab Selector
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (isBn) "নিসাব মানদণ্ড নির্বাচন করুন" else "Nisab Standard", fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = nisabBasis == NisabBasis.SILVER,
                                onClick = { nisabBasis = NisabBasis.SILVER },
                                label = { Text(if (isBn) "রূপা (৬১২.৩৬ গ্রাম)" else "Silver (612.36g)") }
                            )
                            FilterChip(
                                selected = nisabBasis == NisabBasis.GOLD,
                                onClick = { nisabBasis = NisabBasis.GOLD },
                                label = { Text(if (isBn) "স্বর্ণ (৮৭.৪৮ গ্রাম)" else "Gold (87.48g)") }
                            )
                        }
                    }
                }
            }

            // Asset Inputs
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

            // Fiqh Explanation Card
            item {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (isBn) "যাকাত সংক্রান্ত নোট" else "Islamic Jurisprudence Note", fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isBn) {
                                "নিসাব পরিমাণ সম্পদ পূর্ণ এক চান্দ্র বছর (হওল) অতিক্রম করলে মোট নিট সম্পদের ২.৫% যাকাত ফরয হয়। হানাফী মাযহাবে মিশ্র সম্পদের ক্ষেত্রে দরিদ্রদের কল্যাণে রূপার নিসাব (৫২.৫ তোলা / ৬১২.৩৬ গ্রাম) অনুসরণ করা হয়। অনুগ্রহ করে স্থানীয় বাজার দর ও আপনার মাযহাব অনুযায়ী যাচাই করে নিন।"
                            } else {
                                "Zakat (2.5%) becomes obligatory when net zakatable wealth meets or exceeds the Nisab threshold for one full lunar year (Hawl). Many scholars (including Hanafi jurisprudence) recommend Silver Nisab (612.36g) when holding mixed assets to maximize benefit for the poor. Please verify local metal rates and consult a scholar for complex holdings."
                            },
                            style = MaterialTheme.typography.bodyMedium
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
        singleLine = true,
        modifier = modifier
    )
}
