package com.vmapps.cardstudio.features.data

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.CardRecord
import com.vmapps.cardstudio.core.data.DataFieldDef
import com.vmapps.cardstudio.core.data.ParsedTable
import com.vmapps.cardstudio.core.data.ValidationIssueType
import com.vmapps.cardstudio.core.design.VmBottomSheet
import com.vmapps.cardstudio.core.design.VmChip
import com.vmapps.cardstudio.core.design.VmCompactField
import com.vmapps.cardstudio.core.design.VmDialog
import com.vmapps.cardstudio.core.design.VmEmptyState
import com.vmapps.cardstudio.core.design.VmFab
import com.vmapps.cardstudio.core.design.VmGhostButton
import com.vmapps.cardstudio.core.design.VmIconButton
import com.vmapps.cardstudio.core.design.VmListRow
import com.vmapps.cardstudio.core.design.VmPrimaryButton
import com.vmapps.cardstudio.core.design.VmScreenScaffold
import com.vmapps.cardstudio.core.design.VmSecondaryButton
import com.vmapps.cardstudio.core.design.VmSectionCard
import com.vmapps.cardstudio.core.design.VmSectionTitle
import com.vmapps.cardstudio.core.design.VmStatusBanner
import com.vmapps.cardstudio.core.design.VmSurfacePill
import com.vmapps.cardstudio.core.design.VmSwitchRow
import com.vmapps.cardstudio.core.design.VmTokens
import com.vmapps.cardstudio.core.design.vmSuccessColor
import com.vmapps.cardstudio.core.design.vmSuccessContainerColor
import com.vmapps.cardstudio.core.design.vmWarningColor
import com.vmapps.cardstudio.core.design.vmWarningContainerColor
import com.vmapps.cardstudio.core.engine.DataMergeEngine

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DataMergeScreen(
    project: CardProject?,
    dataMessage: String?,
    pendingTable: ParsedTable?,
    pendingMapping: Map<String, Int>,
    onClearDataMessage: () -> Unit,
    onExportXlsxTemplate: (CardProject, Uri) -> Unit,
    onExportCsvTemplate: (CardProject, Uri) -> Unit,
    onImportDataFile: (Uri) -> Unit,
    onConfirmColumnMapping: (Map<String, Int>) -> Unit,
    onDismissPendingTable: () -> Unit,
    onImportPhotos: (List<Uri>) -> Unit,
    onImportPhotosZip: (Uri) -> Unit,
    onSaveRecord: (CardRecord) -> Unit,
    onDeleteRecord: (String) -> Unit,
    onOpenSetup: () -> Unit,
    onOpenExport: () -> Unit
) {
    var editingRecord by remember { mutableStateOf<CardRecord?>(null) }
    var showAddRecord by remember { mutableStateOf(false) }

    val xlsxExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri -> if (uri != null && project != null) onExportXlsxTemplate(project, uri) }

    val csvExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null && project != null) onExportCsvTemplate(project, uri) }

    val dataUploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportDataFile(uri) }

    val photosLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> if (uris.isNotEmpty()) onImportPhotos(uris) }

    val zipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportPhotosZip(uri) }

    VmScreenScaffold(
        title = stringResource(R.string.data_title),
        subtitle = project?.name,
        actions = {
            if (project != null) {
                VmIconButton(
                    icon = Icons.Outlined.Print,
                    contentDescription = stringResource(R.string.export_title),
                    onClick = onOpenExport
                )
            }
        },
        floatingActionButton = {
            if (project != null) {
                VmFab(
                    icon = Icons.Outlined.Add,
                    contentDescription = stringResource(R.string.data_add_record),
                    onClick = { showAddRecord = true }
                )
            }
        }
    ) { padding ->
        if (project == null) {
            VmEmptyState(
                icon = Icons.Outlined.TableChart,
                title = stringResource(R.string.canvas_no_project_title),
                subtitle = stringResource(R.string.canvas_no_project_sub),
                actionLabel = stringResource(R.string.action_open_setup),
                onAction = onOpenSetup,
                modifier = Modifier.fillMaxSize().padding(padding)
            )
            return@VmScreenScaffold
        }

        val fields = remember(project.frontElements, project.backElements) {
            DataMergeEngine.extractDynamicFields(project)
        }
        val photoSet = remember(project.photoKeys) { project.photoKeys.toSet() }
        val validation = remember(project.records, fields, photoSet) {
            DataMergeEngine.validateRecords(project.records, fields, photoSet)
        }
        val unmatchedPhotos = remember(project.records, project.photoKeys) {
            val matched = project.records.mapNotNull { it.photoKey }.toSet()
            project.photoKeys.filterNot { it in matched }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = VmTokens.Space.lg),
            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
        ) {
            if (dataMessage != null) {
                item {
                    VmStatusBanner(
                        icon = Icons.Outlined.CheckCircle,
                        message = dataMessage,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            item {
                VmSectionTitle(title = stringResource(R.string.data_section_template))
                VmSectionCard {
                    Text(
                        text = stringResource(R.string.data_fields_detected, fields.size, fields.joinToString(", ") { it.key }),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                        verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                    ) {
                        VmSecondaryButton(
                            text = stringResource(R.string.data_download_xlsx),
                            leadingIcon = Icons.Outlined.FileDownload,
                            onClick = { xlsxExportLauncher.launch("${project.name.replace(" ", "_")}_data.xlsx") }
                        )
                        VmSecondaryButton(
                            text = stringResource(R.string.data_download_csv),
                            leadingIcon = Icons.Outlined.FileDownload,
                            onClick = { csvExportLauncher.launch("${project.name.replace(" ", "_")}_data.csv") }
                        )
                        VmSecondaryButton(
                            text = stringResource(R.string.data_upload_sheet),
                            leadingIcon = Icons.Outlined.FileUpload,
                            onClick = { dataUploadLauncher.launch(arrayOf("*/*")) }
                        )
                    }
                }
            }

            item {
                VmSectionTitle(title = stringResource(R.string.data_section_photos))
                VmSectionCard {
                    Text(
                        text = stringResource(R.string.data_photos_hint, project.photoKeys.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
                    ) {
                        VmSecondaryButton(
                            text = stringResource(R.string.data_import_images),
                            leadingIcon = Icons.Outlined.Image,
                            onClick = { photosLauncher.launch(arrayOf("image/*")) },
                            modifier = Modifier.weight(1f)
                        )
                        VmSecondaryButton(
                            text = stringResource(R.string.data_import_zip),
                            leadingIcon = Icons.Outlined.FolderZip,
                            onClick = { zipLauncher.launch(arrayOf("application/zip", "*/*")) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (unmatchedPhotos.isNotEmpty()) {
                        VmStatusBanner(
                            icon = Icons.Outlined.WarningAmber,
                            message = stringResource(R.string.data_unmatched_photos, unmatchedPhotos.size, unmatchedPhotos.take(5).joinToString(", ")),
                            containerColor = vmWarningContainerColor(),
                            contentColor = vmWarningColor()
                        )
                    }
                }
            }

            if (project.records.isNotEmpty()) {
                item {
                    VmSectionTitle(title = stringResource(R.string.data_section_validation))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
                    ) {
                        ValidationStat(validation.validRows.toString(), stringResource(R.string.data_stat_valid), vmSuccessColor(), Modifier.weight(1f))
                        ValidationStat(validation.errorRows.toString(), stringResource(R.string.data_stat_errors), MaterialTheme.colorScheme.error, Modifier.weight(1f))
                        ValidationStat(validation.duplicateCount.toString(), stringResource(R.string.data_stat_dupes), vmWarningColor(), Modifier.weight(1f))
                        ValidationStat(validation.missingPhotoCount.toString(), stringResource(R.string.data_stat_no_photo), MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                    }
                }

                item {
                    VmSectionTitle(title = stringResource(R.string.data_section_records, project.records.size))
                }

                itemsIndexed(project.records, key = { _, r -> r.recordId }) { idx, rec ->
                    val recIssues = validation.issuesByRecordId[rec.recordId].orEmpty()
                    val hasError = recIssues.any {
                        it.type == ValidationIssueType.MISSING_REQUIRED || it.type == ValidationIssueType.DUPLICATE_ID
                    }
                    val displayName = rec.values.entries.firstOrNull { it.key.contains("name", true) }?.value
                        ?: rec.values.values.firstOrNull { it.isNotBlank() }
                        ?: stringResource(R.string.data_unnamed_row, idx + 1)

                    VmSectionCard {
                        VmListRow(
                            icon = Icons.Outlined.Person,
                            title = if (rec.uniqueKey.isNotBlank()) "${rec.uniqueKey} · $displayName" else displayName,
                            subtitle = if (recIssues.isNotEmpty()) {
                                recIssues.joinToString(" · ") { "${it.type.name}: ${it.detail}" }
                            } else {
                                rec.values.entries.take(3).joinToString(" · ") { "${it.key}=${it.value}" }
                            },
                            isAccent = !rec.excluded && !hasError,
                            onClick = { editingRecord = rec },
                            trailing = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val pillText = when {
                                        rec.excluded -> stringResource(R.string.data_status_excluded)
                                        hasError -> stringResource(R.string.data_status_error)
                                        else -> stringResource(R.string.data_status_valid)
                                    }
                                    val pillBg = when {
                                        rec.excluded -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        hasError -> MaterialTheme.colorScheme.errorContainer
                                        else -> vmSuccessContainerColor()
                                    }
                                    val pillFg = when {
                                        rec.excluded -> MaterialTheme.colorScheme.onSurfaceVariant
                                        hasError -> MaterialTheme.colorScheme.error
                                        else -> vmSuccessColor()
                                    }
                                    VmSurfacePill(pillText, pillBg, pillFg)
                                    VmIconButton(Icons.Outlined.Edit, stringResource(R.string.data_edit_record), { editingRecord = rec })
                                    VmIconButton(Icons.Outlined.DeleteOutline, stringResource(R.string.action_delete), { onDeleteRecord(rec.recordId) }, tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        )
                    }
                }
            } else {
                item {
                    VmEmptyState(
                        icon = Icons.Outlined.TableChart,
                        title = stringResource(R.string.data_empty_title),
                        subtitle = stringResource(R.string.data_empty_sub)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(VmTokens.Size.iconBadge + VmTokens.Space.xl)) }
        }
    }

    if (pendingTable != null && project != null) {
        val fields = remember(project.frontElements, project.backElements) {
            DataMergeEngine.extractDynamicFields(project)
        }
        ColumnMappingSheet(
            table = pendingTable,
            fields = fields,
            initialMapping = pendingMapping,
            onDismiss = onDismissPendingTable,
            onConfirm = onConfirmColumnMapping
        )
    }

    val recordToEdit = editingRecord
    if (project != null && (showAddRecord || recordToEdit != null)) {
        val fields = remember(project.frontElements, project.backElements) {
            DataMergeEngine.extractDynamicFields(project)
        }
        RecordEditDialog(
            initial = recordToEdit ?: CardRecord(),
            fields = fields,
            isNew = recordToEdit == null,
            onDismiss = {
                editingRecord = null
                showAddRecord = false
            },
            onSave = { updated ->
                editingRecord = null
                showAddRecord = false
                onClearDataMessage()
                onSaveRecord(updated)
            }
        )
    }
}

@Composable
private fun ValidationStat(
    value: String,
    label: String,
    valueColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    VmSectionCard(modifier = modifier) {
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = valueColor,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnMappingSheet(
    table: ParsedTable,
    fields: List<DataFieldDef>,
    initialMapping: Map<String, Int>,
    onDismiss: () -> Unit,
    onConfirm: (Map<String, Int>) -> Unit
) {
    var mapping by remember(table, fields) { mutableStateOf(initialMapping) }

    VmBottomSheet(
        title = stringResource(R.string.data_mapping_title),
        subtitle = stringResource(R.string.data_mapping_sub, table.rows.size),
        onDismissRequest = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VmGhostButton(stringResource(R.string.action_cancel), onDismiss)
                VmPrimaryButton(stringResource(R.string.data_import_rows), { onConfirm(mapping) })
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = VmTokens.Size.previewCardHeight + VmTokens.Size.previewCardHeight)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
        ) {
            fields.forEach { field ->
                val currentIdx = mapping[field.key]
                Text(
                    text = "${field.label} (${field.key})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                    verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                ) {
                    table.headers.forEachIndexed { idx, header ->
                        VmChip(
                            label = header,
                            selected = currentIdx == idx,
                            onClick = { mapping = mapping + (field.key to idx) },
                            dense = true
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordEditDialog(
    initial: CardRecord,
    fields: List<DataFieldDef>,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (CardRecord) -> Unit
) {
    var fieldValues by remember(initial.recordId) { mutableStateOf(initial.values) }
    var excluded by remember(initial.recordId) { mutableStateOf(initial.excluded) }
    val idFieldKey = fields.firstOrNull { it.isIdField }?.key ?: fields.firstOrNull()?.key ?: "id"

    VmDialog(
        title = stringResource(if (isNew) R.string.data_add_record else R.string.data_edit_record),
        onDismissRequest = onDismiss,
        dismissText = stringResource(R.string.action_cancel),
        confirmText = stringResource(R.string.action_save),
        onConfirm = {
            val uid = fieldValues[idFieldKey].orEmpty().trim()
            onSave(
                initial.copy(
                    uniqueKey = uid,
                    values = fieldValues,
                    photoKey = if (uid.isNotBlank()) DataMergeEngine.normalizePhotoKey(uid) else initial.photoKey,
                    excluded = excluded
                )
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = VmTokens.Size.previewCardHeight + VmTokens.Space.xxl + VmTokens.Space.xxl)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
        ) {
            fields.forEach { field ->
                Text(
                    text = field.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                VmCompactField(
                    value = fieldValues[field.key].orEmpty(),
                    onValueChange = { fieldValues = fieldValues + (field.key to it) },
                    placeholder = field.key
                )
            }
            VmSwitchRow(
                title = stringResource(R.string.data_exclude_row),
                checked = excluded,
                onCheckedChange = { excluded = it }
            )
        }
    }
}
