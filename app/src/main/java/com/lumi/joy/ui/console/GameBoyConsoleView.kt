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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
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
import com.lumi.joy.ui.theme.DmgChassis
import com.lumi.joy.ui.theme.DmgChassisDark
import com.lumi.joy.ui.theme.DmgTextBlue

/**
 * World-Class Handheld GameBoy Physical Console View.
 * Implements authentic retro form factor, ergonomic thumb arcs, haptic triggers,
 * tactile D-Pad, A/B buttons, Start/Select, speaker grilles, and living voice mic orb.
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
        // Physical Console Shell Chassis
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .shadow(16.dp, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 48.dp, bottomEnd = 16.dp))
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 48.dp, bottomEnd = 16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(bodyColor, Color(chassisSkin.bezelColorHex).copy(alpha = 0.2f), bodyColor)
                    )
                )
                .border(2.dp, Color(0x33000000), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 48.dp, bottomEnd = 16.dp))
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Console Header & Power / Cartridge Notch
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Power Switch Label & Grooves
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "◀ OFF·ON ▶",
                            color = Color(0xFF6B6976),
                            fontSize = 7.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Cartridge Slot Notch Indicator
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0x33000000))
                            .clickable(onClick = onEjectCartridge)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (activeCartridge != null) "💾 ${activeCartridge.title.take(12)}" else "NO CARTRIDGE",
                            color = if (activeCartridge != null) Color(0xFF00F0FF) else Color(0xFF888888),
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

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

                Spacer(modifier = Modifier.height(8.dp))

                // Nintendo / LUMI-JOY Brand Lettering
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LUMI-JOY",
                        color = DmgTextBlue,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "GAME SYSTEM™",
                        color = DmgTextBlue,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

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

                    // Center Voice Mic Orb (Living Bezel)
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

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Pill Buttons (SELECT & START) + Speaker Grille
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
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
                    Canvas(modifier = Modifier.size(width = 60.dp, height = 30.dp)) {
                        val w = size.width
                        for (i in 0..5) {
                            val x = i * (w / 6f)
                            drawLine(
                                color = Color(0x55000000),
                                start = Offset(x, 0f),
                                end = Offset(x + 16f, 30f),
                                strokeWidth = 4f
                            )
                        }
                    }
                }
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
