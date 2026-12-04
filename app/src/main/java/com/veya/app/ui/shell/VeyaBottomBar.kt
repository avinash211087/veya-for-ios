package com.veya.app.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.veya.app.R
import com.veya.app.ui.components.GlassBar
import com.veya.app.ui.nav.Routes
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaSpacing
import com.veya.app.ui.theme.VeyaType

private data class TabItem(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector,
)

@Composable
fun VeyaBottomBar(
    currentRoute: String?,
    onTabSelected: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tabs = listOf(
        TabItem(Routes.HOME, R.string.nav_home, Icons.Outlined.Home),
        TabItem(Routes.ACTIVITY, R.string.nav_activity, Icons.Outlined.ReceiptLong),
        TabItem(Routes.INSIGHTS, R.string.nav_insights, Icons.Outlined.Insights),
        TabItem(Routes.PLAN, R.string.nav_plan, Icons.Outlined.Savings),
    )

    GlassBar(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clickable(role = Role.Tab) { onTabSelected(tab.route) }
                            .padding(vertical = VeyaSpacing.xxs),
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = stringResource(tab.labelRes),
                            tint = if (selected) VeyaColors.accent else VeyaColors.text3,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = stringResource(tab.labelRes),
                            style = VeyaType.micro.copy(
                                color = if (selected) VeyaColors.text else VeyaColors.text3,
                            ),
                        )
                    }
                }
            }
            Spacer(Modifier.width(VeyaSpacing.xs))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(VeyaColors.surfaceRaised)
                    .clickable(role = Role.Button, onClick = onSearch),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.nav_search),
                    tint = VeyaColors.text,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
