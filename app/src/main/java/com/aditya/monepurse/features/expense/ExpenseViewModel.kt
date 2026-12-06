package com.aditya.monepurse.features.expense

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class ExpenseViewModel : ViewModel() {

    private val initialTransactions = listOf(
        ExpenseTransactionItem(
            id = "1",
            title = "Blue Bottle Coffee",
            category = ExpenseCategory.FOOD_DRINKS,
            paymentMethod = "Apple Card • Today",
            amount = 14.50,
            dateGroup = "Today",
            dateText = "Today, 10:24 AM"
        ),
        ExpenseTransactionItem(
            id = "2",
            title = "Target",
            category = ExpenseCategory.SHOPPING,
            paymentMethod = "Apple Card • Today",
            amount = 84.20,
            dateGroup = "Today",
            dateText = "Today, 6:15 PM"
        ),
        ExpenseTransactionItem(
            id = "3",
            title = "Equinox",
            category = ExpenseCategory.FITNESS,
            paymentMethod = "Apple Card • May 11",
            amount = 120.00,
            dateGroup = "May 11",
            dateText = "May 11"
        ),
        ExpenseTransactionItem(
            id = "4",
            title = "Chevron",
            category = ExpenseCategory.TRANSPORTATION,
            paymentMethod = "Apple Card • May 11",
            amount = 45.00,
            dateGroup = "May 11",
            dateText = "May 11"
        )
    )

    private val _uiState = MutableStateFlow(
        ExpenseUiState(
            transactions = initialTransactions
        )
    )
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun addTransaction(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        paymentMethod: String
    ) {
        val newTransaction = ExpenseTransactionItem(
            id = UUID.randomUUID().toString(),
            title = title.ifBlank { "Expense" },
            category = category,
            paymentMethod = paymentMethod.ifBlank { "Apple Card • Today" },
            amount = amount,
            dateGroup = "Today",
            dateText = "Today"
        )
        _uiState.update { current ->
            current.copy(transactions = listOf(newTransaction) + current.transactions)
        }
    }
}
