package com.lumi.joy.model

/**
 * Diagnostic report generated after sandbox security scanning,
 * disk quota validation, and headless chaos monkey pre-flight tests.
 */
data class SandboxReport(
    val isSecure: Boolean,
    val securityViolations: List<String> = emptyList(),
    val payloadSizeBytes: Long,
    val estimatedFps: Int = 60,
    val chaosTestPassed: Boolean = true,
    val message: String = "Cartridge verified & ready to play"
)
