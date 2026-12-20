package com.student.expensetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.student.expensetracker.data.AppDatabase
import com.student.expensetracker.data.Expense
import com.student.expensetracker.data.ExchangeClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** State of the exchange-rate request shown on the Summary screen. */
sealed interface RatesState {
    object Loading : RatesState
    data class Success(val rates: Map<String, Double>) : RatesState
    data class Error(val message: String) : RatesState
}

/** Holds screen state and talks to the database. */
class ExpenseViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).expenseDao()

    // Search text and selected category filter (null = show all)
    val query = MutableStateFlow("")
    val categoryFilter = MutableStateFlow<String?>(null)

    val allExpenses: StateFlow<List<Expense>> = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // List after applying search + category filter
    val filteredExpenses: StateFlow<List<Expense>> =
        combine(allExpenses, query, categoryFilter) { list, q, cat ->
            list.filter { e ->
                (cat == null || e.category == cat) &&
                    (q.isBlank() || e.title.contains(q.trim(), ignoreCase = true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun save(expense: Expense) = viewModelScope.launch {
        if (expense.id == 0L) dao.insert(expense) else dao.update(expense)
    }

    fun delete(expense: Expense) = viewModelScope.launch { dao.delete(expense) }

    fun deleteAll() = viewModelScope.launch { dao.deleteAll() }

    // ---- API: exchange rates (base currency = PKR) ----
    val ratesState = MutableStateFlow<RatesState>(RatesState.Loading)

    fun loadRates() {
        viewModelScope.launch {
            ratesState.value = RatesState.Loading
            ratesState.value = try {
                val response = ExchangeClient.api.latest("PKR")
                val rates = response.rates
                if (response.result == "success" && rates != null) {
                    RatesState.Success(rates)
                } else {
                    RatesState.Error("Server returned no rates. Please try again.")
                }
            } catch (e: Exception) {
                RatesState.Error("Could not load exchange rates. Check your internet connection.")
            }
        }
    }

    suspend fun getById(id: Long): Expense? = dao.getById(id)
}
