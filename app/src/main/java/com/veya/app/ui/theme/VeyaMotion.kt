package com.veya.app.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

/**
 * High-end motion tokens. All motion must gate on [LocalVeyaUi.animationsEnabled]
 * (system “Remove animations”).
 */
object VeyaMotion {
    const val staggerMs = 55L
    const val enterMs = 420
    const val exitMs = 280
    const val tabMs = 320
    const val sheetMs = 480
    const val countUpMs = 780
    const val progressMs = 640
    const val pressScale = 0.97f

    fun <T> springSnappy(): AnimationSpec<T> = spring(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMediumLow,
    )

    fun <T> springSoft(): AnimationSpec<T> = spring(
        dampingRatio = 0.86f,
        stiffness = 280f,
    )

    fun <T> springBouncy(): AnimationSpec<T> = spring(
        dampingRatio = 0.68f,
        stiffness = 360f,
    )

    fun <T> easeOut(durationMs: Int = enterMs): AnimationSpec<T> = tween(
        durationMillis = durationMs,
        easing = FastOutSlowInEasing,
    )

    val navEnter = fadeIn(animationSpec = tween(enterMs, easing = FastOutSlowInEasing)) +
        slideInVertically(
            animationSpec = tween(enterMs, easing = FastOutSlowInEasing),
            initialOffsetY = { (it * 0.04f).toInt() },
        ) +
        scaleIn(
            animationSpec = tween(enterMs, easing = FastOutSlowInEasing),
            initialScale = 0.985f,
        )

    val navExit = fadeOut(animationSpec = tween(exitMs)) +
        scaleOut(animationSpec = tween(exitMs), targetScale = 0.985f)

    val navPopEnter = fadeIn(animationSpec = tween(enterMs, easing = FastOutSlowInEasing)) +
        scaleIn(animationSpec = tween(enterMs), initialScale = 0.98f)

    val navPopExit = fadeOut(animationSpec = tween(exitMs)) +
        slideOutVertically(
            animationSpec = tween(exitMs),
            targetOffsetY = { (it * 0.05f).toInt() },
        )

    val tabEnter = fadeIn(animationSpec = tween(tabMs)) +
        slideInHorizontally(animationSpec = tween(tabMs)) { it / 24 }

    val tabExit = fadeOut(animationSpec = tween(tabMs / 2)) +
        slideOutHorizontally(animationSpec = tween(tabMs / 2)) { -it / 28 }

    val sheetEnter = fadeIn(animationSpec = tween(sheetMs)) +
        slideInVertically(
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 320f),
            initialOffsetY = { it / 5 },
        )

    val sheetExit = fadeOut(animationSpec = tween(220)) +
        slideOutVertically(animationSpec = tween(260)) { it / 6 }
}

/**
 * Fade + rise entrance with optional stagger index. No-op when animations are off.
 */
fun Modifier.veyaStaggerEnter(
    index: Int = 0,
    key: Any? = null,
): Modifier = composed {
    val enabled = LocalVeyaUi.current.animationsEnabled
    val progress = remember(key) { Animatable(if (enabled) 0f else 1f) }
    LaunchedEffect(enabled, key, index) {
        if (!enabled) {
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        progress.snapTo(0f)
        delay(index.coerceAtLeast(0) * VeyaMotion.staggerMs)
        progress.animateTo(1f, animationSpec = VeyaMotion.springSoft())
    }
    val t = progress.value
    graphicsLayer {
        alpha = t
        translationY = (1f - t) * 18f
        scaleX = 0.985f + 0.015f * t
        scaleY = 0.985f + 0.015f * t
    }
}

/**
 * Soft press scale that plays well with swipe/scroll (uses InteractionSource).
 */
fun Modifier.veyaPressScale(
    pressed: Boolean,
    enabled: Boolean = true,
): Modifier = composed {
    val animations = LocalVeyaUi.current.animationsEnabled
    val scale by animateFloatAsState(
        targetValue = if (pressed && animations && enabled) VeyaMotion.pressScale else 1f,
        animationSpec = VeyaMotion.springSnappy(),
        label = "pressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun rememberMotionEnabled(): Boolean = LocalVeyaUi.current.animationsEnabled
