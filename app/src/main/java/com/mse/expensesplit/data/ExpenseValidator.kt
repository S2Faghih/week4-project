package com.mse.expensesplit.data

data class ExpenseErrors(
    val title: String? = null,
    val amount: String? = null,
    val payer: String? = null,
    val participants: String? = null
)

object ExpenseValidator {
    fun validate(
        title: String,
        amountText: String,
        payerId: String?,
        participantIds: List<String>,
        members: List<Member>
    ): ExpenseErrors {
        val titleError = if (title.isBlank()) "Enter a title." else null
        val amount = amountText.toLongOrNull()
        val amountError = if (amount == null || amount <= 0) {
            "The amount must be more than zero."
        } else {
            null
        }
        val memberIds = members.map { it.id }.toSet()
        val participantsError = if (participantIds.none { it in memberIds }) {
            "Choose at least one participant."
        } else {
            null
        }
        return ExpenseErrors(
            title = titleError,
            amount = amountError,
            participants = participantsError
        )
    }
}