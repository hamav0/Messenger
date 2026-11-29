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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hamav.messenger.R
import com.hamav.messenger.ui.components.GlassSurface
import com.hamav.messenger.ui.components.LocalHazeState
import com.hamav.messenger.ui.theme.AccentColorPreset
import com.hamav.messenger.ui.theme.AppLanguage
import com.hamav.messenger.ui.theme.AppLocaleManager
import com.hamav.messenger.ui.theme.BackdropPreset
import com.hamav.messenger.ui.theme.GlassMode
import com.hamav.messenger.ui.theme.LocalAppearance
import com.hamav.messenger.ui.theme.TextColorPreset
import com.hamav.messenger.ui.theme.WarningColorPreset
import com.hamav.messenger.ui.theme.parseHexColor
import com.hamav.messenger.ui.theme.toHexRgb
import dev.chrisbanes.haze.hazeSource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceSettingsScreen(
    showBackButton: Boolean = true,
    onBackClick: () -> Unit,
    onSelectBackdrop: (BackdropPreset) -> Unit,
    onSelectCustomColors: (base: Color, primary: Color, secondary: Color) -> Unit,
    onSelectGlassMode: (GlassMode) -> Unit,
    onSelectTextColor: (TextColorPreset) -> Unit,
    onSelectCustomTextColor: (Color) -> Unit,
    onSelectAccentColor: (AccentColorPreset) -> Unit,
    onSelectCustomAccentColor: (Color) -> Unit,
    onSelectWarningColor: (WarningColorPreset) -> Unit,
    onSelectCustomWarningColor: (Color) -> Unit,
    bottomBarPadding: Dp = 88.dp,
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppearance.current
    val hazeState = LocalHazeState.current
    val context = LocalContext.current
    val currentLanguage = remember { AppLocaleManager.getCurrentLanguage(context) }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    var baseHex by remember(appearance.customBaseColor) {
        mutableStateOf(appearance.customBaseColor.toHexRgb())
    }
    var primaryHex by remember(appearance.customPrimaryGlow) {
        mutableStateOf(appearance.customPrimaryGlow.toHexRgb())
    }
    var secondaryHex by remember(appearance.customSecondaryGlow) {
        mutableStateOf(appearance.customSecondaryGlow.toHexRgb())
    }
    var textHex by remember(appearance.customTextColor) {
        mutableStateOf(appearance.customTextColor.toHexRgb())
    }
    var accentHex by remember(appearance.customAccentColor) {
        mutableStateOf(appearance.customAccentColor.toHexRgb())
    }
    var warningHex by remember(appearance.customWarningColor) {
        mutableStateOf(appearance.customWarningColor.toHexRgb())
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Скроллируемый контент на весь экран — проходит прямо под верхней шапкой и нижней панелью!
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
            // Живое превью карточки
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

            // Выбор языка приложения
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

            // 1. Пресеты фона и ввод своих HEX-цветов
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
                            text = stringResource(R.string.backgroundDescription),
                            style = MaterialTheme.typography.titleSmall,
                            color = appearance.primaryTextColor
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BackdropPreset.entries
                                .filter { it != BackdropPreset.CUSTOM }
                                .forEach { preset ->
                                    FilterChip(
                                        selected = appearance.backdropPreset == preset,
                                        onClick = { onSelectBackdrop(preset) },
                                        label = { Text(stringResource(preset.titleResId)) }
                                    )
                                }
                        }
                        HexColorField(
                            label = stringResource(R.string.background),
                            value = baseHex,
                            onValueChange = { baseHex = it }
                        )
                        HexColorField(
                            label = stringResource(R.string.bloom1),
                            value = primaryHex,
                            onValueChange = { primaryHex = it }
                        )
                        HexColorField(
                            label = stringResource(R.string.bloom2),
                            value = secondaryHex,
                            onValueChange = { secondaryHex = it }
                        )
                        val parsedBase = parseHexColor(baseHex)
                        val parsedPrimary = parseHexColor(primaryHex)
                        val parsedSecondary = parseHexColor(secondaryHex)
                        Button(
                            onClick = {
                                if (parsedBase != null && parsedPrimary != null && parsedSecondary != null) {
                                    onSelectCustomColors(parsedBase, parsedPrimary, parsedSecondary)
                                }
                            },
                            enabled = parsedBase != null && parsedPrimary != null && parsedSecondary != null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = appearance.accentColor,
                                contentColor = Color(0xFF0D1117)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.applyHex))
                        }
                    }
                }
            }
// 2. Тип жидкого стекла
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
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = appearance.glassMode == mode,
                                    onClick = { onSelectGlassMode(mode) },
                                    label = { Text(stringResource(mode.titleResId)) }
                                )
                            }
                        }
                    }
                }
            }
// 3. Цвет текста (пресеты + свой HEX)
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
                            text = stringResource(R.string.textHex),
                            style = MaterialTheme.typography.titleSmall,
                            color = appearance.primaryTextColor
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            TextColorPreset.entries
                                .filter { it != TextColorPreset.CUSTOM }
                                .forEach { preset ->
                                    val isSelected = appearance.textColorPreset == preset
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(preset.color)
                                            .border(
                                                width = if (isSelected) 3.dp else 1.dp,
                                                color = if (isSelected) appearance.accentColor else Color.White.copy(alpha = 0.4f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                textHex = preset.color.toHexRgb()
                                                onSelectTextColor(preset)
                                            }
                                    )
                                }
                        }
                        HexColorField(
                            label = stringResource(R.string.customTextHex),
                            value = textHex,
                            onValueChange = { textHex = it }
                        )
                        val parsedText = parseHexColor(textHex)
                        Button(
                            onClick = {
                                if (parsedText != null) {
                                    onSelectCustomTextColor(parsedText)
                                }
                            },
                            enabled = parsedText != null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = appearance.accentColor,
                                contentColor = Color(0xFF0D1117)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.applyTextHex))
                        }
                    }
                }
            }
// 4. Акцентный цвет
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
                            text = stringResource(R.string.accentHex),
                            style = MaterialTheme.typography.titleSmall,
                            color = appearance.primaryTextColor
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            AccentColorPreset.entries
                                .filter { it != AccentColorPreset.CUSTOM }
                                .forEach { preset ->
                                    val isSelected = appearance.accentColorPreset == preset
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(preset.color)
                                            .border(
                                                width = if (isSelected) 3.dp else 1.dp,
                                                color = if (isSelected) appearance.primaryTextColor else Color.White.copy(alpha = 0.4f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                accentHex = preset.color.toHexRgb()
                                                onSelectAccentColor(preset)
                                            }
                                    )
                                }
                        }
                        HexColorField(
                            label = stringResource(R.string.customAccentColor),
                            value = accentHex,
                            onValueChange = { accentHex = it }
                        )
                        val parsedAccent = parseHexColor(accentHex)
                        Button(
                            onClick = {
                                if (parsedAccent != null) {
                                    onSelectCustomAccentColor(parsedAccent)
                                }
                            },
                            enabled = parsedAccent != null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = appearance.accentColor,
                                contentColor = Color(0xFF0D1117)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.applyAccentHex))
                        }
                    }
                }
            }
// 5. Третий цвет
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
                            text = stringResource(R.string.warningHex),
                            style = MaterialTheme.typography.titleSmall,
                            color = appearance.primaryTextColor
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            WarningColorPreset.entries
                                .filter { it != WarningColorPreset.CUSTOM }
                                .forEach { preset ->
                                    val isSelected = appearance.warningColorPreset == preset
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(preset.color)
                                            .border(
                                                width = if (isSelected) 3.dp else 1.dp,
                                                color = if (isSelected) appearance.primaryTextColor else Color.White.copy(alpha = 0.4f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                warningHex = preset.color.toHexRgb()
                                                onSelectWarningColor(preset)
                                            }
                                    )
                                }
                        }
                        HexColorField(
                            label = stringResource(R.string.customWarningHex),
                            value = warningHex,
                            onValueChange = { warningHex = it }
                        )
                        val parsedWarning = parseHexColor(warningHex)
                        Button(
                            onClick = {
                                if (parsedWarning != null) {
                                    onSelectCustomWarningColor(parsedWarning)
                                }
                            },
                            enabled = parsedWarning != null,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = appearance.warningColor,
                                contentColor = Color(0xFF0D1117)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.applyCustomWarning))
                        }
                    }
                }
            }
        }
// Плавающая верхняя стеклянная шапка — размер и шрифт (titleLarge) идентичны всем остальным вкладкам!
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
                            contentDescription = stringResource(id = R.string.back_button),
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
}
@Composable
private fun HexColorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val appearance = LocalAppearance.current
    val previewColor = parseHexColor(value)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(previewColor ?: Color.Transparent)
                .border(
                    width = 1.5.dp,
                    color = if (previewColor != null) Color.White.copy(alpha = 0.7f) else Color(0xFFEF4444),
                    shape = CircleShape
                )
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            isError = previewColor == null,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = appearance.primaryTextColor
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = appearance.primaryTextColor,
                unfocusedTextColor = appearance.primaryTextColor,
                focusedBorderColor = appearance.accentColor,
                unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                focusedLabelColor = appearance.accentColor,
                unfocusedLabelColor = appearance.secondaryTextColor,
                cursorColor = appearance.accentColor
            ),
            modifier = Modifier.weight(1f)
        )
    }
}