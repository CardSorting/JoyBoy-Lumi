package com.lumi.joy.voice

import com.lumi.joy.model.GameArchetype
import com.lumi.joy.model.MutationType
import com.lumi.joy.model.PaletteMode
import com.lumi.joy.model.VoiceIntent

/**
 * Natural Language Voice Intent Parser for LUMI-JOY.
 * Maps non-technical voice commands into structured game engine actions.
 */
class VoiceIntentParser {

    fun parse(spokenText: String): VoiceIntent {
        val lower = spokenText.lowercase().trim()

        // 1. Rewind / Time Machine
        if (lower.contains("rewind") || lower.contains("undo") || lower.contains("go back") || lower.contains("revert")) {
            val steps = when {
                lower.contains("2") || lower.contains("two") -> 2
                lower.contains("3") || lower.contains("three") -> 3
                else -> 1
            }
            return VoiceIntent.Rewind(steps)
        }

        // 2. Palette Changes
        if (lower.contains("palette") || lower.contains("color mode") || lower.contains("theme")) {
            if (lower.contains("neon") || lower.contains("cyber")) return VoiceIntent.ChangePalette(PaletteMode.CYBERPUNK_NEON)
            if (lower.contains("green") || lower.contains("dmg") || lower.contains("classic")) return VoiceIntent.ChangePalette(PaletteMode.CLASSIC_DMG_GREEN)
            if (lower.contains("pocket") || lower.contains("black") || lower.contains("white") || lower.contains("gray")) return VoiceIntent.ChangePalette(PaletteMode.POCKET_BW)
            if (lower.contains("amber") || lower.contains("crt") || lower.contains("orange")) return VoiceIntent.ChangePalette(PaletteMode.AMBER_CRT)
            if (lower.contains("vibrant") || lower.contains("gbc") || lower.contains("color")) return VoiceIntent.ChangePalette(PaletteMode.GBC_VIBRANT)
        }

        // 3. Create New Game Intent (Checked before mutations for phrases starting with create/make/build)
        val isExplicitCreation = lower.startsWith("make a") || lower.startsWith("make an") ||
                lower.startsWith("create") || lower.startsWith("build") || lower.startsWith("new game") ||
                lower.contains("shooter") || lower.contains("platformer") || lower.contains("dungeon") ||
                lower.contains("racing")

        if (isExplicitCreation) {
            val archetype = GameArchetype.fromPrompt(spokenText)
            return VoiceIntent.CreateGame(
                rawPrompt = spokenText,
                archetype = archetype,
                theme = "Retro 8-Bit",
                customModifiers = emptyList()
            )
        }

        // 4. Live Game Mutations
        if (isMutationPhrase(lower)) {
            val type = when {
                lower.contains("fast") || lower.contains("speed") || lower.contains("turbo") -> MutationType.SPEED_UP
                lower.contains("slow") || lower.contains("relax") -> MutationType.SLOW_DOWN
                lower.contains("jump") || lower.contains("high") -> MutationType.INCREASE_JUMP
                lower.contains("enemy") || lower.contains("monsters") -> MutationType.ADD_ENEMIES
                lower.contains("boss") -> MutationType.ADD_BOSS
                lower.contains("coin") || lower.contains("gem") -> MutationType.ADD_COINS
                lower.contains("shield") || lower.contains("life") || lower.contains("health") -> MutationType.ENABLE_SHIELD
                else -> MutationType.UNKNOWN
            }
            return VoiceIntent.MutateGame(spokenText, type, "")
        }

        return VoiceIntent.GeneralChat(spokenText)
    }

    private fun isMutationPhrase(text: String): Boolean {
        return text.startsWith("add ") || text.startsWith("make it ") || text.startsWith("change ") ||
                text.startsWith("increase ") || text.startsWith("decrease ") || text.startsWith("give me ") ||
                text.contains("faster") || text.contains("slower") || text.contains("higher jump") ||
                text.contains("double jump") || text.contains("more lives")
    }
}
