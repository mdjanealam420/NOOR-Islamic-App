package com.example.domain.zakat

enum class NisabBasis { SILVER, GOLD }

data class ZakatInput(
    val cashInHand: Double = 0.0,
    val bankSavings: Double = 0.0,
    val goldGrams: Double = 0.0,
    val goldPricePerGram: Double = 11500.0, // Editable BDT/local currency rate
    val silverGrams: Double = 0.0,
    val silverPricePerGram: Double = 175.0,
    val businessAssets: Double = 0.0,
    val otherAssets: Double = 0.0,
    val liabilities: Double = 0.0,
    val nisabBasis: NisabBasis = NisabBasis.SILVER
)

data class ZakatResult(
    val totalGrossAssets: Double,
    val totalLiabilities: Double,
    val netZakatableWealth: Double,
    val nisabThreshold: Double,
    val isEligible: Boolean,
    val zakatDue: Double
)

object ZakatCalculator {
    const val GOLD_NISAB_GRAMS = 87.48   // 7.5 Tola / Bhori
    const val SILVER_NISAB_GRAMS = 612.36 // 52.5 Tola / Bhori
    const val ZAKAT_RATE = 0.025

    fun calculate(input: ZakatInput): ZakatResult {
        val goldValue = input.goldGrams.coerceAtLeast(0.0) * input.goldPricePerGram.coerceAtLeast(0.0)
        val silverValue = input.silverGrams.coerceAtLeast(0.0) * input.silverPricePerGram.coerceAtLeast(0.0)
        val gross = input.cashInHand.coerceAtLeast(0.0) +
            input.bankSavings.coerceAtLeast(0.0) +
            goldValue +
            silverValue +
            input.businessAssets.coerceAtLeast(0.0) +
            input.otherAssets.coerceAtLeast(0.0)
        val debts = input.liabilities.coerceAtLeast(0.0)
        val net = (gross - debts).coerceAtLeast(0.0)

        val nisab = when (input.nisabBasis) {
            NisabBasis.SILVER -> SILVER_NISAB_GRAMS * input.silverPricePerGram.coerceAtLeast(0.0)
            NisabBasis.GOLD -> GOLD_NISAB_GRAMS * input.goldPricePerGram.coerceAtLeast(0.0)
        }

        val eligible = net >= nisab && nisab > 0.0
        val zakat = if (eligible) net * ZAKAT_RATE else 0.0

        return ZakatResult(
            totalGrossAssets = gross,
            totalLiabilities = debts,
            netZakatableWealth = net,
            nisabThreshold = nisab,
            isEligible = eligible,
            zakatDue = zakat
        )
    }
}
