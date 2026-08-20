package com.lumi.joy

import com.lumi.joy.sandbox.PathBoundaryGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PathBoundaryGuardTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var sandboxDir: File
    private lateinit var pathGuard: PathBoundaryGuard

    @Before
    fun setup() {
        sandboxDir = tempFolder.newFolder("test_sandbox")
        pathGuard = PathBoundaryGuard(sandboxDir)
    }

    @Test
    fun testSafeWriteAndReadInsideSandbox() {
        val file = pathGuard.safeWrite("game1.html", "<h1>Test Game</h1>")
        assertTrue(file.exists())
        val content = pathGuard.safeRead("game1.html")
        assertEquals("<h1>Test Game</h1>", content)
    }

    @Test(expected = SecurityException::class)
    fun testRejectPathTraversalEscape() {
        // Attempting to write outside sandbox root
        val maliciousTarget = File(sandboxDir, "../../../evil.txt")
        pathGuard.validatePath(maliciousTarget)
    }

    @Test
    fun testSafeDelete() {
        pathGuard.safeWrite("temp.txt", "delete me")
        val deleted = pathGuard.safeDelete("temp.txt")
        assertTrue(deleted)
    }
}
