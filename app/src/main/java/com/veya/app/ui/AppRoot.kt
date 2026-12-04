package com.veya.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.veya.app.ui.lock.AppLockScreen
import com.veya.app.ui.nav.Routes
import com.veya.app.ui.nav.VeyaNavHost
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaTheme
import com.veya.app.ui.theme.rememberSystemAnimationsEnabled

@Composable
fun AppRoot(
    viewModel: AppRootViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val animationsEnabled = rememberSystemAnimationsEnabled()

    when (val gate = state) {
        AppRootState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VeyaColors.bg),
            )
        }
        is AppRootState.Ready -> {
            VeyaTheme(
                hideAmounts = gate.hideAmounts,
                animationsEnabled = animationsEnabled,
            ) {
                val navController = rememberNavController()
                val start = if (gate.onboardingComplete) Routes.HOME else Routes.ONBOARDING

                LaunchedEffect(gate.hasPendingShare, gate.locked, gate.onboardingComplete) {
                    if (gate.hasPendingShare && !gate.locked && gate.onboardingComplete) {
                        navController.navigate(Routes.SHARE_CONFIRM) {
                            launchSingleTop = true
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    VeyaNavHost(
                        navController = navController,
                        startDestination = start,
                    )
                    if (gate.locked) {
                        AppLockScreen(onUnlocked = viewModel::unlock)
                    }
                }
            }
        }
    }
}
