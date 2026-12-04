package com.veya.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.R
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.VCard
import com.veya.app.ui.components.VeyaWordmark
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaMotion

@Composable
fun OnboardingRoute(
    onFinished: (OnboardingChoice) -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    OnboardingScreen(
        state = state,
        onWelcomeNext = viewModel::goWelcomeNext,
        onNameChange = viewModel::onNameChange,
        onPaydayDelta = viewModel::onPaydayChange,
        onBudgetChange = viewModel::onBudgetChange,
        onAboutNext = { viewModel.goAboutNext() },
        onChoice = { choice -> viewModel.finish(choice, onFinished) },
    )
}

@Composable
fun OnboardingScreen(
    state: OnboardingUiState,
    onWelcomeNext: () -> Unit,
    onNameChange: (String) -> Unit,
    onPaydayDelta: (Int) -> Unit,
    onBudgetChange: (String) -> Unit,
    onAboutNext: () -> Unit,
    onChoice: (OnboardingChoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    val animations = LocalVeyaUi.current.animationsEnabled
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VeyaColors.bg)
            .padding(horizontal = VeyaSpacing.screenHorizontal, vertical = VeyaSpacing.xl),
    ) {
        AnimatedContent(
            targetState = state.step,
            transitionSpec = {
                if (!animations) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    (
                        fadeIn(tween(VeyaMotion.enterMs)) +
                            slideInHorizontally(tween(VeyaMotion.enterMs)) { it / 16 }
                        ) togetherWith (
                        fadeOut(tween(VeyaMotion.exitMs)) +
                            slideOutHorizontally(tween(VeyaMotion.exitMs)) { -it / 20 }
                        )
                }
            },
            label = "onboardingStep",
        ) { step ->
            when (step) {
                OnboardingStep.Welcome -> WelcomeStep(onWelcomeNext)
                OnboardingStep.AboutYou -> AboutYouStep(
                    state = state,
                    onNameChange = onNameChange,
                    onPaydayDelta = onPaydayDelta,
                    onBudgetChange = onBudgetChange,
                    onAboutNext = onAboutNext,
                )
                OnboardingStep.GetStarted -> GetStartedStep(
                    busy = state.busy,
                    onChoice = onChoice,
                )
            }
        }
    }
}

@Composable
private fun WelcomeStep(onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.veyaStaggerEnter(0)) {
            VeyaWordmark()
        }
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(
            text = stringResource(R.string.onboarding_tagline),
            style = VeyaType.body.copy(color = VeyaColors.text2),
            modifier = Modifier.veyaStaggerEnter(1),
        )
        Spacer(Modifier.height(VeyaSpacing.xxl))
        Box(modifier = Modifier.veyaStaggerEnter(2)) {
            PrimaryButton(
                label = stringResource(R.string.get_started),
                onClick = onNext,
            )
        }
    }
}

@Composable
private fun AboutYouStep(
    state: OnboardingUiState,
    onNameChange: (String) -> Unit,
    onPaydayDelta: (Int) -> Unit,
    onBudgetChange: (String) -> Unit,
    onAboutNext: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.about_you),
            style = VeyaType.largeTitle,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Spacer(Modifier.height(VeyaSpacing.xl))

        Column(modifier = Modifier.veyaStaggerEnter(1)) {
            FieldLabel(stringResource(R.string.first_name))
            OnboardingField(
                value = state.name,
                onValueChange = onNameChange,
                isError = state.nameError,
            )
        }
        Spacer(Modifier.height(VeyaSpacing.lg))

        Column(modifier = Modifier.veyaStaggerEnter(2)) {
            FieldLabel(stringResource(R.string.payday))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.sm),
            ) {
                StepperButton(
                    icon = Icons.Outlined.Remove,
                    contentDescription = "Decrease payday",
                    onClick = { onPaydayDelta(-1) },
                )
                Text(text = state.payday.toString(), style = VeyaType.title)
                StepperButton(
                    icon = Icons.Outlined.Add,
                    contentDescription = "Increase payday",
                    onClick = { onPaydayDelta(1) },
                )
            }
        }
        Spacer(Modifier.height(VeyaSpacing.lg))

        Column(modifier = Modifier.veyaStaggerEnter(3)) {
            FieldLabel(stringResource(R.string.monthly_budget))
            OnboardingField(
                value = state.budgetText,
                onValueChange = onBudgetChange,
                isError = state.budgetError,
                keyboardType = KeyboardType.Decimal,
                prefix = "₹",
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        Box(modifier = Modifier.veyaStaggerEnter(4)) {
            PrimaryButton(
                label = stringResource(R.string.continue_label),
                onClick = onAboutNext,
            )
        }
    }
}

@Composable
private fun GetStartedStep(
    busy: Boolean,
    onChoice: (OnboardingChoice) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.get_started),
            style = VeyaType.largeTitle,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Spacer(Modifier.height(VeyaSpacing.xl))
        ChoiceCard(
            title = stringResource(R.string.import_a_statement),
            icon = Icons.Outlined.Download,
            enabled = !busy,
            onClick = { onChoice(OnboardingChoice.ImportStatement) },
            staggerIndex = 1,
        )
        Spacer(Modifier.height(VeyaSpacing.sm))
        ChoiceCard(
            title = stringResource(R.string.add_a_transaction),
            icon = Icons.Outlined.Add,
            enabled = !busy,
            onClick = { onChoice(OnboardingChoice.AddTransaction) },
            staggerIndex = 2,
        )
        Spacer(Modifier.height(VeyaSpacing.sm))
        ChoiceCard(
            title = stringResource(R.string.explore_sample),
            icon = Icons.Outlined.Explore,
            enabled = !busy,
            onClick = { onChoice(OnboardingChoice.ExploreSample) },
            staggerIndex = 3,
        )
    }
}

@Composable
private fun ChoiceCard(
    title: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    staggerIndex: Int = 0,
) {
    VCard(
        modifier = Modifier
            .fillMaxWidth()
            .veyaStaggerEnter(staggerIndex)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(VeyaSpacing.sm),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = VeyaColors.accent)
            Text(text = title, style = VeyaType.section)
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = VeyaType.caption,
        modifier = Modifier.padding(bottom = VeyaSpacing.xs),
    )
}

@Composable
private fun OnboardingField(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    prefix: String? = null,
) {
    val shape = RoundedCornerShape(VeyaRadius.input)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(VeyaColors.surfaceRaised)
            .border(
                width = VeyaSizes.strokeHairline,
                color = if (isError) VeyaColors.danger else VeyaColors.stroke,
                shape = shape,
            )
            .padding(horizontal = VeyaSpacing.md, vertical = VeyaSpacing.sm),
    ) {
        if (prefix != null) {
            Text(text = prefix, style = VeyaType.body.copy(color = VeyaColors.text2))
            Spacer(modifier = Modifier.size(VeyaSpacing.xs))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = VeyaType.body.copy(color = VeyaColors.text),
            cursorBrush = SolidColor(VeyaColors.accent),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(VeyaSizes.touchTarget)
            .clip(RoundedCornerShape(VeyaRadius.pill))
            .background(VeyaColors.surfaceRaised),
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription, tint = VeyaColors.text)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun OnboardingWelcomePreview() {
    VeyaPreview {
        OnboardingScreen(
            state = OnboardingUiState(),
            onWelcomeNext = {},
            onNameChange = {},
            onPaydayDelta = {},
            onBudgetChange = {},
            onAboutNext = {},
            onChoice = {},
        )
    }
}
