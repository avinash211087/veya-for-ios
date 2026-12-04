package com.veya.app.ui.lock

import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.fragment.app.FragmentActivity
import com.veya.app.R
import com.veya.app.lock.authenticateUnlock
import com.veya.app.ui.components.PrimaryButton
import com.veya.app.ui.components.VeyaWordmark
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaPreview
import com.veya.app.ui.theme.VeyaSpacing

@Composable
fun AppLockScreen(
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity

    DisposableEffect(Unit) {
        val window = (context as? ComponentActivity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(VeyaColors.bg)
            .padding(VeyaSpacing.lg),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        VeyaWordmark()
        PrimaryButton(
            label = stringResource(R.string.unlock),
            onClick = {
                if (activity == null) {
                    onUnlocked()
                    return@PrimaryButton
                }
                authenticateUnlock(
                    activity = activity,
                    title = activity.getString(R.string.biometric_unlock_title),
                    subtitle = activity.getString(R.string.biometric_unlock_subtitle),
                    onSuccess = onUnlocked,
                )
            },
            modifier = Modifier.padding(top = VeyaSpacing.xxl),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0B)
@Composable
private fun AppLockScreenPreview() {
    VeyaPreview {
        AppLockScreen(onUnlocked = {})
    }
}
