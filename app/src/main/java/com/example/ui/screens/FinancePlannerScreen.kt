package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.FormatUtils
import com.example.model.FinanceProfile
import com.example.model.FinanceTransaction
import com.example.model.VisionConstants
import com.example.ui.components.HorizontalBarChart
import com.example.ui.components.KpiMetricCard
import com.example.ui.theme.*

@Composable
fun FinancePlannerScreen(
    isHindi: Boolean,
    activeYear: Int = FormatUtils.currentYear(),
    financeProfile: FinanceProfile?,
    transactions: List<FinanceTransaction>,
    onSaveFinanceProfile: (FinanceProfile) -> Unit,
    onAddTransaction: (FinanceTransaction) -> Unit,
    onDeleteTransaction: (String) -> Unit
) {
    val fp = financeProfile ?: FinanceProfile()
    var monthlyIncome by remember(fp, activeYear) { mutableStateOf(fp.monthlyIncomeInr.toString()) }
    var additionalIncome by remember(fp, activeYear) { mutableStateOf(fp.additionalIncomeInr.toString()) }
    var monthlyExpenses by remember(fp, activeYear) { mutableStateOf(fp.monthlyExpensesInr.toString()) }
    var emi by remember(fp, activeYear) { mutableStateOf(fp.emiInr.toString()) }
    var totalDebt by remember(fp, activeYear) { mutableStateOf(fp.totalDebtInr.toString()) }
    var debtPaid by remember(fp, activeYear) { mutableStateOf(fp.debtPaidInr.toString()) }
    var monthlySavings by remember(fp, activeYear) { mutableStateOf(fp.monthlySavingsInr.toString()) }
    var emergencyFund by remember(fp, activeYear) { mutableStateOf(fp.emergencyFundInr.toString()) }
    var investmentContrib by remember(fp, activeYear) { mutableStateOf(fp.investmentContribInr.toString()) }
    var annualTarget by remember(fp, activeYear) { mutableStateOf(fp.annualSavingsTargetInr.toString()) }
    var houseBudget by remember(fp, activeYear) { mutableStateOf(fp.dreamHouseBudgetInr.toString()) }
    var carBudget by remember(fp, activeYear) { mutableStateOf(fp.dreamCarBudgetInr.toString()) }
    var travelBudget by remember(fp, activeYear) { mutableStateOf(fp.travelBudgetInr.toString()) }

    var showTxDialog by remember { mutableStateOf(false) }

    val inc = (monthlyIncome.toLongOrNull() ?: 0L) + (additionalIncome.toLongOrNull() ?: 0L)
    val exp = (monthlyExpenses.toLongOrNull() ?: 0L) + (emi.toLongOrNull() ?: 0L)
    val netMonthlySavings = (inc - exp).coerceAtLeast(0L)
    val savingsRatio = if (inc <= 0L) 0 else ((netMonthlySavings * 100L) / inc).toInt().coerceIn(0, 100)
    val target = annualTarget.toLongOrNull() ?: 0L
    val savedSoFar = (emergencyFund.toLongOrNull() ?: 0L) + (monthlySavings.toLongOrNull() ?: 0L) + (investmentContrib.toLongOrNull() ?: 0L)
    val remainingTarget = (target - savedSoFar).coerceAtLeast(0L)
    val monthsLeft = ((FormatUtils.daysRemainingInYear(activeYear) / 30).coerceIn(1, 12))
    val requiredMonthly = remainingTarget / monthsLeft
    val finGoalPct = if (target <= 0L) 0 else ((savedSoFar * 100L) / target).toInt().coerceIn(0, 100)
    val debtTotalVal = totalDebt.toLongOrNull() ?: 0L
    val debtPaidVal = debtPaid.toLongOrNull() ?: 0L
    val debtProgress = if (debtTotalVal <= 0L) 100 else ((debtPaidVal * 100L) / debtTotalVal).toInt().coerceIn(0, 100)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("finance_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                if (isHindi) "आर्थिक स्वतंत्रता योजना $activeYear (₹)" else "Financial Freedom Planner $activeYear",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                if (isHindi) "मासिक बचत, कर्ज मुक्ति और बड़े सपनों का बजट" else "Track Indian Rupee (₹) cashflow, savings ratio, debt reduction, and dream budgets",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiMetricCard(
                        title = "Net Monthly Surplus",
                        value = FormatUtils.formatInrCompact(netMonthlySavings),
                        subtitle = "Savings Ratio: $savingsRatio%",
                        icon = Icons.Default.TrendingUp,
                        accentColor = EmeraldBright,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = "Remaining Target",
                        value = FormatUtils.formatInrCompact(remainingTarget),
                        subtitle = "Need ${FormatUtils.formatInrCompact(requiredMonthly)}/mo",
                        icon = Icons.Default.Flag,
                        accentColor = LuxuryGold,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KpiMetricCard(
                        title = "Goal Achievement",
                        value = "$finGoalPct%",
                        subtitle = "Saved: ${FormatUtils.formatInrCompact(savedSoFar)}",
                        icon = Icons.Default.Savings,
                        accentColor = RoyalPurpleLight,
                        modifier = Modifier.weight(1f)
                    )
                    KpiMetricCard(
                        title = "Debt Reduction",
                        value = "$debtProgress%",
                        subtitle = "Paid ${FormatUtils.formatInrCompact(debtPaidVal)} / ${FormatUtils.formatInrCompact(debtTotalVal)}",
                        icon = Icons.Default.CreditScore,
                        accentColor = EmeraldGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Financial Progress Overview", style = MaterialTheme.typography.titleMedium)
                    HorizontalBarChart(
                        items = listOf(
                            "Savings Ratio (Target 30%+)" to savingsRatio,
                            "Annual Financial Goal" to finGoalPct,
                            "Debt Reduction Progress" to debtProgress
                        ),
                        barColor = EmeraldBright
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isHindi) "मासिक आय और बजट विवरण (₹)" else "Budget & Dream Targets (₹)", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Monthly Income", monthlyIncome, { monthlyIncome = it }, Modifier.weight(1f))
                        NumField("Additional Income", additionalIncome, { additionalIncome = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Monthly Expenses", monthlyExpenses, { monthlyExpenses = it }, Modifier.weight(1f))
                        NumField("Monthly EMI", emi, { emi = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Total Debt", totalDebt, { totalDebt = it }, Modifier.weight(1f))
                        NumField("Debt Paid", debtPaid, { debtPaid = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Monthly Savings", monthlySavings, { monthlySavings = it }, Modifier.weight(1f))
                        NumField("Emergency Fund", emergencyFund, { emergencyFund = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Investments/mo", investmentContrib, { investmentContrib = it }, Modifier.weight(1f))
                        NumField("$activeYear Target", annualTarget, { annualTarget = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumField("Dream House ₹", houseBudget, { houseBudget = it }, Modifier.weight(1f))
                        NumField("Dream Car ₹", carBudget, { carBudget = it }, Modifier.weight(1f))
                        NumField("Travel ₹", travelBudget, { travelBudget = it }, Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            onSaveFinanceProfile(
                                fp.copy(
                                    monthlyIncomeInr = monthlyIncome.toLongOrNull() ?: 0L,
                                    additionalIncomeInr = additionalIncome.toLongOrNull() ?: 0L,
                                    monthlyExpensesInr = monthlyExpenses.toLongOrNull() ?: 0L,
                                    emiInr = emi.toLongOrNull() ?: 0L,
                                    totalDebtInr = totalDebt.toLongOrNull() ?: 0L,
                                    debtPaidInr = debtPaid.toLongOrNull() ?: 0L,
                                    monthlySavingsInr = monthlySavings.toLongOrNull() ?: 0L,
                                    emergencyFundInr = emergencyFund.toLongOrNull() ?: 0L,
                                    investmentContribInr = investmentContrib.toLongOrNull() ?: 0L,
                                    annualSavingsTargetInr = annualTarget.toLongOrNull() ?: 0L,
                                    dreamHouseBudgetInr = houseBudget.toLongOrNull() ?: 0L,
                                    dreamCarBudgetInr = carBudget.toLongOrNull() ?: 0L,
                                    travelBudgetInr = travelBudget.toLongOrNull() ?: 0L
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_finance_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (isHindi) "फाइनेंस प्लान सहेजें" else "Save Financial Plan")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isHindi) "लेन-देन रिकॉर्ड" else "Recent Transactions (${transactions.size})", style = MaterialTheme.typography.titleMedium)
                Button(onClick = { showTxDialog = true }, modifier = Modifier.testTag("add_tx_btn")) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Log ₹")
                }
            }
        }

        items(transactions, key = { it.id }) { tx ->
            Card(shape = RoundedCornerShape(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${tx.txType} • ${tx.category}", style = MaterialTheme.typography.titleSmall)
                        Text("${tx.dateStr} • ${tx.remarks}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(FormatUtils.formatInr(tx.amountInr), style = MaterialTheme.typography.titleSmall, color = EmeraldBright)
                    IconButton(onClick = { onDeleteTransaction(tx.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete transaction", tint = CoralRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item {
            Text(
                text = "Note: Financial projections are planning estimates based on your inputs and do not guarantee investment returns.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showTxDialog) {
        var txType by remember { mutableStateOf("Saving") }
        var category by remember { mutableStateOf("Emergency Fund") }
        var amount by remember { mutableStateOf("") }
        var remarks by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showTxDialog = false },
            title = { Text("Log Financial Entry (₹)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VisionConstants.FINANCE_TX_TYPES.forEach { t ->
                            FilterChip(selected = txType == t, onClick = { txType = t }, label = { Text(t) })
                        }
                    }
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = { Text("Amount (₹) *") }, singleLine = true)
                    OutlinedTextField(value = remarks, onValueChange = { remarks = it }, label = { Text("Remarks") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amount.toLongOrNull() ?: 0L
                        if (amt > 0L) {
                            onAddTransaction(
                                FinanceTransaction(
                                    dateStr = FormatUtils.todayDisplayDate(),
                                    monthKey = FormatUtils.currentMonthKey(activeYear),
                                    txType = txType,
                                    category = category.trim().ifBlank { "General" },
                                    amountInr = amt,
                                    remarks = remarks.trim()
                                )
                            )
                            showTxDialog = false
                        }
                    },
                    enabled = (amount.toLongOrNull() ?: 0L) > 0L
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showTxDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun NumField(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter(Char::isDigit)) },
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        modifier = modifier
    )
}
