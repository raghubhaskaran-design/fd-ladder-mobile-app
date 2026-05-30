package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BankDetails(
    val id: String,
    val name: String,
    val logoText: String,
    val regularRates: List<Double>, // 5 values for 1Y, 2Y, 3Y, 4Y, 5Y respectively
    val seniorCitizenBonus: Double  // usually 0.50 (percentage points, e.g. 0.50%)
)

data class FDGrowthResult(
    val year: Int,
    val openingBalance: Double,
    val interestRatePercent: Double,
    val interestAccrued: Double,
    val tdsDeducted: Double,
    val closingBalance: Double
)

data class LadderProjectedYear(
    val year: Int,
    val explanation: String,
    val freshInvestments: List<LadderFD>,
    val maturingAmount: Double,
    val reinvestedAmount: Double,
    val totalPortfolioValue: Double
)

data class LadderFD(
    val initialAmount: Double,
    val remainingYears: Int,
    val rateApplied: Double,
    val currentYearValue: Double
)
