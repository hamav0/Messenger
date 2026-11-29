package com.hamav.messenger.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.hamav.messenger.ui.theme.GlassMode
import com.hamav.messenger.ui.theme.LocalAppearance
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

private const val PRISM_LENS_SHADER = """
    uniform shader content;
    uniform float2 resolution;

    float sdRoundedBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + r;
        return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r;
    }

    half4 main(float2 fragCoord) {
        float2 halfSize = resolution * 0.5;
        float2 p = fragCoord - halfSize;
        float radius = min(halfSize.x, halfSize.y) * 0.65;

        float dist = sdRoundedBox(p, halfSize, radius);
        float edgeFactor = clamp(1.0 + dist / max(radius, 1.0), 0.0, 1.0);
        float rim = pow(edgeFactor, 2.0);

        float2 toCenter = -normalize(p + 0.0001);

        // Сильное стягивание фона к центру у краёв + выраженная RGB-дисперсия как на референсе
        float pull = rim * 34.0;
        float dispersion = rim * 14.0;

        float2 coordG = clamp(fragCoord + toCenter * pull, float2(0.0), resolution - 1.0);
        float2 coordR = clamp(coordG + toCenter * dispersion, float2(0.0), resolution - 1.0);
        float2 coordB = clamp(coordG - toCenter * dispersion, float2(0.0), resolution - 1.0);

        half r = content.eval(coordR).r;
        half g = content.eval(coordG).g;
        half b = content.eval(coordB).b;
        half a = content.eval(coordG).a;

        return half4(r, g, b, a);
    }
"""

@Composable
fun GlassSurface(
    style: LiquidGlassStyle,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val appearance = LocalAppearance.current
    val glassMode = appearance.glassMode
    val hazeState = LocalHazeState.current

    val prismShader = remember { RuntimeShader(PRISM_LENS_SHADER) }

    val glassFillBrush = if (glassMode == GlassMode.OFF) {
        Brush.verticalGradient(
            colors = listOf(
                appearance.activeBaseColor.copy(alpha = 0.88f),
                appearance.activeBaseColor.copy(alpha = 0.94f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                style.tintColor.copy(alpha = style.tintAlpha * 1.25f),
                style.tintColor.copy(alpha = style.tintAlpha * 0.45f),
                style.tintColor.copy(alpha = style.tintAlpha * 1.0f)
            ),
            start = Offset.Zero,
            end = Offset(800f, 800f)
        )
    }

    val rimBorderBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = style.borderHighlightAlpha),
            Color.White.copy(alpha = style.borderHighlightAlpha * 0.22f),
            Color.White.copy(alpha = style.borderHighlightAlpha * 0.6f)
        )
    )

    val blurModifier = if (hazeState != null && glassMode != GlassMode.OFF) {
        val effectiveBlur = if (glassMode == GlassMode.REFRACTION_LENS) 4.dp else style.blurRadius.dp
        Modifier.hazeEffect(
            state = hazeState,
            style = HazeStyle(
                backgroundColor = appearance.activeBaseColor,
                tints = listOf(
                    HazeTint(style.tintColor.copy(alpha = style.tintAlpha))
                ),
                blurRadius = effectiveBlur,
                noiseFactor = if (effectiveBlur > 15.dp) 0.04f else 0f
            )
        )
    } else {
        Modifier
    }

    val prismParentModifier = if (glassMode == GlassMode.REFRACTION_LENS) {
        Modifier
            .onSizeChanged { size ->
                if (size.width > 0 && size.height > 0) {
                    prismShader.setFloatUniform(
                        "resolution",
                        size.width.toFloat(),
                        size.height.toFloat()
                    )
                }
            }
            .graphicsLayer {
                renderEffect = RenderEffect
                    .createRuntimeShaderEffect(prismShader, "content")
                    .asComposeRenderEffect()
            }
    } else {
        Modifier
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .clip(style.shape)
            .border(
                width = style.borderWidth,
                brush = rimBorderBrush,
                shape = style.shape
            )
            .then(clickableModifier)
    ) {
        // Родительский узел с призматическим шейдером: получает на вход уже захваченный Haze фон!
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(prismParentModifier)
        ) {
            // Дочерний узел с захватом фона через Haze
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(blurModifier)
                    .background(brush = glassFillBrush, shape = style.shape)
                    .drawWithContent {
                        drawContent()
                        if (glassMode != GlassMode.OFF) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = style.borderHighlightAlpha * 0.25f),
                                        Color.Transparent
                                    ),
                                    startY = 0f,
                                    endY = size.height * 0.35f
                                )
                            )
                        }
                    }
            )
        }

        // Чёткий контент поверх стекла без какого-либо искажения
        Box(content = content)
    }
}
