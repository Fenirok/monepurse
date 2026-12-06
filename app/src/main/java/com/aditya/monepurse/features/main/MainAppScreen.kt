package com.aditya.monepurse.features.main

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.aditya.monepurse.core.navigation.BottomNavTab
import com.aditya.monepurse.core.navigation.bottomNavTabs
import com.aditya.monepurse.features.aicoach.AiCoachScreen
import com.aditya.monepurse.features.calculators.SipEmiCalculatorScreen
import com.aditya.monepurse.features.dashboard.MainDashboardScreen
import com.aditya.monepurse.features.expense.ExpenseTrackerScreen
import com.aditya.monepurse.features.portfolio.ManualPortfolioScreen
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import magicglyphs.BriefcaseGlyph
import magicglyphs.ChatGlyph
import magicglyphs.ClipboardGlyph
import magicglyphs.ReceiptGlyph
import magicglyphs.SettingsGlyph
import magicglyphs.UserGlyph
import magicglyphs.WalletGlyph

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen(
    onProfileClick: () -> Unit = {},
    onSettingsClick : () -> Unit = {}
) {
    val bottomNavController = rememberNavController()
    val navBackStackEntry = bottomNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry.value?.destination

    val currentTab = bottomNavTabs.find { tab ->
        currentDestination?.hierarchy?.any {it.route == tab.route} == true
    } ?: BottomNavTab.Dashboard

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = currentTab.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                },
                actions = {
                    val scope = rememberCoroutineScope()
                    var settingsPlayTrigger by remember { mutableIntStateOf(0) }
                    var userPlayTrigger by remember { mutableIntStateOf(0) }
                    var isNavigating by remember { mutableStateOf(false) }

                    IconButton(
                        onClick = {
                            if (!isNavigating) {
                                isNavigating = true
                                settingsPlayTrigger++
                                scope.launch {
                                    try {
                                        delay(400.milliseconds)
                                        onSettingsClick()
                                    } finally {
                                        isNavigating = false
                                    }
                                }
                            }
                        }
                    ) {
                        SettingsGlyph(
                            size = 24.dp,
                            sound = true,
                            label = "Settings",
                            playTrigger = settingsPlayTrigger,
                            clickable = false,
                            tintColor = Color(0xFF0F172A)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (!isNavigating) {
                                isNavigating = true
                                userPlayTrigger++
                                scope.launch {
                                    try {
                                        delay(400.milliseconds)
                                        onProfileClick()
                                    } finally {
                                        isNavigating = false
                                    }
                                }
                            }
                        }
                    ) {
                        UserGlyph(
                            size = 24.dp,
                            sound = true,
                            label = "Profile",
                            playTrigger = userPlayTrigger,
                            clickable = false,
                            tintColor = Color(0xFF0F172A)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF8FAFC) // Matching background color
                )
            )
        },
        bottomBar = {
            SlidingBottomBar(
                currentTab = currentTab,
                onTabSelected = { tab ->
                    bottomNavController.navigate(tab.route) {
                        popUpTo(bottomNavController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = BottomNavTab.Dashboard.route,
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ){
            composable(BottomNavTab.Dashboard.route) {
                MainDashboardScreen()
            }
            composable(BottomNavTab.Expenses.route) {
                ExpenseTrackerScreen()
            }
            composable(BottomNavTab.AICoach.route) {
                AiCoachScreen(
                    onOpenProfileSettings = onProfileClick
                )
            }
            composable(BottomNavTab.Portfolio.route) {
                ManualPortfolioScreen()
            }
            composable(BottomNavTab.Calculators.route) {
                SipEmiCalculatorScreen()
            }
        }
    }
}

@Composable
fun DockNavItem(
    tab: BottomNavTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
){
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color(0xFF2563EB) else Color(0xFF94A3B8),
        animationSpec = tween (durationMillis = 220 ),
        label = "dockItemColor"
    )

    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.2f else 1.12f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dockIconScale"
    )

    var glyphPlayTrigger by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    glyphPlayTrigger++
                    onClick()
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Matches the sliding pill's top padding (10.dp) & height (30.dp)
        Box(
            modifier = Modifier
                .padding(top = 10.dp)
                .height(30.dp),
            contentAlignment = Alignment.Center
        ) {
            val glyphFillColor by animateColorAsState(
                targetValue = if (selected) Color(0xFF2563EB) else Color(0xFF0F172A),
                animationSpec = tween(durationMillis = 220),
                label = "dockGlyphFillColor"
            )
            when (tab) {
                BottomNavTab.Dashboard -> WalletGlyph(
                    size = 24.dp,
                    sound = true,
                    label = tab.title,
                    playTrigger = glyphPlayTrigger,
                    clickable = false,
                    tintColor = contentColor,
                    fillColor = glyphFillColor,
                    modifier = Modifier.scale(iconScale)
                )
                BottomNavTab.Expenses -> ReceiptGlyph(
                    size = 24.dp,
                    sound = true,
                    label = tab.title,
                    playTrigger = glyphPlayTrigger,
                    clickable = false,
                    tintColor = contentColor,
                    fillColor = glyphFillColor,
                    modifier = Modifier.scale(iconScale)
                )
                BottomNavTab.AICoach -> ChatGlyph(
                    size = 24.dp,
                    sound = true,
                    label = tab.title,
                    playTrigger = glyphPlayTrigger,
                    clickable = false,
                    tintColor = contentColor,
                    fillColor = glyphFillColor,
                    modifier = Modifier.scale(iconScale)
                )
                BottomNavTab.Portfolio -> BriefcaseGlyph(
                    size = 24.dp,
                    sound = true,
                    label = tab.title,
                    playTrigger = glyphPlayTrigger,
                    clickable = false,
                    tintColor = contentColor,
                    fillColor = glyphFillColor,
                    modifier = Modifier.scale(iconScale)
                )
                BottomNavTab.Calculators -> ClipboardGlyph(
                    size = 24.dp,
                    sound = true,
                    label = tab.title,
                    playTrigger = glyphPlayTrigger,
                    clickable = false,
                    tintColor = contentColor,
                    fillColor = glyphFillColor,
                    modifier = Modifier.scale(iconScale)
                )
            }
        }

        //Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = tab.title,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun SlidingBottomBar(
    currentTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit
) {
    val selectedIndex = bottomNavTabs.indexOf(currentTab).coerceAtLeast(0)

    // Track slide direction so the front edge leads and the back edge trails smoothly
    var previousIndex by remember { mutableIntStateOf(selectedIndex) }
    val movingRight = selectedIndex >= previousIndex
    SideEffect { previousIndex = selectedIndex }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE2E8F0))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(68.dp)
            ) {
                val tabWidth = maxWidth / bottomNavTabs.size
                //val basePillWidth = 56.dp
                val pillWidth = 56.dp
                val sideInset = (tabWidth - pillWidth) / 2

                /*
                // Animate both edges with different spring stiffness for a liquid glide
                val leftEdge by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = if (movingRight) 260f else 520f
                    ),
                    label = "pillLeftEdge"
                )

                val rightEdge by animateDpAsState(
                    targetValue = tabWidth * (selectedIndex + 1),
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = if (movingRight) 520f else 260f
                    ),
                    label = "pillRightEdge"
                )
                val pillWidth = ((rightEdge - leftEdge) - (tabWidth - basePillWidth))
                    .coerceAtLeast(basePillWidth)
                 */

                val indicatorOffset by animateDpAsState(
                    targetValue = tabWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "slidingPillOffset"
                )

                // LAYER 1 (Back): Single smooth sliding pill
                Box(
                    modifier = Modifier
                        .offset { IntOffset((indicatorOffset + sideInset).roundToPx(), 10.dp.roundToPx()) }
                        .width(pillWidth)
                        .height(30.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(Color(0xFFEBF2FE))
                )

                // LAYER 2 (Front): Tabs row
                Row(modifier = Modifier.fillMaxSize()) {
                    bottomNavTabs.forEach { tab ->
                        DockNavItem(
                            tab = tab,
                            selected = tab == currentTab,
                            onClick = { onTabSelected(tab) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}