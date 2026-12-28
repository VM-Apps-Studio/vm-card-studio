package com.vmapps.cardstudio

import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.ViewQuilt
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.ViewQuilt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.ui.Alignment
import com.vmapps.cardstudio.core.design.VmIconButton
import com.vmapps.cardstudio.core.design.VmSegmentedControl
import com.vmapps.cardstudio.core.design.VmTokens
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vmapps.cardstudio.core.design.VmCardStudioTheme
import com.vmapps.cardstudio.core.design.VmThemeMode
import com.vmapps.cardstudio.core.update.AppUpdateManager
import com.vmapps.cardstudio.features.data.DataMergeScreen
import com.vmapps.cardstudio.features.editor.EditorScreen
import com.vmapps.cardstudio.features.export.ExportSheet
import com.vmapps.cardstudio.features.home.HomeScreen
import com.vmapps.cardstudio.features.settings.SettingsScreen
import com.vmapps.cardstudio.features.settings.VmUpdateDialog
import com.vmapps.cardstudio.features.setup.DocumentSetupScreen
import kotlinx.coroutines.launch
import java.util.Locale

private enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val iconOutlined: ImageVector,
    val iconFilled: ImageVector
) {
    PROJECTS("projects", R.string.nav_projects, Icons.Outlined.Folder, Icons.Filled.Folder),
    SETUP("setup", R.string.nav_setup, Icons.Outlined.Straighten, Icons.Filled.Straighten),
    CANVAS("canvas", R.string.nav_canvas, Icons.Outlined.ViewQuilt, Icons.Filled.ViewQuilt),
    DATA("data", R.string.nav_data, Icons.Outlined.TableChart, Icons.Filled.TableChart),
    SETTINGS("settings", R.string.nav_settings, Icons.Outlined.Settings, Icons.Filled.Settings)
}

class MainActivity : AppCompatActivity() {

    private lateinit var updateManager: AppUpdateManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        updateManager = AppUpdateManager(applicationContext)

        val app = application as VmCardStudioApp
        val factory = MainViewModel.Factory(
            app.preferencesRepository,
            app.projectRepository,
            app.photoStorageHelper,
            app.exportRenderer
        )

        setContent {
            val vm: MainViewModel = viewModel(factory = factory)
            val prefs by vm.preferences.collectAsStateWithLifecycle()

            LocalizedAppContent(languageCode = prefs.languageCode) {
                VmCardStudioTheme(
                    themeMode = VmThemeMode.fromKey(prefs.themeModeKey),
                    accentKey = prefs.accentKey,
                    amoledBlack = prefs.amoledBlack,
                    dynamicColor = prefs.dynamicColor
                ) {
                    CardStudioRoot(vm = vm, updateManager = updateManager)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::updateManager.isInitialized) {
            updateManager.onResumeCheckPendingInstall()
        }
    }
}

@Composable
private fun CardStudioRoot(
    vm: MainViewModel,
    updateManager: AppUpdateManager
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: AppDestination.PROJECTS.route
    val scope = rememberCoroutineScope()

    val updateState by updateManager.state.collectAsStateWithLifecycle()

    // Automatic silent update check on app start
    LaunchedEffect(Unit) {
        updateManager.checkForUpdate(silentIfUpToDate = true)
    }

    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val activeProject by vm.activeProject.collectAsStateWithLifecycle()
    val activeProjectId by vm.activeProjectId.collectAsStateWithLifecycle()
    val selectedElementId by vm.selectedElementId.collectAsStateWithLifecycle()
    val canUndo by vm.canUndo.collectAsStateWithLifecycle()
    val canRedo by vm.canRedo.collectAsStateWithLifecycle()
    val saveStatus by vm.saveStatus.collectAsStateWithLifecycle()
    val importError by vm.importError.collectAsStateWithLifecycle()
    val templateMessage by vm.templateMessage.collectAsStateWithLifecycle()
    val dataMessage by vm.dataMessage.collectAsStateWithLifecycle()
    val backupMessage by vm.backupMessage.collectAsStateWithLifecycle()
    val pendingBackup by vm.pendingBackup.collectAsStateWithLifecycle()
    val pendingTable by vm.pendingTable.collectAsStateWithLifecycle()
    val pendingMapping by vm.pendingMapping.collectAsStateWithLifecycle()
    val isExporting by vm.isExporting.collectAsStateWithLifecycle()
    val exportProgress by vm.exportProgress.collectAsStateWithLifecycle()
    var showExportSheet by remember { mutableStateOf(false) }

    val copySuffix = stringResource(R.string.home_copy_suffix)
    val defaultName = stringResource(R.string.home_new_default_name)
    val bgErrorMessage = stringResource(R.string.bg_import_error)
    val exportOk = stringResource(R.string.template_export_ok)
    val exportErr = stringResource(R.string.template_export_err)
    val importOk = stringResource(R.string.template_import_ok)
    val importErr = stringResource(R.string.template_import_err)
    val autoLayoutOk = stringResource(R.string.editor_auto_layout_ok)
    val autoLayoutErr = stringResource(R.string.editor_auto_layout_err)
    val blueprintOk = stringResource(R.string.editor_blueprint_ok)
    val blueprintErr = stringResource(R.string.editor_blueprint_err)
    val dataExportOk = stringResource(R.string.data_export_ok)
    val dataExportErr = stringResource(R.string.data_export_err)
    val dataImportOk = stringResource(R.string.data_import_ok)
    val dataImportErr = stringResource(R.string.data_import_err)
    val photosImportOk = stringResource(R.string.data_photos_ok)
    val photosImportErr = stringResource(R.string.data_photos_err)
    val exportDoneOk = stringResource(R.string.export_done_ok)
    val exportDoneErr = stringResource(R.string.export_done_err)
    val backupExportOk = stringResource(R.string.backup_export_ok)
    val backupExportErr = stringResource(R.string.backup_export_err)
    val backupReadErr = stringResource(R.string.backup_read_err)
    val backupRestoreOk = stringResource(R.string.backup_restore_ok)
    val backupRestoreErr = stringResource(R.string.backup_restore_err)
    val backupEraseOk = stringResource(R.string.backup_erase_ok)
    val backupEraseErr = stringResource(R.string.backup_erase_err)

    val navigateTab: (AppDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(AppDestination.PROJECTS.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val isHomeShell = currentRoute == AppDestination.PROJECTS.route ||
        currentRoute == AppDestination.SETTINGS.route
    val isProjectWorkspace = !isHomeShell

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (isHomeShell) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    listOf(AppDestination.PROJECTS, AppDestination.SETTINGS).forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTab(dest) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.iconFilled else dest.iconOutlined,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(dest.labelRes),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isProjectWorkspace) {
                val setupLbl = stringResource(AppDestination.SETUP.labelRes)
                val editorLbl = stringResource(AppDestination.CANVAS.labelRes)
                val dataLbl = stringResource(AppDestination.DATA.labelRes)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = VmTokens.Space.sm,
                            vertical = VmTokens.Space.xs
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(VmTokens.Space.xs)
                ) {
                    VmIconButton(
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(AppDestination.PROJECTS.labelRes),
                        onClick = { navigateTab(AppDestination.PROJECTS) }
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        VmSegmentedControl(
                            options = listOf(
                                AppDestination.SETUP.route,
                                AppDestination.CANVAS.route,
                                AppDestination.DATA.route
                            ),
                            selectedOption = currentRoute,
                            onOptionSelected = { route ->
                                val target = AppDestination.entries.firstOrNull { it.route == route }
                                if (target != null) navigateTab(target)
                            },
                            labelProvider = { route ->
                                when (route) {
                                    AppDestination.SETUP.route -> setupLbl
                                    AppDestination.CANVAS.route -> editorLbl
                                    else -> dataLbl
                                }
                            }
                        )
                    }
                }
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            NavHost(
                navController = navController,
                startDestination = AppDestination.PROJECTS.route
            ) {
                composable(AppDestination.PROJECTS.route) {
                    HomeScreen(
                        projects = projects,
                        activeProjectId = activeProjectId,
                        authorityConfirmed = prefs.authorityConfirmed,
                        onConfirmAuthority = vm::confirmAuthority,
                        onCreateProject = { name ->
                            vm.createProject(name) { navigateTab(AppDestination.SETUP) }
                        },
                        onCreateFromStarter = { kind ->
                            vm.createFromStarter(kind) { navigateTab(AppDestination.CANVAS) }
                        },
                        onOpenProject = { project ->
                            vm.selectProject(project) { navigateTab(AppDestination.CANVAS) }
                        },
                        onDuplicateProject = { project ->
                            vm.duplicateProject(project, copySuffix)
                        },
                        onDeleteProject = vm::deleteProject
                    )
                }
                composable(AppDestination.SETUP.route) {
                    DocumentSetupScreen(
                        project = activeProject,
                        existingProjectNames = projects.map { it.name.trim() }.toSet(),
                        saveStatus = saveStatus,
                        importError = importError,
                        onClearImportError = vm::clearImportError,
                        onSaveProject = { vm.saveProject(it, pushUndo = true) },
                        onSaved = { navigateTab(AppDestination.CANVAS) },
                        onImportBackground = { projectId, side, uri, existing ->
                            vm.importBackground(projectId, side, uri, existing, bgErrorMessage)
                        },
                        onCreateFirstProject = { vm.createProject(defaultName) },
                        onBack = { navigateTab(AppDestination.PROJECTS) }
                    )
                }
                composable(AppDestination.CANVAS.route) {
                    EditorScreen(
                        project = activeProject,
                        selectedElementId = selectedElementId,
                        canUndo = canUndo,
                        canRedo = canRedo,
                        templateMessage = templateMessage,
                        onClearTemplateMessage = vm::clearTemplateMessage,
                        loadBitmap = vm::loadPreviewBitmap,
                        onSelectElement = vm::selectElement,
                        onAddElement = vm::addElement,
                        onUpdateBackgroundColor = vm::updateBackgroundColor,
                        onUpdateElement = vm::updateElement,
                        onMoveSelected = vm::moveSelectedElement,
                        onAlignElement = vm::alignElement,
                        onLayerForward = vm::layerForward,
                        onLayerBackward = vm::layerBackward,
                        onLayerToFront = vm::layerToFront,
                        onLayerToBack = vm::layerToBack,
                        onReorderLayers = vm::reorderLayers,
                        onGroupLayerWithAbove = vm::groupLayerWithAbove,
                        onUngroupLayer = vm::ungroupLayer,
                        onRenameLayerGroup = vm::renameLayerGroup,
                        onDuplicateElement = vm::duplicateElement,
                        onDeleteElement = vm::deleteElement,
                        onUndo = vm::undo,
                        onRedo = vm::redo,
                        onExportTemplate = { project, uri ->
                            vm.exportTemplate(project, uri, exportOk, exportErr)
                        },
                        onImportTemplate = { uri ->
                            vm.importTemplate(uri, importOk, importErr)
                        },
                        onAutoLayoutExcel = { uri ->
                            vm.autoLayoutFromDataFile(uri, autoLayoutOk, autoLayoutErr)
                        },
                        onImportBlueprint = { uri ->
                            vm.importBlueprintFile(uri, blueprintOk, blueprintErr)
                        },
                        onOpenSetup = { navigateTab(AppDestination.SETUP) }
                    )
                }
                composable(AppDestination.DATA.route) {
                    DataMergeScreen(
                        project = activeProject,
                        dataMessage = dataMessage,
                        pendingTable = pendingTable,
                        pendingMapping = pendingMapping,
                        onClearDataMessage = vm::clearDataMessage,
                        onExportXlsxTemplate = { project, uri ->
                            vm.exportXlsxTemplate(project, uri, dataExportOk, dataExportErr)
                        },
                        onExportCsvTemplate = { project, uri ->
                            vm.exportCsvTemplate(project, uri, dataExportOk, dataExportErr)
                        },
                        onImportDataFile = { uri -> vm.importDataFile(uri, dataImportErr) },
                        onConfirmColumnMapping = { map -> vm.confirmColumnMapping(map, dataImportOk) },
                        onDismissPendingTable = vm::dismissPendingTable,
                        onImportPhotos = { uris -> vm.importPhotos(uris, photosImportOk, photosImportErr) },
                        onImportPhotosZip = { uri -> vm.importPhotosZip(uri, photosImportOk, photosImportErr) },
                        onSaveRecord = vm::saveRecord,
                        onDeleteRecord = vm::deleteRecord,
                        onOpenSetup = { navigateTab(AppDestination.SETUP) },
                        onOpenExport = { showExportSheet = true }
                    )
                }
                composable(AppDestination.SETTINGS.route) {
                    SettingsScreen(
                        prefs = prefs,
                        backupMessage = backupMessage,
                        pendingBackup = pendingBackup,
                        onClearBackupMessage = vm::clearBackupMessage,
                        onExportBackup = { uri -> vm.exportAllBackup(uri, backupExportOk, backupExportErr) },
                        onLoadBackupPreview = { uri -> vm.loadBackupPreview(uri, backupReadErr) },
                        onConfirmRestoreBackup = { vm.confirmRestoreBackup(backupRestoreOk, backupRestoreErr) },
                        onDismissBackupPreview = vm::dismissBackupPreview,
                        onEraseAllData = { vm.eraseAllData(backupEraseOk, backupEraseErr) },
                        onCheckForUpdates = {
                            scope.launch { updateManager.checkForUpdate(silentIfUpToDate = false) }
                        },
                        onLanguageChange = vm::setLanguage,
                        onThemeModeChange = vm::setThemeMode,
                        onAccentChange = vm::setAccent,
                        onAmoledChange = vm::setAmoledBlack,
                        onDynamicColorChange = vm::setDynamicColor,
                        onUnitChange = vm::setUnitKey
                    )
                    }
                }
            }
        }
    }

    val expProject = activeProject
    if (showExportSheet && expProject != null) {
        ExportSheet(
            project = expProject,
            isExporting = isExporting,
            progressCurrent = exportProgress.first,
            progressTotal = exportProgress.second,
            onDismiss = { showExportSheet = false },
            onStartExport = { format, cfg, uri ->
                vm.startExport(expProject, format, cfg, uri, exportDoneOk, exportDoneErr)
            },
            onCancelExport = vm::cancelExport
        )
    }

    VmUpdateDialog(
        state = updateState,
        onInstallOrDownload = { info ->
            scope.launch { updateManager.downloadAndInstall(info) }
        },
        onCancelDownload = updateManager::cancelDownload,
        onDismiss = updateManager::dismiss
    )
}

/**
 * Applies language changes in-place inside Compose without recreating MainActivity,
 * eliminating both cold-start and language-switch screen flashes.
 */
@Composable
private fun LocalizedAppContent(
    languageCode: String,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val (localizedContext, localizedConfig) = remember(languageCode, baseContext, baseConfig) {
        val locale = Locale.forLanguageTag(languageCode)
        Locale.setDefault(locale)
        val config = Configuration(baseConfig).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        val localizedRes: Resources = baseContext.createConfigurationContext(config).resources
        val wrapped = object : ContextWrapper(baseContext) {
            override fun getResources(): Resources = localizedRes
        }
        wrapped to config
    }
    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig,
        content = content
    )
}
