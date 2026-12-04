package com.veya.app.ui.components

import android.os.Build
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider

/**
 * Requests OS backdrop blur on the hosting dialog/sheet window (API 31+).
 * No-op on older APIs or when not hosted in a dialog window.
 */
@Composable
fun WindowBlurEffect(radiusPx: Int = 40) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val view = LocalView.current
    DisposableEffect(view, radiusPx) {
        val window = (view.parent as? DialogWindowProvider)?.window
        if (window != null) {
            try {
                window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                window.attributes = window.attributes.apply {
                    blurBehindRadius = radiusPx
                }
                if (Build.VERSION.SDK_INT >= 33) {
                    window.setBackgroundBlurRadius(radiusPx)
                }
            } catch (_: Throwable) {
                // Some OEMs refuse blur; translucent glass remains.
            }
        }
        onDispose {
            if (window != null) {
                try {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    if (Build.VERSION.SDK_INT >= 33) {
                        window.setBackgroundBlurRadius(0)
                    }
                } catch (_: Throwable) {
                }
            }
        }
    }
}
