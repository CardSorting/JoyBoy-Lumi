package com.lumi.joy.sandbox

import android.util.Log

/**
 * Ported from LUMI-DESKTOP SandboxProcessSupervisor & RuntimeIntegrityWatchdog.
 * Supervises the active WebKit/Canvas runtime, catches unhandled script exceptions,
 * and triggers automated recovery to the last stable snapshot if a freeze or crash occurs.
 */
class SandboxProcessSupervisor(
    private val provenanceLedger: SandboxProvenanceLedger
) {
    companion object {
        private const val TAG = "LumiSandboxSupervisor"
    }

    interface SupervisorListener {
        fun onRuntimeErrorIntercepted(errorDescription: String, autoRecovered: Boolean)
        fun onRecoverySnapshotRestored(restoredHtml: String)
    }

    private var listener: SupervisorListener? = null

    fun setListener(listener: SupervisorListener?) {
        this.listener = listener
    }

    /**
     * Intercepts a runtime JavaScript error reported from the sandbox WebView bridge.
     */
    fun handleRuntimeError(cartridgeId: String, errorMessage: String, lineNumber: Int) {
        Log.w(TAG, "Intercepted Sandbox Runtime Error: $errorMessage at line $lineNumber")

        // Attempt automatic rollback to stable snapshot
        val previousStable = provenanceLedger.rewind(cartridgeId, steps = 1)
        if (previousStable != null) {
            Log.i(TAG, "Self-Healing Triggered: Restoring version #${previousStable.versionNumber}")
            listener?.onRecoverySnapshotRestored(previousStable.htmlSnapshot)
            listener?.onRuntimeErrorIntercepted(
                "Game loop error recovered: ${errorMessage.take(60)}...",
                autoRecovered = true
            )
        } else {
            listener?.onRuntimeErrorIntercepted(
                "Game loop encountered an error: ${errorMessage.take(60)}",
                autoRecovered = false
            )
        }
    }
}
