package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(viewModel: FinanceViewModel) {
    var activeTab by remember { mutableStateOf("dashboard") }

    val familyMembers by viewModel.familyMembers.collectAsStateWithLifecycle()
    val incomes by viewModel.incomes.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val savingsGoals by viewModel.savingsGoals.collectAsStateWithLifecycle()
    val selectedMonth by viewModel.selectedMonthYear.collectAsStateWithLifecycle()
    val currentIncome by viewModel.currentMonthIncome.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "H",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "HOUSEHOLD",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "The Millers",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                    MonthSelector(selectedMonth = selectedMonth, onMonthSelected = { viewModel.selectMonth(it) })
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(width = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                NavigationBarItem(
                    selected = activeTab == "dashboard",
                    onClick = { activeTab = "dashboard" },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.secondary,
                        unselectedTextColor = MaterialTheme.colorScheme.secondary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("tab_dashboard")
                )
                NavigationBarItem(
                    selected = activeTab == "ledger",
                    onClick = { activeTab = "ledger" },
                    icon = { Icon(Icons.Default.List, contentDescription = "Ledger") },
                    label = { Text("Budgets", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.secondary,
                        unselectedTextColor = MaterialTheme.colorScheme.secondary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("tab_ledger")
                )
                NavigationBarItem(
                    selected = activeTab == "schemes",
                    onClick = { activeTab = "schemes" },
                    icon = { Icon(Icons.Default.Shield, contentDescription = "Schemes") },
                    label = { Text("Schemes", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.secondary,
                        unselectedTextColor = MaterialTheme.colorScheme.secondary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("tab_schemes")
                )
                NavigationBarItem(
                    selected = activeTab == "advice",
                    onClick = { activeTab = "advice" },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Advice") },
                    label = { Text("AI Advice", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.secondary,
                        unselectedTextColor = MaterialTheme.colorScheme.secondary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("tab_advice")
                )
                NavigationBarItem(
                    selected = activeTab == "household",
                    onClick = { activeTab = "household" },
                    icon = { Icon(Icons.Default.People, contentDescription = "Family") },
                    label = { Text("Family", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.secondary,
                        unselectedTextColor = MaterialTheme.colorScheme.secondary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("tab_household")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (activeTab) {
                "dashboard" -> DashboardScreen(
                    familyMembers = familyMembers,
                    income = currentIncome,
                    expenses = expenses,
                    goals = savingsGoals,
                    onNavigateToLedger = { activeTab = "ledger" }
                )
                "ledger" -> LedgerScreen(
                    familyMembers = familyMembers,
                    income = currentIncome,
                    expenses = expenses,
                    onSaveIncome = { s, d, a, o -> viewModel.saveIncome(s, d, a, o) },
                    onAddExpense = { title, amt, isFixed, cat, memId ->
                        viewModel.addExpense(title, amt, isFixed, cat, memId)
                    },
                    onDeleteExpense = { viewModel.deleteExpense(it) }
                )
                "schemes" -> SchemesScreen(
                    familyMembers = familyMembers,
                    goals = savingsGoals,
                    onAddGoal = { title, type, target, current, rate, tenure, notes ->
                        viewModel.addSavingsGoal(title, type, target, current, rate, tenure, notes)
                    },
                    onDeleteGoal = { viewModel.deleteSavingsGoal(it) },
                    onUpdateGoal = { viewModel.updateSavingsGoal(it) }
                )
                "advice" -> AdviceScreen(
                    viewModel = viewModel
                )
                "household" -> HouseholdScreen(
                    familyMembers = familyMembers,
                    expenses = expenses,
                    income = currentIncome,
                    onAddMember = { name, age, relationship ->
                        viewModel.addFamilyMember(name, age, relationship)
                    },
                    onDeleteMember = { viewModel.deleteFamilyMember(it) }
                )
            }
        }
    }
}

@Composable
fun MonthSelector(selectedMonth: String, onMonthSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val months = listOf("2026-05", "2026-06", "2026-07")

    Box(modifier = Modifier.padding(end = 8.dp)) {
        Button(
            onClick = { expanded = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.testTag("month_selector_button")
        ) {
            Icon(Icons.Default.DateRange, contentDescription = "Calendar", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = selectedMonth, fontWeight = FontWeight.Bold)
            Icon(Icons.Default.ArrowDropDown, contentDescription = "Drop Down")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            months.forEach { m ->
                DropdownMenuItem(
                    text = { Text(m, fontWeight = FontWeight.Medium) },
                    onClick = {
                        onMonthSelected(m)
                        expanded = false
                    }
                )
            }
        }
    }
}

// ==========================================
// 1. DASHBOARD SCREEN
// ==========================================
@Composable
fun DashboardScreen(
    familyMembers: List<FamilyMember>,
    income: IncomeSource?,
    expenses: List<Expense>,
    goals: List<SavingsGoal>,
    onNavigateToLedger: () -> Unit
) {
    val totalIncome = income?.totalIncome ?: 0.0
    val totalFixed = expenses.filter { it.isFixed }.sumOf { it.amount }
    val totalVariable = expenses.filter { !it.isFixed }.sumOf { it.amount }
    val totalSpent = totalFixed + totalVariable
    val remaining = totalIncome - totalSpent

    // Alerts logic
    val isVariableOver30 = totalIncome > 0 && (totalVariable / totalIncome) > 0.30
    val isFixedOver50 = totalIncome > 0 && (totalFixed / totalIncome) > 0.50

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Brief
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(24.dp)
                    ),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Household Financial Health",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "Remaining Balance",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "₹${String.format("%,.2f", remaining)}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Remaining",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Net Monthly Income",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "₹${String.format("%,.0f", totalIncome)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Total Monthly Spent",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "₹${String.format("%,.0f", totalSpent)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // Variable Spending Overdraft Alert
        if (isVariableOver30) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = "Warning Alert",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Variable Budget Breach!",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Variable expenses have exceeded the recommended 30% rule! (Current: ${String.format("%.1f", if (totalIncome > 0) (totalVariable / totalIncome) * 100 else 0.0)}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // Fixed Needs Overdraft Alert
        if (isFixedOver50) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "Info Alert",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Needs Limit Exceeded",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Your Fixed Needs are taking ${String.format("%.1f", if (totalIncome > 0) (totalFixed / totalIncome) * 100 else 0.0)}% of your income. (Target: 50%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // 50/30/20 Rule Budget Progress Indicators
        item {
            MonthlyOverviewComponent(
                income = income,
                expenses = expenses
            )
        }

        // Emergency Fund Progress Card
        val emGoal = goals.find { it.type == "Emergency Fund" }
        if (emGoal != null) {
            item {
                Text(text = "Emergency Fund Protection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(24.dp)
                        ),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(emGoal.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text("6 Months Monthly Net Salary Coverage Target", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                            }
                            Text(
                                text = "${String.format("%.1f", (emGoal.currentAmount / emGoal.targetAmount) * 100)}%",
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { (emGoal.currentAmount / emGoal.targetAmount).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Current: ₹${String.format("%,.0f", emGoal.currentAmount)}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Text("Target: ₹${String.format("%,.0f", emGoal.targetAmount)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        // Recent Activity Card
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Recent Transactions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "See All",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.clickable { onNavigateToLedger() }
                )
            }
        }

        val displayExpenses = expenses.take(3)
        if (displayExpenses.isEmpty()) {
            item {
                Text(
                    text = "No expenses recorded. Use Budgets tab to add your expenses.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            items(displayExpenses) { exp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (exp.isFixed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (exp.isFixed) Icons.Default.HomeWork else Icons.Default.ShoppingBag,
                                    contentDescription = null,
                                    tint = if (exp.isFixed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(exp.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "${exp.category} • ${if (exp.isFixed) "Fixed" else "Variable"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "₹${String.format("%,.0f", exp.amount)}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (exp.isFixed) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BudgetProgressBar(
    title: String,
    spentText: String,
    ratio: Float,
    color: Color,
    isTargetMin: Boolean = false
) {
    val displayRatio = ratio.coerceIn(0f, 1f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            Text(
                text = spentText,
                style = MaterialTheme.typography.bodySmall,
                color = if (ratio > 1.0f && !isTargetMin) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { displayRatio },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        if (ratio > 1.0f && !isTargetMin) {
            Text(
                text = "⚠️ Limit exceeded by ${String.format("%.0f", (ratio - 1f) * 100)}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

// ==========================================
// 2. LEDGER SCREEN (BUDGETS & TRANSACTIONS)
// ==========================================
@Composable
fun LedgerScreen(
    familyMembers: List<FamilyMember>,
    income: IncomeSource?,
    expenses: List<Expense>,
    onSaveIncome: (Double, Double, Double, Double) -> Unit,
    onAddExpense: (String, Double, Boolean, String, Int) -> Unit,
    onDeleteExpense: (Expense) -> Unit
) {
    var showIncomeDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }

    val fixedCategories = listOf(
        "Rent/EMI", "Electricity/Water/Gas", "Vehicle EMI", "Groceries/Basic Food",
        "School Fees/Tutoring", "Insurance Premiums", "Taxes", "Loan Repayments"
    )
    val variableCategories = listOf(
        "Mobile/Internet/Subscriptions", "Petrol/Diesel", "Dining out/Food Delivery",
        "Cinema/Entertainment", "Salon/Gym", "Clothes", "Vacations", "Other"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Income overview
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Net Household Income",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        IconButton(
                            onClick = { showIncomeDialog = true },
                            modifier = Modifier.testTag("edit_income_button")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Income", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "₹${String.format("%,.2f", income?.totalIncome ?: 0.0)}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Net Monthly Salary", style = MaterialTheme.typography.labelSmall)
                            Text("₹${String.format("%,.0f", income?.netSalary ?: 0.0)}", fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Dividends/Interest", style = MaterialTheme.typography.labelSmall)
                            Text("₹${String.format("%,.0f", income?.dividends ?: 0.0)}", fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Agricultural", style = MaterialTheme.typography.labelSmall)
                            Text("₹${String.format("%,.0f", income?.agricultural ?: 0.0)}", fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Other", style = MaterialTheme.typography.labelSmall)
                            Text("₹${String.format("%,.0f", income?.other ?: 0.0)}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Actions row
        item {
            Button(
                onClick = { showExpenseDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("add_expense_fab"),
                shape = RoundedCornerShape(25.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Daily Expense Record", fontWeight = FontWeight.Bold)
            }
        }

        // Transactions heading
        item {
            Text(
                text = "Transaction Ledger (${expenses.size} Items)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (expenses.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Payments,
                            contentDescription = "No Expenses",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Ledger is empty",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Click the button above to log your family expenses.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(expenses) { exp ->
                val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
                val memberName = familyMembers.find { it.id == exp.memberId }?.name ?: "Household"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (exp.isFixed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (exp.isFixed) Icons.Default.Receipt else Icons.Default.ShoppingBag,
                                    contentDescription = null,
                                    tint = if (exp.isFixed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(exp.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "For $memberName • ${exp.category} • ${if (exp.isFixed) "Fixed" else "Variable"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatter.format(Date(exp.timestamp)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "₹${String.format("%,.0f", exp.amount)}",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (exp.isFixed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { onDeleteExpense(exp) },
                                modifier = Modifier.testTag("delete_expense_${exp.id}")
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOGS ---
    if (showIncomeDialog) {
        var salaryStr by remember { mutableStateOf(income?.netSalary?.toString() ?: "") }
        var divStr by remember { mutableStateOf(income?.dividends?.toString() ?: "") }
        var agriStr by remember { mutableStateOf(income?.agricultural?.toString() ?: "") }
        var otherStr by remember { mutableStateOf(income?.other?.toString() ?: "") }

        Dialog(onDismissRequest = { showIncomeDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Modify Household Income", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    
                    OutlinedTextField(
                        value = salaryStr,
                        onValueChange = { salaryStr = it },
                        label = { Text("Net Monthly Salary (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("income_salary_input")
                    )

                    OutlinedTextField(
                        value = divStr,
                        onValueChange = { divStr = it },
                        label = { Text("Dividends / Interest Income (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("income_div_input")
                    )

                    OutlinedTextField(
                        value = agriStr,
                        onValueChange = { agriStr = it },
                        label = { Text("Agricultural Income (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("income_agri_input")
                    )

                    OutlinedTextField(
                        value = otherStr,
                        onValueChange = { otherStr = it },
                        label = { Text("Other Sources (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("income_other_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showIncomeDialog = false }) { Text("Cancel") }
                        Button(
                            onClick = {
                                onSaveIncome(
                                    salaryStr.toDoubleOrNull() ?: 0.0,
                                    divStr.toDoubleOrNull() ?: 0.0,
                                    agriStr.toDoubleOrNull() ?: 0.0,
                                    otherStr.toDoubleOrNull() ?: 0.0
                                )
                                showIncomeDialog = false
                            },
                            modifier = Modifier.testTag("save_income_submit")
                        ) { Text("Save Income") }
                    }
                }
            }
        }
    }

    if (showExpenseDialog) {
        var title by remember { mutableStateOf("") }
        var amountStr by remember { mutableStateOf("") }
        var isFixed by remember { mutableStateOf(true) }
        var category by remember { mutableStateOf(fixedCategories[0]) }
        var selectedMemberId by remember { mutableStateOf(familyMembers.firstOrNull()?.id ?: 0) }

        var categoryExpanded by remember { mutableStateOf(false) }
        var memberExpanded by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showExpenseDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Add Daily Expense Record", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Expense Title / Merchant") },
                        modifier = Modifier.fillMaxWidth().testTag("expense_title_input")
                    )

                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                    )

                    // Fixed vs Variable Toggle
                    Text("Expense Type", style = MaterialTheme.typography.labelSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = isFixed,
                            onClick = {
                                isFixed = true
                                category = fixedCategories[0]
                            },
                            label = { Text("Fixed Needs") },
                            modifier = Modifier.weight(1f).testTag("chip_fixed")
                        )
                        FilterChip(
                            selected = !isFixed,
                            onClick = {
                                isFixed = false
                                category = variableCategories[0]
                            },
                            label = { Text("Variable Wants") },
                            modifier = Modifier.weight(1f).testTag("chip_variable")
                        )
                    }

                    // Predefined Categories Selector
                    Box {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Expand") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { categoryExpanded = true }
                        )
                        DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                            val activeCats = if (isFixed) fixedCategories else variableCategories
                            activeCats.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        category = cat
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Household Family Member Selector
                    Box {
                        val memberLabel = familyMembers.find { it.id == selectedMemberId }?.name ?: "All Household"
                        OutlinedTextField(
                            value = memberLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Who spent this?") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Expand") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { memberExpanded = true }
                        )
                        DropdownMenu(expanded = memberExpanded, onDismissRequest = { memberExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("General Household") },
                                onClick = {
                                    selectedMemberId = 0
                                    memberExpanded = false
                                }
                            )
                            familyMembers.forEach { mem ->
                                DropdownMenuItem(
                                    text = { Text("${mem.name} (${mem.relationship})") },
                                    onClick = {
                                        selectedMemberId = mem.id
                                        memberExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showExpenseDialog = false }) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (title.isNotEmpty() && amountStr.toDoubleOrNull() != null) {
                                    onAddExpense(
                                        title,
                                        amountStr.toDoubleOrNull() ?: 0.0,
                                        isFixed,
                                        category,
                                        selectedMemberId
                                    )
                                    showExpenseDialog = false
                                }
                            },
                            modifier = Modifier.testTag("expense_submit_button")
                        ) { Text("Add Expense") }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. SAVINGS SCHEMES SCREEN
// ==========================================
@Composable
fun SchemesScreen(
    familyMembers: List<FamilyMember>,
    goals: List<SavingsGoal>,
    onAddGoal: (String, String, Double, Double, Double, Int, String) -> Unit,
    onDeleteGoal: (SavingsGoal) -> Unit,
    onUpdateGoal: (SavingsGoal) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedGoalForCalculator by remember { mutableStateOf<SavingsGoal?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Secure Savings & Government Schemes",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Establish and track secure assets matching Indian middle-class preferences.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.fillMaxWidth().testTag("add_savings_goal_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Goal")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Secure Saving / Investment Goal", fontWeight = FontWeight.Bold)
            }
        }

        if (goals.isEmpty()) {
            item {
                Text(
                    "No savings goals active yet. Build secure capital with PPF or SSY!",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            items(goals) { goal ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(goal.type, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${goal.interestRate}% Interest",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    goal.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                if (goal.notes.isNotEmpty()) {
                                    Text(goal.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = { onDeleteGoal(goal) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Goal", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Progress bar
                        val progress = (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Saved: ₹${String.format("%,.0f", goal.currentAmount)} / Target: ₹${String.format("%,.0f", goal.targetAmount)}", style = MaterialTheme.typography.bodySmall)
                                Text("Tenure: ${goal.tenureYears} Years", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { selectedGoalForCalculator = goal },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Calculate, contentDescription = "Calculate", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Simulate", style = MaterialTheme.typography.labelMedium)
                                }
                                
                                Button(
                                    onClick = {
                                        // Quick add fund
                                        val nextAmt = goal.currentAmount + 500.0
                                        onUpdateGoal(goal.copy(currentAmount = nextAmt.coerceAtMost(goal.targetAmount)))
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("+₹500", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- CALCULATOR BOTTOM SHEET OR DIALOG ---
    if (selectedGoalForCalculator != null) {
        val goal = selectedGoalForCalculator!!
        val p = goal.currentAmount
        val r = goal.interestRate / 100.0
        val t = goal.tenureYears.toDouble()

        // 1. Compound Interest Formula (yearly compounding)
        val finalCompound = p * Math.pow(1 + r, t)
        val interestEarned = finalCompound - p

        // 2. RD Monthly Compound Formula
        // M = P * ((1 + r/n)^(nt) - 1) / (1 - (1 + r/n)^(-1)) ... let's use standard clean simulation
        val monthlyDeposit = if (goal.type == "RD") 1000.0 else 0.0
        val totalInvestedRD = monthlyDeposit * 12 * t
        var finalRDValue = 0.0
        if (goal.type == "RD") {
            val n = 4.0 // quarterly compounding is post office standard
            val i = r / n
            for (month in 1..(12 * t).toInt()) {
                finalRDValue += monthlyDeposit * Math.pow(1 + i, (n * ( (12 * t - month + 1) / 12.0 )))
            }
        }

        Dialog(onDismissRequest = { selectedGoalForCalculator = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "${goal.title} Yield Calculator",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        "See how secure compounding grows your money safely with government-backed rates.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Divider()

                    if (goal.type == "RD") {
                        Text("💡 Assuming Monthly Deposit of: **₹1,000**", fontWeight = FontWeight.Bold)
                        Text("Total Principal Invested over ${goal.tenureYears} yrs: **₹${String.format("%,.0f", totalInvestedRD)}**")
                        Text("Estimated Maturity Value (6.7% compounded): **₹${String.format("%,.0f", finalRDValue)}**")
                        Text("Wealth Created (Interest Earned): **₹${String.format("%,.0f", finalRDValue - totalInvestedRD)}**")
                    } else {
                        Text("Active Capital Base: **₹${String.format("%,.0f", p)}**", fontWeight = FontWeight.Bold)
                        Text("Rate of Compound Interest: **${goal.interestRate}%**")
                        Text("Lock-in Period / Tenure: **${goal.tenureYears} Years**")
                        Text("Expected final balance: **₹${String.format("%,.0f", finalCompound)}**")
                        Text("Tax-Free Yield Earned: **₹${String.format("%,.0f", interestEarned)}**")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { selectedGoalForCalculator = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Got it")
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var schemeType by remember { mutableStateOf("PPF") }
        var targetStr by remember { mutableStateOf("150000") }
        var currentStr by remember { mutableStateOf("0") }
        var notes by remember { mutableStateOf("") }

        val schemeTypes = listOf("PPF", "Sukanya Suvidha", "RD", "Emergency Fund", "Other")
        var typeExpanded by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Activate Secure Scheme / Goal", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Goal Title (e.g. PPF Account Rajesh)") },
                        modifier = Modifier.fillMaxWidth().testTag("goal_title_input")
                    )

                    // Scheme Type Dropdown
                    Box {
                        OutlinedTextField(
                            value = schemeType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Scheme / Account Type") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Expand") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { typeExpanded = true }
                        )
                        DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                            schemeTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        schemeType = type
                                        typeExpanded = false
                                        // Set recommended rates/tenure automatically based on prompt specs!
                                        when (type) {
                                            "PPF" -> {
                                                notes = "Public Provident Fund (7.1% tax-free interest, 15-year maturity)"
                                            }
                                            "Sukanya Suvidha" -> {
                                                notes = "SSY tax-free scheme for girl child under 10 (8.2% high yield interest)"
                                            }
                                            "RD" -> {
                                                notes = "Recurring Deposit Scheme (6.7% secure interest)"
                                            }
                                            "Emergency Fund" -> {
                                                notes = "Emergency buffer equivalent to 3-6 months net salaries"
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = targetStr,
                        onValueChange = { targetStr = it },
                        label = { Text("Target Goal Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("goal_target_input")
                    )

                    OutlinedTextField(
                        value = currentStr,
                        onValueChange = { currentStr = it },
                        label = { Text("Initial Current Amount (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("goal_current_input")
                    )

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notes / Benefits Description") },
                        modifier = Modifier.fillMaxWidth().testTag("goal_notes_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (title.isNotEmpty()) {
                                    val rate = when (schemeType) {
                                        "PPF" -> 7.1
                                        "Sukanya Suvidha" -> 8.2
                                        "RD" -> 6.7
                                        else -> 4.0
                                    }
                                    val tenure = when (schemeType) {
                                        "PPF" -> 15
                                        "Sukanya Suvidha" -> 15
                                        "RD" -> 5
                                        else -> 1
                                    }
                                    onAddGoal(
                                        title,
                                        schemeType,
                                        targetStr.toDoubleOrNull() ?: 100000.0,
                                        currentStr.toDoubleOrNull() ?: 0.0,
                                        rate,
                                        tenure,
                                        notes
                                    )
                                    showAddDialog = false
                                }
                            },
                            modifier = Modifier.testTag("goal_submit_button")
                        ) { Text("Create Goal") }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. AI PERSONALIZED ADVICE SCREEN
// ==========================================
@Composable
fun AdviceScreen(viewModel: FinanceViewModel) {
    val adviceState by viewModel.adviceUiState.collectAsStateWithLifecycle()
    val currentMonth by viewModel.selectedMonthYear.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Personalized Financial Advice",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Analyze current family income, expenses, and asset targets using direct reasoning.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(
            onClick = { viewModel.fetchSavingAdvice() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("fetch_advice_button"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Generate Saving Strategy Report", fontWeight = FontWeight.Bold)
        }

        Divider()

        when (val state = adviceState) {
            is AdviceUiState.Idle -> {
                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                            Icon(
                                Icons.Default.Lightbulb,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Advice Engine Standby",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Click the button above. The engine parses the 50/30/20 rule, emergency indices, family members' ages, and government-backed schemes to draft your strategic advice.",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
            is AdviceUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Drafting custom financial brief...", fontWeight = FontWeight.Bold)
                    }
                }
            }
            is AdviceUiState.Success -> {
                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    LazyColumn(modifier = Modifier.padding(16.dp)) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Your Monthly Strategy Brief",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                val clipboardManager = LocalClipboardManager.current
                                val context = LocalContext.current
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(state.advice))
                                        Toast.makeText(context, "Strategy brief copied to clipboard!", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy text")
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            // Format markdown-like text beautifully inside Compose
                            val formattedParts = state.advice.split("\n")
                            formattedParts.forEach { part ->
                                when {
                                    part.startsWith("### ") -> {
                                        Text(
                                            text = part.substring(4),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                    part.startsWith("#### ") -> {
                                        Text(
                                            text = part.substring(5),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        )
                                    }
                                    part.startsWith("- ") || part.startsWith("* ") -> {
                                        Row(modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)) {
                                            Text("• ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                            Text(
                                                text = part.substring(2).replace("**", ""),
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                    else -> {
                                        if (part.trim().isNotEmpty()) {
                                            Text(
                                                text = part.replace("**", ""),
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.padding(bottom = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            is AdviceUiState.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                            Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Execution Interrupted", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                            Text(state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. HOUSEHOLD MANAGEMENT & REPORTS SCREEN
// ==========================================
@Composable
fun HouseholdScreen(
    familyMembers: List<FamilyMember>,
    expenses: List<Expense>,
    income: IncomeSource?,
    onAddMember: (String, Int, String) -> Unit,
    onDeleteMember: (FamilyMember) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showTaxDialog by remember { mutableStateOf(false) }
    var showSchemaDialog by remember { mutableStateOf(false) }

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Collaborative Family Hub", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Track household expenses together and view age-based asset distributions.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Action Buttons Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.weight(1f).testTag("add_member_button")
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Member")
                }
                Button(
                    onClick = { showTaxDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.weight(1f).testTag("tax_report_button")
                ) {
                    Icon(Icons.Default.Summarize, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reports & Export")
                }
            }
        }

        item {
            Button(
                onClick = { showSchemaDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                modifier = Modifier.fillMaxWidth().testTag("schema_btn")
            ) {
                Icon(Icons.Default.Storage, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Show Storage JSON Schema")
            }
        }

        item {
            Text("Family Profile & Asset Advisory", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        if (familyMembers.isEmpty()) {
            item {
                Text("No family members registered yet.", style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            items(familyMembers) { member ->
                val age = member.age
                val (riskyPct, fixedPct) = when {
                    age < 40 -> 70 to 30
                    age in 40..60 -> 50 to 50
                    else -> 30 to 70
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(member.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text("Age: $age • Relation: ${member.relationship}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = { onDeleteMember(member) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove family member", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Age based asset advisory visualization
                        Text("Age-Based Investment Advisory Recommendation:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Growth Asset (Risky)", style = MaterialTheme.typography.labelSmall)
                                Text("$riskyPct%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                LinearProgressIndicator(
                                    progress = { riskyPct / 100f },
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                                )
                                Text("Shares / Equity Mutual Funds", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Stability Asset (Fixed)", style = MaterialTheme.typography.labelSmall)
                                Text("$fixedPct%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.secondary)
                                LinearProgressIndicator(
                                    progress = { fixedPct / 100f },
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
                                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                                )
                                Text("PPF / RD / Government Bonds", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOGS ---
    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var ageStr by remember { mutableStateOf("") }
        var relationship by remember { mutableStateOf("Self") }

        val relations = listOf("Self", "Spouse", "Daughter", "Son", "Parent", "Other")
        var relationExpanded by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Add Household Family Member", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth().testTag("member_name_input")
                    )

                    OutlinedTextField(
                        value = ageStr,
                        onValueChange = { ageStr = it },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("member_age_input")
                    )

                    // Relationship Dropdown
                    Box {
                        OutlinedTextField(
                            value = relationship,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Relationship Type") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, "Expand") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { relationExpanded = true }
                        )
                        DropdownMenu(expanded = relationExpanded, onDismissRequest = { relationExpanded = false }) {
                            relations.forEach { rel ->
                                DropdownMenuItem(
                                    text = { Text(rel) },
                                    onClick = {
                                        relationship = rel
                                        relationExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
                        Button(
                            onClick = {
                                if (name.isNotEmpty() && ageStr.toIntOrNull() != null) {
                                    onAddMember(name, ageStr.toIntOrNull() ?: 30, relationship)
                                    showAddDialog = false
                                }
                            },
                            modifier = Modifier.testTag("member_submit_button")
                        ) { Text("Register Member") }
                    }
                }
            }
        }
    }

    if (showTaxDialog) {
        ExportReportDialog(
            familyMembers = familyMembers,
            expenses = expenses,
            income = income,
            onDismiss = { showTaxDialog = false }
        )
    }

    if (showSchemaDialog) {
        val jsonSchema = """
        {
          "${"$"}schema": "http://json-schema.org/draft-07/schema#",
          "title": "MiddleClassFamilyBudget",
          "type": "object",
          "properties": {
            "familyMembers": {
              "type": "array",
              "items": {
                "type": "object",
                "properties": {
                  "id": { "type": "integer" },
                  "name": { "type": "string" },
                  "age": { "type": "integer" },
                  "relationship": { "type": "string", "enum": ["Self", "Spouse", "Daughter", "Son", "Parent", "Other"] }
                },
                "required": ["id", "name", "age", "relationship"]
              }
            },
            "incomeSources": {
              "type": "array",
              "items": {
                "type": "object",
                "properties": {
                  "id": { "type": "integer" },
                  "memberId": { "type": "integer" },
                  "netSalary": { "type": "number" },
                  "dividends": { "type": "number" },
                  "agricultural": { "type": "number" },
                  "other": { "type": "number" },
                  "monthYear": { "type": "string", "pattern": "^[0-9]{4}-[0-9]{2}$" }
                },
                "required": ["id", "memberId", "netSalary", "monthYear"]
              }
            },
            "expenses": {
              "type": "array",
              "items": {
                "type": "object",
                "properties": {
                  "id": { "type": "integer" },
                  "memberId": { "type": "integer" },
                  "title": { "type": "string" },
                  "amount": { "type": "number" },
                  "isFixed": { "type": "boolean" },
                  "category": { "type": "string" },
                  "timestamp": { "type": "integer" }
                },
                "required": ["id", "memberId", "title", "amount", "isFixed", "category", "timestamp"]
              }
            }
          }
        }
        """.trimIndent()

        Dialog(onDismissRequest = { showSchemaDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Finance Storage JSON Schema", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text("Exposes the strict data storage schema utilized by our PostgreSQL and local SQLite databases.", style = MaterialTheme.typography.bodySmall)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    ) {
                        LazyColumn(modifier = Modifier.padding(8.dp)) {
                            item {
                                Text(
                                    text = jsonSchema,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(jsonSchema))
                                Toast.makeText(context, "JSON Schema copied!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f).testTag("copy_schema_btn")
                        ) {
                            Text("Copy Schema")
                        }
                        Button(
                            onClick = { showSchemaDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Close")
                        }
                    }
                }
            }
        }
    }
}
