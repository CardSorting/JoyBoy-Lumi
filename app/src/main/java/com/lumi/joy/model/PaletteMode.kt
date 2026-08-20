package com.lumi.joy.model

/**
 * Authentic 4-color palettes mirroring Game Boy hardware revisions and CRT monitors.
 */
enum class PaletteMode(
    val displayName: String,
    val hex0: String, // Lightest / Background
    val hex1: String, // Light Accent
    val hex2: String, // Dark Accent
    val hex3: String  // Darkest / Forefront
) {
    CLASSIC_DMG_GREEN(
        displayName = "Classic DMG",
        hex0 = "#9BBC0F",
        hex1 = "#8BAC0F",
        hex2 = "#306230",
        hex3 = "#0F380F"
    ),
    POCKET_BW(
        displayName = "Pocket B&W",
        hex0 = "#E0E0E0",
        hex1 = "#A0A0A0",
        hex2 = "#555555",
        hex3 = "#111111"
    ),
    GBC_VIBRANT(
        displayName = "GBC Vibrant",
        hex0 = "#F8F8B8",
        hex1 = "#E08020",
        hex2 = "#008888",
        hex3 = "#001040"
    ),
    CYBERPUNK_NEON(
        displayName = "Cyber Neon",
        hex0 = "#1B1834",
        hex1 = "#FF007F",
        hex2 = "#00F0FF",
        hex3 = "#FFE600"
    ),
    AMBER_CRT(
        displayName = "Amber CRT",
        hex0 = "#FFB000",
        hex1 = "#CC8800",
        hex2 = "#885500",
        hex3 = "#221100"
    );

    fun toCssVariables(): String {
        return """
            :root {
                --gb-c0: $hex0;
                --gb-c1: $hex1;
                --gb-c2: $hex2;
                --gb-c3: $hex3;
            }
        """.trimIndent()
    }
}
