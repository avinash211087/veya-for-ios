package com.veya.app.ui.nav

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.veya.app.ui.accounts.AccountsRoute
import com.veya.app.ui.activity.ActivityRoute
import com.veya.app.ui.aisettings.AiSettingsRoute
import com.veya.app.ui.ask.AskVeyaRoute
import com.veya.app.ui.detail.TransactionDetailRoute
import com.veya.app.ui.home.HomeRoute
import com.veya.app.ui.importflow.ImportFlowRoute
import com.veya.app.ui.insights.CategoryDetailRoute
import com.veya.app.ui.insights.InsightsRoute
import com.veya.app.ui.insights.RecapRoute
import com.veya.app.ui.onboarding.OnboardingChoice
import com.veya.app.ui.onboarding.OnboardingRoute
import com.veya.app.ui.plan.PlanRoute
import com.veya.app.ui.profile.ProfileRoute
import com.veya.app.ui.quickadd.QuickAddRoute
import com.veya.app.ui.search.SearchRoute
import com.veya.app.ui.settings.SettingsRoute
import com.veya.app.ui.share.ShareConfirmRoute
import com.veya.app.ui.shell.VeyaShell
import com.veya.app.ui.theme.LocalVeyaUi
import com.veya.app.ui.theme.VeyaMotion

@Composable
fun VeyaNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
) {
    val animations = LocalVeyaUi.current.animationsEnabled
    VeyaShell(navController = navController) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = modifier,
            enterTransition = {
                if (!animations) {
                    EnterTransition.None
                } else if (
                    initialState.destination.route in Routes.mainTabs &&
                    targetState.destination.route in Routes.mainTabs
                ) {
                    VeyaMotion.tabEnter
                } else {
                    VeyaMotion.navEnter
                }
            },
            exitTransition = {
                if (!animations) {
                    ExitTransition.None
                } else if (
                    initialState.destination.route in Routes.mainTabs &&
                    targetState.destination.route in Routes.mainTabs
                ) {
                    VeyaMotion.tabExit
                } else {
                    VeyaMotion.navExit
                }
            },
            popEnterTransition = {
                if (!animations) EnterTransition.None else VeyaMotion.navPopEnter
            },
            popExitTransition = {
                if (!animations) ExitTransition.None else VeyaMotion.navPopExit
            },
        ) {
            composable(Routes.ONBOARDING) {
                OnboardingRoute(
                    onFinished = { choice ->
                        val target = when (choice) {
                            OnboardingChoice.ImportStatement -> Routes.IMPORT
                            OnboardingChoice.AddTransaction -> Routes.QUICK_ADD
                            OnboardingChoice.ExploreSample -> Routes.HOME
                        }
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                        if (target != Routes.HOME) {
                            navController.navigate(target)
                        }
                    },
                )
            }
            composable(Routes.HOME) {
                HomeRoute(
                    onImport = { navController.navigate(Routes.IMPORT) },
                    onAdd = { navController.navigate(Routes.QUICK_ADD) },
                    onSeeAllActivity = {
                        navController.navigate(Routes.ACTIVITY) {
                            launchSingleTop = true
                        }
                    },
                    onOpenTransaction = { id ->
                        navController.navigate(Routes.transaction(id))
                    },
                    onCategoryClick = { id ->
                        navController.navigate(Routes.category(id))
                    },
                    onProfile = { navController.navigate(Routes.PROFILE) },
                )
            }
            composable(Routes.ACTIVITY) {
                ActivityRoute(
                    onAdd = { navController.navigate(Routes.QUICK_ADD) },
                    onOpenTransaction = { id ->
                        navController.navigate(Routes.transaction(id))
                    },
                )
            }
            composable(Routes.INSIGHTS) {
                InsightsRoute(
                    onRecap = { navController.navigate(Routes.RECAP) },
                    onCategory = { id -> navController.navigate(Routes.category(id)) },
                )
            }
            composable(Routes.PLAN) { PlanRoute() }
            composable(Routes.SEARCH) {
                SearchRoute(
                    onOpenTransaction = { id ->
                        navController.navigate(Routes.transaction(id))
                    },
                )
            }
            composable(Routes.QUICK_ADD) {
                QuickAddRoute(onBack = { navController.popBackStack() })
            }
            composable(Routes.IMPORT) {
                ImportFlowRoute(
                    onBack = { navController.popBackStack() },
                    onSeeDashboard = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = false }
                            launchSingleTop = true
                        }
                        navController.popBackStack(Routes.IMPORT, inclusive = true)
                    },
                )
            }
            composable(
                route = Routes.TRANSACTION,
                arguments = listOf(navArgument("transactionId") { type = NavType.StringType }),
            ) {
                TransactionDetailRoute(onBack = { navController.popBackStack() })
            }
            composable(
                route = Routes.CATEGORY,
                arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
            ) {
                CategoryDetailRoute(
                    onBack = { navController.popBackStack() },
                    onOpenTransaction = { id ->
                        navController.navigate(Routes.transaction(id))
                    },
                )
            }
            composable(Routes.RECAP) {
                RecapRoute(onClose = { navController.popBackStack() })
            }
            composable(Routes.ASK_VEYA) {
                AskVeyaRoute(
                    onBack = { navController.popBackStack() },
                    onOpenAiSettings = { navController.navigate(Routes.AI_SETTINGS) },
                    onOpenTransaction = { id ->
                        navController.navigate(Routes.transaction(id))
                    },
                )
            }
            composable(Routes.AI_SETTINGS) {
                AiSettingsRoute(onBack = { navController.popBackStack() })
            }
            composable(Routes.PROFILE) {
                ProfileRoute(
                    onBack = { navController.popBackStack() },
                    onAccounts = { navController.navigate(Routes.ACCOUNTS) },
                    onSettings = { navController.navigate(Routes.SETTINGS) },
                )
            }
            composable(Routes.ACCOUNTS) {
                AccountsRoute(onBack = { navController.popBackStack() })
            }
            composable(Routes.SETTINGS) {
                SettingsRoute(
                    onBack = { navController.popBackStack() },
                    onAiSettings = { navController.navigate(Routes.AI_SETTINGS) },
                )
            }
            composable(Routes.SHARE_CONFIRM) {
                ShareConfirmRoute(onBack = { navController.popBackStack() })
            }
        }
    }
}
