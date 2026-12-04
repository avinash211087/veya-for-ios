package com.veya.app.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.veya.app.R
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun SearchRoute() {
    var query by rememberSaveable { mutableStateOf("") }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = VeyaSpacing.screenHorizontal),
    ) {
        Text(
            text = stringResource(R.string.nav_search),
            style = VeyaType.largeTitle,
            modifier = Modifier.padding(vertical = VeyaSpacing.md),
        )
        val shape = RoundedCornerShape(VeyaRadius.input)
        BasicTextField(
            value = query,
            onValueChange = { query = it },
            textStyle = VeyaType.body.copy(color = VeyaColors.text),
            cursorBrush = SolidColor(VeyaColors.accent),
            singleLine = true,
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_hint),
                        style = VeyaType.body.copy(color = VeyaColors.text3),
                    )
                }
                inner()
            },
            modifier = Modifier
                .fillMaxWidth()
                .background(VeyaColors.surfaceRaised, shape)
                .border(1.dp, VeyaColors.stroke, shape)
                .padding(VeyaSpacing.md),
        )
        // Results land in Phase 5 — no invented matches.
    }
}
