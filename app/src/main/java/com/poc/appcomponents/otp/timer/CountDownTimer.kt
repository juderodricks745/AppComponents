package com.poc.appcomponents.otp.timer

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.ceil

/**
 * Lightweight, slot-based reusable timer Composable.
 * Accepts remainingSeconds directly (e.g. from ViewModel) and exposes a slot for UI formatting.
 */
@Composable
fun CountDownTimer(
    remainingSeconds: Long,
    modifier: Modifier = Modifier,
    content: @Composable (remainingSeconds: Long) -> Unit
) {
    androidx.compose.foundation.layout.Box(modifier = modifier) {
        content(remainingSeconds)
    }
}

/**
 * Autonomous, reusable countdown timer Composable using Coroutines & SystemClock.elapsedRealtime().
 *
 * Features:
 * - Uses SystemClock.elapsedRealtime() for absolute timing accuracy across app backgrounding & clock shifts.
 * - Executes all callbacks on the main thread (Dispatchers.Main.immediate).
 * - Prevents duplicate onFinish calls.
 * - Slot-based design allowing arbitrary UI representations (e.g., "00:10", "10 secs", "10s").
 */
@Composable
fun StandaloneCountDownTimer(
    durationMillis: Long,
    isRunning: Boolean,
    modifier: Modifier = Modifier,
    onTick: (remainingSeconds: Long) -> Unit = {},
    onFinish: () -> Unit = {},
    content: @Composable (remainingSeconds: Long) -> Unit
) {
    var remainingSeconds by remember(durationMillis, isRunning) {
        mutableLongStateOf(if (isRunning) ceil(durationMillis / 1000.0).toLong() else 0L)
    }

    val currentOnTick by rememberUpdatedState(onTick)
    val currentOnFinish by rememberUpdatedState(onFinish)

    LaunchedEffect(durationMillis, isRunning) {
        if (!isRunning || (durationMillis <= 0)) return@LaunchedEffect

        val targetEndTime = SystemClock.elapsedRealtime() + durationMillis
        var hasTriggeredFinish = false

        withContext(Dispatchers.Main.immediate) {
            while (isActive && !hasTriggeredFinish) {
                val now = SystemClock.elapsedRealtime()
                val remainingMs = targetEndTime - now

                if (remainingMs <= 0) {
                    remainingSeconds = 0L
                    currentOnTick(0L)
                    hasTriggeredFinish = true
                    currentOnFinish()
                    break
                } else {
                    val sec = ceil(remainingMs / 1000.0).toLong()
                    if (remainingSeconds != sec) {
                        remainingSeconds = sec
                        currentOnTick(sec)
                    }
                }
                delay(200L) // Smooth recalculation step
            }
        }
    }

    androidx.compose.foundation.layout.Box(modifier = modifier) {
        content(remainingSeconds)
    }
}

/**
 * Format time in "MM:SS" style, e.g., 10 -> "00:10"
 */
fun formatMmSs(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
}

/**
 * Format time in "X secs" style, e.g., 10 -> "10 secs"
 */
fun formatSecondsText(seconds: Long): String {
    return "$seconds secs"
}

/**
 * Format time in "Xs" style, e.g., 10 -> "10s"
 */
fun formatShortSeconds(seconds: Long): String {
    return "${seconds}s"
}
