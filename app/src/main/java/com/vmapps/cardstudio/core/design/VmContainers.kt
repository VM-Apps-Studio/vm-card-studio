package com.vmapps.cardstudio.core.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VmScreenScaffold(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Scaffold(
        modifier = modifier,
        containerColor = cs.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = cs.background,
                    titleContentColor = cs.onBackground
                ),
                title = {
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = { actions() }
            )
        },
        floatingActionButton = floatingActionButton,
        bottomBar = bottomBar,
        content = content
    )
}

/**
 * Pure minimal section header — zero decorative bars, dots, or icons.
 */
@Composable
fun VmSectionTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = VmTokens.Alpha.sectionHeader),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = VmTokens.Space.lg, bottom = VmTokens.Space.sm)
    )
}

/**
 * Locked 16.dp radius tonal card with 12.dp padding, 8.dp inner gap, 0.5.dp elevation, no border.
 */
@Composable
fun VmSectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(VmTokens.Radius.lg),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = VmTokens.Elevation.card,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(VmTokens.Space.md),
            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm),
            content = content
        )
    }
}

@Composable
fun VmDivider(
    modifier: Modifier = Modifier,
    insetStart: Boolean = false
) {
    HorizontalDivider(
        modifier = if (insetStart) modifier.padding(start = VmTokens.Space.rowDividerInset, end = VmTokens.Space.lg) else modifier,
        thickness = VmTokens.Stroke.hairline,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = VmTokens.Alpha.divider)
    )
}

/**
 * Standard horizontal row with soft-tinted 40.dp / 12.dp-radius icon badge (0.14f alpha).
 */
@Composable
fun VmListRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isAccent: Boolean = true,
    showDividerAfter: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    val badgeBg = if (isAccent) {
        cs.primary.copy(alpha = VmTokens.Alpha.iconBadge)
    } else {
        cs.surfaceContainerHigh
    }
    val iconTint = if (isAccent) cs.primary else cs.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(VmTokens.Radius.md))
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = VmTokens.Space.xs, vertical = VmTokens.Space.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(VmTokens.Size.iconBadge)
                    .clip(RoundedCornerShape(VmTokens.Radius.md))
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(VmTokens.Size.iconLg)
                )
            }
            Spacer(modifier = Modifier.width(VmTokens.Space.md))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.width(VmTokens.Space.sm))
                trailing()
            }
        }
        if (showDividerAfter) {
            VmDivider(insetStart = true)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VmBottomSheet(
    title: String,
    onDismissRequest: () -> Unit,
    subtitle: String? = null,
    footer: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cs = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = VmTokens.Radius.xl, topEnd = VmTokens.Radius.xl),
        containerColor = cs.surfaceContainerHigh
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VmTokens.Space.xl, vertical = VmTokens.Space.sm)
            ) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                if (subtitle != null) {
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
            }
            VmDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = VmTokens.Space.lg, vertical = VmTokens.Space.md),
                verticalArrangement = Arrangement.spacedBy(VmTokens.Space.md),
                content = content
            )
            if (footer != null) {
                VmDivider()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = VmTokens.Space.md, vertical = VmTokens.Space.sm)
                ) {
                    footer()
                }
            }
        }
    }
}

@Composable
fun VmDialog(
    title: String,
    onDismissRequest: () -> Unit,
    dismissText: String,
    confirmText: String,
    onConfirm: () -> Unit,
    confirmEnabled: Boolean = true,
    isDanger: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismissRequest,
        shape = RoundedCornerShape(VmTokens.Radius.xl),
        containerColor = cs.surfaceContainer,
        title = {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm),
                content = content
            )
        },
        dismissButton = {
            VmGhostButton(text = dismissText, onClick = onDismissRequest)
        },
        confirmButton = {
            if (isDanger) {
                VmDangerButton(text = confirmText, onClick = onConfirm, enabled = confirmEnabled)
            } else {
                VmPrimaryButton(text = confirmText, onClick = onConfirm, enabled = confirmEnabled)
            }
        }
    )
}

@Composable
fun VmConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    dismissText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDanger: Boolean = true
) {
    VmDialog(
        title = title,
        onDismissRequest = onDismiss,
        dismissText = dismissText,
        confirmText = confirmText,
        onConfirm = onConfirm,
        isDanger = isDanger
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun VmEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = VmTokens.Space.xxl, vertical = VmTokens.Space.xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(VmTokens.Size.iconBadge + VmTokens.Space.xl)
                .clip(RoundedCornerShape(VmTokens.Radius.lg))
                .background(cs.primary.copy(alpha = VmTokens.Alpha.iconBadge)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier.size(VmTokens.Size.iconLg + VmTokens.Space.xs)
            )
        }
        Spacer(modifier = Modifier.height(VmTokens.Space.lg))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = cs.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(VmTokens.Space.sm))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(VmTokens.Space.lg))
            VmPrimaryButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun VmSurfacePill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(VmTokens.Radius.pill),
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = contentColor,
            modifier = Modifier.padding(horizontal = VmTokens.Space.sm, vertical = VmTokens.Space.xs),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
