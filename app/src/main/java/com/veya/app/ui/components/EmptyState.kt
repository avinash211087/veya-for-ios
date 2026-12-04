package com.veya.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType
import com.veya.app.ui.theme.veyaStaggerEnter

@Composable
fun EmptyState(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Inbox,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VeyaSpacing.sm),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = VeyaColors.text3,
            modifier = Modifier
                .size(40.dp)
                .veyaStaggerEnter(0),
        )
        Text(
            text = message,
            style = VeyaType.body.copy(color = VeyaColors.text2),
            modifier = Modifier.veyaStaggerEnter(1),
        )
        SecondaryButton(
            label = actionLabel,
            onClick = onAction,
            modifier = Modifier.veyaStaggerEnter(2),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun EmptyStatePreview() {
    VeyaPreview {
        EmptyState(
            message = "Nothing here yet",
            actionLabel = "Import a statement",
            onAction = {},
        )
    }
}
