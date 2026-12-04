package com.veya.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.veya.app.ui.components.VeyaWordmark
import com.veya.app.ui.theme.VeyaColors
import com.veya.app.ui.theme.VeyaTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single Activity shell. Navigation Compose is wired (navController ready);
 * destinations land in Phase 3 — no placeholder screens in Phase 1.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VeyaTheme {
                // Hold navController so the graph can attach in Phase 3 without
                // restructuring the Activity.
                @Suppress("UNUSED_VARIABLE")
                val navController = rememberNavController()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VeyaColors.bg),
                    contentAlignment = Alignment.Center,
                ) {
                    VeyaWordmark()
                }
            }
        }
    }
}
