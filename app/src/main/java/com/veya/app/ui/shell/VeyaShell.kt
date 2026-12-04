package com.veya.app.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.veya.app.ui.components.Fab
import com.veya.app.ui.nav.Routes
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaSpacing

@Composable
fun VeyaShell(
    navController: NavHostController,
    content: @Composable () -> Unit,
) {
    val backStack = navController.currentBackStackEntryAsState()
    val route = backStack.value?.destination?.route
    val scrollState = remember { BottomBarScrollState() }
    val animations = LocalVeyaUi.current.animationsEnabled
    val showBar = Routes.showsBottomBar(route)
    val showFab = Routes.showsFab(route)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(if (showBar) Modifier.nestedScroll(scrollState.connection) else Modifier),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBar && scrollState.visible) 72.dp else 0.dp),
        ) {
            content()
        }

        if (showFab) {
            Fab(
                onQuickAdd = { navController.navigate(Routes.QUICK_ADD) },
                onImportStatement = { navController.navigate(Routes.IMPORT) },
                onAskVeya = { navController.navigate(Routes.ASK_VEYA) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = VeyaSpacing.lg,
                        bottom = if (showBar && scrollState.visible) 88.dp else VeyaSpacing.lg,
                    ),
            )
        }

        AnimatedVisibility(
            visible = showBar && scrollState.visible,
            enter = if (animations) {
                fadeIn() + slideInVertically { it }
            } else {
                fadeIn(initialAlpha = 1f)
            },
            exit = if (animations) {
                fadeOut() + slideOutVertically { it }
            } else {
                fadeOut(targetAlpha = 0f)
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            VeyaBottomBar(
                currentRoute = route,
                onTabSelected = { tab ->
                    scrollState.show()
                    navController.navigate(tab) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onSearch = {
                    scrollState.show()
                    navController.navigate(Routes.SEARCH) {
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}
