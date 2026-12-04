package com.veya.app.data.db.entity

enum class AccountType {
    Savings, Current, Credit, Wallet, Cash, Upi,
}

enum class CategoryKind {
    Expense, Income, Transfer,
}

enum class TxDirection {
    Debit, Credit,
}

enum class TxSource {
    Manual, Statement, Share, Voice,
}

enum class ImportBatchStatus {
    Pending, Complete, Undone,
}

enum class BillCadence {
    Monthly, Quarterly, Yearly,
}

enum class AutoLockDelay {
    Immediately,
    OneMinute,
    FiveMinutes,
    FifteenMinutes,
}
