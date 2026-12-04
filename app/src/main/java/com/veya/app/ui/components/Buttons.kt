package com.veya.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(VeyaRadius.pill)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = VeyaSizes.touchTarget)
            .clip(shape)
            .background(
                if (enabled) VeyaColors.primaryButton else VeyaColors.primaryButton.copy(alpha = 0.38f),
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = VeyaSpacing.lg, vertical = VeyaSpacing.sm),
    ) {
        Text(
            text = label,
            style = VeyaType.section.copy(color = VeyaColors.primaryButtonText),
        )
    }
}

@Composable
fun SecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(VeyaRadius.pill)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = VeyaSizes.touchTarget)
            .clip(shape)
            .background(
                if (enabled) VeyaColors.surfaceRaised else VeyaColors.surfaceRaised.copy(alpha = 0.5f),
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = VeyaSpacing.lg, vertical = VeyaSpacing.sm),
    ) {
        Text(
            text = label,
            style = VeyaType.section.copy(
                color = if (enabled) VeyaColors.text else VeyaColors.text3,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun PrimaryButtonPreview() {
    VeyaPreview { PrimaryButton(label = "Get started", onClick = {}) }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun SecondaryButtonPreview() {
    VeyaPreview { SecondaryButton(label = "Cancel", onClick = {}) }
}
