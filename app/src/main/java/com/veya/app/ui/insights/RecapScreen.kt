package com.veya.app.ui.insights

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.ui.components.AmountKind
import com.veya.app.ui.components.AmountText
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecureFlagEffect
import com.veya.app.ui.money.moneyLabelOrHidden
import com.veya.app.ui.theme.CategoryTint
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun RecapRoute(
    onClose: () -> Unit,
    viewModel: RecapViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RecapScreen(state = state, onClose = onClose)
}

@Composable
fun RecapScreen(
    state: RecapUiState,
    onClose: () -> Unit,
) {
    SecureFlagEffect()
    val context = LocalContext.current
    val ui = LocalVeyaUi.current
    val animations = ui.animationsEnabled
    val hideAmounts = ui.hideAmounts
    var page by remember { mutableIntStateOf(0) }
    var drag by remember { mutableFloatStateOf(0f) }
    val dragAnim by animateFloatAsState(targetValue = drag, label = "recap-drag")

    val gradient = Brush.linearGradient(
        colors = listOf(
            VeyaColors.bg,
            VeyaColors.surface.copy(alpha = 0.95f),
            VeyaColors.surfaceRaised.copy(alpha = 0.9f),
            VeyaColors.bg,
        ),
        start = Offset(0f, 0f),
        end = Offset(900f, 1600f),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .statusBarsPadding()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (drag > 120f) onClose()
                        drag = 0f
                    },
                    onVerticalDrag = { _, amount ->
                        if (amount > 0) drag += amount
                    },
                )
            }
            .clickable(role = Role.Button) {
                if (page < 2) page++
            }
            .padding(VeyaSpacing.screenHorizontal),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = VeyaSpacing.xl + if (animations) (dragAnim / 3f).dp else 0.dp,
                ),
        ) {
            Text(
                text = "Swipe down to close · tap to advance",
                style = VeyaType.caption.copy(color = VeyaColors.text3),
            )
            Spacer(Modifier.height(VeyaSpacing.xl))
            when (page) {
                0 -> RecapPageOne(state.page1)
                1 -> RecapPageTwo(state.page2)
                else -> RecapPageThree(
                    page = state.page3,
                    onShare = {
                        RecapShare.sharePicture(
                            context = context,
                            state = state,
                            hideAmounts = hideAmounts,
                        )
                    },
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "${page + 1} / 3",
                style = VeyaType.caption.copy(color = VeyaColors.text3),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.height(VeyaSpacing.lg))
        }
    }
}

@Composable
private fun RecapPageOne(page: RecapPage1?) {
    if (page == null) return
    Text(text = "${page.monthLabel} in one number", style = VeyaType.title)
    Spacer(Modifier.height(VeyaSpacing.lg))
    AmountText(amount = page.totalSpent, kind = AmountKind.Spending, style = VeyaType.heroAmount, animate = true)
    Spacer(Modifier.height(VeyaSpacing.md))
    val change = page.changeVsPrevious
    val changeMoney = moneyLabelOrHidden(change.abs())
    val label = when {
        change.signum() > 0 -> "↑ $changeMoney more than last month"
        change.signum() < 0 -> "↓ $changeMoney less than last month"
        else -> "Same as last month"
    }
    Text(text = label, style = VeyaType.body.copy(color = VeyaColors.text2))
}

@Composable
private fun RecapPageTwo(page: RecapPage2?) {
    if (page == null) return
    Text(text = "Where it went", style = VeyaType.title)
    Spacer(Modifier.height(VeyaSpacing.lg))
    page.categories.forEach { bar ->
        Text(
            text = bar.name,
            style = VeyaType.section.copy(color = CategoryTint.forToken(bar.colourToken)),
        )
        Spacer(Modifier.height(VeyaSpacing.xs))
        Box(
            modifier = Modifier
                .fillMaxWidth(bar.fraction.coerceIn(0.08f, 1f))
                .height(VeyaSpacing.xl)
                .background(CategoryTint.forToken(bar.colourToken).copy(alpha = 0.85f)),
        )
        AmountText(amount = bar.amount, kind = AmountKind.Spending, style = VeyaType.body)
        Spacer(Modifier.height(VeyaSpacing.md))
    }
}

@Composable
private fun RecapPageThree(
    page: RecapPage3?,
    onShare: () -> Unit,
) {
    if (page == null) return
    Text(text = "Your month", style = VeyaType.title)
    Spacer(Modifier.height(VeyaSpacing.lg))
    Text(text = "Biggest day", style = VeyaType.caption.copy(color = VeyaColors.text3))
    Text(text = page.biggestDayLabel, style = VeyaType.section)
    AmountText(amount = page.biggestDayAmount, kind = AmountKind.Spending, style = VeyaType.body)
    Spacer(Modifier.height(VeyaSpacing.md))
    Text(text = "Most visited", style = VeyaType.caption.copy(color = VeyaColors.text3))
    Text(text = page.topMerchant, style = VeyaType.section)
    Text(
        text = "${page.topMerchantCount} visits",
        style = VeyaType.caption.copy(color = VeyaColors.text2),
    )
    Spacer(Modifier.height(VeyaSpacing.md))
    page.savedVsBudget?.let { saved ->
        Text(text = "vs budget", style = VeyaType.caption.copy(color = VeyaColors.text3))
        val money = moneyLabelOrHidden(saved.abs())
        val label = if (saved.signum() >= 0) {
            "$money under budget"
        } else {
            "$money over budget"
        }
        Text(text = label, style = VeyaType.section)
    }
    Spacer(Modifier.height(VeyaSpacing.xl))
    PrimaryButton(label = "Share", onClick = onShare)
}
