package com.vmapps.cardstudio.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow

/**
 * Layer 3 — Shared editor footer bar: left Cancel/Secondary, right slim 38.dp Save pill.
 */
@Composable
fun VmEditorSaveBar(
    saveText: String,
    cancelText: String,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    saveEnabled: Boolean = true,
    statusText: String? = null,
    statusIsError: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = cs.background
    ) {
        Column {
            VmDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VmTokens.Space.md, vertical = VmTokens.Space.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VmGhostButton(text = cancelText, onClick = onCancel)
                    if (statusText != null) {
                        Spacer(modifier = Modifier.width(VmTokens.Space.xs))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (statusIsError) cs.error else vmSuccessColor(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                VmPrimaryButton(
                    text = saveText,
                    onClick = onSave,
                    enabled = saveEnabled
                )
            }
        }
    }
}

/**
 * Shared tonal warning / info / error banner.
 */
@Composable
fun VmStatusBanner(
    icon: ImageVector,
    message: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(VmTokens.Radius.md),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = VmTokens.Space.md, vertical = VmTokens.Space.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(VmTokens.Size.iconMd)
            )
            Spacer(modifier = Modifier.width(VmTokens.Space.sm))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor
            )
        }
    }
}

/**
 * 6 harmonized accent color swatches rendered cleanly in a single row.
 */
@Composable
fun VmAccentSwatchRow(
    selectedKey: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = vmIsDark()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        VmTokens.Accent.entries.forEach { accent ->
            val color = if (isDark) accent.darkPrimary else accent.lightPrimary
            val isSelected = accent.key == selectedKey
            Box(
                modifier = Modifier
                    .size(VmTokens.Size.swatchSize)
                    .clip(CircleShape)
                    .background(color)
                    .then(
                        if (isSelected) {
                            Modifier.border(VmTokens.Stroke.cardGuide, MaterialTheme.colorScheme.onBackground, CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onSelect(accent.key) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = accent.key,
                        tint = if (isDark) accent.darkOnPrimary else Color.White,
                        modifier = Modifier.size(VmTokens.Size.iconMd)
                    )
                }
            }
        }
    }
}

/**
 * Side-by-side compact Light + Dark preview card for theme picker.
 */
@Composable
fun VmThemeLivePreview(
    accentKey: String,
    amoledBlack: Boolean,
    lightLabel: String,
    darkLabel: String,
    modifier: Modifier = Modifier
) {
    val accent = VmTokens.Accent.fromKey(accentKey)
    val darkBg = if (amoledBlack) VmTokens.Palette.AmoledCanvas else VmTokens.Palette.DarkCanvas
    val darkCard = if (amoledBlack) VmTokens.Palette.AmoledGroupCard else VmTokens.Palette.DarkGroupCard

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
    ) {
        ThemeMiniCard(
            label = lightLabel,
            bg = VmTokens.Palette.LightCanvas,
            card = VmTokens.Palette.LightGroupCard,
            accent = accent.lightPrimary,
            text = VmTokens.Palette.LightOnSurface,
            modifier = Modifier.weight(1f)
        )
        ThemeMiniCard(
            label = darkLabel,
            bg = darkBg,
            card = darkCard,
            accent = accent.darkPrimary,
            text = VmTokens.Palette.DarkOnSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ThemeMiniCard(
    label: String,
    bg: Color,
    card: Color,
    accent: Color,
    text: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(VmTokens.Radius.md),
        color = bg,
        shadowElevation = VmTokens.Elevation.card
    ) {
        Column(
            modifier = Modifier.padding(VmTokens.Space.sm),
            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = text
            )
            Surface(
                shape = RoundedCornerShape(VmTokens.Radius.sm),
                color = card,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(VmTokens.Space.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = VmTokens.Space.xxl, height = VmTokens.Space.sm)
                            .clip(RoundedCornerShape(VmTokens.Radius.pill))
                            .background(accent.copy(alpha = VmTokens.Alpha.selectedPillLight))
                    )
                    Box(
                        modifier = Modifier
                            .size(width = VmTokens.Space.xl, height = VmTokens.Space.md)
                            .clip(RoundedCornerShape(VmTokens.Radius.pill))
                            .background(accent)
                    )
                }
            }
        }
    }
}

object VmValidators {
    fun isValidDimensionMm(raw: String): Boolean {
        val value = raw.toDoubleOrNull() ?: return false
        return value in 10.0..1000.0
    }

    fun isValidMarginMm(raw: String, maxMm: Double): Boolean {
        val value = raw.toDoubleOrNull() ?: return false
        return value >= 0.0 && value <= maxMm
    }
}
