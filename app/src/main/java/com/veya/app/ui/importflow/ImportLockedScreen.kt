package com.veya.app.ui.importflow

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.veyaStaggerEnter

@Composable
fun ImportLockedScreen(
    password: String,
    wrongPassword: Boolean,
    onPasswordChange: (String) -> Unit,
    onUnlock: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "This statement is locked",
            style = VeyaType.largeTitle,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Spacer(Modifier.height(VeyaSpacing.sm))
        Text(
            text = "Most banks use part of your name and date of birth, or your customer ID",
            style = VeyaType.body.copy(color = VeyaColors.text2),
            modifier = Modifier.veyaStaggerEnter(1),
        )
        Spacer(Modifier.height(VeyaSpacing.lg))
        val shape = RoundedCornerShape(VeyaRadius.input)
        BasicTextField(
            value = password,
            onValueChange = onPasswordChange,
            textStyle = VeyaType.body.copy(color = VeyaColors.text),
            cursorBrush = SolidColor(VeyaColors.accent),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            decorationBox = { inner ->
                if (password.isEmpty()) {
                    Text(text = "Password", style = VeyaType.body.copy(color = VeyaColors.text3))
                }
                inner()
            },
            modifier = Modifier
                .fillMaxWidth()
                .veyaStaggerEnter(2)
                .background(VeyaColors.surfaceRaised, shape)
                .border(VeyaSizes.strokeHairline, VeyaColors.stroke, shape)
                .padding(VeyaSpacing.md),
        )
        Text(
            text = "We use it once and never save it.",
            style = VeyaType.caption.copy(color = VeyaColors.text3),
            modifier = Modifier
                .padding(top = VeyaSpacing.xs)
                .veyaStaggerEnter(2),
        )
        if (wrongPassword) {
            Text(
                text = "Incorrect PDF password.",
                style = VeyaType.caption.copy(color = VeyaColors.danger),
                modifier = Modifier
                    .padding(top = VeyaSpacing.xs)
                    .veyaStaggerEnter(3, key = "wrong"),
            )
        }
        Spacer(Modifier.height(VeyaSpacing.lg))
        Box(modifier = Modifier.veyaStaggerEnter(4)) {
            PrimaryButton(label = "Unlock", onClick = onUnlock, enabled = password.isNotBlank())
        }
        Spacer(Modifier.height(VeyaSpacing.sm))
        Box(modifier = Modifier.veyaStaggerEnter(5)) {
            SecondaryButton(label = "Cancel", onClick = onCancel)
        }
    }
}
