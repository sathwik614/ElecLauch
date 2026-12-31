package com.example.ui.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Interruption-capable iOS-style app open/close fluid transition controller.
 * Uses a single Animatable<Float> (0f = Home, 1f = App Fullscreen) so mid-air gestures,
 * rapid re-taps, or back presses smoothly redirect from the current position & velocity.
 */
@Stable
class FluidAppTransitionState(private val scope: CoroutineScope) {
    val progress = Animatable(0f)

    var originRect by mutableStateOf(Rect.Zero)
        private set
    var isAnimatingExternal by mutableStateOf(false)
        private set
    var transitionTint by mutableStateOf(Color(0xFF0A84FF))
        private set

    // Spring matched to iOS SpringBoard zoom launch/dismiss curve
    private val openSpring = spring<Float>(
        dampingRatio = 0.85f,
        stiffness = 340f,
    )
    private val closeSpring = spring<Float>(
        dampingRatio = 0.88f,
        stiffness = 400f,
    )

    fun launchInternal(origin: Rect, tint: Color = Color(0xFF0A84FF)) {
        originRect = origin
        transitionTint = tint
        isAnimatingExternal = false
        scope.launch {
            progress.animateTo(1f, animationSpec = openSpring)
        }
    }

    fun closeInternal(onSettled: () -> Unit = {}) {
        scope.launch {
            progress.animateTo(0f, animationSpec = closeSpring)
            onSettled()
        }
    }

    fun playExternalLaunch(origin: Rect, onLaunchTrigger: () -> Unit) {
        originRect = origin
        isAnimatingExternal = true
        scope.launch {
            progress.animateTo(0.85f, animationSpec = spring(dampingRatio = 0.92f, stiffness = 620f))
            onLaunchTrigger()
        }
    }

    fun settleOnResume() {
        if (progress.value > 0.01f && isAnimatingExternal) {
            isAnimatingExternal = false
            scope.launch {
                progress.animateTo(0f, animationSpec = closeSpring)
            }
        }
    }

    fun snapOrSettle(target: Float, velocity: Float = 0f, onComplete: () -> Unit = {}) {
        scope.launch {
            progress.animateTo(
                targetValue = target.coerceIn(0f, 1f),
                initialVelocity = velocity,
                animationSpec = if (target > 0.5f) openSpring else closeSpring,
            )
            onComplete()
        }
    }
}
