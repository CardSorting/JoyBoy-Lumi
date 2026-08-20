package com.lumi.joy.model

import java.util.UUID

/**
 * Represents an immutable virtual Game Boy ROM Cartridge (.lumicart).
 * Holds game metadata, full executable sandboxed HTML5/JS runtime payload,
 * version ledger history for instant voice rewind, high score, and playtime.
 */
data class Cartridge(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val archetype: GameArchetype,
    val htmlPayload: String,
    val coverIconSvg: String = "",
    val coverColorHex: String = "#306230",
    val labelArtSeed: String = "",
    val highScore: Int = 0,
    val playTimeSeconds: Long = 0,
    val versionHistory: List<CartridgeRevision> = emptyList(),
    val currentVersion: Int = 1,
    val preferredPalette: PaletteMode = PaletteMode.CLASSIC_DMG_GREEN,
    val createdAt: Long = System.currentTimeMillis(),
    val modifiedAt: Long = System.currentTimeMillis()
)

data class CartridgeRevision(
    val versionNumber: Int,
    val promptSummary: String,
    val htmlSnapshot: String,
    val timestamp: Long = System.currentTimeMillis()
)
