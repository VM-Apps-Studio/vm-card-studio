package com.vmapps.cardstudio.features.settings

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.vmapps.cardstudio.core.design.VmGhostButton
import com.vmapps.cardstudio.core.design.VmPrimaryButton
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
            UpdateDialogShell(
                icon = Icons.Outlined.SystemUpdate,
                iconBg = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                title = stringResource(R.string.update_available_title),
                onDismissRequest = onDismiss
            ) {
                VersionPill(
                    text = stringResource(
                        R.string.update_version_transition,
                        BuildConfig.VERSION_NAME,
                        state.info.versionName,
                        state.info.versionCode
                    )
                )
                if (state.info.changelog.isNotBlank()) {
                    Spacer(modifier = Modifier.height(VmTokens.Space.md))
                    Text(
                        text = state.info.changelog,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(VmTokens.Space.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VmGhostButton(
                        text = stringResource(R.string.update_later),
                        onClick = onDismiss
                    )
                    VmPrimaryButton(
                        text = stringResource(
                            if (state.isCached) R.string.update_install_now else R.string.update_download_now
                        ),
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
                title = stringResource(R.string.update_downloading_title),
                onDismissRequest = {}
            ) {
                VersionPill(
                    text = stringResource(
                        R.string.update_version_transition,
                        BuildConfig.VERSION_NAME,
                        state.info.versionName,
                        state.info.versionCode
                    )
                )
                Spacer(modifier = Modifier.height(VmTokens.Space.lg))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(VmTokens.Space.sm)
                        .clip(RoundedCornerShape(VmTokens.Radius.pill)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(VmTokens.Space.sm))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${state.progressPercent}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = formatMbProgress(state.downloadedBytes, state.totalBytes),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Spacer(modifier = Modifier.height(VmTokens.Space.md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    VmGhostButton(
                        text = stringResource(R.string.action_cancel),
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
                onDismissRequest = onDismiss
            ) {
                VersionPill(
                    text = stringResource(
                        R.string.settings_version_format,
                        state.currentVersionName,
                        state.currentVersionCode
                    )
                )
                Spacer(modifier = Modifier.height(VmTokens.Space.sm))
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
                    VmPrimaryButton(
                        text = stringResource(R.string.action_done),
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
                    VmPrimaryButton(
                        text = stringResource(R.string.action_close),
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
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.md)
                ) {
                    Box(
                        modifier = Modifier
                            .size(VmTokens.Size.touchTarget)
                            .clip(CircleShape)
                            .background(iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(VmTokens.Size.iconMd)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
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
        shape = RoundedCornerShape(VmTokens.Radius.sm),
        color = MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(
                horizontal = VmTokens.Space.md,
                vertical = VmTokens.Space.gap
            ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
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
