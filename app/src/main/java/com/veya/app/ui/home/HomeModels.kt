package com.veya.app.ui.home

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime

data class HomeUiState(
    val name: String = "",
    val dateLabel: String = "",
    val greeting: String = "",
    val hideAmounts: Boolean = false,
    val hasTransactions: Boolean = false,
    val hero: HeroSection? = null,
    val week: WeekSection? = null,
    val subscriptions: SubscriptionsSection? = null,
    val whereItWent: WhereItWentSection? = null,
    val recent: List<RecentTx> = emptyList(),
)

data class HeroSection(
    val safeToSpend: BigDecimal,
    val periodLabel: String,
    val spent: BigDecimal,
    val budget: BigDecimal,
    val daysToPaydayLabel: String,
    val accountsLine: String,
)

data class WeekSection(
    val spent: BigDecimal,
    /** Seven daily spending totals, oldest → newest (Mon… or last 7 calendar days). */
    val daily: List<BigDecimal>,
    val changeVsLastWeek: BigDecimal,
)

data class SubscriptionsSection(
    val monthlyTotal: BigDecimal,
    val brands: List<String>,
    val nextDueLabel: String?,
)

data class WhereItWentSection(
    val total: BigDecimal,
    val rows: List<CategorySpendRow>,
)

data class CategorySpendRow(
    val categoryId: String,
    val name: String,
    val amount: BigDecimal,
    val percent: BigDecimal,
    val colourToken: String,
)

data class RecentTx(
    val id: String,
    val merchant: String,
    val categoryName: String?,
    val amount: BigDecimal,
    val isCredit: Boolean,
    val date: LocalDate,
    val time: LocalTime?,
)
