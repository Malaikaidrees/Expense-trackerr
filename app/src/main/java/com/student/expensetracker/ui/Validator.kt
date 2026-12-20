package com.student.expensetracker.ui

/** Result of checking the add/edit form. A null error means that field is fine. */
data class ValidationResult(
    val titleError: String?,
    val amountError: String?,
    val amount: Double?
) {
    val isValid: Boolean get() = titleError == null && amountError == null && amount != null
}

/** All form rules in one place (also makes them easy to unit test). */
object Validator {
    const val MAX_AMOUNT = 100_000_000.0

    fun validate(title: String, amountText: String): ValidationResult {
        val amount = amountText.trim().toDoubleOrNull()
        val titleError = if (title.isBlank()) "Title cannot be empty" else null
        val amountError = when {
            amountText.isBlank() -> "Amount cannot be empty"
            amount == null -> "Enter a valid number"
            amount.isNaN() || amount.isInfinite() -> "Enter a valid number"
            amount <= 0 -> "Amount must be greater than 0"
            amount > MAX_AMOUNT -> "Amount is too large"
            else -> null
        }
        return ValidationResult(titleError, amountError, amount)
    }
}
