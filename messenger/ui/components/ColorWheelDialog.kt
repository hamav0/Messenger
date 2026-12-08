package com.hamav.messenger.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hamav.messenger.R
import com.hamav.messenger.ui.theme.LocalAppearance
import com.hamav.messenger.ui.theme.toHexRgb
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun ColorWheelDialog(
    title: String,
    initialColor: Color,
    defaultColor: Color = initialColor,
    onDismiss: () -> Unit,
    onConfirm: (Color) -> Unit
) {
    val appearance = LocalAppearance.current

    val initialHsv = remember(initialColor) {
        FloatArray(3).also { AndroidColor.colorToHSV(initialColor.toArgb(), it) }
    }

    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1]) }
    var value by remember { mutableFloatStateOf(initialHsv[2]) }

    val selectedColor = remember(hue, saturation, value) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value)))
    }

    var rText by remember(selectedColor) { mutableStateOf(((selectedColor.red * 255).toInt()).toString()) }
    var gText by remember(selectedColor) { mutableStateOf(((selectedColor.green * 255).toInt()).toString()) }
    var bText by remember(selectedColor) { mutableStateOf(((selectedColor.blue * 255).toInt()).toString()) }

    fun updateFromRgb(rStr: String, gStr: String, bStr: String) {
        val r = rStr.toIntOrNull()?.coerceIn(0, 255) ?: return
        val g = gStr.toIntOrNull()?.coerceIn(0, 255) ?: return
        val b = bStr.toIntOrNull()?.coerceIn(0, 255) ?: return
        val hsv = FloatArray(3)
        AndroidColor.RGBToHSV(r, g, b, hsv)
        hue = hsv[0]
        saturation = hsv[1]
        value = hsv[2]
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = appearance.activeBaseColor,
        titleContentColor = appearance.primaryTextColor,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Верхний ряд: поля R, G, B и предпросмотр HEX
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RgbCompactField(
                        label = "R",
                        value = rText,
                        onValueChange = {
                            rText = it
                            updateFromRgb(it, gText, bText)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    RgbCompactField(
                        label = "G",
                        value = gText,
                        onValueChange = {
                            gText = it
                            updateFromRgb(rText, it, bText)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    RgbCompactField(
                        label = "B",
                        value = bText,
                        onValueChange = {
                            bText = it
                            updateFromRgb(rText, gText, it)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(selectedColor)
                                .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        )
                        Text(
                            text = selectedColor.toHexRgb(),
                            style = MaterialTheme.typography.labelSmall,
                            color = appearance.secondaryTextColor
                        )
                    }
                }

                // Радиальный цветовой круг + вертикальный слайдер яркости (Value)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Цветовой круг Hue-Saturation
                    Canvas(
                        modifier = Modifier
                            .size(200.dp)
                            .pointerInput(Unit) {
                                fun handleOffset(offset: Offset) {
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val dx = offset.x - cx
                                    val dy = offset.y - cy
                                    val radius = minOf(cx, cy)
                                    val dist = hypot(dx, dy).coerceAtMost(radius)
                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                    if (angle < 0f) angle += 360f
                                    hue = angle
                                    saturation = (dist / radius).coerceIn(0f, 1f)
                                }
                                detectTapGestures { handleOffset(it) }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val dx = change.position.x - cx
                                    val dy = change.position.y - cy
                                    val radius = minOf(cx, cy)
                                    val dist = hypot(dx, dy).coerceAtMost(radius)
                                    var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                    if (angle < 0f) angle += 360f
                                    hue = angle
                                    saturation = (dist / radius).coerceIn(0f, 1f)
                                }
                            }
                    ) {
                        val radius = size.minDimension / 2f
                        val sweepColors = listOf(
                            Color.Red, Color.Yellow, Color.Green,
                            Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                        )
                        drawCircle(
                            brush = Brush.sweepGradient(sweepColors, center = center),
                            radius = radius
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, Color.Transparent),
                                center = center,
                                radius = radius
                            ),
                            radius = radius
                        )

                        // Маркер выбранного оттенка
                        val rad = Math.toRadians(hue.toDouble())
                        val markerX = center.x + (cos(rad) * saturation * radius).toFloat()
                        val markerY = center.y + (sin(rad) * saturation * radius).toFloat()
                        drawCircle(
                            color = Color.White,
                            radius = 10.dp.toPx(),
                            center = Offset(markerX, markerY)
                        )
                        drawCircle(
                            color = selectedColor,
                            radius = 7.dp.toPx(),
                            center = Offset(markerX, markerY)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
// Вертикальный слайдер яркости (Value: от яркого к чёрному)
                    val fullBrightColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, saturation, 1f)))
                    Canvas(
                        modifier = Modifier
                            .width(28.dp)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    value = (1f - (offset.y / size.height)).coerceIn(0f, 1f)
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures { change, _ ->
                                    value = (1f - (change.position.y / size.height)).coerceIn(0f, 1f)
                                }
                            }
                    ) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(fullBrightColor, Color.Black)
                            )
                        )
                        val indicatorY = (1f - value) * size.height
                        drawCircle(
                            color = Color.White,
                            radius = 9.dp.toPx(),
                            center = Offset(size.width / 2f, indicatorY)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = {
                    val defHsv = FloatArray(3).also { AndroidColor.colorToHSV(defaultColor.toArgb(), it) }
                    hue = defHsv[0]
                    saturation = defHsv[1]
                    value = defHsv[2]
                }) {
                    Text(
                        text = stringResource(R.string.clearKeyButton).uppercase(),
                        color = appearance.secondaryTextColor
                    )
                }
                TextButton(onClick = { onConfirm(selectedColor) }) {
                    Text(
                        text = stringResource(R.string.save).uppercase(),
                        color = appearance.accentColor
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.cancel).uppercase(),
                    color = appearance.secondaryTextColor
                )
            }
        }
    )
}
@Composable
private fun RgbCompactField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val appearance = LocalAppearance.current
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 3) onValueChange(it) },
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = appearance.primaryTextColor,
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = appearance.primaryTextColor,
            unfocusedTextColor = appearance.primaryTextColor,
            focusedBorderColor = appearance.accentColor,
            unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    )
}