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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.R
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.SectionHeader
import com.veya.app.ui.components.SecureFlagEffect
import com.veya.app.ui.components.SegmentedControl
import com.veya.app.ui.theme.CategoryTint
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun InsightsRoute(
    onRecap: () -> Unit,
    onCategory: (String) -> Unit,
    viewModel: InsightsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    InsightsScreen(
        state = state,
        onSelectGrain = viewModel::selectGrain,
        onShiftPeriod = viewModel::shiftPeriod,
        onRecap = onRecap,
        onCategory = onCategory,
    )
}

@Composable
fun InsightsScreen(
    state: InsightsUiState,
    onSelectGrain: (Int) -> Unit,
    onShiftPeriod: (Long) -> Unit,
    onRecap: () -> Unit,
    onCategory: (String) -> Unit,
) {
    SecureFlagEffect()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VeyaSpacing.screenHorizontal)
            .padding(bottom = VeyaSpacing.scrollBottomClearance),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .veyaStaggerEnter(0)
                .padding(vertical = VeyaSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = stringResource(R.string.nav_insights), style = VeyaType.largeTitle)
            Text(
                text = "Recap",
                style = VeyaType.section.copy(color = VeyaColors.accent),
                modifier = Modifier.clickable(role = Role.Button, onClick = onRecap),
            )
        }

        if (!state.hasData) {
            Text(
                text = stringResource(R.string.nothing_here_yet),
                style = VeyaType.body.copy(color = VeyaColors.text2),
            )
            return
        }

        SegmentedControl(
            options = listOf("Month", "Quarter", "Year", "FY"),
            selectedIndex = state.grain.ordinal,
            onSelect = onSelectGrain,
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "‹",
                style = VeyaType.title,
                modifier = Modifier
                    .clickable(role = Role.Button) { onShiftPeriod(-1) }
                    .padding(VeyaSpacing.sm),
            )
            Text(text = state.periodLabel, style = VeyaType.section)
            Text(
                text = "›",
                style = VeyaType.title,
                modifier = Modifier
                    .clickable(role = Role.Button) { onShiftPeriod(1) }
                    .padding(VeyaSpacing.sm),
            )
        }
        Spacer(Modifier.height(VeyaSpacing.lg))

        SectionHeader(title = "Money in vs out")
        Text(
            text = "Lime in · brick out",
            style = VeyaType.caption.copy(color = VeyaColors.text3),
        )
        MoneyInOutChart(bars = state.moneyInOut)
        Spacer(Modifier.height(VeyaSpacing.xl))

        SectionHeader(title = "Where it went")
        if (state.whereRows.isEmpty()) {
            Text(
                text = "No spending in this period",
                style = VeyaType.caption.copy(color = VeyaColors.text3),
            )
        } else {
            AmountText(amount = state.whereTotal, kind = AmountKind.Spending, style = VeyaType.title)
            Spacer(Modifier.height(VeyaSpacing.sm))
            state.whereRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onCategory(row.categoryId) }
                        .padding(vertical = VeyaSpacing.sm),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = row.name,
                        style = VeyaType.body.copy(color = CategoryTint.forToken(row.colourToken)),
                    )
                    AmountText(amount = row.amount, kind = AmountKind.Spending, style = VeyaType.body)
                }
            }
        }
        Spacer(Modifier.height(VeyaSpacing.xl))

        SectionHeader(title = "Top merchants")
        if (state.topMerchants.isEmpty()) {
            Text(text = "—", style = VeyaType.caption.copy(color = VeyaColors.text3))
        } else {
            state.topMerchants.forEach { m ->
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
        }
        Spacer(Modifier.height(VeyaSpacing.xl))

        SectionHeader(title = "Spending by day of week")
        val labels = DayOfWeek.entries.map {
            it.getDisplayName(TextStyle.NARROW, Locale.ENGLISH)
        }
        SingleSeriesBarChart(values = state.weekdaySpend, labels = labels)
    }
}
