package com.veya.app.ui.activity

import com.veya.app.data.db.entity.TxDirection
import com.veya.app.data.db.entity.TxSource
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime

enum class ActivityTypeFilter {
    All, Spent, Received,
}

data class ActivityFilters(
    val accountId: String? = null,
    val categoryIds: Set<String> = emptySet(),
    val type: ActivityTypeFilter = ActivityTypeFilter.All,
    val dateFrom: LocalDate? = null,
    val dateTo: LocalDate? = null,
    val amountMin: BigDecimal? = null,
    val amountMax: BigDecimal? = null,
) {
    val hasSheetFilters: Boolean
        get() = dateFrom != null || dateTo != null || amountMin != null || amountMax != null
}

data class TxListRow(
    val id: String,
    val merchant: String,
    val categoryName: String?,
    val categoryId: String?,
    val accountId: String,
    val accountName: String,
    val date: LocalDate,
    val time: LocalTime?,
    val amount: BigDecimal,
    val isCredit: Boolean,
    val direction: TxDirection,
    val source: TxSource,
    val note: String?,
    val rawNarration: String,
    val isTransfer: Boolean,
    val isExcludedFromStats: Boolean,
)

data class TxDayGroup(
    val date: LocalDate,
    val headerLabel: String,
    val netLabel: String,
    val netIsCredit: Boolean,
    val rows: List<TxListRow>,
)
