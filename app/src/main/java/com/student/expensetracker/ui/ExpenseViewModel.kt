package com.student.expensetracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.student.expensetracker.data.AppDatabase
import com.student.expensetracker.data.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

    suspend fun getById(id: Long): Expense? = dao.getById(id)
}
