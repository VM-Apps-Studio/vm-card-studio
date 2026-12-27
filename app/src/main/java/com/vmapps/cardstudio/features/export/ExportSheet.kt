package com.vmapps.cardstudio.features.export

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.design.VmBottomSheet
import com.vmapps.cardstudio.core.design.VmChip
import com.vmapps.cardstudio.core.design.VmCompactField
import com.vmapps.cardstudio.core.design.VmGhostButton
import com.vmapps.cardstudio.core.design.VmPrimaryButton
import com.vmapps.cardstudio.core.design.VmSectionCard
import com.vmapps.cardstudio.core.design.VmSegmentedControl
import com.vmapps.cardstudio.core.design.VmSlider
import com.vmapps.cardstudio.core.design.VmStatusBanner
import com.vmapps.cardstudio.core.design.VmSwitchRow
import com.vmapps.cardstudio.core.design.VmTokens
import com.vmapps.cardstudio.core.engine.DuplexFlipEdge
import com.vmapps.cardstudio.core.engine.ExportDpiPreset
import com.vmapps.cardstudio.core.engine.ExportFormat
import com.vmapps.cardstudio.core.engine.ImpositionConfig
import com.vmapps.cardstudio.core.engine.ImpositionEngine
import com.vmapps.cardstudio.core.engine.SheetPreset
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExportSheet(
    project: CardProject,
    isExporting: Boolean,
    progressCurrent: Int,
    progressTotal: Int,
    onDismiss: () -> Unit,
    onStartExport: (ExportFormat, ImpositionConfig, Uri) -> Unit,
    onCancelExport: () -> Unit
) {
    var format by remember { mutableStateOf(ExportFormat.PDF) }
    var sheetPreset by remember { mutableStateOf(SheetPreset.A4_PORTRAIT) }
    var marginText by remember { mutableStateOf("5") }
    var gapText by remember { mutableStateOf("2") }
    var cutMarks by remember { mutableStateOf(true) }
    var duplexEnabled by remember { mutableStateOf(project.setup.doubleSided) }
    var flipEdge by remember { mutableStateOf(DuplexFlipEdge.LONG_EDGE) }
    var dpiPreset by remember { mutableStateOf(ExportDpiPreset.PRINT_300) }
    var jpgQuality by remember { mutableIntStateOf(90) }

    val config = ImpositionConfig(
        sheetPreset = sheetPreset,
        marginMm = (marginText.toDoubleOrNull() ?: 5.0).coerceIn(0.0, 30.0),
        gapMm = (gapText.toDoubleOrNull() ?: 2.0).coerceIn(0.0, 20.0),
        cutMarks = cutMarks,
        duplexEnabled = duplexEnabled && project.setup.doubleSided,
        flipEdge = flipEdge,
        dpiPreset = dpiPreset,
        jpgQuality = jpgQuality
    )

    val activeCount = project.records.count { !it.excluded }.coerceAtLeast(1)
    val plan = remember(project.setup, activeCount, config) {
        ImpositionEngine.calculatePlan(
            cardWidthMm = project.setup.totalWidthMm,
            cardHeightMm = project.setup.totalHeightMm,
            cardCount = activeCount,
            config = config
        )
    }
    val estKb = remember(plan, format, config) {
        ImpositionEngine.estimateSizeKb(plan, format, config)
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> if (uri != null) onStartExport(ExportFormat.PDF, config, uri) }

    val zipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri -> if (uri != null) onStartExport(format, config, uri) }

    VmBottomSheet(
        title = stringResource(R.string.export_title),
        subtitle = project.name,
        onDismissRequest = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isExporting) {
                    VmGhostButton(stringResource(R.string.action_cancel), onCancelExport)
                } else {
                    VmGhostButton(stringResource(R.string.action_close), onDismiss)
                }
                VmPrimaryButton(
                    text = stringResource(R.string.export_start_btn),
                    enabled = !isExporting,
                    onClick = {
                        val baseName = project.name.replace(" ", "_")
                        if (format == ExportFormat.PDF) {
                            pdfLauncher.launch("${baseName}.pdf")
                        } else {
                            zipLauncher.launch("${baseName}_${format.ext}.zip")
                        }
                    }
                )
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
            if (isExporting) {
                val frac = if (progressTotal > 0) progressCurrent.toFloat() / progressTotal.toFloat() else 0f
                Text(
                    text = stringResource(R.string.export_progress, progressCurrent, progressTotal),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                LinearProgressIndicator(
                    progress = { frac.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Live Imposition Summary Card
            VmSectionCard {
                Text(
                    text = stringResource(R.string.export_summary_title),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        R.string.export_summary_metrics,
                        plan.cardsPerPage,
                        plan.totalPages,
                        estKb
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = stringResource(R.string.export_group_final),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
            ) {
                ExportFormat.entries.filterNot { it.isEditable }.forEach { fmt ->
                    VmChip(
                        label = fmt.name,
                        selected = format == fmt,
                        onClick = { format = fmt },
                        dense = true
                    )
                }
            }

            Text(
                text = stringResource(R.string.export_group_editable),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
            ) {
                ExportFormat.entries.filter { it.isEditable }.forEach { fmt ->
                    VmChip(
                        label = fmt.name,
                        selected = format == fmt,
                        onClick = { format = fmt },
                        dense = true
                    )
                }
            }

            if (format.isEditable) {
                VmStatusBanner(
                    icon = Icons.Outlined.WarningAmber,
                    message = stringResource(R.string.export_editable_warning),
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            }

            if (!format.isEditable) {
                if (format == ExportFormat.PDF) {
                    Text(
                        text = stringResource(R.string.export_sheet_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                        verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                    ) {
                        SheetPreset.entries.forEach { preset ->
                            VmChip(
                                label = preset.label,
                                selected = sheetPreset == preset,
                                onClick = { sheetPreset = preset },
                                dense = true
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.export_margin_mm),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            VmCompactField(marginText, { marginText = it }, "5", keyboardType = KeyboardType.Decimal)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.export_gap_mm),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            VmCompactField(gapText, { gapText = it }, "2", keyboardType = KeyboardType.Decimal)
                        }
                    }

                    VmSwitchRow(stringResource(R.string.export_cut_marks), cutMarks, { cutMarks = it })

                    if (project.setup.doubleSided) {
                        VmSwitchRow(stringResource(R.string.export_duplex), duplexEnabled, { duplexEnabled = it })
                        if (duplexEnabled) {
                            val longLbl = stringResource(R.string.export_flip_long)
                            val shortLbl = stringResource(R.string.export_flip_short)
                            VmSegmentedControl(
                                options = listOf(DuplexFlipEdge.LONG_EDGE, DuplexFlipEdge.SHORT_EDGE),
                                selectedOption = flipEdge,
                                onOptionSelected = { flipEdge = it },
                                labelProvider = { if (it == DuplexFlipEdge.LONG_EDGE) longLbl else shortLbl }
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.export_dpi_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                VmSegmentedControl(
                    options = listOf(ExportDpiPreset.SHARE_150, ExportDpiPreset.PRINT_300, ExportDpiPreset.HIGH_600),
                    selectedOption = dpiPreset,
                    onOptionSelected = { dpiPreset = it },
                    labelProvider = { "${it.dpi} DPI" }
                )

                if (format == ExportFormat.JPG || format == ExportFormat.WEBP) {
                    Text(
                        text = stringResource(R.string.export_quality_label, format.name, jpgQuality),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    VmSlider(
                        value = jpgQuality.toFloat(),
                        onValueChange = { jpgQuality = it.roundToInt() },
                        valueRange = 50f..100f
                    )
                }
            }

            VmStatusBanner(
                icon = Icons.Outlined.Print,
                message = stringResource(R.string.export_security_note),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
