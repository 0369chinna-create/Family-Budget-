package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Expense
import com.example.data.FamilyMember
import com.example.data.IncomeSource
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportReportDialog(
    familyMembers: List<FamilyMember>,
    expenses: List<Expense>,
    income: IncomeSource?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    // Dialog state variables
    var selectedMemberId by remember { mutableStateOf(-1) } // -1 means "All Members"
    var selectedCategory by remember { mutableStateOf("All Categories") }
    var selectedDateRange by remember { mutableStateOf("All Time") } // "All Time", "This Month", "Last 30 Days", "Last 3 Months", "Custom Year"
    var onlyTaxDeductible by remember { mutableStateOf(false) }
    var selectedFormatTab by remember { mutableStateOf(0) } // 0 = CSV, 1 = Excel, 2 = PDF

    // Expand state for dropdowns
    var memberExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var dateRangeExpanded by remember { mutableStateOf(false) }

    val categories = listOf(
        "All Categories",
        "Rent/EMI", "Electricity/Water/Gas", "Vehicle EMI", "Groceries/Basic Food",
        "School Fees/Tutoring", "Insurance Premiums", "Taxes", "Loan Repayments",
        "Mobile/Internet/Subscriptions", "Petrol/Diesel", "Dining out/Food Delivery",
        "Cinema/Entertainment", "Salon/Gym", "Clothes", "Vacations", "Other"
    )

    val dateRanges = listOf("All Time", "This Month", "Last 30 Days", "Last 3 Months", "This Fiscal Year")

    val memberNameMap = remember(familyMembers) {
        val map = mutableMapOf<Int, String>()
        map[-1] = "All Household Members"
        familyMembers.forEach { map[it.id] = "${it.name} (${it.relationship})" }
        map
    }

    // Filter transactions based on filters
    val filteredExpenses = remember(expenses, selectedMemberId, selectedCategory, selectedDateRange, onlyTaxDeductible) {
        expenses.filter { exp ->
            // 1. Filter by Member
            val memberMatch = if (selectedMemberId == -1) true else exp.memberId == selectedMemberId
            
            // 2. Filter by Category
            val categoryMatch = if (selectedCategory == "All Categories") true else exp.category == selectedCategory
            
            // 3. Filter by Date Range
            val now = System.currentTimeMillis()
            val dateMatch = when (selectedDateRange) {
                "This Month" -> {
                    val cal = Calendar.getInstance()
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    cal.set(Calendar.HOUR_OF_DAY, 0)
                    cal.set(Calendar.MINUTE, 0)
                    cal.set(Calendar.SECOND, 0)
                    exp.timestamp >= cal.timeInMillis
                }
                "Last 30 Days" -> {
                    exp.timestamp >= now - (30L * 24 * 60 * 60 * 1000)
                }
                "Last 3 Months" -> {
                    exp.timestamp >= now - (90L * 24 * 60 * 60 * 1000)
                }
                "This Fiscal Year" -> {
                    // Standard fiscal year starting April 1
                    val cal = Calendar.getInstance()
                    val currentMonth = cal.get(Calendar.MONTH) // 0-indexed
                    val fiscalYearStartYear = if (currentMonth >= Calendar.APRIL) cal.get(Calendar.YEAR) else cal.get(Calendar.YEAR) - 1
                    cal.set(fiscalYearStartYear, Calendar.APRIL, 1, 0, 0, 0)
                    exp.timestamp >= cal.timeInMillis
                }
                else -> true
            }

            // 4. Filter by Tax Deductible Section 80C
            val taxMatch = if (!onlyTaxDeductible) {
                true
            } else {
                exp.category == "Taxes" || 
                exp.category == "School Fees/Tutoring" || 
                exp.category == "Insurance Premiums" || 
                exp.title.contains("PPF", true) || 
                exp.title.contains("SSY", true) || 
                exp.title.contains("Sukanya", true) || 
                exp.title.contains("80C", true)
            }

            memberMatch && categoryMatch && dateMatch && taxMatch
        }
    }

    val totalMatchingAmount = remember(filteredExpenses) {
        filteredExpenses.sumOf { it.amount }
    }

    val taxDeductibleMatchingAmount = remember(filteredExpenses) {
        filteredExpenses.filter { exp ->
            exp.category == "Taxes" || 
            exp.category == "School Fees/Tutoring" || 
            exp.category == "Insurance Premiums" || 
            exp.title.contains("PPF", true) || 
            exp.title.contains("SSY", true) || 
            exp.title.contains("Sukanya", true) || 
            exp.title.contains("80C", true)
        }.sumOf { it.amount }
    }

    val dateFormatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    // CSV format generator
    val csvContent = remember(filteredExpenses, familyMembers, income) {
        buildString {
            append("sep=,\n") // Tell Excel this is a comma-delimited file
            append("Family Finance Planner Report\n")
            append("Generated on:,${SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())}\n")
            append("Net Monthly Income:,₹${income?.totalIncome ?: 0.0}\n")
            append("Total Matching Expenses:,₹${filteredExpenses.sumOf { it.amount }}\n\n")
            append("Date,ID,Title,Amount,Type,Category,Spent By,Notes\n")
            filteredExpenses.forEach { exp ->
                val spentBy = familyMembers.find { it.id == exp.memberId }?.name ?: "All Household"
                val type = if (exp.isFixed) "Fixed (Needs)" else "Variable (Wants)"
                val escapedTitle = exp.title.replace("\"", "\"\"")
                val escapedNotes = exp.notes.replace("\"", "\"\"")
                append("${dateFormatter.format(Date(exp.timestamp))},${exp.id},\"$escapedTitle\",${exp.amount},\"$type\",\"${exp.category}\",\"$spentBy\",\"$escapedNotes\"\n")
            }
        }
    }

    // Excel optimized (Tab delimited content or clean CSV with standard markers)
    val excelContent = remember(filteredExpenses, familyMembers, income) {
        buildString {
            append("sep=\t\n") // Tell Excel this is a tab-delimited file
            append("FAMILY FINANCIAL REPORT\tExcel Export Compatible\n")
            append("Export Time:\t${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}\n")
            append("Total Registered Family Members:\t${familyMembers.size}\n")
            append("Net Household Income:\t₹${income?.totalIncome ?: 0.0}\n")
            append("Total Listed Expense Items:\t${filteredExpenses.size}\n")
            append("Sum Total:\t₹${filteredExpenses.sumOf { it.amount }}\n\n")
            
            append("TRANSACTION LEDGER DETAILS\n")
            append("Date\tTransaction ID\tTitle\tAmount (INR)\tType\tCategory\tSpent By\tNotes\n")
            filteredExpenses.forEach { exp ->
                val spentBy = familyMembers.find { it.id == exp.memberId }?.name ?: "All Household"
                val type = if (exp.isFixed) "Fixed" else "Variable"
                append("${dateFormatter.format(Date(exp.timestamp))}\t${exp.id}\t${exp.title}\t${exp.amount}\t$type\t${exp.category}\t$spentBy\t${exp.notes}\n")
            }
        }
    }

    // PDF / Styled Text Report Generator
    val pdfTextContent = remember(filteredExpenses, familyMembers, income, selectedMemberId, selectedCategory, selectedDateRange, onlyTaxDeductible) {
        buildString {
            append("========================================================================\n")
            append("                      FAMILY FINANCIAL AUDIT REPORT                     \n")
            append("========================================================================\n")
            append("Generated On: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())} (UTC)\n")
            append("Filters Applied:\n")
            append("  - Account/Member: ${memberNameMap[selectedMemberId]}\n")
            append("  - Category:       $selectedCategory\n")
            append("  - Date Range:     $selectedDateRange\n")
            append("  - Tax Only:       ${if (onlyTaxDeductible) "Yes (Sec 80C Candidate)" else "No"}\n")
            append("------------------------------------------------------------------------\n")
            append("SUMMARY STATS:\n")
            append("  - Total Net Monthly Income:  ₹${String.format("%,.2f", income?.totalIncome ?: 0.0)}\n")
            append("  - Matched Expenditures count: ${filteredExpenses.size}\n")
            append("  - Total Expense Amount:       ₹${String.format("%,.2f", filteredExpenses.sumOf { it.amount })}\n")
            append("  - Sec 80C Tax Deductions:     ₹${String.format("%,.2f", filteredExpenses.filter { exp ->
                exp.category == "Taxes" || exp.category == "School Fees/Tutoring" || exp.category == "Insurance Premiums" || 
                exp.title.contains("PPF", true) || exp.title.contains("SSY", true) || exp.title.contains("Sukanya", true)
            }.sumOf { it.amount })}\n")
            append("========================================================================\n\n")
            
            append(String.format("%-15s %-25s %12s %-15s\n", "Date", "Title/Merchant", "Amount", "Spent By"))
            append("------------------------------------------------------------------------\n")
            filteredExpenses.forEach { exp ->
                val spentBy = familyMembers.find { it.id == exp.memberId }?.name ?: "All Household"
                val titleTrunc = if (exp.title.length > 24) exp.title.substring(0, 21) + "..." else exp.title
                append(String.format("%-15s %-25s ₹%11.2f %-15s\n", 
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(exp.timestamp)),
                    titleTrunc,
                    exp.amount,
                    spentBy
                ))
            }
            append("------------------------------------------------------------------------\n")
            append(String.format("%-15s %-25s ₹%11.2f\n", "TOTALS", "Matched Expenses", filteredExpenses.sumOf { it.amount }))
            append("========================================================================\n")
            append("                 Household Compliance & Tax Report End                  \n")
            append("========================================================================\n")
        }
    }

    // Launchers for Android SAF Create Document
    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            writeTextToUri(context, uri, csvContent)
            Toast.makeText(context, "CSV exported successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    val excelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.ms-excel")
    ) { uri ->
        if (uri != null) {
            writeTextToUri(context, uri, excelContent)
            Toast.makeText(context, "Excel sheet exported successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            val title = "Family Finance Planner Audit"
            val headers = listOf("ID", "Title/Merchant", "Amount (INR)", "Category", "Account")
            val rows = filteredExpenses.map { exp ->
                val spentBy = familyMembers.find { it.id == exp.memberId }?.name ?: "All"
                listOf(
                    exp.id.toString(),
                    exp.title,
                    "₹${String.format("%,.0f", exp.amount)}",
                    exp.category,
                    spentBy
                )
            }
            val totalSum = "₹${String.format("%,.2f", totalMatchingAmount)}"
            writePdfToUri(context, uri, title, headers, rows, totalSum)
            Toast.makeText(context, "PDF Report compiled and saved!", Toast.LENGTH_SHORT).show()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f)
                .clip(RoundedCornerShape(24.dp)),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Summarize,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Advanced Reports & Export",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close Dialog")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable filters and preview
                Box(modifier = Modifier.weight(1f)) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Filters Section Card
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(
                                        text = "Report Filters",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    // Account/Member Filter
                                    Box {
                                        OutlinedTextField(
                                            value = memberNameMap[selectedMemberId] ?: "",
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Filter by Account") },
                                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { memberExpanded = true }
                                        )
                                        DropdownMenu(
                                            expanded = memberExpanded,
                                            onDismissRequest = { memberExpanded = false },
                                            modifier = Modifier.fillMaxWidth(0.85f)
                                        ) {
                                            memberNameMap.forEach { (id, name) ->
                                                DropdownMenuItem(
                                                    text = { Text(name) },
                                                    onClick = {
                                                        selectedMemberId = id
                                                        memberExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    // Category Filter
                                    Box {
                                        OutlinedTextField(
                                            value = selectedCategory,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Filter by Category") },
                                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { categoryExpanded = true }
                                        )
                                        DropdownMenu(
                                            expanded = categoryExpanded,
                                            onDismissRequest = { categoryExpanded = false },
                                            modifier = Modifier.fillMaxWidth(0.85f)
                                        ) {
                                            categories.forEach { cat ->
                                                DropdownMenuItem(
                                                    text = { Text(cat) },
                                                    onClick = {
                                                        selectedCategory = cat
                                                        categoryExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    // Date Range Filter
                                    Box {
                                        OutlinedTextField(
                                            value = selectedDateRange,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Filter by Date Range") },
                                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { dateRangeExpanded = true }
                                        )
                                        DropdownMenu(
                                            expanded = dateRangeExpanded,
                                            onDismissRequest = { dateRangeExpanded = false },
                                            modifier = Modifier.fillMaxWidth(0.85f)
                                        ) {
                                            dateRanges.forEach { r ->
                                                DropdownMenuItem(
                                                    text = { Text(r) },
                                                    onClick = {
                                                        selectedDateRange = r
                                                        dateRangeExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    // Tax-Exempt Toggle
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Tax Deduction Summary Mode",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Filter items matching Sec 80C deductions (PPF, SSY, Tuition, Taxes, Insurance)",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Switch(
                                            checked = onlyTaxDeductible,
                                            onCheckedChange = { onlyTaxDeductible = it },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                                checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Live Stats Summary
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Matched Records", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                        Text("${filteredExpenses.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Total Sum", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                        Text("₹${String.format("%,.0f", totalMatchingAmount)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Tax-Deductible", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                        Text("₹${String.format("%,.0f", taxDeductibleMatchingAmount)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.tertiary)
                                    }
                                }
                            }
                        }

                        // Format Selection & Live Preview Card
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Export Format & Preview",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )

                                    TabRow(
                                        selectedTabIndex = selectedFormatTab,
                                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        indicator = { tabPositions ->
                                            TabRowDefaults.SecondaryIndicator(
                                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedFormatTab]),
                                                color = when (selectedFormatTab) {
                                                    0 -> MaterialTheme.colorScheme.primary
                                                    1 -> Color(0xFF2E7D32) // Forest green for Excel
                                                    else -> Color(0xFFC62828) // Deep red for PDF
                                                }
                                            )
                                        }
                                    ) {
                                        Tab(
                                            selected = selectedFormatTab == 0,
                                            onClick = { selectedFormatTab = 0 },
                                            text = { Text("CSV File") }
                                        )
                                        Tab(
                                            selected = selectedFormatTab == 1,
                                            onClick = { selectedFormatTab = 1 },
                                            text = { Text("Excel Sheet") }
                                        )
                                        Tab(
                                            selected = selectedFormatTab == 2,
                                            onClick = { selectedFormatTab = 2 },
                                            text = { Text("PDF Document") }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Preview Frame
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                            .padding(8.dp)
                                    ) {
                                        val displayPreviewText = when (selectedFormatTab) {
                                            0 -> csvContent
                                            1 -> excelContent
                                            else -> pdfTextContent
                                        }
                                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                                            item {
                                                Text(
                                                    text = displayPreviewText,
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = FontFamily.Monospace,
                                                        lineHeight = 14.sp
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Export Trigger Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Copy to Clipboard Action
                    OutlinedButton(
                        onClick = {
                            val activeText = when (selectedFormatTab) {
                                0 -> csvContent
                                1 -> excelContent
                                else -> pdfTextContent
                            }
                            clipboardManager.setText(AnnotatedString(activeText))
                            Toast.makeText(context, "Report content copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy Raw")
                    }

                    // Share Action
                    OutlinedButton(
                        onClick = {
                            val textToShare = when (selectedFormatTab) {
                                0 -> csvContent
                                1 -> excelContent
                                else -> pdfTextContent
                            }
                            val mimeType = when (selectedFormatTab) {
                                0 -> "text/csv"
                                1 -> "text/tab-separated-values"
                                else -> "text/plain"
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = mimeType
                                putExtra(Intent.EXTRA_SUBJECT, "Family Finance Export Report")
                                putExtra(Intent.EXTRA_TEXT, textToShare)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Financial Report"))
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share")
                    }

                    // Native Storage Export Action
                    Button(
                        onClick = {
                            val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            when (selectedFormatTab) {
                                0 -> csvLauncher.launch("family_finance_report_$dateString.csv")
                                1 -> excelLauncher.launch("family_finance_report_$dateString.xls")
                                else -> pdfLauncher.launch("family_finance_report_$dateString.pdf")
                            }
                        },
                        modifier = Modifier.weight(1.2f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (selectedFormatTab) {
                                0 -> MaterialTheme.colorScheme.primary
                                1 -> Color(0xFF2E7D32) // Forest green for Excel
                                else -> Color(0xFFC62828) // Deep red for PDF
                            }
                        )
                    ) {
                        Icon(Icons.Default.FileDownload, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export File")
                    }
                }
            }
        }
    }
}

// Helper: Open Output Stream and Write Text data to selected SAF Uri
fun writeTextToUri(context: Context, uri: Uri, text: String) {
    try {
        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
            outputStream.write(text.toByteArray(Charsets.UTF_8))
        }
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Failed to write file: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

// Helper: Draw and compile a real binary PDF Document using native android.graphics.pdf.PdfDocument
fun writePdfToUri(
    context: Context,
    uri: Uri,
    title: String,
    headers: List<String>,
    rows: List<List<String>>,
    totalSum: String
) {
    try {
        val pdfDocument = generatePdfDocument(title, headers, rows, totalSum)
        context.contentResolver.openOutputStream(uri)?.use { outputStream ->
            pdfDocument.writeTo(outputStream)
        }
        pdfDocument.close()
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Failed to write PDF: ${e.message}", Toast.LENGTH_LONG).show()
    }
}

// Generate native A4 page PDF document
fun generatePdfDocument(
    title: String,
    headers: List<String>,
    rows: List<List<String>>,
    totalSum: String
): PdfDocument {
    val pdfDocument = PdfDocument()
    // Standard A4 Size is 595 x 842 PostScript Points
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
    val page = pdfDocument.startPage(pageInfo)
    val canvas = page.canvas
    val paint = Paint()

    // Draw header
    paint.textSize = 18f
    paint.isFakeBoldText = true
    paint.color = android.graphics.Color.rgb(0, 97, 164) // Clean Minimal Blue
    canvas.drawText(title, 40f, 50f, paint)

    paint.textSize = 10f
    paint.isFakeBoldText = false
    paint.color = android.graphics.Color.rgb(68, 71, 78) // Secondary slate
    canvas.drawText("Compiled Report Date: 2026-06-29 (UTC)", 40f, 72f, paint)
    canvas.drawText("Scope: Medium-Class Family Financial Planner Audit", 40f, 87f, paint)

    // Divider line
    paint.color = android.graphics.Color.rgb(221, 226, 234) // Light outline border
    paint.strokeWidth = 1.5f
    canvas.drawLine(40f, 100f, 555f, 100f, paint)

    // Table Column Headers
    var y = 125f
    paint.textSize = 9f
    paint.isFakeBoldText = true
    paint.color = android.graphics.Color.rgb(26, 28, 30) // Charcoal dark text
    
    val colWidths = listOf(40f, 170f, 90f, 110f, 105f) // Total = 515 points width (A4 width - 80 points margin)
    var x = 40f
    for (i in headers.indices) {
        canvas.drawText(headers[i], x, y, paint)
        x += colWidths[i]
    }

    // Divider line
    paint.color = android.graphics.Color.rgb(221, 226, 234)
    canvas.drawLine(40f, y + 8f, 555f, y + 8f, paint)
    y += 24f

    // Rows
    paint.isFakeBoldText = false
    paint.textSize = 8.5f
    
    for (row in rows) {
        if (y > 780f) {
            // Document bounds exceeded. In single-page mode we cap the display,
            // but for simple ledger items, we draw as much as fits.
            paint.isFakeBoldText = true
            paint.color = android.graphics.Color.rgb(198, 40, 40)
            canvas.drawText("[Truncated: remaining records omitted for spacing]", 40f, y, paint)
            y += 18f
            break
        }
        
        x = 40f
        paint.color = android.graphics.Color.rgb(26, 28, 30)
        for (i in row.indices) {
            val textValue = row[i]
            // Truncate long strings to fit col width
            val limit = when (i) {
                0 -> 5
                1 -> 25
                2 -> 15
                3 -> 18
                else -> 18
            }
            val textTrunc = if (textValue.length > limit) textValue.substring(0, limit - 3) + "..." else textValue
            canvas.drawText(textTrunc, x, y, paint)
            x += colWidths[i]
        }
        y += 18f
    }

    // Divider line
    paint.color = android.graphics.Color.rgb(221, 226, 234)
    canvas.drawLine(40f, y, 555f, y, paint)
    y += 20f

    // Totals line
    paint.isFakeBoldText = true
    paint.textSize = 10f
    paint.color = android.graphics.Color.rgb(0, 97, 164) // Clean Minimal Blue
    canvas.drawText("Sum Total of Matched Entries:", 40f, y, paint)
    canvas.drawText(totalSum, 300f, y, paint)

    paint.isFakeBoldText = false
    paint.textSize = 8f
    paint.color = android.graphics.Color.rgb(100, 100, 100)
    canvas.drawText("Thank you for using Family Finance - Clean Minimalism Financial Suite.", 40f, 810f, paint)

    pdfDocument.finishPage(page)
    return pdfDocument
}
