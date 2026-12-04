package com.veya.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val VeyaDarkColorScheme = darkColorScheme(
    primary = VeyaColors.primaryButton,
    onPrimary = VeyaColors.primaryButtonText,
    secondary = VeyaColors.accent,
    onSecondary = VeyaColors.bg,
    background = VeyaColors.bg,
    onBackground = VeyaColors.text,
    surface = VeyaColors.surface,
    onSurface = VeyaColors.text,
    surfaceVariant = VeyaColors.surfaceRaised,
    onSurfaceVariant = VeyaColors.text2,
    outline = VeyaColors.stroke,
    error = VeyaColors.danger,
    onError = VeyaColors.text,
)

data class VeyaUiState(
    val hideAmounts: Boolean = false,
    val animationsEnabled: Boolean = true,
)

val LocalVeyaUi = staticCompositionLocalOf { VeyaUiState() }

@Composable
fun VeyaTheme(
    hideAmounts: Boolean = false,
    animationsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    // Dark theme only for v1 — system light preference is ignored.

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = android.graphics.Color.parseColor("#0A0A0B")
            @Suppress("DEPRECATION")
            window.navigationBarColor = android.graphics.Color.parseColor("#0A0A0B")
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    CompositionLocalProvider(
        LocalVeyaUi provides VeyaUiState(
            hideAmounts = hideAmounts,
            animationsEnabled = animationsEnabled,
        ),
    ) {
        MaterialTheme(
            colorScheme = VeyaDarkColorScheme,
            content = content,
        )
    }
}

/** Wraps component previews on the dark app background. */
@Composable
fun VeyaPreview(content: @Composable () -> Unit) {
    VeyaTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VeyaColors.bg)
                .padding(VeyaSpacing.lg),
        ) {
            content()
        }
    }
}
