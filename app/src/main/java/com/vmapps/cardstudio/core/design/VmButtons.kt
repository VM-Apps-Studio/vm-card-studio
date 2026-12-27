package com.vmapps.cardstudio.core.design

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow

/**
 * Primary confirm pill (Save / Done / Create).
 * Locked height: 38.dp, pill radius: 99.dp, h-padding: 24.dp, vertical padding: 0.dp.
 * Always auto-width and right-aligned in footers — NEVER full-width.
 */
@Composable
fun VmPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val cs = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(VmTokens.Size.primaryBtn),
        shape = RoundedCornerShape(VmTokens.Radius.pill),
        colors = ButtonDefaults.buttonColors(
            containerColor = cs.primary,
            contentColor = cs.onPrimary,
            disabledContainerColor = cs.surfaceContainerHigh,
            disabledContentColor = cs.onSurfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = VmTokens.Elevation.primaryBtn,
            pressedElevation = VmTokens.Elevation.none
        ),
        contentPadding = PaddingValues(
            horizontal = VmTokens.Size.primaryBtnHPad,
            vertical = VmTokens.Space.xxs - VmTokens.Space.xxs
        )
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(VmTokens.Size.iconSm)
            )
            Spacer(modifier = Modifier.width(VmTokens.Space.gap))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Secondary / utility tonal pill (border = null, 38.dp height, 99.dp radius).
 */
@Composable
fun VmSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    val cs = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(VmTokens.Size.primaryBtn),
        shape = RoundedCornerShape(VmTokens.Radius.pill),
        border = null,
        colors = ButtonDefaults.buttonColors(
            containerColor = vmUtilityControlColor(),
            contentColor = cs.onSurface,
            disabledContainerColor = vmUtilityControlColor().copy(alpha = 0.5f),
            disabledContentColor = cs.onSurfaceVariant.copy(alpha = 0.5f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = VmTokens.Elevation.none),
        contentPadding = PaddingValues(horizontal = VmTokens.Space.lg)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(VmTokens.Size.iconSm)
            )
            Spacer(modifier = Modifier.width(VmTokens.Space.gap))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun VmGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (enabled) contentColor else contentColor.copy(alpha = 0.4f),
            maxLines = 1
        )
    }
}

@Composable
fun VmDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val cs = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(VmTokens.Size.primaryBtn),
        shape = RoundedCornerShape(VmTokens.Radius.pill),
        colors = ButtonDefaults.buttonColors(
            containerColor = cs.error,
            contentColor = cs.onError
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = VmTokens.Elevation.none),
        contentPadding = PaddingValues(horizontal = VmTokens.Size.primaryBtnHPad)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
fun VmIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    enabled: Boolean = true
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(VmTokens.Size.iconBtn)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.4f),
            modifier = Modifier.size(VmTokens.Size.iconMd)
        )
    }
}

@Composable
fun VmFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        containerColor = cs.primary,
        contentColor = cs.onPrimary
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(VmTokens.Size.iconLg)
        )
    }
}
