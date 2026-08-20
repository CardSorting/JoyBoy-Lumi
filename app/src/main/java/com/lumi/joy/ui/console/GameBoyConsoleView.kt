package com.lumi.joy.ui.console

import android.view.HapticFeedbackConstants
import android.webkit.WebView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.lumi.joy.ui.theme.DmgTextBlue

/**
 * Authentic Full Handheld GameBoy Console View.
 * Pure physical handheld console without top chips or overlay buttons:
 * - Full-bleed retro Game Boy LCD display filling the upper area
 * - Tactile 8-way cross D-Pad on the left
 * - 28° angled burgundy B and A action buttons in recessed well on the right
 * - Classic recessed rubber SELECT & START pills
 * - 6 diagonal speaker grille ventilation slots
 */
@Composable
fun GameBoyConsoleView(
    activeCartridge: Cartridge?,
    jsBridge: GameBoyJsBridge,
    chassisSkin: ChassisSkin,
    showCrtScanlines: Boolean,
    onButtonEvent: (buttonName: String, isDown: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit = {}
) {
    val bodyColor = Color(chassisSkin.bodyColorHex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0C0C0E)),
        contentAlignment = Alignment.Center
    ) {
        // Physical Handheld Chassis Shell
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .shadow(20.dp, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 52.dp, bottomEnd = 16.dp))
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 52.dp, bottomEnd = 16.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(bodyColor, Color(chassisSkin.bezelColorHex).copy(alpha = 0.15f), bodyColor)
                    )
                )
                .border(2.5.dp, Color(0x44000000), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 52.dp, bottomEnd = 16.dp))
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Full-Bleed Game Boy Screen
                RetroScreenView(
                    activeCartridge = activeCartridge,
                    jsBridge = jsBridge,
                    showCrtScanlines = showCrtScanlines,
                    onWebViewCreated = onWebViewCreated,
                    modifier = Modifier.fillMaxWidth().weight(1.5f)
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Classic Nintendo Style Lettering
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LUMI-JOY®",
                        color = DmgTextBlue,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "GAME SYSTEM™",
                        color = DmgTextBlue,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Controls Deck (Tactile Cross D-Pad on Left, Angled Action Buttons on Right)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Full Cross D-Pad
                    DPadView(
                        onDirectionChanged = { up, down, left, right ->
                            onButtonEvent("up", up)
                            onButtonEvent("down", down)
                            onButtonEvent("left", left)
                            onButtonEvent("right", right)
                        }
                    )

                    // Right: 28° Angled Burgundy B and A Buttons in Recessed Well
                    ActionButtonsView(
                        onButtonAChanged = { isDown -> onButtonEvent("a", isDown) },
                        onButtonBChanged = { isDown -> onButtonEvent("b", isDown) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom Pill Buttons (SELECT & START) + 6 Diagonal Speaker Grille Slots
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // SELECT & START Angled Rubber Pills in Recessed Grooves
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GameBoyPillButton("SELECT") { isDown -> onButtonEvent("select", isDown) }
                        GameBoyPillButton("START") { isDown -> onButtonEvent("start", isDown) }
                    }

                    // Authentic Diagonal Speaker Grille Cuts (6 lines at 45°)
                    Canvas(modifier = Modifier.size(width = 68.dp, height = 30.dp)) {
                        val w = size.width
                        for (i in 0..5) {
                            val x = i * (w / 6f)
                            drawLine(
                                color = Color(0x66000000),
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
                .size(width = 42.dp, height = 13.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (isPressed) Color(0xFF1E1E1E) else Color(0xFF6B6976))
                .border(1.dp, Color(0x44000000), RoundedCornerShape(7.dp))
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
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = DmgTextBlue,
            fontSize = 7.5.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}
