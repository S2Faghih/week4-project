package com.mse.expensesplit

import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.GroupStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class GroupStoreExpenseTest {

    @Before
    fun setUp() {
        GroupStore.clear()
    }

    @Test
    fun removeExpense_removesOnlyTheSelectedExpense() {
        val group = GroupStore.createGroup("Trip")
        val sara = GroupStore.addMember(group.id, "Sara")
        GroupStore.addExpense(group.id, expense("taxi", "Taxi", 90_000L, sara.id))
        GroupStore.addExpense(group.id, expense("dinner", "Dinner", 60_000L, sara.id))

        GroupStore.removeExpense(group.id, "taxi")

        val saved = GroupStore.groupById(group.id)!!.expenses
        assertEquals(listOf("dinner"), saved.map { it.id })
        assertEquals("Dinner", saved.single().title)
    }

    @Test
    fun updateExpense_replacesTheSameExpense() {
        val group = GroupStore.createGroup("Trip")
        val sara = GroupStore.addMember(group.id, "Sara")
        val ali = GroupStore.addMember(group.id, "Ali")
        GroupStore.addExpense(group.id, expense("taxi", "Taxi", 90_000L, sara.id))
        GroupStore.addExpense(group.id, expense("dinner", "Dinner", 60_000L, ali.id))

        GroupStore.updateExpense(
            group.id,
            expense("taxi", "Bus", 45_000L, ali.id, listOf(ali.id))
        )

        val saved = GroupStore.groupById(group.id)!!.expenses
        assertEquals(listOf("taxi", "dinner"), saved.map { it.id })
        assertEquals("Bus", saved.first().title)
        assertEquals(45_000L, saved.first().amount)
        assertEquals(ali.id, saved.first().paidById)
        assertEquals("Dinner", saved.last().title)
        assertNull(saved.firstOrNull { it.title == "Taxi" })
    }

    private fun expense(
        id: String,
        title: String,
        amount: Long,
        paidById: String,
        participantIds: List<String> = listOf(paidById)
    ) = Expense(
        id = id,
        title = title,
        amount = amount,
        paidById = paidById,
        participantIds = participantIds
    )
}
