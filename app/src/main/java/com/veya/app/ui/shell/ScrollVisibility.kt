package com.veya.app.ui.shell

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource

/** Hides chrome on scroll down, shows on scroll up (brief §4.4). */
class BottomBarScrollState {
    var visible by mutableStateOf(true)
        private set

    private var accumulated by mutableFloatStateOf(0f)

    val connection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val dy = available.y
            if (dy < -2f) {
                accumulated += dy
                if (accumulated < -24f) {
                    visible = false
                    accumulated = 0f
                }
            } else if (dy > 2f) {
                accumulated += dy
                if (accumulated > 16f) {
                    visible = true
                    accumulated = 0f
                }
            }
            return Offset.Zero
        }
    }

    fun show() {
        visible = true
        accumulated = 0f
    }
}
