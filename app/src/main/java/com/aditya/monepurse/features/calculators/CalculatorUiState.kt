package com.aditya.monepurse.features.calculators

enum class CalculatorType {
    SIP_WEALTH_BUILDER,
    LOAN_EMI_PLANNER
}

data class SipCalculatorState(
    val monthlyInvestment: Double = 500.0,
    val expectedReturnRate: Double = 12.0, // CAGR in %
    val timeHorizonYears: Int = 15
) {
    // Total number of monthly installments: n = years * 12
    val totalMonths: Int
        get() = timeHorizonYears * 12

    // Total principal amount invested: P * n
    val totalInvested: Double
        get() = monthlyInvestment * totalMonths

    // Monthly interest rate: i = r / (12 * 100)
    private val monthlyRate: Double
        get() = (expectedReturnRate / 100.0) / 12.0

    // Future Value (FV) of SIP:
    // M = P * [ ((1 + i)^n - 1) / i ] * (1 + i)
    val totalMaturityValue: Double
        get() {
            if (monthlyRate <= 0.0) return totalInvested
            val compoundFactor = Math.pow(1.0 + monthlyRate, totalMonths.toDouble())
            return monthlyInvestment * ((compoundFactor - 1.0) / monthlyRate) * (1.0 + monthlyRate)
        }

    // Estimated Wealth Gained: Total Maturity - Principal Invested
    val estimatedReturns: Double
        get() = (totalMaturityValue - totalInvested).coerceAtLeast(0.0)

    // Percentage of total that came from invested capital
    val investedPercentage: Float
        get() = if (totalMaturityValue > 0) (totalInvested / totalMaturityValue).toFloat() else 0f

    // Percentage of total that came from compounding returns
    val returnsPercentage: Float
        get() = if (totalMaturityValue > 0) (estimatedReturns / totalMaturityValue).toFloat() else 0f
}

data class LoanCalculatorState(
    val loanAmount: Double = 160000.0,
    val interestRate: Double = 10.1,
    val tenureYears: Int = 10,
    val isAddedToBudget: Boolean = true
) {
    val totalMonths: Int
        get() = tenureYears * 12

    // Monthly interest rate: r = (annualRate / 100) / 12
    val monthlyRate: Double
        get() = (interestRate / 100.0) / 12.0

    // Reducing balance EMI: E = P * r * (1 + r)^n / ((1 + r)^n - 1)
    val monthlyEmi: Double
        get() {
            if (loanAmount <= 0.0 || tenureYears <= 0) return 0.0
            if (monthlyRate <= 0.0) return loanAmount / totalMonths
            val factor = Math.pow(1.0 + monthlyRate, totalMonths.toDouble())
            return loanAmount * (monthlyRate * factor) / (factor - 1.0)
        }

    val totalPayment: Double
        get() {
            if (loanAmount <= 0.0 || tenureYears <= 0) return 0.0
            return monthlyEmi * totalMonths
        }

    val totalInterest: Double
        get() = (totalPayment - loanAmount).coerceAtLeast(0.0)

    val principalPercentage: Float
        get() = if (totalPayment > 0) (loanAmount / totalPayment).toFloat() else 0f

    val interestPercentage: Float
        get() = if (totalPayment > 0) (totalInterest / totalPayment).toFloat() else 0f
}

data class CalculatorUiState(
    val selectedCalculator: CalculatorType = CalculatorType.SIP_WEALTH_BUILDER,
    val sipState: SipCalculatorState = SipCalculatorState(),
    val loanState: LoanCalculatorState = LoanCalculatorState()
)
