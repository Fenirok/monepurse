package com.aditya.monepurse.features.expense

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aditya.monepurse.core.theme.AppBackground
import com.aditya.monepurse.core.theme.BorderSubtle
import com.aditya.monepurse.core.theme.BrandDark
import com.aditya.monepurse.core.theme.CardSubtleBg
import com.aditya.monepurse.core.theme.CardWhite
import com.aditya.monepurse.core.theme.PrimaryBlue
import com.aditya.monepurse.core.theme.TextMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import magicglyphs.EditGlyph
import magicglyphs.MicGlyph
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseTrackerScreen(
    expenseViewModel: ExpenseViewModel = viewModel()
) {
    val uiState by expenseViewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    var showAddTransactionSheet by remember { mutableStateOf(false) }
    var showWritePromptDialog by remember { mutableStateOf(false) }
    var showVoiceAiDialog by remember { mutableStateOf(false) }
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
            // Search Bar
            ExpenseSearchBar(
                searchQuery = uiState.searchQuery,
                onSearchQueryChange = { expenseViewModel.onSearchQueryChanged(it) }
            )

            // Dynamic Budget Card
            BudgetCard(
                spent = uiState.totalSpent,
                totalBudget = uiState.monthlyBudget,
                progress = uiState.budgetProgress
            )

            // Filter transactions by search query
            val filteredTransactions = remember(uiState.transactions, uiState.searchQuery) {
                if (uiState.searchQuery.isBlank()) {
                    uiState.transactions
                } else {
                    uiState.transactions.filter {
                        it.title.contains(uiState.searchQuery, ignoreCase = true) ||
                                it.category.title.contains(uiState.searchQuery, ignoreCase = true) ||
                                it.paymentMethod.contains(uiState.searchQuery, ignoreCase = true)
                    }
                }
            }

            // Group transactions by dateGroup ("Today", "May 11", etc.)
            val groupedTransactions = remember(filteredTransactions) {
                filteredTransactions.groupBy { it.dateGroup }
            }

            // Display a card section for each date group
            groupedTransactions.forEach { (dateGroup, transactionsInGroup) ->
                TransactionGroupCard(
                    dateHeader = dateGroup,
                    totalForGroup = transactionsInGroup.sumOf { it.amount },
                    transactions = transactionsInGroup
                )
            }

            // Space so content isn't covered by the floating action button
            Spacer(modifier = Modifier.height(72.dp))
        }

        // Isolated Speed Dial FAB (own recomposition scope for 60/120fps animations)
        ExpenseSpeedDialFab(
            onVoiceAiClick = { showVoiceAiDialog = true },
            onWritePromptClick = { showWritePromptDialog = true },
            onManualEntryClick = { showAddTransactionSheet = true }
        )

        // Add Transaction Modal Bottom Sheet (Manual Entry)
        if (showAddTransactionSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddTransactionSheet = false },
                sheetState = sheetState,
                containerColor = CardWhite,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                AddTransactionBottomSheetContent(
                    onDismiss = { showAddTransactionSheet = false },
                    onSaveTransaction = { title, amount, category, paymentMethod ->
                        expenseViewModel.addTransaction(
                            title = title,
                            amount = amount,
                            category = category,
                            paymentMethod = paymentMethod
                        )
                    }
                )
            }
        }

        // Quick Write Prompt Dialog
        if (showWritePromptDialog) {
            WritePromptExpenseDialog(
                onDismiss = { showWritePromptDialog = false },
                onAddParsedExpense = { title, amount ->
                    expenseViewModel.addTransaction(
                        title = title,
                        amount = amount,
                        category = ExpenseCategory.SHOPPING,
                        paymentMethod = "Apple Card • Today"
                    )
                    showWritePromptDialog = false
                }
            )
        }

        // Voice AI Dialog
        if (showVoiceAiDialog) {
            VoiceAiExpenseDialog(
                onDismiss = { showVoiceAiDialog = false },
                onSwitchToPrompt = {
                    showVoiceAiDialog = false
                    showWritePromptDialog = true
                }
            )
        }
    }
}

@Composable
private fun ExpenseSpeedDialFab(
    onVoiceAiClick: () -> Unit,
    onWritePromptClick: () -> Unit,
    onManualEntryClick: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var micPlayTrigger by remember { mutableIntStateOf(0) }
    var editPlayTrigger by remember { mutableIntStateOf(0) }
    var isHandlingAction by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val menuProgressState = animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = if (isExpanded) {
            spring(
                dampingRatio = 0.78f,
                stiffness = 520f
            )
        } else {
            spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = 680f
            )
        },
        label = "fabMenuProgress"
    )

    val showSpeedDial by remember {
        derivedStateOf { isExpanded || menuProgressState.value > 0.005f }
    }

    LaunchedEffect(showSpeedDial) {
        if (!showSpeedDial) {
            micPlayTrigger = 0
            editPlayTrigger = 0
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Transparent outside-tap catcher when open (keeps background completely clear)
        if (isExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isExpanded = false
                    }
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (showSpeedDial) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SpeedDialOption(
                        indexFromBottom = 2,
                        progressProvider = { menuProgressState.value },
                        label = "Voice AI",
                        onClick = {
                            if (!isHandlingAction) {
                                isHandlingAction = true
                                micPlayTrigger++
                                scope.launch {
                                    try {
                                        delay(300.milliseconds)
                                        isExpanded = false
                                        onVoiceAiClick()
                                    } finally {
                                        isHandlingAction = false
                                    }
                                }
                            }
                        },
                        iconContent = {
                            MicGlyph(
                                size = 24.dp,
                                sound = true,
                                label = "Voice AI",
                                playTrigger = micPlayTrigger,
                                clickable = false,
                                tintColor = PrimaryBlue,
                                fillColor = PrimaryBlue.copy(alpha = 0.18f)
                            )
                        }
                    )

                    SpeedDialOption(
                        indexFromBottom = 1,
                        progressProvider = { menuProgressState.value },
                        label = "Write Prompt",
                        onClick = {
                            if (!isHandlingAction) {
                                isHandlingAction = true
                                editPlayTrigger++
                                scope.launch {
                                    try {
                                        delay(300.milliseconds)
                                        isExpanded = false
                                        onWritePromptClick()
                                    } finally {
                                        isHandlingAction = false
                                    }
                                }
                            }
                        },
                        iconContent = {
                            EditGlyph(
                                size = 24.dp,
                                sound = true,
                                label = "Write Prompt",
                                playTrigger = editPlayTrigger,
                                clickable = false,
                                tintColor = PrimaryBlue,
                                fillColor = PrimaryBlue.copy(alpha = 0.18f)
                            )
                        }
                    )

                    SpeedDialOption(
                        indexFromBottom = 0,
                        progressProvider = { menuProgressState.value },
                        label = "Manual Entry",
                        onClick = {
                            if (!isHandlingAction) {
                                isExpanded = false
                                onManualEntryClick()
                            }
                        },
                        iconContent = {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Manual Entry",
                                tint = PrimaryBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    )
                }
            }

            MainAnimatedFab(
                isExpanded = isExpanded,
                onClick = { isExpanded = !isExpanded }
            )
        }
    }
}

@Composable
private fun MainAnimatedFab(
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val fabInteractionSource = remember { MutableInteractionSource() }
    val isFabPressed by fabInteractionSource.collectIsPressedAsState()

    val fabScaleState = animateFloatAsState(
        targetValue = if (isFabPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fabScale"
    )

    val fabRotationState = animateFloatAsState(
        targetValue = if (isExpanded) 135f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = 550f
        ),
        label = "fabRotation"
    )

    val fabContainerColor by animateColorAsState(
        targetValue = if (isExpanded) Color(0xFF0A2540) else PrimaryBlue,
        animationSpec = tween(durationMillis = 200),
        label = "fabContainerColor"
    )

    FloatingActionButton(
        onClick = onClick,
        interactionSource = fabInteractionSource,
        modifier = Modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = fabScaleState.value
                scaleY = fabScaleState.value
            },
        shape = CircleShape,
        containerColor = fabContainerColor,
        contentColor = Color.White,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp
        )
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = if (isExpanded) "Close Actions" else "Add Expense",
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    rotationZ = fabRotationState.value
                }
        )
    }
}

@Composable
private fun SpeedDialOption(
    indexFromBottom: Int,
    progressProvider: () -> Float,
    label: String,
    onClick: () -> Unit,
    iconContent: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = CardWhite,
            border = BorderStroke(1.dp, BorderSubtle.copy(alpha = 0.7f)),
            shadowElevation = 0.dp,
            modifier = Modifier.graphicsLayer {
                val p = progressProvider()
                val delayFraction = indexFromBottom * 0.08f
                val itemProgress = ((p - delayFraction) / (1f - delayFraction)).coerceAtLeast(0f)
                val clampedAlpha = itemProgress.coerceIn(0f, 1f)
                val pillScale = 0.88f + 0.12f * itemProgress
                val slideY = (1f - itemProgress) * (24 + indexFromBottom * 14).dp.toPx()
                val slideX = (1f - itemProgress) * 14.dp.toPx()

                alpha = clampedAlpha
                scaleX = pillScale
                scaleY = pillScale
                translationX = slideX
                translationY = slideY
                shadowElevation = 3.dp.toPx() * clampedAlpha
                shape = CircleShape
            }
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = BrandDark,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
            )
        }

        // Centered directly above the 56.dp main FAB (scales around its own center)
        Box(
            modifier = Modifier.width(56.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                onClick = onClick,
                shape = CircleShape,
                color = CardWhite,
                border = BorderStroke(1.dp, BorderSubtle.copy(alpha = 0.7f)),
                shadowElevation = 0.dp,
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer {
                        val p = progressProvider()
                        val delayFraction = indexFromBottom * 0.08f
                        val itemProgress = ((p - delayFraction) / (1f - delayFraction)).coerceAtLeast(0f)
                        val clampedAlpha = itemProgress.coerceIn(0f, 1f)
                        val circleScale = 0.65f + 0.35f * itemProgress
                        val slideY = (1f - itemProgress) * (24 + indexFromBottom * 14).dp.toPx()

                        alpha = clampedAlpha
                        scaleX = circleScale
                        scaleY = circleScale
                        translationY = slideY
                        shadowElevation = 4.dp.toPx() * clampedAlpha
                        shape = CircleShape
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    iconContent()
                }
            }
        }
    }
}

@Composable
private fun WritePromptExpenseDialog(
    onDismiss: () -> Unit,
    onAddParsedExpense: (title: String, amount: Double) -> Unit
) {
    var promptText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = "Write Prompt",
                fontWeight = FontWeight.Bold,
                color = BrandDark
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Describe your expense naturally (e.g. \"Coffee 6.50\" or \"Uber $18\").",
                    fontSize = 13.sp,
                    color = TextMuted
                )
                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    placeholder = { Text("e.g. Blue Bottle Coffee 14.50") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amountMatch = Regex("\\d+(?:\\.\\d{1,2})?").find(promptText)
                    val parsedAmount = amountMatch?.value?.toDoubleOrNull()
                    if (parsedAmount != null && parsedAmount > 0.0) {
                        val cleanedTitle = promptText
                            .replace(amountMatch.value, "")
                            .replace("$", "")
                            .trim()
                            .ifBlank { "Quick Expense" }
                        onAddParsedExpense(cleanedTitle, parsedAmount)
                    }
                }
            ) {
                Text("Add Expense", fontWeight = FontWeight.Bold, color = PrimaryBlue)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
private fun VoiceAiExpenseDialog(
    onDismiss: () -> Unit,
    onSwitchToPrompt: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Mic,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "Voice AI",
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )
            }
        },
        text = {
            Text(
                text = "Voice expense logging is ready to hook into speech recognition. You can also type an expense right away with Write Prompt.",
                fontSize = 13.sp,
                color = TextMuted
            )
        },
        confirmButton = {
            TextButton(onClick = onSwitchToPrompt) {
                Text("Use Write Prompt", fontWeight = FontWeight.Bold, color = PrimaryBlue)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextMuted)
            }
        }
    )
}

@Composable
fun AddTransactionBottomSheetContent(
    onDismiss: () -> Unit,
    onSaveTransaction: (title: String, amount: Double, category: ExpenseCategory, paymentMethod: String) -> Unit = { _, _, _, _ -> }
) {
    var amountInput by remember { mutableStateOf("") }
    var payeeInput by remember { mutableStateOf("Trader Joe's Groceries") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.GROCERIES) }
    var paymentMethodInput by remember { mutableStateOf("Apple Card • Today") }

    var showEditPayeeDialog by remember { mutableStateOf(false) }
    var showCategoryDropdown by remember { mutableStateOf(false) }
    var showPaymentDropdown by remember { mutableStateOf(false) }

    val paymentOptions = listOf(
        "Apple Card • Today",
        "Cash • Today",
        "Debit Card • Today",
        "Bank Transfer • Today"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Header (Title + Subtitle + Close Button) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Add Transaction",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )
                Text(
                    text = "Log an expense or balance update",
                    fontSize = 13.sp,
                    color = TextMuted
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = BrandDark,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // --- 2. Interactive Amount Section ---
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Amount",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted,
                    modifier = Modifier.padding(end = 4.dp)
                )
                BasicTextField(
                    value = amountInput,
                    onValueChange = { input ->
                        // Allow only valid decimal numbers
                        if (input.isEmpty() || input.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            amountInput = input
                        }
                    },
                    textStyle = TextStyle(
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandDark
                    ),
                    cursorBrush = SolidColor(PrimaryBlue),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (amountInput.isEmpty()) {
                                Text(
                                    text = "0.00",
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMuted.copy(alpha = 0.35f)
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // --- 3. Selector Cards ---

        // Card 1: Payee & Description
        TransactionInputCard(
            leadingIcon = Icons.Outlined.EditNote,
            leadingIconTint = TextMuted,
            label = "Payee & Description",
            value = payeeInput,
            onClick = { showEditPayeeDialog = true }
        )

        // Card 2: Category
        Box(modifier = Modifier.fillMaxWidth()) {
            TransactionInputCard(
                leadingIcon = selectedCategory.icon,
                leadingIconTint = selectedCategory.tintColor,
                label = "Category",
                value = selectedCategory.title,
                trailingIcon = Icons.AutoMirrored.Filled.ArrowForwardIos,
                trailingIconSize = 12.dp,
                onClick = { showCategoryDropdown = true }
            )

            DropdownMenu(
                expanded = showCategoryDropdown,
                onDismissRequest = { showCategoryDropdown = false },
                modifier = Modifier.background(CardWhite)
            ) {
                ExpenseCategory.entries.forEach { cat ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(cat.bgColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = cat.icon,
                                        contentDescription = null,
                                        tint = cat.tintColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = cat.title,
                                    fontSize = 14.sp,
                                    fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Normal,
                                    color = BrandDark
                                )
                            }
                        },
                        onClick = {
                            selectedCategory = cat
                            showCategoryDropdown = false
                        }
                    )
                }
            }
        }

        // Card 3: Payment & Date
        Box(modifier = Modifier.fillMaxWidth()) {
            TransactionInputCard(
                leadingIcon = Icons.Outlined.CreditCard,
                leadingIconTint = PrimaryBlue,
                label = "Payment & Date",
                value = paymentMethodInput,
                trailingIcon = Icons.Outlined.CalendarToday,
                trailingIconSize = 18.dp,
                onClick = { showPaymentDropdown = true }
            )

            DropdownMenu(
                expanded = showPaymentDropdown,
                onDismissRequest = { showPaymentDropdown = false },
                modifier = Modifier.background(CardWhite)
            ) {
                paymentOptions.forEach { method ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = method,
                                fontSize = 14.sp,
                                fontWeight = if (paymentMethodInput == method) FontWeight.Bold else FontWeight.Normal,
                                color = BrandDark
                            )
                        },
                        onClick = {
                            paymentMethodInput = method
                            showPaymentDropdown = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // --- 4. Save Button ---
        Button(
            onClick = {
                val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
                if (parsedAmount > 0) {
                    onSaveTransaction(
                        payeeInput.ifBlank { "Expense" },
                        parsedAmount,
                        selectedCategory,
                        paymentMethodInput
                    )
                    onDismiss()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            Text(
                text = "Save Transaction",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }

    // Payee Edit Dialog
    if (showEditPayeeDialog) {
        var tempPayee by remember { mutableStateOf(payeeInput) }
        AlertDialog(
            onDismissRequest = { showEditPayeeDialog = false },
            title = { Text("Edit Payee & Description", fontWeight = FontWeight.Bold, color = BrandDark) },
            text = {
                OutlinedTextField(
                    value = tempPayee,
                    onValueChange = { tempPayee = it },
                    singleLine = true,
                    placeholder = { Text("e.g. Trader Joe's Groceries") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        payeeInput = tempPayee.trim()
                        showEditPayeeDialog = false
                    }
                ) {
                    Text("Done", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditPayeeDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }
}

// Reusable card for the input items
@Composable
private fun TransactionInputCard(
    leadingIcon: ImageVector,
    leadingIconTint: Color,
    label: String,
    value: String,
    trailingIcon: ImageVector? = null,
    trailingIconSize: androidx.compose.ui.unit.Dp = 16.dp,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSubtleBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = leadingIconTint,
                    modifier = Modifier.size(22.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                    Text(
                        text = value,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandDark,
                        modifier = Modifier.offset(y = (-5).dp)
                    )
                }
            }

            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(trailingIconSize)
                )
            }
        }
    }
}

@Composable
private fun ExpenseSearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onMicClick: () -> Unit = {}
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        placeholder = {
            Text(
                text = "Search or add expense...",
                color = TextMuted,
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "Search",
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            IconButton(onClick = onMicClick) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = "Voice Input",
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite,
            focusedBorderColor = PrimaryBlue,
            unfocusedBorderColor = BorderSubtle.copy(alpha = 0.8f),
            cursorColor = PrimaryBlue,
            focusedTextColor = BrandDark,
            unfocusedTextColor = BrandDark
        )
    )
}

@Composable
private fun BudgetCard(
    spent: Double,
    totalBudget: Double,
    progress: Float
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
            Text(
                text = "May Budget",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMuted,
                letterSpacing = 0.5.sp
            )

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$${String.format("%,.2f", spent)}",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandDark
                )
                Text(
                    text = "of $${String.format("%,.2f", totalBudget)}",
                    fontSize = 13.sp,
                    color = BrandDark,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = PrimaryBlue,
                trackColor = Color(0xFFE2E8F0),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun TransactionGroupCard(
    dateHeader: String,
    totalForGroup: Double,
    transactions: List<ExpenseTransactionItem>
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dateHeader,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMuted
            )
            Text(
                text = "-$${String.format("%,.2f", totalForGroup)}",
                fontSize = 11.sp,
                color = TextMuted
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column {
                transactions.forEachIndexed { index, item ->
                    TransactionRow(
                        icon = item.category.icon,
                        iconBgColor = item.category.bgColor,
                        iconTintColor = item.category.tintColor,
                        title = item.title,
                        subtitle = item.category.title,
                        amount = "-$${String.format("%,.2f", item.amount)}"
                    )
                    if (index < transactions.size - 1) {
                        HorizontalDivider(color = BorderSubtle.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionRow(
    icon: ImageVector,
    iconBgColor: Color = Color(0xFFF1F5F9),
    iconTintColor: Color = BrandDark,
    title: String,
    subtitle: String,
    amount: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTintColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandDark,
                    lineHeight = 16.sp
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextMuted,
                    lineHeight = 14.sp
                )
            }
        }

        Text(
            text = amount,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = BrandDark
        )
    }
}
