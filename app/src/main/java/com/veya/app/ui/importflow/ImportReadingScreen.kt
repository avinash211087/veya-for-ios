package com.veya.app.ui.importflow

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun ImportReadingScreen(
    fileName: String,
    progressMessage: String,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = fileName, style = VeyaType.title)
        Spacer(Modifier.height(VeyaSpacing.lg))
        CircularProgressIndicator(
            color = VeyaColors.accent,
            modifier = Modifier.size(VeyaSizes.spinner),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        Text(
            text = progressMessage,
            style = VeyaType.body.copy(color = VeyaColors.text2),
        )
        Spacer(Modifier.height(VeyaSpacing.xl))
        SecondaryButton(label = "Cancel import", onClick = onCancel)
    }
}
