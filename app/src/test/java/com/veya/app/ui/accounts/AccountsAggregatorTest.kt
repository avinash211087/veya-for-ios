package com.veya.app.ui.accounts

import com.veya.app.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal
import java.time.YearMonth

class AccountsAggregatorTest {

    @Test
    fun periodTotalsFromStoredTxs() {
        val account = SampleData.account()
        val txs = SampleData.transactions(anchorMonth = YearMonth.of(2026, 11))
            .filter { it.date.year == 2026 && it.date.monthValue == 11 }
        val cards = AccountsAggregator.cards(listOf(account), txs)
        assertEquals(1, cards.size)
        assertEquals("HD", cards.first().monogram)
        assertEquals(BigDecimal("5036.00"), cards.first().spent)
        assertEquals(BigDecimal("45000.00"), cards.first().received)
    }

    @Test
    fun monogramUsesBankLetters() {
        assertEquals("HD", AccountsAggregator.monogram("HDFC"))
        assertEquals("SB", AccountsAggregator.monogram("SBI"))
        assertEquals("X", AccountsAggregator.monogram("X"))
    }
}
