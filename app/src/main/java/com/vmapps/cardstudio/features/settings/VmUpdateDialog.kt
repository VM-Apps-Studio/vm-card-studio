package com.vmapps.cardstudio.features.settings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Downloading
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vmapps.cardstudio.BuildConfig
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.design.VmTokens
import com.vmapps.cardstudio.core.update.RemoteUpdateInfo
import com.vmapps.cardstudio.core.update.UpdateUiState
import java.util.Locale

@Composable
fun VmUpdateDialog(
    state: UpdateUiState,
    onInstallOrDownload: (RemoteUpdateInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    when (state) {
        is UpdateUiState.Checking -> {
            UpdateDialogShell(
                icon = Icons.Outlined.SystemUpdate,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = stringResource(R.string.update_check_title),
                subtitlePill = null,
                onDismissRequest = {}
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.md)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(VmTokens.Size.iconMd),
                        strokeWidth = VmTokens.Space.xxs
                    )
                    Text(
                        text = stringResource(R.string.update_checking_msg),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is UpdateUiState.UpdateAvailable -> {
            val cleanNotes = sanitizeChangelog(state.info.changelog, stringResource(R.string.update_default_notes))
            UpdateDialogShell(
                icon = Icons.Outlined.SystemUpdate,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = stringResource(R.string.update_available_title),
                subtitlePill = stringResource(
                    R.string.update_version_transition,
                    BuildConfig.VERSION_NAME,
                    state.info.versionName,
                    state.info.versionCode
                ),
                onDismissRequest = onDismiss
            ) {
                if (cleanNotes.isNotBlank()) {
                    ChangelogBox(text = cleanNotes)
                    Spacer(modifier = Modifier.height(VmTokens.Space.xl))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SimpleTextAction(
                        text = stringResource(R.string.update_later),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = onDismiss
                    )
                    SimpleTextAction(
                        text = stringResource(
                            if (state.isCached) R.string.update_install_now else R.string.update_now_plain
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        showArrow = true,
                        onClick = { onInstallOrDownload(state.info) }
                    )
                }
            }
        }

        is UpdateUiState.Downloading -> {
            val animatedProgress by animateFloatAsState(
                targetValue = (state.progressPercent / 100f).coerceIn(0f, 1f),
                label = "update_dl_progress"
            )
            UpdateDialogShell(
                icon = Icons.Outlined.Downloading,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = stringResource(R.string.update_available_title),
                subtitlePill = stringResource(
                    R.string.update_version_transition,
                    BuildConfig.VERSION_NAME,
                    state.info.versionName,
                    state.info.versionCode
                ),
                onDismissRequest = {}
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.update_downloading_pct, state.progressPercent),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatMbProgress(state.downloadedBytes, state.totalBytes),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.height(VmTokens.Space.sm))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(VmTokens.Space.gap)
                        .clip(RoundedCornerShape(VmTokens.Radius.pill)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(VmTokens.Space.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SimpleTextAction(
                        text = stringResource(R.string.action_cancel),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = onCancelDownload
                    )
                }
            }
        }

        is UpdateUiState.UpToDate -> {
            UpdateDialogShell(
                icon = Icons.Outlined.CheckCircle,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = stringResource(R.string.update_up_to_date_title),
                subtitlePill = stringResource(
                    R.string.settings_version_format,
                    state.currentVersionName,
                    state.currentVersionCode
                ),
                onDismissRequest = onDismiss
            ) {
                Text(
                    text = stringResource(R.string.update_up_to_date),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(VmTokens.Space.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    SimpleTextAction(
                        text = stringResource(R.string.action_done),
                        color = MaterialTheme.colorScheme.primary,
                        onClick = onDismiss
                    )
                }
            }
        }

        is UpdateUiState.Error -> {
            UpdateDialogShell(
                icon = Icons.Outlined.ErrorOutline,
                iconBg = MaterialTheme.colorScheme.errorContainer,
                iconTint = MaterialTheme.colorScheme.onErrorContainer,
                title = stringResource(R.string.update_check_title),
                subtitlePill = null,
                onDismissRequest = onDismiss
            ) {
                Text(
                    text = stringResource(R.string.update_error_msg, state.message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(VmTokens.Space.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    SimpleTextAction(
                        text = stringResource(R.string.action_close),
                        color = MaterialTheme.colorScheme.primary,
                        onClick = onDismiss
                    )
                }
            }
        }

        else -> Unit
    }
}

@Composable
private fun UpdateDialogShell(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitlePill: String?,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = true)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(VmTokens.Radius.xl),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = VmTokens.Elevation.none
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(VmTokens.Space.xl)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.lg)
                ) {
                    Box(
                        modifier = Modifier
                            .size(VmTokens.Size.touchTarget)
                            .clip(RoundedCornerShape(VmTokens.Radius.md))
                            .background(iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(VmTokens.Size.iconLg)
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitlePill.isNullOrBlank()) {
                            VersionPill(text = subtitlePill)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(VmTokens.Space.lg))
                content()
            }
        }
    }
}

@Composable
private fun VersionPill(text: String) {
    Surface(
        shape = RoundedCornerShape(VmTokens.Radius.pill),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = VmTokens.Alpha.selectedPillDark + VmTokens.Alpha.iconBadge)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = VmTokens.Space.cardGap,
                vertical = VmTokens.Space.xs
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChangelogBox(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(VmTokens.Radius.md),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = VmTokens.Space.lg,
                vertical = VmTokens.Space.md
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SimpleTextAction(
    text: String,
    color: Color,
    showArrow: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(VmTokens.Radius.sm))
            .clickable(onClick = onClick)
            .padding(horizontal = VmTokens.Space.sm, vertical = VmTokens.Space.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = color
        )
        if (showArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(VmTokens.Size.iconSm)
            )
        }
    }
}

/**
 * Strips leading bullet dots (•, -, *, ·) and hides noisy auto-generated file-list commit subjects.
 */
private fun sanitizeChangelog(raw: String, fallback: String): String {
    val cleaned = raw.lines()
        .map { line -> line.trim().trimStart('•', '-', '*', '·', '●', '◦').trim() }
        .filter { it.isNotEmpty() }
        .joinToString("\n")
    if (cleaned.isBlank()) return fallback
    val looksLikeFileList = cleaned.contains(" files (") ||
        cleaned.contains(" file (") ||
        cleaned.contains(".kt") ||
        cleaned.contains(".kts") ||
        cleaned.contains(".yml") ||
        cleaned.contains(".xml") ||
        cleaned.contains(".gradle") ||
        cleaned.contains("more)")
    return if (looksLikeFileList) fallback else cleaned
}

private fun formatMbProgress(downloadedBytes: Long, totalBytes: Long): String {
    val mb = 1024.0 * 1024.0
    val dl = String.format(Locale.US, "%.1f MB", downloadedBytes / mb)
    return if (totalBytes > 0L) {
        val tot = String.format(Locale.US, "%.1f MB", totalBytes / mb)
        "$dl / $tot"
    } else {
        dl
    }
}
