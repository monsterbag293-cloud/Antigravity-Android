package dev.agentic.workspace.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import dev.agentic.core.designsystem.AntigravityModalDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

enum class ReleaseChannel(val prefValue: String, val label: String) {
    STABLE("stable", "Stable"),
    NIGHTLY("nightly", "Nightly");

    companion object {
        fun defaultForBuild(): ReleaseChannel =
            if (dev.agentic.workspace.BuildConfig.BUILD_TYPE.equals("nightly", ignoreCase = true)) {
                NIGHTLY
            } else {
                STABLE
            }

        fun fromPref(value: String?): ReleaseChannel =
            entries.firstOrNull { it.prefValue.equals(value, ignoreCase = true) } ?: defaultForBuild()
    }
}

data class GitHubReleaseUpdate(
    val buildId: String,
    val channel: ReleaseChannel,
    val tagName: String,
    val title: String,
    val body: String,
    val apkUrl: String,
    val apkName: String,
    val sizeBytes: Long,
    val sha256: String? = null,
    val commitSha: String? = null,
    val versionCode: Int? = null
)

object AppReleaseUpdater {
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/monsterbag293-cloud/Antigravity-Android/releases/latest"
    private const val NIGHTLY_METADATA_URL =
        "https://github.com/monsterbag293-cloud/Antigravity-Android/releases/download/nightly/nightly.json"
    private const val PREF_FILE = "host_settings"
    private const val KEY_SKIPPED_BUILD_ID = "skipped_update_build_id"
    private const val KEY_INSTALLED_NIGHTLY_COMMIT = "installed_nightly_commit_sha"

    private fun getInstalledNightlyCommit(context: Context): String? =
        context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
            .getString(KEY_INSTALLED_NIGHTLY_COMMIT, null)
            ?.trim()
            ?.takeIf { it.isNotBlank() }

    private fun markNightlyCommitInstalled(context: Context, commitSha: String) {
        context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_INSTALLED_NIGHTLY_COMMIT, commitSha.trim())
            .apply()
    }

    fun getSkippedBuildId(context: Context): String? =
        context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
            .getString(KEY_SKIPPED_BUILD_ID, null)
            ?.takeIf { it.isNotBlank() }

    fun skipBuild(context: Context, buildId: String) {
        context.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SKIPPED_BUILD_ID, buildId)
            .apply()
    }

    suspend fun checkForUpdate(
        context: Context,
        channel: ReleaseChannel,
        overrideCurrentVersion: String? = null,
        ignoreSkipped: Boolean = false
    ): GitHubReleaseUpdate? {
        val update = when (channel) {
            ReleaseChannel.STABLE -> checkForLatestStableRelease(context, overrideCurrentVersion)
            ReleaseChannel.NIGHTLY -> checkForLatestNightlyRelease(context, overrideCurrentVersion)
        } ?: return null

        if (!ignoreSkipped && getSkippedBuildId(context) == update.buildId) {
            return null
        }
        return update
    }

    suspend fun checkForLatestStableRelease(
        context: Context,
        overrideCurrentVersion: String? = null
    ): GitHubReleaseUpdate? = withContext(Dispatchers.IO) {
        runCatching {
            val currentVersion = overrideCurrentVersion?.takeIf { it.isNotBlank() } ?: runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
            }.getOrDefault("")
            if (currentVersion.isBlank()) return@runCatching null

            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Antigravity-Android/$currentVersion")
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val payload = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(payload)

            if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) {
                return@runCatching null
            }

            val tag = json.optString("tag_name", "").trim()
            if (tag.isBlank() || compareSemver(tag, currentVersion) <= 0) {
                return@runCatching null
            }

            val assets = json.optJSONArray("assets") ?: return@runCatching null
            var apkUrl = ""
            var apkName = ""
            var sizeBytes = 0L
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name", "")
                val dl = asset.optString("browser_download_url", "")
                if (name.endsWith(".apk", ignoreCase = true) && dl.startsWith("https://")) {
                    apkName = name
                    apkUrl = dl
                    sizeBytes = asset.optLong("size", 0L)
                    break
                }
            }
            if (apkUrl.isBlank()) return@runCatching null

            val body = json.optString("body", "").trim()
            val sha256 = Regex("(?i)sha-?256[^0-9a-f]*([0-9a-f]{64})")
                .find(body)
                ?.groupValues
                ?.getOrNull(1)
                ?.lowercase()

            GitHubReleaseUpdate(
                buildId = "stable:$tag",
                channel = ReleaseChannel.STABLE,
                tagName = tag,
                title = json.optString("name", tag).ifBlank { tag },
                body = body,
                apkUrl = apkUrl,
                apkName = apkName.ifBlank { "antigravity-$tag.apk" },
                sizeBytes = sizeBytes,
                sha256 = sha256
            )
        }.getOrNull()
    }

    suspend fun checkForLatestNightlyRelease(
        context: Context,
        overrideCurrentVersion: String? = null
    ): GitHubReleaseUpdate? = withContext(Dispatchers.IO) {
        runCatching {
            val pkgInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val currentVersionName = overrideCurrentVersion?.takeIf { it.isNotBlank() }
                ?: pkgInfo.versionName.orEmpty()
            val currentVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode
            }

            val conn = (URL(NIGHTLY_METADATA_URL).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", "Antigravity-Android/$currentVersionName")
            }
            if (conn.responseCode !in 200..299) return@runCatching null
            val payload = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(payload)

            val commitSha = json.optString("commitSha", "").trim()
            val shortSha = json.optString("shortSha", commitSha.take(7)).trim()
            val remoteVersionCode = json.optInt("versionCode", 0)
            val remoteVersionName = json.optString("versionName", "nightly").trim()
            val sha256 = json.optString("sha256", "").trim().lowercase().takeIf { it.length == 64 }
            val apkUrl = json.optString("apkUrl", "").trim()
            val apkName = json.optString("apkName", "antigravity-nightly-$shortSha.apk").trim()
            val sizeBytes = json.optLong("sizeBytes", 0L)
            val builtAt = json.optString("builtAt", "").trim()

            if (!apkUrl.startsWith("https://") || commitSha.isBlank()) return@runCatching null
            if (overrideCurrentVersion == null) {
                if (remoteVersionCode > 0 && remoteVersionCode < currentVersionCode) {
                    return@runCatching null
                }
                val currentCommitSha = dev.agentic.workspace.BuildConfig.GIT_COMMIT_SHA.trim()
                if (currentCommitSha.isNotBlank() && commitSha.equals(currentCommitSha, ignoreCase = true)) {
                    return@runCatching null
                }
                val installedCommitSha = getInstalledNightlyCommit(context)
                if (installedCommitSha != null && commitSha.equals(installedCommitSha, ignoreCase = true)) {
                    return@runCatching null
                }
            }

            val changelog = json.optString("changelog", "").trim()
            val bodyText = buildString {
                if (builtAt.isNotBlank()) append("Built at ").append(builtAt) else append("Automated nightly build")
                if (changelog.isNotBlank()) {
                    append("\n\nRecent changes:\n").append(changelog)
                }
            }
            val label = if (shortSha.isNotBlank()) "Nightly · $shortSha" else "Nightly"
            GitHubReleaseUpdate(
                buildId = "nightly:$commitSha",
                channel = ReleaseChannel.NIGHTLY,
                tagName = label,
                title = "$remoteVersionName ($shortSha)",
                body = bodyText,
                apkUrl = apkUrl,
                apkName = apkName,
                sizeBytes = sizeBytes,
                sha256 = sha256,
                commitSha = commitSha,
                versionCode = remoteVersionCode
            )
        }.getOrNull()
    }

    suspend fun downloadAndLaunchInstaller(
        context: Context,
        update: GitHubReleaseUpdate,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply {
                if (!exists()) mkdirs()
                listFiles()?.forEach { old -> runCatching { old.delete() } }
            }
            val safeName = update.apkName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val destFile = File(updatesDir, safeName)

            val conn = (URL(update.apkUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 15000
                readTimeout = 30000
                setRequestProperty("User-Agent", "Antigravity-Android")
            }
            if (conn.responseCode !in 200..299) {
                throw IllegalStateException("Download failed (HTTP ${conn.responseCode})")
            }

            val digest = MessageDigest.getInstance("SHA-256")
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: update.sizeBytes
            var downloaded = 0L
            conn.inputStream.use { input ->
                destFile.outputStream().use { out ->
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        out.write(buf, 0, read)
                        digest.update(buf, 0, read)
                        downloaded += read
                        if (total > 0) {
                            onProgress(((downloaded * 100L) / total).toInt().coerceIn(0, 100))
                        }
                    }
                }
            }

            val expectedSha = update.sha256?.lowercase()
            if (!expectedSha.isNullOrBlank()) {
                val actualSha = digest.digest().joinToString("") { "%02x".format(it) }
                if (actualSha != expectedSha) {
                    runCatching { destFile.delete() }
                    throw IllegalStateException("SHA-256 verification failed. Update aborted.")
                }
            }

            onProgress(100)

            if (update.channel == ReleaseChannel.NIGHTLY && !update.commitSha.isNullOrBlank()) {
                markNightlyCommitInstalled(context, update.commitSha)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                withContext(Dispatchers.Main) {
                    val permIntent = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${context.packageName}")
                    ).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(permIntent)
                }
                throw IllegalStateException("Allow 'Install unknown apps' in Android Settings, then tap Update again.")
            }

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                destFile
            )
            withContext(Dispatchers.Main) {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    throw IllegalStateException(
                        "Android blocked opening the installer (${e.message}). You can install via ADB or enable unverified sideloading."
                    )
                }
            }
        }
    }

    private fun compareSemver(a: String, b: String): Int {
        fun parse(v: String): List<Int> = v.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .split(".")
            .map { it.toIntOrNull() ?: 0 }

        val pa = parse(a)
        val pb = parse(b)
        val n = maxOf(pa.size, pb.size)
        for (i in 0 until n) {
            val va = pa.getOrElse(i) { 0 }
            val vb = pb.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }
}

@Composable
fun AppUpdateAvailableDialog(
    update: GitHubReleaseUpdate,
    isDownloading: Boolean,
    downloadProgress: Int,
    errorMessage: String?,
    onUpdateLater: () -> Unit,
    onSkipBuild: () -> Unit,
    onUpdateNow: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val channelSummary = if (update.channel == ReleaseChannel.NIGHTLY) {
        "A new Nightly build (${update.title}) is available with SHA-256 verification."
    } else {
        "A new Antigravity Mobile release (${update.title}) is ready on GitHub."
    }

    AntigravityModalDialog(
        title = "Update Available",
        message = channelSummary,
        icon = Icons.Default.SystemUpdateAlt,
        badgeText = update.tagName,
        primaryButtonText = if (isDownloading) "Downloading..." else "Update",
        onPrimaryClick = onUpdateNow,
        dismissButtonText = "Later",
        onDismissClick = onUpdateLater,
        tertiaryButtonText = "Skip this build",
        onTertiaryClick = onSkipBuild,
        primaryEnabled = !isDownloading,
        dismissEnabled = !isDownloading,
        dismissOnBackPressAndOutside = !isDownloading
    ) {
        if (isDownloading) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Spacer(modifier = Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { (downloadProgress.coerceIn(0, 100)) / 100f },
                    color = colorScheme.primary,
                    trackColor = colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
                Text(
                    text = "Downloading & verifying APK... $downloadProgress%",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurface.copy(alpha = 0.65f)
                )
            }
        }
        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.error
            )
        }
    }
}
