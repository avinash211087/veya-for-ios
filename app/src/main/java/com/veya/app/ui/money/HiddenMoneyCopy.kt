package com.veya.app.ui.money

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.veya.app.R
import com.veya.app.data.money.MoneyFormat
import com.veya.app.ui.theme.LocalVeyaUi
import java.math.BigDecimal

/** Formats an amount for inline copy, or returns the hidden placeholder when blur is on. */
@Composable
fun moneyLabelOrHidden(amount: BigDecimal): String {
    return if (LocalVeyaUi.current.hideAmounts) {
        stringResource(R.string.amount_hidden)
    } else {
        MoneyFormat.formatInrWithSymbol(amount)
    }
}
