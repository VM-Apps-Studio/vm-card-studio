package com.vmapps.cardstudio.core.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

/**
 * Exports and imports a single self-contained `.vmcard` template bundle containing
 * project metadata, document setup, all elements/layers, and base64 background images.
 */
class TemplateBundleCodec(
    private val context: Context,
    private val storage: ProjectStorage
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportToUri(project: CardProject, targetUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val frontFile = storage.resolveBackgroundFile(project.id, project.frontBackground.localFileName)
            val backFile = storage.resolveBackgroundFile(project.id, project.backBackground.localFileName)

            val bundle = TemplateBundle(
                schemaVersion = 1,
                project = project,
                frontBackgroundBase64 = frontFile?.let { Base64.encodeToString(it.readBytes(), Base64.NO_WRAP) },
                frontBackgroundExt = frontFile?.extension,
                backBackgroundBase64 = backFile?.let { Base64.encodeToString(it.readBytes(), Base64.NO_WRAP) },
                backBackgroundExt = backFile?.extension
            )

            val out = context.contentResolver.openOutputStream(targetUri)
                ?: throw IllegalStateException("Cannot open export destination")
            out.use { stream ->
                stream.write(json.encodeToString(bundle).toByteArray(Charsets.UTF_8))
            }
        }
    }

    suspend fun importFromUri(sourceUri: Uri): Result<CardProject> = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(sourceUri)
                ?: throw IllegalStateException("Cannot open template file")
            val raw = input.use { it.readBytes().toString(Charsets.UTF_8) }
            val bundle = json.decodeFromString<TemplateBundle>(raw)

            val newId = UUID.randomUUID().toString()
            val assetsDir = File(context.filesDir, "assets/$newId").apply { mkdirs() }

            val frontConfig = restoreImage(
                base64 = bundle.frontBackgroundBase64,
                ext = bundle.frontBackgroundExt,
                side = PageSide.FRONT,
                existing = bundle.project.frontBackground,
                assetsDir = assetsDir
            )
            val backConfig = restoreImage(
                base64 = bundle.backBackgroundBase64,
                ext = bundle.backBackgroundExt,
                side = PageSide.BACK,
                existing = bundle.project.backBackground,
                assetsDir = assetsDir
            )

            val now = System.currentTimeMillis()
            val restored = bundle.project.copy(
                id = newId,
                frontBackground = frontConfig,
                backBackground = backConfig,
                createdAtEpochMs = now,
                updatedAtEpochMs = now
            )
            storage.saveProject(restored).getOrThrow()
            restored
        }
    }

    private fun restoreImage(
        base64: String?,
        ext: String?,
        side: PageSide,
        existing: BackgroundConfig,
        assetsDir: File
    ): BackgroundConfig {
        if (base64.isNullOrBlank()) return existing.copy(localFileName = null)
        val safeExt = ext?.lowercase()?.takeIf { it == "png" || it == "jpg" || it == "jpeg" } ?: "png"
        val fileName = "${side.name.lowercase()}_restored_${System.currentTimeMillis()}.$safeExt"
        val outFile = File(assetsDir, fileName)
        outFile.writeBytes(Base64.decode(base64, Base64.NO_WRAP))
        return existing.copy(localFileName = fileName, locked = true)
    }
}
