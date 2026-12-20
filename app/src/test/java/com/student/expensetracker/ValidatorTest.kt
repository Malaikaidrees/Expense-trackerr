package com.student.expensetracker

import com.student.expensetracker.ui.Validator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorTest {

    @Test fun validInput_passes() {
        val r = Validator.validate("Lunch", "250.50")
        assertTrue(r.isValid)
        assertEquals(250.50, r.amount!!, 0.0001)
    }

    @Test fun emptyTitle_showsError() {
        val r = Validator.validate("   ", "100")
        assertEquals("Title cannot be empty", r.titleError)
        assertFalse(r.isValid)
    }

    @Test fun emptyAmount_showsError() {
        val r = Validator.validate("Taxi", "")
        assertEquals("Amount cannot be empty", r.amountError)
    }

    @Test fun textAmount_showsError() {
        assertEquals("Enter a valid number", Validator.validate("Taxi", "abc").amountError)
    }

    @Test fun nanAmount_showsError() {
        assertEquals("Enter a valid number", Validator.validate("Taxi", "NaN").amountError)
    }

    @Test fun zeroAndNegative_showError() {
        assertEquals("Amount must be greater than 0", Validator.validate("Taxi", "0").amountError)
        assertEquals("Amount must be greater than 0", Validator.validate("Taxi", "-5").amountError)
    }

    @Test fun hugeAmount_showsError() {
        assertEquals("Amount is too large", Validator.validate("Taxi", "999999999").amountError)
    }

    @Test fun validAmount_hasNoErrors() {
        val r = Validator.validate("Taxi", "10")
        assertNull(r.titleError)
        assertNull(r.amountError)
    }
}
