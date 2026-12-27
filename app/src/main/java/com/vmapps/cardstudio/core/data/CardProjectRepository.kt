package com.vmapps.cardstudio.core.data

import android.graphics.Bitmap
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Single reactive source of truth for all card projects and the currently selected project.
 */
class CardProjectRepository(
    private val storage: ProjectStorage,
    private val bundleCodec: TemplateBundleCodec
) {

    private val _projects = MutableStateFlow<List<CardProject>>(emptyList())
    val projects: StateFlow<List<CardProject>> = _projects.asStateFlow()

    private val _activeProjectId = MutableStateFlow<String?>(null)
    val activeProjectId: StateFlow<String?> = _activeProjectId.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    suspend fun load() {
        val loaded = storage.loadAllProjects()
        _projects.value = loaded
        if (_activeProjectId.value == null || loaded.none { it.id == _activeProjectId.value }) {
            _activeProjectId.value = loaded.firstOrNull()?.id
        }
        _isLoaded.value = true
    }

    fun selectProject(projectId: String) {
        _activeProjectId.value = projectId
    }

    fun getProject(projectId: String?): CardProject? =
        projectId?.let { id -> _projects.value.firstOrNull { it.id == id } }

    suspend fun createFromProject(project: CardProject): Result<CardProject> {
        return storage.saveProject(project).map {
            _projects.value = (listOf(project) + _projects.value).sortedByDescending { it.updatedAtEpochMs }
            _activeProjectId.value = project.id
            project
        }
    }

    suspend fun createProject(name: String): Result<CardProject> {
        val cleanName = name.trim().ifEmpty { "Untitled Card" }
        val project = CardProject(name = cleanName)
        return storage.saveProject(project).map {
            _projects.value = listOf(project) + _projects.value
            _activeProjectId.value = project.id
            project
        }
    }

    suspend fun saveProject(project: CardProject): Result<CardProject> {
        val updated = project.copy(updatedAtEpochMs = System.currentTimeMillis())
        return storage.saveProject(updated).map {
            val remaining = _projects.value.filterNot { it.id == updated.id }
            _projects.value = (listOf(updated) + remaining).sortedByDescending { it.updatedAtEpochMs }
            _activeProjectId.value = updated.id
            updated
        }
    }

    suspend fun duplicateProject(source: CardProject, copySuffix: String): Result<CardProject> {
        val newId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val cloned = storage.copyProjectAssets(
            sourceProjectId = source.id,
            targetProjectId = newId,
            project = source.copy(
                id = newId,
                name = "${source.name} ($copySuffix)",
                createdAtEpochMs = now,
                updatedAtEpochMs = now
            )
        )
        return storage.saveProject(cloned).map {
            _projects.value = (listOf(cloned) + _projects.value).sortedByDescending { it.updatedAtEpochMs }
            _activeProjectId.value = cloned.id
            cloned
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> {
        return storage.deleteProject(projectId).map {
            val updatedList = _projects.value.filterNot { it.id == projectId }
            _projects.value = updatedList
            if (_activeProjectId.value == projectId) {
                _activeProjectId.value = updatedList.firstOrNull()?.id
            }
        }
    }

    suspend fun buildBackupJson(appVersion: String): String =
        BackupCodec.encode(_projects.value, appVersion = appVersion)

    suspend fun restoreFromBackup(bundle: AppBackupBundle): Result<Unit> = runCatching {
        bundle.projects.forEach { project ->
            storage.saveProject(project).getOrThrow()
        }
        val reloaded = storage.loadAllProjects()
        _projects.value = reloaded
        _activeProjectId.value = reloaded.firstOrNull()?.id
    }

    suspend fun eraseAllData(): Result<Unit> = runCatching {
        val ids = _projects.value.map { it.id }
        ids.forEach { storage.deleteProject(it) }
        _projects.value = emptyList()
        _activeProjectId.value = null
    }

    suspend fun importBackground(
        projectId: String,
        side: PageSide,
        uri: Uri,
        existing: BackgroundConfig
    ): Result<BackgroundConfig> =
        storage.importBackgroundFromUri(projectId, side, uri, existing)

    suspend fun exportTemplateBundle(project: CardProject, uri: Uri): Result<Unit> =
        bundleCodec.exportToUri(project, uri)

    suspend fun importTemplateBundle(uri: Uri): Result<CardProject> =
        bundleCodec.importFromUri(uri).map { imported ->
            _projects.value = (listOf(imported) + _projects.value).sortedByDescending { it.updatedAtEpochMs }
            _activeProjectId.value = imported.id
            imported
        }

    suspend fun decodePreviewBitmap(projectId: String, fileName: String?): Bitmap? =
        storage.decodePreviewBitmap(projectId, fileName)
}
