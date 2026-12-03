package com.example.ui.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.unit.IntOffset

object AppMotion {
    const val STANDARD_DURATION_MS = 250
    val StandardEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1.0f)

    fun isReduceMotionEnabled(context: Context): Boolean {
        return try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) <= 0f
        } catch (_: Throwable) {
            false
        }
    }

    fun durationMs(context: Context, baseMs: Int = STANDARD_DURATION_MS): Int {
        return if (isReduceMotionEnabled(context)) 0 else baseMs
    }

    fun <T> tweenSpec(context: Context, baseMs: Int = STANDARD_DURATION_MS): TweenSpec<T> {
        return tween(
            durationMillis = durationMs(context, baseMs),
            easing = StandardEasing,
        )
    }

    fun fadeInSpec(context: Context): TweenSpec<Float> = tweenSpec(context, STANDARD_DURATION_MS)

    fun fadeOutSpec(context: Context): TweenSpec<Float> = tweenSpec(context, STANDARD_DURATION_MS)

    fun menuEnterTransition(context: Context): EnterTransition {
        val ms = durationMs(context, STANDARD_DURATION_MS)
        if (ms == 0) return EnterTransition.None
        val floatSpec: TweenSpec<Float> = tween(durationMillis = ms, easing = StandardEasing)
        val offsetSpec: TweenSpec<IntOffset> = tween(durationMillis = ms, easing = StandardEasing)
        return fadeIn(animationSpec = floatSpec) +
            slideInHorizontally(animationSpec = offsetSpec) { fullWidth -> (fullWidth * 0.06f).toInt() }
    }

    fun menuExitTransition(context: Context): ExitTransition {
        val ms = durationMs(context, STANDARD_DURATION_MS)
        if (ms == 0) return ExitTransition.None
        val floatSpec: TweenSpec<Float> = tween(durationMillis = ms, easing = StandardEasing)
        val offsetSpec: TweenSpec<IntOffset> = tween(durationMillis = ms, easing = StandardEasing)
        return fadeOut(animationSpec = floatSpec) +
            slideOutHorizontally(animationSpec = offsetSpec) { fullWidth -> -(fullWidth * 0.04f).toInt() }
    }

    fun menuPopEnterTransition(context: Context): EnterTransition {
        val ms = durationMs(context, STANDARD_DURATION_MS)
        if (ms == 0) return EnterTransition.None
        val floatSpec: TweenSpec<Float> = tween(durationMillis = ms, easing = StandardEasing)
        val offsetSpec: TweenSpec<IntOffset> = tween(durationMillis = ms, easing = StandardEasing)
        return fadeIn(animationSpec = floatSpec) +
            slideInHorizontally(animationSpec = offsetSpec) { fullWidth -> -(fullWidth * 0.06f).toInt() }
    }

    fun menuPopExitTransition(context: Context): ExitTransition {
        val ms = durationMs(context, STANDARD_DURATION_MS)
        if (ms == 0) return ExitTransition.None
        val floatSpec: TweenSpec<Float> = tween(durationMillis = ms, easing = StandardEasing)
        val offsetSpec: TweenSpec<IntOffset> = tween(durationMillis = ms, easing = StandardEasing)
        return fadeOut(animationSpec = floatSpec) +
            slideOutHorizontally(animationSpec = offsetSpec) { fullWidth -> (fullWidth * 0.04f).toInt() }
    }
}
