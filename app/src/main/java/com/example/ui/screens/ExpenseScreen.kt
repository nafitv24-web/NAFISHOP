package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Expense
import com.example.ui.components.toIntOrNull
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel
import com.example.util.PdfGenerator
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    viewModel: ShopViewModel,
    initiallyShowAddDialog: Boolean = false
) {
    val context = LocalContext.current
    val expenses by viewModel.expenses.collectAsState()
    val expenseCategories by viewModel.expenseCategories.collectAsState()
    val shopInfo by viewModel.shopInfo.collectAsState()
    val language by viewModel.language.collectAsState()
    val isDark = LocalIsDarkTheme.current
    val currency = shopInfo.currency

    var showAddDialog by remember { mutableStateOf(initiallyShowAddDialog) }
    var selectedCategoryFilter by remember { mutableStateOf("সব") }

    val categories = remember(expenseCategories) {
        listOf("সব") + expenseCategories
    }

    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val startOfToday = calendar.timeInMillis

    val todayExpensesTotal = remember(expenses) {
        expenses.filter { it.timestamp >= startOfToday }.sumOf { it.amount }
    }
    val totalAllExpenses = remember(expenses) {
        expenses.sumOf { it.amount }
    }

    val filteredExpenses = remember(expenses, selectedCategoryFilter) {
        if (selectedCategoryFilter == "সব") expenses
        else expenses.filter { it.category == selectedCategoryFilter }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = TongCrimsonPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.border(1.2.dp, TongGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Expense", tint = TongGoldLight)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (language == "bn") "খরচ যোগ করুন" else "Add Expense", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Expense Overview Summary Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) TongCrimsonDark.copy(alpha = 0.55f) else Color(0xFFFEF2F2)
                    ),
                    border = BorderStroke(1.dp, TongCrimsonLight.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (language == "bn") "আজকের খরচ" else "Today's Expense",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isDark) TongGoldLight else TongCrimsonPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$currency${todayExpensesTotal.toIntOrNull() ?: todayExpensesTotal}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) Color(0xFFFCA5A5) else LossRed
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isDark) TongDarkCard else Color.White),
                    border = BorderStroke(1.dp, TongGold.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (language == "bn") "সর্বমোট খরচ" else "Total Expenses",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$currency${totalAllExpenses.toIntOrNull() ?: totalAllExpenses}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) TongGoldLight else TongGoldDeep
                        )
                    }
                }
            }

            // Category Filter Chips & Export Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategoryFilter == cat,
                            onClick = { selectedCategoryFilter = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // PDF Export Button
                IconButton(
                    onClick = {
                        val pdfFile = PdfGenerator.generateExpensesPdf(
                            context = context,
                            shopName = shopInfo.shopName,
                            expenses = filteredExpenses,
                            currency = currency
                        )
                        if (pdfFile != null) {
                            PdfGenerator.openOrSharePdf(
                                context = context,
                                file = pdfFile,
                                chooserTitle = if (language == "bn") "খরচের হিসাব PDF শেয়ার করুন" else "Share Expenses PDF"
                            )
                        } else {
                            Toast.makeText(context, "PDF তৈরি করতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(TongCrimsonPrimary.copy(alpha = if (isDark) 0.25f else 0.12f), RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = if (isDark) TongCrimsonSoftRose else TongCrimsonPrimary, modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Share Text Button
                IconButton(
                    onClick = {
                        val totalExp = filteredExpenses.sumOf { it.amount }
                        val shareTxt = buildString {
                            appendLine("📑 ${shopInfo.shopName} - খরচের হিসাব বিবরণী")
                            appendLine("ফিল্টার: $selectedCategoryFilter")
                            appendLine("মোট এন্ট্রি: ${filteredExpenses.size} টি")
                            appendLine("-----------------------------")
                            filteredExpenses.take(20).forEachIndexed { idx, exp ->
                                appendLine("${idx + 1}. ${exp.title} (${exp.category}): $currency${exp.amount.toIntOrNull() ?: exp.amount}")
                            }
                            if (filteredExpenses.size > 20) {
                                appendLine("... এবং আরও ${filteredExpenses.size - 20} টি")
                            }
                            appendLine("-----------------------------")
                            appendLine("সর্বমোট খরচ: $currency${totalExp.toIntOrNull() ?: totalExp}")
                            appendLine("-----------------------------")
                            appendLine(com.example.util.CustomerSmsHelper.SPONSOR_FOOTER)
                        }
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareTxt)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Expenses"))
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .background(TongGold.copy(alpha = if (isDark) 0.2f else 0.14f), RoundedCornerShape(10.dp))
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = if (isDark) TongGoldLight else TongGoldDeep, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Expense List
            if (filteredExpenses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(54.dp),
                            tint = MaterialTheme.colorScheme.outlineVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (language == "bn") "কোনো খরচের হিসাব পাওয়া যায়নি" else "No expense records found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredExpenses, key = { it.id }) { expense ->
                        val dateStr = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()).format(Date(expense.timestamp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(LossRed.copy(alpha = 0.12f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.ReceiptLong,
                                            contentDescription = null,
                                            tint = LossRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = expense.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${expense.category} • $dateStr",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                        if (expense.note.isNotBlank()) {
                                            Text(
                                                text = expense.note,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "- $currency${expense.amount.toIntOrNull() ?: expense.amount}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = LossRed
                                    )
                                    IconButton(onClick = { viewModel.deleteExpense(expense) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.outline)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Expense Dialog
    if (showAddDialog) {
        AddExpenseDialog(
            currency = currency,
            language = language,
            categories = expenseCategories,
            onAddCategory = { newCat -> viewModel.addExpenseCategory(newCat) },
            onDeleteCategory = { cat -> viewModel.deleteExpenseCategory(cat) },
            onDismiss = { showAddDialog = false },
            onSave = { title, category, amount, note ->
                viewModel.addExpense(title, category, amount, note)
                showAddDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseDialog(
    currency: String,
    language: String,
    categories: List<String> = emptyList(),
    onAddCategory: ((String) -> Unit)? = null,
    onDeleteCategory: ((String) -> Unit)? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, Double, String) -> Unit
) {
    val fallbackCategories = listOf("দোকান ভাড়া", "বিদ্যুৎ বিল", "কর্মচারীর বেতন", "চা-নাস্তা", "পরিবহন", "প্যাকিং", "অন্যান্য")
    val effectiveCategories = if (categories.isNotEmpty()) categories else fallbackCategories

    var title by remember { mutableStateOf("") }
    var category by remember(effectiveCategories) {
        mutableStateOf(effectiveCategories.firstOrNull() ?: "চা-নাস্তা")
    }
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    var showAddCategoryField by remember { mutableStateOf(false) }
    var newCategoryInput by remember { mutableStateOf("") }
    var categoryPendingDelete by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = if (language == "bn") "দোকানের খরচ যুক্ত করুন" else "Add Store Expense",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = LossRed
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (language == "bn") "খরচের বিবরণ *" else "Expense Title *") },
                    placeholder = { Text(if (language == "bn") "যেমন: বিকেলের চা-নাস্তা" else "e.g. Snacks") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text(if (language == "bn") "খরচের পরিমাণ ($currency) *" else "Amount ($currency) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (language == "bn") "ক্যাটেগরি নির্বাচন:" else "Category:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = { showAddCategoryField = !showAddCategoryField },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            if (showAddCategoryField) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showAddCategoryField) (if (language == "bn") "বন্ধ করুন" else "Cancel")
                                   else (if (language == "bn") "+ নতুন ক্যাটাগরি" else "+ New Category"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (showAddCategoryField) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newCategoryInput,
                            onValueChange = { newCategoryInput = it },
                            placeholder = { Text(if (language == "bn") "ক্যাটাগরির নাম..." else "Category name...", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val trimmed = newCategoryInput.trim()
                                if (trimmed.isNotBlank()) {
                                    onAddCategory?.invoke(trimmed)
                                    category = trimmed
                                    if (title.isBlank()) title = trimmed
                                    newCategoryInput = ""
                                    showAddCategoryField = false
                                }
                            },
                            enabled = newCategoryInput.isNotBlank(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TongCrimsonPrimary)
                        ) {
                            Text(if (language == "bn") "যোগ" else "Add")
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    items(effectiveCategories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                if (title.isBlank()) title = cat
                            },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { categoryPendingDelete = cat },
                                    modifier = Modifier.size(18.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Delete $cat",
                                        tint = if (category == cat) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (language == "bn") "নোট (ঐচ্ছিক)" else "Note (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (language == "bn") "বাতিল" else "Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amount = amountStr.toDoubleOrNull() ?: 0.0
                            if (title.isNotBlank() && amount > 0) {
                                onSave(title, category, amount, note)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LossRed),
                        enabled = title.isNotBlank() && (amountStr.toDoubleOrNull() ?: 0.0) > 0
                    ) {
                        Text(if (language == "bn") "সংরক্ষণ করুন" else "Save")
                    }
                }
            }
        }
    }

    if (categoryPendingDelete != null) {
        val targetCat = categoryPendingDelete!!
        AlertDialog(
            onDismissRequest = { categoryPendingDelete = null },
            title = { Text(if (language == "bn") "ক্যাটাগরি মুছে ফেলতে চান?" else "Delete Category?") },
            text = { Text(if (language == "bn") "\"$targetCat\" ক্যাটাগরি তালিকা থেকে মুছে ফেলা হবে।" else "Are you sure you want to remove \"$targetCat\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCategory?.invoke(targetCat)
                        if (category == targetCat) {
                            category = effectiveCategories.firstOrNull { it != targetCat } ?: "অন্যান্য"
                        }
                        categoryPendingDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = LossRed)
                ) {
                    Text(if (language == "bn") "হ্যাঁ, মুছুন" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryPendingDelete = null }) {
                    Text(if (language == "bn") "বাতিল" else "Cancel")
                }
            }
        )
    }
}
