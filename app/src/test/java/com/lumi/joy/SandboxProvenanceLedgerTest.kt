package com.lumi.joy

import com.lumi.joy.sandbox.SandboxProvenanceLedger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SandboxProvenanceLedgerTest {

    @Test
    fun testRecordAndRewindHistory() {
        val ledger = SandboxProvenanceLedger()
        val cartId = "test-cart-01"

        // Commit v1
        val rev1 = ledger.recordCommit(cartId, "Initial creation", "<html>v1</html>")
        assertEquals(1, rev1.versionNumber)

        // Commit v2
        val rev2 = ledger.recordCommit(cartId, "Added double jump", "<html>v2</html>")
        assertEquals(2, rev2.versionNumber)

        // Commit v3
        val rev3 = ledger.recordCommit(cartId, "Added turbo speed", "<html>v3</html>")
        assertEquals(3, rev3.versionNumber)

        // History count
        val history = ledger.getHistory(cartId)
        assertEquals(3, history.size)

        // Rewind 1 step -> should restore v2
        val restored = ledger.rewind(cartId, steps = 1)
        assertNotNull(restored)
        assertEquals(2, restored?.versionNumber)
        assertEquals("<html>v2</html>", restored?.htmlSnapshot)

        // Rewind 1 more step -> should restore v1
        val restoredV1 = ledger.rewind(cartId, steps = 1)
        assertNotNull(restoredV1)
        assertEquals(1, restoredV1?.versionNumber)

        // Rewind again when at v1 -> should return null
        val noEarlier = ledger.rewind(cartId, steps = 1)
        assertNull(noEarlier)
    }
}
