package com.hamav.messenger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.hamav.messenger.R
import com.hamav.messenger.ui.components.ColorWheelDialog
import com.hamav.messenger.ui.components.GlassSurface
import com.hamav.messenger.ui.components.LocalHazeState
import com.hamav.messenger.ui.theme.AccentColorPreset
import com.hamav.messenger.ui.theme.AppLanguage
import com.hamav.messenger.ui.theme.AppLocaleManager
import com.hamav.messenger.ui.theme.BackdropPreset
import com.hamav.messenger.ui.theme.CustomGlassParams
import com.hamav.messenger.ui.theme.FullThemePreset
import com.hamav.messenger.ui.theme.GlassMode
import com.hamav.messenger.ui.theme.LocalAppearance
import com.hamav.messenger.ui.theme.TextColorPreset
import com.hamav.messenger.ui.theme.WarningColorPreset
import com.hamav.messenger.ui.theme.fullThemePresets
import com.hamav.messenger.ui.theme.toHexRgb
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import java.util.Locale

private enum class EditableColorSlot {
    BASE, GLOW1, GLOW2, TEXT, ACCENT, WARNING
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceSettingsScreen(
    showBackButton: Boolean = true,
    onBackClick: () -> Unit,
    onSelectBackdrop: (BackdropPreset) -> Unit,
    onSelectCustomColors: (base: Color, primary: Color, secondary: Color) -> Unit,
    onSelectGlassMode: (GlassMode) -> Unit,
    onSelectCustomGlassParams: (CustomGlassParams) -> Unit = {},
    onSelectTextColor: (TextColorPreset) -> Unit,
    onSelectCustomTextColor: (Color) -> Unit,
    onSelectAccentColor: (AccentColorPreset) -> Unit,
    onSelectCustomAccentColor: (Color) -> Unit,
    onSelectWarningColor: (WarningColorPreset) -> Unit,
    onSelectCustomWarningColor: (Color) -> Unit,
    onSelectTimeFormat: (Boolean) -> Unit = {},
    bottomBarPadding: Dp = 88.dp,
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppearance.current
    val hazeState = LocalHazeState.current
    val context = LocalContext.current
    val currentLanguage = remember { AppLocaleManager.getCurrentLanguage(context) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var activeColorSlot by remember { mutableStateOf<EditableColorSlot?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        androidx.compose.runtime.key(appearance.glassMode) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(if (hazeState != null) Modifier.hazeSource(hazeState) else Modifier)
                .imePadding(),
            contentPadding = PaddingValues(
                top = statusBarTop + 80.dp,
                bottom = bottomBarPadding,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Живое превью цветов
            item {
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(R.string.primaryDescription),
                            style = MaterialTheme.typography.titleMedium,
                            color = appearance.primaryTextColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.secondaryDescription),
                            style = MaterialTheme.typography.bodySmall,
                            color = appearance.secondaryTextColor
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.accentDescription),
                            style = MaterialTheme.typography.labelMedium,
                            color = appearance.accentColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.warningDescription),
                            style = MaterialTheme.typography.labelMedium,
                            color = appearance.warningColor
                        )
                    }
                }
            }

            // 2. Выбор языка приложения
            item {
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.appLanguage),
                            style = MaterialTheme.typography.titleSmall,
                            color = appearance.primaryTextColor
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = currentLanguage == lang,
                                    onClick = { AppLocaleManager.setLanguage(context, lang) },
                                    label = { Text(stringResource(lang.labelResId)) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.timeFormatSection),
                            style = MaterialTheme.typography.titleSmall,
                            color = appearance.primaryTextColor
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = appearance.use24HourFormat,
                                onClick = { onSelectTimeFormat(true) },
                                label = { Text(stringResource(R.string.timeFormat24)) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = !appearance.use24HourFormat,
                                onClick = { onSelectTimeFormat(false) },
                                label = { Text(stringResource(R.string.timeFormat12)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Галерея готовых тем с мини-пузырями чата (как на референсе)
            item {
                ThemeGallerySection(
                    onApplyTheme = { theme ->
                        onSelectCustomColors(
                            theme.baseColor,
                            theme.primaryGlow,
                            theme.secondaryGlow
                        )
                        onSelectCustomTextColor(theme.textColor)
                        onSelectCustomAccentColor(theme.accentColor)
                        onSelectCustomWarningColor(theme.warningColor)
                    }
                )
            }

            // 4. Индивидуальная настройка каждого цвета через радиальный цветовой круг
            item {
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.paletteWheelTitle),
                            style = MaterialTheme.typography.titleSmall,
                            color = appearance.primaryTextColor
                        )

                        val slots = listOf(
                            Triple(
                                EditableColorSlot.BASE,
                                stringResource(R.string.colorSlotBase),
                                appearance.activeBaseColor
                            ),
                            Triple(
                                EditableColorSlot.GLOW1,
                                stringResource(R.string.colorSlotGlow1),
                                appearance.customPrimaryGlow
                            ),
                            Triple(
                                EditableColorSlot.GLOW2,
                                stringResource(R.string.colorSlotGlow2),
                                appearance.customSecondaryGlow
                            ),
                            Triple(
                                EditableColorSlot.TEXT,
                                stringResource(R.string.colorSlotText),
                                appearance.primaryTextColor
                            ),
                            Triple(
                                EditableColorSlot.ACCENT,
                                stringResource(R.string.colorSlotAccent),
                                appearance.accentColor
                            ),
                            Triple(
                                EditableColorSlot.WARNING,
                                stringResource(R.string.colorSlotWarning),
                                appearance.warningColor
                            )
                        )
                        slots.chunked(2).forEach { rowSlots ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowSlots.forEach { (slot, label, color) ->
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.06f))
                                            .border(
                                                width = 1.dp,
                                                color = Color.White.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { activeColorSlot = slot }
                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(
                                                    1.5.dp,
                                                    Color.White.copy(alpha = 0.7f),
                                                    CircleShape
                                                )
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = appearance.primaryTextColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = color.toHexRgb(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = appearance.secondaryTextColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
// 5. Тип жидкого стекла (ровная сетка 2 в ряд)
            item {
                GlassSurface(
                    style = appearance.cardGlassStyle(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.liquidGlassType),
                            style = MaterialTheme.typography.titleSmall,
                            color = appearance.primaryTextColor
                        )
                        val glassModes = GlassMode.entries
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            glassModes.chunked(2).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { mode ->
                                        FilterChip(
                                            selected = appearance.glassMode == mode,
                                            onClick = { onSelectGlassMode(mode) },
                                            label = {
                                                Text(
                                                    text = stringResource(mode.titleResId),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (rowItems.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
// 6. Конструктор параметров жидкого стекла (когда выбран «Свой стиль»)
            if (appearance.glassMode == GlassMode.CUSTOM) {
                item {
                    CustomGlassBuilderCard(
                        params = appearance.customGlassParams,
                        onParamsChange = onSelectCustomGlassParams
                    )
                }
            }
        }
    }
// Верхняя плавающая стеклянная шапка
        GlassSurface(
            style = appearance.cardGlassStyle(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.back_button),
                            contentDescription = stringResource(id = R.string.backButton),
                            tint = appearance.primaryTextColor
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = stringResource(R.string.interfaceCustomization),
                    style = MaterialTheme.typography.titleLarge,
                    color = appearance.primaryTextColor
                )
            }
        }
    }
// Диалог радиального цветового круга для выбранного слота
    activeColorSlot?.let { slot ->
        val (slotTitle, initialColor, defaultColor) = when (slot) {
            EditableColorSlot.BASE -> Triple(
                stringResource(R.string.colorSlotBase),
                appearance.activeBaseColor,
                Color(0xFF0D1117)
            )
            EditableColorSlot.GLOW1 -> Triple(
                stringResource(R.string.colorSlotGlow1),
                appearance.customPrimaryGlow,
                Color(0xFF2563EB)
            )
            EditableColorSlot.GLOW2 -> Triple(
                stringResource(R.string.colorSlotGlow2),
                appearance.customSecondaryGlow,
                Color(0xFF7C3AED)
            )
            EditableColorSlot.TEXT -> Triple(
                stringResource(R.string.colorSlotText),
                appearance.primaryTextColor,
                Color(0xFFF8FAFC)
            )
            EditableColorSlot.ACCENT -> Triple(
                stringResource(R.string.colorSlotAccent),
                appearance.accentColor,
                Color(0xFF38BDF8)
            )
            EditableColorSlot.WARNING -> Triple(
                stringResource(R.string.colorSlotWarning),
                appearance.warningColor,
                Color(0xFFFBBF24)
            )
        }
        ColorWheelDialog(
            title = slotTitle,
            initialColor = initialColor,
            defaultColor = defaultColor,
            onDismiss = { activeColorSlot = null },
            onConfirm = { newColor ->
                when (slot) {
                    EditableColorSlot.BASE -> onSelectCustomColors(
                        newColor,
                        appearance.customPrimaryGlow,
                        appearance.customSecondaryGlow
                    )
                    EditableColorSlot.GLOW1 -> onSelectCustomColors(
                        appearance.activeBaseColor,
                        newColor,
                        appearance.customSecondaryGlow
                    )
                    EditableColorSlot.GLOW2 -> onSelectCustomColors(
                        appearance.activeBaseColor,
                        appearance.customPrimaryGlow,
                        newColor
                    )
                    EditableColorSlot.TEXT -> onSelectCustomTextColor(newColor)
                    EditableColorSlot.ACCENT -> onSelectCustomAccentColor(newColor)
                    EditableColorSlot.WARNING -> onSelectCustomWarningColor(newColor)
                }
                activeColorSlot = null
            }
        )
    }
}
@Composable
private fun ThemeGallerySection(
    onApplyTheme: (FullThemePreset) -> Unit
) {
    val appearance = LocalAppearance.current
    GlassSurface(
        style = appearance.cardGlassStyle(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.themesGalleryTitle),
                style = MaterialTheme.typography.titleSmall,
                color = appearance.primaryTextColor
            )
            fullThemePresets.chunked(3).forEach { rowThemes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowThemes.forEach { theme ->
                        val isSelected =
                            appearance.activeBaseColor == theme.baseColor &&
                                    appearance.accentColor == theme.accentColor
                        ThemePreviewTile(
                            theme = theme,
                            isSelected = isSelected,
                            onClick = { onApplyTheme(theme) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun ThemePreviewTile(
    theme: FullThemePreset,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppearance.current
    val tileShape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
                .clip(tileShape)
                .background(theme.baseColor)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            theme.primaryGlow.copy(alpha = 0.65f),
                            theme.baseColor.copy(alpha = 0.85f),
                            theme.secondaryGlow.copy(alpha = 0.65f)
                        )
                    )
                )
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) appearance.accentColor else Color.White.copy(alpha = 0.22f),
                    shape = tileShape
                )
                .padding(8.dp)
        ) {
// Верхний мини-пузырь (исходящий с цветом акцента)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxWidth(0.76f)
                    .height(24.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 10.dp,
                            topEnd = 10.dp,
                            bottomStart = 10.dp,
                            bottomEnd = 3.dp
                        )
                    )
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                theme.accentColor.copy(alpha = 0.78f),
                                theme.primaryGlow.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
// Нижний мини-пузырь (входящий стеклянный)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(top = 18.dp)
                    .fillMaxWidth(0.72f)
                    .height(24.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 10.dp,
                            topEnd = 10.dp,
                            bottomStart = 3.dp,
                            bottomEnd = 10.dp
                        )
                    )
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(
                            topStart = 10.dp,
                            topEnd = 10.dp,
                            bottomStart = 3.dp,
                            bottomEnd = 10.dp
                        )
                    )
            )
// Точка третьего цвета предупреждений в правом нижнем углу
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(theme.warningColor)
            )
        }
        Text(
            text = stringResource(theme.titleResId),
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) appearance.accentColor else appearance.secondaryTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
@Composable
private fun CustomGlassBuilderCard(
    params: CustomGlassParams,
    onParamsChange: (CustomGlassParams) -> Unit
) {
    val appearance = LocalAppearance.current
    var helpDialogContent by remember { mutableStateOf<Pair<String, String>?>(null) }
    val blurTitle = stringResource(R.string.glassParamBlurName)
    val blurDesc = stringResource(R.string.glassParamBlurDesc)
    val tintTitle = stringResource(R.string.glassParamTintName)
    val tintDesc = stringResource(R.string.glassParamTintDesc)
    val borderTitle = stringResource(R.string.glassParamBorderName)
    val borderDesc = stringResource(R.string.glassParamBorderDesc)
    val cornerTitle = stringResource(R.string.glassParamCornerName)
    val cornerDesc = stringResource(R.string.glassParamCornerDesc)
    val pullTitle = stringResource(R.string.glassParamPullName)
    val pullDesc = stringResource(R.string.glassParamPullDesc)
    val dispTitle = stringResource(R.string.glassParamDispersionName)
    val dispDesc = stringResource(R.string.glassParamDispersionDesc)
    GlassSurface(
        style = appearance.cardGlassStyle(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.glassBuilderTitle),
                style = MaterialTheme.typography.titleSmall,
                color = appearance.primaryTextColor
            )
            val previewHaze = remember { HazeState() }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(0f)
                        .hazeSource(previewHaze)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    appearance.activePrimaryGlow.copy(alpha = 0.95f),
                                    appearance.activeBaseColor,
                                    appearance.activeSecondaryGlow.copy(alpha = 0.95f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.glassPreviewBackground),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2
                    )
                }
                CompositionLocalProvider(LocalHazeState provides previewHaze) {
                    GlassSurface(
                        style = params.toLiquidGlassStyle(),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .zIndex(1f)
                            .fillMaxWidth(0.84f)
                            .height(74.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.glassPreviewSample),
                                style = MaterialTheme.typography.titleSmall,
                                color = appearance.primaryTextColor
                            )
                        }
                    }
                }
            }
            GlassParamSlider(
                title = blurTitle,
                formattedValue = String.format(Locale.US, "%.2f dp", params.blurRadius),
                explanation = blurDesc,
                value = params.blurRadius,
                valueRange = 0f..40f,
                onValueChange = { onParamsChange(params.copy(blurRadius = it)) },
                onHelpClick = { helpDialogContent = it }
            )
            GlassParamSlider(
                title = tintTitle,
                formattedValue = String.format(Locale.US, "%.2f%%", params.tintAlpha * 100f),
                explanation = tintDesc,
                value = params.tintAlpha,
                valueRange = 0.02f..0.55f,
                onValueChange = { onParamsChange(params.copy(tintAlpha = it)) },
                onHelpClick = { helpDialogContent = it }
            )
            GlassParamSlider(
                title = borderTitle,
                formattedValue = String.format(Locale.US, "%.2f%%", params.borderHighlightAlpha * 100f),
                explanation = borderDesc,
                value = params.borderHighlightAlpha,
                valueRange = 0.05f..0.90f,
                onValueChange = { onParamsChange(params.copy(borderHighlightAlpha = it)) },
                onHelpClick = { helpDialogContent = it }
            )
            GlassParamSlider(
                title = cornerTitle,
                formattedValue = String.format(Locale.US, "%.2f dp", params.cornerRadiusDp),
                explanation = cornerDesc,
                value = params.cornerRadiusDp,
                valueRange = 4f..32f,
                onValueChange = { onParamsChange(params.copy(cornerRadiusDp = it)) },
                onHelpClick = { helpDialogContent = it }
            )
            GlassParamSlider(
                title = pullTitle,
                formattedValue = String.format(Locale.US, "%.2f", params.refractionPull),
                explanation = pullDesc,
                value = params.refractionPull,
                valueRange = 0f..50f,
                onValueChange = { onParamsChange(params.copy(refractionPull = it)) },
                onHelpClick = { helpDialogContent = it }
            )
            GlassParamSlider(
                title = dispTitle,
                formattedValue = String.format(Locale.US, "%.2f", params.dispersion),
                explanation = dispDesc,
                value = params.dispersion,
                valueRange = 0f..25f,
                onValueChange = { onParamsChange(params.copy(dispersion = it)) },
                onHelpClick = { helpDialogContent = it }
            )
        }
    }
    helpDialogContent?.let { (paramTitle, paramDesc) ->
        AlertDialog(
            onDismissRequest = { helpDialogContent = null },
            containerColor = appearance.activeBaseColor,
            titleContentColor = appearance.primaryTextColor,
            textContentColor = appearance.secondaryTextColor,
            title = { Text(paramTitle, style = MaterialTheme.typography.titleMedium) },
            text = { Text(paramDesc, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { helpDialogContent = null }) {
                    Text(stringResource(R.string.understood), color = appearance.accentColor)
                }
            }
        )
    }
}
@Composable
private fun GlassParamSlider(
    title: String,
    formattedValue: String,
    explanation: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onHelpClick: (Pair<String, String>) -> Unit
) {
    val appearance = LocalAppearance.current
    var showExactInput by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = appearance.primaryTextColor,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(appearance.accentColor.copy(alpha = 0.16f))
                    .clickable { showExactInput = true }
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = formattedValue,
                    style = MaterialTheme.typography.labelMedium,
                    color = appearance.accentColor
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(appearance.accentColor.copy(alpha = 0.2f))
                    .clickable { onHelpClick(title to explanation) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "?",
                    style = MaterialTheme.typography.labelMedium,
                    color = appearance.accentColor
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = appearance.accentColor,
                activeTrackColor = appearance.accentColor,
                inactiveTrackColor = appearance.secondaryTextColor.copy(alpha = 0.3f)
            )
        )
    }
    if (showExactInput) {
        var draft by remember(value) { mutableStateOf(String.format(Locale.US, "%.2f", value)) }
        AlertDialog(
            onDismissRequest = { showExactInput = false },
            containerColor = appearance.activeBaseColor,
            titleContentColor = appearance.primaryTextColor,
            title = { Text(title, style = MaterialTheme.typography.titleMedium) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = {
                        Text(
                            text = "${valueRange.start} – ${valueRange.endInclusive}",
                            color = appearance.secondaryTextColor
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = appearance.primaryTextColor),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = draft.replace(',', '.').toFloatOrNull()
                    if (parsed != null) {
                        onValueChange(parsed.coerceIn(valueRange.start, valueRange.endInclusive))
                    }
                    showExactInput = false
                }) {
                    Text(stringResource(R.string.save), color = appearance.accentColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExactInput = false }) {
                    Text(stringResource(R.string.cancel), color = appearance.secondaryTextColor)
                }
            }
        )
    }
}