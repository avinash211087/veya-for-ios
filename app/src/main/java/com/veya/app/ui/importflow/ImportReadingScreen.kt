package com.veya.app.ui.importflow

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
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
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaMotion
import com.veya.app.ui.theme.VeyaSizes
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter
import androidx.compose.animation.core.tween

@Composable
fun ImportReadingScreen(
    fileName: String,
    progressMessage: String,
    onCancel: () -> Unit,
) {
    val animations = LocalVeyaUi.current.animationsEnabled
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = fileName,
            style = VeyaType.title,
            modifier = Modifier.veyaStaggerEnter(0),
        )
        Spacer(Modifier.height(VeyaSpacing.lg))
        CircularProgressIndicator(
            color = VeyaColors.accent,
            modifier = Modifier
                .size(VeyaSizes.spinner)
                .veyaStaggerEnter(1),
        )
        Spacer(Modifier.height(VeyaSpacing.md))
        AnimatedContent(
            targetState = progressMessage,
            transitionSpec = {
                if (!animations) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    fadeIn(tween(VeyaMotion.enterMs / 2)) togetherWith
                        fadeOut(tween(VeyaMotion.exitMs / 2))
                }
            },
            label = "importProgress",
            modifier = Modifier.veyaStaggerEnter(2),
        ) { message ->
            Text(
                text = message,
                style = VeyaType.body.copy(color = VeyaColors.text2),
            )
        }
        Spacer(Modifier.height(VeyaSpacing.xl))
        Box(modifier = Modifier.veyaStaggerEnter(3)) {
            SecondaryButton(label = "Cancel import", onClick = onCancel)
        }
    }
}
