package com.lumi.joy.sandbox

/**
 * Ported from LUMI-DESKTOP StaticSecurityScanner.
 * Analyzes synthesized game HTML/JS payloads for malicious vectors,
 * unauthorized outbound data exfiltration, DOM injection, or infinite loops before execution.
 */
class StaticSecurityScanner {

    private val forbiddenPatterns = listOf(
        Regex("""(?i)\bfetch\s*\("""),
        Regex("""(?i)\bXMLHttpRequest\b"""),
        Regex("""(?i)\bWebSocket\b"""),
        Regex("""(?i)\bnavigator\.sendBeacon\b"""),
        Regex("""(?i)\bdocument\.cookie\b"""),
        Regex("""(?i)\beval\s*\("""),
        Regex("""(?i)\bnew\s+Function\s*\("""),
        Regex("""(?i)\bdocument\.write\s*\("""),
        Regex("""(?i)<\s*iframe\b"""),
        Regex("""(?i)\bimportScripts\s*\("""),
        Regex("""(?i)\blocalStorage\.clear\s*\("""),
        Regex("""(?i)\bwindow\.open\s*\(""")
    )

    data class ScanResult(
        val isClean: Boolean,
        val detectedViolations: List<String>
    )

    /**
     * Scans synthesized code payload. Returns ScanResult.
     */
    fun scan(codePayload: String): ScanResult {
        val violations = mutableListOf<String>()

        for (pattern in forbiddenPatterns) {
            val match = pattern.find(codePayload)
            if (match != null) {
                violations.add("Security Warning: Forbidden pattern detected: '${match.value.trim()}'")
            }
        }

        // Check for infinite non-frame while loops (e.g. while(true) without requestAnimationFrame)
        if (codePayload.contains("while(true)") || codePayload.contains("while (true)")) {
            if (!codePayload.contains("requestAnimationFrame")) {
                violations.add("Determinism Warning: Potentially blocking 'while(true)' loop detected without animation frame throttling")
            }
        }

        return ScanResult(
            isClean = violations.isEmpty(),
            detectedViolations = violations
        )
    }

    /**
     * Sanitizes and scrubs any hazardous code artifacts.
     */
    fun sanitize(codePayload: String): String {
        var sanitized = codePayload
        sanitized = sanitized.replace(Regex("""(?i)\bdocument\.cookie\b"""), "\"\"")
        sanitized = sanitized.replace(Regex("""(?i)\bfetch\s*\([^)]*\)"""), "Promise.resolve()")
        return sanitized
    }
}
