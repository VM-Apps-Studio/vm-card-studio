package com.vmapps.cardstudio.features.setup

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.vmapps.cardstudio.R
import com.vmapps.cardstudio.core.data.BackgroundConfig
import com.vmapps.cardstudio.core.data.BackgroundFitMode
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.DocumentSetup
import com.vmapps.cardstudio.core.data.Orientation
import com.vmapps.cardstudio.core.data.PageSide
import com.vmapps.cardstudio.core.data.PageSizePreset
import com.vmapps.cardstudio.core.data.SaveStatus
import com.vmapps.cardstudio.core.design.VmChip
import com.vmapps.cardstudio.core.design.VmEditorSaveBar
import com.vmapps.cardstudio.core.design.VmEmptyState
import com.vmapps.cardstudio.core.design.VmScreenScaffold
import com.vmapps.cardstudio.core.design.VmSecondaryButton
import com.vmapps.cardstudio.core.design.VmSectionCard
import com.vmapps.cardstudio.core.design.VmSectionTitle
import com.vmapps.cardstudio.core.design.VmSegmentedControl
import com.vmapps.cardstudio.core.design.VmSlider
import com.vmapps.cardstudio.core.design.VmStatusBanner
import com.vmapps.cardstudio.core.design.VmSurfacePill
import com.vmapps.cardstudio.core.design.VmSwitchRow
import com.vmapps.cardstudio.core.design.VmTextField
import com.vmapps.cardstudio.core.design.VmTokens
import com.vmapps.cardstudio.core.design.VmValidators
import com.vmapps.cardstudio.core.design.vmWarningColor
import com.vmapps.cardstudio.core.design.parseVmHexColor
import com.vmapps.cardstudio.core.design.vmWarningContainerColor
import com.vmapps.cardstudio.features.editor.BgColorPickerSheet
import com.vmapps.cardstudio.core.engine.BackgroundAnalyzer
import com.vmapps.cardstudio.core.engine.DocumentPresets
import com.vmapps.cardstudio.core.engine.UnitConverter
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DocumentSetupScreen(
    project: CardProject?,
    existingProjectNames: Set<String>,
    saveStatus: SaveStatus,
    importError: String?,
    onClearImportError: () -> Unit,
    onSaveProject: (CardProject) -> Unit,
    onSaved: () -> Unit,
    onImportBackground: (String, PageSide, Uri, BackgroundConfig) -> Unit,
    onCreateFirstProject: () -> Unit,
    onBack: () -> Unit
) {
    if (project == null) {
        VmScreenScaffold(title = stringResource(R.string.setup_title)) { padding ->
            VmEmptyState(
                icon = Icons.Outlined.Straighten,
                title = stringResource(R.string.canvas_no_project_title),
                subtitle = stringResource(R.string.canvas_no_project_sub),
                actionLabel = stringResource(R.string.action_new_project),
                onAction = onCreateFirstProject,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
        return
    }

    var name by remember(project.id) { mutableStateOf(project.name) }
    var preset by remember(project.id) { mutableStateOf(project.setup.preset) }
    var orientation by remember(project.id) { mutableStateOf(project.setup.orientation) }
    var widthText by remember(project.id) { mutableStateOf(UnitConverter.formatMm(project.setup.widthMm)) }
    var heightText by remember(project.id) { mutableStateOf(UnitConverter.formatMm(project.setup.heightMm)) }
    var bleedText by remember(project.id) { mutableStateOf(UnitConverter.formatMm(project.setup.bleedMm)) }
    var safeMarginText by remember(project.id) { mutableStateOf(UnitConverter.formatMm(project.setup.safeMarginMm)) }
    var doubleSided by remember(project.id) { mutableStateOf(project.setup.doubleSided) }
    var bgSide by remember(project.id) { mutableStateOf(PageSide.FRONT) }
    var frontBg by remember(project.id, project.frontBackground) { mutableStateOf(project.frontBackground) }
    var backBg by remember(project.id, project.backBackground) { mutableStateOf(project.backBackground) }
    var showBgColorSheet by remember { mutableStateOf(false) }

    LaunchedEffect(doubleSided) {
        if (!doubleSided) bgSide = PageSide.FRONT
    }

    val widthVal = widthText.toDoubleOrNull() ?: 0.0
    val heightVal = heightText.toDoubleOrNull() ?: 0.0
    val bleedVal = bleedText.toDoubleOrNull() ?: 0.0
    val safeVal = safeMarginText.toDoubleOrNull() ?: 0.0

    val trimmedName = name.trim()
    val nameValid = trimmedName.isNotEmpty()
    val nameDuplicate = nameValid &&
        !trimmedName.equals(project.name.trim(), ignoreCase = true) &&
        existingProjectNames.any { it.equals(trimmedName, ignoreCase = true) }
    val dimsValid = VmValidators.isValidDimensionMm(widthText) && VmValidators.isValidDimensionMm(heightText)
    val maxSafe = if (dimsValid) minOf(widthVal, heightVal) / 2.2 else 50.0
    val marginsValid = VmValidators.isValidMarginMm(bleedText, 20.0) &&
        VmValidators.isValidMarginMm(safeMarginText, minOf(50.0, maxSafe))
    val formValid = nameValid && !nameDuplicate && dimsValid && marginsValid

    val currentSetup = DocumentSetup(
        preset = preset,
        orientation = orientation,
        widthMm = if (dimsValid) widthVal else project.setup.widthMm,
        heightMm = if (dimsValid) heightVal else project.setup.heightMm,
        bleedMm = if (marginsValid) bleedVal else 0.0,
        safeMarginMm = if (marginsValid) safeVal else 0.0,
        doubleSided = doubleSided
    )

    val activeBg = if (bgSide == PageSide.FRONT) frontBg else backBg
    val setActiveBg: (BackgroundConfig) -> Unit = { updated ->
        val lockedConfig = updated.copy(locked = true)
        if (bgSide == PageSide.FRONT) frontBg = lockedConfig else backBg = lockedConfig
    }

    // Optional Android SAF (OpenDocument) — works with VM File Explorer or any file picker.
    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onClearImportError()
            onImportBackground(project.id, bgSide, uri, activeBg)
        }
    }

    val statusText = when (saveStatus) {
        SaveStatus.SAVING -> stringResource(R.string.status_saving)
        SaveStatus.SAVED -> stringResource(R.string.status_saved)
        SaveStatus.ERROR -> stringResource(R.string.status_error)
        SaveStatus.UNSAVED -> stringResource(R.string.status_unsaved)
        SaveStatus.IDLE -> null
    }

    VmScreenScaffold(
        title = stringResource(R.string.setup_title),
        subtitle = project.name,
        bottomBar = {
            VmEditorSaveBar(
                saveText = stringResource(R.string.action_save),
                cancelText = stringResource(R.string.action_cancel),
                saveEnabled = formValid,
                statusText = if (saveStatus == SaveStatus.ERROR) statusText else null,
                statusIsError = saveStatus == SaveStatus.ERROR,
                onCancel = onBack,
                onSave = {
                    if (formValid) {
                        onSaveProject(
                            project.copy(
                                name = trimmedName,
                                setup = currentSetup,
                                frontBackground = frontBg.copy(locked = true),
                                backBackground = backBg.copy(locked = true)
                            )
                        )
                        onSaved()
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = VmTokens.Space.lg, vertical = VmTokens.Space.xs),
            verticalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
        ) {
            VmSectionTitle(title = stringResource(R.string.setup_section_project))
            VmSectionCard {
                VmTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = stringResource(R.string.setup_project_name),
                    isError = !nameValid || nameDuplicate,
                    supportingText = when {
                        !nameValid -> stringResource(R.string.setup_validation_name)
                        nameDuplicate -> stringResource(R.string.project_name_duplicate)
                        else -> null
                    }
                )

                Text(
                    text = stringResource(R.string.setup_preset_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                    verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                ) {
                    val presetItems = listOf(
                        PageSizePreset.CR80 to stringResource(R.string.setup_preset_cr80),
                        PageSizePreset.A4 to stringResource(R.string.setup_preset_a4),
                        PageSizePreset.A5 to stringResource(R.string.setup_preset_a5),
                        PageSizePreset.CUSTOM to stringResource(R.string.setup_preset_custom)
                    )
                    presetItems.forEach { (item, label) ->
                        VmChip(
                            label = label,
                            selected = preset == item,
                            onClick = {
                                preset = item
                                if (item != PageSizePreset.CUSTOM) {
                                    val dim = DocumentPresets.dimensionsFor(item, orientation)
                                    widthText = UnitConverter.formatMm(dim.widthMm)
                                    heightText = UnitConverter.formatMm(dim.heightMm)
                                }
                            }
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.setup_orientation_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val landLabel = stringResource(R.string.setup_landscape)
                val portLabel = stringResource(R.string.setup_portrait)
                VmSegmentedControl(
                    options = listOf(Orientation.LANDSCAPE, Orientation.PORTRAIT),
                    selectedOption = orientation,
                    onOptionSelected = { newOrient ->
                        if (newOrient != orientation) {
                            orientation = newOrient
                            val w = widthText.toDoubleOrNull()
                            val h = heightText.toDoubleOrNull()
                            if (w != null && h != null) {
                                val nextW = if (newOrient == Orientation.LANDSCAPE) maxOf(w, h) else minOf(w, h)
                                val nextH = if (newOrient == Orientation.LANDSCAPE) minOf(w, h) else maxOf(w, h)
                                widthText = UnitConverter.formatMm(nextW)
                                heightText = UnitConverter.formatMm(nextH)
                            }
                        }
                    },
                    labelProvider = { if (it == Orientation.LANDSCAPE) landLabel else portLabel }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
                ) {
                    VmTextField(
                        value = widthText,
                        onValueChange = {
                            widthText = it
                            preset = PageSizePreset.CUSTOM
                        },
                        label = stringResource(R.string.setup_width_mm),
                        keyboardType = KeyboardType.Decimal,
                        isError = !VmValidators.isValidDimensionMm(widthText),
                        modifier = Modifier.weight(1f)
                    )
                    VmTextField(
                        value = heightText,
                        onValueChange = {
                            heightText = it
                            preset = PageSizePreset.CUSTOM
                        },
                        label = stringResource(R.string.setup_height_mm),
                        keyboardType = KeyboardType.Decimal,
                        isError = !VmValidators.isValidDimensionMm(heightText),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (!dimsValid) {
                    Text(
                        text = stringResource(R.string.setup_validation_dimensions),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
                ) {
                    VmTextField(
                        value = bleedText,
                        onValueChange = { bleedText = it },
                        label = stringResource(R.string.setup_bleed_mm),
                        keyboardType = KeyboardType.Decimal,
                        isError = !VmValidators.isValidMarginMm(bleedText, 20.0),
                        modifier = Modifier.weight(1f)
                    )
                    VmTextField(
                        value = safeMarginText,
                        onValueChange = { safeMarginText = it },
                        label = stringResource(R.string.setup_safe_margin_mm),
                        keyboardType = KeyboardType.Decimal,
                        isError = !marginsValid,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (!marginsValid) {
                    Text(
                        text = stringResource(R.string.setup_validation_margins),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                VmSwitchRow(
                    title = stringResource(R.string.setup_double_sided),
                    subtitle = stringResource(R.string.setup_double_sided_sub),
                    checked = doubleSided,
                    onCheckedChange = { doubleSided = it }
                )
            }

            VmSectionCard {
                Text(
                    text = stringResource(R.string.setup_print_size_header),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(
                        R.string.setup_pixels_readout,
                        currentSetup.widthPx(),
                        currentSetup.heightPx()
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                if (currentSetup.bleedMm > 0.0) {
                    Text(
                        text = stringResource(
                            R.string.setup_with_bleed_readout,
                            currentSetup.totalWidthPx(),
                            currentSetup.totalHeightPx(),
                            UnitConverter.formatMm(currentSetup.totalWidthMm),
                            UnitConverter.formatMm(currentSetup.totalHeightMm)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = stringResource(
                        R.string.setup_safe_area_readout,
                        UnitConverter.formatMm(currentSetup.safeWidthMm),
                        UnitConverter.formatMm(currentSetup.safeHeightMm)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            VmSectionTitle(title = stringResource(R.string.bg_section_title))
            VmSectionCard {
                if (doubleSided) {
                    val frontLabel = stringResource(R.string.bg_side_front)
                    val backLabel = stringResource(R.string.bg_side_back)
                    VmSegmentedControl(
                        options = listOf(PageSide.FRONT, PageSide.BACK),
                        selectedOption = bgSide,
                        onOptionSelected = { bgSide = it },
                        labelProvider = { if (it == PageSide.FRONT) frontLabel else backLabel }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.sm)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(VmTokens.Size.iconMd)
                                .clip(CircleShape)
                                .background(parseVmHexColor(activeBg.solidColorHex, MaterialTheme.colorScheme.surfaceContainerLowest))
                                .border(
                                    width = VmTokens.Stroke.hairline,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape
                                )
                        )
                        VmSurfacePill(
                            text = activeBg.solidColorHex.uppercase(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
                    ) {
                        VmSecondaryButton(
                            text = stringResource(R.string.setup_bg_color_btn),
                            leadingIcon = Icons.Outlined.Palette,
                            onClick = { showBgColorSheet = true }
                        )
                        VmSecondaryButton(
                            text = stringResource(R.string.action_choose_image),
                            leadingIcon = Icons.Outlined.Image,
                            onClick = { pickImageLauncher.launch(arrayOf("image/png", "image/jpeg")) }
                        )
                    }
                }

                if (importError != null) {
                    VmStatusBanner(
                        icon = Icons.Outlined.WarningAmber,
                        message = importError,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.error
                    )
                }

                if (!activeBg.hasImage) {
                    VmStatusBanner(
                        icon = Icons.Outlined.Lock,
                        message = stringResource(R.string.bg_no_image),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    val analysis = BackgroundAnalyzer.analyze(
                        imageWidthPx = activeBg.widthPx,
                        imageHeightPx = activeBg.heightPx,
                        targetWidthMm = currentSetup.totalWidthMm,
                        targetHeightMm = currentSetup.totalHeightMm
                    )
                    Text(
                        text = activeBg.originalDisplayName.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(
                            R.string.bg_image_meta,
                            activeBg.widthPx,
                            activeBg.heightPx,
                            analysis.effectiveDpi
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (analysis.isLowDpi) {
                        VmStatusBanner(
                            icon = Icons.Outlined.WarningAmber,
                            message = stringResource(
                                R.string.bg_warn_low_dpi,
                                analysis.effectiveDpi,
                                analysis.targetWidthPx,
                                analysis.targetHeightPx
                            ),
                            containerColor = vmWarningContainerColor(),
                            contentColor = vmWarningColor()
                        )
                    }

                    if (analysis.isAspectMismatch) {
                        VmStatusBanner(
                            icon = Icons.Outlined.WarningAmber,
                            message = stringResource(
                                R.string.bg_warn_aspect,
                                analysis.aspectMismatchPercent
                            ),
                            containerColor = vmWarningContainerColor(),
                            contentColor = vmWarningColor()
                        )
                    }

                    Text(
                        text = stringResource(R.string.bg_fit_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.gap),
                        verticalArrangement = Arrangement.spacedBy(VmTokens.Space.gap)
                    ) {
                        val fitItems = listOf(
                            BackgroundFitMode.FIT to stringResource(R.string.bg_fit_fit),
                            BackgroundFitMode.FILL to stringResource(R.string.bg_fit_fill),
                            BackgroundFitMode.STRETCH to stringResource(R.string.bg_fit_stretch),
                            BackgroundFitMode.CROP to stringResource(R.string.bg_fit_crop)
                        )
                        fitItems.forEach { (mode, label) ->
                            VmChip(
                                label = label,
                                selected = activeBg.fitMode == mode,
                                onClick = { setActiveBg(activeBg.copy(fitMode = mode)) },
                                dense = true
                            )
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.bg_opacity_label,
                            (activeBg.opacity * 100f).roundToInt()
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    VmSlider(
                        value = activeBg.opacity,
                        onValueChange = { setActiveBg(activeBg.copy(opacity = it)) },
                        valueRange = 0.1f..1f
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        VmSecondaryButton(
                            text = stringResource(R.string.action_remove_image),
                            leadingIcon = Icons.Outlined.DeleteOutline,
                            onClick = { setActiveBg(BackgroundConfig(locked = true, solidColorHex = activeBg.solidColorHex)) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(VmTokens.Space.lg))
        }
    }

    if (showBgColorSheet) {
        BgColorPickerSheet(
            currentHex = activeBg.solidColorHex,
            onDismiss = { showBgColorSheet = false },
            onApply = { hex ->
                setActiveBg(activeBg.copy(solidColorHex = hex))
                showBgColorSheet = false
            }
        )
    }
}
