package com.mse.expensesplit

import com.mse.expensesplit.data.ExpenseValidator
import com.mse.expensesplit.data.Member
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class IncompleteExpenseValidationTest {

    private val sara = Member(id = "sara", name = "Sara")

    @Test
    fun validate_blankTitle_returnsTitleError() {
        val errors = ExpenseValidator.validate(
            title = "   ",
            amountText = "90000",
            payerId = sara.id,
            participantIds = listOf(sara.id),
            members = listOf(sara)
        )

        assertNotNull(errors.title)
        assertNull(errors.amount)
        assertNull(errors.payer)
        assertNull(errors.participants)
    }
}
