package com.lumi.joy.sandbox

import java.io.File
import java.io.IOException

/**
 * Ported from LUMI-DESKTOP PathBoundaryGuard.
 * Strictly guarantees that all cartridge file I/O operations are locked within
 * the app's designated internal sandbox storage directory, rejecting path traversal attempts.
 */
class PathBoundaryGuard(private val allowedSandboxRoot: File) {

    init {
        if (!allowedSandboxRoot.exists()) {
            allowedSandboxRoot.mkdirs()
        }
    }

    /**
     * Validates that the target path does not escape the allowed root directory.
     * Throws SecurityException if path traversal is detected.
     */
    fun validatePath(targetFile: File): File {
        val canonicalRoot = allowedSandboxRoot.canonicalFile
        val canonicalTarget = targetFile.canonicalFile

        if (!canonicalTarget.toPath().startsWith(canonicalRoot.toPath())) {
            throw SecurityException(
                "Sandbox Boundary Violation: Attempted access outside allowed root [${canonicalTarget.absolutePath}]"
            )
        }
        return canonicalTarget
    }

    /**
     * Safely writes content to a file ensuring boundary compliance.
     */
    @Throws(IOException::class, SecurityException::class)
    fun safeWrite(relativeFileName: String, content: String): File {
        val destination = File(allowedSandboxRoot, relativeFileName)
        val validated = validatePath(destination)
        validated.parentFile?.mkdirs()
        validated.writeText(content, Charsets.UTF_8)
        return validated
    }

    /**
     * Safely reads content from a file ensuring boundary compliance.
     */
    @Throws(IOException::class, SecurityException::class)
    fun safeRead(relativeFileName: String): String {
        val destination = File(allowedSandboxRoot, relativeFileName)
        val validated = validatePath(destination)
        if (!validated.exists()) {
            throw IOException("File not found in sandbox: $relativeFileName")
        }
        return validated.readText(Charsets.UTF_8)
    }

    /**
     * Safely deletes a file ensuring boundary compliance.
     */
    fun safeDelete(relativeFileName: String): Boolean {
        return try {
            val destination = File(allowedSandboxRoot, relativeFileName)
            val validated = validatePath(destination)
            if (validated.exists()) validated.delete() else false
        } catch (e: Exception) {
            false
        }
    }
}
