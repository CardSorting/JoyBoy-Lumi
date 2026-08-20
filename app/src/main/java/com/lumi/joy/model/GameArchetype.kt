package com.lumi.joy.model

/**
 * High-level 8-bit game archetypes supported by the LUMI-JOY synthesizer.
 */
enum class GameArchetype(
    val displayName: String,
    val iconEmoji: String,
    val description: String,
    val defaultControlsHelp: String
) {
    PLATFORMER(
        displayName = "2D Platformer",
        iconEmoji = "🏃",
        description = "Jump across platforms, stomp enemies, collect gems",
        defaultControlsHelp = "◄► Move | (A) Jump | (B) Dash/Attack"
    ),
    SPACE_SHOOTER(
        displayName = "Space Defender",
        iconEmoji = "🚀",
        description = "Vertical arcade shmup with lasers, shields, and alien bosses",
        defaultControlsHelp = "▲▼◄► Move | (A) Laser Fire | (B) Shield/Bomb"
    ),
    DUNGEON_CRAWLER(
        displayName = "Dungeon Quest",
        iconEmoji = "🗡️",
        description = "Top-down retro RPG with swords, chests, keys, and doors",
        defaultControlsHelp = "▲▼◄► Move | (A) Sword Slash | (B) Use Item"
    ),
    ARCADE_ACTION(
        displayName = "Arcade Action",
        iconEmoji = "👾",
        description = "Arena survival with bouncing hazards and score multiplier",
        defaultControlsHelp = "▲▼◄► Move | (A) Action | (B) Special Power"
    ),
    TURBO_RACING(
        displayName = "Turbo Kart",
        iconEmoji = "🏎️",
        description = "High-speed highway obstacle dodger with nitro boosters",
        defaultControlsHelp = "◄► Steer | (A) Nitro Boost | (B) Brake"
    ),
    BRICK_BREAKER(
        displayName = "Brick Breaker",
        iconEmoji = "🧱",
        description = "Paddle ball arcade classic with powerup multi-balls",
        defaultControlsHelp = "◄► Paddle | (A) Launch Ball | (B) Laser Paddle"
    ),
    PUZZLE_SNAKE(
        displayName = "Cyber Snake",
        iconEmoji = "🐍",
        description = "Retro grid eater with portals, speed zones, and gems",
        defaultControlsHelp = "▲▼◄► Turn Snake | (A) Speed Burst"
    );

    companion object {
        fun fromPrompt(prompt: String): GameArchetype {
            val lower = prompt.lowercase()
            return when {
                lower.contains("space") || lower.contains("shoot") || lower.contains("invader") || lower.contains("laser") || lower.contains("ship") || lower.contains("star") -> SPACE_SHOOTER
                lower.contains("dungeon") || lower.contains("rpg") || lower.contains("sword") || lower.contains("zelda") || lower.contains("monster") || lower.contains("chest") -> DUNGEON_CRAWLER
                lower.contains("race") || lower.contains("kart") || lower.contains("drive") || lower.contains("highway") -> TURBO_RACING
                lower.contains("brick") || lower.contains("breakout") || lower.contains("paddle") || lower.contains("pong") -> BRICK_BREAKER
                lower.contains("snake") || lower.contains("worm") || lower.contains("slither") || lower.contains("nibbler") -> PUZZLE_SNAKE
                lower.contains("jump") || lower.contains("mario") || lower.contains("ninja") || lower.contains("platform") || lower.contains("run") -> PLATFORMER
                else -> PLATFORMER
            }
        }
    }
}
