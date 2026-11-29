package com.hamav.messenger.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class LiquidGlassStyle(
    val shape: Shape = RoundedCornerShape(20.dp),
    val tintColor: Color = Color.White,
    val tintAlpha: Float = 0.14f,
    val blurRadius: Float = 18f,
    val distortionStrength: Float = 0.12f,
    val aberrationShift: Float = 2.5f,
    val borderWidth: Dp = 1.dp,
    val borderHighlightAlpha: Float = 0.45f
)

object LiquidGlassPresets {
    val Frosted = LiquidGlassStyle(
        shape = RoundedCornerShape(20.dp),
        tintColor = Color.White,
        tintAlpha = 0.16f,
        blurRadius = 24f,
        distortionStrength = 0.08f,
        aberrationShift = 1.5f,
        borderWidth = 1.dp,
        borderHighlightAlpha = 0.45f
    )

    val ClearLens = LiquidGlassStyle(
        shape = RoundedCornerShape(16.dp),
        tintColor = Color.White,
        tintAlpha = 0.06f,
        blurRadius = 6f,
        distortionStrength = 0.24f,
        aberrationShift = 4.5f,
        borderWidth = 1.dp,
        borderHighlightAlpha = 0.6f
    )
}