package com.veya.app.ui.insights

import java.math.BigDecimal
import java.time.LocalDate

enum class InsightsGrain {
    Month, Quarter, Year, Fy,
}

data class DateRange(
    val start: LocalDate,
    val endInclusive: LocalDate,
    val label: String,
)

data class PeriodBar(
    val label: String,
    val income: BigDecimal,
    val spending: BigDecimal,
)

data class MerchantSpend(
    val merchant: String,
    val amount: BigDecimal,
    val count: Int,
)

data class CategoryDetailState(
    val categoryId: String,
    val name: String,
    val colourToken: String,
    val total: BigDecimal,
    val changeVsLast: BigDecimal,
    val periodBars: List<PeriodBar>,
    val merchants: List<MerchantSpend>,
    val transactions: List<CategoryTxRow>,
)

data class CategoryTxRow(
    val id: String,
    val merchant: String,
    val date: LocalDate,
    val amount: BigDecimal,
)

data class RecapPage1(
    val monthLabel: String,
    val totalSpent: BigDecimal,
    val changeVsPrevious: BigDecimal,
)

data class RecapPage2(
    val categories: List<RecapCategoryBar>,
)

data class RecapCategoryBar(
    val name: String,
    val amount: BigDecimal,
    val colourToken: String,
    val fraction: Float,
)

data class RecapPage3(
    val biggestDayLabel: String,
    val biggestDayAmount: BigDecimal,
    val topMerchant: String,
    val topMerchantCount: Int,
    val savedVsBudget: BigDecimal?,
)

data class InsightsUiState(
    val grain: InsightsGrain = InsightsGrain.Month,
    val anchor: LocalDate = LocalDate.now(),
    val period: DateRange? = null,
    val periodLabel: String = "",
    val hasData: Boolean = false,
    val moneyInOut: List<PeriodBar> = emptyList(),
    val whereTotal: BigDecimal = BigDecimal.ZERO,
    val whereRows: List<WhereCategoryRow> = emptyList(),
    val topMerchants: List<MerchantSpend> = emptyList(),
    val weekdaySpend: List<BigDecimal> = List(7) { BigDecimal.ZERO },
)

data class WhereCategoryRow(
    val categoryId: String,
    val name: String,
    val amount: BigDecimal,
    val colourToken: String,
)
