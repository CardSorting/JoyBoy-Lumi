package com.lumi.joy.ui.console

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumi.joy.ui.theme.DmgButtonBurgundy
import com.lumi.joy.ui.theme.DmgButtonBurgundyDark
import com.lumi.joy.ui.theme.DmgTextBlue

/**
 * Ergonomic 28° angled A and B tactile action buttons with 3D press mechanics
 * and distinct haptic depression feedback.
 */
@Composable
fun ActionButtonsView(
    modifier: Modifier = Modifier,
    onButtonAChanged: (Boolean) -> Unit,
    onButtonBChanged: (Boolean) -> Unit
) {
    // 28-degree angle match the Game Boy / human thumb arc
    Row(
        modifier = modifier.rotate(-28f),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GameBoyRoundButton(
            label = "B",
            onPressedChanged = onButtonBChanged
        )
        GameBoyRoundButton(
            label = "A",
            onPressedChanged = onButtonAChanged
        )
    }
}

@Composable
private fun GameBoyRoundButton(
    label: String,
    onPressedChanged: (Boolean) -> Unit
) {
    val view = LocalView.current
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(54.dp)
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
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val radius = w * 0.44f
            val center = Offset(w / 2f, h / 2f + (if (isPressed) 2f else 0f))

            // Well Shadow
            drawCircle(
                color = Color(0x33000000),
                radius = radius + 3f,
                center = Offset(w / 2f, h / 2f + 4f)
            )

            // Button Body with Radial/Linear Gradient
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = if (isPressed) listOf(DmgButtonBurgundyDark, DmgButtonBurgundy)
                    else listOf(DmgButtonBurgundy, DmgButtonBurgundyDark),
                    startY = 0f,
                    endY = h
                ),
                radius = radius,
                center = center
            )

            // Specular Highlight
            if (!isPressed) {
                drawCircle(
                    color = Color(0x33FFFFFF),
                    radius = radius * 0.7f,
                    center = Offset(center.x - 4f, center.y - 4f)
                )
            }
        }

        // Label Beneath Button
        Text(
            text = label,
            color = DmgTextBlue,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.offset(y = 38.dp)
        )
    }
}
