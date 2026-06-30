package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Expense
import com.example.data.IncomeSource

@Composable
fun MonthlyOverviewComponent(
    income: IncomeSource?,
    expenses: List<Expense>
) {
    val totalIncome = income?.totalIncome ?: 0.0
    val totalFixed = expenses.filter { it.isFixed }.sumOf { it.amount }
    val totalVariable = expenses.filter { !it.isFixed }.sumOf { it.amount }
    val totalSpent = totalFixed + totalVariable
    val remaining = totalIncome - totalSpent

    // 50/30/20 Targets
    val targetFixed = totalIncome * 0.50
    val targetVariable = totalIncome * 0.30
    val targetSavings = totalIncome * 0.20

    // Ratios
    val fixedRatio = if (totalIncome > 0) (totalFixed / targetFixed).toFloat() else 0f
    val variableRatio = if (totalIncome > 0) (totalVariable / targetVariable).toFloat() else 0f
    
    // Savings Ratio (Remaining balance out of 20% target)
    val savingsRatio = if (totalIncome > 0) (remaining / targetSavings).toFloat() else 0f

    // Current percentages
    val fixedPct = if (totalIncome > 0) (totalFixed / totalIncome) * 100 else 0.0
    val variablePct = if (totalIncome > 0) (totalVariable / totalIncome) * 100 else 0.0
    val savingsPct = if (totalIncome > 0) (remaining / totalIncome) * 100 else 0.0

    // State for interactive features
    var showPercentMode by remember { mutableStateOf(false) }
    var expandedBreakdown by remember { mutableStateOf(false) }

    // Dynamic rating evaluation
    val (statusLabel, statusColor, statusIcon) = when {
        totalIncome <= 0 -> Triple("No Income Stated", MaterialTheme.colorScheme.secondary, Icons.Default.HelpOutline)
        remaining < 0 -> Triple("Deficit (Overspent)", MaterialTheme.colorScheme.error, Icons.Default.Cancel)
        fixedPct <= 50.0 && variablePct <= 30.0 && savingsPct >= 20.0 -> Triple("Perfect Balance", Color(0xFF2E7D32), Icons.Default.CheckCircle)
        fixedPct <= 50.0 && variablePct <= 30.0 -> Triple("Healthy Balance", Color(0xFF2E7D32), Icons.Default.CheckCircle)
        fixedPct > 50.0 && variablePct > 30.0 -> Triple("Double Budget Breach", MaterialTheme.colorScheme.error, Icons.Default.Warning)
        fixedPct > 50.0 -> Triple("High Fixed Needs", MaterialTheme.colorScheme.tertiary, Icons.Default.Info)
        else -> Triple("High Discretionary Spending", MaterialTheme.colorScheme.tertiary, Icons.Default.Info)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(24.dp)
            )
            .testTag("monthly_overview_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DonutLarge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Monthly Overview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "50/30/20 Financial Fitness Rule",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Value/Percent Switch Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .clickable { showPercentMode = !showPercentMode }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (showPercentMode) Icons.Default.Percent else Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (showPercentMode) "Percentage" else "Amount (₹)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Health Status Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(statusColor.copy(alpha = 0.08f))
                    .border(1.dp, statusColor.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Status: $statusLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                    Text(
                        text = when {
                            totalIncome <= 0 -> "Set up household monthly income to enable standard rules check."
                            remaining < 0 -> "Your expenditures exceed your total income! Check where to cut back."
                            fixedPct <= 50.0 && variablePct <= 30.0 -> "Fabulous work! You are keeping needs & wants in line and saving well."
                            fixedPct > 50.0 && variablePct > 30.0 -> "Both needs and wants exceed recommendation limit bounds."
                            fixedPct > 50.0 -> "Your fixed costs are taking > 50% of your net income. Aim to reduce utilities or recurring bills."
                            else -> "Wants taking > 30% of your income. Consider limiting non-essentials this period."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Category Progress Bars Section
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                // 1. Needs 50%
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Fixed Needs (50% Target)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (showPercentMode) {
                                "${String.format("%.1f", fixedPct)}% of Income"
                            } else {
                                "₹${String.format("%,.0f", totalFixed)} of ₹${String.format("%,.0f", targetFixed)}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (fixedRatio > 1.0f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { fixedRatio.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = if (fixedRatio > 1.0f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Rent, Bills, School Fees, Loan EMIs",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        if (fixedRatio > 1.0f) {
                            Text(
                                text = "Overdraft by ₹${String.format("%,.0f", totalFixed - targetFixed)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (totalIncome > 0) {
                            Text(
                                text = "₹${String.format("%,.0f", targetFixed - totalFixed)} Left",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // 2. Wants 30%
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Variable Wants (30% Target)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (showPercentMode) {
                                "${String.format("%.1f", variablePct)}% of Income"
                            } else {
                                "₹${String.format("%,.0f", totalVariable)} of ₹${String.format("%,.0f", targetVariable)}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (variableRatio > 1.0f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { variableRatio.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = if (variableRatio > 1.0f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Dining, Travel, Movies, Shopping",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        if (variableRatio > 1.0f) {
                            Text(
                                text = "Overdraft by ₹${String.format("%,.0f", totalVariable - targetVariable)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        } else if (totalIncome > 0) {
                            Text(
                                text = "₹${String.format("%,.0f", targetVariable - totalVariable)} Left",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }

                // 3. Savings 20%
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF2E7D32), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Remaining Savings (20% Target)",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (showPercentMode) {
                                "${String.format("%.1f", savingsPct)}% of Income"
                            } else {
                                "₹${String.format("%,.0f", remaining.coerceAtLeast(0.0))} of ₹${String.format("%,.0f", targetSavings)}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (remaining < targetSavings) MaterialTheme.colorScheme.secondary else Color(0xFF2E7D32)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { savingsRatio.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = Color(0xFF2E7D32),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Unspent Balance, Investments, PPF",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        if (remaining >= targetSavings) {
                            Text(
                                text = "Target Met! 🏆",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Bold
                            )
                        } else if (totalIncome > 0) {
                            val deficit = targetSavings - remaining.coerceAtLeast(0.0)
                            Text(
                                text = "Gap: ₹${String.format("%,.0f", deficit)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))

            // Expandable breakdown drawer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedBreakdown = !expandedBreakdown }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (expandedBreakdown) "Hide 50/30/20 Rule Breakdown" else "View 50/30/20 Rule Breakdown",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (expandedBreakdown) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }

            AnimatedVisibility(
                visible = expandedBreakdown,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "What is the 50/30/20 Rule?",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "It is a popular and straightforward financial thumb rule for dividing monthly income into three distinct parts:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "1. Needs (50%): Indispensable monthly liabilities. Essential items including house rentals, electricity & water utilities, critical taxes, educational tuition fees, and insurance coverages.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "2. Wants (30%): Discretionary lifestyle expenditures. Non-essential expenses like movie cinema entries, dining out at restaurants, apparel wardrobe updates, vacations, and salon therapies.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "3. Savings (20%): Liquid buffers, investments, and long-term security pools. This includes PPF accounts, girls SSY funds, and emergency backup reserves.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
