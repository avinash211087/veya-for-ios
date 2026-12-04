package com.veya.app.ui.money

import com.veya.app.data.money.MoneyFormat
import java.math.BigDecimal

/** UI-facing wrappers over [MoneyFormat]. */
fun formatInr(amount: BigDecimal, showDecimals: Boolean = true): String =
    MoneyFormat.formatInr(amount, showDecimals)

fun formatInrWithSymbol(amount: BigDecimal, showDecimals: Boolean = true): String =
    MoneyFormat.formatInrWithSymbol(amount, showDecimals)

fun parseInr(raw: String): BigDecimal? = MoneyFormat.parseAmountOnly(raw)
