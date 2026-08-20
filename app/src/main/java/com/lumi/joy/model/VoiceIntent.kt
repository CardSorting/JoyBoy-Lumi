package com.lumi.joy.model

/**
 * Structured voice intent extracted from raw spoken user speech.
 */
sealed class VoiceIntent {
    data class CreateGame(
        val rawPrompt: String,
        val archetype: GameArchetype,
        val theme: String,
        val customModifiers: List<String>
    ) : VoiceIntent()

    data class MutateGame(
        val rawPrompt: String,
        val modificationType: MutationType,
        val parameter: String
    ) : VoiceIntent()

    data class Rewind(
        val steps: Int = 1
    ) : VoiceIntent()

    data class ChangePalette(
        val palette: PaletteMode
    ) : VoiceIntent()

    data class TuneParameter(
        val parameter: String,
        val value: Float
    ) : VoiceIntent()

    data class GeneralChat(
        val spokenText: String
    ) : VoiceIntent()
}

enum class MutationType {
    SPEED_UP,
    SLOW_DOWN,
    INCREASE_JUMP,
    ADD_POWERUP,
    ADD_ENEMIES,
    ADD_BOSS,
    CHANGE_THEME,
    ADD_COINS,
    ENABLE_SHIELD,
    UNKNOWN
}
