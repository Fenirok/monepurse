package com.aditya.monepurse.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavTab(
    val route: String,
    val title: String,
    val icon: ImageVector
){
    data object Dashboard : BottomNavTab(
        route = "tab_dashboard",
        title = "Dashboard",
        icon = Icons.Filled.GridView
    )

    data object Expenses : BottomNavTab(
        route = "tab_expenses",
        title = "Expenses",
        icon = Icons.Filled.Receipt
    )

    data object AICoach : BottomNavTab(
        route = "ai_coach",
        title = "AI Coach",
        icon = Icons.Filled.AutoAwesome
    )

    data object Portfolio : BottomNavTab(
        route = "tab_portfolio",
        title = "Portfolio",
        icon = Icons.Filled.TrendingUp
    )

    data object Calculators : BottomNavTab(
        route = "tab_calculators",
        title = "Calculators",
        icon = Icons.Filled.Calculate
    )
}


val bottomNavTabs = listOf(
    BottomNavTab.Dashboard,
    BottomNavTab.Expenses,
    BottomNavTab.AICoach,
    BottomNavTab.Portfolio,
    BottomNavTab.Calculators
)