package com.aditya.monepurse.features.calculators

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aditya.monepurse.core.theme.AppBackground
import com.aditya.monepurse.core.theme.BrandDark
import com.aditya.monepurse.core.theme.CardSubtleBg
import com.aditya.monepurse.core.theme.CardWhite
import com.aditya.monepurse.core.theme.PrimaryBlue
import com.aditya.monepurse.core.theme.TextMuted
import java.util.Locale

@Composable
fun LoanEmiPlannerScreen(
    calculatorViewModel: CalculatorViewModel = viewModel()
) {
    val uiState by calculatorViewModel.uiState.collectAsState()

    if (uiState.selectedCalculator == CalculatorType.SIP_WEALTH_BUILDER) {
        SipEmiCalculatorScreen(calculatorViewModel = calculatorViewModel)
        return
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mode Selector Tabs (SIP Wealth Builder vs Loan EMI Planner)
        CalculatorModeTabs(
            selectedType = uiState.selectedCalculator,
            onTypeSelected = { calculatorViewModel.onCalculatorTypeSelected(it) }
        )

        LoanEmiPlannerContent(
            state = uiState.loanState,
            onLoanAmountChanged = { calculatorViewModel.onLoanAmountChanged(it) },
            onInterestRateChanged = { calculatorViewModel.onInterestRateChanged(it) },
            onLoanTenureChanged = { calculatorViewModel.onLoanTenureChanged(it) },
            onResetClicked = { calculatorViewModel.onResetLoanParameters() },
            onTogglePlanAddedToBudget = { calculatorViewModel.onTogglePlanAddedToBudget() }
        )
    }
}

@Composable
fun LoanEmiPlannerContent(
    state: LoanCalculatorState,
    onLoanAmountChanged: (Double) -> Unit,
    onInterestRateChanged: (Double) -> Unit,
    onLoanTenureChanged: (Int) -> Unit,
    onResetClicked: () -> Unit,
    onTogglePlanAddedToBudget: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAmortizationSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header: Loan Parameters & Reset Action
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Loan Parameters",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BrandDark
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onResetClicked() }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.RestartAlt,
                    contentDescription = "Reset",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Reset",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryBlue
                )
            }
        }

        // 2. Loan Amount Card (Direct Entry)
        LoanAmountCard(
            loanAmount = state.loanAmount,
            onAmountChanged = onLoanAmountChanged
        )

        // 3. Annual Interest Rate Card (Slider with Red Thumb)
        AnnualInterestRateCard(
            interestRate = state.interestRate,
            onRateChanged = onInterestRateChanged
        )

        // 4. Tenure Period Card (Slider with Green Thumb)
        TenurePeriodCard(
            tenureYears = state.tenureYears,
            onTenureChanged = onLoanTenureChanged
        )

        // 5. Payment Summary Card
        PaymentSummaryCard(
            state = state,
            onAmortizationClicked = { showAmortizationSheet = true }
        )

        // 6. Action Button: Add to Monthly Budget / Plan Added to Budget!
        Button(
            onClick = onTogglePlanAddedToBudget,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (state.isAddedToBudget) Color(0xFF22C55E) else Color(0xFF00C48C)
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (state.isAddedToBudget) {
                        Icons.Outlined.CheckCircle
                    } else {
                        Icons.Outlined.AddCircleOutline
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (state.isAddedToBudget) "Plan Added to Budget!" else "Add to Monthly Budget",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Subtext Caption
        Text(
            text = "Standard reducing balance calculation model",
            fontSize = 11.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )
    }

    // Amortization Schedule Bottom Sheet
    if (showAmortizationSheet) {
        AmortizationScheduleSheet(
            state = state,
            onDismiss = { showAmortizationSheet = false }
        )
    }
}

// --- 2. Loan Amount Card ---
@Composable
private fun LoanAmountCard(
    loanAmount: Double,
    onAmountChanged: (Double) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalanceWallet,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Loan Amount",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandDark
                    )
                }

                Text(
                    text = "Direct Entry",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted
                )
            }

            // Input Display Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = CardSubtleBg
            ) {
                var isEditing by remember { mutableStateOf(false) }
                var textValue by remember(loanAmount) {
                    mutableStateOf(String.format(Locale.US, "%,.0f", loanAmount))
                }

                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandDark
                    )

                    BasicTextField(
                        value = if (isEditing) textValue.replace(",", "") else String.format(Locale.US, "%,.0f", loanAmount),
                        onValueChange = { input ->
                            isEditing = true
                            textValue = input
                            val parsed = input.filter { it.isDigit() }.toDoubleOrNull()
                            if (parsed != null) {
                                onAmountChanged(parsed)
                            } else if (input.isEmpty()) {
                                onAmountChanged(0.0)
                            }
                        },
                        textStyle = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandDark
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// --- 3. Annual Interest Rate Card ---
@Composable
private fun AnnualInterestRateCard(
    interestRate: Double,
    onRateChanged: (Double) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Percent,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Annual Interest Rate",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandDark
                    )
                }

                Text(
                    text = "${String.format(Locale.US, "%.1f", interestRate)}%",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )
            }

            Slider(
                value = interestRate.toFloat(),
                onValueChange = { onRateChanged(it.toDouble()) },
                valueRange = 1.0f..25.0f,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFDC2626), // Red thumb
                    activeTrackColor = Color(0xFFE2E8F0),
                    inactiveTrackColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            )
        }
    }
}

// --- 4. Tenure Period Card ---
@Composable
private fun TenurePeriodCard(
    tenureYears: Int,
    onTenureChanged: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Tenure Period",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandDark
                    )
                }

                Text(
                    text = "$tenureYears Years",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )
            }

            Slider(
                value = tenureYears.toFloat(),
                onValueChange = { onTenureChanged(it.toInt()) },
                valueRange = 1f..30f,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF16A34A), // Green thumb
                    activeTrackColor = Color(0xFFE2E8F0),
                    inactiveTrackColor = Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            )
        }
    }
}

// --- 5. Payment Summary Card ---
@Composable
private fun PaymentSummaryCard(
    state: LoanCalculatorState,
    onAmortizationClicked: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Payment Summary",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )

                Text(
                    text = "Amortization View",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF64748B),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onAmortizationClicked() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // Principal Amount Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0284C7)) // Blue dot
                    )
                    Text(
                        text = "Principal Amount",
                        fontSize = 14.sp,
                        color = Color(0xFF475569)
                    )
                }

                Text(
                    text = "$${String.format(Locale.US, "%,.0f", state.loanAmount)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )
            }

            // Total Interest Charges Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444)) // Coral/Red dot
                    )
                    Text(
                        text = "Total Interest Charges",
                        fontSize = 14.sp,
                        color = Color(0xFF475569)
                    )
                }

                Text(
                    text = "$${String.format(Locale.US, "%,.0f", state.totalInterest)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFDC2626) // Red text
                )
            }

            // Total of All Payments Container
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = CardSubtleBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total of All Payments",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF334155)
                    )

                    Text(
                        text = "$${String.format(Locale.US, "%,.0f", state.totalPayment)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandDark
                    )
                }
            }
        }
    }
}

// --- Mode Selector Tabs (Shared) ---
@Composable
fun CalculatorModeTabs(
    selectedType: CalculatorType,
    onTypeSelected: (CalculatorType) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF1F5F9)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // SIP Wealth Builder Tab
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onTypeSelected(CalculatorType.SIP_WEALTH_BUILDER) },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedType == CalculatorType.SIP_WEALTH_BUILDER) Color.White else Color.Transparent,
                shadowElevation = if (selectedType == CalculatorType.SIP_WEALTH_BUILDER) 1.dp else 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                        contentDescription = null,
                        tint = if (selectedType == CalculatorType.SIP_WEALTH_BUILDER) PrimaryBlue else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "SIP Wealth",
                        fontSize = 13.sp,
                        fontWeight = if (selectedType == CalculatorType.SIP_WEALTH_BUILDER) FontWeight.Bold else FontWeight.Medium,
                        color = if (selectedType == CalculatorType.SIP_WEALTH_BUILDER) PrimaryBlue else TextMuted
                    )
                }
            }

            // Loan EMI Planner Tab
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onTypeSelected(CalculatorType.LOAN_EMI_PLANNER) },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedType == CalculatorType.LOAN_EMI_PLANNER) Color.White else Color.Transparent,
                shadowElevation = if (selectedType == CalculatorType.LOAN_EMI_PLANNER) 1.dp else 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalance,
                        contentDescription = null,
                        tint = if (selectedType == CalculatorType.LOAN_EMI_PLANNER) PrimaryBlue else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Loan EMI",
                        fontSize = 13.sp,
                        fontWeight = if (selectedType == CalculatorType.LOAN_EMI_PLANNER) FontWeight.Bold else FontWeight.Medium,
                        color = if (selectedType == CalculatorType.LOAN_EMI_PLANNER) PrimaryBlue else TextMuted
                    )
                }
            }
        }
    }
}

// --- Amortization Breakdown Sheet ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AmortizationScheduleSheet(
    state: LoanCalculatorState,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Amortization Schedule",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BrandDark
            )

            // Monthly EMI Callout
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = CardSubtleBg
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Monthly EMI", fontSize = 12.sp, color = TextMuted)
                        Text(
                            text = "$${String.format(Locale.US, "%,.2f", state.monthlyEmi)} / mo",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Duration", fontSize = 12.sp, color = TextMuted)
                        Text(
                            text = "${state.totalMonths} Installments",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandDark
                        )
                    }
                }
            }

            Text(
                text = "Annual Breakdown",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BrandDark
            )

            // Table Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Year", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted, modifier = Modifier.width(40.dp))
                Text(text = "Principal", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                Text(text = "Interest", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                Text(text = "Balance", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
            }
            HorizontalDivider(color = Color(0xFFE2E8F0))

            // Compute year-by-year schedule
            val yearlySchedule = remember(state) {
                var balance = state.loanAmount
                val monthlyRate = state.monthlyRate
                val emi = state.monthlyEmi

                (1..state.tenureYears).map { year ->
                    var yearPrincipal = 0.0
                    var yearInterest = 0.0

                    repeat(12) {
                        val interest = balance * monthlyRate
                        val principal = (emi - interest).coerceAtMost(balance)
                        yearInterest += interest
                        yearPrincipal += principal
                        balance = (balance - principal).coerceAtLeast(0.0)
                    }

                    YearlyScheduleItem(
                        year = year,
                        principalPaid = yearPrincipal,
                        interestPaid = yearInterest,
                        remainingBalance = balance
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(yearlySchedule) { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Yr ${item.year}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = BrandDark, modifier = Modifier.width(40.dp))
                        Text(text = "$${String.format(Locale.US, "%,.0f", item.principalPaid)}", fontSize = 12.sp, color = BrandDark)
                        Text(text = "$${String.format(Locale.US, "%,.0f", item.interestPaid)}", fontSize = 12.sp, color = Color(0xFFDC2626))
                        Text(text = "$${String.format(Locale.US, "%,.0f", item.remainingBalance)}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = BrandDark)
                    }
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private data class YearlyScheduleItem(
    val year: Int,
    val principalPaid: Double,
    val interestPaid: Double,
    val remainingBalance: Double
)
