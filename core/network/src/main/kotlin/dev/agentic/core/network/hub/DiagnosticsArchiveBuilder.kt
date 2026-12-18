package dev.agentic.core.network.hub

import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Builds sanitized diagnostic `.zip` archives for bug reports, scrubbing API keys, OAuth tokens,
 * and email addresses before anything leaves the device.
 */
object DiagnosticsArchiveBuilder {
    private val GEMINI_API_KEY_RE = Regex("""AIza[0-9A-Za-z_-]{20,}""")
    private val TOKEN_RE = Regex(
        """(ya29\.[0-9A-Za-z_.-]+|ghp_[0-9A-Za-z]{16,}|gho_[0-9A-Za-z]{16,}|github_pat_[0-9A-Za-z_]{20,}|glpat-[0-9A-Za-z_-]{16,}|Bearer\s+[A-Za-z0-9._~+/=-]{16,})"""
    )
    private val EMAIL_RE = Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""")

    fun sanitizeDiagnosticText(raw: String): String {
        if (raw.isEmpty()) return ""
        return raw
            .replace(GEMINI_API_KEY_RE, "[REDACTED_API_KEY]")
            .replace(TOKEN_RE, "[REDACTED_TOKEN]")
            .replace(EMAIL_RE, "[REDACTED_EMAIL]")
    }

    fun writeDiagnosticsZip(outputFile: File, entries: Map<String, String>) {
        outputFile.parentFile?.mkdirs()
        ZipOutputStream(FileOutputStream(outputFile)).use { zip ->
            for ((name, content) in entries) {
                val safeName = name.trimStart('/').ifBlank { "diagnostics.txt" }
                zip.putNextEntry(ZipEntry(safeName))
                zip.write(sanitizeDiagnosticText(content).toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
    }
}
