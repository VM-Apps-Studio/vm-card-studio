package com.vmapps.cardstudio.features.editor

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.design.VmBottomSheet
import com.vmapps.cardstudio.core.design.VmCardPalette
import com.vmapps.cardstudio.core.design.VmCompactField
import com.vmapps.cardstudio.core.design.VmGhostButton
import com.vmapps.cardstudio.core.design.VmPrimaryButton
import com.vmapps.cardstudio.core.design.VmTokens
import com.vmapps.cardstudio.core.design.parseVmHexColor
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BgColorPickerSheet(
    currentHex: String,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit,
    titleRes: Int = R.string.editor_bg_color_title,
    subtitleRes: Int = R.string.editor_bg_color_sub,
    onLiveChange: ((String) -> Unit)? = null
) {
    val initialHex = remember(currentHex) { currentHex.uppercase() }
    val initialHsv = remember(initialHex) { hexToHsv(initialHex) }

    var hue by remember(initialHex) { mutableFloatStateOf(initialHsv[0]) }
    var sat by remember(initialHex) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(initialHex) { mutableFloatStateOf(initialHsv[2]) }
    var selectedHex by remember(initialHex) { mutableStateOf(initialHex) }
    var hexInput by remember(initialHex) { mutableStateOf(initialHex) }

    fun pushLive(hex: String) {
        selectedHex = hex
        hexInput = hex
        onLiveChange?.invoke(hex)
    }

    fun updateFromHsv(h: Float, s: Float, v: Float) {
        hue = h
        sat = s
        value = v
        val hex = hsvToHex(h, s, v)
        pushLive(hex)
    }

    val previewColor = parseVmHexColor(selectedHex, MaterialTheme.colorScheme.surface)
    val hueBrush = remember {
        Brush.horizontalGradient(
            listOf(
                Color.Red,
                Color.Yellow,
                Color.Green,
                Color.Cyan,
                Color.Blue,
                Color.Magenta,
                Color.Red
            )
        )
    }
    val satBrush = remember(hue, value) {
        Brush.horizontalGradient(
            listOf(
                Color(AndroidColor.HSVToColor(floatArrayOf(hue, 0f, value))),
                Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, value)))
            )
        )
    }
    val valBrush = remember(hue, sat) {
        Brush.horizontalGradient(
            listOf(
                Color.Black,
                Color(AndroidColor.HSVToColor(floatArrayOf(hue, sat, 1f)))
            )
        )
    }

    VmBottomSheet(
        title = stringResource(titleRes),
        subtitle = stringResource(subtitleRes),
        onDismissRequest = {
            onLiveChange?.invoke(initialHex)
            onDismiss()
        },
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VmGhostButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = {
                        onLiveChange?.invoke(initialHex)
                        onDismiss()
                    }
                )
                VmPrimaryButton(
                    text = stringResource(R.string.action_save),
                    onClick = { onApply(selectedHex) }
                )
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(VmTokens.Space.md)) {
            // Live Color Preview + Hex Input row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.md)
            ) {
                Box(
                    modifier = Modifier
                        .size(VmTokens.Size.touchTarget)
                        .clip(RoundedCornerShape(VmTokens.Radius.md))
                        .background(previewColor)
                        .border(VmTokens.Stroke.hairline, MaterialTheme.colorScheme.outline, RoundedCornerShape(VmTokens.Radius.md))
                )
                VmCompactField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val cleaned = raw.trim().uppercase()
                        hexInput = cleaned
                        if (cleaned.matches(Regex("^#[0-9A-F]{6}$"))) {
                            val hsv = hexToHsv(cleaned)
                            hue = hsv[0]
                            sat = hsv[1]
                            value = hsv[2]
                            selectedHex = cleaned
                            onLiveChange?.invoke(cleaned)
                        }
                    },
                    placeholder = stringResource(R.string.editor_bg_color),
                    modifier = Modifier.weight(1f)
                )
            }

            // Full Rainbow Hue Spectrum Slider
            GradientColorSlider(
                label = stringResource(R.string.editor_color_hue),
                value = hue,
                valueRange = 0f..360f,
                brush = hueBrush,
                thumbColor = Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f))),
                onValueChange = { h -> updateFromHsv(h, sat, value) }
            )

            // Saturation Slider
            GradientColorSlider(
                label = stringResource(R.string.editor_color_sat),
                value = sat,
                valueRange = 0f..1f,
                brush = satBrush,
                thumbColor = previewColor,
                onValueChange = { s -> updateFromHsv(hue, s, value) }
            )

            // Brightness Slider
            GradientColorSlider(
                label = stringResource(R.string.editor_color_val),
                value = value,
                valueRange = 0f..1f,
                brush = valBrush,
                thumbColor = previewColor,
                onValueChange = { v -> updateFromHsv(hue, sat, v) }
            )

            // Quick Swatches (fast 1-tap presets)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.xs),
                verticalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
            ) {
                VmCardPalette.backgroundSwatches.take(12).forEach { hex ->
                    val swatchColor = parseVmHexColor(hex, MaterialTheme.colorScheme.surface)
                    val isSelected = selectedHex.equals(hex, ignoreCase = true)
                    val checkTint = if (swatchColor.luminance() > 0.45f) Color.Black else Color.White
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(VmTokens.Size.denseChip)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (isSelected) VmTokens.Stroke.focus else VmTokens.Stroke.hairline,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            )
                            .clickable {
                                val hsv = hexToHsv(hex)
                                hue = hsv[0]
                                sat = hsv[1]
                                value = hsv[2]
                                pushLive(hex.uppercase())
                            }
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = checkTint,
                                modifier = Modifier.size(VmTokens.Size.iconSm)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GradientColorSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    brush: Brush,
    thumbColor: Color,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(VmTokens.Space.xxs)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = Modifier
                .fillMaxWidth()
                .height(VmTokens.Size.micro),
            colors = SliderDefaults.colors(
                thumbColor = thumbColor,
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent
            ),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(VmTokens.Size.iconMd)
                        .shadow(VmTokens.Elevation.primaryBtn, CircleShape)
                        .clip(CircleShape)
                        .background(thumbColor)
                        .border(VmTokens.Stroke.cardGuide, Color.White, CircleShape)
                )
            },
            track = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(VmTokens.Space.md)
                        .clip(RoundedCornerShape(VmTokens.Radius.pill))
                        .background(brush)
                        .border(VmTokens.Stroke.hairline, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(VmTokens.Radius.pill))
                )
            }
        )
    }
}

private fun hexToHsv(hex: String): FloatArray {
    val hsv = FloatArray(3)
    val argb = runCatching { AndroidColor.parseColor(hex) }.getOrDefault(AndroidColor.WHITE)
    AndroidColor.colorToHSV(argb, hsv)
    return hsv
}

private fun hsvToHex(h: Float, s: Float, v: Float): String {
    val argb = AndroidColor.HSVToColor(floatArrayOf(h.coerceIn(0f, 360f), s.coerceIn(0f, 1f), v.coerceIn(0f, 1f)))
    return String.format(Locale.US, "#%06X", argb and 0xFFFFFF)
}
