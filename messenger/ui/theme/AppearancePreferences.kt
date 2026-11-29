package com.hamav.messenger.ui.theme

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.edit
import androidx.core.graphics.toColorInt
import com.hamav.messenger.R
import com.hamav.messenger.ui.components.LiquidGlassPresets
import com.hamav.messenger.ui.components.LiquidGlassStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

fun parseHexColor(input: String): Color? {
    val cleaned = input.trim().removePrefix("#")
    val normalized = when (cleaned.length) {
        3 -> cleaned.map { "$it$it" }.joinToString("")
        6, 8 -> cleaned
        else -> return null
    }
    return runCatching { Color("#$normalized".toColorInt()) }.getOrNull()
}

fun Color.toHexRgb(): String {
    val argb = this.toArgb()
    return String.format("#%06X", 0xFFFFFF and argb)
}

enum class BackdropPreset(
    @StringRes val titleResId: Int,
    val baseColor: Color,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val accentGlow: Color
) {
    COSMOS(
        titleResId = R.string.presetCosmos,
        baseColor = Color(0xFF0D1117),
        primaryGlow = Color(0xFF2563EB).copy(alpha = 0.45f),
        secondaryGlow = Color(0xFF7C3AED).copy(alpha = 0.36f),
        accentGlow = Color(0xFF06B6D4).copy(alpha = 0.28f)
    ),
    EMERALD(
        titleResId = R.string.presetEmerald,
        baseColor = Color(0xFF071512),
        primaryGlow = Color(0xFF059669).copy(alpha = 0.45f),
        secondaryGlow = Color(0xFF0D9488).copy(alpha = 0.36f),
        accentGlow = Color(0xFF34D399).copy(alpha = 0.25f)
    ),
    SUNSET(
        titleResId = R.string.presetSunset,
        baseColor = Color(0xFF160B18),
        primaryGlow = Color(0xFFDB2777).copy(alpha = 0.42f),
        secondaryGlow = Color(0xFFEA580C).copy(alpha = 0.35f),
        accentGlow = Color(0xFF9333EA).copy(alpha = 0.30f)
    ),
    GRAPHITE(
        titleResId = R.string.presetGraphite,
        baseColor = Color(0xFF111318),
        primaryGlow = Color(0xFF475569).copy(alpha = 0.38f),
        secondaryGlow = Color(0xFF334155).copy(alpha = 0.32f),
        accentGlow = Color(0xFF64748B).copy(alpha = 0.22f)
    ),
    CUSTOM(
        titleResId = R.string.presetCosmos,
        baseColor = Color(0xFF0D1117),
        primaryGlow = Color(0xFF2563EB).copy(alpha = 0.45f),
        secondaryGlow = Color(0xFF7C3AED).copy(alpha = 0.36f),
        accentGlow = Color(0xFF06B6D4).copy(alpha = 0.28f)
    )
}

enum class GlassMode(@StringRes val titleResId: Int) {
    FROSTED(R.string.glassFrosted),
    CLEAR_LENS(R.string.glassClear),
    ADAPTIVE(R.string.glassAdaptive),
    REFRACTION_LENS(R.string.glassRefraction),
    OFF(R.string.glassOff)
}


enum class TextColorPreset(val color: Color) {
    WHITE(Color(0xFFF8FAFC)),
    ICE_BLUE(Color(0xFFBAE6FD)),
    WARM_CREAM(Color(0xFFFEF3C7)),
    MINT(Color(0xFFA7F3D0)),
    CUSTOM(Color(0xFFF8FAFC))
}

enum class AccentColorPreset(val color: Color) {
    SKY(Color(0xFF38BDF8)),
    EMERALD(Color(0xFF34D399)),
    AMBER(Color(0xFFFBBF24)),
    ROSE(Color(0xFFFB7185)),
    CUSTOM(Color(0xFF38BDF8))
}

enum class WarningColorPreset(val color: Color) {
    AMBER(Color(0xFFFBBF24)),
    CORAL(Color(0xFFFB7185)),
    ORANGE(Color(0xFFFB923C)),
    GOLD(Color(0xFFFACC15)),
    CUSTOM(Color(0xFFFBBF24))
}

@Immutable
data class AppearanceState(
    val backdropPreset: BackdropPreset = BackdropPreset.COSMOS,
    val customBaseColor: Color = Color(0xFF0D1117),
    val customPrimaryGlow: Color = Color(0xFF2563EB),
    val customSecondaryGlow: Color = Color(0xFF7C3AED),
    val glassMode: GlassMode = GlassMode.FROSTED,
    val textColorPreset: TextColorPreset = TextColorPreset.WHITE,
    val customTextColor: Color = Color(0xFFF8FAFC),
    val accentColorPreset: AccentColorPreset = AccentColorPreset.SKY,
    val customAccentColor: Color = Color(0xFF38BDF8),
    val warningColorPreset: WarningColorPreset = WarningColorPreset.AMBER,
    val customWarningColor: Color = Color(0xFFFBBF24)
) {
    val warningColor: Color
        get() = if (warningColorPreset == WarningColorPreset.CUSTOM) customWarningColor else warningColorPreset.color

    val activeBaseColor: Color
        get() = if (backdropPreset == BackdropPreset.CUSTOM) customBaseColor else backdropPreset.baseColor

    val activePrimaryGlow: Color
        get() = if (backdropPreset == BackdropPreset.CUSTOM) customPrimaryGlow.copy(alpha = 0.45f) else backdropPreset.primaryGlow

    val activeSecondaryGlow: Color
        get() = if (backdropPreset == BackdropPreset.CUSTOM) customSecondaryGlow.copy(alpha = 0.36f) else backdropPreset.secondaryGlow

    val activeAccentGlow: Color
        get() = if (backdropPreset == BackdropPreset.CUSTOM) customPrimaryGlow.copy(alpha = 0.25f) else backdropPreset.accentGlow

    val primaryTextColor: Color
        get() = if (textColorPreset == TextColorPreset.CUSTOM) customTextColor else textColorPreset.color

    val secondaryTextColor: Color
        get() = primaryTextColor.copy(alpha = 0.72f)

    val accentColor: Color
        get() = if (accentColorPreset == AccentColorPreset.CUSTOM) customAccentColor else accentColorPreset.color

    fun isGlassDisabled(): Boolean = glassMode == GlassMode.OFF
    fun isRefractionLens(): Boolean = glassMode == GlassMode.REFRACTION_LENS

    fun cardGlassStyle(): LiquidGlassStyle = when (glassMode) {
        GlassMode.FROSTED, GlassMode.ADAPTIVE -> LiquidGlassPresets.Frosted
        GlassMode.CLEAR_LENS, GlassMode.REFRACTION_LENS -> LiquidGlassPresets.ClearLens
        GlassMode.OFF -> LiquidGlassPresets.ClearLens.copy(
            blurRadius = 0f,
            tintAlpha = 0.85f,
            borderHighlightAlpha = 0.25f
        )
    }

    fun bubbleGlassStyle(isOutgoing: Boolean): LiquidGlassStyle = when (glassMode) {
        GlassMode.FROSTED -> LiquidGlassPresets.Frosted
        GlassMode.CLEAR_LENS, GlassMode.REFRACTION_LENS -> LiquidGlassPresets.ClearLens
        GlassMode.ADAPTIVE -> if (isOutgoing) LiquidGlassPresets.ClearLens else LiquidGlassPresets.Frosted
        GlassMode.OFF -> LiquidGlassPresets.ClearLens.copy(
            blurRadius = 0f,
            tintAlpha = 0.85f,
            borderHighlightAlpha = 0.25f
        )
    }
}

val LocalAppearance = staticCompositionLocalOf { AppearanceState() }

class AppearancePreferences(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("hamav_appearance", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppearanceState> = _state.asStateFlow()

    private fun load(): AppearanceState {
        val backdrop = prefs.getString("backdrop", null)
            ?.let { runCatching { BackdropPreset.valueOf(it) }.getOrNull() }
            ?: BackdropPreset.COSMOS
        val glass = prefs.getString("glass", null)
            ?.let { runCatching { GlassMode.valueOf(it) }.getOrNull() }
            ?: GlassMode.FROSTED
        val text = prefs.getString("text", null)
            ?.let { runCatching { TextColorPreset.valueOf(it) }.getOrNull() }
            ?: TextColorPreset.WHITE
        val accent = prefs.getString("accent", null)
            ?.let { runCatching { AccentColorPreset.valueOf(it) }.getOrNull() }
            ?: AccentColorPreset.SKY
        val warning = prefs.getString("warning", null)
            ?.let { runCatching { WarningColorPreset.valueOf(it) }.getOrNull() }
            ?: WarningColorPreset.AMBER

        val customBase = prefs.getString("custom_base", null)?.let(::parseHexColor) ?: Color(0xFF0D1117)
        val customPrimary = prefs.getString("custom_primary", null)?.let(::parseHexColor) ?: Color(0xFF2563EB)
        val customSecondary = prefs.getString("custom_secondary", null)?.let(::parseHexColor) ?: Color(0xFF7C3AED)
        val customText = prefs.getString("custom_text", null)?.let(::parseHexColor) ?: Color(0xFFF8FAFC)
        val customAccent = prefs.getString("custom_accent", null)?.let(::parseHexColor) ?: Color(0xFF38BDF8)
        val customWarning = prefs.getString("custom_warning", null)?.let(::parseHexColor) ?: Color(0xFFFBBF24)

        return AppearanceState(
            backdropPreset = backdrop,
            customBaseColor = customBase,
            customPrimaryGlow = customPrimary,
            customSecondaryGlow = customSecondary,
            glassMode = glass,
            textColorPreset = text,
            customTextColor = customText,
            accentColorPreset = accent,
            customAccentColor = customAccent,
            warningColorPreset = warning,
            customWarningColor = customWarning
        )
    }

    fun setBackdrop(preset: BackdropPreset) {
        prefs.edit { putString("backdrop", preset.name) }
        _state.value = _state.value.copy(backdropPreset = preset)
    }

    fun setCustomBackdropColors(base: Color, primary: Color, secondary: Color) {
        prefs.edit {
            putString("backdrop", BackdropPreset.CUSTOM.name)
            putString("custom_base", base.toHexRgb())
            putString("custom_primary", primary.toHexRgb())
            putString("custom_secondary", secondary.toHexRgb())
        }
        _state.value = _state.value.copy(
            backdropPreset = BackdropPreset.CUSTOM,
            customBaseColor = base,
            customPrimaryGlow = primary,
            customSecondaryGlow = secondary
        )
    }

    fun setGlassMode(mode: GlassMode) {
        prefs.edit { putString("glass", mode.name) }
        _state.value = _state.value.copy(glassMode = mode)
    }

    fun setTextColor(preset: TextColorPreset) {
        prefs.edit { putString("text", preset.name) }
        _state.value = _state.value.copy(textColorPreset = preset)
    }

    fun setCustomTextColor(color: Color) {
        prefs.edit {
            putString("text", TextColorPreset.CUSTOM.name)
            putString("custom_text", color.toHexRgb())
        }
        _state.value = _state.value.copy(
            textColorPreset = TextColorPreset.CUSTOM,
            customTextColor = color
        )
    }

    fun setAccentColor(preset: AccentColorPreset) {
        prefs.edit { putString("accent", preset.name) }
        _state.value = _state.value.copy(accentColorPreset = preset)
    }

    fun setCustomAccentColor(color: Color) {
        prefs.edit {
            putString("accent", AccentColorPreset.CUSTOM.name)
            putString("custom_accent", color.toHexRgb())
        }
        _state.value = _state.value.copy(
            accentColorPreset = AccentColorPreset.CUSTOM,
            customAccentColor = color
        )
    }
    fun setWarningColor(preset: WarningColorPreset) {
        prefs.edit { putString("warning", preset.name) }
        _state.value = _state.value.copy(warningColorPreset = preset)
    }
    fun setCustomWarningColor(color: Color) {
        prefs.edit {
            putString("warning", WarningColorPreset.CUSTOM.name)
            putString("custom_warning", color.toHexRgb())
        }
        _state.value = _state.value.copy(
            warningColorPreset = WarningColorPreset.CUSTOM,
            customWarningColor = color
        )
    }
}