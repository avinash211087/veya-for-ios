package com.veya.app.data.settings

import com.veya.app.data.db.entity.AutoLockDelay

data class UserSettings(
    val name: String = "",
    val payday: Int = 1,
    val currency: String = "INR",
    /** Financial year starts in April (India). */
    val financialYearStartMonth: Int = 4,
    val appLock: Boolean = false,
    val autoLockDelay: AutoLockDelay = AutoLockDelay.Immediately,
    val hideAmounts: Boolean = false,
    val onboardingComplete: Boolean = false,
    val geminiModel: String = "gemini-2.0-flash",
    val sampleDataLoaded: Boolean = false,
)
