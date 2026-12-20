package com.student.expensetracker.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

private val CURRENCIES = listOf("USD", "EUR", "GBP", "AED", "SAR")

/** Screen 3: spending per category + total converted with live exchange rates (API). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(vm: ExpenseViewModel, onBack: () -> Unit) {
    val all by vm.allExpenses.collectAsState()
    val ratesState by vm.ratesState.collectAsState()
    val total = all.sumOf { it.amount }
    val byCategory = all.groupBy { it.category }
        .mapValues { (_, list) -> list.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    // Fetch rates from the API when the screen opens
    LaunchedEffect(Unit) { vm.loadRates() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Summary") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Total spent", style = MaterialTheme.typography.labelLarge)
            Text(formatMoney(total), style = MaterialTheme.typography.headlineLarge)

            if (byCategory.isEmpty()) Text("No data yet. Add some expenses first.")

            byCategory.forEach { (cat, sum) ->
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(cat, style = MaterialTheme.typography.titleMedium)
                        Text(formatMoney(sum))
                    }
                    LinearProgressIndicator(
                        progress = { if (total > 0) (sum / total).toFloat() else 0f },
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    )
                }
            }

            // ---- Currency section (data comes from the internet) ----
            Text("Total in other currencies", style = MaterialTheme.typography.titleMedium)
            when (val state = ratesState) {
                is RatesState.Loading -> CircularProgressIndicator()
                is RatesState.Error -> {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { vm.loadRates() }) { Text("Retry") }
                }
                is RatesState.Success -> {
                    CURRENCIES.forEach { code ->
                        val rate = state.rates[code]
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(code)
                            Text(
                                if (rate != null) String.format(Locale.US, "%,.2f", total * rate)
                                else "n/a"
                            )
                        }
                    }
                    Text("Live rates, base currency PKR", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
