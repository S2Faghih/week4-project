package com.mse.expensesplit

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
 * Delete with confirmation on the receipt. Each expense card exposes a delete
 * control; confirming removes only that expense, and canceling leaves it.
 */
@RunWith(AndroidJUnit4::class)
class DeleteExpenseTest {

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun setUp() {
        GroupStore.clear()
    }

    @Test
    fun deleteExpense_confirmRemovesOnlyTheSelectedExpense() {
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

        rule.onNodeWithText("Taxi: 90,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Dinner: 60,000 tomans").performScrollTo().assertIsDisplayed()

        rule.onNodeWithTag("deleteExpense_taxi").performScrollTo().performClick()

        rule.onNodeWithTag("deleteConfirm").assertIsDisplayed()
        rule.onNodeWithTag("deleteCancel").assertIsDisplayed()
        rule.onNodeWithText("Dinner: 60,000 tomans").assertIsDisplayed()

        rule.onNodeWithTag("deleteConfirm").performClick()

        rule.onNodeWithText("Taxi: 90,000 tomans").assertIsNotDisplayed()
        rule.onNodeWithText("Dinner: 60,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Total: 60,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithTag("deleteConfirm").assertIsNotDisplayed()
    }

    @Test
    fun deleteExpense_cancelKeepsTheExpense() {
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

        rule.onNodeWithTag("deleteExpense_taxi").performScrollTo().performClick()
        rule.onNodeWithTag("deleteConfirm").assertIsDisplayed()

        rule.onNodeWithTag("deleteCancel").performClick()

        rule.onNodeWithTag("deleteConfirm").assertIsNotDisplayed()
        rule.onNodeWithText("Taxi: 90,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Total: 90,000 tomans").performScrollTo().assertIsDisplayed()
    }
}
