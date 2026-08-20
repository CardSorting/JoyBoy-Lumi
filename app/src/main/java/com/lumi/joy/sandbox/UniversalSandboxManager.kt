package com.lumi.joy.sandbox

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.lumi.joy.model.Cartridge
import com.lumi.joy.model.CartridgeRevision
import com.lumi.joy.model.SandboxReport
import java.io.File

/**
 * Ported from LUMI-DESKTOP UniversalSandboxEngine.
 * Central coordinator for sandbox storage, boundary enforcement, static security scanning,
 * disk quotas, and revision provenance.
 */
class UniversalSandboxManager(context: Context) {

    private val sandboxDir = File(context.filesDir, "sandbox/cartridges")
    val pathGuard = PathBoundaryGuard(sandboxDir)
    val securityScanner = StaticSecurityScanner()
    val quotaManager = SandboxDiskQuotaManager()
    val provenanceLedger = SandboxProvenanceLedger()
    val processSupervisor = SandboxProcessSupervisor(provenanceLedger)
    val chaosMonkey = HeadlessChaosMonkey()
    private val gson = Gson()

    init {
        if (!sandboxDir.exists()) {
            sandboxDir.mkdirs()
        }
    }

    /**
     * Validates, scans, records provenance, and safely stores a cartridge into the sandbox.
     */
    fun saveCartridge(cartridge: Cartridge, promptSummary: String = "Voice Synthesis"): SandboxReport {
        val rawHtml = cartridge.htmlPayload
        val bytes = rawHtml.toByteArray(Charsets.UTF_8).size.toLong()

        // 1. Quota Validation
        quotaManager.validateWrite(bytes)

        // 2. Static Security Scan
        val scan = securityScanner.scan(rawHtml)
        if (!scan.isClean) {
            return SandboxReport(
                isSecure = false,
                securityViolations = scan.detectedViolations,
                payloadSizeBytes = bytes,
                message = "Security scan failed: ${scan.detectedViolations.firstOrNull()}"
            )
        }

        // 3. Headless Chaos Monkey Check
        val chaos = chaosMonkey.performStressTest(rawHtml)
        if (!chaos.passed) {
            return SandboxReport(
                isSecure = false,
                payloadSizeBytes = bytes,
                chaosTestPassed = false,
                message = "Stress verification failed: ${chaos.diagnosticMessage}"
            )
        }

        // 4. Record Provenance Shadow Commit
        val revision = provenanceLedger.recordCommit(cartridge.id, promptSummary, rawHtml)

        // 5. Safe Boundary Disk Write
        val json = gson.toJson(cartridge.copy(currentVersion = revision.versionNumber))
        pathGuard.safeWrite("${cartridge.id}.lumicart.json", json)
        pathGuard.safeWrite("${cartridge.id}.html", rawHtml)

        quotaManager.checkAndPrune(sandboxDir)

        return SandboxReport(
            isSecure = true,
            payloadSizeBytes = bytes,
            chaosTestPassed = true,
            message = "Cartridge #${revision.versionNumber} verified and flashed successfully!"
        )
    }

    /**
     * Loads all saved cartridges from the sandbox directory.
     */
    fun loadAllCartridges(): List<Cartridge> {
        val list = mutableListOf<Cartridge>()
        val files = sandboxDir.listFiles { _, name -> name.endsWith(".lumicart.json") } ?: return emptyList()

        for (file in files) {
            try {
                val json = file.readText(Charsets.UTF_8)
                val cartridge = gson.fromJson(json, Cartridge::class.java)
                provenanceLedger.initializeFromCartridge(cartridge)
                list.add(cartridge)
            } catch (e: Exception) {
                // Ignore corrupted file
            }
        }
        return list.sortedByDescending { it.modifiedAt }
    }

    /**
     * Rewinds a cartridge by N steps.
     */
    fun rewindCartridge(cartridge: Cartridge, steps: Int = 1): Cartridge? {
        val revision = provenanceLedger.rewind(cartridge.id, steps) ?: return null
        val updated = cartridge.copy(
            htmlPayload = revision.htmlSnapshot,
            currentVersion = revision.versionNumber,
            modifiedAt = System.currentTimeMillis()
        )
        saveCartridge(updated, "Voice Rewind: Step ${revision.versionNumber}")
        return updated
    }

    /**
     * Deletes a cartridge from the sandbox.
     */
    fun deleteCartridge(cartridgeId: String): Boolean {
        pathGuard.safeDelete("$cartridgeId.lumicart.json")
        pathGuard.safeDelete("$cartridgeId.html")
        return true
    }
}
