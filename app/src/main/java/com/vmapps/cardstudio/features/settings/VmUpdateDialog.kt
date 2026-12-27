package com.vmapps.cardstudio.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.design.VmGhostButton
import com.vmapps.cardstudio.core.design.VmPrimaryButton
import com.vmapps.cardstudio.core.design.VmTokens
import com.vmapps.cardstudio.core.update.RemoteUpdateInfo
import com.vmapps.cardstudio.core.update.UpdateUiState

@Composable
fun VmUpdateDialog(
    state: UpdateUiState,
    onInstallOrDownload: (RemoteUpdateInfo) -> Unit,
    onDismiss: () -> Unit
) {
    when (state) {
        is UpdateUiState.UpdateAvailable -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = {
                    Text(
                        text = stringResource(R.string.update_available_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)) {
                        Text(
                            text = stringResource(
                                R.string.update_version_meta,
                                state.info.versionName,
                                state.info.versionCode
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (state.info.changelog.isNotBlank()) {
                            Text(
                                text = state.info.changelog,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                confirmButton = {
                    VmPrimaryButton(
                        text = stringResource(
                            if (state.isCached) R.string.update_install_now else R.string.update_download_now
                        ),
                        onClick = { onInstallOrDownload(state.info) }
                    )
                },
                dismissButton = {
                    VmGhostButton(
                        text = stringResource(R.string.update_later),
                        onClick = onDismiss
                    )
                }
            )
        }

        is UpdateUiState.Downloading -> {
            AlertDialog(
                onDismissRequest = {},
                title = {
                    Text(
                        text = stringResource(R.string.update_downloading_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)) {
                        Text(
                            text = stringResource(R.string.update_downloading_pct, state.progressPercent),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        LinearProgressIndicator(
                            progress = { (state.progressPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {}
            )
        }

        is UpdateUiState.UpToDate -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.update_check_title)) },
                text = { Text(stringResource(R.string.update_up_to_date)) },
                confirmButton = {
                    VmPrimaryButton(
                        text = stringResource(R.string.action_done),
                        onClick = onDismiss
                    )
                }
            )
        }

        is UpdateUiState.Error -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(stringResource(R.string.update_check_title)) },
                text = { Text(stringResource(R.string.update_error_msg, state.message)) },
                confirmButton = {
                    VmPrimaryButton(
                        text = stringResource(R.string.action_close),
                        onClick = onDismiss
                    )
                }
            )
        }

        else -> Unit
    }
}
