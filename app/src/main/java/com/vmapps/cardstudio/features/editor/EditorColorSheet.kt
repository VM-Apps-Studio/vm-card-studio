package com.vmapps.cardstudio.features.editor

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BgColorPickerSheet(
    currentHex: String,
    onDismiss: () -> Unit,
    onApply: (String) -> Unit
) {
    var selectedHex by remember(currentHex) { mutableStateOf(currentHex.uppercase()) }
    var hexInput by remember(currentHex) { mutableStateOf(currentHex.uppercase()) }

    VmBottomSheet(
        title = stringResource(R.string.editor_bg_color_title),
        subtitle = stringResource(R.string.editor_bg_color_sub),
        onDismissRequest = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VmGhostButton(stringResource(R.string.action_cancel), onDismiss)
                VmPrimaryButton(
                    text = stringResource(R.string.action_save),
                    onClick = { onApply(selectedHex) }
                )
            }
        }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(VmTokens.Space.md)) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm),
                verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
            ) {
                VmCardPalette.backgroundSwatches.forEach { hex ->
                    val swatchColor = parseVmHexColor(hex, MaterialTheme.colorScheme.surface)
                    val isSelected = selectedHex.equals(hex, ignoreCase = true)
                    val checkTint = if (swatchColor.luminance() > 0.5f) {
                        MaterialTheme.colorScheme.scrim
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(VmTokens.Size.touchTarget)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (isSelected) VmTokens.Stroke.focus else VmTokens.Stroke.hairline,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            )
                            .clickable {
                                selectedHex = hex
                                hexInput = hex
                            }
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.Check,
                                contentDescription = null,
                                tint = checkTint
                            )
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.editor_bg_hex_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            VmCompactField(
                value = hexInput,
                onValueChange = { raw ->
                    val cleaned = raw.trim().uppercase()
                    hexInput = cleaned
                    if (cleaned.matches(Regex("^#[0-9A-F]{6}$"))) {
                        selectedHex = cleaned
                    }
                },
                placeholder = stringResource(R.string.editor_bg_color)
            )
        }
    }
}
