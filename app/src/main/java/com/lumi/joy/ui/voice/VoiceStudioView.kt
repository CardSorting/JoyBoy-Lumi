package com.lumi.joy.ui.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumi.joy.model.GameArchetype
import com.lumi.joy.ui.console.VoiceVisualizerView
import com.lumi.joy.ui.theme.DmgButtonBurgundy
import com.lumi.joy.ui.theme.DmgScreenGreen

/**
 * Zero-Code Voice Studio for creating and evolving games via speech.
 * Displays interactive voice orb, live transcription, archetype starter cards, and time-machine rewind.
 */
@Composable
fun VoiceStudioView(
    isListening: Boolean,
    audioAmplitude: Float,
    transcript: String,
    statusNarration: String,
    onToggleMic: () -> Unit,
    onArchetypeSelected: (GameArchetype) -> Unit,
    onInspirationPromptClicked: (String) -> Unit,
    onRewindClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121216))
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Studio Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "🎙️ ZERO-CODE VOICE STUDIO",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Say what you want, LUMI flashes the cartridge!",
                    color = Color(0xFFA0A0A0),
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            IconButton(
                onClick = onRewindClicked,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF252530))
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Rewind", tint = Color(0xFF00F0FF))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Glowing Voice Orb (Mic Touch Point)
        Box(
            modifier = Modifier
                .size(110.dp)
                .shadow(
                    elevation = if (isListening) 24.dp else 8.dp,
                    shape = CircleShape,
                    ambientColor = if (isListening) Color(0xFF00F0FF) else Color(0x33000000)
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = if (isListening) listOf(Color(0xFF00F0FF), Color(0xFF004466), Color(0xFF001122))
                        else listOf(Color(0xFF8B1D43), Color(0xFF4A0E23), Color(0xFF220710))
                    )
                )
                .border(
                    width = if (isListening) 3.dp else 1.5.dp,
                    color = if (isListening) Color(0xFF00F0FF) else Color(0xFF8B1D43),
                    shape = CircleShape
                )
                .clickable(onClick = onToggleMic),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (isListening) Icons.Default.Mic else Icons.Default.MicOff,
                    contentDescription = "Microphone",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isListening) "LISTENING..." else "TAP TO SPEAK",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Audio Equalizer Waveform
        VoiceVisualizerView(
            isListening = isListening,
            amplitude = audioAmplitude,
            modifier = Modifier.size(width = 120.dp, height = 28.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Speech & Companion Narration Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1B1B22))
                .border(1.dp, Color(0xFF2E2E3A), RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Column {
                Text(
                    text = "🤖 LUMI COMPANION VOICE FEEDBACK:",
                    color = Color(0xFF9BBC0F),
                    fontSize = 9.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = statusNarration.ifBlank { "Ready! Say 'Make a space shooter' or 'Add double jump'..." },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )

                if (transcript.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "You said: \"$transcript\"",
                        color = Color(0xFF00F0FF),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Archetype Starters (1-Tap Voice Inspiration)
        Text(
            text = "🎮 1-TAP ARCHETYPE STARTERS:",
            color = Color(0xFFA0A0A0),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(GameArchetype.values()) { archetype ->
                Box(
                    modifier = Modifier
                        .width(130.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E1E28))
                        .border(1.dp, Color(0xFF333344), RoundedCornerShape(10.dp))
                        .clickable { onArchetypeSelected(archetype) }
                        .padding(10.dp)
                ) {
                    Column {
                        Text(text = archetype.iconEmoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = archetype.displayName,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = archetype.description,
                            color = Color(0xFF888888),
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Voice Prompt Inspiration Ideas
        Text(
            text = "💡 TRY SAYING THESE PHRASES:",
            color = Color(0xFFA0A0A0),
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        val promptIdeas = listOf(
            "🚀 Make a space defender with giant alien motherships",
            "🏃 Create a cyber ninja platformer with shuriken throwing",
            "🗡️ Build a monster dungeon crawler with golden chests",
            "🏎️ Make a fast highway racer with nitro boost",
            "⚡ Add double jump and make the character super fast",
            "❤️ Give me 5 lives and maximum health",
            "🎨 Switch screen to Cyber Neon palette",
            "⏪ Rewind time by 1 step"
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            promptIdeas.forEach { idea ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1B1B22))
                        .border(1.dp, Color(0xFF2E2E3A), RoundedCornerShape(8.dp))
                        .clickable { onInspirationPromptClicked(idea) }
                        .padding(10.dp)
                ) {
                    Text(
                        text = idea,
                        color = Color(0xFFCCCCCC),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}
