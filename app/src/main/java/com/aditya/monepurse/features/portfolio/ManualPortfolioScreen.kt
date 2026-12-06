package com.aditya.monepurse.features.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aditya.monepurse.core.theme.AppBackground
import com.aditya.monepurse.core.theme.BrandDark
import com.aditya.monepurse.core.theme.CardSubtleBg
import com.aditya.monepurse.core.theme.CardWhite
import com.aditya.monepurse.core.theme.PrimaryBlue
import com.aditya.monepurse.core.theme.SuccessGreen
import com.aditya.monepurse.core.theme.TextMuted

private val LightGreenBg = Color(0xFFDCFCE7) // Soft light green for badges

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualPortfolioScreen(
    viewModel: PortfolioViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    var showAddAssetSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Total Portfolio Value Card (already built)
            TotalPortfolioValueCard()

            // 2. Filter Chips Row (All, Bought, Sold)
            TransactionTypeChipsRow(
                selectedFilter = uiState.selectedTypeFilter,
                onFilterSelected = { viewModel.onTypeFilterChanged(it) }
            )

            // 3. Month Selector Bar (October 2024 • Activity | Change Month ▾)
            MonthSelectorCard(
                currentMonth = uiState.selectedMonth,
                availableMonths = uiState.availableMonths,
                onMonthSelected = { viewModel.onMonthChanged(it) }
            )

            // 4. Section Header + Sort by Value Dropdown
            MonthlyActivityHeader(
                currentMonth = uiState.selectedMonth,
                selectedSort = uiState.selectedSortOrder,
                onSortSelected = { viewModel.onSortOrderChanged(it) }
            )

            // 5. Activity Cards List
            uiState.activities.forEach { activity ->
                PortfolioActivityCard(item = activity)
            }

            // Space so content isn't covered by the floating action button
            Spacer(modifier = Modifier.height(72.dp))
        }

        // Floating Action Button: "+ Log Asset"
        Surface(
            onClick = { showAddAssetSheet = true },
            shape = RoundedCornerShape(16.dp),
            color = PrimaryBlue,
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Log Asset",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Log Asset",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        // Bottom Sheet for Recording Investment / Logging Asset
        if (showAddAssetSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddAssetSheet = false },
                sheetState = sheetState,
                containerColor = CardWhite,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                AssetTransactionBottomSheetContent(
                    onDismiss = { showAddAssetSheet = false },
                    onSaveAsset = { name, ticker, isBought, shares, price, total ->
                        viewModel.logAsset(
                            assetName = name,
                            ticker = ticker,
                            isBought = isBought,
                            shares = shares,
                            pricePerShare = price,
                            totalPrice = total
                        )
                    }
                )
            }
        }
    }
}

// --- Composable Components ---

@Composable
private fun TransactionTypeChipsRow(
    selectedFilter: TransactionTypeFilter,
    onFilterSelected: (TransactionTypeFilter) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TransactionTypeFilter.entries.forEach { filter ->
            val isSelected = selectedFilter == filter
            Surface(
                onClick = { onFilterSelected(filter) },
                shape = CircleShape,
                color = if (isSelected) Color(0xFFDBEAFE) else Color(0xFFF1F5F9),
                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF93C5FD)) else null
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = filter.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) PrimaryBlue else TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthSelectorCard(
    currentMonth: String,
    availableMonths: List<String>,
    onMonthSelected: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = BrandDark)) {
                            append(currentMonth)
                        }
                        append(" • Activity")
                    },
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Box {
                Row(
                    modifier = Modifier.clickable { isExpanded = true },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Change Month",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryBlue
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }

                DropdownMenu(
                    expanded = isExpanded,
                    onDismissRequest = { isExpanded = false }
                ) {
                    availableMonths.forEach { month ->
                        DropdownMenuItem(
                            text = { Text(month) },
                            onClick = {
                                onMonthSelected(month)
                                isExpanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyActivityHeader(
    currentMonth: String,
    selectedSort: ValueSortOrder,
    onSortSelected: (ValueSortOrder) -> Unit
) {
    var isSortExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "MONTHLY ACTIVITY • ${currentMonth.uppercase()}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 0.5.sp
        )

        Box {
            Row(
                modifier = Modifier.clickable { isSortExpanded = true },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = selectedSort.label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryBlue
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(16.dp)
                )
            }

            DropdownMenu(
                expanded = isSortExpanded,
                onDismissRequest = { isSortExpanded = false }
            ) {
                ValueSortOrder.entries.forEach { sortOption ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = sortOption.label,
                                fontWeight = if (selectedSort == sortOption) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onSortSelected(sortOption)
                            isSortExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PortfolioActivityCard(item: PortfolioActivityItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Type Badge + Value
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (item.isBought) Color(0xFFDCFCE7) else Color(0xFFFFE4E6)
                ) {
                    Text(
                        text = "${if (item.isBought) "⊕ Bought" else "⊖ Sold"} • ${item.dateText}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.isBought) SuccessGreen else Color(0xFFE11D48),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = "${if (item.isBought) "+" else ""}$${String.format("%,.2f", item.totalValue)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )
            }

            // Asset Name + Gain/Loss Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.assetName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandDark,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.tickerExchange,
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (item.isProfit) Color(0xFFDCFCE7) else Color(0xFFFFE4E6)
                ) {
                    Text(
                        text = item.profitLossText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.isProfit) SuccessGreen else Color(0xFFE11D48),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // 3-Column Metrics (Shares, Invested/Sale Price, Live Price/Proceeds)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = CardSubtleBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatMetricColumn(label = item.stat1Label, value = item.stat1Value)
                    StatMetricColumn(label = item.stat2Label, value = item.stat2Value)
                    StatMetricColumn(
                        label = item.stat3Label,
                        value = item.stat3Value,
                        valueColor = if (item.isBought) SuccessGreen else BrandDark
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMetricColumn(
    label: String,
    value: String,
    valueColor: Color = BrandDark
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 10.sp, color = TextMuted)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@Composable
private fun TotalPortfolioValueCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Top Header Row: Label with Info icon + Green Pill Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "TOTAL PORTFOLIO VALUE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMuted,
                        letterSpacing = 0.5.sp
                    )
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Portfolio Info",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Green Percentage Badge (+17.98%)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LightGreenBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "+17.98%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen
                        )
                    }
                }
            }

            // 2. Primary Value & All-time Returns
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "$42,180.25",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )

                // All-Time Returns with up arrow
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.SemiBold,
                                    color = SuccessGreen
                                )
                            ) {
                                append("+$6,420.80")
                            }
                            append(" all-time returns")
                        },
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }

            // 3. Two-Column Stats: Invested Capital & Realized Profit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Invested Capital Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSubtleBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Invested Capital",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMuted
                        )
                        Text(
                            text = "$35,759.45",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandDark
                        )
                    }
                }

                // Realized Profit Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSubtleBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Realized Profit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMuted
                        )
                        Text(
                            text = "+$1,850.00",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen
                        )
                    }
                }
            }

            // 4. Day's Gain Full-Width Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardSubtleBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Day's Gain",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMuted
                        )
                    }

                    Text(
                        text = "+$312.40 (+0.75%)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SuccessGreen
                    )
                }
            }
        }
    }
}
