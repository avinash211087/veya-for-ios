package com.veya.app.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.R
import com.veya.app.ui.activity.TxDayHeader
import com.veya.app.ui.activity.TxRow
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaRadius
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.VeyaSizes

@Composable
fun SearchRoute(
    onOpenTransaction: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SearchScreen(
        state = state,
        onQueryChange = viewModel::setQuery,
        onSubmit = { viewModel.submit() },
        onPickRecent = viewModel::pickRecent,
        onOpenTransaction = onOpenTransaction,
    )
}

@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onPickRecent: (String) -> Unit,
    onOpenTransaction: (String) -> Unit,
) {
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
            value = state.query,
            onValueChange = onQueryChange,
            textStyle = VeyaType.body.copy(color = VeyaColors.text),
            cursorBrush = SolidColor(VeyaColors.accent),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
            decorationBox = { inner ->
                if (state.query.isEmpty()) {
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
                .border(VeyaSizes.strokeHairline, VeyaColors.stroke, shape)
                .padding(VeyaSpacing.md),
        )

        when {
            !state.searching -> {
                Spacer(Modifier.height(VeyaSpacing.md))
                if (state.recent.isNotEmpty()) {
                    Text(
                        text = "Recent searches",
                        style = VeyaType.caption.copy(color = VeyaColors.text2),
                    )
                    Spacer(Modifier.height(VeyaSpacing.xs))
                    state.recent.forEach { recent ->
                        Text(
                            text = recent,
                            style = VeyaType.body,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { onPickRecent(recent) }
                                .padding(vertical = VeyaSpacing.sm),
                        )
                    }
                }
            }
            state.groups.isEmpty() -> {
                Text(
                    text = "No matches",
                    style = VeyaType.body.copy(color = VeyaColors.text2),
                    modifier = Modifier.padding(top = VeyaSpacing.md),
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = VeyaSpacing.scrollBottomClearance),
                ) {
                    state.groups.forEach { group ->
                        item(key = "h-${group.date}") {
                            TxDayHeader(group = group)
                        }
                        items(group.rows, key = { it.id }) { row ->
                            TxRow(
                                row = row,
                                onClick = { onOpenTransaction(row.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}
