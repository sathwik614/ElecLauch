package com.example.ui.glass

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset

/**
 * Spring animation specs calibrated directly from SwiftUI (response, dampingFraction)
 * to recreate authentic iPhone physics without sluggish overshoot or frame drops.
 */
object ElecMotion {
    // SwiftUI .spring(response: 0.28, dampingFraction: 0.82)
    val iOSSnappy = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = 750f,
    )

    // SwiftUI .spring(response: 0.38, dampingFraction: 0.86)
    val iOSBalanced = spring<Float>(
        dampingRatio = 0.86f,
        stiffness = 380f,
    )

    // SwiftUI .spring(response: 0.36, dampingFraction: 0.68)
    val iOSBouncy = spring<Float>(
        dampingRatio = 0.68f,
        stiffness = 420f,
    )

    val iOSBouncyDp = spring<Dp>(
        dampingRatio = 0.68f,
        stiffness = 420f,
    )

    // SwiftUI .spring(response: 0.48, dampingFraction: 0.90)
    val iOSFluid = spring<Float>(
        dampingRatio = 0.90f,
        stiffness = 260f,
    )

    val iOSOffsetSpring = spring<IntOffset>(
        dampingRatio = 0.84f,
        stiffness = 420f,
    )

    val iOSMicroSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 1200f,
    )

    /**
     * Rubber-band resistance curve mirroring UIScrollView overscroll feel.
     */
    fun rubberBand(distance: Float, limit: Float = 240f, coefficient: Float = 0.55f): Float {
        if (distance == 0f) return 0f
        val absD = kotlin.math.abs(distance)
        val sign = if (distance >= 0f) 1f else -1f
        return sign * (1f - (1f / ((absD * coefficient / limit) + 1f))) * limit
    }
}

/**
 * Tactile iOS-like press bounce executed entirely on the RenderThread via graphicsLayer.
 */
fun Modifier.iosPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.90f,
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = if (isPressed) ElecMotion.iOSSnappy else ElecMotion.iOSBouncy,
        label = "ios_press_scale",
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
