package com.veya.app.ui.nav

object Routes {
    const val ONBOARDING = "onboarding"
    const val LOCK = "lock"
    const val HOME = "home"
    const val ACTIVITY = "activity"
    const val INSIGHTS = "insights"
    const val PLAN = "plan"
    const val SEARCH = "search"
    const val QUICK_ADD = "quick_add"
    const val IMPORT = "import_statement"
    const val TRANSACTION = "transaction/{transactionId}"

    fun transaction(id: String): String = "transaction/$id"

    val mainTabs = listOf(HOME, ACTIVITY, INSIGHTS, PLAN)

    fun showsBottomBar(route: String?): Boolean =
        route in mainTabs || route == SEARCH

    fun showsFab(route: String?): Boolean =
        route == HOME || route == ACTIVITY
}
