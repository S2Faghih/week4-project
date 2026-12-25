package com.mse.expensesplit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Editing an existing expense. Selecting a receipt row fills the form in
 * Edit Expense mode. Saving changed values updates that expense, saving the
 * same values reports no change, and cancel leaves the receipt as it was.
 */
@RunWith(AndroidJUnit4::class)
class EditExpenseTest {

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun setUp() {
        GroupStore.clear()
    }

    @Test
    fun editExpense_selectFillsTheFormAndSaveUpdatesTheSameExpense() {
        val group = GroupStore.createGroup("Trip")
        val sara = GroupStore.addMember(group.id, "Sara")
        val ali = GroupStore.addMember(group.id, "Ali")
        GroupStore.addExpense(
            group.id,
            Expense(
                id = "taxi",
                title = "Taxi",
                amount = 90_000L,
                paidById = sara.id,
                participantIds = listOf(sara.id, ali.id)
            )
        )
        GroupStore.addExpense(
            group.id,
            Expense(
                id = "dinner",
                title = "Dinner",
                amount = 60_000L,
                paidById = ali.id,
                participantIds = listOf(sara.id, ali.id)
            )
        )

        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }

        rule.onNodeWithTag("editExpense_taxi").performScrollTo().performClick()

        rule.onNodeWithText("Edit Expense").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("expenseTitle").assertTextContains("Taxi")
        rule.onNodeWithTag("expenseAmount").assertTextContains("90000")
        rule.onNodeWithTag("payer").assertTextContains("Sara")

        rule.onNodeWithTag("expenseTitle").performTextReplacement("Bus")
        rule.onNodeWithTag("expenseAmount").performTextReplacement("45000")
        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()

        rule.onNodeWithTag("editMessage").assertIsDisplayed()
        rule.onNodeWithText("Expense updated.").assertIsDisplayed()
        rule.onNodeWithText("Bus: 45,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Taxi: 90,000 tomans").assertIsNotDisplayed()
        rule.onNodeWithText("Dinner: 60,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Total: 105,000 tomans").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun editExpense_savingUnchangedValuesShowsNoChangeMessage() {
        val group = GroupStore.createGroup("Trip")
        val sara = GroupStore.addMember(group.id, "Sara")
        GroupStore.addExpense(
            group.id,
            Expense(
                id = "taxi",
                title = "Taxi",
                amount = 90_000L,
                paidById = sara.id,
                participantIds = listOf(sara.id)
            )
        )

        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }

        rule.onNodeWithTag("editExpense_taxi").performScrollTo().performClick()
        rule.onNodeWithText("Edit Expense").performScrollTo().assertIsDisplayed()

        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()

        rule.onNodeWithTag("editMessage").assertIsDisplayed()
        rule.onNodeWithText("No changes to save.").assertIsDisplayed()
        rule.onNodeWithText("Expense updated.").assertIsNotDisplayed()
        rule.onNodeWithText("Taxi: 90,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Total: 90,000 tomans").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun editExpense_cancelLeavesTheExpenseUnchanged() {
        val group = GroupStore.createGroup("Trip")
        val sara = GroupStore.addMember(group.id, "Sara")
        GroupStore.addExpense(
            group.id,
            Expense(
                id = "taxi",
                title = "Taxi",
                amount = 90_000L,
                paidById = sara.id,
                participantIds = listOf(sara.id)
            )
        )

        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }

        rule.onNodeWithTag("editExpense_taxi").performScrollTo().performClick()
        rule.onNodeWithText("Edit Expense").performScrollTo().assertIsDisplayed()

        rule.onNodeWithTag("expenseTitle").performTextReplacement("Bus")
        rule.onNodeWithTag("cancelEdit").performScrollTo().performClick()

        rule.onNodeWithText("Edit Expense").assertIsNotDisplayed()
        rule.onNodeWithText("Add expense").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Taxi: 90,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Bus: 90,000 tomans").assertIsNotDisplayed()
        rule.onNodeWithText("Total: 90,000 tomans").performScrollTo().assertIsDisplayed()
    }
}
