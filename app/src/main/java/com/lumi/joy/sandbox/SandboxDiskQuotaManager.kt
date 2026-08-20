package com.lumi.joy.sandbox

import java.io.File

/**
 * Ported from LUMI-DESKTOP SandboxDiskQuotaManager.
 * Enforces per-cartridge size bounds (e.g., max 5 MB per 8-bit ROM)
 * and auto-prunes temporary snapshot artifacts to prevent disk exhaustion.
 */
class SandboxDiskQuotaManager(
    private val maxCartridgeSizeBytes: Long = 5 * 1024 * 1024, // 5 MB per cartridge
    private val maxTotalStorageBytes: Long = 100 * 1024 * 1024  // 100 MB total quota
) {

    /**
     * Validates that writing the given byte payload will not exceed the cartridge quota.
     */
    fun validateWrite(contentSizeBytes: Long) {
        if (contentSizeBytes > maxCartridgeSizeBytes) {
            throw IllegalStateException(
                "Disk Quota Exceeded: Cartridge payload ($contentSizeBytes bytes) exceeds maximum limit of $maxCartridgeSizeBytes bytes"
            )
        }
    }

    /**
     * Calculates total directory size and purges temporary cache files if approaching limit.
     */
    fun checkAndPrune(sandboxDirectory: File) {
        val totalSize = calculateDirectorySize(sandboxDirectory)
        if (totalSize > maxTotalStorageBytes) {
            val tempFiles = sandboxDirectory.listFiles { file -> file.name.startsWith("tmp_") || file.name.endsWith(".bak") }
            tempFiles?.sortedBy { it.lastModified() }?.forEach { it.delete() }
        }
    }

    private fun calculateDirectorySize(directory: File): Long {
        var size: Long = 0
        directory.walkTopDown().forEach { file ->
            if (file.isFile) size += file.length()
        }
        return size
    }
}
