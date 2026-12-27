package com.vmapps.cardstudio.core.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream

/**
 * Atomic JSON + asset storage inside private app filesDir.
 * Ensures projects and imported SAF backgrounds survive app restart without cloud or external permissions.
 */
class ProjectStorage(private val context: Context) {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val projectsDir: File
        get() = File(context.filesDir, "projects").apply { mkdirs() }

    private val assetsDir: File
        get() = File(context.filesDir, "assets").apply { mkdirs() }

    suspend fun loadAllProjects(): List<CardProject> = withContext(Dispatchers.IO) {
        val files = projectsDir.listFiles { file -> file.extension == "json" } ?: return@withContext emptyList()
        files.mapNotNull { file ->
            runCatching { json.decodeFromString<CardProject>(file.readText()) }.getOrNull()
        }.sortedByDescending { it.updatedAtEpochMs }
    }

    suspend fun saveProject(project: CardProject): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val target = File(projectsDir, "${project.id}.json")
            val temp = File(projectsDir, "${project.id}.json.tmp")
            temp.writeText(json.encodeToString(project))
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
        }
    }

    suspend fun deleteProject(projectId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            File(projectsDir, "$projectId.json").delete()
            File(assetsDir, projectId).deleteRecursively()
            Unit
        }
    }

    fun resolveBackgroundFile(projectId: String, fileName: String?): File? {
        if (fileName.isNullOrBlank()) return null
        val file = File(File(assetsDir, projectId), fileName)
        return if (file.exists()) file else null
    }

    suspend fun importBackgroundFromUri(
        projectId: String,
        side: PageSide,
        uri: Uri,
        existing: BackgroundConfig
    ): Result<BackgroundConfig> = withContext(Dispatchers.IO) {
        runCatching {
            val displayName = queryDisplayName(uri) ?: "background.png"
            val ext = displayName.substringAfterLast('.', "png").lowercase().let {
                if (it == "jpg" || it == "jpeg" || it == "png") it else "png"
            }
            val projectAssets = File(assetsDir, projectId).apply { mkdirs() }
            val fileName = "${side.name.lowercase()}_${System.currentTimeMillis()}.$ext"
            val destFile = File(projectAssets, fileName)

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Cannot open selected image stream")
            inputStream.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }

            // Read dimensions without allocating full bitmap
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(destFile.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                destFile.delete()
                throw IllegalArgumentException("Invalid image format")
            }

            // Remove previous background image file for this side
            existing.localFileName?.let { oldName ->
                val oldFile = File(projectAssets, oldName)
                if (oldFile.exists() && oldFile.name != destFile.name) oldFile.delete()
            }

            BackgroundConfig(
                localFileName = fileName,
                originalDisplayName = displayName,
                widthPx = bounds.outWidth,
                heightPx = bounds.outHeight,
                fitMode = existing.fitMode,
                opacity = existing.opacity,
                locked = true
            )
        }
    }

    suspend fun copyProjectAssets(sourceProjectId: String, targetProjectId: String, project: CardProject): CardProject =
        withContext(Dispatchers.IO) {
            val srcDir = File(assetsDir, sourceProjectId)
            val dstDir = File(assetsDir, targetProjectId).apply { mkdirs() }
            if (srcDir.exists()) {
                srcDir.listFiles()?.forEach { file ->
                    file.copyTo(File(dstDir, file.name), overwrite = true)
                }
            }
            project.copy(id = targetProjectId)
        }

    suspend fun decodePreviewBitmap(projectId: String, fileName: String?, maxEdgePx: Int = 1024): Bitmap? =
        withContext(Dispatchers.IO) {
            val file = resolveBackgroundFile(projectId, fileName) ?: return@withContext null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sampleSize = 1
            while ((bounds.outWidth / sampleSize) > maxEdgePx || (bounds.outHeight / sampleSize) > maxEdgePx) {
                sampleSize *= 2
            }
            val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            runCatching { BitmapFactory.decodeFile(file.absolutePath, options) }.getOrNull()
        }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }
}
