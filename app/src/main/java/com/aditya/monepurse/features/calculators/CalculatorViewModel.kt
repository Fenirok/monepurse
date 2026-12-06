package com.aditya.monepurse.features.calculators

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onCalculatorTypeSelected(type: CalculatorType) {
        _uiState.update { it.copy(selectedCalculator = type) }
    }

    fun onMonthlyInvestmentChanged(amount: Double) {
        _uiState.update { current ->
            current.copy(sipState = current.sipState.copy(monthlyInvestment = amount))
        }
    }

    fun onExpectedReturnChanged(rate: Double) {
        _uiState.update { current ->
            current.copy(sipState = current.sipState.copy(expectedReturnRate = rate))
        }
    }

    fun onTimeHorizonChanged(years: Int) {
        _uiState.update { current ->
            current.copy(sipState = current.sipState.copy(timeHorizonYears = years))
        }
    }

    fun onLoanAmountChanged(amount: Double) {
        _uiState.update { current ->
            current.copy(loanState = current.loanState.copy(loanAmount = amount))
        }
    }

    fun onInterestRateChanged(rate: Double) {
        _uiState.update { current ->
            current.copy(loanState = current.loanState.copy(interestRate = rate))
        }
    }

    fun onLoanTenureChanged(years: Int) {
        _uiState.update { current ->
            current.copy(loanState = current.loanState.copy(tenureYears = years))
        }
    }

    fun onResetLoanParameters() {
        _uiState.update { current ->
            current.copy(
                loanState = LoanCalculatorState(
                    loanAmount = 160000.0,
                    interestRate = 10.1,
                    tenureYears = 10,
                    isAddedToBudget = current.loanState.isAddedToBudget
                )
            )
        }
    }

    fun onTogglePlanAddedToBudget() {
        _uiState.update { current ->
            current.copy(
                loanState = current.loanState.copy(
                    isAddedToBudget = !current.loanState.isAddedToBudget
                )
            )
        }
    }
}
