package com.vmapps.cardstudio.features.editor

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
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.HorizontalRule
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.OverflowMode
import com.vmapps.cardstudio.core.data.PhotoShape
import com.vmapps.cardstudio.core.design.VmBottomSheet
import com.vmapps.cardstudio.core.design.VmChip
import com.vmapps.cardstudio.core.design.VmCompactField
import com.vmapps.cardstudio.core.design.VmGhostButton
import com.vmapps.cardstudio.core.design.VmIconButton
import com.vmapps.cardstudio.core.design.VmListRow
import com.vmapps.cardstudio.core.design.VmPrimaryButton
import com.vmapps.cardstudio.core.design.VmSectionCard
import com.vmapps.cardstudio.core.design.VmSwitchRow
import com.vmapps.cardstudio.core.design.VmTokens
import com.vmapps.cardstudio.core.engine.AlignEdge
import com.vmapps.cardstudio.core.engine.UnitConverter

private data class ElementChoice(
    val type: ElementType,
    val labelRes: Int,
    val icon: ImageVector
)

private val AllElementChoices = listOf(
    ElementChoice(ElementType.STATIC_TEXT, R.string.el_static_text, Icons.Outlined.TextFields),
    ElementChoice(ElementType.DYNAMIC_FIELD, R.string.el_dynamic_field, Icons.Outlined.Label),
    ElementChoice(ElementType.LABEL_VALUE, R.string.el_label_value, Icons.Outlined.Label),
    ElementChoice(ElementType.PHOTO, R.string.el_photo, Icons.Outlined.Person),
    ElementChoice(ElementType.LOGO, R.string.el_logo, Icons.Outlined.Image),
    ElementChoice(ElementType.SEAL, R.string.el_seal, Icons.Outlined.Verified),
    ElementChoice(ElementType.SIGNATURE, R.string.el_signature, Icons.Outlined.Draw),
    ElementChoice(ElementType.QR_CODE, R.string.el_qr_code, Icons.Outlined.QrCode2),
    ElementChoice(ElementType.BARCODE_128, R.string.el_barcode_128, Icons.Outlined.TableChart),
    ElementChoice(ElementType.AUTO_SERIAL, R.string.el_auto_serial, Icons.Outlined.Numbers),
    ElementChoice(ElementType.ISSUE_DATE, R.string.el_issue_date, Icons.Outlined.CalendarToday),
    ElementChoice(ElementType.TABLE, R.string.el_table, Icons.Outlined.TableChart),
    ElementChoice(ElementType.LINE, R.string.el_line, Icons.Outlined.HorizontalRule),
    ElementChoice(ElementType.RECTANGLE, R.string.el_rectangle, Icons.Outlined.CropSquare)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddElementSheet(
    onDismiss: () -> Unit,
    onAdd: (ElementType, String) -> Unit
) {
    VmBottomSheet(
        title = stringResource(R.string.editor_add_sheet_title),
        onDismissRequest = onDismiss,
        footer = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                VmGhostButton(text = stringResource(R.string.action_close), onClick = onDismiss)
            }
        }
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
        ) {
            AllElementChoices.forEach { choice ->
                val label = stringResource(choice.labelRes)
                VmChip(
                    label = label,
                    selected = false,
                    leadingIcon = choice.icon,
                    onClick = { onAdd(choice.type, label) }
                )
            }
        }
    }
}

@Composable
fun LayersSheet(
    elements: List<CardElement>,
    selectedElementId: String?,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    onToggleVisible: (CardElement) -> Unit,
    onToggleLock: (CardElement) -> Unit,
    onForward: (String) -> Unit,
    onBackward: (String) -> Unit,
    onToFront: (String) -> Unit,
    onToBack: (String) -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onOpenProps: (String) -> Unit
) {
    // Show top-most layer first in panel
    val topDown = remember(elements) { elements.sortedByDescending { it.zIndex } }

    VmBottomSheet(
        title = stringResource(R.string.editor_layers_sheet_title),
        subtitle = stringResource(R.string.editor_layer_count, elements.size),
        onDismissRequest = onDismiss,
        footer = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                VmPrimaryButton(text = stringResource(R.string.action_done), onClick = onDismiss)
            }
        }
    ) {
        if (topDown.isEmpty()) {
            Text(
                text = stringResource(R.string.editor_layers_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = VmTokens.Size.previewCardHeight + VmTokens.Size.previewCardHeight)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
            ) {
                topDown.forEachIndexed { idx, el ->
                    val isSelected = el.id == selectedElementId
                    VmSectionCard {
                        VmListRow(
                            icon = Icons.Outlined.Layers,
                            title = el.name,
                            subtitle = "X ${UnitConverter.formatMm(el.xMm)} · Y ${UnitConverter.formatMm(el.yMm)} mm · z${el.zIndex}",
                            isAccent = isSelected,
                            onClick = { onSelect(el.id) },
                            trailing = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    VmIconButton(
                                        icon = if (el.visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                        contentDescription = stringResource(R.string.editor_prop_visible),
                                        onClick = { onToggleVisible(el) }
                                    )
                                    VmIconButton(
                                        icon = if (el.locked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                        contentDescription = stringResource(R.string.editor_prop_lock),
                                        onClick = { onToggleLock(el) }
                                    )
                                }
                            }
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row {
                                VmIconButton(Icons.Outlined.ArrowUpward, stringResource(R.string.editor_layer_up), { onForward(el.id) }, enabled = idx > 0)
                                VmIconButton(Icons.Outlined.ArrowDownward, stringResource(R.string.editor_layer_down), { onBackward(el.id) }, enabled = idx < topDown.lastIndex)
                                VmGhostButton(stringResource(R.string.editor_layer_front), { onToFront(el.id) })
                                VmGhostButton(stringResource(R.string.editor_layer_back), { onToBack(el.id) })
                            }
                            Row {
                                VmIconButton(Icons.Outlined.Tune, stringResource(R.string.editor_properties), { onOpenProps(el.id) })
                                VmIconButton(Icons.Outlined.ContentCopy, stringResource(R.string.action_duplicate), { onDuplicate(el.id) })
                                VmIconButton(Icons.Outlined.DeleteOutline, stringResource(R.string.action_delete), { onDelete(el.id) }, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ElementPropertiesSheet(
    element: CardElement,
    onDismiss: () -> Unit,
    onSave: (CardElement) -> Unit,
    onAlign: (AlignEdge) -> Unit
) {
    var name by remember(element.id) { mutableStateOf(element.name) }
    var text by remember(element.id) { mutableStateOf(element.text) }
    var labelPrefix by remember(element.id) { mutableStateOf(element.labelPrefix) }
    var fieldKey by remember(element.id) { mutableStateOf(element.fieldMeta.key) }
    var xText by remember(element.id) { mutableStateOf(UnitConverter.formatMm(element.xMm)) }
    var yText by remember(element.id) { mutableStateOf(UnitConverter.formatMm(element.yMm)) }
    var wText by remember(element.id) { mutableStateOf(UnitConverter.formatMm(element.widthMm)) }
    var hText by remember(element.id) { mutableStateOf(UnitConverter.formatMm(element.heightMm)) }
    var rotText by remember(element.id) { mutableStateOf(element.rotationDeg.toInt().toString()) }
    var fontSizeText by remember(element.id) { mutableStateOf(element.textStyle.fontSizePt.toInt().toString()) }
    var bold by remember(element.id) { mutableStateOf(element.textStyle.bold) }
    var italic by remember(element.id) { mutableStateOf(element.textStyle.italic) }
    var underline by remember(element.id) { mutableStateOf(element.textStyle.underline) }
    var overflow by remember(element.id) { mutableStateOf(element.textStyle.overflowMode) }
    var photoShape by remember(element.id) { mutableStateOf(element.photoShape) }
    var borderEnabled by remember(element.id) { mutableStateOf(element.boxStyle.borderEnabled) }
    var fillEnabled by remember(element.id) { mutableStateOf(element.boxStyle.fillEnabled) }
    var locked by remember(element.id) { mutableStateOf(element.locked) }
    var visible by remember(element.id) { mutableStateOf(element.visible) }

    VmBottomSheet(
        title = stringResource(R.string.editor_props_sheet_title),
        subtitle = element.type.name,
        onDismissRequest = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VmGhostButton(text = stringResource(R.string.action_cancel), onClick = onDismiss)
                VmPrimaryButton(
                    text = stringResource(R.string.action_save),
                    onClick = {
                        onSave(
                            element.copy(
                                name = name.trim().ifEmpty { element.name },
                                text = text,
                                labelPrefix = labelPrefix,
                                xMm = if (locked) element.xMm else (xText.toDoubleOrNull() ?: element.xMm),
                                yMm = if (locked) element.yMm else (yText.toDoubleOrNull() ?: element.yMm),
                                widthMm = (wText.toDoubleOrNull() ?: element.widthMm).coerceAtLeast(2.0),
                                heightMm = (hText.toDoubleOrNull() ?: element.heightMm).coerceAtLeast(2.0),
                                rotationDeg = rotText.toFloatOrNull() ?: element.rotationDeg,
                                locked = locked,
                                visible = visible,
                                photoShape = photoShape,
                                fieldMeta = element.fieldMeta.copy(key = fieldKey.trim()),
                                textStyle = element.textStyle.copy(
                                    fontSizePt = (fontSizeText.toFloatOrNull() ?: element.textStyle.fontSizePt).coerceIn(4f, 72f),
                                    bold = bold,
                                    italic = italic,
                                    underline = underline,
                                    overflowMode = overflow
                                ),
                                boxStyle = element.boxStyle.copy(
                                    borderEnabled = borderEnabled,
                                    fillEnabled = fillEnabled
                                )
                            )
                        )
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
            Text(stringResource(R.string.editor_prop_name), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            VmCompactField(value = name, onValueChange = { name = it }, placeholder = stringResource(R.string.editor_prop_name))

            if (element.type in listOf(ElementType.STATIC_TEXT, ElementType.DYNAMIC_FIELD, ElementType.LABEL_VALUE, ElementType.AUTO_SERIAL, ElementType.ISSUE_DATE, ElementType.QR_CODE, ElementType.BARCODE_128)) {
                Text(stringResource(R.string.editor_prop_text), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                VmCompactField(value = text, onValueChange = { text = it }, placeholder = stringResource(R.string.editor_prop_text))
            }

            if (element.type == ElementType.LABEL_VALUE) {
                Text(stringResource(R.string.editor_prop_label_prefix), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                VmCompactField(value = labelPrefix, onValueChange = { labelPrefix = it }, placeholder = "ID: ")
            }

            if (element.type in listOf(ElementType.DYNAMIC_FIELD, ElementType.LABEL_VALUE, ElementType.PHOTO, ElementType.QR_CODE, ElementType.BARCODE_128)) {
                Text(stringResource(R.string.editor_prop_field_key), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                VmCompactField(value = fieldKey, onValueChange = { fieldKey = it }, placeholder = "roll_no")
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.editor_prop_x), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    VmCompactField(value = xText, onValueChange = { xText = it }, placeholder = "0", keyboardType = KeyboardType.Decimal)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.editor_prop_y), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    VmCompactField(value = yText, onValueChange = { yText = it }, placeholder = "0", keyboardType = KeyboardType.Decimal)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.editor_prop_w), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    VmCompactField(value = wText, onValueChange = { wText = it }, placeholder = "30", keyboardType = KeyboardType.Decimal)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.editor_prop_h), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    VmCompactField(value = hText, onValueChange = { hText = it }, placeholder = "8", keyboardType = KeyboardType.Decimal)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.editor_prop_font_size), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    VmCompactField(value = fontSizeText, onValueChange = { fontSizeText = it }, placeholder = "9", keyboardType = KeyboardType.Number)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.editor_prop_rotate), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    VmCompactField(value = rotText, onValueChange = { rotText = it }, placeholder = "0", keyboardType = KeyboardType.Number)
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap), verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)) {
                VmChip(stringResource(R.string.editor_prop_bold), bold, { bold = !bold }, dense = true)
                VmChip(stringResource(R.string.editor_prop_italic), italic, { italic = !italic }, dense = true)
                VmChip(stringResource(R.string.editor_prop_underline), underline, { underline = !underline }, dense = true)
                VmChip(stringResource(R.string.editor_prop_border), borderEnabled, { borderEnabled = !borderEnabled }, dense = true)
                VmChip(stringResource(R.string.editor_prop_fill), fillEnabled, { fillEnabled = !fillEnabled }, dense = true)
            }

            Text(stringResource(R.string.editor_prop_overflow), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)) {
                VmChip(stringResource(R.string.editor_overflow_shrink), overflow == OverflowMode.SHRINK_TO_FIT, { overflow = OverflowMode.SHRINK_TO_FIT }, dense = true)
                VmChip(stringResource(R.string.editor_overflow_wrap), overflow == OverflowMode.WRAP_LINES, { overflow = OverflowMode.WRAP_LINES }, dense = true)
                VmChip(stringResource(R.string.editor_overflow_flag), overflow == OverflowMode.FLAG_OVERFLOW, { overflow = OverflowMode.FLAG_OVERFLOW }, dense = true)
            }

            if (element.type == ElementType.PHOTO) {
                Text(stringResource(R.string.editor_prop_shape), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)) {
                    VmChip(stringResource(R.string.editor_shape_rect), photoShape == PhotoShape.RECTANGLE, { photoShape = PhotoShape.RECTANGLE }, dense = true)
                    VmChip(stringResource(R.string.editor_shape_rounded), photoShape == PhotoShape.ROUNDED, { photoShape = PhotoShape.ROUNDED }, dense = true)
                    VmChip(stringResource(R.string.editor_shape_circle), photoShape == PhotoShape.CIRCLE, { photoShape = PhotoShape.CIRCLE }, dense = true)
                }
            }

            Text(stringResource(R.string.editor_prop_align), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap), verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)) {
                VmChip(stringResource(R.string.editor_align_left), false, { onAlign(AlignEdge.LEFT) }, isUtility = true, dense = true)
                VmChip(stringResource(R.string.editor_align_cx), false, { onAlign(AlignEdge.CENTER_X) }, isUtility = true, dense = true)
                VmChip(stringResource(R.string.editor_align_right), false, { onAlign(AlignEdge.RIGHT) }, isUtility = true, dense = true)
                VmChip(stringResource(R.string.editor_align_top), false, { onAlign(AlignEdge.TOP) }, isUtility = true, dense = true)
                VmChip(stringResource(R.string.editor_align_cy), false, { onAlign(AlignEdge.CENTER_Y) }, isUtility = true, dense = true)
                VmChip(stringResource(R.string.editor_align_bottom), false, { onAlign(AlignEdge.BOTTOM) }, isUtility = true, dense = true)
            }

            VmSwitchRow(title = stringResource(R.string.editor_prop_lock), checked = locked, onCheckedChange = { locked = it })
            VmSwitchRow(title = stringResource(R.string.editor_prop_visible), checked = visible, onCheckedChange = { visible = it })
        }
    }
}
