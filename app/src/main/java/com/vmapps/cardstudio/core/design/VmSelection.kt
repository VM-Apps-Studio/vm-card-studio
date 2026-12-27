package com.vmapps.cardstudio.core.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow

/**
 * Slim 34.dp pill chip (borderless, soft tonal).
 */
@Composable
fun VmChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isUtility: Boolean = false,
    leadingIcon: ImageVector? = null,
    dense: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    val bgColor = when {
        selected -> vmSelectedPillBg()
        isUtility -> vmUtilityControlColor()
        else -> vmElevatedControlColor()
    }
    val contentColor = when {
        selected -> cs.primary
        isUtility -> cs.onSurfaceVariant
        else -> cs.onSurface
    }
    val elevation = if (!selected && !isUtility) VmTokens.Elevation.card else VmTokens.Elevation.none
    val chipHeight = if (dense) VmTokens.Size.denseChip else VmTokens.Size.chip
    val hPad = if (dense) VmTokens.Space.md else VmTokens.Size.chipHPad

    Surface(
        modifier = modifier
            .height(chipHeight)
            .clip(RoundedCornerShape(VmTokens.Radius.pill))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(VmTokens.Radius.pill),
        color = bgColor,
        shadowElevation = elevation
    ) {
        Row(
            modifier = Modifier.padding(horizontal = hPad),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(VmTokens.Size.iconSm)
                )
                Spacer(modifier = Modifier.width(VmTokens.Space.xs))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Borderless soft pill segmented control (2–3 options).
 */
@Composable
fun <T> VmSegmentedControl(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(VmTokens.Radius.pill),
        color = vmUtilityControlColor()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(VmTokens.Space.xs),
            horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
        ) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                val bg by animateColorAsState(
                    targetValue = if (isSelected) vmSelectedPillBg() else Color.Transparent,
                    animationSpec = tween(VmTokens.Motion.fastMs),
                    label = "segBg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(VmTokens.Size.chip)
                        .clip(RoundedCornerShape(VmTokens.Radius.pill))
                        .background(bg)
                        .clickable(role = Role.Tab) { onOptionSelected(option) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelProvider(option),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (isSelected) cs.primary else cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Slim borderless switch row (44.dp × 24.dp track, 18.dp thumb, zero OFF outline).
 */
@Composable
fun VmSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true
) {
    val cs = MaterialTheme.colorScheme
    val trackColor by animateColorAsState(
        targetValue = if (checked) cs.primary else vmUtilityControlColor(),
        animationSpec = tween(VmTokens.Motion.fastMs),
        label = "switchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) {
            VmTokens.Size.switchWidth - VmTokens.Size.switchThumb - VmTokens.Space.xs
        } else {
            VmTokens.Space.xs
        },
        animationSpec = tween(VmTokens.Motion.fastMs),
        label = "switchThumb"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(VmTokens.Radius.md))
            .clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) }
            .padding(vertical = VmTokens.Space.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = VmTokens.Space.md)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = if (enabled) cs.onSurface else cs.onSurfaceVariant
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant.copy(alpha = VmTokens.Alpha.helper)
                )
            }
        }
        Box(
            modifier = Modifier
                .size(width = VmTokens.Size.switchWidth, height = VmTokens.Size.switchHeight)
                .clip(RoundedCornerShape(VmTokens.Radius.pill))
                .background(trackColor),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(VmTokens.Size.switchThumb)
                    .clip(CircleShape)
                    .background(if (checked) cs.onPrimary else cs.onSurfaceVariant.copy(alpha = 0.7f))
            )
        }
    }
}

@Composable
fun VmCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(VmTokens.Radius.md))
            .clickable(role = Role.Checkbox) { onCheckedChange(!checked) }
            .padding(vertical = VmTokens.Space.xs),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (checked) Icons.Filled.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
            contentDescription = null,
            tint = if (checked) cs.primary else cs.onSurfaceVariant,
            modifier = Modifier.size(VmTokens.Size.iconLg)
        )
        Spacer(modifier = Modifier.width(VmTokens.Space.sm))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VmSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)).coerceIn(0f, 1f)
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = modifier.fillMaxWidth().height(VmTokens.Size.micro),
        colors = SliderDefaults.colors(
            thumbColor = cs.primary,
            activeTrackColor = cs.primary,
            inactiveTrackColor = vmUtilityControlColor()
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .size(VmTokens.Size.iconMd)
                    .shadow(VmTokens.Elevation.primaryBtn, CircleShape)
                    .clip(CircleShape)
                    .background(cs.primary)
                    .border(VmTokens.Stroke.cardGuide, cs.surfaceContainerLowest, CircleShape)
            )
        },
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(VmTokens.Space.xs)
                    .clip(RoundedCornerShape(VmTokens.Radius.pill))
                    .background(vmUtilityControlColor())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(VmTokens.Space.xs)
                        .clip(RoundedCornerShape(VmTokens.Radius.pill))
                        .background(cs.primary)
                )
            }
        }
    )
}
