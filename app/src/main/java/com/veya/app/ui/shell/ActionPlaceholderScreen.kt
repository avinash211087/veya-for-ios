package com.veya.app.ui.shell

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

/**
 * Lightweight destination for Quick add / Import until those flows ship
 * (Phases 5 and 7). No invented amounts — title + back only.
 */
@Composable
fun ActionPlaceholderScreen(
    title: String,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(VeyaSpacing.screenHorizontal),
    ) {
        Text(
            text = title,
            style = VeyaType.largeTitle,
            modifier = Modifier.padding(vertical = VeyaSpacing.md),
        )
        SecondaryButton(label = "Back", onClick = onBack)
    }
}
