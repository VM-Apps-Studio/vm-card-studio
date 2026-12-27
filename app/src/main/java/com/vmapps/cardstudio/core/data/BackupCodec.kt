package com.vmapps.cardstudio.core.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class AppBackupBundle(
    val schemaVersion: Int = 1,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val appVersion: String = "0.7.0",
    val projects: List<CardProject> = emptyList()
)

data class BackupPreview(
    val projectCount: Int,
    val totalRecordCount: Int,
    val createdAtEpochMs: Long,
    val appVersion: String,
    val bundle: AppBackupBundle
)

/**
 * Pure Kotlin single-file JSON backup/restore codec.
 * Keeps all projects, templates, elements, and mail-merge records portable on-device.
 */
object BackupCodec {

    private val json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(projects: List<CardProject>, appVersion: String = "0.7.0", nowMs: Long = System.currentTimeMillis()): String {
        val bundle = AppBackupBundle(
            schemaVersion = 1,
            createdAtEpochMs = nowMs,
            appVersion = appVersion,
            projects = projects
        )
        return json.encodeToString(bundle)
    }

    fun decodePreview(rawJson: String): Result<BackupPreview> = runCatching {
        val bundle = json.decodeFromString<AppBackupBundle>(rawJson)
        val totalRecords = bundle.projects.sumOf { it.records.size }
        BackupPreview(
            projectCount = bundle.projects.size,
            totalRecordCount = totalRecords,
            createdAtEpochMs = bundle.createdAtEpochMs,
            appVersion = bundle.appVersion,
            bundle = bundle
        )
    }
}
