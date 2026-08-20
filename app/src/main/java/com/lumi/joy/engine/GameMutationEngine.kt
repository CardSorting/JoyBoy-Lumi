package com.lumi.joy.engine

import com.lumi.joy.model.Cartridge
import com.lumi.joy.model.PaletteMode

/**
 * High-performance Game Mutation Engine for LUMI-JOY.
 * Performs surgical in-place delta modifications on active cartridge HTML/JS payloads
 * when the user speaks changes (e.g. "make it faster", "add double jump", "give me 5 lives").
 */
class GameMutationEngine {

    /**
     * Mutates an existing cartridge using natural language voice intent.
     */
    fun mutate(cartridge: Cartridge, mutationPrompt: String): Cartridge {
        val lower = mutationPrompt.lowercase()
        var updatedHtml = cartridge.htmlPayload
        var description = cartridge.description

        // 1. Speed Modifications
        if (lower.contains("fast") || lower.contains("speed") || lower.contains("turbo") || lower.contains("quick")) {
            updatedHtml = updatedHtml.replace(Regex("""speedMultiplier\s*=\s*[\d.]+"""), "speedMultiplier = 1.8")
            updatedHtml = updatedHtml.replace(Regex("""speed:\s*[\d.]+"""), "speed: 3.5")
            description += " + Turbo Speed"
        } else if (lower.contains("slow") || lower.contains("easy")) {
            updatedHtml = updatedHtml.replace(Regex("""speedMultiplier\s*=\s*[\d.]+"""), "speedMultiplier = 0.7")
            updatedHtml = updatedHtml.replace(Regex("""speed:\s*[\d.]+"""), "speed: 1.2")
            description += " + Relaxed Speed"
        }

        // 2. Jump Modifications
        if (lower.contains("jump") || lower.contains("high") || lower.contains("fly")) {
            updatedHtml = updatedHtml.replace(Regex("""jumpPower\s*=\s*[\d.]+"""), "jumpPower = 5.6")
            updatedHtml = updatedHtml.replace(Regex("""hasDoubleJump\s*=\s*false"""), "hasDoubleJump = true")
            description += " + Double Jump & High Leap"
        }

        // 3. Health & Lives
        if (lower.contains("health") || lower.contains("life") || lower.contains("lives") || lower.contains("immortal")) {
            updatedHtml = updatedHtml.replace(Regex("""lives\s*=\s*\d+"""), "lives = 5")
            updatedHtml = updatedHtml.replace(Regex("""hp\s*=\s*\d+"""), "hp = 8")
            description += " + Extra Hearts (5 Lives)"
        }

        // 4. Palette Change
        var newPalette = cartridge.preferredPalette
        if (lower.contains("neon") || lower.contains("cyber")) {
            newPalette = PaletteMode.CYBERPUNK_NEON
            updatedHtml = updatePaletteInHtml(updatedHtml, newPalette)
        } else if (lower.contains("green") || lower.contains("dmg") || lower.contains("classic")) {
            newPalette = PaletteMode.CLASSIC_DMG_GREEN
            updatedHtml = updatePaletteInHtml(updatedHtml, newPalette)
        } else if (lower.contains("pocket") || lower.contains("black") || lower.contains("gray")) {
            newPalette = PaletteMode.POCKET_BW
            updatedHtml = updatePaletteInHtml(updatedHtml, newPalette)
        } else if (lower.contains("amber") || lower.contains("crt") || lower.contains("orange")) {
            newPalette = PaletteMode.AMBER_CRT
            updatedHtml = updatePaletteInHtml(updatedHtml, newPalette)
        } else if (lower.contains("color") || lower.contains("vibrant") || lower.contains("gbc")) {
            newPalette = PaletteMode.GBC_VIBRANT
            updatedHtml = updatePaletteInHtml(updatedHtml, newPalette)
        }

        return cartridge.copy(
            htmlPayload = updatedHtml,
            description = description,
            preferredPalette = newPalette,
            modifiedAt = System.currentTimeMillis()
        )
    }

    private fun updatePaletteInHtml(html: String, palette: PaletteMode): String {
        var updated = html
        updated = updated.replace(Regex("""--gb-c0:\s*#[A-Fa-f0-9]+;"""), "--gb-c0: ${palette.hex0};")
        updated = updated.replace(Regex("""--gb-c1:\s*#[A-Fa-f0-9]+;"""), "--gb-c1: ${palette.hex1};")
        updated = updated.replace(Regex("""--gb-c2:\s*#[A-Fa-f0-9]+;"""), "--gb-c2: ${palette.hex2};")
        updated = updated.replace(Regex("""--gb-c3:\s*#[A-Fa-f0-9]+;"""), "--gb-c3: ${palette.hex3};")
        return updated
    }
}
