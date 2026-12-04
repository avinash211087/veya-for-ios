package com.veya.app.ui.nav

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
}
