package com.veya.app.ui.accounts

import com.veya.app.data.db.entity.AccountEntity
import com.veya.app.data.db.entity.TransactionEntity
import com.veya.app.data.math.FinanceMath
import java.math.BigDecimal

data class AccountCard(
    val id: String,
    val name: String,
    val bank: String,
    val typeLabel: String,
    val last4: String?,
    val monogram: String,
    val spent: BigDecimal,
    val received: BigDecimal,
)

object AccountsAggregator {

    fun cards(
        accounts: List<AccountEntity>,
        periodTxs: List<TransactionEntity>,
    ): List<AccountCard> =
        accounts.map { account ->
            val txs = periodTxs.filter { it.accountId == account.id }
            AccountCard(
                id = account.id,
                name = account.name,
                bank = account.bank,
                typeLabel = account.type.name,
                last4 = account.last4,
                monogram = monogram(account.bank.ifBlank { account.name }),
                spent = FinanceMath.spending(txs),
                received = FinanceMath.income(txs),
            )
        }

    fun monogram(bank: String): String {
        val letters = bank.filter { it.isLetter() }
        return when {
            letters.length >= 2 -> letters.take(2).uppercase()
            letters.isNotEmpty() -> letters.uppercase()
            else -> "?"
        }
    }
}
