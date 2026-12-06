package com.colourmaster.shahid.free.core.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.colourmaster.shahid.free.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

@Serializable
data class GitHubReleaseDto(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("name") val name: String = "",
    @SerialName("body") val body: String = "",
    @SerialName("draft") val draft: Boolean = false,
    @SerialName("prerelease") val prerelease: Boolean = false,
    @SerialName("published_at") val publishedAt: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    @SerialName("assets") val assets: List<GitHubAssetDto> = emptyList()
)

@Serializable
data class GitHubAssetDto(
    @SerialName("name") val name: String = "",
    @SerialName("size") val size: Long = 0L,
    @SerialName("browser_download_url") val browserDownloadUrl: String = "",
    @SerialName("content_type") val contentType: String = ""
)

data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val title: String,
    val releaseNotes: String,
    val apkName: String,
    val apkUrl: String,
    val apkSizeBytes: Long,
    val publishedAt: String,
    val htmlUrl: String
)

sealed interface AppUpdateState {
    data object Idle : AppUpdateState
    data object Checking : AppUpdateState
    data object UpToDate : AppUpdateState
    data class Available(val release: ReleaseInfo) : AppUpdateState
    data class Downloading(
        val release: ReleaseInfo,
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val speedBytesPerSec: Long
    ) : AppUpdateState
    data class Downloaded(
        val release: ReleaseInfo,
        val apkFile: File,
        val needsInstallPermission: Boolean = false
    ) : AppUpdateState
    data class Error(
        val message: String,
        val release: ReleaseInfo? = null
    ) : AppUpdateState
}

class AppUpdateManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json { ignoreUnknownKeys = true }

    private val _state = MutableStateFlow<AppUpdateState>(AppUpdateState.Idle)
    val state: StateFlow<AppUpdateState> = _state.asStateFlow()

    private var checkJob: Job? = null
    private var downloadJob: Job? = null
    private var hasCheckedOnLaunch = false

    fun checkOnAppLaunch() {
        if (hasCheckedOnLaunch) return
        hasCheckedOnLaunch = true
        checkForUpdates(manual = false)
    }

    fun checkForUpdates(manual: Boolean = false) {
        val current = _state.value
        if (current is AppUpdateState.Downloading || current is AppUpdateState.Downloaded) return
        if (checkJob?.isActive == true) return

        checkJob = scope.launch {
            if (manual) {
                _state.value = AppUpdateState.Checking
            }
            val result = fetchLatestRelease()
            result.fold(
                onSuccess = { release ->
                    if (release != null && isNewerVersion(release.tagName, BuildConfig.VERSION_NAME)) {
                        val existingApk = findCachedApk(release)
                        if (existingApk != null) {
                            _state.value = AppUpdateState.Downloaded(
                                release = release,
                                apkFile = existingApk,
                                needsInstallPermission = !canInstallPackages()
                            )
                        } else {
                            _state.value = AppUpdateState.Available(release)
                        }
                    } else {
                        _state.value = if (manual) AppUpdateState.UpToDate else AppUpdateState.Idle
                    }
                },
                onFailure = { err ->
                    if (manual) {
                        _state.value = AppUpdateState.Error(
                            message = err.message ?: "Unable to check for updates. Check your internet connection.",
                            release = null
                        )
                    } else {
                        // Fail silently on launch if offline or no release published yet
                        _state.value = AppUpdateState.Idle
                    }
                }
            )
        }
    }

    fun startDownload(release: ReleaseInfo) {
        if (downloadJob?.isActive == true) return
        downloadJob = scope.launch {
            try {
                _state.value = AppUpdateState.Downloading(
                    release = release,
                    progress = 0f,
                    downloadedBytes = 0L,
                    totalBytes = release.apkSizeBytes,
                    speedBytesPerSec = 0L
                )

                val updatesDir = getUpdatesDir()
                updatesDir.mkdirs()
                val safeTag = release.versionName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
                val finalFile = File(updatesDir, "ColourMaster-v$safeTag.apk")
                val tempFile = File(updatesDir, "ColourMaster-v$safeTag.apk.part")
                if (tempFile.exists()) tempFile.delete()

                // Clean up older APK files
                updatesDir.listFiles()?.forEach { old ->
                    if (old.name.endsWith(".apk") && old != finalFile) {
                        old.delete()
                    }
                }

                val conn = openConnectionFollowingRedirects(release.apkUrl)
                val responseCode = conn.responseCode
                if (responseCode !in 200..299) {
                    conn.disconnect()
                    _state.value = AppUpdateState.Error(
                        message = "Download failed (HTTP $responseCode). Please retry.",
                        release = release
                    )
                    return@launch
                }

                val totalBytes = conn.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
                var downloaded = 0L
                var lastTickTime = System.currentTimeMillis()
                var lastTickBytes = 0L
                var currentSpeed = 0L

                BufferedInputStream(conn.inputStream, 16 * 1024).use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read

                            val now = System.currentTimeMillis()
                            val elapsedMs = now - lastTickTime
                            if (elapsedMs >= 160L || downloaded == totalBytes) {
                                if (elapsedMs > 0L) {
                                    val deltaBytes = downloaded - lastTickBytes
                                    currentSpeed = (deltaBytes * 1000L) / elapsedMs
                                }
                                lastTickTime = now
                                lastTickBytes = downloaded

                                val pct = if (totalBytes > 0L) {
                                    (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                                _state.value = AppUpdateState.Downloading(
                                    release = release,
                                    progress = pct,
                                    downloadedBytes = downloaded,
                                    totalBytes = totalBytes,
                                    speedBytesPerSec = currentSpeed
                                )
                            }
                        }
                        output.flush()
                    }
                }
                conn.disconnect()

                if (finalFile.exists()) finalFile.delete()
                if (!tempFile.renameTo(finalFile)) {
                    tempFile.copyTo(finalFile, overwrite = true)
                    tempFile.delete()
                }

                _state.value = AppUpdateState.Downloaded(
                    release = release,
                    apkFile = finalFile,
                    needsInstallPermission = !canInstallPackages()
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                _state.value = AppUpdateState.Error(
                    message = t.message ?: "Download interrupted. Please check your connection.",
                    release = release
                )
            }
        }
    }

    fun cancelDownload() {
        val current = _state.value
        downloadJob?.cancel()
        downloadJob = null
        if (current is AppUpdateState.Downloading) {
            _state.value = AppUpdateState.Available(current.release)
        }
    }

    fun dismissNonForcedState() {
        val current = _state.value
        if (current is AppUpdateState.UpToDate || (current is AppUpdateState.Error && current.release == null)) {
            _state.value = AppUpdateState.Idle
        }
    }

    fun refreshInstallPermissionState() {
        val current = _state.value
        if (current is AppUpdateState.Downloaded) {
            _state.value = current.copy(needsInstallPermission = !canInstallPackages())
        }
    }

    fun installDownloadedApk(activityContext: Context): Boolean {
        val current = _state.value as? AppUpdateState.Downloaded ?: return false
        if (!canInstallPackages()) {
            _state.value = current.copy(needsInstallPermission = true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${activityContext.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                activityContext.startActivity(intent)
            }
            return false
        }

        val uri = FileProvider.getUriForFile(
            activityContext,
            "${activityContext.packageName}.fileprovider",
            current.apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        activityContext.startActivity(installIntent)
        return true
    }

    private fun canInstallPackages(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    private fun getUpdatesDir(): File {
        return context.getExternalFilesDir("updates") ?: File(context.filesDir, "updates")
    }

    private fun findCachedApk(release: ReleaseInfo): File? {
        val safeTag = release.versionName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val file = File(getUpdatesDir(), "ColourMaster-v$safeTag.apk")
        return if (file.exists() && file.length() > 1024L &&
            (release.apkSizeBytes <= 0L || file.length() == release.apkSizeBytes)
        ) {
            file
        } else {
            null
        }
    }

    private suspend fun fetchLatestRelease(): Result<ReleaseInfo?> = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 15_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "ColourMaster-Android/${BuildConfig.VERSION_NAME}")
            }
            try {
                val code = conn.responseCode
                if (code == 404) {
                    // No published GitHub Release yet
                    return@runCatching null
                }
                if (code !in 200..299) {
                    throw IllegalStateException("GitHub API error ($code)")
                }
                val bodyText = conn.inputStream.bufferedReader().use { it.readText() }
                val dto = json.decodeFromString<GitHubReleaseDto>(bodyText)
                if (dto.draft || dto.prerelease) return@runCatching null

                val apkAsset = dto.assets.firstOrNull {
                    it.name.endsWith(".apk", ignoreCase = true) && it.name.contains("release", ignoreCase = true)
                } ?: dto.assets.firstOrNull {
                    it.name.endsWith(".apk", ignoreCase = true)
                } ?: return@runCatching null

                val cleanVer = normalizeVersion(dto.tagName)
                ReleaseInfo(
                    tagName = dto.tagName,
                    versionName = cleanVer,
                    title = dto.name.ifBlank { "Colour Master v$cleanVer" },
                    releaseNotes = dto.body.ifBlank { "Performance improvements, bug fixes, and new visual polish." },
                    apkName = apkAsset.name,
                    apkUrl = apkAsset.browserDownloadUrl,
                    apkSizeBytes = apkAsset.size,
                    publishedAt = dto.publishedAt,
                    htmlUrl = dto.htmlUrl
                )
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun openConnectionFollowingRedirects(urlString: String): HttpURLConnection {
        var currentUrl = urlString
        var redirects = 0
        while (redirects < 6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "ColourMaster-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                code == HttpURLConnection.HTTP_MOVED_TEMP ||
                code == HttpURLConnection.HTTP_SEE_OTHER ||
                code == 307 ||
                code == 308
            ) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Redirect location missing")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
                redirects++
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects while downloading APK")
    }

    companion object {
        const val GITHUB_OWNER = "mdshahiid09-bit"
        const val GITHUB_REPO = "ColourMaster"
        const val LATEST_RELEASE_API =
            "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"

        fun normalizeVersion(raw: String): String {
            return raw.trim().removePrefix("v").removePrefix("V")
        }

        fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
            val remoteParts = parseNumericParts(remoteTag)
            val currentParts = parseNumericParts(currentVersion)
            val maxLen = maxOf(remoteParts.size, currentParts.size)
            for (i in 0 until maxLen) {
                val r = remoteParts.getOrElse(i) { 0 }
                val c = currentParts.getOrElse(i) { 0 }
                if (r > c) return true
                if (r < c) return false
            }
            return false
        }

        private fun parseNumericParts(version: String): List<Int> {
            val cleaned = normalizeVersion(version)
                .substringBefore("-")
                .substringBefore("+")
            return cleaned.split(".")
                .map { segment -> segment.takeWhile { it.isDigit() }.toIntOrNull() ?: 0 }
                .ifEmpty { listOf(0) }
        }
    }
}
