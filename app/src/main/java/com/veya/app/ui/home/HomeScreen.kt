package com.veya.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.ui.components.SecureFlagEffect
import com.veya.app.ui.components.VeyaWordmark
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter
import java.math.BigDecimal

@Composable
fun HomeRoute(
    onImport: () -> Unit,
    onAdd: () -> Unit,
    onSeeAllActivity: () -> Unit,
    onOpenTransaction: (String) -> Unit = {},
    onCategoryClick: (String) -> Unit = {},
    onProfile: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onToggleHideAmounts = viewModel::toggleHideAmounts,
        onImport = onImport,
        onAdd = onAdd,
        onSeeAllActivity = onSeeAllActivity,
        onOpenTransaction = onOpenTransaction,
        onCategoryClick = onCategoryClick,
        onProfile = onProfile,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onToggleHideAmounts: () -> Unit,
    onImport: () -> Unit,
    onAdd: () -> Unit,
    onSeeAllActivity: () -> Unit,
    onOpenTransaction: (String) -> Unit = {},
    onCategoryClick: (String) -> Unit = {},
    onProfile: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    SecureFlagEffect()
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VeyaSpacing.screenHorizontal)
            .padding(bottom = VeyaSpacing.scrollBottomClearance),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = VeyaSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val initial = state.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(VeyaSizes.touchTarget)
                    .clip(CircleShape)
                    .background(VeyaColors.surfaceRaised)
                    .semantics { contentDescription = "Profile" }
                    .clickable(role = Role.Button, onClick = onProfile),
            ) {
                Text(text = initial, style = VeyaType.section)
            }
            VeyaWordmark()
            IconButton(
                onClick = onToggleHideAmounts,
                modifier = Modifier.size(VeyaSizes.touchTarget),
            ) {
                Icon(
                    imageVector = if (state.hideAmounts) {
                        Icons.Outlined.VisibilityOff
                    } else {
                        Icons.Outlined.Visibility
                    },
                    contentDescription = if (state.hideAmounts) "Show amounts" else "Hide amounts",
                    tint = VeyaColors.text,
                )
            }
        }

        Text(
            text = state.dateLabel,
            style = VeyaType.caption,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Text(
            text = state.greeting,
            style = VeyaType.title,
            modifier = Modifier
                .veyaStaggerEnter(1)
                .padding(bottom = VeyaSpacing.lg),
        )

        if (!state.hasTransactions) {
            Box(modifier = Modifier.veyaStaggerEnter(2)) {
                HomeEmptyCard(onImport = onImport, onAdd = onAdd)
            }
        } else {
            state.hero?.let {
                Box(modifier = Modifier.veyaStaggerEnter(2)) {
                    HomeHeroCard(hero = it)
                }
                Spacer(Modifier.height(VeyaSpacing.md))
            }
            Box(modifier = Modifier.veyaStaggerEnter(3)) {
                HomeWeekAndSubscriptions(
                    week = state.week,
                    subscriptions = state.subscriptions,
                )
            }
            state.whereItWent?.let { section ->
                Spacer(Modifier.height(VeyaSpacing.xl))
                Box(modifier = Modifier.veyaStaggerEnter(4)) {
                    HomeWhereItWent(section = section, onCategoryClick = onCategoryClick)
                }
            }
            if (state.recent.isNotEmpty()) {
                Spacer(Modifier.height(VeyaSpacing.xl))
                Box(modifier = Modifier.veyaStaggerEnter(5)) {
                    HomeRecent(
                        recent = state.recent,
                        onSeeAll = onSeeAllActivity,
                        onOpenTransaction = onOpenTransaction,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun HomeEmptyPreview() {
    VeyaPreview {
        HomeScreen(
            state = HomeUiState(
                name = "Avinash",
                dateLabel = "Sunday, 1 November",
                greeting = "Morning, Avinash",
                hideAmounts = false,
                hasTransactions = false,
            ),
            onToggleHideAmounts = {},
            onImport = {},
            onAdd = {},
            onSeeAllActivity = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun HomeFilledPreview() {
    VeyaPreview {
        HomeScreen(
            state = HomeUiState(
                name = "Avinash",
                dateLabel = "Sunday, 1 November",
                greeting = "Morning, Avinash",
                hasTransactions = true,
                hero = HeroSection(
                    safeToSpend = BigDecimal("1000.00"),
                    periodLabel = "November",
                    spent = BigDecimal("5036.00"),
                    budget = BigDecimal("30000.00"),
                    daysToPaydayLabel = "30 days",
                    accountsLine = "HDFC Savings ••4821",
                ),
                week = WeekSection(
                    spent = BigDecimal("1129.00"),
                    daily = listOf(
                        BigDecimal.ZERO, BigDecimal("349"), BigDecimal("612"),
                        BigDecimal.ZERO, BigDecimal("168"), BigDecimal.ZERO, BigDecimal.ZERO,
                    ),
                    changeVsLastWeek = BigDecimal("500.00"),
                ),
                subscriptions = SubscriptionsSection(
                    monthlyTotal = BigDecimal("768.00"),
                    brands = listOf("Netflix", "Spotify"),
                    nextDueLabel = "Netflix due 4 Nov",
                ),
                whereItWent = WhereItWentSection(
                    total = BigDecimal("5036.00"),
                    rows = listOf(
                        CategorySpendRow("bills", "Bills & Utilities", BigDecimal("1840"), BigDecimal("36.5"), "billsUtilities"),
                        CategorySpendRow("shopping", "Shopping", BigDecimal("1299"), BigDecimal("25.8"), "shopping"),
                    ),
                ),
                recent = listOf(
                    RecentTx("1", "Swiggy", "Food & Dining", BigDecimal("349"), false, java.time.LocalDate.of(2026, 11, 2), null),
                ),
            ),
            onToggleHideAmounts = {},
            onImport = {},
            onAdd = {},
            onSeeAllActivity = {},
        )
    }
}
