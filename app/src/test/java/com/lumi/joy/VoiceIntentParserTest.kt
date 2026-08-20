package com.lumi.joy

import com.lumi.joy.model.GameArchetype
import com.lumi.joy.model.MutationType
import com.lumi.joy.model.PaletteMode
import com.lumi.joy.model.VoiceIntent
import com.lumi.joy.voice.VoiceIntentParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceIntentParserTest {

    private val parser = VoiceIntentParser()

    @Test
    fun testParseCreationIntent() {
        val result = parser.parse("Make a space shooter with alien bosses")
        assertTrue(result is VoiceIntent.CreateGame)
        val create = result as VoiceIntent.CreateGame
        assertEquals(GameArchetype.SPACE_SHOOTER, create.archetype)
    }

    @Test
    fun testParsePlatformerCreation() {
        val result = parser.parse("Create a ninja platformer where I jump on clouds")
        assertTrue(result is VoiceIntent.CreateGame)
        val create = result as VoiceIntent.CreateGame
        assertEquals(GameArchetype.PLATFORMER, create.archetype)
    }

    @Test
    fun testParseDungeonCreation() {
        val result = parser.parse("Build a monster dungeon crawler with golden chests")
        assertTrue(result is VoiceIntent.CreateGame)
        val create = result as VoiceIntent.CreateGame
        assertEquals(GameArchetype.DUNGEON_CRAWLER, create.archetype)
    }

    @Test
    fun testParseMutationIntent() {
        val result = parser.parse("Make the player move faster")
        assertTrue(result is VoiceIntent.MutateGame)
        val mutation = result as VoiceIntent.MutateGame
        assertEquals(MutationType.SPEED_UP, mutation.modificationType)
    }

    @Test
    fun testParseRewindIntent() {
        val result = parser.parse("Rewind 1 step")
        assertTrue(result is VoiceIntent.Rewind)
        val rewind = result as VoiceIntent.Rewind
        assertEquals(1, rewind.steps)
    }

    @Test
    fun testParsePaletteIntent() {
        val result = parser.parse("Switch color mode to Cyber Neon")
        assertTrue(result is VoiceIntent.ChangePalette)
        val pal = result as VoiceIntent.ChangePalette
        assertEquals(PaletteMode.CYBERPUNK_NEON, pal.palette)
    }
}
