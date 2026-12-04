package com.veya.app.ui.nav

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutesTest {

    @Test
    fun bottomBarOnlyOnMainTabsAndSearch() {
        assertTrue(Routes.showsBottomBar(Routes.HOME))
        assertTrue(Routes.showsBottomBar(Routes.SEARCH))
        assertFalse(Routes.showsBottomBar(Routes.ONBOARDING))
        assertFalse(Routes.showsBottomBar(Routes.QUICK_ADD))
        assertFalse(Routes.showsBottomBar(Routes.IMPORT))
    }

    @Test
    fun fabOnlyOnHomeAndActivity() {
        assertTrue(Routes.showsFab(Routes.HOME))
        assertTrue(Routes.showsFab(Routes.ACTIVITY))
        assertFalse(Routes.showsFab(Routes.INSIGHTS))
        assertFalse(Routes.showsFab(Routes.PLAN))
        assertFalse(Routes.showsFab(Routes.SEARCH))
    }

    @Test
    fun transactionRouteEmbedsId() {
        assertEquals("transaction/abc", Routes.transaction("abc"))
        assertFalse(Routes.showsBottomBar(Routes.TRANSACTION))
        assertFalse(Routes.showsFab(Routes.TRANSACTION))
    }

    @Test
    fun categoryAndRecapHideChrome() {
        assertEquals("category/food_dining", Routes.category("food_dining"))
        assertFalse(Routes.showsBottomBar(Routes.CATEGORY))
        assertFalse(Routes.showsBottomBar(Routes.RECAP))
        assertFalse(Routes.showsFab(Routes.CATEGORY))
        assertFalse(Routes.showsFab(Routes.RECAP))
    }

    @Test
    fun askVeyaAndAiSettingsHideChrome() {
        assertFalse(Routes.showsBottomBar(Routes.ASK_VEYA))
        assertFalse(Routes.showsBottomBar(Routes.AI_SETTINGS))
        assertFalse(Routes.showsFab(Routes.ASK_VEYA))
        assertFalse(Routes.showsFab(Routes.AI_SETTINGS))
    }

    @Test
    fun profileSettingsAccountsShareHideChrome() {
        assertFalse(Routes.showsBottomBar(Routes.PROFILE))
        assertFalse(Routes.showsBottomBar(Routes.SETTINGS))
        assertFalse(Routes.showsBottomBar(Routes.ACCOUNTS))
        assertFalse(Routes.showsBottomBar(Routes.SHARE_CONFIRM))
        assertFalse(Routes.showsFab(Routes.PROFILE))
    }
}
