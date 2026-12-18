package dev.agentic.core.network.hub

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.ZipFile

class DiagnosticsArchiveBuilderTest {

    @Test
    fun `sanitizeDiagnosticText scrubs API keys, OAuth tokens, and emails`() {
        val raw = """
            user=bean@example.com
            key=AIzaSyDummySecretKey1234567890abcdef
            gh=ghp_1234567890abcdef1234567890
            oauth=ya29.a0AfH6SMBxDummyTokenValue12345
            auth=Authorization: Bearer super_secret_token_value_123
            safe=Android 16 Pixel 10a
        """.trimIndent()

        val cleaned = DiagnosticsArchiveBuilder.sanitizeDiagnosticText(raw)
        assertFalse(cleaned.contains("bean@example.com"))
        assertFalse(cleaned.contains("AIzaSyDummySecretKey"))
        assertFalse(cleaned.contains("ghp_1234567890"))
        assertFalse(cleaned.contains("ya29.a0AfH6"))
        assertFalse(cleaned.contains("super_secret_token_value_123"))
        assertTrue(cleaned.contains("[REDACTED_EMAIL]"))
        assertTrue(cleaned.contains("[REDACTED_API_KEY]"))
        assertTrue(cleaned.contains("[REDACTED_TOKEN]"))
        assertTrue(cleaned.contains("Android 16 Pixel 10a"))
    }

    @Test
    fun `writeDiagnosticsZip creates readable sanitized zip entries`() {
        val out = File.createTempFile("diag-test-", ".zip")
        try {
            DiagnosticsArchiveBuilder.writeDiagnosticsZip(
                outputFile = out,
                entries = linkedMapOf(
                    "device_info.txt" to "Model: Pixel 10a\nEmail: test@gmail.com",
                    "logcat.txt" to "token=ghp_abcdefghijklmnop1234"
                )
            )
            assertTrue(out.length() > 0L)
            ZipFile(out).use { zip ->
                val dev = zip.getInputStream(zip.getEntry("device_info.txt")).bufferedReader().readText()
                val log = zip.getInputStream(zip.getEntry("logcat.txt")).bufferedReader().readText()
                assertTrue(dev.contains("Model: Pixel 10a"))
                assertTrue(dev.contains("[REDACTED_EMAIL]"))
                assertFalse(dev.contains("test@gmail.com"))
                assertTrue(log.contains("[REDACTED_TOKEN]"))
                assertFalse(log.contains("ghp_"))
            }
        } finally {
            out.delete()
        }
    }
}
