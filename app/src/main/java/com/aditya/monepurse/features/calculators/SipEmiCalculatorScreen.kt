package com.aditya.monepurse.features.calculators

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aditya.monepurse.core.theme.AppBackground
import com.aditya.monepurse.core.theme.BorderSubtle
import com.aditya.monepurse.core.theme.BrandDark
import com.aditya.monepurse.core.theme.CardSubtleBg
import com.aditya.monepurse.core.theme.CardWhite
import com.aditya.monepurse.core.theme.PrimaryBlue
import com.aditya.monepurse.core.theme.SuccessGreen
import com.aditya.monepurse.core.theme.TextMuted
import java.util.Locale

@Composable
fun SipEmiCalculatorScreen(
    calculatorViewModel: CalculatorViewModel = viewModel()
) {
    val uiState by calculatorViewModel.uiState.collectAsState()

    // When the user toggles to Loan EMI, delegate to LoanEmiPlannerScreen
    if (uiState.selectedCalculator == CalculatorType.LOAN_EMI_PLANNER) {
        LoanEmiPlannerScreen(calculatorViewModel = calculatorViewModel)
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
        // 1. Top Mode Selector Tabs (SIP Wealth vs Loan EMI)
        CalculatorModeTabs(
            selectedType = uiState.selectedCalculator,
            onTypeSelected = { calculatorViewModel.onCalculatorTypeSelected(it) }
        )

        // 2. Sliders Input Card ("Compound Growth")
        CompoundGrowthCard(
            state = uiState.sipState,
            onMonthlyInvestmentChanged = { calculatorViewModel.onMonthlyInvestmentChanged(it) },
            onExpectedReturnChanged = { calculatorViewModel.onExpectedReturnChanged(it) },
            onTimeHorizonChanged = { calculatorViewModel.onTimeHorizonChanged(it) }
        )

        // 3. Results Donut Chart Card ("Total Maturity Value")
        TotalMaturityCard(state = uiState.sipState)

        // 4. "Set as Monthly Goal" Primary Action Button
        Button(
            onClick = { /* Set as Goal Action */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Set as Monthly Goal",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// --- 2. Sliders Input Card ---
@Composable
private fun CompoundGrowthCard(
    state: SipCalculatorState,
    onMonthlyInvestmentChanged: (Double) -> Unit,
    onExpectedReturnChanged: (Double) -> Unit,
    onTimeHorizonChanged: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Compound Growth",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )
                Text(
                    text = "Disciplined monthly accumulation",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            // Slider 1: Monthly Investment
            SliderItem(
                label = "Monthly Investment",
                prefix = "$",
                valueText = "${state.monthlyInvestment.toInt()}",
                unit = "/mo",
                currentValue = state.monthlyInvestment.toFloat(),
                valueRange = 50f..5000f,
                onValueChange = { onMonthlyInvestmentChanged(it.toDouble()) }
            )

            // Slider 2: Expected Return (CAGR)
            SliderItem(
                label = "Expected Return (CAGR)",
                valueText = String.format(Locale.US, "%.1f", state.expectedReturnRate),
                unit = "%",
                currentValue = state.expectedReturnRate.toFloat(),
                valueRange = 1f..30f,
                onValueChange = { onExpectedReturnChanged(it.toDouble()) }
            )

            // Slider 3: Time Horizon
            SliderItem(
                label = "Time Horizon",
                valueText = "${state.timeHorizonYears}",
                unit = "Yrs",
                currentValue = state.timeHorizonYears.toFloat(),
                valueRange = 1f..40f,
                onValueChange = { onTimeHorizonChanged(it.toInt()) }
            )
        }
    }
}

@Composable
private fun SliderItem(
    label: String,
    prefix: String = "",
    valueText: String,
    unit: String,
    currentValue: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // Top label & value badge row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMuted
            )

            // Rounded Value Container
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CardSubtleBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (prefix.isNotEmpty()) {
                        Text(
                            text = prefix,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryBlue
                        )
                    }
                    Text(
                        text = valueText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandDark
                    )
                    Text(
                        text = unit,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryBlue
                    )
                }
            }
        }

        // Custom Compact Slider
        Slider(
            value = currentValue,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = PrimaryBlue,
                activeTrackColor = Color(0xFFE2E8F0),
                inactiveTrackColor = Color(0xFFE2E8F0)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
        )
    }
}

// --- 3. Maturity Value & Donut Chart Card ---
@Composable
private fun TotalMaturityCard(state: SipCalculatorState) {
    val investedPct = state.investedPercentage
    val returnsPct = state.returnsPercentage

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header: Total Maturity Value
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "TOTAL MATURITY VALUE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "$${String.format(Locale.US, "%,.0f", state.totalMaturityValue)}",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )
            }

            // Dual-Color Donut Chart with Centered Metric
            Box(
                modifier = Modifier.size(170.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(160.dp)) {
                    val strokeWidth = 24.dp.toPx()
                    val investedSweep = 360f * investedPct
                    val returnsSweep = 360f * returnsPct

                    // Blue arc for Invested amount
                    drawArc(
                        color = Color(0xFF0369A1), // Deep Ocean Blue
                        startAngle = -90f,
                        sweepAngle = investedSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Green arc for Returns / Wealth gained
                    drawArc(
                        color = SuccessGreen,
                        startAngle = -90f + investedSweep,
                        sweepAngle = returnsSweep,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                // Center Text: Expected Wealth
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Expected Wealth",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                    Text(
                        text = "$${String.format(Locale.US, "%.1fk", state.totalMaturityValue / 1000.0)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandDark
                    )
                }
            }

            HorizontalDivider(color = BorderSubtle.copy(alpha = 0.5f))

            // Bottom Legend & Breakdown Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Invested Breakdown
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0369A1))
                    )
                    Column {
                        Text(text = "Invested", fontSize = 10.sp, color = TextMuted)
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "$${String.format(Locale.US, "%,.0f", state.totalInvested)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandDark
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f%%", investedPct * 100f),
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }
                    }
                }

                // Estimated Returns Breakdown
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Est. Returns", fontSize = 10.sp, color = TextMuted)
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "+$${String.format(Locale.US, "%,.0f", state.estimatedReturns)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f%%", returnsPct * 100f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SuccessGreen
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen)
                    )
                }
            }
        }
    }
}
