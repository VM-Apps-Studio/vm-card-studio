package com.vmapps.cardstudio.features.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.HorizontalRule
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.VerticalAlignBottom
import androidx.compose.material.icons.outlined.VerticalAlignTop
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.zIndex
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
import com.vmapps.cardstudio.core.design.VmTextField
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
    onToFront: (String) -> Unit,
    onToBack: (String) -> Unit,
    onReorder: (List<String>) -> Unit,
    onGroupWithAbove: (String) -> Unit,
    onUngroup: (String) -> Unit,
    onRenameGroup: (String, String) -> Unit,
    onDuplicate: (String) -> Unit,
    onDelete: (String) -> Unit,
    onOpenProps: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val rowHeightPx = remember(density) { with(density) { (VmTokens.Size.touchTarget + VmTokens.Space.xs).toPx() } }
    val groupSwipePx = remember(density) { with(density) { VmTokens.Size.touchTarget.toPx() } }

    // Keep local top-down order synchronized with elements for smooth drag feedback
    val ordered = remember(elements) {
        mutableStateListOf<CardElement>().apply {
            addAll(elements.sortedByDescending { it.zIndex })
        }
    }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }

    val collapsedGroups = remember { mutableStateMapOf<String, Boolean>() }
    var renameTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    val groupPrefix = stringResource(R.string.editor_layer_group_prefix)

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
        if (ordered.isEmpty()) {
            Text(
                text = stringResource(R.string.editor_layers_empty),
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant
            )
        } else {
            Text(
                text = stringResource(R.string.editor_layer_group_hint),
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant.copy(alpha = VmTokens.Alpha.helper),
                modifier = Modifier.padding(bottom = VmTokens.Space.xs)
            )
            val seenGroups = HashSet<String>()
            val groupCounts = ordered.mapNotNull { it.groupId }.groupingBy { it }.eachCount()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = VmTokens.Size.previewCardHeight + VmTokens.Size.previewCardHeight)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
            ) {
                ordered.forEachIndexed { idx, el ->
                    val gId = el.groupId
                    val isGroupHeader = gId != null && seenGroups.add(gId)
                    if (isGroupHeader && gId != null) {
                        val isCollapsed = collapsedGroups[gId] == true
                        val gName = el.groupName?.takeIf { it.isNotBlank() } ?: groupPrefix
                        val gCount = groupCounts[gId] ?: 1
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(VmTokens.Radius.sm),
                            color = cs.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = VmTokens.Size.denseChip)
                                    .clickable { collapsedGroups[gId] = !isCollapsed }
                                    .padding(horizontal = VmTokens.Space.xs),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isCollapsed) Icons.Outlined.ChevronRight else Icons.Outlined.ExpandMore,
                                    contentDescription = null,
                                    tint = cs.onSurfaceVariant,
                                    modifier = Modifier.size(VmTokens.Size.iconMd)
                                )
                                Spacer(Modifier.width(VmTokens.Space.xs))
                                Icon(
                                    imageVector = Icons.Outlined.Folder,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(VmTokens.Size.iconSm)
                                )
                                Spacer(Modifier.width(VmTokens.Space.xs))
                                Text(
                                    text = "$gName ($gCount)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                VmIconButton(
                                    icon = Icons.Outlined.Edit,
                                    contentDescription = stringResource(R.string.editor_layer_group_rename),
                                    onClick = { renameTarget = gId to gName }
                                )
                            }
                        }
                    }

                    if (gId != null && collapsedGroups[gId] == true) {
                        return@forEachIndexed
                    }

                    val isSelected = el.id == selectedElementId
                    val isDragging = draggingId == el.id
                    var swipeX by remember(el.id) { mutableFloatStateOf(0f) }
                    var menuOpen by remember(el.id) { mutableStateOf(false) }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isDragging) 1f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) dragOffsetY else 0f
                                translationX = swipeX
                                alpha = if (el.visible) 1f else 0.55f
                            }
                            .pointerInput(el.id, ordered.size, gId) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (swipeX > groupSwipePx && idx > 0) {
                                            onGroupWithAbove(el.id)
                                        } else if (swipeX < -groupSwipePx && gId != null) {
                                            onUngroup(el.id)
                                        }
                                        swipeX = 0f
                                    },
                                    onDragCancel = { swipeX = 0f },
                                    onHorizontalDrag = { _, dragAmount ->
                                        swipeX = (swipeX + dragAmount).coerceIn(-groupSwipePx * 1.4f, groupSwipePx * 1.4f)
                                    }
                                )
                            },
                        shape = RoundedCornerShape(VmTokens.Radius.md),
                        color = when {
                            isDragging -> cs.surfaceContainerHighest
                            isSelected -> cs.primaryContainer
                            else -> cs.surfaceContainerLow
                        },
                        tonalElevation = if (isDragging) VmTokens.Elevation.primaryBtn else VmTokens.Elevation.none
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = VmTokens.Size.touchTarget)
                                .clickable { onSelect(el.id) }
                                .padding(start = VmTokens.Space.xxs, end = VmTokens.Space.xxs),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (gId != null) {
                                Spacer(Modifier.width(VmTokens.Space.sm))
                                Box(
                                    modifier = Modifier
                                        .width(VmTokens.Space.xxs)
                                        .height(VmTokens.Size.iconLg)
                                        .clip(RoundedCornerShape(VmTokens.Radius.pill))
                                        .background(cs.primary.copy(alpha = VmTokens.Alpha.focusBorder))
                                )
                                Spacer(Modifier.width(VmTokens.Space.xs))
                            }

                            // Drag handle (≡) for vertical reordering
                            Box(
                                modifier = Modifier
                                    .size(VmTokens.Size.iconBtn)
                                    .pointerInput(el.id) {
                                        detectDragGestures(
                                            onDragStart = {
                                                draggingId = el.id
                                                dragOffsetY = 0f
                                                dragAccumY = 0f
                                            },
                                            onDragEnd = {
                                                val ids = ordered.map { it.id }
                                                draggingId = null
                                                dragOffsetY = 0f
                                                dragAccumY = 0f
                                                onReorder(ids)
                                            },
                                            onDragCancel = {
                                                draggingId = null
                                                dragOffsetY = 0f
                                                dragAccumY = 0f
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffsetY += dragAmount.y
                                                dragAccumY += dragAmount.y
                                                val curIdx = ordered.indexOfFirst { it.id == el.id }
                                                if (curIdx >= 0) {
                                                    if (dragAccumY > rowHeightPx && curIdx < ordered.lastIndex) {
                                                        val moved = ordered.removeAt(curIdx)
                                                        ordered.add(curIdx + 1, moved)
                                                        dragAccumY -= rowHeightPx
                                                        dragOffsetY -= rowHeightPx
                                                    } else if (dragAccumY < -rowHeightPx && curIdx > 0) {
                                                        val moved = ordered.removeAt(curIdx)
                                                        ordered.add(curIdx - 1, moved)
                                                        dragAccumY += rowHeightPx
                                                        dragOffsetY += rowHeightPx
                                                    }
                                                }
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DragHandle,
                                    contentDescription = stringResource(R.string.editor_layer_drag_handle),
                                    tint = if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                    modifier = Modifier.size(VmTokens.Size.iconMd)
                                )
                            }

                            Text(
                                text = el.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) cs.onPrimaryContainer else cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = VmTokens.Space.xs)
                            )

                            VmIconButton(
                                icon = if (el.visible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                                contentDescription = stringResource(R.string.editor_prop_visible),
                                onClick = { onToggleVisible(el) },
                                tint = if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant
                            )
                            VmIconButton(
                                icon = if (el.locked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                contentDescription = stringResource(R.string.editor_prop_lock),
                                onClick = { onToggleLock(el) },
                                tint = if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant
                            )
                            VmIconButton(
                                icon = Icons.Outlined.VerticalAlignTop,
                                contentDescription = stringResource(R.string.editor_layer_front),
                                onClick = { onToFront(el.id) },
                                enabled = idx > 0,
                                tint = if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant
                            )
                            VmIconButton(
                                icon = Icons.Outlined.VerticalAlignBottom,
                                contentDescription = stringResource(R.string.editor_layer_back),
                                onClick = { onToBack(el.id) },
                                enabled = idx < ordered.lastIndex,
                                tint = if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant
                            )

                            Box {
                                VmIconButton(
                                    icon = Icons.Outlined.MoreVert,
                                    contentDescription = stringResource(R.string.editor_layer_more),
                                    onClick = { menuOpen = true },
                                    tint = if (isSelected) cs.onPrimaryContainer else cs.onSurfaceVariant
                                )
                                DropdownMenu(
                                    expanded = menuOpen,
                                    onDismissRequest = { menuOpen = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.editor_properties)) },
                                        leadingIcon = { Icon(Icons.Outlined.Tune, contentDescription = null) },
                                        onClick = {
                                            menuOpen = false
                                            onOpenProps(el.id)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.action_duplicate)) },
                                        leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                                        onClick = {
                                            menuOpen = false
                                            onDuplicate(el.id)
                                        }
                                    )
                                    if (gId != null) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.editor_layer_ungroup)) },
                                            leadingIcon = { Icon(Icons.Outlined.FolderOff, contentDescription = null) },
                                            onClick = {
                                                menuOpen = false
                                                onUngroup(el.id)
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.action_delete), color = cs.error) },
                                        leadingIcon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = cs.error) },
                                        onClick = {
                                            menuOpen = false
                                            onDelete(el.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    renameTarget?.let { (gId, currentName) ->
        var draftName by remember(gId, currentName) { mutableStateOf(currentName) }
        VmBottomSheet(
            title = stringResource(R.string.editor_layer_group_rename),
            onDismissRequest = { renameTarget = null },
            footer = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VmGhostButton(text = stringResource(R.string.action_cancel), onClick = { renameTarget = null })
                    VmPrimaryButton(
                        text = stringResource(R.string.action_save),
                        onClick = {
                            if (draftName.isNotBlank()) {
                                onRenameGroup(gId, draftName.trim())
                            }
                            renameTarget = null
                        }
                    )
                }
            }
        ) {
            VmTextField(
                value = draftName,
                onValueChange = { draftName = it },
                label = stringResource(R.string.editor_layer_group_name_label),
                modifier = Modifier.fillMaxWidth()
            )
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
