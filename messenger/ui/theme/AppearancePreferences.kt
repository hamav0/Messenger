package com.hamav.messenger.ui.theme

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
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
        titleResId = R.string.themeCosmos,
        baseColor = Color(0xFF0D1117),
        primaryGlow = Color(0xFF2563EB).copy(alpha = 0.45f),
        secondaryGlow = Color(0xFF7C3AED).copy(alpha = 0.36f),
        accentGlow = Color(0xFF06B6D4).copy(alpha = 0.28f)
    ),
    EMERALD(
        titleResId = R.string.themeEmerald,
        baseColor = Color(0xFF071512),
        primaryGlow = Color(0xFF059669).copy(alpha = 0.45f),
        secondaryGlow = Color(0xFF0D9488).copy(alpha = 0.36f),
        accentGlow = Color(0xFF34D399).copy(alpha = 0.25f)
    ),
    SUNSET(
        titleResId = R.string.themeSunset,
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
        titleResId = R.string.themeCosmos,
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
    CUSTOM(R.string.glassCustom),
    OFF(R.string.glassOff)
}

@Immutable
data class CustomGlassParams(
    val blurRadius: Float = 14f,
    val tintAlpha: Float = 0.14f,
    val borderHighlightAlpha: Float = 0.45f,
    val cornerRadiusDp: Float = 20f,
    val refractionPull: Float = 24f,
    val dispersion: Float = 10f
) {
    fun toLiquidGlassStyle(): LiquidGlassStyle = LiquidGlassPresets.ClearLens.copy(
        blurRadius = blurRadius,
        tintAlpha = tintAlpha,
        borderHighlightAlpha = borderHighlightAlpha,
        shape = RoundedCornerShape(cornerRadiusDp.dp)
    )
}
data class FullThemePreset(
    val id: String,
    @StringRes val titleResId: Int,
    val baseColor: Color,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val textColor: Color,
    val accentColor: Color,
    val warningColor: Color
)

val fullThemePresets = listOf(
    FullThemePreset(
        id = "cosmos",
        titleResId = R.string.themeCosmos,
        baseColor = Color(0xFF0D1117),
        primaryGlow = Color(0xFF2563EB),
        secondaryGlow = Color(0xFF7C3AED),
        textColor = Color(0xFFF8FAFC),
        accentColor = Color(0xFF38BDF8),
        warningColor = Color(0xFFFBBF24)
    ),
    FullThemePreset(
        id = "emerald",
        titleResId = R.string.themeEmerald,
        baseColor = Color(0xFF061410),
        primaryGlow = Color(0xFF059669),
        secondaryGlow = Color(0xFF0D9488),
        textColor = Color(0xFFECFDF5),
        accentColor = Color(0xFF34D399),
        warningColor = Color(0xFFFACC15)
    ),
    FullThemePreset(
        id = "sunset",
        titleResId = R.string.themeSunset,
        baseColor = Color(0xFF160A18),
        primaryGlow = Color(0xFFDB2777),
        secondaryGlow = Color(0xFFEA580C),
        textColor = Color(0xFFFFF1F2),
        accentColor = Color(0xFFFB7185),
        warningColor = Color(0xFFFB923C)
    ),
    FullThemePreset(
        id = "cyber",
        titleResId = R.string.themeCyber,
        baseColor = Color(0xFF0E0A1F),
        primaryGlow = Color(0xFF7C3AED),
        secondaryGlow = Color(0xFF06B6D4),
        textColor = Color(0xFFF5F3FF),
        accentColor = Color(0xFFC084FC),
        warningColor = Color(0xFFF43F5E)
    ),
    FullThemePreset(
        id = "amber_dark",
        titleResId = R.string.themeAmberDark,
        baseColor = Color(0xFF12110E),
        primaryGlow = Color(0xFFD97706),
        secondaryGlow = Color(0xFF475569),
        textColor = Color(0xFFFEF3C7),
        accentColor = Color(0xFFFBBF24),
        warningColor = Color(0xFFFB7185)
    ),
    FullThemePreset(
        id = "arctic",
        titleResId = R.string.themeArctic,
        baseColor = Color(0xFF08141E),
        primaryGlow = Color(0xFF0284C7),
        secondaryGlow = Color(0xFF38BDF8),
        textColor = Color(0xFFF0F9FF),
        accentColor = Color(0xFF7DD3FC),
        warningColor = Color(0xFFFDE047)
    )
)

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
    val customGlassParams: CustomGlassParams = CustomGlassParams(),
    val textColorPreset: TextColorPreset = TextColorPreset.WHITE,
    val customTextColor: Color = Color(0xFFF8FAFC),
    val accentColorPreset: AccentColorPreset = AccentColorPreset.SKY,
    val customAccentColor: Color = Color(0xFF38BDF8),
    val warningColorPreset: WarningColorPreset = WarningColorPreset.AMBER,
    val customWarningColor: Color = Color(0xFFFBBF24),
    val use24HourFormat: Boolean = true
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

    fun cardGlassStyle(): LiquidGlassStyle = when (glassMode) {
        GlassMode.FROSTED, GlassMode.ADAPTIVE -> LiquidGlassPresets.Frosted
        GlassMode.CLEAR_LENS, GlassMode.REFRACTION_LENS -> LiquidGlassPresets.ClearLens
        GlassMode.CUSTOM -> customGlassParams.toLiquidGlassStyle()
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
        GlassMode.CUSTOM -> customGlassParams.toLiquidGlassStyle()
        GlassMode.OFF -> LiquidGlassPresets.ClearLens.copy(
            blurRadius = 0f,
            tintAlpha = 0.85f,
            borderHighlightAlpha = 0.25f
        )
    }
}

val LocalAppearance = staticCompositionLocalOf { AppearanceState() }

class AppearancePreferences(context: Context) {

    fun setUse24HourFormat(use24h: Boolean) {
        prefs.edit { putBoolean("use_24h", use24h) }
        _state.value = _state.value.copy(use24HourFormat = use24h)
    }

    private val prefs = context.applicationContext
        .getSharedPreferences("messenger_appearance", Context.MODE_PRIVATE)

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

        val customGlass = CustomGlassParams(
            blurRadius = prefs.getFloat("cg_blur", 14f),
            tintAlpha = prefs.getFloat("cg_tint", 0.14f),
            borderHighlightAlpha = prefs.getFloat("cg_border", 0.45f),
            cornerRadiusDp = prefs.getFloat("cg_corner", 20f),
            refractionPull = prefs.getFloat("cg_pull", 24f),
            dispersion = prefs.getFloat("cg_disp", 10f)
        )

        return AppearanceState(
            backdropPreset = backdrop,
            customBaseColor = customBase,
            customPrimaryGlow = customPrimary,
            customSecondaryGlow = customSecondary,
            glassMode = glass,
            customGlassParams = customGlass,
            textColorPreset = text,
            customTextColor = customText,
            accentColorPreset = accent,
            customAccentColor = customAccent,
            warningColorPreset = warning,
            customWarningColor = customWarning,
            use24HourFormat = prefs.getBoolean("use_24h", true)
        )
    }
    fun applyFullTheme(theme: FullThemePreset) {
        setCustomBackdropColors(theme.baseColor, theme.primaryGlow, theme.secondaryGlow)
        setCustomTextColor(theme.textColor)
        setCustomAccentColor(theme.accentColor)
        setCustomWarningColor(theme.warningColor)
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
        val currentState = _state.value
        if (mode == GlassMode.CUSTOM && currentState.glassMode != GlassMode.CUSTOM) {
            // Копируем параметры того режима, который был выбран перед «Своим стилем»
            val copiedParams = when (currentState.glassMode) {
                GlassMode.FROSTED, GlassMode.ADAPTIVE -> CustomGlassParams(
                    blurRadius = LiquidGlassPresets.Frosted.blurRadius,
                    tintAlpha = LiquidGlassPresets.Frosted.tintAlpha,
                    borderHighlightAlpha = LiquidGlassPresets.Frosted.borderHighlightAlpha,
                    cornerRadiusDp = 20f,
                    refractionPull = 0f,
                    dispersion = 0f
                )
                GlassMode.CLEAR_LENS -> CustomGlassParams(
                    blurRadius = LiquidGlassPresets.ClearLens.blurRadius,
                    tintAlpha = LiquidGlassPresets.ClearLens.tintAlpha,
                    borderHighlightAlpha = LiquidGlassPresets.ClearLens.borderHighlightAlpha,
                    cornerRadiusDp = 20f,
                    refractionPull = 0f,
                    dispersion = 0f
                )
                GlassMode.REFRACTION_LENS -> CustomGlassParams(
                    blurRadius = 4f,
                    tintAlpha = LiquidGlassPresets.ClearLens.tintAlpha,
                    borderHighlightAlpha = LiquidGlassPresets.ClearLens.borderHighlightAlpha,
                    cornerRadiusDp = 20f,
                    refractionPull = 34f,
                    dispersion = 14f
                )
                GlassMode.OFF -> CustomGlassParams(
                    blurRadius = 0f,
                    tintAlpha = 0.85f,
                    borderHighlightAlpha = 0.25f,
                    cornerRadiusDp = 20f,
                    refractionPull = 0f,
                    dispersion = 0f
                )
                GlassMode.CUSTOM -> currentState.customGlassParams
            }
            setCustomGlassParams(copiedParams)
        } else {
            prefs.edit { putString("glass", mode.name) }
            _state.value = currentState.copy(glassMode = mode)
        }
    }
    fun setCustomGlassParams(params: CustomGlassParams) {
        prefs.edit {
            putString("glass", GlassMode.CUSTOM.name)
            putFloat("cg_blur", params.blurRadius)
            putFloat("cg_tint", params.tintAlpha)
            putFloat("cg_border", params.borderHighlightAlpha)
            putFloat("cg_corner", params.cornerRadiusDp)
            putFloat("cg_pull", params.refractionPull)
            putFloat("cg_disp", params.dispersion)
        }
        _state.value = _state.value.copy(
            glassMode = GlassMode.CUSTOM,
            customGlassParams = params
        )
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