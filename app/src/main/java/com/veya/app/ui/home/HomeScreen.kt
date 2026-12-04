package com.veya.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.R
import com.veya.app.ui.components.EmptyState
import com.veya.app.ui.components.SecondaryButton
import com.veya.app.ui.components.VeyaWordmark
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun HomeRoute(
    onImport: () -> Unit,
    onAdd: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeScreen(
        state = state,
        onToggleHideAmounts = viewModel::toggleHideAmounts,
        onImport = onImport,
        onAdd = onAdd,
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onToggleHideAmounts: () -> Unit,
    onImport: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VeyaSpacing.screenHorizontal)
            .padding(bottom = VeyaSpacing.scrollBottomClearance),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = VeyaSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val initial = state.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(VeyaColors.surfaceRaised),
            ) {
                Text(text = initial, style = VeyaType.section)
            }
            VeyaWordmark()
            IconButton(onClick = onToggleHideAmounts) {
                Icon(
                    imageVector = if (state.hideAmounts) {
                        Icons.Outlined.VisibilityOff
                    } else {
                        Icons.Outlined.Visibility
                    },
                    contentDescription = if (state.hideAmounts) "Show amounts" else "Hide amounts",
                    tint = VeyaColors.text,
                )
            }
        }

        Text(text = state.dateLabel, style = VeyaType.caption)
        Text(
            text = state.greeting,
            style = VeyaType.title,
            modifier = Modifier.padding(bottom = VeyaSpacing.lg),
        )

        // Phase 4 fills hero / charts. Empty state uses stored data only — no invented amounts.
        if (!state.hasTransactions) {
            EmptyState(
                message = stringResource(R.string.nothing_here_yet),
                actionLabel = stringResource(R.string.import_a_statement),
                onAction = onImport,
            )
            SecondaryButton(
                label = stringResource(R.string.add_manually),
                onClick = onAdd,
                modifier = Modifier.padding(top = VeyaSpacing.sm),
            )
        } else {
            Text(
                text = "Your transactions are saved on this phone.",
                style = VeyaType.body.copy(color = VeyaColors.text2),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun HomeEmptyPreview() {
    VeyaPreview {
        HomeScreen(
            state = HomeUiState(
                name = "Avinash",
                dateLabel = "Sunday, 1 November",
                greeting = "Morning, Avinash",
                hideAmounts = false,
                hasTransactions = false,
            ),
            onToggleHideAmounts = {},
            onImport = {},
            onAdd = {},
        )
    }
}
