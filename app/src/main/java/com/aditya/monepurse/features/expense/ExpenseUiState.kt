package com.aditya.monepurse.features.expense

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class ExpenseCategory(
    val title: String,
    val icon: ImageVector,
    val bgColor: Color,
    val tintColor: Color
) {
    GROCERIES("Groceries & Household", Icons.Outlined.ShoppingBag, Color(0xFFDCFCE7), Color(0xFF16A34A)),
    FOOD_DRINKS("Food & Drinks", Icons.Outlined.Coffee, Color(0xFFFEF3C7), Color(0xFFD97706)),
    SHOPPING("Shopping", Icons.Outlined.Storefront, Color(0xFFF3E8FF), Color(0xFF9333EA)),
    TRANSPORTATION("Transportation", Icons.Outlined.DirectionsCar, Color(0xFFFEF3C7), Color(0xFFD97706)),
    FITNESS("Health & Fitness", Icons.Outlined.FitnessCenter, Color(0xFFE0F2FE), Color(0xFF0284C7)),
    ENTERTAINMENT("Entertainment", Icons.Outlined.Movie, Color(0xFFFFE4E6), Color(0xFFE11D48))
}

data class ExpenseTransactionItem(
    val id: String,
    val title: String,
    val category: ExpenseCategory,
    val paymentMethod: String,
    val amount: Double,
    val dateGroup: String = "Today",
    val dateText: String = "Today"
)

data class ExpenseUiState(
    val monthlyBudget: Double = 6500.00,
    val transactions: List<ExpenseTransactionItem> = emptyList(),
    val searchQuery: String = ""
) {
    val totalSpent: Double
        get() = transactions.sumOf { it.amount }

    val remainingBudget: Double
        get() = (monthlyBudget - totalSpent).coerceAtLeast(0.0)

    val budgetProgress: Float
        get() = if (monthlyBudget > 0) (totalSpent / monthlyBudget).toFloat().coerceIn(0f, 1f) else 0f
}
