package com.vmapps.cardstudio.features.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.data.TableConfig
import com.vmapps.cardstudio.core.design.VmCompactField
import com.vmapps.cardstudio.core.design.VmGhostButton
import com.vmapps.cardstudio.core.design.VmPrimaryButton
import com.vmapps.cardstudio.core.design.VmTokens
import com.vmapps.cardstudio.core.engine.TableEngine

@Composable
fun VmTableCellsDialog(
    initialTable: TableConfig,
    onSave: (TableConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var table by remember(initialTable) { mutableStateOf(TableEngine.ensureTable(initialTable)) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = true)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(VmTokens.Radius.xl),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(VmTokens.Space.xl)
            ) {
                Text(
                    text = stringResource(R.string.editor_table_edit_cells),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(VmTokens.Space.xs))
                Text(
                    text = stringResource(R.string.editor_table_cells_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(VmTokens.Space.md))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = VmTokens.Size.previewCardHeight * 2)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
                ) {
                    for (r in 0 until table.rows) {
                        Text(
                            text = if (r == 0 && table.headerRow) {
                                stringResource(R.string.editor_table_header_row_label)
                            } else {
                                stringResource(R.string.editor_table_row_label, r + 1)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
                        ) {
                            for (c in 0 until table.cols) {
                                val cellVal = table.cells.getOrNull(r)?.getOrNull(c).orEmpty()
                                VmCompactField(
                                    value = cellVal,
                                    onValueChange = { next ->
                                        table = TableEngine.updateCell(table, r, c, next)
                                    },
                                    modifier = Modifier.weight(1f),
                                    placeholder = "C${c + 1}",
                                    singleLine = true
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(VmTokens.Space.lg))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VmGhostButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss
                    )
                    VmPrimaryButton(
                        text = stringResource(R.string.action_save),
                        onClick = { onSave(table) }
                    )
                }
            }
        }
    }
}
