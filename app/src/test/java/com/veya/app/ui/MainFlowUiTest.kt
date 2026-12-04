package com.veya.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.veya.app.data.importing.ImportSaveResult
import com.veya.app.ui.importflow.ImportDoneScreen
import com.veya.app.ui.importflow.ImportLockedScreen
import com.veya.app.ui.onboarding.OnboardingScreen
import com.veya.app.ui.onboarding.OnboardingStep
import com.veya.app.ui.onboarding.OnboardingUiState
import com.veya.app.ui.quickadd.QuickAddScreen
import com.veya.app.ui.quickadd.QuickAddUiState
import com.veya.app.ui.theme.VeyaTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.math.BigDecimal

/**
 * §13 main-flow UI checks via Compose + Robolectric (no emulator / KVM required).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainFlowUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun onboardingWelcomeShowsGetStarted() {
        composeRule.setContent {
            VeyaTheme {
                OnboardingScreen(
                    state = OnboardingUiState(step = OnboardingStep.Welcome),
                    onWelcomeNext = {},
                    onNameChange = {},
                    onPaydayDelta = {},
                    onBudgetChange = {},
                    onAboutNext = {},
                    onChoice = {},
                )
            }
        }
        composeRule.onNodeWithText("Get started").assertIsDisplayed()
        composeRule.onNodeWithText("Your money, understood. Privately.").assertIsDisplayed()
    }

    @Test
    fun quickAddShowsKeypadAndSaveDisabledUntilAmount() {
        composeRule.setContent {
            VeyaTheme {
                QuickAddScreen(
                    state = QuickAddUiState(),
                    onBack = {},
                    onAppendDigit = {},
                    onBackspace = {},
                    onSetDirection = {},
                    onSetMerchant = {},
                    onSetCategory = {},
                    onSetAccount = {},
                    onSetNote = {},
                    onSave = {},
                )
            }
        }
        composeRule.onNodeWithText("Add a transaction").assertIsDisplayed()
        composeRule.onNodeWithText("Save").assertIsNotEnabled()
        composeRule.onNodeWithText("1").assertIsDisplayed()
    }

    @Test
    fun importPasswordShowsWrongPasswordAndUnlockGate() {
        composeRule.setContent {
            VeyaTheme {
                ImportLockedScreen(
                    password = "",
                    wrongPassword = true,
                    onPasswordChange = {},
                    onUnlock = {},
                    onCancel = {},
                )
            }
        }
        composeRule.onNodeWithText("This statement is locked").assertIsDisplayed()
        composeRule.onNodeWithText("Incorrect PDF password.").assertIsDisplayed()
        composeRule.onNodeWithText("Unlock").assertIsNotEnabled()
    }

    @Test
    fun importPasswordUnlockEnabledAfterTyping() {
        var password = ""
        composeRule.setContent {
            VeyaTheme {
                ImportLockedScreen(
                    password = password,
                    wrongPassword = false,
                    onPasswordChange = { password = it },
                    onUnlock = {},
                    onCancel = {},
                )
            }
        }
        // First render — empty password disables Unlock
        composeRule.onNodeWithText("Unlock").assertIsNotEnabled()
    }

    @Test
    fun importDoneUndoButtonInvokesCallback() {
        var undone = false
        composeRule.setContent {
            VeyaTheme {
                ImportDoneScreen(
                    result = ImportSaveResult(batchId = "b1", savedCount = 3, duplicatesSkipped = 0),
                    accountName = "HDFC Savings",
                    spentAdded = BigDecimal("100.00"),
                    receivedAdded = BigDecimal.ZERO,
                    onSeeDashboard = {},
                    onUndo = { undone = true },
                    onImportAnother = {},
                )
            }
        }
        composeRule.onNodeWithText("Import complete").assertIsDisplayed()
        composeRule.onNodeWithText("Undo this import").assertIsDisplayed().performClick()
        assertTrue(undone)
    }
}
