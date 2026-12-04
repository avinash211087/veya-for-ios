package com.veya.app.data.seed

import com.veya.app.data.db.entity.CategoryEntity
import com.veya.app.data.db.entity.CategoryKind

object DefaultCategories {
    val all: List<CategoryEntity> = listOf(
        cat("food_dining", "Food & Dining", CategoryKind.Expense, "foodDining", "restaurant", 0),
        cat("groceries", "Groceries", CategoryKind.Expense, "groceries", "cart", 1),
        cat("transport", "Transport", CategoryKind.Expense, "transport", "car", 2),
        cat("shopping", "Shopping", CategoryKind.Expense, "shopping", "bag", 3),
        cat("bills_utilities", "Bills & Utilities", CategoryKind.Expense, "billsUtilities", "bolt", 4),
        cat("entertainment", "Entertainment", CategoryKind.Expense, "entertainment", "film", 5),
        cat("health", "Health", CategoryKind.Expense, "health", "heart", 6),
        cat("travel", "Travel", CategoryKind.Expense, "travel", "plane", 7),
        cat("education", "Education", CategoryKind.Expense, "education", "book", 8),
        cat("investments", "Investments", CategoryKind.Expense, "investments", "chart", 9),
        cat("income", "Income", CategoryKind.Income, "income", "rupee", 10),
        cat("transfers", "Transfers", CategoryKind.Transfer, "transfers", "swap", 11),
        cat("cash_withdrawal", "Cash Withdrawal", CategoryKind.Expense, "cashWithdrawal", "atm", 12),
        cat("uncategorised", "Uncategorised", CategoryKind.Expense, "uncategorised", "dot", 13),
    )

    fun idForName(name: String): String =
        all.first { it.name.equals(name, ignoreCase = true) }.id

    private fun cat(
        id: String,
        name: String,
        kind: CategoryKind,
        colourToken: String,
        icon: String,
        sortOrder: Int,
    ) = CategoryEntity(
        id = id,
        name = name,
        kind = kind,
        colourToken = colourToken,
        icon = icon,
        isDefault = true,
        sortOrder = sortOrder,
    )
}
