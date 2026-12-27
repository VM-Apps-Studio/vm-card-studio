package com.vmapps.cardstudio.core.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.vmapps.cardstudio.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class RemoteUpdateInfo(
    val versionName: String,
    val versionCode: Int,
    val apkUrl: String,
    val changelog: String
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data class UpToDate(val currentVersionName: String, val currentVersionCode: Int) : UpdateUiState
    data class UpdateAvailable(val info: RemoteUpdateInfo, val isCached: Boolean) : UpdateUiState
    data class Downloading(
        val info: RemoteUpdateInfo,
        val progressPercent: Int,
        val downloadedBytes: Long = 0L,
        val totalBytes: Long = 0L
    ) : UpdateUiState
    data class Error(val message: String) : UpdateUiState
}

/**
 * Conflict-free VM App Auto-Updater:
 * 1) Fetches versions.json from VM-Apps-Studio/vm-app-releases with cache-busting.
 * 2) Supports flexible schema keys and reports missing app entry clearly (never fakes UpToDate).
 * 3) Downloads atomically (.part -> verified .apk via getPackageArchiveInfo()) with live MB progress & cancel.
 * 4) Persists pending APK path in SharedPreferences and auto-launches in onResume().
 * 5) Never dismisses dialog when opening Unknown App Sources permission settings.
 */
class AppUpdateManager(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val state: StateFlow<UpdateUiState> = _state.asStateFlow()

    @Volatile
    private var downloadCancelled = false

    private val updatesDir: File
        get() = File(context.cacheDir, "updates").apply { mkdirs() }

    private fun apkFileFor(info: RemoteUpdateInfo): File =
        File(updatesDir, "${APP_KEY}-v${info.versionName}-b${info.versionCode}.apk")

    private fun isValidApk(file: File): Boolean {
        if (!file.exists() || file.length() < 10_000L) return false
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageArchiveInfo(
                    file.absolutePath,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageArchiveInfo(file.absolutePath, 0)
            }
            info != null
        } catch (_: Exception) {
            false
        }
    }

    @Volatile
    private var silentCheckInFlight = false

    suspend fun checkForUpdate(silentIfUpToDate: Boolean) {
        if (_state.value is UpdateUiState.Checking || _state.value is UpdateUiState.Downloading || silentCheckInFlight) return
        if (silentIfUpToDate) {
            // Stay silently in Idle on launch check so no update dialog ever flashes.
            silentCheckInFlight = true
        } else {
            _state.value = UpdateUiState.Checking
        }

        val result = withContext(Dispatchers.IO) {
            runCatching {
                val bustUrl = "$VERSIONS_JSON_URL?t=${System.currentTimeMillis()}"
                val conn = (URL(bustUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 8000
                    requestMethod = "GET"
                    useCaches = false
                    setRequestProperty("Cache-Control", "no-cache, no-store, must-revalidate")
                    setRequestProperty("Pragma", "no-cache")
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    throw IllegalStateException("HTTP $code")
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                conn.disconnect()
                parseVersionInfo(body)
            }
        }

        silentCheckInFlight = false
        result.onSuccess { info ->
            when {
                info == null -> {
                    clearPendingApk()
                    _state.value = if (silentIfUpToDate) {
                        UpdateUiState.Idle
                    } else {
                        UpdateUiState.Error("Entry '$APP_KEY' not found in versions.json")
                    }
                }
                info.versionCode <= BuildConfig.VERSION_CODE -> {
                    clearPendingApk()
                    _state.value = if (silentIfUpToDate) {
                        UpdateUiState.Idle
                    } else {
                        UpdateUiState.UpToDate(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
                    }
                }
                else -> {
                    val cached = isValidApk(apkFileFor(info))
                    _state.value = UpdateUiState.UpdateAvailable(info, isCached = cached)
                }
            }
        }.onFailure { err ->
            _state.value = if (silentIfUpToDate) {
                UpdateUiState.Idle
            } else {
                UpdateUiState.Error(err.message ?: "Network error")
            }
        }
    }

    private fun parseVersionInfo(rawJson: String): RemoteUpdateInfo? {
        val root = JSONObject(rawJson)
        val appObj = root.optJSONObject(APP_KEY)
            ?: root.optJSONObject("apps")?.optJSONObject(APP_KEY)
            ?: return null

        val versionName = listOf("versionName", "version_name", "version", "latestVersion")
            .firstNotNullOfOrNull { key -> appObj.optString(key, "").takeIf { it.isNotBlank() } }
            ?: ""

        val versionCode = listOf("versionCode", "version_code", "build", "buildNumber", "latestBuild")
            .firstNotNullOfOrNull { key ->
                when (val v = appObj.opt(key)) {
                    is Number -> v.toInt().takeIf { it > 0 }
                    is String -> v.trim().toIntOrNull()?.takeIf { it > 0 }
                    else -> null
                }
            } ?: 0

        val apkUrl = listOf("apkUrl", "apk_url", "downloadUrl", "download_url", "url")
            .firstNotNullOfOrNull { key -> appObj.optString(key, "").takeIf { it.isNotBlank() } }
            ?: ""

        val changelog = listOf("changelog", "notes", "releaseNotes", "release_notes")
            .firstNotNullOfOrNull { key -> appObj.optString(key, "").takeIf { it.isNotBlank() } }
            ?: ""

        if (apkUrl.isBlank() || versionCode <= 0) return null
        return RemoteUpdateInfo(
            versionName = versionName.ifBlank { versionCode.toString() },
            versionCode = versionCode,
            apkUrl = apkUrl,
            changelog = changelog
        )
    }

    fun cancelDownload() {
        downloadCancelled = true
    }

    suspend fun downloadAndInstall(info: RemoteUpdateInfo) {
        val finalFile = apkFileFor(info)
        if (isValidApk(finalFile)) {
            savePendingApk(finalFile.absolutePath, info.versionCode)
            _state.value = UpdateUiState.Idle
            launchInstallOrPermission(finalFile)
            return
        }

        downloadCancelled = false
        val partFile = File(updatesDir, "${finalFile.name}.part")
        _state.value = UpdateUiState.Downloading(info, 0, 0L, 0L)

        val dlResult = withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(info.apkUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 30000
                    instanceFollowRedirects = true
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    throw IllegalStateException("Download HTTP $code")
                }
                val total = conn.contentLengthLong.coerceAtLeast(0L)
                var downloaded = 0L
                conn.inputStream.use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buf = ByteArray(16 * 1024)
                        var read: Int
                        var lastEmitMs = 0L
                        while (input.read(buf).also { read = it } != -1) {
                            if (downloadCancelled) {
                                throw InterruptedException("CANCELLED")
                            }
                            output.write(buf, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmitMs >= 100L || (total > 0L && downloaded >= total)) {
                                lastEmitMs = now
                                val pct = if (total > 0L) {
                                    ((downloaded * 100L) / total).toInt().coerceIn(0, 100)
                                } else 0
                                _state.value = UpdateUiState.Downloading(info, pct, downloaded, total)
                            }
                        }
                        output.flush()
                    }
                }
                conn.disconnect()

                if (!isValidApk(partFile)) {
                    partFile.delete()
                    throw IllegalStateException("Invalid APK archive")
                }
                if (finalFile.exists()) finalFile.delete()
                if (!partFile.renameTo(finalFile)) {
                    throw IllegalStateException("Could not finalize APK")
                }
                finalFile
            }
        }

        dlResult.onSuccess { apk ->
            savePendingApk(apk.absolutePath, info.versionCode)
            _state.value = UpdateUiState.Idle
            launchInstallOrPermission(apk)
        }.onFailure { err ->
            partFile.delete()
            if (err is InterruptedException || downloadCancelled) {
                _state.value = UpdateUiState.UpdateAvailable(info, isCached = false)
            } else {
                _state.value = UpdateUiState.Error(err.message ?: "Download failed")
            }
        }
    }

    fun onResumeCheckPendingInstall() {
        val pendingPath = prefs.getString(KEY_PENDING_APK_PATH, null) ?: return
        val pendingCode = prefs.getInt(KEY_PENDING_VERSION_CODE, 0)
        if (pendingCode <= BuildConfig.VERSION_CODE) {
            clearPendingApk()
            return
        }
        val file = File(pendingPath)
        if (!isValidApk(file)) {
            clearPendingApk()
            return
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()) {
            clearPendingApk()
            startInstallerIntent(file)
        }
    }

    private fun launchInstallOrPermission(apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return
        }
        clearPendingApk()
        startInstallerIntent(apkFile)
    }

    private fun startInstallerIntent(apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }

    private fun savePendingApk(path: String, versionCode: Int) {
        prefs.edit()
            .putString(KEY_PENDING_APK_PATH, path)
            .putInt(KEY_PENDING_VERSION_CODE, versionCode)
            .apply()
    }

    private fun clearPendingApk() {
        prefs.edit()
            .remove(KEY_PENDING_APK_PATH)
            .remove(KEY_PENDING_VERSION_CODE)
            .apply()
    }

    fun dismiss() {
        _state.value = UpdateUiState.Idle
    }

    companion object {
        private const val PREFS_NAME = "vm_update_prefs"
        private const val KEY_PENDING_APK_PATH = "pending_apk_path"
        private const val KEY_PENDING_VERSION_CODE = "pending_version_code"
        const val APP_KEY = "vm-card-studio"
        const val VERSIONS_JSON_URL =
            "https://raw.githubusercontent.com/VM-Apps-Studio/vm-app-releases/main/versions.json"
    }
}
