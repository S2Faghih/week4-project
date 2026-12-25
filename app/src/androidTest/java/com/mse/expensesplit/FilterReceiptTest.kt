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
 * Receipt filter by payer. The list shows only expenses paid by the selected
 * member, and All shows every expense again. The total and settlements stay
 * based on every expense in the group.
 */
@RunWith(AndroidJUnit4::class)
class FilterReceiptTest {

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun setUp() {
        GroupStore.clear()
    }

    @Test
    fun filterByPayer_showsOnlyThatMembersExpenses() {
        val group = GroupStore.createGroup("Trip")
        val sara = GroupStore.addMember(group.id, "Sara")
        val ali = GroupStore.addMember(group.id, "Ali")
        val nima = GroupStore.addMember(group.id, "Nima")
        GroupStore.addExpense(
            group.id,
            Expense(
                id = "taxi",
                title = "Taxi",
                amount = 90_000L,
                paidById = sara.id,
                participantIds = listOf(sara.id, ali.id, nima.id)
            )
        )
        GroupStore.addExpense(
            group.id,
            Expense(
                id = "dinner",
                title = "Dinner",
                amount = 60_000L,
                paidById = ali.id,
                participantIds = listOf(sara.id, ali.id, nima.id)
            )
        )

        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }

        rule.onNodeWithText("Taxi: 90,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Dinner: 60,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Total: 150,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Nima pays Sara 40,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Nima pays Ali 10,000 tomans").performScrollTo().assertIsDisplayed()

        rule.onNodeWithTag("payerFilter_Sara").performScrollTo().performClick()

        rule.onNodeWithText("Taxi: 90,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Dinner: 60,000 tomans").assertIsNotDisplayed()
        rule.onNodeWithText("Total: 150,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Nima pays Sara 40,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Nima pays Ali 10,000 tomans").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun filterByPayer_allShowsEveryExpenseAgain() {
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
        rule.onNodeWithText("Total: 150,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Ali pays Sara 15,000 tomans").performScrollTo().assertIsDisplayed()

        rule.onNodeWithTag("payerFilter_Ali").performScrollTo().performClick()
        rule.onNodeWithText("Dinner: 60,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Taxi: 90,000 tomans").assertIsNotDisplayed()
        rule.onNodeWithText("Total: 150,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Ali pays Sara 15,000 tomans").performScrollTo().assertIsDisplayed()

        rule.onNodeWithTag("payerFilter_All").performScrollTo().performClick()

        rule.onNodeWithText("Taxi: 90,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Dinner: 60,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Total: 150,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Ali pays Sara 15,000 tomans").performScrollTo().assertIsDisplayed()
    }
}
