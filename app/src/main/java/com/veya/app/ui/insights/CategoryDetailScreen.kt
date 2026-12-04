package com.veya.app.ui.insights

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.data.money.MoneyFormat
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.components.SectionHeader
import com.veya.app.ui.components.SecureFlagEffect
import com.veya.app.ui.theme.CategoryTint
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun CategoryDetailRoute(
    onBack: () -> Unit,
    onOpenTransaction: (String) -> Unit,
    viewModel: CategoryDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CategoryDetailScreen(
        state = state,
        onBack = onBack,
        onOpenTransaction = onOpenTransaction,
    )
}

@Composable
fun CategoryDetailScreen(
    state: CategoryDetailState,
    onBack: () -> Unit,
    onOpenTransaction: (String) -> Unit,
) {
    SecureFlagEffect()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VeyaSpacing.screenHorizontal)
            .padding(bottom = VeyaSpacing.xl),
    ) {
        SecondaryButton(label = "Back", onClick = onBack)
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(
            text = state.name,
            style = VeyaType.largeTitle.copy(color = CategoryTint.forToken(state.colourToken)),
        )
        AmountText(amount = state.total, kind = AmountKind.Spending, style = VeyaType.heroAmount)
        val change = state.changeVsLast
        val changeLabel = when {
            change.signum() > 0 -> "↑ ${MoneyFormat.formatInrWithSymbol(change)} vs last period"
            change.signum() < 0 -> "↓ ${MoneyFormat.formatInrWithSymbol(change.abs())} vs last period"
            else -> "Same as last period"
        }
        Text(text = changeLabel, style = VeyaType.caption.copy(color = VeyaColors.text2))
        Spacer(Modifier.height(VeyaSpacing.lg))
        SectionHeader(title = "Last 6 periods")
        SingleSeriesBarChart(
            values = state.periodBars.map { it.spending },
            labels = state.periodBars.map { it.label },
            color = CategoryTint.forToken(state.colourToken),
        )
        Spacer(Modifier.height(VeyaSpacing.xl))
        SectionHeader(title = "Merchants")
        state.merchants.forEach { m ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = VeyaSpacing.xs),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = m.merchant, style = VeyaType.body)
                    Text(
                        text = "${m.count} payments",
                        style = VeyaType.caption.copy(color = VeyaColors.text3),
                    )
                }
                AmountText(amount = m.amount, kind = AmountKind.Spending, style = VeyaType.body)
            }
        }
        Spacer(Modifier.height(VeyaSpacing.xl))
        SectionHeader(title = "Transactions")
        state.transactions.forEach { tx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onOpenTransaction(tx.id) }
                    .padding(vertical = VeyaSpacing.sm),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = tx.merchant, style = VeyaType.body)
                    Text(
                        text = tx.date.toString(),
                        style = VeyaType.caption.copy(color = VeyaColors.text3),
                    )
                }
                AmountText(amount = tx.amount, kind = AmountKind.Spending, style = VeyaType.body)
            }
        }
    }
}
