package dev.agentic.workspace

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import androidx.core.content.FileProvider
import dev.agentic.core.network.hub.DiagnosticsArchiveBuilder
import dev.agentic.core.network.jetski.JetskiBundleLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Collects sanitized app, PRoot/backend, memory, and bundle-patch diagnostics into a `.zip` file
 * in `cacheDir/diagnostics/` and launches Android's share chooser via `FileProvider`.
 */
object DiagnosticsShareHelper {

    suspend fun createAndShareDiagnosticsZip(
        context: Context,
        installedBackendVersion: String?,
        targetUpstreamVersion: String,
        releaseChannel: String,
        useQemuArmv80: Boolean,
        prootStdout: String = "",
        prootStderr: String = ""
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val diagDir = File(context.cacheDir, "diagnostics").apply {
                if (!exists()) mkdirs()
                listFiles()?.forEach { old -> runCatching { old.delete() } }
            }
            val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
            val outZip = File(diagDir, "antigravity-diagnostics-$stamp.zip")

            val memInfo = ActivityManager.MemoryInfo().also { info ->
                (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.getMemoryInfo(info)
            }
            val deviceInfo = buildString {
                appendLine("App Version: ${BuildConfig.VERSION_NAME} (versionCode=${BuildConfig.VERSION_CODE}, buildType=${BuildConfig.BUILD_TYPE})")
                appendLine("Package ID: ${context.packageName}")
                appendLine("Commit SHA: ${BuildConfig.GIT_COMMIT_SHA.ifBlank { "unknown" }}")
                appendLine("Release Channel: $releaseChannel")
                appendLine("Backend Version: ${installedBackendVersion ?: "unknown"} (target=$targetUpstreamVersion)")
                appendLine("ARMv8.0 QEMU Mode: $useQemuArmv80")
                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (device=${Build.DEVICE}, product=${Build.PRODUCT})")
                appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                appendLine("ABIs: ${Build.SUPPORTED_ABIS.joinToString(", ")}")
                appendLine("System RAM: avail=${memInfo.availMem / (1024 * 1024)}MB / total=${memInfo.totalMem / (1024 * 1024)}MB (lowMemory=${memInfo.lowMemory})")
            }

            val patchReport = JetskiBundleLoader.lastPatchReport
            val patchInfo = if (patchReport == null) {
                "No bundle patch report recorded yet."
            } else {
                buildString {
                    appendLine("Missing core anchors: ${patchReport.missingCorePatches().ifEmpty { listOf("none") }.joinToString(", ")}")
                    appendLine(patchReport.toString())
                }
            }

            val logcatText = runCatching {
                ProcessBuilder("logcat", "-d", "-t", "400", "--pid=${Process.myPid()}")
                    .redirectErrorStream(true)
                    .start()
                    .inputStream.bufferedReader().readText()
            }.getOrElse { "Unable to read logcat: ${it.message}" }

            val prootLogsText = buildString {
                if (prootStderr.isNotBlank()) {
                    appendLine("=== Live PRoot / language_server STDERR ===")
                    appendLine(prootStderr.takeLast(48 * 1024))
                    appendLine()
                }
                if (prootStdout.isNotBlank()) {
                    appendLine("=== Live PRoot / language_server STDOUT ===")
                    appendLine(prootStdout.takeLast(48 * 1024))
                    appendLine()
                }
                val fileLogs = collectRecentProotLogs(context)
                if (fileLogs.isNotBlank()) {
                    append(fileLogs)
                }
                if (isBlank()) {
                    appendLine("No PRoot/backend output captured yet.")
                }
            }

            DiagnosticsArchiveBuilder.writeDiagnosticsZip(
                outputFile = outZip,
                entries = linkedMapOf(
                    "device_info.txt" to deviceInfo,
                    "bundle_patch_report.txt" to patchInfo,
                    "logcat.txt" to logcatText,
                    "proot_logs.txt" to prootLogsText
                )
            )

            withContext(Dispatchers.Main) {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    outZip
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/zip"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Antigravity Android Diagnostics ($stamp)")
                    clipData = android.content.ClipData.newRawUri("Antigravity Diagnostics", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(shareIntent, "Share Diagnostics (.zip)").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }
            outZip
        }
    }

    private fun collectRecentProotLogs(context: Context): String {
        val logDirs = listOf(
            File(context.filesDir, "rootfs/tmp/gemini_app/antigravity/logs"),
            File(context.filesDir, "rootfs/tmp"),
            File(context.filesDir, "logs")
        )
        val candidates = logDirs
            .filter { it.isDirectory }
            .flatMap { dir ->
                dir.listFiles { f ->
                    f.isFile && (f.name.endsWith(".log", ignoreCase = true) || f.name.endsWith(".txt", ignoreCase = true))
                }?.toList().orEmpty()
            }
            .sortedByDescending { it.lastModified() }
            .take(4)

        if (candidates.isEmpty()) return "No PRoot log files found."

        return buildString {
            for (f in candidates) {
                appendLine("=== ${f.name} (${f.length()} bytes) ===")
                val tail = runCatching {
                    val maxBytes = 64 * 1024L
                    java.io.RandomAccessFile(f, "r").use { raf ->
                        val len = raf.length()
                        val start = (len - maxBytes).coerceAtLeast(0L)
                        raf.seek(start)
                        val count = (len - start).toInt()
                        val buf = ByteArray(count)
                        raf.readFully(buf)
                        String(buf, Charsets.UTF_8)
                    }
                }.getOrElse { "Error reading ${f.name}: ${it.message}" }
                appendLine(tail)
                appendLine()
            }
        }
    }
}
