package com.student.expensetracker.ui

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.student.expensetracker.data.CATEGORIES
import com.student.expensetracker.data.Expense
import java.util.Calendar

/** Screen 2: form used for both adding (expenseId = 0) and editing an expense. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(vm: ExpenseViewModel, expenseId: Long, onDone: () -> Unit) {
    val context = LocalContext.current

    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(CATEGORIES.first()) }
    var date by remember { mutableStateOf(System.currentTimeMillis()) }
    var note by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }

    // Validation error messages (null = no error)
    var titleError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }

    // When editing, load the existing expense into the form
    LaunchedEffect(expenseId) {
        if (expenseId != 0L) {
            vm.getById(expenseId)?.let {
                title = it.title
                amountText = it.amount.toString()
                category = it.category
                date = it.date
                note = it.note
            }
        }
    }

    fun validateAndSave() {
        val amount = amountText.trim().toDoubleOrNull()
        titleError = if (title.isBlank()) "Title cannot be empty" else null
        amountError = when {
            amountText.isBlank() -> "Amount cannot be empty"
            amount == null -> "Enter a valid number"
            amount <= 0 -> "Amount must be greater than 0"
            amount > 100_000_000 -> "Amount is too large"
            else -> null
        }
        if (titleError == null && amountError == null && amount != null) {
            vm.save(
                Expense(
                    id = expenseId,
                    title = title.trim(),
                    amount = amount,
                    category = category,
                    date = date,
                    note = note.trim()
                )
            )
            onDone()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (expenseId == 0L) "Add Expense" else "Edit Expense") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; titleError = null },
                label = { Text("Title") },
                isError = titleError != null,
                supportingText = { titleError?.let { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it; amountError = null },
                label = { Text("Amount (Rs)") },
                isError = amountError != null,
                supportingText = { amountError?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Category dropdown
            androidx.compose.foundation.layout.Box {
                OutlinedButton(onClick = { menuOpen = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Category: $category")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    CATEGORIES.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = { category = c; menuOpen = false }
                        )
                    }
                }
            }

            // Date picker
            OutlinedButton(
                onClick = {
                    val cal = Calendar.getInstance().apply { timeInMillis = date }
                    DatePickerDialog(
                        context,
                        { _, y, m, d ->
                            date = Calendar.getInstance().apply { set(y, m, d, 12, 0, 0) }.timeInMillis
                        },
                        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Date: ${formatDate(date)}") }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(onClick = { validateAndSave() }, modifier = Modifier.fillMaxWidth()) {
                Text(if (expenseId == 0L) "Save Expense" else "Update Expense")
            }
        }
    }
}
