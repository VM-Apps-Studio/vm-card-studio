package com.vmapps.cardstudio

import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vmapps.cardstudio.core.data.AppPreferences
import com.vmapps.cardstudio.core.data.BackgroundConfig
import com.vmapps.cardstudio.core.data.BackupCodec
import com.vmapps.cardstudio.core.data.BackupPreview
import com.vmapps.cardstudio.core.data.CardElement
import com.vmapps.cardstudio.core.data.CardProject
import com.vmapps.cardstudio.core.data.CardProjectRepository
import com.vmapps.cardstudio.core.data.CardRecord
import com.vmapps.cardstudio.core.data.ElementType
import com.vmapps.cardstudio.core.data.PageSide
import com.vmapps.cardstudio.core.data.ParsedTable
import com.vmapps.cardstudio.core.data.PhotoStorageHelper
import com.vmapps.cardstudio.core.data.PreferencesRepository
import com.vmapps.cardstudio.core.data.SaveStatus
import com.vmapps.cardstudio.core.data.StarterTemplates
import com.vmapps.cardstudio.core.engine.AlignEdge
import com.vmapps.cardstudio.core.engine.AutoLayoutEngine
import com.vmapps.cardstudio.core.engine.DataMergeEngine
import com.vmapps.cardstudio.core.engine.CardExportRenderer
import com.vmapps.cardstudio.core.engine.EditorEngine
import com.vmapps.cardstudio.core.engine.ExportFormat
import com.vmapps.cardstudio.core.engine.ImpositionConfig
import kotlinx.coroutines.Job
import com.vmapps.cardstudio.core.engine.UndoRedoStack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val projectRepository: CardProjectRepository,
    private val photoStorageHelper: PhotoStorageHelper,
    private val exportRenderer: CardExportRenderer
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = preferencesRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = preferencesRepository.initialSnapshot()
    )

    val projects: StateFlow<List<CardProject>> = projectRepository.projects
    val activeProjectId: StateFlow<String?> = projectRepository.activeProjectId

    val activeProject: StateFlow<CardProject?> = combine(
        projectRepository.projects,
        projectRepository.activeProjectId
    ) { list, id ->
        id?.let { target -> list.firstOrNull { it.id == target } }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = null
    )

    private val _saveStatus = MutableStateFlow(SaveStatus.IDLE)
    val saveStatus: StateFlow<SaveStatus> = _saveStatus.asStateFlow()

    private val _importError = MutableStateFlow<String?>(null)
    val importError: StateFlow<String?> = _importError.asStateFlow()

    private val _templateMessage = MutableStateFlow<String?>(null)
    val templateMessage: StateFlow<String?> = _templateMessage.asStateFlow()

    private val _dataMessage = MutableStateFlow<String?>(null)
    val dataMessage: StateFlow<String?> = _dataMessage.asStateFlow()

    private val _backupMessage = MutableStateFlow<String?>(null)
    val backupMessage: StateFlow<String?> = _backupMessage.asStateFlow()

    private val _pendingBackup = MutableStateFlow<BackupPreview?>(null)
    val pendingBackup: StateFlow<BackupPreview?> = _pendingBackup.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportProgress = MutableStateFlow(0 to 0)
    val exportProgress: StateFlow<Pair<Int, Int>> = _exportProgress.asStateFlow()

    private var exportJob: Job? = null

    private val _pendingTable = MutableStateFlow<ParsedTable?>(null)
    val pendingTable: StateFlow<ParsedTable?> = _pendingTable.asStateFlow()

    private val _pendingMapping = MutableStateFlow<Map<String, Int>>(emptyMap())
    val pendingMapping: StateFlow<Map<String, Int>> = _pendingMapping.asStateFlow()

    private val _selectedElementId = MutableStateFlow<String?>(null)
    val selectedElementId: StateFlow<String?> = _selectedElementId.asStateFlow()

    private val historyStack = UndoRedoStack<CardProject>(maxDepth = 50)
    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    init {
        viewModelScope.launch {
            projectRepository.load()
        }
    }

    private fun syncHistoryFlags() {
        _canUndo.value = historyStack.canUndo
        _canRedo.value = historyStack.canRedo
    }

    fun confirmAuthority() {
        viewModelScope.launch { preferencesRepository.setAuthorityConfirmed(true) }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { preferencesRepository.setLanguage(code) }
    }

    fun setThemeMode(modeKey: String) {
        viewModelScope.launch { preferencesRepository.setThemeMode(modeKey) }
    }

    fun setAccent(accentKey: String) {
        viewModelScope.launch { preferencesRepository.setAccent(accentKey) }
    }

    fun setUnitKey(unitKey: String) {
        viewModelScope.launch { preferencesRepository.setUnitKey(unitKey) }
    }

    fun setAmoledBlack(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAmoledBlack(enabled) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setDynamicColor(enabled) }
    }

    fun createProject(name: String, onCreated: () -> Unit = {}) {
        viewModelScope.launch {
            _saveStatus.value = SaveStatus.SAVING
            val result = projectRepository.createProject(name)
            _saveStatus.value = if (result.isSuccess) SaveStatus.SAVED else SaveStatus.ERROR
            if (result.isSuccess) {
                historyStack.clear()
                syncHistoryFlags()
                _selectedElementId.value = null
                onCreated()
            }
        }
    }

    fun createFromStarter(kind: StarterTemplates.StarterKind, onCreated: () -> Unit = {}) {
        viewModelScope.launch {
            val built = StarterTemplates.build(kind)
            val result = projectRepository.createFromProject(built)
            if (result.isSuccess) {
                historyStack.clear()
                syncHistoryFlags()
                _selectedElementId.value = null
                onCreated()
            }
        }
    }

    fun selectProject(project: CardProject, onSelected: () -> Unit = {}) {
        projectRepository.selectProject(project.id)
        historyStack.clear()
        syncHistoryFlags()
        _selectedElementId.value = null
        _saveStatus.value = SaveStatus.IDLE
        onSelected()
    }

    fun saveProject(project: CardProject, pushUndo: Boolean = false) {
        viewModelScope.launch {
            if (pushUndo) {
                activeProject.value?.let { current ->
                    historyStack.pushSnapshot(current)
                    syncHistoryFlags()
                }
            }
            _saveStatus.value = SaveStatus.SAVING
            val result = projectRepository.saveProject(project)
            _saveStatus.value = if (result.isSuccess) SaveStatus.SAVED else SaveStatus.ERROR
        }
    }

    fun selectElement(elementId: String?) {
        _selectedElementId.value = elementId
    }

    fun addElement(side: PageSide, type: ElementType, displayName: String) {
        val current = activeProject.value ?: return
        val existing = current.elementsFor(side)
        val newEl = EditorEngine.createDefaultElement(type, existing, current.setup, displayName)
        val updated = current.withElements(side, EditorEngine.normalizeZ(existing + newEl))
        _selectedElementId.value = newEl.id
        saveProject(updated, pushUndo = true)
    }

    fun updateBackgroundColor(side: PageSide, hexColor: String) {
        val current = activeProject.value ?: return
        val bg = current.backgroundFor(side).copy(solidColorHex = hexColor)
        saveProject(current.withBackground(side, bg), pushUndo = true)
    }

    fun updateElement(side: PageSide, element: CardElement, pushUndo: Boolean = true) {
        val current = activeProject.value ?: return
        val list = current.elementsFor(side).map { if (it.id == element.id) element else it }
        saveProject(current.withElements(side, list), pushUndo = pushUndo)
    }

    fun moveSelectedElement(side: PageSide, dxMm: Double, dyMm: Double, snapGridMm: Double?) {
        val current = activeProject.value ?: return
        val targetId = _selectedElementId.value ?: return
        val list = current.elementsFor(side).map { el ->
            if (el.id == targetId && !el.locked) {
                val moved = EditorEngine.nudgeElement(el, dxMm, dyMm)
                if (snapGridMm != null && snapGridMm > 0.0) {
                    EditorEngine.moveElement(el, moved.xMm, moved.yMm, snapGridMm)
                } else {
                    moved
                }
            } else {
                el
            }
        }
        saveProject(current.withElements(side, list), pushUndo = true)
    }

    fun alignElement(side: PageSide, elementId: String, edge: AlignEdge) {
        val current = activeProject.value ?: return
        val list = current.elementsFor(side).map { el ->
            if (el.id == elementId) EditorEngine.alignElement(el, edge, current.setup) else el
        }
        saveProject(current.withElements(side, list), pushUndo = true)
    }

    fun layerForward(side: PageSide, elementId: String) {
        val current = activeProject.value ?: return
        saveProject(current.withElements(side, EditorEngine.moveForward(current.elementsFor(side), elementId)), pushUndo = true)
    }

    fun layerBackward(side: PageSide, elementId: String) {
        val current = activeProject.value ?: return
        saveProject(current.withElements(side, EditorEngine.moveBackward(current.elementsFor(side), elementId)), pushUndo = true)
    }

    fun layerToFront(side: PageSide, elementId: String) {
        val current = activeProject.value ?: return
        saveProject(current.withElements(side, EditorEngine.sendToFront(current.elementsFor(side), elementId)), pushUndo = true)
    }

    fun layerToBack(side: PageSide, elementId: String) {
        val current = activeProject.value ?: return
        saveProject(current.withElements(side, EditorEngine.sendToBack(current.elementsFor(side), elementId)), pushUndo = true)
    }

    fun reorderLayers(side: PageSide, topDownIds: List<String>) {
        val current = activeProject.value ?: return
        saveProject(
            current.withElements(side, EditorEngine.reorderByTopDownIds(current.elementsFor(side), topDownIds)),
            pushUndo = true
        )
    }

    fun groupLayerWithAbove(side: PageSide, elementId: String, defaultGroupPrefix: String) {
        val current = activeProject.value ?: return
        saveProject(
            current.withElements(side, EditorEngine.groupWithAbove(current.elementsFor(side), elementId, defaultGroupPrefix)),
            pushUndo = true
        )
    }

    fun ungroupLayer(side: PageSide, elementId: String) {
        val current = activeProject.value ?: return
        saveProject(
            current.withElements(side, EditorEngine.ungroupElement(current.elementsFor(side), elementId)),
            pushUndo = true
        )
    }

    fun renameLayerGroup(side: PageSide, groupId: String, newName: String) {
        val current = activeProject.value ?: return
        saveProject(
            current.withElements(side, EditorEngine.renameGroup(current.elementsFor(side), groupId, newName)),
            pushUndo = true
        )
    }

    fun duplicateElement(side: PageSide, elementId: String, copySuffix: String) {
        val current = activeProject.value ?: return
        val (updatedList, newId) = EditorEngine.duplicateElement(current.elementsFor(side), elementId, copySuffix)
        _selectedElementId.value = newId
        saveProject(current.withElements(side, updatedList), pushUndo = true)
    }

    fun deleteElement(side: PageSide, elementId: String) {
        val current = activeProject.value ?: return
        val updatedList = EditorEngine.normalizeZ(current.elementsFor(side).filterNot { it.id == elementId })
        if (_selectedElementId.value == elementId) _selectedElementId.value = null
        saveProject(current.withElements(side, updatedList), pushUndo = true)
    }

    fun undo() {
        val current = activeProject.value ?: return
        val prev = historyStack.undo(current) ?: return
        syncHistoryFlags()
        saveProject(prev, pushUndo = false)
    }

    fun redo() {
        val current = activeProject.value ?: return
        val next = historyStack.redo(current) ?: return
        syncHistoryFlags()
        saveProject(next, pushUndo = false)
    }

    fun duplicateProject(project: CardProject, copySuffix: String) {
        viewModelScope.launch { projectRepository.duplicateProject(project, copySuffix) }
    }

    fun deleteProject(project: CardProject) {
        viewModelScope.launch { projectRepository.deleteProject(project.id) }
    }

    fun clearImportError() { _importError.value = null }
    fun clearTemplateMessage() { _templateMessage.value = null }
    fun clearDataMessage() { _dataMessage.value = null }
    fun clearBackupMessage() { _backupMessage.value = null }
    fun dismissPendingTable() { _pendingTable.value = null }
    fun dismissBackupPreview() { _pendingBackup.value = null }

    // --- Phase 7: Full Backup, Restore Preview & Erase All ---

    fun exportAllBackup(targetUri: Uri, okMsg: String, errMsg: String) {
        viewModelScope.launch {
            val raw = projectRepository.buildBackupJson(BuildConfig.VERSION_NAME)
            val res = photoStorageHelper.writeBytesToUri(targetUri, raw.toByteArray(Charsets.UTF_8))
            _backupMessage.value = if (res.isSuccess) okMsg else errMsg
        }
    }

    fun loadBackupPreview(sourceUri: Uri, errMsg: String) {
        viewModelScope.launch {
            val bytes = photoStorageHelper.readBytesFromUri(sourceUri).getOrNull()
            if (bytes == null) {
                _backupMessage.value = errMsg
                return@launch
            }
            val preview = BackupCodec.decodePreview(bytes.toString(Charsets.UTF_8)).getOrNull()
            if (preview == null) {
                _backupMessage.value = errMsg
            } else {
                _pendingBackup.value = preview
            }
        }
    }

    fun confirmRestoreBackup(okMsg: String, errMsg: String) {
        val preview = _pendingBackup.value ?: return
        viewModelScope.launch {
            _pendingBackup.value = null
            val res = projectRepository.restoreFromBackup(preview.bundle)
            if (res.isSuccess) {
                historyStack.clear()
                syncHistoryFlags()
                _selectedElementId.value = null
            }
            _backupMessage.value = if (res.isSuccess) okMsg else errMsg
        }
    }

    fun eraseAllData(okMsg: String, errMsg: String) {
        viewModelScope.launch {
            val res = projectRepository.eraseAllData()
            if (res.isSuccess) {
                historyStack.clear()
                syncHistoryFlags()
                _selectedElementId.value = null
            }
            _backupMessage.value = if (res.isSuccess) okMsg else errMsg
        }
    }

    fun exportTemplate(project: CardProject, targetUri: Uri, successMsg: String, errorMsg: String) {
        viewModelScope.launch {
            val result = projectRepository.exportTemplateBundle(project, targetUri)
            _templateMessage.value = if (result.isSuccess) successMsg else errorMsg
        }
    }

    fun importTemplate(sourceUri: Uri, successMsg: String, errorMsg: String, onImported: () -> Unit = {}) {
        viewModelScope.launch {
            val result = projectRepository.importTemplateBundle(sourceUri)
            if (result.isSuccess) {
                historyStack.clear()
                syncHistoryFlags()
                _selectedElementId.value = null
                _templateMessage.value = successMsg
                onImported()
            } else {
                _templateMessage.value = errorMsg
            }
        }
    }

    // --- Phase 3: Data & Mail Merge actions ---

    fun exportXlsxTemplate(project: CardProject, uri: Uri, okMsg: String, errMsg: String) {
        viewModelScope.launch {
            val fields = DataMergeEngine.extractDynamicFields(project)
            val bytes = DataMergeEngine.generateXlsxTemplateBytes(fields)
            val result = photoStorageHelper.writeBytesToUri(uri, bytes)
            _dataMessage.value = if (result.isSuccess) okMsg else errMsg
        }
    }

    fun exportCsvTemplate(project: CardProject, uri: Uri, okMsg: String, errMsg: String) {
        viewModelScope.launch {
            val fields = DataMergeEngine.extractDynamicFields(project)
            val bytes = DataMergeEngine.generateCsvTemplate(fields).toByteArray(Charsets.UTF_8)
            val result = photoStorageHelper.writeBytesToUri(uri, bytes)
            _dataMessage.value = if (result.isSuccess) okMsg else errMsg
        }
    }

    fun importDataFile(uri: Uri, errMsg: String) {
        val current = activeProject.value ?: return
        viewModelScope.launch {
            val readResult = photoStorageHelper.readBytesFromUri(uri)
            val bytes = readResult.getOrNull()
            if (bytes == null) {
                _dataMessage.value = errMsg
                return@launch
            }
            val displayName = photoStorageHelper.queryDisplayName(uri).orEmpty().lowercase()
            val table = runCatching {
                if (displayName.endsWith(".xlsx") || (bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte())) {
                    DataMergeEngine.parseXlsx(bytes)
                } else {
                    DataMergeEngine.parseCsv(bytes.toString(Charsets.UTF_8))
                }
            }.getOrNull()
            if (table == null || table.headers.isEmpty()) {
                _dataMessage.value = errMsg
                return@launch
            }
            val fields = DataMergeEngine.extractDynamicFields(current)
            val autoMap = DataMergeEngine.autoMapColumns(table.headers, fields)
            if (AutoLayoutEngine.isExactAutoMatch(table.headers, fields, autoMap)) {
                val newRecords = DataMergeEngine.buildRecordsFromTable(table, fields, autoMap, current.photoKeys.toSet())
                saveProject(current.copy(records = newRecords), pushUndo = true)
                _dataMessage.value = "Auto-matched ${newRecords.size} rows"
            } else {
                _pendingMapping.value = autoMap
                _pendingTable.value = table
            }
        }
    }

    fun autoLayoutFromDataFile(uri: Uri, okMsg: String, errMsg: String) {
        val current = activeProject.value ?: return
        viewModelScope.launch {
            val bytes = photoStorageHelper.readBytesFromUri(uri).getOrNull()
            if (bytes == null) {
                _templateMessage.value = errMsg
                return@launch
            }
            val displayName = photoStorageHelper.queryDisplayName(uri).orEmpty().lowercase()
            val table = runCatching {
                if (displayName.endsWith(".xlsx") || (bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte())) {
                    DataMergeEngine.parseXlsx(bytes)
                } else {
                    DataMergeEngine.parseCsv(bytes.toString(Charsets.UTF_8))
                }
            }.getOrNull()
            if (table == null || table.headers.isEmpty()) {
                _templateMessage.value = errMsg
                return@launch
            }
            val generated = AutoLayoutEngine.generateFromColumns(table.headers, current.setup)
            if (generated.isEmpty()) {
                _templateMessage.value = errMsg
                return@launch
            }
            val updatedProject = current.copy(frontElements = generated)
            val fields = DataMergeEngine.extractDynamicFields(updatedProject)
            val mapping = DataMergeEngine.autoMapColumns(table.headers, fields)
            val records = DataMergeEngine.buildRecordsFromTable(table, fields, mapping, current.photoKeys.toSet())
            saveProject(updatedProject.copy(records = records), pushUndo = true)
            _selectedElementId.value = generated.firstOrNull()?.id
            _templateMessage.value = okMsg
        }
    }

    fun importBlueprintFile(uri: Uri, okMsg: String, errMsg: String) {
        val current = activeProject.value ?: return
        viewModelScope.launch {
            val bytes = photoStorageHelper.readBytesFromUri(uri).getOrNull()
            if (bytes == null) {
                _templateMessage.value = errMsg
                return@launch
            }
            val text = bytes.toString(Charsets.UTF_8)
            val name = photoStorageHelper.queryDisplayName(uri).orEmpty().lowercase()
            val elements = runCatching {
                if (name.endsWith(".html") || name.endsWith(".htm") || text.contains("<div", ignoreCase = true)) {
                    AutoLayoutEngine.parseHtmlBlueprint(text, current.setup)
                } else {
                    AutoLayoutEngine.parseSvgBlueprint(text, current.setup)
                }
            }.getOrNull()
            if (elements.isNullOrEmpty()) {
                _templateMessage.value = errMsg
                return@launch
            }
            saveProject(current.copy(frontElements = elements), pushUndo = true)
            _selectedElementId.value = elements.firstOrNull()?.id
            _templateMessage.value = okMsg
        }
    }

    fun confirmColumnMapping(mapping: Map<String, Int>, okMsg: String) {
        val current = activeProject.value ?: return
        val table = _pendingTable.value ?: return
        val fields = DataMergeEngine.extractDynamicFields(current)
        val newRecords = DataMergeEngine.buildRecordsFromTable(table, fields, mapping, current.photoKeys.toSet())
        _pendingTable.value = null
        saveProject(current.copy(records = newRecords), pushUndo = true)
        _dataMessage.value = okMsg
    }

    fun importPhotos(uris: List<Uri>, okMsg: String, errMsg: String) {
        val current = activeProject.value ?: return
        viewModelScope.launch {
            val res = photoStorageHelper.importMultipleImages(current.id, uris)
            val keys = res.getOrNull()
            if (keys == null) {
                _dataMessage.value = errMsg
                return@launch
            }
            val merged = (current.photoKeys + keys).distinct().sorted()
            val mergedSet = merged.toSet()
            val updatedRecords = current.records.map { rec ->
                val norm = DataMergeEngine.normalizePhotoKey(rec.uniqueKey)
                if (norm in mergedSet) rec.copy(photoKey = norm) else rec
            }
            saveProject(current.copy(photoKeys = merged, records = updatedRecords))
            _dataMessage.value = okMsg
        }
    }

    fun importPhotosZip(zipUri: Uri, okMsg: String, errMsg: String) {
        val current = activeProject.value ?: return
        viewModelScope.launch {
            val res = photoStorageHelper.importZip(current.id, zipUri)
            val keys = res.getOrNull()
            if (keys == null) {
                _dataMessage.value = errMsg
                return@launch
            }
            val merged = (current.photoKeys + keys).distinct().sorted()
            val mergedSet = merged.toSet()
            val updatedRecords = current.records.map { rec ->
                val norm = DataMergeEngine.normalizePhotoKey(rec.uniqueKey)
                if (norm in mergedSet) rec.copy(photoKey = norm) else rec
            }
            saveProject(current.copy(photoKeys = merged, records = updatedRecords))
            _dataMessage.value = okMsg
        }
    }

    fun saveRecord(record: CardRecord) {
        val current = activeProject.value ?: return
        val exists = current.records.any { it.recordId == record.recordId }
        val updated = if (exists) {
            current.records.map { if (it.recordId == record.recordId) record else it }
        } else {
            current.records + record
        }
        saveProject(current.copy(records = updated), pushUndo = true)
    }

    fun startExport(
        project: CardProject,
        format: ExportFormat,
        config: ImpositionConfig,
        targetUri: Uri,
        okMsg: String,
        errMsg: String
    ) {
        exportJob?.cancel()
        exportJob = viewModelScope.launch {
            _isExporting.value = true
            _exportProgress.value = 0 to 1
            val res = when (format) {
                ExportFormat.PDF -> {
                    exportRenderer.exportPdfToUri(project, project.records, config, targetUri) { cur, tot ->
                        _exportProgress.value = cur to tot
                    }
                }
                ExportFormat.SVG, ExportFormat.HTML -> {
                    exportRenderer.exportTextFormatZipToUri(project, project.records, format, targetUri) { cur, tot ->
                        _exportProgress.value = cur to tot
                    }
                }
                ExportFormat.PNG, ExportFormat.JPG, ExportFormat.WEBP -> {
                    exportRenderer.exportImagesZipToUri(project, project.records, format, config, targetUri) { cur, tot ->
                        _exportProgress.value = cur to tot
                    }
                }
            }
            _isExporting.value = false
            _dataMessage.value = if (res.isSuccess) okMsg else errMsg
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
        exportJob = null
        _isExporting.value = false
    }

    fun deleteRecord(recordId: String) {
        val current = activeProject.value ?: return
        saveProject(current.copy(records = current.records.filterNot { it.recordId == recordId }), pushUndo = true)
    }

    fun importBackground(
        projectId: String,
        side: PageSide,
        uri: Uri,
        existing: BackgroundConfig,
        errorMessage: String
    ) {
        viewModelScope.launch {
            _importError.value = null
            _saveStatus.value = SaveStatus.SAVING
            val importResult = projectRepository.importBackground(projectId, side, uri, existing)
            val newConfig = importResult.getOrNull()
            if (newConfig == null) {
                _importError.value = errorMessage
                _saveStatus.value = SaveStatus.ERROR
                return@launch
            }
            val current = projectRepository.getProject(projectId) ?: return@launch
            val saved = projectRepository.saveProject(current.withBackground(side, newConfig))
            _saveStatus.value = if (saved.isSuccess) SaveStatus.SAVED else SaveStatus.ERROR
        }
    }

    suspend fun loadPreviewBitmap(projectId: String, fileName: String?): Bitmap? =
        projectRepository.decodePreviewBitmap(projectId, fileName)

    class Factory(
        private val preferencesRepository: PreferencesRepository,
        private val projectRepository: CardProjectRepository,
        private val photoStorageHelper: PhotoStorageHelper,
        private val exportRenderer: CardExportRenderer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(preferencesRepository, projectRepository, photoStorageHelper, exportRenderer) as T
        }
    }
}
