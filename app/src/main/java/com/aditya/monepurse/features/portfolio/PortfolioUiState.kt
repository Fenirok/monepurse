package com.aditya.monepurse.features.portfolio

// 1. Top Type Filter (All, Bought, Sold)
enum class TransactionTypeFilter(val label: String) {
    ALL("All"),
    BOUGHT("Bought"),
    SOLD("Sold")
}

// 2. Value Sorting Options (High to Low, Low to High)
enum class ValueSortOrder(val label: String) {
    DEFAULT("Sort by Value"),
    HIGH_TO_LOW("Value: High to Low"),
    LOW_TO_HIGH("Value: Low to High")
}

// 3. Activity Card Item Model
data class PortfolioActivityItem(
    val id: String,
    val isBought: Boolean,               // true = Bought (green), false = Sold (red)
    val dateText: String,                // e.g. "Oct 22, 2024"
    val monthYear: String,               // e.g. "October 2024"
    val assetName: String,               // "Vanguard S&P 500 Ind..."
    val tickerExchange: String,          // "VOO • Vanguard"
    val totalValue: Double,              // 4721.00 (numeric value for sorting)
    val profitLossText: String,          // "+14.45% unrealized" or "-$79.00 Loss"
    val isProfit: Boolean,               // true = green badge, false = red badge
    val stat1Label: String,              // "Shares Bought" / "Shares Sold"
    val stat1Value: String,              // "10.00"
    val stat2Label: String,              // "Total Invested" / "Sale Price"
    val stat2Value: String,              // "$4,721.00"
    val stat3Label: String,              // "Live Price" / "Proceeds"
    val stat3Value: String               // "$540.32"
)

// 4. Complete UI State
data class PortfolioUiState(
    val selectedTypeFilter: TransactionTypeFilter = TransactionTypeFilter.ALL,
    val selectedMonth: String = "October 2024",
    val availableMonths: List<String> = listOf("October 2024", "September 2024", "August 2024"),
    val selectedSortOrder: ValueSortOrder = ValueSortOrder.DEFAULT,
    val activities: List<PortfolioActivityItem> = emptyList()
)