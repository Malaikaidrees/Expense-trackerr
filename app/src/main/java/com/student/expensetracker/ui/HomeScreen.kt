package com.student.expensetracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.student.expensetracker.data.CATEGORIES
import com.student.expensetracker.data.Expense
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))

fun formatMoney(value: Double): String = "Rs " + String.format(Locale.US, "%,.2f", value)

/** Screen 1: list of expenses with search, category filter, total, edit and delete. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: ExpenseViewModel,
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    onSummary: () -> Unit,
    darkMode: Boolean,
    onToggleDark: () -> Unit
) {
    val items by vm.filteredExpenses.collectAsState()
    val query by vm.query.collectAsState()
    val selected by vm.categoryFilter.collectAsState()
    var pendingDelete by remember { mutableStateOf<Expense?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Expenses") },
                actions = {
                    TextButton(onClick = onSummary) { Text("Summary") }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(if (darkMode) "Switch to light mode" else "Switch to dark mode") },
                                onClick = { menuOpen = false; onToggleDark() }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete all expenses") },
                                onClick = { menuOpen = false; confirmClear = true }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Add expense")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp)) {
            // Search box
            OutlinedTextField(
                value = query,
                onValueChange = { vm.query.value = it },
                label = { Text("Search by title") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Category filter chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selected == null,
                        onClick = { vm.categoryFilter.value = null },
                        label = { Text("All") }
                    )
                }
                items(CATEGORIES) { cat ->
                    FilterChip(
                        selected = selected == cat,
                        onClick = { vm.categoryFilter.value = if (selected == cat) null else cat },
                        label = { Text(cat) }
                    )
                }
            }

            // Total of the currently shown list
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Total (${items.size} items)", style = MaterialTheme.typography.labelLarge)
                    Text(
                        formatMoney(items.sumOf { it.amount }),
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            }

            if (items.isEmpty()) {
                Text(
                    "No expenses found. Tap + to add one.",
                    modifier = Modifier.padding(top = 32.dp)
                )
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                items(items, key = { it.id }) { e ->
                    ExpenseRow(e, onEdit = { onEdit(e.id) }, onDelete = { pendingDelete = e })
                }
            }
        }
    }

    // Confirmation dialog before deleting everything
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Delete all expenses?") },
            text = { Text("All saved expenses will be removed permanently.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteAll(); confirmClear = false }) { Text("Delete all") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }

    // Confirmation dialog before deleting
    pendingDelete?.let { e ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete expense?") },
            text = { Text("\"${e.title}\" will be removed permanently.") },
            confirmButton = {
                TextButton(onClick = { vm.delete(e); pendingDelete = null }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ExpenseRow(e: Expense, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(e.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${e.category} • ${formatDate(e.date)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(formatMoney(e.amount), style = MaterialTheme.typography.titleSmall)
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
        }
    }
}
