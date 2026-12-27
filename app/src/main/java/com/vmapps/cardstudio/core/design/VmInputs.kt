package com.vmapps.cardstudio.core.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.vmapps.cardstudio.R

/**
 * Full-screen editor input — native M3 notched OutlinedTextField (12.dp radius).
 * Label sits inside when empty and rides ON the top border line notch when focused/filled.
 */
@Composable
fun VmTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = singleLine,
        isError = isError,
        label = { Text(text = label, style = MaterialTheme.typography.labelMedium) },
        placeholder = placeholder?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = cs.onSurfaceVariant.copy(alpha = VmTokens.Alpha.placeholder)
                )
            }
        },
        supportingText = supportingText?.let {
            { Text(text = it, style = MaterialTheme.typography.labelSmall) }
        },
        trailingIcon = trailingContent,
        shape = RoundedCornerShape(VmTokens.Radius.md),
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            errorContainerColor = Color.Transparent,
            focusedBorderColor = cs.primary,
            unfocusedBorderColor = cs.outline.copy(alpha = VmTokens.Alpha.divider + 0.2f),
            focusedLabelColor = cs.primary,
            unfocusedLabelColor = cs.onSurfaceVariant,
            cursorColor = cs.primary
        )
    )
}

/**
 * Compact elevated input (44.dp, 12.dp radius) for bottom sheets and dialogs.
 */
@Composable
fun VmCompactField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val border = when {
        isError -> BorderStroke(VmTokens.Stroke.focus, cs.error)
        isFocused -> BorderStroke(VmTokens.Stroke.focus, cs.primary.copy(alpha = VmTokens.Alpha.focusBorder))
        else -> null
    }
    val elevation = if (isFocused) VmTokens.Elevation.inputFocused else VmTokens.Elevation.inputUnfocused

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(VmTokens.Size.compactInput),
        shape = RoundedCornerShape(VmTokens.Radius.md),
        color = vmElevatedControlColor(),
        shadowElevation = elevation,
        border = border
    ) {
        Row(
            modifier = Modifier.padding(horizontal = VmTokens.Space.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Box(modifier = Modifier.padding(end = VmTokens.Space.sm)) { leadingIcon() }
            }
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant.copy(alpha = VmTokens.Alpha.placeholder),
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
                    cursorBrush = SolidColor(cs.primary),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    interactionSource = interactionSource,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (trailingIcon != null) {
                Box(modifier = Modifier.padding(start = VmTokens.Space.xs)) { trailingIcon() }
            }
        }
    }
}

/**
 * Shared search bar built on top of VmCompactField.
 */
@Composable
fun VmSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    VmCompactField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = placeholder,
        modifier = modifier,
        leadingIcon = {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = cs.onSurfaceVariant,
                modifier = Modifier.size(VmTokens.Size.iconMd)
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                VmIconButton(
                    icon = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.action_clear),
                    onClick = { onQueryChange("") }
                )
            }
        } else {
            null
        }
    )
}

@Composable
fun VmCompactFieldValue(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val border = when {
        isError -> BorderStroke(VmTokens.Stroke.focus, cs.error)
        isFocused -> BorderStroke(VmTokens.Stroke.focus, cs.primary.copy(alpha = VmTokens.Alpha.focusBorder))
        else -> null
    }
    val elevation = if (isFocused) VmTokens.Elevation.inputFocused else VmTokens.Elevation.inputUnfocused

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(VmTokens.Size.compactInput),
        shape = RoundedCornerShape(VmTokens.Radius.md),
        color = vmElevatedControlColor(),
        border = border,
        shadowElevation = elevation
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            interactionSource = interactionSource,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
            cursorBrush = SolidColor(cs.primary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = VmTokens.Space.md, vertical = VmTokens.Space.sm),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.text.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.onSurfaceVariant.copy(alpha = 0.65f)
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}
