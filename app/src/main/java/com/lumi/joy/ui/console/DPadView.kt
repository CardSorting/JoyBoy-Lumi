package com.lumi.joy.ui.console

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.lumi.joy.ui.theme.DmgDpadDark
import com.lumi.joy.ui.theme.DmgDpadHighlight
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * High-precision tactile D-Pad with continuous touch angle tracking,
 * 8-way directional inputs (cardinals + diagonals), and haptic tick feedback.
 */
@Composable
fun DPadView(
    modifier: Modifier = Modifier,
    onDirectionChanged: (up: Boolean, down: Boolean, left: Boolean, right: Boolean) -> Unit
) {
    val view = LocalView.current
    var activeUp by remember { mutableStateOf(false) }
    var activeDown by remember { mutableStateOf(false) }
    var activeLeft by remember { mutableStateOf(false) }
    var activeRight by remember { mutableStateOf(false) }

    fun processTouch(offset: Offset, sizePx: Float) {
        val center = sizePx / 2f
        val dx = offset.x - center
        val dy = offset.y - center
        val dist = hypot(dx, dy)

        if (dist < sizePx * 0.12f || dist > sizePx * 0.52f) {
            // Center deadzone or outside bounds
            if (activeUp || activeDown || activeLeft || activeRight) {
                activeUp = false; activeDown = false; activeLeft = false; activeRight = false
                onDirectionChanged(false, false, false, false)
            }
            return
        }

        val angle = (Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360) % 360
        // 8 directional sectors
        val newRight = angle in 337.5..360.0 || angle in 0.0..22.5 || angle in 22.5..67.5 || angle in 292.5..337.5
        val newDown = angle in 22.5..157.5
        val newLeft = angle in 112.5..247.5
        val newUp = angle in 202.5..337.5

        if (newUp != activeUp || newDown != activeDown || newLeft != activeLeft || newRight != activeRight) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            activeUp = newUp
            activeDown = newDown
            activeLeft = newLeft
            activeRight = newRight
            onDirectionChanged(newUp, newDown, newLeft, newRight)
        }
    }

    fun releaseTouch() {
        if (activeUp || activeDown || activeLeft || activeRight) {
            activeUp = false; activeDown = false; activeLeft = false; activeRight = false
            onDirectionChanged(false, false, false, false)
        }
    }

    Box(
        modifier = modifier
            .size(136.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        processTouch(offset, size.width.toFloat())
                        tryAwaitRelease()
                        releaseTouch()
                    }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset -> processTouch(offset, size.width.toFloat()) },
                    onDrag = { change, _ ->
                        processTouch(change.position, size.width.toFloat())
                        change.consume()
                    },
                    onDragEnd = { releaseTouch() },
                    onDragCancel = { releaseTouch() }
                )
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val armWidth = w * 0.32f
            val armLength = w * 0.94f
            val corner = 8f

            // Shadow / Base Well
            drawCircle(
                color = Color(0x33000000),
                radius = w * 0.48f,
                center = Offset(w / 2f, h / 2f + 4f)
            )

            // Horizontal Bar
            drawRoundRect(
                color = DmgDpadDark,
                topLeft = Offset((w - armLength) / 2f, (h - armWidth) / 2f),
                size = Size(armLength, armWidth),
                cornerRadius = CornerRadius(corner, corner)
            )

            // Vertical Bar
            drawRoundRect(
                color = DmgDpadDark,
                topLeft = Offset((w - armWidth) / 2f, (h - armLength) / 2f),
                size = Size(armWidth, armLength),
                cornerRadius = CornerRadius(corner, corner)
            )

            // Center Indent
            drawCircle(
                color = Color(0xFF1E1E1E),
                radius = armWidth * 0.35f,
                center = Offset(w / 2f, h / 2f)
            )

            // Active Highlight Arrows
            val arrowColor = DmgDpadHighlight
            val activeColor = Color(0xFF8BAC0F)

            // Up Arrow
            drawTriangle(
                color = if (activeUp) activeColor else arrowColor,
                p1 = Offset(w / 2f, h * 0.12f),
                p2 = Offset(w / 2f - 10f, h * 0.22f),
                p3 = Offset(w / 2f + 10f, h * 0.22f)
            )
            // Down Arrow
            drawTriangle(
                color = if (activeDown) activeColor else arrowColor,
                p1 = Offset(w / 2f, h * 0.88f),
                p2 = Offset(w / 2f - 10f, h * 0.78f),
                p3 = Offset(w / 2f + 10f, h * 0.78f)
            )
            // Left Arrow
            drawTriangle(
                color = if (activeLeft) activeColor else arrowColor,
                p1 = Offset(w * 0.12f, h / 2f),
                p2 = Offset(w * 0.22f, h / 2f - 10f),
                p3 = Offset(w * 0.22f, h / 2f + 10f)
            )
            // Right Arrow
            drawTriangle(
                color = if (activeRight) activeColor else arrowColor,
                p1 = Offset(w * 0.88f, h / 2f),
                p2 = Offset(w * 0.78f, h / 2f - 10f),
                p3 = Offset(w * 0.78f, h / 2f + 10f)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawTriangle(
    color: Color,
    p1: Offset,
    p2: Offset,
    p3: Offset
) {
    val path = Path().apply {
        moveTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        close()
    }
    drawPath(path, color)
}
