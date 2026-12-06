package com.aditya.monepurse.features.portfolio

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PortfolioViewModel : ViewModel() {

    // Raw sample list matching your screenshot
    private val rawActivities = mutableListOf(
        PortfolioActivityItem(
            id = "1",
            isBought = true,
            dateText = "Oct 22, 2024",
            monthYear = "October 2024",
            assetName = "Vanguard S&P 500 Ind...",
            tickerExchange = "VOO • Vanguard",
            totalValue = 4721.00,
            profitLossText = "+14.45% unrealized",
            isProfit = true,
            stat1Label = "Shares Bought",
            stat1Value = "10.00",
            stat2Label = "Total Invested",
            stat2Value = "$4,721.00",
            stat3Label = "Live Price",
            stat3Value = "$540.32"
        ),
        PortfolioActivityItem(
            id = "2",
            isBought = true,
            dateText = "Oct 16, 2024",
            monthYear = "October 2024",
            assetName = "Apple Inc.",
            tickerExchange = "AAPL • NASDAQ",
            totalValue = 2847.60,
            profitLossText = "+14.92% unrealized",
            isProfit = true,
            stat1Label = "Shares Bought",
            stat1Value = "15.00",
            stat2Label = "Total Invested",
            stat2Value = "$2,847.60",
            stat3Label = "Live Price",
            stat3Value = "$218.24"
        ),
        PortfolioActivityItem(
            id = "3",
            isBought = false,
            dateText = "Oct 11, 2024",
            monthYear = "October 2024",
            assetName = "Microsoft Corporati...",
            tickerExchange = "MSFT • NASDAQ",
            totalValue = 3401.76,
            profitLossText = "+$461.76 Realized Profit",
            isProfit = true,
            stat1Label = "Shares Sold",
            stat1Value = "8.00",
            stat2Label = "Sale Price",
            stat2Value = "$425.22",
            stat3Label = "Proceeds",
            stat3Value = "$3,401.76"
        ),
        PortfolioActivityItem(
            id = "4",
            isBought = false,
            dateText = "Oct 04, 2024",
            monthYear = "October 2024",
            assetName = "Tesla, Inc.",
            tickerExchange = "TSLA • NASDAQ",
            totalValue = 971.00,
            profitLossText = "-$79.00 Loss",
            isProfit = false,
            stat1Label = "Shares Sold",
            stat1Value = "5.00",
            stat2Label = "Sale Price",
            stat2Value = "$194.20",
            stat3Label = "Proceeds",
            stat3Value = "$971.00"
        )
    )

    private val _uiState = MutableStateFlow(PortfolioUiState())
    val uiState: StateFlow<PortfolioUiState> = _uiState.asStateFlow()

    init {
        applyFilters()
    }

    fun onTypeFilterChanged(filter: TransactionTypeFilter) {
        _uiState.update { it.copy(selectedTypeFilter = filter) }
        applyFilters()
    }

    fun onMonthChanged(month: String) {
        _uiState.update { it.copy(selectedMonth = month) }
        applyFilters()
    }

    fun onSortOrderChanged(sortOrder: ValueSortOrder) {
        _uiState.update { it.copy(selectedSortOrder = sortOrder) }
        applyFilters()
    }

    fun logAsset(
        assetName: String,
        ticker: String,
        isBought: Boolean,
        shares: Double,
        pricePerShare: Double,
        totalPrice: Double,
        dateText: String = "Oct 24, 2024",
        monthYear: String = "October 2024"
    ) {
        val newItem = PortfolioActivityItem(
            id = java.util.UUID.randomUUID().toString(),
            isBought = isBought,
            dateText = dateText,
            monthYear = monthYear,
            assetName = assetName,
            tickerExchange = "$ticker • NASDAQ",
            totalValue = totalPrice,
            profitLossText = if (isBought) "+0.00% unrealized" else "+$0.00 Realized Profit",
            isProfit = true,
            stat1Label = if (isBought) "Shares Bought" else "Shares Sold",
            stat1Value = String.format(java.util.Locale.US, "%.2f", shares),
            stat2Label = if (isBought) "Total Invested" else "Sale Price",
            stat2Value = "$${String.format(java.util.Locale.US, "%,.2f", if (isBought) totalPrice else pricePerShare)}",
            stat3Label = if (isBought) "Live Price" else "Proceeds",
            stat3Value = "$${String.format(java.util.Locale.US, "%,.2f", if (isBought) pricePerShare else totalPrice)}"
        )
        rawActivities.add(0, newItem)
        applyFilters()
    }

    // Core Filtering and Sorting Pipeline
    private fun applyFilters() {
        val current = _uiState.value

        val filtered = rawActivities
            // 1. Filter by Month
            .filter { it.monthYear == current.selectedMonth }
            // 2. Filter by Transaction Type (All / Bought / Sold)
            .filter { item ->
                when (current.selectedTypeFilter) {
                    TransactionTypeFilter.ALL -> true
                    TransactionTypeFilter.BOUGHT -> item.isBought
                    TransactionTypeFilter.SOLD -> !item.isBought
                }
            }
            // 3. Sort by Value (High to Low or Low to High)
            .let { list ->
                when (current.selectedSortOrder) {
                    ValueSortOrder.HIGH_TO_LOW -> list.sortedByDescending { it.totalValue }
                    ValueSortOrder.LOW_TO_HIGH -> list.sortedBy { it.totalValue }
                    ValueSortOrder.DEFAULT -> list
                }
            }

        _uiState.update { it.copy(activities = filtered) }
    }
}