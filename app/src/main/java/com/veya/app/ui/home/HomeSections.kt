package com.veya.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.MerchantMonogram
import com.veya.app.ui.components.MetallicCard
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.components.SectionHeader
import com.veya.app.ui.components.VCard
import com.veya.app.ui.components.VProgressBar
import com.veya.app.ui.theme.CategoryTint
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter
import java.math.BigDecimal
import java.math.RoundingMode

@Composable
fun HomeHeroCard(hero: HeroSection) {
    MetallicCard {
        Column {
            Text(
                text = "Safe to spend today",
                style = VeyaType.caption.copy(color = VeyaColors.text2),
            )
            Box(
                modifier = Modifier
                    .padding(top = VeyaSpacing.xs)
                    .clip(RoundedCornerShape(VeyaRadius.pill))
                    .background(VeyaColors.surfaceRaised.copy(alpha = 0.7f))
                    .padding(horizontal = VeyaSpacing.sm, vertical = VeyaSpacing.xxs),
            ) {
                Text(text = hero.periodLabel, style = VeyaType.micro.copy(color = VeyaColors.text))
            }
            AmountText(
                amount = hero.safeToSpend,
                kind = AmountKind.Spending,
                style = VeyaType.heroAmount,
                animate = true,
                modifier = Modifier.padding(top = VeyaSpacing.sm),
            )
            VProgressBar(
                spent = hero.spent,
                budget = hero.budget,
                modifier = Modifier.padding(top = VeyaSpacing.md),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = VeyaSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                HeroStat(label = "Spent") {
                    AmountText(amount = hero.spent, style = VeyaType.section)
                }
                HeroStat(label = "Budget") {
                    AmountText(amount = hero.budget, style = VeyaType.section)
                }
                HeroStat(label = "Payday") {
                    Text(text = hero.daysToPaydayLabel, style = VeyaType.section)
                }
            }
            Text(
                text = hero.accountsLine,
                style = VeyaType.micro,
                modifier = Modifier.padding(top = VeyaSpacing.sm),
            )
        }
    }
}

@Composable
private fun HeroStat(label: String, content: @Composable () -> Unit) {
    Column {
        Text(text = label, style = VeyaType.micro)
        content()
    }
}

@Composable
fun HomeWeekAndSubscriptions(
    week: WeekSection?,
    subscriptions: SubscriptionsSection?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.sm),
    ) {
        if (week != null) {
            VCard(modifier = Modifier.weight(1f)) {
                Column {
                    Text(text = "Spent this week", style = VeyaType.caption)
                    AmountText(
                        amount = week.spent,
                        style = VeyaType.section,
                        modifier = Modifier.padding(top = VeyaSpacing.xs),
                    )
                    WeekMiniChart(
                        daily = week.daily,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = VeyaSpacing.sm)
                            .height(28.dp),
                    )
                    Text(
                        text = HomeAggregator.weekChangeLabel(week.changeVsLastWeek),
                        style = VeyaType.micro,
                        modifier = Modifier.padding(top = VeyaSpacing.xs),
                    )
                }
            }
        }
        VCard(modifier = Modifier.weight(1f)) {
            Column {
                Text(text = "Subscriptions", style = VeyaType.caption)
                if (subscriptions == null) {
                    Text(
                        text = "None yet",
                        style = VeyaType.body.copy(color = VeyaColors.text3),
                        modifier = Modifier.padding(top = VeyaSpacing.sm),
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.padding(top = VeyaSpacing.xs),
                    ) {
                        AmountText(amount = subscriptions.monthlyTotal, style = VeyaType.section)
                        Text(
                            text = "/mo",
                            style = VeyaType.micro,
                            modifier = Modifier.padding(start = 2.dp, bottom = 2.dp),
                        )
                    }
                    OverlappingMonograms(
                        names = subscriptions.brands,
                        modifier = Modifier.padding(top = VeyaSpacing.sm),
                    )
                    subscriptions.nextDueLabel?.let { label ->
                        Text(
                            text = label,
                            style = VeyaType.micro,
                            modifier = Modifier.padding(top = VeyaSpacing.xs),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekMiniChart(
    daily: List<BigDecimal>,
    modifier: Modifier = Modifier,
) {
    val max = daily.maxOrNull()?.takeIf { it.signum() > 0 } ?: BigDecimal.ONE
    Canvas(modifier = modifier) {
        val slot = size.width / daily.size.coerceAtLeast(1)
        val barWidth = slot / 2f
        daily.forEachIndexed { index, value ->
            val ratio = value.divide(max, 4, RoundingMode.HALF_UP).toFloat().coerceIn(0f, 1f)
            val h = (size.height * ratio).coerceAtLeast(2.dp.toPx())
            val x = index * slot + (slot - barWidth) / 2f
            drawRoundRect(
                color = VeyaColors.accent.copy(alpha = 0.85f),
                topLeft = Offset(x, size.height - h),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}

@Composable
private fun OverlappingMonograms(
    names: List<String>,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.height(32.dp)) {
        names.take(4).forEachIndexed { index, name ->
            MerchantMonogram(
                merchant = name,
                size = 28.dp,
                modifier = Modifier.offset(x = (index * 18).dp),
            )
        }
    }
}

@Composable
fun HomeWhereItWent(
    section: WhereItWentSection,
    onCategoryClick: (String) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(title = "Where it went")
        Spacer(Modifier.height(VeyaSpacing.sm))
        CategorySegmentBar(rows = section.rows)
        Spacer(Modifier.height(VeyaSpacing.sm))
        section.rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(role = Role.Button) { onCategoryClick(row.categoryId) }
                    .padding(vertical = VeyaSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(modifier = Modifier.size(8.dp)) {
                    drawCircle(color = CategoryTint.forToken(row.colourToken))
                }
                Text(
                    text = row.name,
                    style = VeyaType.body,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = VeyaSpacing.sm),
                )
                AmountText(amount = row.amount, style = VeyaType.amount)
                Text(
                    text = "${row.percent.stripTrailingZeros().toPlainString()}%",
                    style = VeyaType.caption,
                    modifier = Modifier
                        .width(52.dp)
                        .padding(start = VeyaSpacing.xs),
                )
            }
        }
    }
}

@Composable
private fun CategorySegmentBar(rows: List<CategorySpendRow>) {
    val total = rows.fold(BigDecimal.ZERO) { acc, row -> acc + row.amount }
    if (total.signum() <= 0) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(VeyaRadius.pill))
            .background(VeyaColors.surfaceRaised),
    ) {
        rows.forEach { row ->
            val weight = row.amount.divide(total, 4, RoundingMode.HALF_UP).toFloat()
                .coerceAtLeast(0.02f)
            Box(
                modifier = Modifier
                    .weight(weight)
                    .fillMaxHeight()
                    .background(CategoryTint.forToken(row.colourToken)),
            )
        }
    }
}

@Composable
fun HomeRecent(
    recent: List<RecentTx>,
    onSeeAll: () -> Unit,
    onOpenTransaction: (String) -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        SectionHeader(
            title = "Recent",
            rightLabel = "See all",
            onRightClick = onSeeAll,
        )
        recent.forEach { tx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenTransaction(tx.id) }
                    .padding(vertical = VeyaSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MerchantMonogram(
                    merchant = tx.merchant,
                    categoryName = tx.categoryName,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = VeyaSpacing.sm),
                ) {
                    Text(text = tx.merchant, style = VeyaType.body)
                    Text(
                        text = listOfNotNull(tx.categoryName, tx.time?.toString()?.take(5))
                            .joinToString(" · ")
                            .ifBlank { tx.date.toString() },
                        style = VeyaType.caption,
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    if (!tx.isCredit) {
                        Text(text = "−", style = VeyaType.amount)
                    }
                    AmountText(
                        amount = tx.amount,
                        kind = if (tx.isCredit) AmountKind.Income else AmountKind.Spending,
                        style = VeyaType.amount,
                    )
                }
            }
        }
    }
}

@Composable
fun HomeEmptyCard(
    onImport: () -> Unit,
    onAdd: () -> Unit,
) {
    VCard(modifier = Modifier.fillMaxWidth().veyaStaggerEnter(0)) {
        Column {
            Text(
                text = "Nothing here yet",
                style = VeyaType.section,
                modifier = Modifier.veyaStaggerEnter(1),
            )
            Text(
                text = "Import a statement or add a transaction to see your day.",
                style = VeyaType.caption,
                modifier = Modifier
                    .padding(top = VeyaSpacing.xs, bottom = VeyaSpacing.md)
                    .veyaStaggerEnter(2),
            )
            PrimaryButton(
                label = "Import a statement",
                onClick = onImport,
                modifier = Modifier.veyaStaggerEnter(3),
            )
            Spacer(Modifier.height(VeyaSpacing.sm))
            SecondaryButton(
                label = "Add manually",
                onClick = onAdd,
                modifier = Modifier.veyaStaggerEnter(4),
            )
        }
    }
}
