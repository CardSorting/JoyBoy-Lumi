package com.lumi.joy.sandbox

import com.lumi.joy.model.Cartridge
import com.lumi.joy.model.CartridgeRevision
import java.util.concurrent.ConcurrentHashMap

/**
 * Ported from LUMI-DESKTOP SandboxProvenanceLedger & LUMI-NEW /rewind engine.
 * Records deterministic, byte-exact shadow commits for every voice iteration,
 * enabling sub-millisecond 1-step or multi-step time travel (/rewind).
 */
class SandboxProvenanceLedger {

    private val revisionHistory = ConcurrentHashMap<String, MutableList<CartridgeRevision>>()

    /**
     * Records a new shadow commit revision for a cartridge.
     */
    fun recordCommit(cartridgeId: String, promptSummary: String, htmlSnapshot: String): CartridgeRevision {
        val list = revisionHistory.computeIfAbsent(cartridgeId) { mutableListOf() }
        val newVersionNumber = (list.maxOfOrNull { it.versionNumber } ?: 0) + 1
        val revision = CartridgeRevision(
            versionNumber = newVersionNumber,
            promptSummary = promptSummary,
            htmlSnapshot = htmlSnapshot,
            timestamp = System.currentTimeMillis()
        )
        list.add(revision)
        return revision
    }

    /**
     * Retrieves all history revisions for a cartridge.
     */
    fun getHistory(cartridgeId: String): List<CartridgeRevision> {
        return revisionHistory[cartridgeId]?.toList() ?: emptyList()
    }

    /**
     * Rewinds back by N steps. Returns the restored CartridgeRevision or null if no earlier version exists.
     */
    fun rewind(cartridgeId: String, steps: Int = 1): CartridgeRevision? {
        val list = revisionHistory[cartridgeId] ?: return null
        if (list.size <= 1) return null

        val targetIndex = (list.size - 1 - steps).coerceAtLeast(0)
        val restoredRevision = list[targetIndex]
        
        // Trim history forward from target
        while (list.size > targetIndex + 1) {
            list.removeAt(list.size - 1)
        }
        return restoredRevision
    }

    /**
     * Initializes history from an existing cartridge.
     */
    fun initializeFromCartridge(cartridge: Cartridge) {
        val list = revisionHistory.computeIfAbsent(cartridge.id) { mutableListOf() }
        if (list.isEmpty()) {
            list.add(
                CartridgeRevision(
                    versionNumber = 1,
                    promptSummary = "Initial Flash: ${cartridge.title}",
                    htmlSnapshot = cartridge.htmlPayload,
                    timestamp = cartridge.createdAt
                )
            )
        }
    }
}
