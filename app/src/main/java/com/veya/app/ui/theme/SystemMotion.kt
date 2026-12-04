package com.veya.app.ui.theme

import android.content.ContentResolver
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/**
 * True when system animator duration scale is non-zero (animations allowed).
 * Respects Settings → Accessibility → Remove animations.
 */
fun ContentResolver.areSystemAnimationsEnabled(): Boolean {
    return try {
        Settings.Global.getFloat(this, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    } catch (_: Settings.SettingNotFoundException) {
        true
    }
}

@Composable
fun rememberSystemAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    val resolver = context.contentResolver
    var enabled by remember { mutableStateOf(resolver.areSystemAnimationsEnabled()) }

    DisposableEffect(resolver) {
        val uri: Uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                enabled = resolver.areSystemAnimationsEnabled()
            }
        }
        resolver.registerContentObserver(uri, false, observer)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return enabled
}
