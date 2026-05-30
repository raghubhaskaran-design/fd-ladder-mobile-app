package com.example.data

import kotlin.math.pow

object FDCalculator {

    // Default static bank rates
    val defaultBanks = listOf(
        BankDetails(
            id = "sbi",
            name = "State Bank of India",
            logoText = "SBI",
            regularRates = listOf(6.80, 7.00, 6.75, 6.50, 6.50),
            seniorCitizenBonus = 0.50
        ),
        BankDetails(
            id = "hdfc",
            name = "HDFC Bank",
            logoText = "HDFC",
            regularRates = listOf(6.60, 7.00, 7.15, 7.20, 7.00),
            seniorCitizenBonus = 0.50
        ),
        BankDetails(
            id = "icici",
            name = "ICICI Bank",
            logoText = "ICICI",
            regularRates = listOf(6.70, 7.20, 7.00, 7.00, 7.00),
            seniorCitizenBonus = 0.50
        ),
        BankDetails(
            id = "axis",
            name = "Axis Bank",
            logoText = "AXIS",
            regularRates = listOf(6.70, 7.10, 7.10, 7.20, 7.00),
            seniorCitizenBonus = 0.50
        ),
        BankDetails(
            id = "post_office",
            name = "Post Office (RD/FD)",
            logoText = "POST",
            regularRates = listOf(6.90, 7.00, 7.10, 7.20, 7.50),
            seniorCitizenBonus = 0.00 // Government Post Office rates are usually uniform
        )
    )

    /**
     * Calculates the 5-year growth of a single FD.
     * FDs typically compound quarterly.
     */
    fun calculateSingleFDGrowth(
        principal: Double,
        bank: BankDetails,
        isSenior: Boolean,
        withTds: Boolean
    ): List<FDGrowthResult> {
        val results = mutableListOf<FDGrowthResult>()
        var balance = principal
        val bonus = if (isSenior) bank.seniorCitizenBonus else 0.0
        val tdsThreshold = if (isSenior) 50000.0 else 40000.0

        for (year in 1..5) {
            val rate = bank.regularRates.getOrElse(year - 1) { bank.regularRates.last() } + bonus
            val opening = balance
            
            // Quarterly compounding formula for 1 year: A = P * (1 + r/400)^4
            val compoundedAmount = opening * (1.0 + (rate / 100.0) / 4.0).pow(4.0)
            val interestEarned = compoundedAmount - opening
            
            val tds = if (withTds && interestEarned > tdsThreshold) {
                interestEarned * 0.10 // 10% TDS
            } else {
                0.0
            }
            
            val closing = opening + interestEarned - tds
            results.add(
                FDGrowthResult(
                    year = year,
                    openingBalance = opening,
                    interestRatePercent = rate,
                    interestAccrued = interestEarned,
                    tdsDeducted = tds,
                    closingBalance = closing
                )
            )
            balance = closing
        }
        return results
    }

    /**
     * Simulates the 5-Year FD Ladder.
     * Total amount is split into 5 equal parts, invested in 1Y, 2Y, 3Y, 4Y, 5Y FDs.
     * Every year:
     * - The maturing FD (originally 1Y, or later reinvested) matures with its full compound rate.
     * - The matured proceeds (Principal + Net compounded Interest) are reinvested for a fresh 5Y.
     * - Other FDs active in the portfolio grow for that 1-year segment.
     */
    fun simulateFDLadder(
        totalAmount: Double,
        bank: BankDetails,
        isSenior: Boolean,
        withTds: Boolean
    ): List<LadderProjectedYear> {
        val basePart = totalAmount / 5.0
        val bonus = if (isSenior) bank.seniorCitizenBonus else 0.0
        val tdsThreshold = (if (isSenior) 50000.0 else 40000.0) / 5.0 // Proportionate threshold per FD

        // Define initial 5 FDs with maturity durations representing 1, 2, 3, 4, 5 years.
        // We track: initialAmount, remaining years until maturity, the rate applied, and the current compounded value.
        var portfolio = List(5) { index ->
            val yearsRateIdx = index // 0..4 indexes correspond to 1..5 years
            val rate = bank.regularRates.getOrElse(yearsRateIdx) { bank.regularRates.last() } + bonus
            LadderFD(
                initialAmount = basePart,
                remainingYears = index + 1,
                rateApplied = rate,
                currentYearValue = basePart
            )
        }

        val results = mutableListOf<LadderProjectedYear>()

        for (year in 1..5) {
            val freshInvestments = mutableListOf<LadderFD>()
            var maturingTotal = 0.0
            var newReinvested = 0.0
            val explanation: String

            // 1. Roll forward each FD by 1 year. Calculate its growth & check if it matures.
            val updatedPortfolio = portfolio.map { fd ->
                // Compound this FD's value for 1 year at its applied rate
                val currentValBeforeGrowth = fd.currentYearValue
                val aftercompounded = currentValBeforeGrowth * (1.0 + (fd.rateApplied / 100.0) / 4.0).pow(4.0)
                val interestForThisYear = aftercompounded - currentValBeforeGrowth
                
                val tds = if (withTds && interestForThisYear > tdsThreshold) {
                    interestForThisYear * 0.10
                } else {
                    0.0
                }
                
                val endingValue = currentValBeforeGrowth + interestForThisYear - tds
                val nextRemainingYears = fd.remainingYears - 1

                if (nextRemainingYears == 0) {
                    // This FD is maturing!
                    maturingTotal += endingValue
                    // Returned as finished but we will replace it during reinvestment.
                    fd.copy(
                        remainingYears = 0,
                        currentYearValue = endingValue
                    )
                } else {
                    fd.copy(
                        remainingYears = nextRemainingYears,
                        currentYearValue = endingValue
                    )
                }
            }

            // 2. The matured amount is reinvested into a fresh 5-Year FD.
            // Under laddering, a matured FD is reinvested for the maximum rate (5-Year rate).
            val fiveYearRate = bank.regularRates.last() + bonus
            val reinvestedFD = LadderFD(
                initialAmount = maturingTotal,
                remainingYears = 5,
                rateApplied = fiveYearRate,
                currentYearValue = maturingTotal
            )

            newReinvested = maturingTotal

            // Assemble new active portfolio
            // Replace the matured FD (remainingYears == 0) with the new 5Y reinvested FD
            val nextPortfolio = updatedPortfolio.filter { it.remainingYears > 0 }.toMutableList().apply {
                add(reinvestedFD)
            }

            portfolio = nextPortfolio
            val totalValue = portfolio.sumOf { it.currentYearValue }

            explanation = "At year $year, the FD originally maturing in this year matured with total proceeds of ₹${String.format("%,.2f", maturingTotal)}. This entire amount was immediately reinvested into a high-yield 5-Year FD at ${String.format("%.2f", fiveYearRate)}%."

            results.add(
                LadderProjectedYear(
                    year = year,
                    explanation = explanation,
                    freshInvestments = portfolio,
                    maturingAmount = maturingTotal,
                    reinvestedAmount = newReinvested,
                    totalPortfolioValue = totalValue
                )
            )
        }

        return results
    }
}
