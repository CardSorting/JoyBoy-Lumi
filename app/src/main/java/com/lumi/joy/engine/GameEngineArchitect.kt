package com.lumi.joy.engine

import com.lumi.joy.model.Cartridge
import com.lumi.joy.model.GameArchetype
import com.lumi.joy.model.PaletteMode
import com.lumi.joy.sandbox.UniversalSandboxManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Ported from LUMI-NEW Game Engine Architect SOUL & Monolith.
 * Coordinates AI game synthesis, live voice mutations, and sandboxed cartridge deployment.
 */
class GameEngineArchitect(
    private val sandboxManager: UniversalSandboxManager
) {
    private val proceduralSynthesizer = ProceduralGameSynthesizer()
    private val mutationEngine = GameMutationEngine()

    /**
     * Creates a brand new game cartridge from a voice prompt.
     */
    suspend fun createCartridgeFromVoice(
        voicePrompt: String,
        palette: PaletteMode = PaletteMode.CLASSIC_DMG_GREEN
    ): Result<Cartridge> = withContext(Dispatchers.Default) {
        try {
            val archetype = GameArchetype.fromPrompt(voicePrompt)
            val cartridge = proceduralSynthesizer.synthesizeGame(
                prompt = voicePrompt,
                archetype = archetype,
                palette = palette
            )

            val report = sandboxManager.saveCartridge(cartridge, "Voice Create: $voicePrompt")
            if (report.isSecure) {
                Result.success(cartridge)
            } else {
                Result.failure(IllegalStateException(report.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Mutates an active game cartridge using a voice instruction.
     */
    suspend fun mutateActiveCartridge(
        activeCartridge: Cartridge,
        mutationPrompt: String
    ): Result<Cartridge> = withContext(Dispatchers.Default) {
        try {
            val mutated = mutationEngine.mutate(activeCartridge, mutationPrompt)
            val report = sandboxManager.saveCartridge(mutated, "Voice Mutation: $mutationPrompt")
            if (report.isSecure) {
                Result.success(mutated)
            } else {
                Result.failure(IllegalStateException(report.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Performs an instant 1-click / voice rewind to a previous cartridge revision.
     */
    fun rewindCartridge(activeCartridge: Cartridge, steps: Int = 1): Cartridge? {
        return sandboxManager.rewindCartridge(activeCartridge, steps)
    }
}
