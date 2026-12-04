package com.veya.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.R
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaType

/**
 * Round add button with a soft lime glow.
 * Tap = Quick add. Long press = menu with "Import statement".
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Fab(
    onQuickAdd: () -> Unit,
    onImportStatement: () -> Unit,
    onAskVeya: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val glow = if (LocalVeyaUi.current.animationsEnabled) {
        VeyaColors.accent.copy(alpha = 0.45f)
    } else {
        Color.Transparent
    }

    Box(modifier = modifier) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(56.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    ambientColor = glow,
                    spotColor = glow,
                )
                .clip(CircleShape)
                .background(VeyaColors.surfaceRaised)
                .combinedClickable(
                    role = Role.Button,
                    onClick = onQuickAdd,
                    onLongClick = { menuOpen = true },
                ),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.add),
                tint = VeyaColors.accent,
                modifier = Modifier.size(28.dp),
            )
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false },
            containerColor = VeyaColors.surfaceRaised,
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(R.string.import_statement),
                        style = VeyaType.body,
                    )
                },
                onClick = {
                    menuOpen = false
                    onImportStatement()
                },
            )
            DropdownMenuItem(
                text = {
                    Text(text = "Ask Veya", style = VeyaType.body)
                },
                onClick = {
                    menuOpen = false
                    onAskVeya()
                },
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun FabPreview() {
    VeyaPreview {
        Fab(onQuickAdd = {}, onImportStatement = {})
    }
}
