package com.veya.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaType

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    rightLabel: String? = null,
    onRightClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, style = VeyaType.section)
        if (rightLabel != null) {
            Text(
                text = rightLabel,
                style = VeyaType.caption.copy(color = VeyaColors.text2),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .then(
                        if (onRightClick != null) {
                            Modifier.clickable(role = Role.Button, onClick = onRightClick)
                        } else {
                            Modifier
                        },
                    ),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun SectionHeaderPreview() {
    VeyaPreview {
        SectionHeader(title = "Recent", rightLabel = "See all", onRightClick = {})
    }
}
