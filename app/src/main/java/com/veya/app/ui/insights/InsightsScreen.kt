package com.veya.app.ui.insights

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.veya.app.R
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun InsightsRoute() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = VeyaSpacing.screenHorizontal),
    ) {
        Text(
            text = stringResource(R.string.nav_insights),
            style = VeyaType.largeTitle,
            modifier = Modifier.padding(vertical = VeyaSpacing.md),
        )
        Text(
            text = stringResource(R.string.nothing_here_yet),
            style = VeyaType.body.copy(color = VeyaColors.text2),
        )
    }
}
