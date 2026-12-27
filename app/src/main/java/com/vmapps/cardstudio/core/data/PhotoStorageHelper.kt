package com.vmapps.cardstudio.core.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.vmapps.cardstudio.core.engine.DataMergeEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

/**
 * Handles importing student/employee record photos from multi-select SAF URIs or a .zip archive,
 * copying them into private app storage keyed by normalized unique ID (case-insensitive).
 */
class PhotoStorageHelper(private val context: Context) {

    private fun photosDir(projectId: String): File =
        File(context.filesDir, "photos/$projectId").apply { mkdirs() }

    suspend fun importMultipleImages(projectId: String, uris: List<Uri>): Result<List<String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = photosDir(projectId)
                val importedKeys = mutableListOf<String>()
                uris.forEach { uri ->
                    val name = queryDisplayName(uri) ?: return@forEach
                    val ext = name.substringAfterLast('.', "jpg").lowercase()
                    if (ext !in setOf("jpg", "jpeg", "png", "webp")) return@forEach
                    val key = DataMergeEngine.normalizePhotoKey(name)
                    if (key.isBlank()) return@forEach
                    val dest = File(dir, "$key.$ext")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(dest).use { output -> input.copyTo(output) }
                    }
                    importedKeys.add(key)
                }
                importedKeys.distinct()
            }
        }

    suspend fun importZip(projectId: String, zipUri: Uri): Result<List<String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val dir = photosDir(projectId)
                val importedKeys = mutableListOf<String>()
                val inputStream = context.contentResolver.openInputStream(zipUri)
                    ?: throw IllegalStateException("Cannot open ZIP file")
                inputStream.use { stream ->
                    ZipInputStream(stream).use { zis ->
                        var entry = zis.nextEntry
                        while (entry != null) {
                            if (!entry.isDirectory) {
                                val ext = entry.name.substringAfterLast('.', "").lowercase()
                                if (ext in setOf("jpg", "jpeg", "png", "webp")) {
                                    val key = DataMergeEngine.normalizePhotoKey(entry.name)
                                    if (key.isNotBlank()) {
                                        val dest = File(dir, "$key.$ext")
                                        FileOutputStream(dest).use { output -> zis.copyTo(output) }
                                        importedKeys.add(key)
                                    }
                                }
                            }
                            entry = zis.nextEntry
                        }
                    }
                }
                importedKeys.distinct()
            }
        }

    suspend fun writeBytesToUri(targetUri: Uri, bytes: ByteArray): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val out = context.contentResolver.openOutputStream(targetUri)
                    ?: throw IllegalStateException("Cannot open destination URI")
                out.use { it.write(bytes) }
            }
        }

    suspend fun readBytesFromUri(sourceUri: Uri): Result<ByteArray> =
        withContext(Dispatchers.IO) {
            runCatching {
                val input = context.contentResolver.openInputStream(sourceUri)
                    ?: throw IllegalStateException("Cannot open source URI")
                input.use { it.readBytes() }
            }
        }

    fun queryDisplayName(uri: Uri): String? =
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
}
