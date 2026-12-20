package com.student.expensetracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One row in the "expenses" table. */
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val date: Long,          // stored as milliseconds since 1970
    val note: String = ""
)

/** Fixed list of categories used in the dropdown and filter chips. */
val CATEGORIES = listOf("Food", "Transport", "Shopping", "Bills", "Health", "Other")
