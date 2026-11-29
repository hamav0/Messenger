package com.hamav.messenger.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.hamav.messenger.ui.theme.LocalAppearance
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

val LocalHazeState = staticCompositionLocalOf<HazeState?> { null }

@Composable
fun AmbientBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val appearance = LocalAppearance.current
    val baseColor = appearance.activeBaseColor
    val primaryGlow = appearance.activePrimaryGlow
    val secondaryGlow = appearance.activeSecondaryGlow
    val accentGlow = appearance.activeAccentGlow

    val hazeState = remember { HazeState() }

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        Box(modifier = modifier.fillMaxSize()) {
            // Источник фона, который будет размываться под стеклянными карточками
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(state = hazeState)
                    .background(baseColor)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primaryGlow, Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.18f),
                            radius = size.maxDimension * 0.58f
                        ),
                        radius = size.maxDimension * 0.58f,
                        center = Offset(size.width * 0.2f, size.height * 0.18f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(secondaryGlow, Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.45f),
                            radius = size.maxDimension * 0.52f
                        ),
                        radius = size.maxDimension * 0.52f,
                        center = Offset(size.width * 0.85f, size.height * 0.45f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accentGlow, Color.Transparent),
                            center = Offset(size.width * 0.35f, size.height * 0.82f),
                            radius = size.maxDimension * 0.48f
                        ),
                        radius = size.maxDimension * 0.48f,
                        center = Offset(size.width * 0.35f, size.height * 0.82f)
                    )
                }
            }

            // Контент поверх размываемого фона
            content()
        }
    }
}
