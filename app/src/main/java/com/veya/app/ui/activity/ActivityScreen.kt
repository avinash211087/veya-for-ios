package com.veya.app.ui.activity

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.veya.app.R
import com.veya.app.ui.components.EmptyState
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

@Composable
fun ActivityRoute(
    onAdd: () -> Unit,
    viewModel: ActivityViewModel = hiltViewModel(),
) {
    val hasTransactions by viewModel.hasTransactions.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = VeyaSpacing.screenHorizontal)
            .padding(bottom = VeyaSpacing.scrollBottomClearance),
    ) {
        Text(
            text = stringResource(R.string.nav_activity),
            style = VeyaType.largeTitle,
            modifier = Modifier.padding(vertical = VeyaSpacing.md),
        )
        if (!hasTransactions) {
            EmptyState(
                message = stringResource(R.string.nothing_here_yet),
                actionLabel = stringResource(R.string.add_manually),
                onAction = onAdd,
            )
        } else {
            Text(
                text = "Transactions are ready for the Activity list in the next phase.",
                style = VeyaType.body,
            )
        }
    }
}
