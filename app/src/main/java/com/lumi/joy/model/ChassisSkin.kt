package com.lumi.joy.model

/**
 * Handheld hardware skins customizing the physical Game Boy shell.
 */
enum class ChassisSkin(
    val displayName: String,
    val bodyColorHex: Long,
    val bezelColorHex: Long,
    val buttonColorHex: Long,
    val dpadColorHex: Long,
    val isTranslucent: Boolean = false
) {
    DMG_ORIGINAL(
        displayName = "DMG-01 Classic Off-White",
        bodyColorHex = 0xFFD8D3C8,
        bezelColorHex = 0xFF6B6976,
        buttonColorHex = 0xFF8B1D43,
        dpadColorHex = 0xFF2B2B2B
    ),
    ATOMIC_PURPLE(
        displayName = "Atomic Purple Translucent",
        bodyColorHex = 0xCCE3B4E8,
        bezelColorHex = 0xFF42275A,
        buttonColorHex = 0xFF2C2440,
        dpadColorHex = 0xFF2B2B2B,
        isTranslucent = true
    ),
    GBC_TEAL(
        displayName = "Game Boy Color Teal",
        bodyColorHex = 0xFF00A29C,
        bezelColorHex = 0xFF2B2B2B,
        buttonColorHex = 0xFF222222,
        dpadColorHex = 0xFF1A1A1A
    ),
    GBC_BERRY(
        displayName = "Game Boy Color Berry",
        bodyColorHex = 0xFFB8286A,
        bezelColorHex = 0xFF2B2B2B,
        buttonColorHex = 0xFF222222,
        dpadColorHex = 0xFF1A1A1A
    ),
    POCKET_SILVER(
        displayName = "Pocket Brushed Silver",
        bodyColorHex = 0xFFC0C0C0,
        bezelColorHex = 0xFF303030,
        buttonColorHex = 0xFF222222,
        dpadColorHex = 0xFF111111
    ),
    CYBERPUNK_BLACK(
        displayName = "Cyberpunk Stealth OLED",
        bodyColorHex = 0xFF121214,
        bezelColorHex = 0xFF1E1E24,
        buttonColorHex = 0xFFFF0055,
        dpadColorHex = 0xFF00F0FF
    )
}
