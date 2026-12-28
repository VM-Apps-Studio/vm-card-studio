package com.vmapps.cardstudio.features.editor

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import kotlin.math.abs
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.BorderStyle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FormatColorFill
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.RoundedCorner
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.ViewQuilt
import androidx.compose.material3.Icon
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FormatAlignJustify
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.data.BackgroundFitMode
import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.HorizontalAlign
import com.vmapps.cardstudio.core.data.PageSide
import com.vmapps.cardstudio.core.data.PhotoShape
import com.vmapps.cardstudio.core.design.VmChip
import com.vmapps.cardstudio.core.design.VmEmptyState
import com.vmapps.cardstudio.core.design.VmIconButton
import com.vmapps.cardstudio.core.design.VmScreenScaffold
import com.vmapps.cardstudio.core.design.VmSecondaryButton
import com.vmapps.cardstudio.core.design.VmSectionCard
import com.vmapps.cardstudio.core.design.VmSegmentedControl
import com.vmapps.cardstudio.core.design.VmStatusBanner
import androidx.compose.material.icons.outlined.FormatAlignCenter
import androidx.compose.material.icons.outlined.FormatAlignLeft
import androidx.compose.material.icons.outlined.FormatAlignRight
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.FormatItalic
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.FormatUnderlined
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.RotateRight
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.ui.platform.LocalConfiguration
import com.vmapps.cardstudio.core.design.VmCardFonts
import com.vmapps.cardstudio.core.engine.TableEngine
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.FitScreen
import androidx.compose.material.icons.outlined.SwapHoriz
import com.vmapps.cardstudio.core.design.VmSlider
import com.vmapps.cardstudio.core.design.VmTokens
import com.vmapps.cardstudio.core.design.parseVmHexColor
import com.vmapps.cardstudio.core.design.vmWarningColor
import com.vmapps.cardstudio.core.design.vmWarningContainerColor
import com.vmapps.cardstudio.core.engine.AlignEdge
import com.vmapps.cardstudio.core.engine.EditorEngine
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun EditorScreen(
    project: CardProject?,
    selectedElementId: String?,
    canUndo: Boolean,
    canRedo: Boolean,
    templateMessage: String?,
    onClearTemplateMessage: () -> Unit,
    loadBitmap: suspend (String, String?) -> Bitmap?,
    onSelectElement: (String?) -> Unit,
    onAddElement: (PageSide, ElementType, String) -> Unit,
    onUpdateBackgroundColor: (PageSide, String) -> Unit,
    onUpdateElement: (PageSide, CardElement, Boolean) -> Unit,
    onMoveSelected: (PageSide, Double, Double, Double?) -> Unit,
    onAlignElement: (PageSide, String, AlignEdge) -> Unit,
    onLayerForward: (PageSide, String) -> Unit,
    onLayerBackward: (PageSide, String) -> Unit,
    onLayerToFront: (PageSide, String) -> Unit,
    onLayerToBack: (PageSide, String) -> Unit,
    onReorderLayers: (PageSide, List<String>) -> Unit = { _, _ -> },
    onGroupLayerWithAbove: (PageSide, String, String) -> Unit = { _, _, _ -> },
    onUngroupLayer: (PageSide, String) -> Unit = { _, _ -> },
    onRenameLayerGroup: (PageSide, String, String) -> Unit = { _, _, _ -> },
    onDuplicateElement: (PageSide, String, String) -> Unit,
    onDeleteElement: (PageSide, String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onExportTemplate: (CardProject, Uri) -> Unit,
    onImportTemplate: (Uri) -> Unit,
    onAutoLayoutExcel: (Uri) -> Unit,
    onImportBlueprint: (Uri) -> Unit,
    onOpenSetup: () -> Unit
) {
    var selectedSide by remember { mutableStateOf(PageSide.FRONT) }
    var snapGridEnabled by remember { mutableStateOf(true) }
    var cleanPreview by remember { mutableStateOf(false) }
    var zoomFactor by remember { mutableFloatStateOf(1f) }
    var panOffsetX by remember { mutableFloatStateOf(0f) }
    var panOffsetY by remember { mutableFloatStateOf(0f) }
    var showBgColorSheet by remember { mutableStateOf(false) }
    var inlineEditElement by remember { mutableStateOf<CardElement?>(null) }
    var styleColorTarget by remember { mutableStateOf<String?>(null) }
    var showTableCellsDialog by remember { mutableStateOf(false) }
    var activeToolPanel by remember(selectedElementId) { mutableStateOf<String?>(null) }
    var showFontMenu by remember(selectedElementId) { mutableStateOf(false) }
    var showSizeMenu by remember(selectedElementId) { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showLayersSheet by remember { mutableStateOf(false) }
    var showPropsSheet by remember { mutableStateOf(false) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val activeSide = if (project?.setup?.doubleSided == true) selectedSide else PageSide.FRONT
    val bgConfig = project?.backgroundFor(activeSide)

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null && project != null) onExportTemplate(project, uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportTemplate(uri)
    }
    val autoLayoutLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onAutoLayoutExcel(uri)
    }
    val blueprintLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportBlueprint(uri)
    }

    LaunchedEffect(project?.id, activeSide, bgConfig?.localFileName) {
        previewBitmap = if (project != null && bgConfig?.hasImage == true) {
            loadBitmap(project.id, bgConfig.localFileName)
        } else {
            null
        }
    }

    VmScreenScaffold(
        title = stringResource(R.string.canvas_title),
        subtitle = project?.name,
        actions = {
            if (project != null) {
                VmIconButton(
                    icon = Icons.AutoMirrored.Outlined.Undo,
                    contentDescription = stringResource(R.string.editor_undo),
                    enabled = canUndo,
                    onClick = onUndo
                )
                VmIconButton(
                    icon = Icons.AutoMirrored.Outlined.Redo,
                    contentDescription = stringResource(R.string.editor_redo),
                    enabled = canRedo,
                    onClick = onRedo
                )
            }
        }
    ) { padding ->
        if (project == null) {
            VmEmptyState(
                icon = Icons.Outlined.ViewQuilt,
                title = stringResource(R.string.canvas_no_project_title),
                subtitle = stringResource(R.string.canvas_no_project_sub),
                actionLabel = stringResource(R.string.action_open_setup),
                onAction = onOpenSetup,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
            return@VmScreenScaffold
        }

        val setup = project.setup
        val sideElements = project.elementsFor(activeSide)
        val renderedElements = remember(sideElements) { EditorEngine.sortedForRender(sideElements) }
        val selectedElement = sideElements.firstOrNull { it.id == selectedElementId }
        val ratio = (setup.totalWidthMm / setup.totalHeightMm).toFloat().coerceIn(0.4f, 2.5f)
        val trimColor = MaterialTheme.colorScheme.primary
        val safeColor = MaterialTheme.colorScheme.tertiary
        val gridColor = MaterialTheme.colorScheme.outlineVariant
        val copySuffix = stringResource(R.string.home_copy_suffix)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = VmTokens.Space.lg, vertical = VmTokens.Space.xs),
            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
        ) {
            if (templateMessage != null) {
                VmStatusBanner(
                    icon = Icons.Outlined.Layers,
                    message = templateMessage,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.clickable { onClearTemplateMessage() }
                )
            }

            if (setup.doubleSided) {
                val frontLabel = stringResource(R.string.bg_side_front)
                val backLabel = stringResource(R.string.bg_side_back)
                VmSegmentedControl(
                    options = listOf(PageSide.FRONT, PageSide.BACK),
                    selectedOption = activeSide,
                    onOptionSelected = {
                        selectedSide = it
                        onSelectElement(null)
                    },
                    labelProvider = { if (it == PageSide.FRONT) frontLabel else backLabel }
                )
            }

            // Balanced 2-Row Full-Width Toolbar (eliminates orphan Reset row & wasted right gap)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                ) {
                    VmChip(
                        label = stringResource(R.string.editor_add_element),
                        selected = true,
                        leadingIcon = Icons.Outlined.Add,
                        onClick = { showAddSheet = true },
                        modifier = Modifier.weight(1f)
                    )
                    VmChip(
                        label = stringResource(R.string.editor_layer_count, sideElements.size),
                        selected = false,
                        leadingIcon = Icons.Outlined.Layers,
                        onClick = { showLayersSheet = true },
                        modifier = Modifier.weight(1f)
                    )
                    VmChip(
                        label = stringResource(R.string.editor_properties),
                        selected = false,
                        leadingIcon = Icons.Outlined.Tune,
                        onClick = { if (selectedElement != null) showPropsSheet = true else showLayersSheet = true },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                ) {
                    VmChip(
                        label = stringResource(R.string.editor_bg_short),
                        selected = false,
                        leadingIcon = Icons.Outlined.Palette,
                        onClick = { showBgColorSheet = true },
                        dense = true,
                        modifier = Modifier.weight(1f)
                    )
                    VmChip(
                        label = stringResource(R.string.editor_grid_short),
                        selected = snapGridEnabled && !cleanPreview,
                        leadingIcon = Icons.Outlined.GridOn,
                        onClick = {
                            if (cleanPreview) {
                                cleanPreview = false
                                snapGridEnabled = true
                            } else {
                                snapGridEnabled = !snapGridEnabled
                            }
                        },
                        dense = true,
                        modifier = Modifier.weight(1f)
                    )
                    VmChip(
                        label = stringResource(R.string.editor_clean_preview),
                        selected = cleanPreview,
                        leadingIcon = if (cleanPreview) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        onClick = { cleanPreview = !cleanPreview },
                        dense = true,
                        modifier = Modifier.weight(1f)
                    )
                    VmChip(
                        label = "${(zoomFactor * 100).roundToInt()}%",
                        selected = zoomFactor != 1f,
                        leadingIcon = Icons.Outlined.ZoomIn,
                        onClick = {
                            zoomFactor = 1f
                            panOffsetX = 0f
                            panOffsetY = 0f
                        },
                        dense = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Canvas Card
            VmSectionCard {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
                        .clip(RoundedCornerShape(VmTokens.Radius.sm))
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newZoom = (zoomFactor * zoom).coerceIn(0.6f, 5.0f)
                                zoomFactor = newZoom
                                if (newZoom > 1.01f) {
                                    panOffsetX += pan.x
                                    panOffsetY += pan.y
                                } else {
                                    panOffsetX = 0f
                                    panOffsetY = 0f
                                }
                            }
                        }
                        .graphicsLayer(
                            scaleX = zoomFactor,
                            scaleY = zoomFactor,
                            translationX = panOffsetX,
                            translationY = panOffsetY
                        )
                ) {
                    val density = LocalDensity.current
                    val canvasWidthPx = with(density) { maxWidth.toPx() }
                    val canvasHeightPx = with(density) { maxHeight.toPx() }
                    val pxPerMmX = (canvasWidthPx / setup.totalWidthMm).toFloat()
                    val pxPerMmY = (canvasHeightPx / setup.totalHeightMm).toFloat()

                    Surface(
                        shape = RoundedCornerShape(VmTokens.Radius.sm),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shadowElevation = VmTokens.Elevation.card,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { onSelectElement(null) }
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Locked background layer
                            val bmp = previewBitmap
                            if (bmp != null && bgConfig != null) {
                                val scale = when (bgConfig.fitMode) {
                                    BackgroundFitMode.FIT -> ContentScale.Fit
                                    BackgroundFitMode.FILL -> ContentScale.Crop
                                    BackgroundFitMode.STRETCH -> ContentScale.FillBounds
                                    BackgroundFitMode.CROP -> ContentScale.Crop
                                }
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = bgConfig.originalDisplayName,
                                    contentScale = scale,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .alpha(bgConfig.opacity.coerceIn(0f, 1f))
                                )
                            } else {
                                val solidBg = parseVmHexColor(
                                    bgConfig?.solidColorHex.orEmpty(),
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(solidBg)
                                )
                            }

                            // Grid + bleed/trim/safe margin overlay
                            if (!cleanPreview) Canvas(modifier = Modifier.fillMaxSize()) {
                                if (snapGridEnabled) {
                                    val stepMm = 5.0
                                    var x = stepMm
                                    while (x < setup.totalWidthMm) {
                                        val px = (x * pxPerMmX).toFloat()
                                        drawLine(gridColor.copy(alpha = 0.25f), Offset(px, 0f), Offset(px, size.height), strokeWidth = 1f)
                                        x += stepMm
                                    }
                                    var y = stepMm
                                    while (y < setup.totalHeightMm) {
                                        val py = (y * pxPerMmY).toFloat()
                                        drawLine(gridColor.copy(alpha = 0.25f), Offset(0f, py), Offset(size.width, py), strokeWidth = 1f)
                                        y += stepMm
                                    }
                                }

                                val trimLeft = (setup.bleedMm * pxPerMmX).toFloat()
                                val trimTop = (setup.bleedMm * pxPerMmY).toFloat()
                                val trimW = (setup.widthMm * pxPerMmX).toFloat()
                                val trimH = (setup.heightMm * pxPerMmY).toFloat()
                                drawRect(trimColor, Offset(trimLeft, trimTop), Size(trimW, trimH), style = Stroke(width = 2f))

                                if (setup.safeMarginMm > 0.0) {
                                    val sL = trimLeft + (setup.safeMarginMm * pxPerMmX).toFloat()
                                    val sT = trimTop + (setup.safeMarginMm * pxPerMmY).toFloat()
                                    val sW = (setup.safeWidthMm * pxPerMmX).toFloat()
                                    val sH = (setup.safeHeightMm * pxPerMmY).toFloat()
                                    drawRect(safeColor.copy(alpha = 0.6f), Offset(sL, sT), Size(sW, sH), style = Stroke(width = 1.5f))
                                }
                            }

                            // Render elements strictly in layer zIndex order (bottom → top)
                            renderedElements.forEach { el ->
                                val isSelected = !cleanPreview && el.id == selectedElementId
                                val leftPx = ((setup.bleedMm + el.xMm) * pxPerMmX).roundToInt()
                                val topPx = ((setup.bleedMm + el.yMm) * pxPerMmY).roundToInt()
                                val widthDp = with(density) { (el.widthMm * pxPerMmX).toFloat().toDp() }
                                val heightDp = with(density) { (el.heightMm * pxPerMmY).toFloat().toDp() }

                                var dragAccumX by remember(el.id) { mutableFloatStateOf(0f) }
                                var dragAccumY by remember(el.id) { mutableFloatStateOf(0f) }
                                var resizeLeftPx by remember(el.id) { mutableFloatStateOf(0f) }
                                var resizeRightPx by remember(el.id) { mutableFloatStateOf(0f) }
                                var resizeBottomPx by remember(el.id) { mutableFloatStateOf(0f) }

                                // Always read freshest element & canvas state inside pointerInput
                                // so dragging/resizing never reverts renamed text, styles, or colors.
                                val currentEl by rememberUpdatedState(el)
                                val currentActiveSide by rememberUpdatedState(activeSide)
                                val currentSnapGrid by rememberUpdatedState(snapGridEnabled)
                                val currentPxPerMmX by rememberUpdatedState(pxPerMmX)
                                val currentPxPerMmY by rememberUpdatedState(pxPerMmY)

                                val isTextEl = el.type in setOf(
                                    ElementType.STATIC_TEXT,
                                    ElementType.DYNAMIC_FIELD,
                                    ElementType.LABEL_VALUE,
                                    ElementType.AUTO_SERIAL,
                                    ElementType.ISSUE_DATE
                                )
                                val minBoxPxX = (6.0 * pxPerMmX).toFloat()
                                val minBoxPxY = (4.0 * pxPerMmY).toFloat()
                                val baseWPx = (el.widthMm * pxPerMmX).toFloat()
                                val baseHPx = (el.heightMm * pxPerMmY).toFloat()
                                val liveWPx = (baseWPx + resizeRightPx - resizeLeftPx).coerceAtLeast(minBoxPxX)
                                val liveHPx = (baseHPx + resizeBottomPx).coerceAtLeast(minBoxPxY)
                                val liveWidthDp = with(density) { liveWPx.toDp() }
                                val liveHeightDp = with(density) { liveHPx.toDp() }
                                val liveScale = if (baseWPx > 0f && resizeBottomPx != 0f) (liveWPx / baseWPx).coerceIn(0.4f, 4.0f) else 1f
                                val previewEl = if (liveScale != 1f) {
                                    el.copy(textStyle = el.textStyle.copy(fontSizePt = (el.textStyle.fontSizePt * liveScale).coerceIn(4f, 96f)))
                                } else el

                                val handleOutsetPx = with(density) { VmTokens.Size.handleOutset.roundToPx() }

                                Box(
                                    modifier = Modifier
                                        .offset { IntOffset(leftPx, topPx) }
                                        .size(width = liveWidthDp, height = liveHeightDp)
                                        .graphicsLayer {
                                            // GPU-only translation avoids layout hitbox feedback loop / runaway jumps
                                            translationX = dragAccumX + resizeLeftPx
                                            translationY = dragAccumY
                                            rotationZ = currentEl.rotationDeg
                                        }
                                        .pointerInput(el.id) {
                                            detectDragGestures(
                                                onDragStart = {
                                                    onSelectElement(currentEl.id)
                                                    dragAccumX = 0f
                                                    dragAccumY = 0f
                                                },
                                                onDragCancel = {
                                                    dragAccumX = 0f
                                                    dragAccumY = 0f
                                                },
                                                onDragEnd = {
                                                    val latest = currentEl
                                                    if (!latest.locked) {
                                                        val dxMm = dragAccumX / currentPxPerMmX
                                                        val dyMm = dragAccumY / currentPxPerMmY
                                                        if (dxMm != 0f || dyMm != 0f) {
                                                            val moved = EditorEngine.moveElement(
                                                                element = latest,
                                                                targetXMm = latest.xMm + dxMm,
                                                                targetYMm = latest.yMm + dyMm,
                                                                snapGridMm = if (currentSnapGrid) EditorEngine.DEFAULT_GRID_MM else null
                                                            )
                                                            onUpdateElement(currentActiveSide, moved, true)
                                                        }
                                                    }
                                                    dragAccumX = 0f
                                                    dragAccumY = 0f
                                                }
                                            ) { change, dragAmount ->
                                                change.consume()
                                                if (!currentEl.locked) {
                                                    dragAccumX += dragAmount.x
                                                    dragAccumY += dragAmount.y
                                                }
                                            }
                                        }
                                        .combinedClickable(
                                            onClick = { onSelectElement(currentEl.id) },
                                            onDoubleClick = {
                                                val latest = currentEl
                                                onSelectElement(latest.id)
                                                if (isTextEl) inlineEditElement = latest
                                            }
                                        )
                                ) {
                                    ElementPreviewBody(
                                        element = previewEl,
                                        isSelected = isSelected
                                    )

                                    if (isSelected && !el.locked) {
                                        // Right edge pill handle (width only, sleek outside edge)
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .offset { IntOffset(handleOutsetPx, 0) }
                                                .size(VmTokens.Size.handleTouchBox)
                                                .pointerInput(el.id) {
                                                    detectDragGestures(
                                                        onDragCancel = { resizeRightPx = 0f },
                                                        onDragEnd = {
                                                            val latest = currentEl
                                                            val newW = (latest.widthMm + resizeRightPx / currentPxPerMmX).coerceAtLeast(6.0)
                                                            onUpdateElement(currentActiveSide, latest.copy(widthMm = newW), true)
                                                            resizeRightPx = 0f
                                                        }
                                                    ) { change, dragAmount ->
                                                        change.consume()
                                                        resizeRightPx += dragAmount.x
                                                    }
                                                }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(width = VmTokens.Size.handlePillW, height = VmTokens.Size.handlePillH)
                                                    .clip(RoundedCornerShape(VmTokens.Radius.pill))
                                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                                    .border(
                                                        width = VmTokens.Stroke.focus,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = RoundedCornerShape(VmTokens.Radius.pill)
                                                    )
                                            )
                                        }

                                        // Left edge pill handle (width only from left edge, never covers text)
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .align(Alignment.CenterStart)
                                                .offset { IntOffset(-handleOutsetPx, 0) }
                                                .size(VmTokens.Size.handleTouchBox)
                                                .pointerInput(el.id) {
                                                    detectDragGestures(
                                                        onDragCancel = { resizeLeftPx = 0f },
                                                        onDragEnd = {
                                                            val latest = currentEl
                                                            val dxMm = resizeLeftPx / currentPxPerMmX
                                                            val newW = (latest.widthMm - dxMm).coerceAtLeast(6.0)
                                                            val appliedDx = latest.widthMm - newW
                                                            onUpdateElement(currentActiveSide, latest.copy(xMm = latest.xMm + appliedDx, widthMm = newW), true)
                                                            resizeLeftPx = 0f
                                                        }
                                                    ) { change, dragAmount ->
                                                        change.consume()
                                                        resizeLeftPx += dragAmount.x
                                                    }
                                                }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(width = VmTokens.Size.handlePillW, height = VmTokens.Size.handlePillH)
                                                    .clip(RoundedCornerShape(VmTokens.Radius.pill))
                                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                                    .border(
                                                        width = VmTokens.Stroke.focus,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = RoundedCornerShape(VmTokens.Radius.pill)
                                                    )
                                            )
                                        }

                                        // Bottom-right corner dot handle (proportional box + font scaling)
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .offset { IntOffset(handleOutsetPx, handleOutsetPx) }
                                                .size(VmTokens.Size.handleTouchBox)
                                                .pointerInput(el.id) {
                                                    detectDragGestures(
                                                        onDragCancel = {
                                                            resizeRightPx = 0f
                                                            resizeBottomPx = 0f
                                                        },
                                                        onDragEnd = {
                                                            val latest = currentEl
                                                            val newW = (latest.widthMm + resizeRightPx / currentPxPerMmX).coerceAtLeast(6.0)
                                                            val newH = (latest.heightMm + resizeBottomPx / currentPxPerMmY).coerceAtLeast(4.0)
                                                            val ratioScale = (newW / latest.widthMm).toFloat().coerceIn(0.4f, 4.0f)
                                                            val newPt = (latest.textStyle.fontSizePt * ratioScale).coerceIn(4f, 96f)
                                                            onUpdateElement(
                                                                currentActiveSide,
                                                                latest.copy(
                                                                    widthMm = newW,
                                                                    heightMm = newH,
                                                                    textStyle = latest.textStyle.copy(fontSizePt = newPt)
                                                                ),
                                                                true
                                                            )
                                                            resizeRightPx = 0f
                                                            resizeBottomPx = 0f
                                                        }
                                                    ) { change, dragAmount ->
                                                        change.consume()
                                                        resizeRightPx += dragAmount.x
                                                        resizeBottomPx += dragAmount.y
                                                    }
                                                }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(VmTokens.Size.handleCornerDot)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                                    .border(
                                                        width = VmTokens.Stroke.focus,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = CircleShape
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }


            }

            // Locked warning or Nudge pad for selected element
            if (selectedElement != null) {
                if (selectedElement.locked) {
                    Column(verticalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)) {
                        VmStatusBanner(
                            icon = Icons.Outlined.Lock,
                            message = stringResource(R.string.editor_locked_notice),
                            containerColor = vmWarningContainerColor(),
                            contentColor = vmWarningColor()
                        )
                        VmChip(
                            label = stringResource(R.string.editor_style_unlock),
                            selected = true,
                            leadingIcon = Icons.Outlined.LockOpen,
                            onClick = { onUpdateElement(activeSide, selectedElement.copy(locked = false), true) },
                            dense = true
                        )
                    }
                } else {
                    VmSectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = selectedElement.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            val snap = if (snapGridEnabled) EditorEngine.DEFAULT_GRID_MM else null
                            Row(verticalAlignment = Alignment.CenterVertically) {

                                RepeatableNudgeButton(Icons.Outlined.ArrowBack, stringResource(R.string.editor_align_left)) {
                                    onMoveSelected(activeSide, -1.0, 0.0, snap)
                                }
                                RepeatableNudgeButton(Icons.Outlined.ArrowUpward, stringResource(R.string.editor_align_top)) {
                                    onMoveSelected(activeSide, 0.0, -1.0, snap)
                                }
                                RepeatableNudgeButton(Icons.Outlined.ArrowDownward, stringResource(R.string.editor_align_bottom)) {
                                    onMoveSelected(activeSide, 0.0, 1.0, snap)
                                }
                                RepeatableNudgeButton(Icons.Outlined.ArrowForward, stringResource(R.string.editor_align_right)) {
                                    onMoveSelected(activeSide, 1.0, 0.0, snap)
                                }
                            }
                        }
                        val isSelectedTextEl = selectedElement.type in setOf(
                            ElementType.STATIC_TEXT,
                            ElementType.DYNAMIC_FIELD,
                            ElementType.LABEL_VALUE,
                            ElementType.AUTO_SERIAL,
                            ElementType.ISSUE_DATE
                        )
                        val isHindiUi = LocalConfiguration.current.locales.get(0)?.language == "hi"
                        Spacer(modifier = Modifier.height(VmTokens.Space.xs))

                        // Single Horizontal Scrolling Contextual Tab Strip (Canva/CapCut-style)
                        val toolbarScroll = rememberScrollState()
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(toolbarScroll)
                                    .padding(end = if (toolbarScroll.canScrollForward) VmTokens.Space.xl else VmTokens.Space.xxs),
                                horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                            if (isSelectedTextEl) {
                                VmChip(
                                    label = stringResource(R.string.editor_edit_text),
                                    selected = false,
                                    leadingIcon = Icons.Outlined.Edit,
                                    onClick = { inlineEditElement = selectedElement },
                                    dense = true
                                )
                                Box {
                                    VmChip(
                                        label = stringResource(R.string.editor_tool_font),
                                        selected = showFontMenu,
                                        leadingIcon = Icons.Outlined.TextFields,
                                        onClick = { showFontMenu = true },
                                        dense = true
                                    )
                                    DropdownMenu(
                                        expanded = showFontMenu,
                                        onDismissRequest = { showFontMenu = false }
                                    ) {
                                        VmCardFonts.presets.forEach { preset ->
                                            val isActiveFont = selectedElement.textStyle.fontFamily == preset.key
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (isHindiUi) preset.labelHi else preset.labelEn,
                                                        fontFamily = VmCardFonts.resolveComposeFont(preset.key),
                                                        color = if (isActiveFont) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                },
                                                trailingIcon = if (isActiveFont) {
                                                    { Icon(Icons.Outlined.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                                                } else null,
                                                onClick = {
                                                    showFontMenu = false
                                                    onUpdateElement(
                                                        activeSide,
                                                        selectedElement.copy(textStyle = selectedElement.textStyle.copy(fontFamily = preset.key)),
                                                        true
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                                Box {
                                    VmChip(
                                        label = "${selectedElement.textStyle.fontSizePt.roundToInt()} pt",
                                        selected = showSizeMenu,
                                        leadingIcon = Icons.Outlined.FormatSize,
                                        onClick = { showSizeMenu = true },
                                        dense = true
                                    )
                                    DropdownMenu(
                                        expanded = showSizeMenu,
                                        onDismissRequest = { showSizeMenu = false }
                                    ) {
                                        val curPt = selectedElement.textStyle.fontSizePt
                                        Column(
                                            modifier = Modifier.padding(horizontal = VmTokens.Space.md, vertical = VmTokens.Space.xs),
                                            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
                                            ) {
                                                VmIconButton(Icons.Outlined.Remove, stringResource(R.string.editor_size_dec), {
                                                    val nextPt = (curPt - 1f).coerceIn(5f, 72f)
                                                    onUpdateElement(activeSide, selectedElement.copy(textStyle = selectedElement.textStyle.copy(fontSizePt = nextPt)), true)
                                                })
                                                Text(
                                                    text = "${curPt.roundToInt()} pt",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                VmIconButton(Icons.Outlined.Add, stringResource(R.string.editor_size_inc), {
                                                    val nextPt = (curPt + 1f).coerceIn(5f, 72f)
                                                    val minH = (nextPt * 0.48) + (selectedElement.boxStyle.paddingMm * 2.0) + 1.5
                                                    val nextH = max(selectedElement.heightMm, minH).coerceAtMost(setup.totalHeightMm)
                                                    onUpdateElement(
                                                        activeSide,
                                                        selectedElement.copy(
                                                            heightMm = nextH,
                                                            textStyle = selectedElement.textStyle.copy(fontSizePt = nextPt)
                                                        ),
                                                        true
                                                    )
                                                })
                                            }
                                            VmSlider(
                                                value = curPt.coerceIn(5f, 72f),
                                                onValueChange = { v ->
                                                    val nextPt = v.roundToInt().toFloat()
                                                    val minH = (nextPt * 0.48) + (selectedElement.boxStyle.paddingMm * 2.0) + 1.5
                                                    val nextH = max(selectedElement.heightMm, minH).coerceAtMost(setup.totalHeightMm)
                                                    onUpdateElement(
                                                        activeSide,
                                                        selectedElement.copy(
                                                            heightMm = nextH,
                                                            textStyle = selectedElement.textStyle.copy(fontSizePt = nextPt)
                                                        ),
                                                        false
                                                    )
                                                },
                                                valueRange = 5f..72f
                                            )
                                        }
                                    }
                                }
                                VmChip(
                                    label = stringResource(R.string.editor_tool_style),
                                    selected = activeToolPanel == "style",
                                    leadingIcon = Icons.Outlined.TextFields,
                                    onClick = { activeToolPanel = if (activeToolPanel == "style") null else "style" },
                                    dense = true
                                )
                                VmChip(
                                    label = stringResource(R.string.editor_style_color),
                                    selected = false,
                                    leadingIcon = Icons.Outlined.Palette,
                                    onClick = { styleColorTarget = "text" },
                                    dense = true
                                )
                                VmChip(
                                    label = stringResource(R.string.editor_tool_curve),
                                    selected = activeToolPanel == "curve" || selectedElement.textStyle.curveAngleDeg != 0f,
                                    onClick = { activeToolPanel = if (activeToolPanel == "curve") null else "curve" },
                                    dense = true
                                )
                            }
                            if (selectedElement.type == ElementType.TABLE) {
                                VmChip(
                                    label = stringResource(R.string.editor_table_edit_cells),
                                    selected = false,
                                    leadingIcon = Icons.Outlined.Edit,
                                    onClick = { showTableCellsDialog = true },
                                    dense = true
                                )
                                VmChip(
                                    label = stringResource(R.string.editor_tool_table),
                                    selected = activeToolPanel == "table",
                                    leadingIcon = Icons.Outlined.TableChart,
                                    onClick = { activeToolPanel = if (activeToolPanel == "table") null else "table" },
                                    dense = true
                                )
                            }
                            VmChip(
                                label = stringResource(R.string.editor_tool_fit_box),
                                selected = false,
                                leadingIcon = Icons.Outlined.FitScreen,
                                onClick = {
                                    val fitted = EditorEngine.fitToContent(
                                        selectedElement,
                                        setup.totalWidthMm,
                                        setup.totalHeightMm
                                    )
                                    onUpdateElement(activeSide, fitted, true)
                                },
                                dense = true
                            )
                            VmChip(
                                label = stringResource(R.string.editor_tool_box),
                                selected = activeToolPanel == "box",
                                leadingIcon = Icons.Outlined.BorderStyle,
                                onClick = { activeToolPanel = if (activeToolPanel == "box") null else "box" },
                                dense = true
                            )
                            VmChip(
                                label = "${selectedElement.rotationDeg.roundToInt()}°",
                                selected = activeToolPanel == "rotate" || selectedElement.rotationDeg != 0f,
                                leadingIcon = Icons.Outlined.RotateRight,
                                onClick = { activeToolPanel = if (activeToolPanel == "rotate") null else "rotate" },
                                dense = true
                            )
                            VmChip(
                                label = stringResource(R.string.editor_prop_lock),
                                selected = false,
                                leadingIcon = Icons.Outlined.LockOpen,
                                onClick = {
                                    onUpdateElement(activeSide, selectedElement.copy(locked = true), true)
                                },
                                dense = true
                            )
                            VmChip(
                                label = stringResource(R.string.action_delete),
                                selected = false,
                                leadingIcon = Icons.Outlined.Delete,
                                onClick = { onDeleteElement(activeSide, selectedElement.id) },
                                dense = true
                            )
                            }
                            if (toolbarScroll.canScrollForward) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f))
                                        .padding(start = VmTokens.Space.xxs),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(VmTokens.Size.iconMd)
                                    )
                                }
                            }
                        }

                        // Single sleek contextual sub-panel
                        when (activeToolPanel) {
                            "style" -> if (isSelectedTextEl) {
                                val ts = selectedElement.textStyle
                                Spacer(modifier = Modifier.height(VmTokens.Space.sm))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.xs, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Styled B / I / U (icon-only, ZERO duplicates!)
                                    Surface(
                                        shape = RoundedCornerShape(VmTokens.Radius.sm),
                                        color = if (ts.bold) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(textStyle = ts.copy(bold = !ts.bold)), true) }
                                    ) {
                                        Box(
                                            modifier = Modifier.size(VmTokens.Size.denseChip),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "B",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (ts.bold) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(VmTokens.Radius.sm),
                                        color = if (ts.italic) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(textStyle = ts.copy(italic = !ts.italic)), true) }
                                    ) {
                                        Box(
                                            modifier = Modifier.size(VmTokens.Size.denseChip),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "I",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontStyle = FontStyle.Italic,
                                                fontFamily = FontFamily.Serif,
                                                color = if (ts.italic) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(VmTokens.Radius.sm),
                                        color = if (ts.underline) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(textStyle = ts.copy(underline = !ts.underline)), true) }
                                    ) {
                                        Box(
                                            modifier = Modifier.size(VmTokens.Size.denseChip),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "U",
                                                style = MaterialTheme.typography.titleSmall,
                                                textDecoration = TextDecoration.Underline,
                                                color = if (ts.underline) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(VmTokens.Space.xs))

                                    // Alignment icons ONLY (Left / Center / Right / Justify — zero words!)
                                    listOf(
                                        Triple(HorizontalAlign.START, Icons.Outlined.FormatAlignLeft, R.string.editor_align_h_left),
                                        Triple(HorizontalAlign.CENTER, Icons.Outlined.FormatAlignCenter, R.string.editor_align_h_center),
                                        Triple(HorizontalAlign.END, Icons.Outlined.FormatAlignRight, R.string.editor_align_h_right),
                                        Triple(HorizontalAlign.JUSTIFY, Icons.Outlined.FormatAlignJustify, R.string.editor_align_h_justify)
                                    ).forEach { (alignOpt, iconVec, descRes) ->
                                        val sel = ts.horizontalAlign == alignOpt
                                        Surface(
                                            shape = RoundedCornerShape(VmTokens.Radius.sm),
                                            color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            onClick = { onUpdateElement(activeSide, selectedElement.copy(textStyle = ts.copy(horizontalAlign = alignOpt)), true) }
                                        ) {
                                            Box(
                                                modifier = Modifier.size(VmTokens.Size.denseChip),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = iconVec,
                                                    contentDescription = stringResource(descRes),
                                                    tint = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(VmTokens.Size.iconSm)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            "table" -> if (selectedElement.type == ElementType.TABLE) {
                                val tbl = TableEngine.ensureTable(selectedElement.tableConfig)
                                Spacer(modifier = Modifier.height(VmTokens.Space.sm))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                                    verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                                ) {
                                    VmChip(
                                        label = stringResource(R.string.editor_table_add_row),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.addRow(tbl)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_del_row),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.removeRow(tbl)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_add_col),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.addCol(tbl)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_del_col),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.removeCol(tbl)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_header),
                                        selected = tbl.headerRow,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.toggleHeaderRow(tbl)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(if (tbl.borderEnabled) R.string.editor_style_border else R.string.editor_style_no_border),
                                        selected = tbl.borderEnabled,
                                        leadingIcon = Icons.Outlined.BorderStyle,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.toggleBorder(tbl)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_style_color),
                                        selected = false,
                                        leadingIcon = Icons.Outlined.Palette,
                                        onClick = { styleColorTarget = "table_border" },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_fit_width),
                                        selected = false,
                                        leadingIcon = Icons.Outlined.SwapHoriz,
                                        onClick = {
                                            val fitted = TableEngine.fitToWidth(selectedElement, project?.setup?.widthMm ?: selectedElement.widthMm)
                                            onUpdateElement(activeSide, fitted, true)
                                        },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_edit_cells),
                                        selected = false,
                                        leadingIcon = Icons.Outlined.Edit,
                                        onClick = { showTableCellsDialog = true },
                                        dense = true
                                    )
                                }
                                Spacer(modifier = Modifier.height(VmTokens.Space.xs))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                                    verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                                ) {
                                    VmChip(
                                        label = "R${tbl.selectedRow + 1}·C${tbl.selectedCol + 1}",
                                        selected = true,
                                        onClick = {
                                            val nextC = (tbl.selectedCol + 1) % tbl.cols
                                            val nextR = if (nextC == 0) (tbl.selectedRow + 1) % tbl.rows else tbl.selectedRow
                                            onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.selectCell(tbl, nextR, nextC)), true)
                                        },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_merge_right),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.mergeRight(tbl)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_merge_down),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.mergeDown(tbl)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_split),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.splitSelected(tbl)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_row_h_dec),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.adjustRowWeight(tbl, -0.25f)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_row_h_inc),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.adjustRowWeight(tbl, 0.25f)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_col_w_dec),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.adjustColWeight(tbl, -0.25f)), true) },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(R.string.editor_table_col_w_inc),
                                        selected = false,
                                        onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.adjustColWeight(tbl, 0.25f)), true) },
                                        dense = true
                                    )
                                }
                                Spacer(modifier = Modifier.height(VmTokens.Space.xs))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.xs),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(
                                        Triple(HorizontalAlign.START, Icons.Outlined.FormatAlignLeft, R.string.editor_align_h_left),
                                        Triple(HorizontalAlign.CENTER, Icons.Outlined.FormatAlignCenter, R.string.editor_align_h_center),
                                        Triple(HorizontalAlign.END, Icons.Outlined.FormatAlignRight, R.string.editor_align_h_right)
                                    ).forEach { (alignOpt, iconVec, descRes) ->
                                        val sel = tbl.cellAlign == alignOpt
                                        Surface(
                                            shape = RoundedCornerShape(VmTokens.Radius.sm),
                                            color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            onClick = { onUpdateElement(activeSide, selectedElement.copy(tableConfig = TableEngine.setCellAlign(tbl, alignOpt)), true) }
                                        ) {
                                            Box(
                                                modifier = Modifier.size(VmTokens.Size.denseChip),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = iconVec,
                                                    contentDescription = stringResource(descRes),
                                                    tint = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(VmTokens.Size.iconSm)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            "box" -> {
                                Spacer(modifier = Modifier.height(VmTokens.Space.sm))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                                    verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                                ) {
                                    VmChip(
                                        label = stringResource(if (selectedElement.boxStyle.fillEnabled) R.string.editor_style_fill else R.string.editor_style_no_fill),
                                        selected = selectedElement.boxStyle.fillEnabled,
                                        leadingIcon = Icons.Outlined.FormatColorFill,
                                        onClick = {
                                            onUpdateElement(activeSide, selectedElement.copy(boxStyle = selectedElement.boxStyle.copy(fillEnabled = !selectedElement.boxStyle.fillEnabled)), true)
                                        },
                                        dense = true
                                    )
                                    VmChip(
                                        label = stringResource(if (selectedElement.boxStyle.borderEnabled) R.string.editor_style_border else R.string.editor_style_no_border),
                                        selected = selectedElement.boxStyle.borderEnabled,
                                        leadingIcon = Icons.Outlined.BorderStyle,
                                        onClick = {
                                            onUpdateElement(activeSide, selectedElement.copy(boxStyle = selectedElement.boxStyle.copy(borderEnabled = !selectedElement.boxStyle.borderEnabled)), true)
                                        },
                                        dense = true
                                    )
                                    val curR = selectedElement.boxStyle.radiusMm
                                    VmChip(
                                        label = stringResource(R.string.editor_style_radius, curR.roundToInt()),
                                        selected = curR > 0.0,
                                        leadingIcon = Icons.Outlined.RoundedCorner,
                                        onClick = {
                                            val nextR = when {
                                                curR < 1.0 -> 2.0
                                                curR < 4.0 -> 5.0
                                                else -> 0.0
                                            }
                                            onUpdateElement(activeSide, selectedElement.copy(boxStyle = selectedElement.boxStyle.copy(radiusMm = nextR)), true)
                                        },
                                        dense = true
                                    )
                                    if (selectedElement.boxStyle.fillEnabled) {
                                        VmChip(
                                            label = stringResource(R.string.editor_style_target_fill),
                                            selected = false,
                                            leadingIcon = Icons.Outlined.Palette,
                                            onClick = { styleColorTarget = "fill" },
                                            dense = true
                                        )
                                    }
                                    if (selectedElement.boxStyle.borderEnabled) {
                                        VmChip(
                                            label = stringResource(R.string.editor_style_target_border),
                                            selected = false,
                                            leadingIcon = Icons.Outlined.Palette,
                                            onClick = { styleColorTarget = "border" },
                                            dense = true
                                        )
                                    }
                                }
                                if (selectedElement.boxStyle.borderEnabled) {
                                    Spacer(modifier = Modifier.height(VmTokens.Space.xs))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                                        verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                                    ) {
                                        listOf(
                                            "solid" to R.string.editor_border_solid,
                                            "dashed" to R.string.editor_border_dashed,
                                            "dotted" to R.string.editor_border_dotted
                                        ).forEach { (stKey, stRes) ->
                                            VmChip(
                                                label = stringResource(stRes),
                                                selected = selectedElement.boxStyle.borderStyle == stKey,
                                                onClick = {
                                                    onUpdateElement(activeSide, selectedElement.copy(boxStyle = selectedElement.boxStyle.copy(borderStyle = stKey)), true)
                                                },
                                                dense = true
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(VmTokens.Space.xs))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.editor_border_width_label, selectedElement.boxStyle.borderWidthMm.toFloat()),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        VmSlider(
                                            value = selectedElement.boxStyle.borderWidthMm.toFloat().coerceIn(0.2f, 2.5f),
                                            onValueChange = { w ->
                                                onUpdateElement(activeSide, selectedElement.copy(boxStyle = selectedElement.boxStyle.copy(borderWidthMm = w.toDouble())), false)
                                            },
                                            valueRange = 0.2f..2.5f,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            "rotate" -> {
                                val deg = selectedElement.rotationDeg
                                Spacer(modifier = Modifier.height(VmTokens.Space.sm))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                                    verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                                ) {
                                    listOf(-15f to "-15°", 15f to "+15°", 90f to "+90°").forEach { (delta, lbl) ->
                                        VmChip(
                                            label = lbl,
                                            selected = false,
                                            onClick = {
                                                var next = (deg + delta) % 360f
                                                if (next > 180f) next -= 360f
                                                if (next < -180f) next += 360f
                                                onUpdateElement(activeSide, selectedElement.copy(rotationDeg = next), true)
                                            },
                                            dense = true
                                        )
                                    }
                                    VmChip(
                                        label = stringResource(R.string.editor_rotate_reset),
                                        selected = deg == 0f,
                                        onClick = {
                                            onUpdateElement(activeSide, selectedElement.copy(rotationDeg = 0f), true)
                                        },
                                        dense = true
                                    )
                                }
                                VmSlider(
                                    value = deg.coerceIn(-180f, 180f),
                                    onValueChange = { v ->
                                        onUpdateElement(activeSide, selectedElement.copy(rotationDeg = v.roundToInt().toFloat()), false)
                                    },
                                    valueRange = -180f..180f
                                )
                            }
                            "curve" -> if (isSelectedTextEl) {
                                val curveDeg = selectedElement.textStyle.curveAngleDeg
                                Spacer(modifier = Modifier.height(VmTokens.Space.sm))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                                    verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                                ) {
                                    listOf(-90f to "-90°", 0f to "0°", 90f to "+90°", 180f to "+180°").forEach { (ang, lbl) ->
                                        VmChip(
                                            label = lbl,
                                            selected = kotlin.math.abs(curveDeg - ang) < 1f,
                                            onClick = {
                                                onUpdateElement(
                                                    activeSide,
                                                    selectedElement.copy(textStyle = selectedElement.textStyle.copy(curveAngleDeg = ang)),
                                                    true
                                                )
                                            },
                                            dense = true
                                        )
                                    }
                                }
                                VmSlider(
                                    value = curveDeg.coerceIn(-180f, 180f),
                                    onValueChange = { v ->
                                        onUpdateElement(
                                            activeSide,
                                            selectedElement.copy(textStyle = selectedElement.textStyle.copy(curveAngleDeg = v.roundToInt().toFloat())),
                                            false
                                        )
                                    },
                                    valueRange = -180f..180f
                                )
                            }
                        }
                    }
                }
            }

            // Template Export / Import row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
            ) {
                VmSecondaryButton(
                    text = stringResource(R.string.template_export),
                    leadingIcon = Icons.Outlined.FileDownload,
                    onClick = { exportLauncher.launch("${project.name.replace(" ", "_")}.vmcard") },
                    modifier = Modifier.weight(1f)
                )
                VmSecondaryButton(
                    text = stringResource(R.string.template_import),
                    leadingIcon = Icons.Outlined.FileUpload,
                    onClick = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*")) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Smart Auto-Layout row (Excel -> Layout & SVG/HTML Blueprint)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
            ) {
                VmSecondaryButton(
                    text = stringResource(R.string.editor_auto_layout_excel),
                    leadingIcon = Icons.Outlined.AutoFixHigh,
                    onClick = { autoLayoutLauncher.launch(arrayOf("text/csv", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "*/*")) },
                    modifier = Modifier.weight(1f)
                )
                VmSecondaryButton(
                    text = stringResource(R.string.editor_import_blueprint),
                    leadingIcon = Icons.Outlined.ViewQuilt,
                    onClick = { blueprintLauncher.launch(arrayOf("image/svg+xml", "text/html", "*/*")) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(VmTokens.Space.md))
        }
    }

    val colorTargetKey = styleColorTarget
    val colorEl = project?.elementsFor(activeSide)?.firstOrNull { it.id == selectedElementId }
    if (colorTargetKey != null && colorEl != null) {
        val currentHex = when (colorTargetKey) {
            "fill" -> colorEl.boxStyle.fillColorHex
            "border" -> colorEl.boxStyle.borderColorHex
            "table_border" -> TableEngine.ensureTable(colorEl.tableConfig).borderColorHex
            else -> colorEl.textStyle.colorHex
        }
        val (colorTitleRes, colorSubRes) = when (colorTargetKey) {
            "fill" -> R.string.editor_fill_color_title to R.string.editor_fill_color_sub
            "border" -> R.string.editor_border_color_title to R.string.editor_border_color_sub
            "table_border" -> R.string.editor_table_border_color_title to R.string.editor_table_border_color_sub
            else -> R.string.editor_text_color_title to R.string.editor_text_color_sub
        }
        BgColorPickerSheet(
            currentHex = currentHex,
            titleRes = colorTitleRes,
            subtitleRes = colorSubRes,
            onLiveChange = { liveHex ->
                val liveUpdated = when (colorTargetKey) {
                    "fill" -> colorEl.copy(boxStyle = colorEl.boxStyle.copy(fillEnabled = true, fillColorHex = liveHex))
                    "border" -> colorEl.copy(boxStyle = colorEl.boxStyle.copy(borderEnabled = true, borderColorHex = liveHex))
                    "table_border" -> colorEl.copy(tableConfig = TableEngine.setBorderColor(colorEl.tableConfig, liveHex))
                    else -> colorEl.copy(textStyle = colorEl.textStyle.copy(colorHex = liveHex))
                }
                onUpdateElement(activeSide, liveUpdated, false)
            },
            onDismiss = { styleColorTarget = null },
            onApply = { hex ->
                styleColorTarget = null
                val updated = when (colorTargetKey) {
                    "fill" -> colorEl.copy(boxStyle = colorEl.boxStyle.copy(fillEnabled = true, fillColorHex = hex))
                    "border" -> colorEl.copy(boxStyle = colorEl.boxStyle.copy(borderEnabled = true, borderColorHex = hex))
                    "table_border" -> colorEl.copy(tableConfig = TableEngine.setBorderColor(colorEl.tableConfig, hex))
                    else -> colorEl.copy(textStyle = colorEl.textStyle.copy(colorHex = hex))
                }
                onUpdateElement(activeSide, updated, true)
            }
        )
    }

    val inlineTarget = inlineEditElement
    if (inlineTarget != null) {
        EditorInlineTextSheet(
            element = inlineTarget,
            onDismiss = { inlineEditElement = null },
            onSave = { updatedText ->
                inlineEditElement = null
                onUpdateElement(activeSide, inlineTarget.copy(text = updatedText), true)
            }
        )
    }

    if (showTableCellsDialog && colorEl != null && colorEl.type == ElementType.TABLE) {
        VmTableCellsDialog(
            initialTable = TableEngine.ensureTable(colorEl.tableConfig),
            onSave = { updatedTbl ->
                showTableCellsDialog = false
                onUpdateElement(activeSide, colorEl.copy(tableConfig = updatedTbl), true)
            },
            onDismiss = { showTableCellsDialog = false }
        )
    }

    if (showBgColorSheet && project != null && bgConfig != null) {
        BgColorPickerSheet(
            currentHex = bgConfig.solidColorHex,
            onLiveChange = { liveHex ->
                onUpdateBackgroundColor(activeSide, liveHex)
            },
            onDismiss = { showBgColorSheet = false },
            onApply = { hex ->
                showBgColorSheet = false
                onUpdateBackgroundColor(activeSide, hex)
            }
        )
    }

    if (showAddSheet && project != null) {
        AddElementSheet(
            onDismiss = { showAddSheet = false },
            onAdd = { type, label ->
                showAddSheet = false
                onAddElement(activeSide, type, label)
            }
        )
    }

    if (showLayersSheet && project != null) {
        val sideElements = project.elementsFor(activeSide)
        val copySuffix = stringResource(R.string.home_copy_suffix)
        val groupPrefix = stringResource(R.string.editor_layer_group_prefix)
        LayersSheet(
            elements = sideElements,
            selectedElementId = selectedElementId,
            onDismiss = { showLayersSheet = false },
            onSelect = { onSelectElement(it) },
            onToggleVisible = { el -> onUpdateElement(activeSide, el.copy(visible = !el.visible), true) },
            onToggleLock = { el -> onUpdateElement(activeSide, el.copy(locked = !el.locked), true) },
            onToFront = { onLayerToFront(activeSide, it) },
            onToBack = { onLayerToBack(activeSide, it) },
            onReorder = { topDownIds -> onReorderLayers(activeSide, topDownIds) },
            onGroupWithAbove = { id -> onGroupLayerWithAbove(activeSide, id, groupPrefix) },
            onUngroup = { id -> onUngroupLayer(activeSide, id) },
            onRenameGroup = { gId, newName -> onRenameLayerGroup(activeSide, gId, newName) },
            onDuplicate = { onDuplicateElement(activeSide, it, copySuffix) },
            onDelete = { onDeleteElement(activeSide, it) },
            onOpenProps = {
                onSelectElement(it)
                showLayersSheet = false
                showPropsSheet = true
            }
        )
    }

    val propTarget = project?.elementsFor(activeSide)?.firstOrNull { it.id == selectedElementId }
    if (showPropsSheet && project != null && propTarget != null) {
        ElementPropertiesSheet(
            element = propTarget,
            onDismiss = { showPropsSheet = false },
            onSave = { updated ->
                showPropsSheet = false
                onUpdateElement(activeSide, updated, true)
            },
            onAlign = { edge -> onAlignElement(activeSide, propTarget.id, edge) }
        )
    }
}

@Composable
private fun ElementPreviewBody(
    element: CardElement,
    isSelected: Boolean
) {
    val cs = MaterialTheme.colorScheme
    val fillCol = if (element.boxStyle.fillEnabled) {
        parseVmHexColor(element.boxStyle.fillColorHex, cs.surfaceContainerHigh).copy(alpha = element.boxStyle.opacity)
    } else {
        cs.surface.copy(alpha = 0f)
    }
    val textCol = parseVmHexColor(element.textStyle.colorHex, cs.onSurface)
    val shape = when (element.type) {
        ElementType.PHOTO -> when (element.photoShape) {
            PhotoShape.CIRCLE -> CircleShape
            PhotoShape.ROUNDED -> RoundedCornerShape(VmTokens.Radius.sm)
            PhotoShape.RECTANGLE -> RoundedCornerShape(VmTokens.Space.xxs - VmTokens.Space.xxs)
        }
        else -> when {
            element.boxStyle.radiusMm >= 4.0 -> RoundedCornerShape(VmTokens.Radius.lg)
            element.boxStyle.radiusMm >= 1.5 -> RoundedCornerShape(VmTokens.Radius.sm)
            else -> RoundedCornerShape(VmTokens.Space.xxs - VmTokens.Space.xxs)
        }
    }
    val outlineColor = if (isSelected) cs.primary else cs.outlineVariant

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(fillCol)
            .then(
                if (isSelected) Modifier.background(cs.primary.copy(alpha = 0.08f)) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        when (element.type) {
            ElementType.STATIC_TEXT,
            ElementType.DYNAMIC_FIELD,
            ElementType.LABEL_VALUE,
            ElementType.AUTO_SERIAL,
            ElementType.ISSUE_DATE -> {
                val content = if (element.type == ElementType.LABEL_VALUE) {
                    "${element.labelPrefix}${element.text}"
                } else {
                    element.text
                }
                val hAlign = when (element.textStyle.horizontalAlign) {
                    HorizontalAlign.START -> TextAlign.Start
                    HorizontalAlign.CENTER -> TextAlign.Center
                    HorizontalAlign.END -> TextAlign.End
                    HorizontalAlign.JUSTIFY -> TextAlign.Justify
                }
                val curveDeg = element.textStyle.curveAngleDeg
                if (abs(curveDeg) > 1f) {
                    val argb = textCol.toArgb()
                    val fontPxBase = (element.textStyle.fontSizePt * 1.25f).coerceAtLeast(8f)
                    val alignPaint = when (element.textStyle.horizontalAlign) {
                        HorizontalAlign.START, HorizontalAlign.JUSTIFY -> android.graphics.Paint.Align.LEFT
                        HorizontalAlign.CENTER -> android.graphics.Paint.Align.CENTER
                        HorizontalAlign.END -> android.graphics.Paint.Align.RIGHT
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawIntoCanvas { c ->
                            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                                color = argb
                                textSize = fontPxBase * density * 0.5f
                                textAlign = alignPaint
                                isUnderlineText = element.textStyle.underline
                                typeface = VmCardFonts.resolveAndroidTypeface(
                                    element.textStyle.fontFamily,
                                    element.textStyle.bold,
                                    element.textStyle.italic
                                )
                            }
                            val path = android.graphics.Path()
                            val padX = size.width * 0.04f
                            val midY = size.height * 0.55f
                            val ctrlOffset = (curveDeg / 180f) * size.height * 1.35f
                            path.moveTo(padX, midY)
                            path.quadTo(size.width / 2f, midY + ctrlOffset, size.width - padX, midY)
                            c.nativeCanvas.drawTextOnPath(content, path, 0f, 0f, paint)
                        }
                    }
                } else {
                    Text(
                        text = content,
                        color = textCol,
                        fontFamily = VmCardFonts.resolveComposeFont(element.textStyle.fontFamily),
                        fontSize = (element.textStyle.fontSizePt * 1.0f).sp,
                        fontWeight = if (element.textStyle.bold) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (element.textStyle.italic) FontStyle.Italic else FontStyle.Normal,
                        textDecoration = if (element.textStyle.underline) TextDecoration.Underline else TextDecoration.None,
                        textAlign = hAlign,
                        maxLines = element.textStyle.maxLines,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = VmTokens.Space.xxs)
                    )
                }
            }
            ElementType.TABLE -> {
                val tbl = TableEngine.ensureTable(element.tableConfig)
                val borderCol = parseVmHexColor(tbl.borderColorHex, cs.outline)
                val headerBg = parseVmHexColor(tbl.headerBgHex, cs.surfaceContainerHighest)
                val cellAlignCompose = when (tbl.cellAlign) {
                    HorizontalAlign.START, HorizontalAlign.JUSTIFY -> TextAlign.Start
                    HorizontalAlign.CENTER -> TextAlign.Center
                    HorizontalAlign.END -> TextAlign.End
                }
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val totalW = tbl.colWeights.sum().coerceAtLeast(0.1f)
                    val totalH = tbl.rowWeights.sum().coerceAtLeast(0.1f)
                    var yAcc = 0f
                    for (r in 0 until tbl.rows) {
                        val rowFrac = tbl.rowWeights[r] / totalH
                        val yDp = maxHeight * yAcc
                        val isHdr = r == 0 && tbl.headerRow
                        var xAcc = 0f
                        for (c in 0 until tbl.cols) {
                            val colFrac = tbl.colWeights[c] / totalW
                            val xDp = maxWidth * xAcc
                            if (!TableEngine.isCoveredBySpan(tbl, r, c)) {
                                val sp = TableEngine.spanFor(tbl, r, c)
                                val spanWFrac = (c until (c + sp.colSpan).coerceAtMost(tbl.cols))
                                    .sumOf { (tbl.colWeights[it] / totalW).toDouble() }.toFloat()
                                val spanHFrac = (r until (r + sp.rowSpan).coerceAtMost(tbl.rows))
                                    .sumOf { (tbl.rowWeights[it] / totalH).toDouble() }.toFloat()
                                val isActiveCell = isSelected && r == tbl.selectedRow && c == tbl.selectedCol
                                val cellTxt = tbl.cells.getOrNull(r)?.getOrNull(c).orEmpty()
                                Box(
                                    modifier = Modifier
                                        .offset(x = xDp, y = yDp)
                                        .size(width = maxWidth * spanWFrac, height = maxHeight * spanHFrac)
                                        .then(
                                            when {
                                                isActiveCell -> Modifier.background(cs.primary.copy(alpha = VmTokens.Alpha.iconBadge))
                                                isHdr -> Modifier.background(headerBg)
                                                else -> Modifier
                                            }
                                        )
                                        .then(
                                            if (isActiveCell) {
                                                Modifier.border(VmTokens.Stroke.focus, cs.primary)
                                            } else if (tbl.borderEnabled) {
                                                Modifier.border(VmTokens.Stroke.hairline, borderCol)
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .padding(horizontal = VmTokens.Space.xxs),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cellTxt,
                                        color = textCol,
                                        fontSize = (element.textStyle.fontSizePt * 0.72f).coerceAtLeast(5f).sp,
                                        fontWeight = if (isHdr || element.textStyle.bold) FontWeight.Bold else FontWeight.Normal,
                                        textAlign = cellAlignCompose,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            xAcc += colFrac
                        }
                        yAcc += rowFrac
                    }
                }
            }
            ElementType.QR_CODE -> {
                Icon(
                    imageVector = Icons.Outlined.QrCode2,
                    contentDescription = element.name,
                    tint = textCol,
                    modifier = Modifier.fillMaxSize().padding(VmTokens.Space.xxs)
                )
            }
            ElementType.BARCODE_128 -> {
                Text(
                    text = "||| || ||| | |||",
                    color = textCol,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
            }
            else -> {
                Text(
                    text = element.name,
                    color = cs.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (isSelected || element.boxStyle.borderEnabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val crPx = when {
                    element.boxStyle.radiusMm >= 4.0 -> VmTokens.Radius.lg.toPx()
                    element.boxStyle.radiusMm >= 1.5 -> VmTokens.Radius.sm.toPx()
                    else -> 0f
                }
                if (crPx > 0f) {
                    drawRoundRect(
                        color = outlineColor,
                        cornerRadius = CornerRadius(crPx, crPx),
                        style = Stroke(width = if (isSelected) 3f else 1.5f)
                    )
                } else {
                    drawRect(
                        color = outlineColor,
                        style = Stroke(width = if (isSelected) 3f else 1.5f)
                    )
                }
            }
        }

        if (element.locked) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = cs.primary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(VmTokens.Size.iconSm - VmTokens.Space.xxs)
            )
        }
    }
}

@Composable
private fun RepeatableNudgeButton(
    icon: ImageVector,
    contentDescription: String,
    onStep: () -> Unit
) {
    val currentOnStep by rememberUpdatedState(onStep)
    val scope = rememberCoroutineScope()
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        modifier = Modifier
            .size(VmTokens.Size.iconBtn)
            .clip(RoundedCornerShape(VmTokens.Radius.pill))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        currentOnStep()
                        val repeatJob = scope.launch {
                            delay(280L)
                            while (true) {
                                currentOnStep()
                                delay(65L)
                            }
                        }
                        try {
                            tryAwaitRelease()
                        } finally {
                            repeatJob.cancel()
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(VmTokens.Size.iconMd)
        )
    }
}
