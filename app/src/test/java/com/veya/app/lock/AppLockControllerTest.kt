package com.veya.app.lock

import com.veya.app.data.db.entity.AutoLockDelay
import org.junit.Assert.assertEquals
import org.junit.Test

class AppLockControllerTest {

    @Test
    fun delayMillisMatchBrief() {
        assertEquals(0L, AppLockController.delayMillis(AutoLockDelay.Immediately))
        assertEquals(60_000L, AppLockController.delayMillis(AutoLockDelay.OneMinute))
        assertEquals(300_000L, AppLockController.delayMillis(AutoLockDelay.FiveMinutes))
        assertEquals(900_000L, AppLockController.delayMillis(AutoLockDelay.FifteenMinutes))
    }
}
