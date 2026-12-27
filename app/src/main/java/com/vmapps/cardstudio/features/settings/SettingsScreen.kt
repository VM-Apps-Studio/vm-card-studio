package com.vmapps.cardstudio.features.settings

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vmapps.cardstudio.BuildConfig
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.common.DateFormatUtils
import com.vmapps.cardstudio.core.data.AppPreferences
import com.vmapps.cardstudio.core.data.BackupPreview
import com.vmapps.cardstudio.core.design.VmAccentSwatchRow
import com.vmapps.cardstudio.core.design.VmBottomSheet
import com.vmapps.cardstudio.core.design.VmConfirmDialog
import com.vmapps.cardstudio.core.design.VmGhostButton
import com.vmapps.cardstudio.core.design.VmListRow
import com.vmapps.cardstudio.core.design.VmPrimaryButton
import com.vmapps.cardstudio.core.design.VmScreenScaffold
import com.vmapps.cardstudio.core.design.VmSectionCard
import com.vmapps.cardstudio.core.design.VmSectionTitle
import com.vmapps.cardstudio.core.design.VmSegmentedControl
import com.vmapps.cardstudio.core.design.VmStatusBanner
import com.vmapps.cardstudio.core.design.VmSwitchRow
import com.vmapps.cardstudio.core.design.VmThemeLivePreview
import com.vmapps.cardstudio.core.design.VmThemeMode
import com.vmapps.cardstudio.core.design.VmTokens

@Composable
fun SettingsScreen(
    prefs: AppPreferences,
    backupMessage: String?,
    pendingBackup: BackupPreview?,
    onClearBackupMessage: () -> Unit,
    onExportBackup: (Uri) -> Unit,
    onLoadBackupPreview: (Uri) -> Unit,
    onConfirmRestoreBackup: () -> Unit,
    onDismissBackupPreview: () -> Unit,
    onEraseAllData: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onLanguageChange: (String) -> Unit,
    onThemeModeChange: (String) -> Unit,
    onAccentChange: (String) -> Unit,
    onAmoledChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onUnitChange: (String) -> Unit
) {
    var showEraseDialog by remember { mutableStateOf(false) }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportBackup(uri) }

    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onLoadBackupPreview(uri) }

    VmScreenScaffold(title = stringResource(R.string.settings_title)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = VmTokens.Space.lg, vertical = VmTokens.Space.xs),
            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
        ) {
            if (!backupMessage.isNullOrBlank()) {
                VmStatusBanner(
                    icon = Icons.Outlined.Info,
                    message = backupMessage,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    VmGhostButton(stringResource(R.string.action_close), onClearBackupMessage)
                }
            }

            VmSectionTitle(title = stringResource(R.string.settings_section_language))
            VmSectionCard {
                val hiLabel = stringResource(R.string.settings_lang_hi)
                val enLabel = stringResource(R.string.settings_lang_en)
                VmSegmentedControl(
                    options = listOf("hi", "en"),
                    selectedOption = prefs.languageCode,
                    onOptionSelected = onLanguageChange,
                    labelProvider = { if (it == "hi") hiLabel else enLabel }
                )
            }

            VmSectionTitle(title = stringResource(R.string.settings_section_appearance))
            VmSectionCard {
                Text(
                    text = stringResource(R.string.settings_theme_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val sysLabel = stringResource(R.string.settings_theme_system)
                val lightLabel = stringResource(R.string.settings_theme_light)
                val darkLabel = stringResource(R.string.settings_theme_dark)
                VmSegmentedControl(
                    options = listOf(VmThemeMode.SYSTEM.key, VmThemeMode.LIGHT.key, VmThemeMode.DARK.key),
                    selectedOption = prefs.themeModeKey,
                    onOptionSelected = onThemeModeChange,
                    labelProvider = {
                        when (it) {
                            VmThemeMode.LIGHT.key -> lightLabel
                            VmThemeMode.DARK.key -> darkLabel
                            else -> sysLabel
                        }
                    }
                )

                Text(
                    text = stringResource(R.string.settings_accent_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                VmAccentSwatchRow(
                    selectedKey = prefs.accentKey,
                    onSelect = onAccentChange
                )

                VmThemeLivePreview(
                    accentKey = prefs.accentKey,
                    amoledBlack = prefs.amoledBlack,
                    lightLabel = stringResource(R.string.settings_preview_light),
                    darkLabel = stringResource(R.string.settings_preview_dark)
                )

                VmSwitchRow(
                    title = stringResource(R.string.settings_amoled),
                    subtitle = stringResource(R.string.settings_amoled_sub),
                    checked = prefs.amoledBlack,
                    onCheckedChange = onAmoledChange
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    VmSwitchRow(
                        title = stringResource(R.string.settings_dynamic_color),
                        subtitle = stringResource(R.string.settings_dynamic_color_sub),
                        checked = prefs.dynamicColor,
                        onCheckedChange = onDynamicColorChange
                    )
                }
            }

            VmSectionTitle(title = stringResource(R.string.settings_section_backup))
            VmSectionCard {
                VmListRow(
                    icon = Icons.Outlined.Backup,
                    title = stringResource(R.string.backup_export_title),
                    subtitle = stringResource(R.string.backup_export_sub),
                    onClick = { backupExportLauncher.launch("vm-card-studio-backup.json") },
                    showDividerAfter = true
                )
                VmListRow(
                    icon = Icons.Outlined.Restore,
                    title = stringResource(R.string.backup_restore_title),
                    subtitle = stringResource(R.string.backup_restore_sub),
                    onClick = { backupImportLauncher.launch(arrayOf("application/json", "*/*")) },
                    showDividerAfter = true
                )
                VmListRow(
                    icon = Icons.Outlined.DeleteForever,
                    title = stringResource(R.string.backup_erase_title),
                    subtitle = stringResource(R.string.backup_erase_sub),
                    isAccent = false,
                    onClick = { showEraseDialog = true }
                )
            }

            VmSectionTitle(title = stringResource(R.string.settings_section_privacy))
            VmSectionCard {
                VmListRow(
                    icon = Icons.Outlined.Lock,
                    title = stringResource(R.string.settings_privacy_title),
                    subtitle = stringResource(R.string.settings_privacy_sub),
                    showDividerAfter = true
                )
                VmListRow(
                    icon = Icons.Outlined.Policy,
                    title = stringResource(R.string.settings_policy_title),
                    subtitle = stringResource(R.string.settings_policy_sub),
                    isAccent = false
                )
            }

            VmSectionTitle(title = stringResource(R.string.settings_section_about))
            VmSectionCard {
                VmListRow(
                    icon = Icons.Outlined.SystemUpdate,
                    title = stringResource(R.string.update_check_title),
                    subtitle = stringResource(
                        R.string.update_check_sub_with_version,
                        BuildConfig.VERSION_NAME,
                        BuildConfig.VERSION_CODE
                    ),
                    onClick = onCheckForUpdates,
                    showDividerAfter = true
                )
                VmListRow(
                    icon = Icons.Outlined.Public,
                    title = stringResource(R.string.settings_region_title),
                    subtitle = stringResource(R.string.settings_region_sub_dynamic, prefs.unitKey),
                    isAccent = false
                )
                Box(
                    modifier = Modifier.padding(
                        start = VmTokens.Space.lg,
                        end = VmTokens.Space.lg,
                        bottom = VmTokens.Space.md
                    )
                ) {
                    VmSegmentedControl(
                        options = listOf("mm", "cm", "in"),
                        selectedOption = prefs.unitKey,
                        onOptionSelected = onUnitChange,
                        labelProvider = { it }
                    )
                }
            }
        }
    }

    if (showEraseDialog) {
        VmConfirmDialog(
            title = stringResource(R.string.backup_erase_confirm_title),
            message = stringResource(R.string.backup_erase_confirm_msg),
            confirmText = stringResource(R.string.action_delete),
            dismissText = stringResource(R.string.action_cancel),
            isDanger = true,
            onConfirm = {
                showEraseDialog = false
                onEraseAllData()
            },
            onDismiss = { showEraseDialog = false }
        )
    }

    if (pendingBackup != null) {
        val dateText = DateFormatUtils.formatDateIndian(pendingBackup.createdAtEpochMs)
        VmBottomSheet(
            title = stringResource(R.string.backup_preview_title),
            subtitle = stringResource(R.string.backup_preview_sub, pendingBackup.appVersion, dateText),
            onDismissRequest = onDismissBackupPreview,
            footer = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VmGhostButton(stringResource(R.string.action_cancel), onDismissBackupPreview)
                    VmPrimaryButton(
                        text = stringResource(R.string.backup_restore_confirm_btn),
                        onClick = onConfirmRestoreBackup
                    )
                }
            }
        ) {
            VmSectionCard {
                Text(
                    text = stringResource(
                        R.string.backup_preview_counts,
                        pendingBackup.projectCount,
                        pendingBackup.totalRecordCount
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
