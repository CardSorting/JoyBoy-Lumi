package com.lumi.joy.ui.console

import android.view.HapticFeedbackConstants
import android.webkit.WebView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumi.joy.bridge.GameBoyJsBridge
import com.lumi.joy.model.Cartridge
import com.lumi.joy.model.ChassisSkin
import com.lumi.joy.ui.theme.DmgButtonBurgundy
import com.lumi.joy.ui.theme.DmgScreenGreen
import com.lumi.joy.ui.theme.DmgTextBlue

/**
 * World-Class Handheld GameBoy Physical Console View.
 * Implements authentic retro form factor, ergonomic thumb arcs, haptic triggers,
 * tactile D-Pad, A/B buttons, L/R shoulder triggers, Start/Select, and living voice mic orb.
 */
@Composable
fun GameBoyConsoleView(
    activeCartridge: Cartridge?,
    jsBridge: GameBoyJsBridge,
    chassisSkin: ChassisSkin,
    voiceTranscript: String,
    isListening: Boolean,
    audioAmplitude: Float,
    showCrtScanlines: Boolean,
    onToggleMic: () -> Unit,
    onButtonEvent: (buttonName: String, isDown: Boolean) -> Unit,
    onEjectCartridge: () -> Unit,
    onQuickVoiceAction: (String) -> Unit,
    onRewindTriggered: () -> Unit,
    onPaletteCycleTriggered: () -> Unit,
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit = {}
) {
    val view = LocalView.current
    val bodyColor = Color(chassisSkin.bodyColorHex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D10)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top L & R Shoulder Buttons (Ergonomic Handheld Triggers)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // [ L : REWIND ⏪ ]
                ShoulderTriggerButton(
                    label = "◀ [L] REWIND",
                    icon = Icons.Default.Refresh,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        onRewindTriggered()
                    }
                )

                // Cartridge Insertion Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .background(Color(0xFF222228))
                        .border(1.dp, Color(0xFF3A3A48), RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .clickable(onClick = onEjectCartridge)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (activeCartridge != null) "💾 ${activeCartridge.title.take(14)}" else "NO CARTRIDGE",
                        color = if (activeCartridge != null) Color(0xFF00F0FF) else Color(0xFF888888),
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // [ R : PALETTE 🎨 ]
                ShoulderTriggerButton(
                    label = "PALETTE [R] ▶",
                    icon = Icons.Default.Palette,
                    onClick = {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        onPaletteCycleTriggered()
                    }
                )
            }

            // Physical Handheld Chassis Shell
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 2.dp)
                    .shadow(16.dp, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 48.dp, bottomEnd = 16.dp))
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 48.dp, bottomEnd = 16.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(bodyColor, Color(chassisSkin.bezelColorHex).copy(alpha = 0.2f), bodyColor)
                        )
                    )
                    .border(2.dp, Color(0x33000000), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 48.dp, bottomEnd = 16.dp))
                    .padding(10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Display Screen with CRT and Bezel
                    RetroScreenView(
                        activeCartridge = activeCartridge,
                        jsBridge = jsBridge,
                        voiceTranscript = voiceTranscript,
                        isListening = isListening,
                        showCrtScanlines = showCrtScanlines,
                        onWebViewCreated = onWebViewCreated,
                        modifier = Modifier.weight(1.0f)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Above-The-Fold Quick Voice Suggestion Remix Strip
                    QuickVoiceSuggestionStrip(onQuickVoiceAction = onQuickVoiceAction)

                    Spacer(modifier = Modifier.height(4.dp))

                    // Nintendo / LUMI-JOY Brand Lettering
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LUMI-JOY",
                            color = DmgTextBlue,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "GAME SYSTEM™",
                            color = DmgTextBlue,
                            fontSize = 7.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Controls Deck (D-Pad + Action Buttons + Voice Mic Orb)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // D-Pad Controller
                        DPadView(
                            onDirectionChanged = { up, down, left, right ->
                                onButtonEvent("up", up)
                                onButtonEvent("down", down)
                                onButtonEvent("left", left)
                                onButtonEvent("right", right)
                            }
                        )

                        // Center Living Voice Mic Orb
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .shadow(
                                    elevation = if (isListening) 16.dp else 4.dp,
                                    shape = CircleShape,
                                    ambientColor = if (isListening) Color(0xFF00F0FF) else Color(0x33000000)
                                )
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = if (isListening) listOf(Color(0xFF00F0FF), Color(0xFF005577))
                                        else listOf(Color(0xFF8B1D43), Color(0xFF4A0E23))
                                    )
                                )
                                .border(
                                    width = if (isListening) 2.dp else 1.dp,
                                    color = if (isListening) Color(0xFF00F0FF) else Color(0xFF8B1D43),
                                    shape = CircleShape
                                )
                                .clickable(onClick = onToggleMic),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.Mic else Icons.Default.MicOff,
                                contentDescription = "Voice Mic",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // A & B Action Buttons
                        ActionButtonsView(
                            onButtonAChanged = { isDown -> onButtonEvent("a", isDown) },
                            onButtonBChanged = { isDown -> onButtonEvent("b", isDown) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Bottom Pill Buttons (SELECT & START) + Speaker Grille
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // SELECT & START Angled Rubber Pills
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GameBoyPillButton("SELECT") { isDown -> onButtonEvent("select", isDown) }
                            GameBoyPillButton("START") { isDown -> onButtonEvent("start", isDown) }
                        }

                        // Authentic Diagonal Speaker Grille Cuts
                        Canvas(modifier = Modifier.size(width = 60.dp, height = 26.dp)) {
                            val w = size.width
                            for (i in 0..5) {
                                val x = i * (w / 6f)
                                drawLine(
                                    color = Color(0x55000000),
                                    start = Offset(x, 0f),
                                    end = Offset(x + 14f, 26f),
                                    strokeWidth = 4f
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShoulderTriggerButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF282830))
            .border(1.dp, Color(0xFF454555), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color(0xFF00F0FF), modifier = Modifier.size(11.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuickVoiceSuggestionStrip(
    onQuickVoiceAction: (String) -> Unit
) {
    val suggestions = listOf(
        "⚡ Turbo Speed" to "make it super fast turbo speed",
        "🦘 High Jump" to "give me high jump and double jump",
        "🚀 Laser Blaster" to "add laser shooting powerup",
        "❤️ 5 Hearts" to "give me 5 lives and maximum health",
        "👾 Boss Fight" to "add a giant monster boss fight",
        "🎨 Cyber Neon" to "switch palette to cyber neon",
        "⏪ Rewind" to "rewind 1 step"
    )

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
    ) {
        items(suggestions) { (chipLabel, voicePrompt) ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xDD1E1E24))
                    .border(1.dp, Color(0xFF383848), RoundedCornerShape(12.dp))
                    .clickable { onQuickVoiceAction(voicePrompt) }
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = chipLabel,
                    color = Color(0xFF00F0FF),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun GameBoyPillButton(
    label: String,
    onPressedChanged: (Boolean) -> Unit
) {
    val view = LocalView.current
    var isPressed by remember { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.rotate(-28f)
    ) {
        Box(
            modifier = Modifier
                .size(width = 38.dp, height = 12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isPressed) Color(0xFF1E1E1E) else Color(0xFF6B6976))
                .border(1.dp, Color(0x44000000), RoundedCornerShape(6.dp))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isPressed = true
                            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            onPressedChanged(true)
                            tryAwaitRelease()
                            isPressed = false
                            onPressedChanged(false)
                        }
                    )
                }
        )
        Text(
            text = label,
            color = DmgTextBlue,
            fontSize = 7.5.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
